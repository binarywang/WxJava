"""Find Spring registration hints in masked Java. Never read annotation values or execute factories."""
from collections import defaultdict, namedtuple
import re


ANNOTATIONS = {
  "org.springframework.context.annotation." + name
  for name in ("Bean", "Conditional", "Configuration", "Primary", "Profile")
} | {
  "org.springframework.boot.autoconfigure.condition.ConditionalOn" + name
  for name in ("Bean", "MissingBean", "Class", "MissingClass", "Property")
} | {
  "org.springframework.stereotype.Component", "org.springframework.stereotype.Service",
  "org.springframework.stereotype.Repository", "org.springframework.beans.factory.annotation.Qualifier",
  "org.springframework.stereotype.Controller", "org.springframework.web.bind.annotation.RestController",
}
INJECTION = {
  "org.springframework.beans.factory.annotation.Autowired", "org.springframework.beans.factory.annotation.Qualifier",
  "org.springframework.context.annotation.Bean", "javax.annotation.Resource", "jakarta.annotation.Resource",
  "javax.inject.Inject", "jakarta.inject.Inject", "javax.inject.Named", "jakarta.inject.Named",
}
COMPONENTS = {"Configuration", "Component", "Service", "Repository", "Controller", "RestController"}
INJECTORS = {"Autowired", "Resource", "Inject"}
LOMBOK_CONSTRUCTORS = {"lombok.RequiredArgsConstructor", "lombok.AllArgsConstructor", "lombok.NoArgsConstructor"}
LOMBOK_FIELDS = INJECTION | {"lombok.NonNull"}
TOKEN = re.compile(r"@([\w.$]+)|[(){};]")
VARIABLE = re.compile(r"\b([\w.$]+)\s+([\w$]+)\s*$")
INITIALIZED = re.compile(r"\b([\w.$]+)\s+([\w$]+)\s*=")
ASSIGNMENT = re.compile(r"(?<![\w$.])this\s*\.\s*([\w$]+)\s*=\s*([\w$]+)\s*;")
InjectionPoint = namedtuple("InjectionPoint", "hint member parameter")


def annotation_lines(source, start, end, qualify, first_line=None, allowed=ANNOTATIONS):
  """Keep only annotations on the declaration, ignoring arguments and earlier members."""
  markers = {}
  depth = 0
  for token in TOKEN.finditer(source, start, end):
    if token[0] == "(":
      depth += 1
    elif token[0] == ")":
      depth -= 1
    elif not depth:
      if not token[1]:
        markers.clear()
      elif qualify(token[1]) in allowed:
        markers[token[1].split(".")[-1]] = token.start()
  if not markers:
    return {}
  if first_line is None:
    first_line = source.count("\n", 0, start) + 1
  return {name: first_line + source.count("\n", start, offset) for name, offset in markers.items()}


def parameters(source, method):
  """Split formal parameters without borrowing qualifiers from adjacent arguments."""
  start = source.index("(", method.declaration, method.body) + 1
  depth = 0
  for token in re.compile(r"[(),<>]").finditer(source, start, method.body):
    if token[0] in "(<":
      depth += 1
    elif depth:
      if token[0] in ")>":
        depth -= 1
    else:
      variable = VARIABLE.search(source, start, token.start())
      if variable:
        yield start, variable
      if token[0] == ")":
        break
      start = token.end()


def lombok_field(constructor, modifiers, field, initialized, markers, line):
  """Report the source field, never assume Lombok copied its annotations onto a parameter."""
  if field[2].startswith("$") or re.search(r"\bstatic\b", modifiers):
    return None
  final = bool(re.search(r"\bfinal\b", modifiers))
  if "RequiredArgsConstructor" in constructor:
    if initialized or not (final or "NonNull" in markers):
      return None
  elif initialized and final:
    return None
  hint = {"kind": "lombokConstructor", "line": line, "annotations": constructor}
  if markers:
    hint["fieldAnnotations"] = markers
  return hint


