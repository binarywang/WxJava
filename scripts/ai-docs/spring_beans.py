"""Find Spring registration hints in masked Java. Never read annotation values or execute factories."""
from collections import defaultdict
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
}
TOKEN = re.compile(r"@([\w.$]+)|[(){};]")


def annotation_lines(source, start, end, qualify, first_line=1):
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
      elif qualify(token[1]) in ANNOTATIONS:
        markers[token[1].split(".")[-1]] = token.start()
  return {name: first_line + source.count("\n", start, offset) for name, offset in markers.items()}


class SpringBeans:
  def __init__(self):
    self.by_type = defaultdict(list)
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
      self.by_type[qualify(header[-1])].append({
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
