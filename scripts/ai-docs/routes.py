"""Static Spring MVC mapping hints. Never return application literals."""
import re

if __package__:
  from .reuse import DECLARATION, IGNORED
else:
  from reuse import DECLARATION, IGNORED


SPRING = "org.springframework.web.bind.annotation."
STEREOTYPE = "org.springframework.stereotype."
TOKEN = re.compile(r"@\s*([\w.]+)\s*(?:\(([^()]*)\))?|[{}]")
FIELD = re.compile(r"\s*(?:(\w+)\s*=\s*)?(\{[^{}]*\}|[^,{}]+)\s*(?:,|$)")
VARIABLE = re.compile(r"\{[\w-]+\}")
TYPE = re.compile(r"\b(class|interface|record|enum)\s+(\w+)")
STRING_FIELD = r"\b(?:java\.lang\.)?String\s+(\w+)\s*=\s*([^;]+);"
CONSTANT = re.compile(r"\b(?:static\s+final|final\s+static)\s+" + STRING_FIELD)
INTERFACE_CONSTANT = re.compile(STRING_FIELD)


def expression(value, literals, owner, imports, statics):
  """Use strings for literal parts and (qualified type, field) tuples for references."""
  parts = []
  for token in value.split("+", 16):
    token = token.strip()
    if len(parts) >= 16:
      return None
    if token in literals:
      if len(literals[token]) > 2048 or "\\" in literals[token]:
        return None
      parts.append(literals[token])
      continue
    if not re.fullmatch(r"[a-zA-Z_]\w*(?:\.[a-zA-Z_]\w*)*", token):
      return None
    qualifier, _, field = token.rpartition(".")
    if not qualifier:
      choices = [name.rsplit(".", 1)[0] for name in statics if name.endswith("." + field)]
      if len(choices) > 1:
        return None
      qualifier = choices[0] if choices else owner
    elif "." not in qualifier:
      choices = [name for name in imports if name.endswith("." + qualifier)]
      if len(choices) > 1:
        return None
      package = owner.rpartition(".")[0]
      qualifier = choices[0] if choices else (package + "." if package else "") + qualifier
    parts.append((qualifier, field))
  return parts


def resolve(parts, constants, inputs):
  """Expand only bounded string concatenations. Cycles and missing or duplicate types stay unresolved."""
  pending = list(reversed(parts))
  result = []
  locations = set()
  for _ in range(64):
    if not pending:
      return "".join(result), locations
    part = pending.pop()
    if isinstance(part, str):
      result.append(part)
    else:
      owner, field = part
      entry = constants.get(owner, {}).get(field)
      if not entry:
        return None
      value, location = entry
      inputs.add(location[0])
      if not value:
        return None
      locations.add(location)
      pending.extend(reversed(value))
  return None


def mapping(kind, args, parse):
  paths = [[]]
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
      paths = [parse(item) for item in items]
      if None in paths:
        return [], set()
    elif key == "method":
      if any(not re.fullmatch(r"(?:[\w.]+\.)?[A-Z]+", item) for item in items):
        return [], set()
      verbs = {item.split(".")[-1] for item in items}
  return paths, verbs


