"""Read bounded injection metadata without loading classes or running project tools."""
from collections import namedtuple
from io import BytesIO
from pathlib import Path
import re

if __package__:
  from .doctor import owner_build
else:
  from doctor import owner_build

MAX_FILE = 1024 * 1024
MAX_TOTAL = 8 * MAX_FILE
BEAN = b"Lorg/springframework/context/annotation/Bean;"
ClassInfo = namedtuple("ClassInfo", "owner fields constructors methods interfaces annotations")
MethodInfo = namedtuple("MethodInfo", "descriptor markers parameters")
COMPONENTS = {
  b"Lorg/springframework/stereotype/Component;",
  b"Lorg/springframework/stereotype/Service;",
  b"Lorg/springframework/stereotype/Repository;",
  b"Lorg/springframework/stereotype/Controller;",
  b"Lorg/springframework/web/bind/annotation/RestController;",
  b"Lorg/springframework/context/annotation/Configuration;",
}
RESOURCES = {b"Ljavax/annotation/Resource;", b"Ljakarta/annotation/Resource;"}
QUALIFIERS = {
  b"Lorg/springframework/beans/factory/annotation/Qualifier;": "Qualifier",
  b"Ljavax/inject/Named;": "Named",
  b"Ljakarta/inject/Named;": "Named",
}
ANNOTATION_NAMES = {**QUALIFIERS, **dict.fromkeys(RESOURCES, "Resource")}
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

  def annotations(self, strings, compare, target="parameter"):
    markers = {}
    for _ in range(self.number()):
      tag = strings[self.number()]
      bean = target == "method" and tag == BEAN
      resource = compare and target == "field" and tag in RESOURCES
      keep = bean or resource or tag in QUALIFIERS or (target == "class" and tag in COMPONENTS)
      values = {}
      external = False
      for _ in range(self.number()):
        key = strings[self.number()]
        if resource and key in (b"lookup", b"mappedName"):
          external = True
        if compare and keep and ((not resource and key == b"value") or ((bean or resource) and key == b"name")):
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
        elif resource:
          # No field-name fallback or external resource resolution.
          markers[tag] = None if external else values.get(b"name")
        else:
          markers[tag] = values.get(b"value")
    return markers


def parameters(strings, descriptor, attributes, compare):
  end = descriptor.find(b")")
  if not descriptor.startswith(b"(") or end < 1 or (
      descriptor[end + 1:] != b"V" and not PARAMETER.fullmatch(descriptor, end + 1)):
    raise ValueError("invalid method descriptor")
  types = []
  offset = 1
  while offset < end:
    match = PARAMETER.match(descriptor, offset, end)
    if not match or len(types) >= 255:
      raise ValueError("invalid method parameter")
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


def class_header(reader):
  """Read the constant pool and class identity without loading or resolving referenced classes."""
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
  flags = reader.number()
  owner = strings[classes[reader.number()]]
  reader.take(2)
  return strings, classes, flags, owner


def metadata(data, compare):
  reader = Reader(data)
  strings, classes, _, owner = class_header(reader)
  count = reader.number()
  interfaces = set()
  if compare:
    interfaces = {strings[classes[reader.number()]] for _ in range(count)}
  else:
    reader.take(2 * count)
  fields, constructors, methods_by_name = {}, [], {}
  for methods in (False, True):
    for _ in range(reader.number()):
      reader.take(2)
      name, descriptor = strings[reader.number()], strings[reader.number()]
      attributes = reader.attributes(strings)
      if methods and name == b"<init>":
        if not descriptor.endswith(b")V"):
          raise ValueError("invalid constructor descriptor")
        constructors.append(parameters(strings, descriptor, attributes, compare))
        continue
      markers = {}
      parameter_attributes = []
      for key, payload in attributes:
        if (not methods or compare) and key == b"RuntimeVisibleAnnotations":
          annotations = Reader(payload)
          markers = annotations.annotations(strings, compare, "method" if methods else "field")
          annotations.finish()
        elif methods and compare and key in (b"MethodParameters", b"RuntimeVisibleParameterAnnotations"):
          parameter_attributes.append((key, payload))
      if not methods and markers:
        fields[name, descriptor] = markers
      if methods and compare:
        annotated = any(key == b"RuntimeVisibleParameterAnnotations" for key, _ in parameter_attributes)
        params = parameters(strings, descriptor, parameter_attributes, compare) if annotated else []
        methods_by_name[name] = None if name in methods_by_name else MethodInfo(descriptor, markers, params)
  class_markers = {}
  for key, payload in reader.attributes(strings):
    if compare and key == b"RuntimeVisibleAnnotations":
      annotations = Reader(payload)
      class_markers = annotations.annotations(strings, compare, "class")
      annotations.finish()
  reader.finish()
  return ClassInfo(owner, fields, constructors, methods_by_name, interfaces, class_markers)


def match_parameter(params, parameter, descriptor):
  """Use a unique type, requiring the original parameter name to disambiguate duplicates."""
  candidates = [(i, name) for i, (kind, name, _) in enumerate(params) if kind == descriptor]
  if not candidates:
    return {"status": "mismatch"}
  if len(candidates) > 1:
    candidates = [row for row in candidates if row[1] == parameter.encode()]
    if len(candidates) != 1:
      return {"status": "ambiguous"}
  index, name = candidates[0]
  if name and name != parameter.encode():
    return {"status": "mismatch"}
  return {"parameterIndex": index}


