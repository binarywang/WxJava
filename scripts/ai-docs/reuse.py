"""Find scenario-specific Java reuse hints without returning application source text."""
import re
from typing import NamedTuple

if __package__:
  from .api_index import ServiceIndex
  from .doctor import read_index
else:
  from api_index import ServiceIndex
  from doctor import read_index

# Mask literals before matching imports, declarations and direct calls. Preserve line numbers.
IGNORED = re.compile(r'''(?://[^\n]*|/\*.*?(?:\*/|\Z)|""".*?(?:"""|\Z)|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*')''', re.S)
IMPORT = re.compile(r"\bimport\s+([\w.]+)\s*;")
COMPONENT = re.compile(r"Wx\w*(?:Services?|ConfigImpl|RedisOps)$")
DECLARATION = re.compile(r"\b((?:[a-z_]\w*\.)*[A-Z][\w$]*)\s+([\w$]+)\s*(?=[,;=)])")
THIS = re.compile(r"this\s*\.")
CALL = re.compile(r"(?<![\w$.])(?:this\s*\.\s*)?([\w$]+)((?:\s*\.\s*\w+\s*\(\s*\))*\s*\.\s*\w+\s*\()")
CHANNELS = {"pay-jsapi": "JSAPI", "pay-app": "APP", "pay-h5": "H5", "pay-native": "NATIVE"}
STATIC_TRADE = re.compile(r"\bimport\s+static\s+com\.github\.binarywang\.wxpay\.bean\.result\.enums\."
                          r"TradeTypeEnum\.(\w+|\*)\s*;")
BARE_TRADE = re.compile(r"(\bcreateOrderV3\s*\(\s*(?P<matcher>(?:[\w.]+\.)?eq\s*\(\s*)?)"
                        r"(?P<channel>\w+)(?=\s*(?(matcher)\)\s*),)")
TRADE_TYPE = re.compile(r"\s*(?P<matcher>(?:[\w.]+\.)?eq\s*\(\s*)?(?:[\w.]+\.)?TradeTypeEnum\s*\.\s*"
                        r"(?P<channel>\w+)\s*(?(matcher)\)\s*),")


def clean(source, *, keep_literals=(), literal_mask=" "):
  def mask(match):
    text = match[0]
    if text in keep_literals:
      return text
    return (" " if text.startswith("/") else literal_mask) + "\n" * text.count("\n")

  source = IGNORED.sub(mask, source)
  if "createOrderV3" not in source:
    return source
  imports = set(STATIC_TRADE.findall(source))
  if not imports:
    return source
  # Normalize before computing offsets so SDK calls and Mockito assertions see the same channel.
  channels = set(CHANNELS.values())
  if "*" not in imports:
    channels.intersection_update(imports)
  channels.difference_update(m[1] for m in re.finditer(r"\b(?:TradeTypeEnum|var)\s+(\w+)\b", source))
  return BARE_TRADE.sub(lambda m: m[1] + "TradeTypeEnum." + m["channel"] if m["channel"] in channels else m[0], source)


def declarations(source, types):
  imports = set(IMPORT.findall(source))
  for name in sorted(types):
    simple = name.rsplit(".", 1)[-1]
    if simple not in source:
      continue
    pattern = re.escape(name)
    if name in imports:
      pattern += "|" + re.escape(simple)
    for match in re.finditer(r"(?<![\w$.])(?:" + pattern + r")\s+([\w$]+)\s*(?=[,;=)(])", source):
      yield name, match[1], match.start(), source[match.end()] == "("


def calls(source):
  for match in CALL.finditer(source):
    chain = ".".join(re.findall(r"\.\s*(\w+)", match[2]))
    channel = TRADE_TYPE.match(source, match.end()) if chain == "createOrderV3" else None
    yield match[1], chain, match.start(), channel


class Method(NamedTuple):
  header: int
  body: int
  end: int
  name: str
  declaration: int


def method_signature(header, previous):
  end = re.search(r"\)\s*(?:throws\s+[\w.,$\s]+)?$", header)
  if end:
    depth = 1
    for i in range(end.start() - 1, -1, -1):
      if header[i] == ")":
        depth += 1
      elif header[i] == "(":
        depth -= 1
        if depth == 0:
          word = re.search(r"([\w$]+)\s*$", header[:i])
          if word and word[1] not in ("if", "for", "while", "catch", "switch", "try", "synchronized"):
            return word[1], previous + word.start()
          break
  return None


def method_ranges(source):
  """Pair braces and recognize method bodies, including annotated parameters and throws."""
  stack = []
  previous = 0
  for token in re.finditer(r"[{};]", source):
    if token[0] == "{":
      header = source[previous:token.start()]
      method = method_signature(header, previous)
      stack.append((previous, token.end(), method))
    elif token[0] == "}" and stack:
      header_start, start, method = stack.pop()
      if method:
        yield Method(header_start, start, token.start(), *method)
    previous = token.end()