def collect_source(raw, file, constants, controller_types=None):
  """Index direct String fields and defer mapping resolution until all selected modules have been seen."""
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

  declaration = TYPE.search(source)
  if not declaration or declaration[1] not in ("class", "interface"):
    return
  if controller_types is not None and declaration[1] == "class":
    # A changed or removed mapping may no longer match, even when the controller still uses the same service.
    before = source[:declaration.start()]
    if re.search(r"@\s*(?:[\w.]+\.)?(?:Rest)?Controller\b", before):
      controller_types.add(declaration[2])
      controller_types.update(m[1].split(".")[-1] for m in DECLARATION.finditer(source))
  package = re.search(r"\bpackage\s+([\w.]+)\s*;", source)
  owner = (package[1] + "." if package else "") + declaration[2]
  statics = re.findall(r"\bimport\s+static\s+([\w.]+)\s*;", source)

  pattern = INTERFACE_CONSTANT if declaration[1] == "interface" else CONSTANT
  # Do not attribute a shadowed simple name to an imported field.
  if statics:
    local_names = {field[1] for field in pattern.finditer(source)}
    statics = [name for name in statics if name.rsplit(".", 1)[-1] not in local_names]

  def parse(value):
    return expression(value, literals, owner, imports, statics)

  fields = {}
  if owner in constants:
    constants[owner] = {}  # Multiple selected modules declare this type.
  else:
    constants[owner] = fields
  prefix = [[]]
  allowed = set()
  controller = False
  depth = 0
  previous = 0
  for match in TOKEN.finditer(source):
    if depth == 1 and match[0] in ("{", "}"):
      for field in pattern.finditer(source, previous, match.start()):
        parts = parse(field[2])
        line = source.count("\n", 0, field.start()) + 1
        fields[field[1]] = (parts, (file, line)) if field[1] not in fields else None
    if match[0] in ("{", "}"):
      previous = match.end()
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
      if declaration[1] != "class":
        continue
      if ((kind == "RestController" and spring(name, SPRING))
          or (kind == "Controller" and spring(name, STEREOTYPE))):
        controller = True
      if kind == "RequestMapping" and spring(name, SPRING):
        prefix, allowed = mapping(kind, (match[2] or "").strip(), parse)
      continue
    if not controller or depth != 1 or kind not in ("GetMapping", "PostMapping", "RequestMapping"):
      continue
    if not spring(name, SPRING):
      continue
    paths, verbs = mapping(kind, (match[2] or "").strip(), parse)
    line = source.count("\n", 0, match.start()) + 1
    for base in prefix:
      for path in paths:
        for verb in verbs or allowed or {"GET", "POST"}:
          if not allowed or verb in allowed:
            yield verb, base, path, line


def resolved_routes(pending, constants, dependencies):
  for file, (verb, base, path, line) in pending:
    inputs = dependencies.setdefault(file, set())
    left, right = resolve(base, constants, inputs), resolve(path, constants, inputs)
    if left is None or right is None:
      continue
    full = "/" + "/".join(p.strip("/") for p in (left[0], right[0]) if p.strip("/"))
    yield verb, full, file, line, left[1] | right[1]


def routes(raw):
  constants = {}
  pending = [("", item) for item in collect_source(raw, "", constants)]
  for verb, path, _, line, _ in resolved_routes(pending, constants, {}):
    yield verb, path, line


def template_routes(root, spec):
  path = root / "docs/ai/templates" / spec.folder / (spec.stem + "Controller.java")
  if path.is_file() and not path.is_symlink():
    yield from routes(path.read_text(encoding="utf-8"))


class RouteChecks:
  def __init__(self, root, specs):
    self.constants = {}
    self.pending = []
    self.targets = {}
    self.dependencies = {}
    self.controllers = {name: set() for name in specs}
    self.types = {spec.stem + role: name for name, spec in specs.items() for role in ("Controller", "Service")}
    self.checks = {}
    for scenario, spec in specs.items():
      for verb, route, _ in template_routes(root, spec):
        row = {"method": verb, "path": route, "count": 0, "matches": []}
        self.checks.setdefault(scenario, []).append(row)
        self.targets.setdefault((verb, VARIABLE.sub("{}", route)), []).append((scenario, row))

  def collect(self, raw, file):
    constant_candidate = "String" in raw and ("static" in raw or "interface" in raw)
    if not self.targets or ("Controller" not in raw and not constant_candidate):
      return
    names = set()
    self.pending.extend((file, item) for item in collect_source(raw, file, self.constants, names))
    for name in names & self.types.keys():
      self.controllers[self.types[name]].add(file)

  def finish(self):
    seen = set()
    for verb, path, file, line, locations in resolved_routes(self.pending, self.constants, self.dependencies):
      key = (verb, VARIABLE.sub("{}", path))
      if key not in self.targets or (key, file, line) in seen:
        continue
      seen.add((key, file, line))
      for scenario, row in self.targets[key]:
        self.controllers[scenario].add(file)
        row["count"] += 1
        if len(row["matches"]) < 5:
          hit = {"file": file, "line": line}
          if locations:
            hit["constantSources"] = [{"file": f, "line": n} for f, n in sorted(locations)[:8]]
          row["matches"].append(hit)
    self.pending.clear()
    self.constants.clear()

  def report_inputs(self, scenario, files):
    """Include all associated sources, independent of the display limits on routeChecks."""
    controllers = self.controllers.get(scenario, set())
    inputs = set(controllers)
    for file in controllers | {str(path) for path in files}:
      inputs.update(self.dependencies.get(file, ()))
    return inputs

  def matches(self, scenario):
    return [row for row in self.checks.get(scenario, ()) if row["count"]]