def literal(item):
  return isinstance(item, bytes) and item.strip() and b"${" not in item and b"#{" not in item


def compare_names(value, names):
  """Compare literal bytes locally. Never resolve expressions or export identifiers."""
  if not literal(value) or not isinstance(names, tuple) or not names or not all(map(literal, names)):
    return "unknown"
  return "same" if value in names else "different"


def type_descriptor(declared):
  return b"L" + declared.replace(".", "/").encode() + b";"


class CompiledInjections:
  """Per-plan cache, sharing one byte budget across selected modules."""
  def __init__(self, project, builds, compare=False):
    self.project = project
    self.compare = compare
    self.builds = builds
    self.cache = {}
    self.remaining = MAX_TOTAL

  def load(self, qualified, sources):
    """Keep private metadata separate from the file evidence returned to callers."""
    if not re.fullmatch(r"[\w$]+(?:\.[\w$]+)*", qualified):
      return None, {"status": "mismatch"}
    owner = qualified.replace(".", "/")
    build = Path(owner_build(sources[0], self.builds))
    output = "target/classes" if build.name == "pom.xml" else "build/classes/java/main"
    relative = build.parent / output / (owner + ".class")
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
      if any((self.project / file).stat().st_mtime_ns > stat.st_mtime_ns for file in [build, *sources]):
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
    markers = method.markers
    if not method.descriptor.endswith(b")" + type_descriptor(declared)) or BEAN not in markers:
      return {**result, "status": "mismatch"}
    result["status"] = "compared"
    if tag in markers:
      result["qualifier"] = compare_names(value, (markers[tag],))
    if markers[BEAN] == ():
      result["methodName"] = compare_names(value, (key,))
    else:
      result["beanName"] = compare_names(value, markers[BEAN])
    return result

  def implementation(self, owner, source, contract, tag, value):
    """Compare only class-level markers on a verified direct implementation. Never select a bean."""
    if not owner:
      return {"status": "ambiguous"}
    info, result = self.load(owner, [source])
    if not info:
      return result
    if contract.replace(".", "/").encode() not in info.interfaces:
      return {**result, "status": "mismatch"}
    markers = info.annotations
    components = COMPONENTS.intersection(markers)
    if not components and tag not in markers:
      return {**result, "status": "noMarkers"}
    result["status"] = "compared"
    if components:
      # Custom naming strategies and implicit names require runtime evidence.
      name = markers[next(iter(components))] if len(components) == 1 else None
      result["componentName"] = compare_names(value, (name,))
    if tag in markers:
      result["qualifier"] = compare_names(value, (markers[tag],))
    return result

  def inspect(self, kind, binding, expected, sources, factories=(), implementations=()):
    if not binding:
      return {"status": "ambiguous"}
    owner, member, declared, argument = binding
    info, result = self.load(owner, sources)
    if not info:
      return result
    descriptor = type_descriptor(declared)
    generated = kind == "lombokConstructor"
    if generated:
      field = info.fields.get((member.encode(), descriptor), {})
      if {ANNOTATION_NAMES[tag] for tag in field} != expected:
        return {**result, "status": "mismatch"}
    if kind == "field":
      markers = info.fields.get((member.encode(), descriptor), {})
    else:
      if kind == "method":
        key = member.encode()
        method = info.methods.get(key)
        if not method:
          return {**result, "status": "ambiguous" if key in info.methods else "mismatch"}
        params = method.parameters
      else:
        if len(info.constructors) != 1:
          return {**result, "status": "ambiguous"}
        params = info.constructors[0]
      result.update(match_parameter(params, argument or member, descriptor))
      if "status" in result:
        return result
      markers = params[result["parameterIndex"]][2]

    if generated:
      result["annotations"] = sorted({ANNOTATION_NAMES[tag] for tag in field.keys() & markers.keys()})
      if not field.keys() <= markers.keys():
        return {**result, "status": "missing"}
    else:
      if {ANNOTATION_NAMES[tag] for tag in markers} != expected:
        return {**result, "status": "mismatch"}
      result["annotations"] = sorted(expected)
    result["status"] = "present"
    if not self.compare:
      return result
    if len(markers) != 1:
      result["valueComparison" if generated else "valueStatus"] = "unknown"
      return result
    tag, value = next(iter(markers.items()))
    if generated:
      result["valueComparison"] = compare_names(value, (field[tag],))
      if result["valueComparison"] != "same":
        return result
    else:
      result["valueStatus"] = "literal" if literal(value) else "unknown"
      if result["valueStatus"] == "unknown":
        return result
    if factories:
      result["factoryComparisons"] = [
        {"factoryIndex": index, **self.factory(target, file, tag, value)}
        for index, (target, file) in enumerate(factories)
      ]
    if implementations:
      result["implementationComparisons"] = [
        {"candidateIndex": index, **self.implementation(target, file, declared, tag, value)}
        for index, (target, file) in enumerate(implementations)
      ]
    return result
