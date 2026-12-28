"""Find scenario-specific Java reuse hints without returning application source text."""
import re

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
CALL = re.compile(r"(?<![\w$.])(?:this\s*\.\s*)?([\w$]+)((?:\s*\.\s*\w+\s*\(\s*\))*\s*\.\s*\w+\s*\()")
CHANNELS = {"pay-jsapi": "JSAPI", "pay-app": "APP", "pay-h5": "H5", "pay-native": "NATIVE"}
TRADE_TYPE = re.compile(r"\s*(?P<matcher>(?:[\w.]+\.)?eq\s*\(\s*)?(?:[\w.]+\.)?TradeTypeEnum\s*\.\s*"
                        r"(?P<channel>\w+)\s*(?(matcher)\)\s*),")


def clean(source):
  return IGNORED.sub(lambda m: " " + "\n" * m[0].count("\n"), source)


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


def inspect_java(path, relative, scenarios):
  try:
    raw = path.read_text(encoding="utf-8")
  except (UnicodeError, OSError):
    return
  if "Wx" not in raw:
    return
  source = clean(raw)
  types = {name for target in scenarios.values() for name in target}
  declared = list(declarations(source, types))
  if not declared:
    return
  references = {}
  for receiver, chain, offset, channel in calls(source):
    key = (receiver, chain, channel["channel"] if channel else None)
    references.setdefault(key, offset)
  for scenario, target in scenarios.items():
    hits = []
    for name, variable, offset, factory in declared:
      if name not in target:
        continue
      hits.append((1 if factory else 2, offset, name, ""))
      if not factory:
        for chain in target[name]:
          for channel in {None, CHANNELS.get(scenario)}:
            location = references.get((variable, chain, channel))
            if location is not None:
              hits.append((0, location, name, chain))
    if hits:
      rank, offset, name, chain = min(hits)
      evidence = {"file": relative, "line": source.count("\n", 0, offset) + 1,
                  "type": name, "kind": ("call", "returnType", "declaration")[rank]}
      if chain:
        evidence["method"] = chain
      yield scenario, rank, evidence
