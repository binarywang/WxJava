"""Static Spring MVC mapping hints. Never return application literals."""
import re

if __package__:
  from .reuse import IGNORED
else:
  from reuse import IGNORED


SPRING = "org.springframework.web.bind.annotation."
STEREOTYPE = "org.springframework.stereotype."
TOKEN = re.compile(r"@\s*([\w.]+)\s*(?:\(([^()]*)\))?|[{}]")
FIELD = re.compile(r"\s*(?:(\w+)\s*=\s*)?(\{[^{}]*\}|[^,{}]+)\s*(?:,|$)")
VARIABLE = re.compile(r"\{[\w-]+\}")


def mapping(kind, args, literals):
  paths = [""]
  verbs = {"GetMapping": {"GET"}, "PostMapping": {"POST"}}.get(kind, set())
  offset = 0
  while offset < len(args):
    field = FIELD.match(args, offset)
    if not field:
      return [], set()
    offset = field.end()
    key, value = field.groups()
    value = value.strip()
    items = [part.strip() for part in value.strip("{}").rstrip(",").split(",")]
    if len(items) > 32:
      return [], set()
    if key in (None, "value", "path"):
      if any(item not in literals for item in items):
        return [], set()
      paths = [literals[item] for item in items]
    elif key == "method":
      if any(not re.fullmatch(r"(?:[\w.]+\.)?[A-Z]+", item) for item in items):
        return [], set()
      verbs = {item.split(".")[-1] for item in items}
  return paths, verbs


def routes(raw):
  """Recognize literal paths on a single top-level controller with direct handler methods."""
  literals = {}

  def mask(match):
    text = match[0]
    if text.startswith('"') and not text.startswith('"""'):
      token = f'"{len(literals)}"'
      literals[token] = text[1:-1]
      return token
    return " " + "\n" * text.count("\n")

  source = IGNORED.sub(mask, raw)
  imports = set(re.findall(r"\bimport\s+([\w.]+\*?)\s*;", source))

  def spring(name, namespace):
    if "." in name:
      return name == namespace + name.split(".")[-1]
    return namespace + name in imports or namespace + "*" in imports

  declaration = re.search(r"\b(?:class|interface|record|enum)\s+\w+", source)
  if not declaration or not declaration[0].startswith("class"):
    return
  prefix = [""]
  allowed = set()
  controller = False
  depth = 0
  for match in TOKEN.finditer(source):
    if match[0] in ("{", "}"):
      if match.start() > declaration.start():
        depth += 1 if match[0] == "{" else -1
        if depth == 0:
          return
      continue
    name = match[1]
    if match[2] is None and source.startswith("(", match.end()):
      if match.start() < declaration.start() and name.endswith("RequestMapping"):
        return
      continue
    kind = name.split(".")[-1]
    if match.start() < declaration.start():
      if ((kind == "RestController" and spring(name, SPRING))
          or (kind == "Controller" and spring(name, STEREOTYPE))):
        controller = True
      if kind == "RequestMapping" and spring(name, SPRING):
        prefix, allowed = mapping(kind, (match[2] or "").strip(), literals)
      continue
    if not controller or depth != 1 or kind not in ("GetMapping", "PostMapping", "RequestMapping"):
      continue
    if not spring(name, SPRING):
      continue
    paths, verbs = mapping(kind, (match[2] or "").strip(), literals)
    line = source.count("\n", 0, match.start()) + 1
    for base in prefix:
      for path in paths:
        full = "/" + "/".join(p.strip("/") for p in (base, path) if p.strip("/"))
        for verb in verbs or allowed or {"GET", "POST"}:
          if not allowed or verb in allowed:
            yield verb, full, line


class RouteChecks:
  def __init__(self, root, specs):
    self.targets = {}
    self.checks = {}
    for scenario, spec in specs.items():
      path = root / "docs/ai/templates" / spec.folder / (spec.stem + "Controller.java")
      if not path.is_file() or path.is_symlink():
        continue
      for verb, route, _ in routes(path.read_text(encoding="utf-8")):
        row = {"method": verb, "path": route, "count": 0, "matches": []}
        self.checks.setdefault(scenario, []).append(row)
        self.targets.setdefault((verb, VARIABLE.sub("{}", route)), []).append(row)

  def collect(self, raw, file):
    if not self.targets or "Mapping" not in raw or "Controller" not in raw:
      return
    seen = set()
    for verb, path, line in routes(raw):
      key = (verb, VARIABLE.sub("{}", path))
      if key not in self.targets or (key, line) in seen:
        continue
      seen.add((key, line))
      for row in self.targets[key]:
        row["count"] += 1
        if len(row["matches"]) < 5:
          row["matches"].append({"file": file, "line": line})

  def matches(self, scenario):
    return [row for row in self.checks.get(scenario, ()) if row["count"]]
