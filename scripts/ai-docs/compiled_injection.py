"""Read bounded injection metadata without loading classes or running project tools."""
from collections import namedtuple
from io import BytesIO
from pathlib import Path
import re

MAX_FILE = 1024 * 1024
MAX_TOTAL = 8 * MAX_FILE
BEAN = b"Lorg/springframework/context/annotation/Bean;"
ClassInfo = namedtuple("ClassInfo", "owner fields constructors methods")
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

  def element(self, depth, strings=None):
    # JVMS 4.7.16.1. Only resolve explicitly requested strings and flat string arrays.
    if depth > 16:
      raise ValueError("annotation nesting")
    tag = self.take(1)
    if tag == b"s" and strings is not None:
      return strings[self.number()]
    if tag in b"BCDFIJSZsc":
      self.take(2)
    elif tag == b"e":
      self.take(4)
    elif tag == b"@":
      self.take(2)
      for _ in range(self.number()):
        self.take(2)
        self.element(depth + 1)
    elif tag == b"[":
      count = self.number()
      if depth == 0 and strings is not None:
        return tuple(self.element(depth + 1, strings) for _ in range(count))
      for _ in range(count):
        self.element(depth + 1)
    else:
      raise ValueError("unknown annotation value")

  def annotations(self, strings, compare, factory=False):
    markers = {}
    for _ in range(self.number()):
      tag = strings[self.number()]
      bean = factory and tag == BEAN
      keep = bean or tag in QUALIFIERS
      values = {}
      for _ in range(self.number()):
        key = strings[self.number()]
        if compare and keep and (key == b"value" or (bean and key == b"name")):
          if key in values:
            raise ValueError("duplicate annotation element")
          values[key] = self.element(0, strings)
        else:
          self.element(0)
      if keep:
        if tag in markers:
          raise ValueError("duplicate annotation")
        if bean:
          # A missing name/value defaults to the method name. Conflicting aliases are uncertain.
          names = values.get(b"name", values.get(b"value", ()))
          markers[tag] = names if names == values.get(b"value", names) else None
        else:
          markers[tag] = values.get(b"value")
    return markers


def constructor(strings, descriptor, attributes, compare):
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
  markers = [{} for _ in types]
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
        markers[index] = reader.annotations(strings, compare)
    reader.finish()
  return list(zip(types, names, markers))


def metadata(data, compare):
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
  fields, constructors, methods_by_name = {}, [], {}
  for methods in (False, True):
    for _ in range(reader.number()):
      reader.take(2)
      name, descriptor = strings[reader.number()], strings[reader.number()]
      attributes = reader.attributes(strings)
      if methods and name == b"<init>":
        constructors.append(constructor(strings, descriptor, attributes, compare))
        continue
      markers = {}
      for key, payload in attributes:
        if (not methods or compare) and key == b"RuntimeVisibleAnnotations":
          annotations = Reader(payload)
          markers = annotations.annotations(strings, compare, methods)
          annotations.finish()
      if not methods and markers:
        fields[name, descriptor] = markers
      if methods and compare:
        methods_by_name[name] = None if name in methods_by_name else (descriptor, markers)
  for _ in reader.attributes(strings):
    pass
  reader.finish()
  return ClassInfo(owner, fields, constructors, methods_by_name)


def match_parameter(constructors, field, descriptor, markers, expected):
  if {QUALIFIERS[tag] for tag in markers} != expected:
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
  return {"status": "present" if markers.keys() <= annotations.keys() else "missing", "parameterIndex": index,
          "annotations": sorted({QUALIFIERS[tag] for tag in markers.keys() & annotations.keys()})}


def compare_names(value, names):
  """Compare literal bytes locally. Never resolve expressions or export identifiers."""
  def literal(item):
    return isinstance(item, bytes) and item.strip() and b"${" not in item and b"#{" not in item

  if not literal(value) or not isinstance(names, tuple) or not names or not all(map(literal, names)):
    return "unknown"
  return "same" if value in names else "different"


def type_descriptor(declared):
  return b"L" + declared.replace(".", "/").encode() + b";"


class CompiledInjections:
  """Per-plan cache for standard main output directories of the selected module only."""
  def __init__(self, project, build, compare=False):
    self.project = project
    self.compare = compare
    self.build = Path(build)
    self.output = self.build.parent / ("target/classes" if self.build.name == "pom.xml" else "build/classes/java/main")
    self.cache = {}
    self.remaining = MAX_TOTAL

  def load(self, qualified, sources):
    """Keep private metadata separate from the file evidence returned to callers."""
    if not re.fullmatch(r"[\w$]+(?:\.[\w$]+)*", qualified):
      return None, {"status": "mismatch"}
    owner = qualified.replace(".", "/")
    relative = self.output / (owner + ".class")
    path = self.project / relative
    try:
      if any((self.project / part).is_symlink() for part in [*reversed(relative.parents), relative]):
        return None, {"status": "unreadable"}
      if not path.exists():
        return None, {"status": "notFound"}
      if not path.is_file():
        return None, {"status": "unreadable"}
      stat = path.stat()
      evidence = {"file": relative.as_posix()}
      if any((self.project / file).stat().st_mtime_ns > stat.st_mtime_ns for file in [self.build, *sources]):
        return None, {**evidence, "status": "stale"}
      key = (relative, stat.st_mtime_ns, stat.st_size)
      if key not in self.cache:
        limit = min(MAX_FILE, self.remaining)
        if stat.st_size > limit:
          return None, {"status": "unreadable"}
        with path.open("rb") as stream:
          data = stream.read(limit + 1)
        self.remaining -= len(data)
        if len(data) > limit:
          return None, {"status": "unreadable"}
        self.cache[key] = metadata(data, self.compare)
      info = self.cache[key]
      if info.owner != owner.encode():
        return None, {**evidence, "status": "mismatch"}
      return info, evidence
    except (KeyError, ValueError, OSError):
      return None, {"status": "unreadable"}

  def factory(self, binding, source, tag, value):
    if not binding:
      return {"status": "ambiguous"}
    owner, name, declared = binding
    info, result = self.load(owner, [source])
    if not info:
      return result
    key = name.encode()
    method = info.methods.get(key)
    if not method:
      return {**result, "status": "ambiguous" if key in info.methods else "mismatch"}
    descriptor, markers = method
    if not descriptor.endswith(b")" + type_descriptor(declared)) or BEAN not in markers:
      return {**result, "status": "mismatch"}
    result["status"] = "compared"
    if tag in markers:
      result["qualifier"] = compare_names(value, (markers[tag],))
    if markers[BEAN] == ():
      result["methodName"] = compare_names(value, (key,))
    else:
      result["beanName"] = compare_names(value, markers[BEAN])
    return result

  def inspect(self, binding, expected, sources, factories=()):
    if not binding:
      return {"status": "ambiguous"}
    owner, field, declared = binding
    info, result = self.load(owner, sources)
    if not info:
      return result
    descriptor = type_descriptor(declared)
    markers = info.fields.get((field.encode(), descriptor), {})
    result.update(match_parameter(info.constructors, field, descriptor, markers, expected))
    if self.compare and result["status"] == "present":
      params = info.constructors[0][result["parameterIndex"]][2]
      result["valueComparison"] = "unknown"
      if len(markers) == len(params) == 1:
        tag, value = next(iter(params.items()))
        result["valueComparison"] = compare_names(value, (markers[tag],))
        if result["valueComparison"] == "same" and factories:
          result["factoryComparisons"] = [
            {"factoryIndex": index, **self.factory(target, source, tag, value)}
            for index, (target, source) in enumerate(factories)
          ]
    return result
