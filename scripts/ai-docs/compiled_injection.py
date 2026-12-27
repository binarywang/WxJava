"""Read bounded constructor metadata without loading classes or running project tools."""
from io import BytesIO
from pathlib import Path
import re

MAX_FILE = 1024 * 1024
MAX_TOTAL = 8 * MAX_FILE
QUALIFIERS = {
  b"Lorg/springframework/beans/factory/annotation/Qualifier;": "Qualifier",
  b"Ljavax/inject/Named;": "Named",
  b"Ljakarta/inject/Named;": "Named",
}
# JVMS 4.4. Only CONSTANT_Utf8 and CONSTANT_Class need to be resolved.
SIZES = {3: 4, 4: 4, 5: 8, 6: 8, 8: 2, 9: 4, 10: 4, 11: 4, 12: 4, 15: 3, 16: 2, 17: 4, 18: 4, 19: 2, 20: 2}
PARAMETER = re.compile(rb"\[*(?:L[^;]+;|[BCDFIJSZ])")


class Reader:
  def __init__(self, data):
    self.stream = BytesIO(data)

  def take(self, size):
    data = self.stream.read(size)
    if len(data) != size:
      raise ValueError("truncated class")
    return data

  def number(self, size=2):
    return int.from_bytes(self.take(size), "big")

  def finish(self):
    if self.stream.read(1):
      raise ValueError("unexpected class data")

  def attributes(self, strings):
    for _ in range(self.number()):
      name = strings[self.number()]
      yield name, self.take(self.number(4))

  def skip_value(self, depth):
    # JVMS 4.7.16.1. Never resolve element values or treat nested annotations as qualifiers.
    if depth > 16:
      raise ValueError("annotation nesting")
    tag = self.take(1)
    if tag in b"BCDFIJSZsc":
      self.take(2)
    elif tag == b"e":
      self.take(4)
    elif tag == b"@":
      self.annotation(depth + 1)
    elif tag == b"[":
      for _ in range(self.number()):
        self.skip_value(depth + 1)
    else:
      raise ValueError("unknown annotation value")

  def annotation(self, depth=0):
    index = self.number()
    for _ in range(self.number()):
      self.take(2)
      self.skip_value(depth)
    return index

  def qualifiers(self, strings):
    return {strings[self.annotation()] for _ in range(self.number())}.intersection(QUALIFIERS)


def constructor(strings, descriptor, attributes):
  if not descriptor.startswith(b"(") or not descriptor.endswith(b")V"):
    raise ValueError("invalid constructor descriptor")
  types = []
  offset = 1
  while offset < len(descriptor) - 2:
    match = PARAMETER.match(descriptor, offset, len(descriptor) - 2)
    if not match or len(types) >= 255:
      raise ValueError("invalid constructor parameter")
    types.append(match[0])
    offset = match.end()
  names = [None] * len(types)
  markers = [set() for _ in types]
  for name, data in attributes:
    if name not in (b"MethodParameters", b"RuntimeVisibleParameterAnnotations"):
      continue
    reader = Reader(data)
    if reader.number(1) != len(types):
      raise ValueError("parameter count mismatch")
    for index in range(len(types)):
      if name == b"MethodParameters":
        key = reader.number()
        names[index] = strings[key] if key else None
        reader.take(2)
      else:
        markers[index] = reader.qualifiers(strings)
    reader.finish()
  return list(zip(types, names, markers))


def metadata(data):
  reader = Reader(data)
  if reader.take(4) != b"\xca\xfe\xba\xbe":
    raise ValueError("not a class")
  reader.take(4)
  strings, classes = {}, {}
  count = reader.number()
  index = 1
  while index < count:
    tag = reader.number(1)
    if tag == 1:
      strings[index] = reader.take(reader.number())
    elif tag == 7:
      classes[index] = reader.number()
    else:
      reader.take(SIZES[tag])
    index += 2 if tag in (5, 6) else 1
  reader.take(2)
  owner = strings[classes[reader.number()]]
  reader.take(2)
  reader.take(2 * reader.number())
  fields, constructors = {}, []
  for methods in (False, True):
    for _ in range(reader.number()):
      reader.take(2)
      name, descriptor = strings[reader.number()], strings[reader.number()]
      attributes = reader.attributes(strings)
      if methods and name == b"<init>":
        constructors.append(constructor(strings, descriptor, attributes))
        continue
      for key, payload in attributes:
        if not methods and key == b"RuntimeVisibleAnnotations":
          annotations = Reader(payload)
          fields[name, descriptor] = annotations.qualifiers(strings)
          annotations.finish()
  for _ in reader.attributes(strings):
    pass
  reader.finish()
  return owner, fields, constructors


def match_parameter(info, owner, field, declared_type, expected):
  actual, fields, constructors = info
  descriptor = b"L" + declared_type.replace(".", "/").encode() + b";"
  markers = fields.get((field.encode(), descriptor), set())
  if actual != owner.encode() or {QUALIFIERS[tag] for tag in markers} != expected:
    return {"status": "mismatch"}
  if len(constructors) != 1:
    return {"status": "ambiguous"}
  candidates = [(i, name, annotations) for i, (kind, name, annotations) in enumerate(constructors[0])
                if kind == descriptor]
  if not candidates:
    return {"status": "mismatch"}
  if len(candidates) > 1:
    candidates = [row for row in candidates if row[1] == field.encode()]
    if len(candidates) != 1:
      return {"status": "ambiguous"}
  index, name, annotations = candidates[0]
  if name and name != field.encode():
    return {"status": "mismatch"}
  return {"status": "present" if markers <= annotations else "missing", "parameterIndex": index,
          "annotations": sorted({QUALIFIERS[tag] for tag in markers & annotations})}


class CompiledInjections:
  """Per-plan cache for standard main output directories of the selected module only."""
  def __init__(self, project, build):
    self.project = project
    self.build = Path(build)
    self.output = self.build.parent / ("target/classes" if self.build.name == "pom.xml" else "build/classes/java/main")
    self.cache = {}
    self.remaining = MAX_TOTAL

  def inspect(self, binding, expected, sources):
    if not binding:
      return {"status": "ambiguous"}
    qualified, field, declared_type = binding
    if not re.fullmatch(r"[\w$]+(?:\.[\w$]+)*", qualified):
      return {"status": "mismatch"}
    owner = qualified.replace(".", "/")
    relative = self.output / (owner + ".class")
    path = self.project / relative
    try:
      if any((self.project / part).is_symlink() for part in [*reversed(relative.parents), relative]):
        return {"status": "unreadable"}
      if not path.exists():
        return {"status": "notFound"}
      if not path.is_file():
        return {"status": "unreadable"}
      stat = path.stat()
      if any((self.project / file).stat().st_mtime_ns > stat.st_mtime_ns for file in [self.build, *sources]):
        return {"status": "stale", "file": relative.as_posix()}
      key = (relative, stat.st_mtime_ns, stat.st_size)
      if key not in self.cache:
        limit = min(MAX_FILE, self.remaining)
        if stat.st_size > limit:
          return {"status": "unreadable"}
        with path.open("rb") as stream:
          data = stream.read(limit + 1)
        self.remaining -= len(data)
        if len(data) > limit:
          return {"status": "unreadable"}
        self.cache[key] = metadata(data)
      result = match_parameter(self.cache[key], owner, field, declared_type, expected)
      return {"file": relative.as_posix(), **result}
    except (KeyError, ValueError, OSError):
      return {"status": "unreadable"}