def injection_points(source, declaration, methods, qualify, registration):
  """Index only unambiguous injection locations. Keys stay local and are never serialized."""
  points = {}
  if "@" not in source:
    return points

  def record(scope, name, declared_type, hint, member=None, parameter=None):
    key = (scope, name, declared_type)
    points[key] = None if key in points else InjectionPoint(hint, member or name, parameter)

  def line(offset):
    return source.count("\n", 0, offset) + 1

  constructors = sum(m.name == declaration[2] for m in methods)
  component = COMPONENTS.intersection(registration.get("classAnnotations", {}))
  lombok = annotation_lines(source, 0, declaration.start(), qualify, allowed=LOMBOK_CONSTRUCTORS) if component else {}
  generated = (len(lombok) == 1 and "NoArgsConstructor" not in lombok and not constructors
               and declaration[1] == "class" and not re.search(r"\babstract\b", source[:declaration.start()]))
  start = source.find("{", declaration.end()) + 1
  for end, following in [(m.header, m.end + 1) for m in methods] + [(len(source), len(source))]:
    for delimiter in re.compile(";").finditer(source, start, end):
      field = VARIABLE.search(source, start, delimiter.start())
      initialized = field is None
      if generated and initialized:
        field = INITIALIZED.search(source, start, delimiter.start())
      if field:
        markers = annotation_lines(source, start, field.start(), qualify, allowed=LOMBOK_FIELDS if generated else INJECTION)
        if INJECTORS.intersection(markers):
          record(None, field[2], qualify(field[1]),
                 {"kind": "field", "line": line(field.start()), "annotations": markers})
        elif generated:
          hint = lombok_field(lombok, source[start:field.start()], field, initialized, markers, line(field.start()))
          if hint:
            record(None, field[2], qualify(field[1]), hint)
      start = delimiter.end()
    start = following

  single = constructors == 1 and not lombok
  for method in methods:
    constructor = method.name == declaration[2]
    markers = annotation_lines(source, method.header, method.declaration, qualify, allowed=INJECTION)
    if not (INJECTORS.intersection(markers) or "Bean" in markers or (constructor and single and component)):
      continue
    args = {}
    for start, variable in parameters(source, method):
      hint = {"kind": "constructor" if constructor else "method", "line": line(method.declaration),
              "parameterLine": line(variable.start())}
      if markers:
        hint["annotations"] = markers
      annotations = annotation_lines(source, start, variable.start(), qualify, allowed=INJECTION)
      if annotations:
        hint["parameterAnnotations"] = annotations
      declared_type = qualify(variable[1])
      record(method, variable[2], declared_type, hint, method.name, variable[2])
      args[variable[2]] = (declared_type, hint)
    for assignment in ASSIGNMENT.finditer(source, method.body, method.end):
      if assignment[2] in args:
        declared_type, hint = args[assignment[2]]
        record(None, assignment[1], declared_type, {**hint, "assignmentLine": line(assignment.start())},
               method.name, assignment[2])
  return points


class SpringBeans:
  def __init__(self):
    self.by_type = defaultdict(list)
    self.bindings = {}
    self.cache = {}

  def add(self, file, source, declaration, methods, qualify):
    """Index explicit @Bean return types. Do not infer the object returned by a method body."""
    if "org.springframework." not in source:
      return {}
    markers = annotation_lines(source, 0, declaration.start(), qualify)
    owner = {"classAnnotations": markers} if markers else {}
    if "Bean" not in source:
      return owner
    previous = declaration.end()
    line = source.count("\n", 0, previous) + 1
    for method in methods:
      annotations = annotation_lines(source, previous, method.declaration, qualify, line)
      method_line = line + source.count("\n", previous, method.declaration)
      previous = method.end + 1
      line = method_line + source.count("\n", method.declaration, previous)
      if "Bean" not in annotations:
        continue
      header = source[method.header:method.declaration].split()
      if not header or not re.fullmatch(r"[\w.$]+", header[-1]):
        continue
      declared = qualify(header[-1])
      location = (file, method_line)
      # Keep factory identifiers private. Several declarations can share one source line.
      self.bindings[location] = None if location in self.bindings else (qualify(declaration[2]), method.name, declared)
      self.by_type[declared].append({
        "file": file, "line": method_line,
        "methodAnnotations": annotations, **owner,
      })
    return owner

  def has_factory(self, declared_type):
    return declared_type in self.by_type

  def evidence(self, contract, choices, limit):
    """List interface factories first, then those returning known direct implementations."""
    if contract in self.cache:
      return self.cache[contract]
    rows = [dict(row, returnType="interface") for row in self.by_type.get(contract, ())]
    for name, implementation in choices.items():
      for row in self.by_type.get(name, ()):
        rows.append(dict(row, returnType="implementation", implementation=implementation))
    rows.sort(key=lambda row: (row["returnType"] != "interface", row["file"], row["line"]))
    result = {"factories": rows[:limit], "factoryCount": len(rows)} if rows else {}
    self.cache[contract] = result
    return result