def typed_calls(source, declared, ranges):
  """Keep parameters and locals inside their method. A field can be used across methods."""
  def enclosing(offset):
    return next((bounds for bounds in ranges if bounds.header <= offset < bounds.end), None)

  receivers = {}
  for sdk, variable, offset, factory in declared:
    if not factory:
      receivers.setdefault(variable, {}).setdefault(enclosing(offset), set()).add(sdk)
  if not receivers:
    return
  # An unrelated parameter or local can hide a field even if its type is outside the selected scenario.
  fields = {name for name, scopes in receivers.items() if None in scopes}
  if fields:
    for match in DECLARATION.finditer(source):
      if match[2] in fields:
        receivers[match[2]].setdefault(enclosing(match.start()), set())
  for receiver, chain, offset, channel in calls(source):
    if receiver not in receivers:
      continue
    scopes = receivers[receiver]
    bounds = enclosing(offset)
    scope = None if THIS.match(source, offset) else bounds
    types = scopes.get(scope, scopes.get(None, set()))
    if len(types) == 1:
      yield next(iter(types)), chain, offset, channel, bounds


def targets(examples):
  """Use the selected guide version as the source of SDK type and method names."""
  result = {}
  for example in examples:
    source = clean(example)
    types = {name for name in IMPORT.findall(source) if COMPONENT.fullmatch(name.split(".")[-1])}
    for name, variable, _, factory in declarations(source, types):
      methods = result.setdefault(name, set())
      if not factory:
        methods.update(chain for receiver, chain, _, _ in calls(source) if receiver == variable)
  return result


def include_subservices(root, version, scenarios):
  """Add typed subservice calls to the same guides that use the corresponding getter chain."""
  if not version:
    return
  chains = [(scenario, owner, *chain.split(".")) for scenario, target in scenarios.items()
            for owner, methods in target.items() for chain in methods if chain.count(".") == 1]
  if not chains:
    return

  def resolve(api):
    if not (api / "modules.json").is_file():
      return []
    index = ServiceIndex(api)
    return [(scenario, index.subservice(owner, getter, method), method)
            for scenario, owner, getter, method in chains]

  # Apply the matches only after checking that the index stayed consistent throughout the read.
  observed, matches = read_index(root, resolve)
  if observed != version:
    return
  for scenario, service, method in matches:
    if service:
      scenarios[scenario].setdefault(service, set()).add(method)


BOOT = r"org\.springframework\.boot\.autoconfigure\."
BOOT_ANNOTATION = re.compile(r"@\s*(" + BOOT + r")?SpringBootApplication\b")


def inspect_boot(source, relative, applications):
  """Only infer the default component scan for an unambiguous top-level application."""
  for match in BOOT_ANNOTATION.finditer(source):
    if len(applications) >= 2:
      return
    row = {"file": relative, "line": source.count("\n", 0, match.start()) + 1, "status": "unconfirmed"}
    applications.append(row)
    if not match[1] and not re.search(r"\bimport\s+" + BOOT + r"(?:SpringBootApplication|\*)\s*;", source):
      continue
    if re.search(r"\b(?:scanBasePackages|scanBasePackageClasses)\s*=|@\s*(?:[\w.]+\.)?ComponentScans?\b", source):
      row["status"] = "customScan"
      continue
    package = re.search(r"\bpackage\s+([\w.]+)\s*;", source)
    if not package or re.search(r"\b(?:class|interface|enum|record)\s+\w+", source[:match.start()]):
      continue
    if re.search(r"\bclass\s+\w+", source[match.end():]):
      row.update(status="candidate", base=package[1])


def inspect_java(path, relative, scenarios, *, applications=None, routes=None):
  try:
    raw = path.read_text(encoding="utf-8")
  except (UnicodeError, OSError):
    if applications is not None and len(applications) < 2:
      applications.append({"status": "unreadable"})
    return
  if routes is not None:
    routes.collect(raw, relative)
  boot = applications is not None and "SpringBootApplication" in raw
  types = {name for target in scenarios.values() for name in target}
  # A directly injected subservice such as ProfitSharingService may have no Wx prefix.
  if not boot and not any(name in raw for name in types):
    return
  source = clean(raw)
  if boot:
    inspect_boot(source, relative, applications)
  declared = list(declarations(source, types))
  if not declared:
    return
  references = list(typed_calls(source, declared, list(method_ranges(source))))
  for scenario, target in scenarios.items():
    hits = [(1 if factory else 2, offset, name, "") for name, _, offset, factory in declared if name in target]
    for name, chain, offset, channel, _ in references:
      if chain in target.get(name, ()) and (not channel or channel["channel"] == CHANNELS.get(scenario)):
        hits.append((0, offset, name, chain))
    if hits:
      rank, offset, name, chain = min(hits)
      evidence = {"file": relative, "line": source.count("\n", 0, offset) + 1,
                  "type": name, "kind": ("call", "returnType", "declaration")[rank]}
      if chain:
        evidence["method"] = chain
      yield scenario, rank, evidence
