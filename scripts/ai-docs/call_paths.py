"""Bounded Java call paths within the selected module. No class loading or symbol execution."""
from collections import defaultdict, deque
import re

MAX_CHARS = 4 * 1024 * 1024
MAX_EDGES = 25000
MAX_VISITS = 64
MAX_PATHS = 5
TYPE = re.compile(r"(?<!\.)\b(?:class|enum|interface|record)\s+([\w$]+)")
DECLARATION = re.compile(r"\b((?:[a-z_]\w*\.)*[A-Z][\w$]*)\s+([\w$]+)\s*(?=[,;=)])")
INVOKE = re.compile(r"(?<![\w$.])(?:this\s*\.\s*)?(?:([\w$]+)\s*\.\s*)?([\w$]+)\s*\(")


def declarations(text, qualify):
  result = defaultdict(set)
  for match in DECLARATION.finditer(text):
    result[match[2]].add(qualify(match[1]))
  return result


def invocations(source, owner, methods, qualify):
  """Resolve only local calls and receivers with a concrete, unambiguous declared type."""
  fields = []
  previous = 0
  for method in methods:
    fields.append(source[previous:method.header])
    previous = method.end + 1
  fields.append(source[previous:])
  members = declarations("\n".join(fields), qualify)
  for method in methods:
    local = declarations(source[method.header:method.end], qualify)
    for match in INVOKE.finditer(source, method.body, method.end):
      receiver, name = match.groups()
      prefix = source[max(method.body, match.start() - 64):match.start()].rstrip()
      if prefix.endswith((".", "@")) or re.search(r"\bnew$", prefix):
        continue
      if not receiver or receiver == "this":
        target = owner
      else:
        choices = members.get(receiver)
        if not re.match(r"this\s*\.", match[0]):
          choices = local.get(receiver, choices)
        if choices and len(choices) == 1:
          target = next(iter(choices))
        elif not choices and receiver[0].isupper():
          target = qualify(receiver)
        else:
          continue
      yield method, (target, name), match.start(2)


class CallGraph:
  def __init__(self):
    self.remaining = MAX_CHARS
    self.limited = False
    self.sources = {}
    self.types = {}
    self.definitions = {}
    self.edges = []
    self.forward = defaultdict(list)
    self.reverse = defaultdict(list)

  def add(self, file, source, methods):
    types = TYPE.findall(source)
    if len(types) != 1:
      return
    package = re.search(r"\bpackage\s+([\w.]+)\s*;", source)
    prefix = package[1] + "." if package else ""
    owner = prefix + types[0]
    if owner in self.types:
      self.types[owner] = None
      return
    self.types[owner] = file
    if len(source) > self.remaining:
      self.limited = True
      return
    if any(a.end > b.header for a, b in zip(methods, methods[1:])):
      return  # Nested method declarations, e.g. anonymous classes.
    self.remaining -= len(source)
    self.sources[file] = source
    imports = {name.split(".")[-1]: name for name in re.findall(r"\bimport\s+([\w.]+)\s*;", source)}

    def qualify(name):
      return name if "." in name else imports.get(name, prefix + name)

    for method in methods:
      key = (owner, method.name)
      self.definitions[key] = None if key in self.definitions else (file, method)
    last = 0
    line = 1
    for method, dest, offset in invocations(source, owner, methods, qualify):
      if len(self.edges) >= MAX_EDGES:
        self.limited = True
        break
      line += source.count("\n", last, offset)
      last = offset
      self.edges.append(((owner, method.name), dest, line))

  def link(self):
    # Resolve after indexing all files so duplicate types and overloads remain ambiguous.
    seen = set()
    for origin, target, line in self.edges:
      caller, callee = self.definitions.get(origin), self.definitions.get(target)
      if not caller or not callee or not self.types.get(origin[0]) or not self.types.get(target[0]):
        continue
      if (origin, target) in seen:
        continue
      seen.add((origin, target))
      file = caller[0]
      self.forward[caller].append((callee, file, line))
      self.reverse[callee].append((caller, file, line))
    self.edges.clear()

  def trace(self, selected, checks, observe):
    """Walk each direction separately. Never merge a related signal into direct evidence."""
    paths = []
    truncated = self.limited
    for index, (site, method) in enumerate(selected):
      start = (site["file"], method)
      for direction, graph in (("caller", self.reverse), ("callee", self.forward)):
        queue = deque([(start, [])])
        visited = {start}
        while queue:
          node, hops = queue.popleft()
          for other, file, line in graph.get(node, ()):
            if other in visited:
              continue
            if len(visited) >= MAX_VISITS:
              truncated = True
              queue.clear()
              break
            visited.add(other)
            hop = {"file": file, "line": line}
            path = [hop] + hops if direction == "caller" else hops + [hop]
            if len(path) < 2:
              queue.append((other, path))
            relative, bounds = other
            source = self.sources[relative]
            signals = observe(source, bounds, checks)
            if signals:
              if len(paths) >= MAX_PATHS:
                return {"paths": paths, "truncated": True}
              paths.append({"siteIndex": index, "direction": direction, "calls": path,
                            "file": relative, "line": source.count("\n", 0, bounds.declaration) + 1,
                            "observed": signals})
    return {"paths": paths, "truncated": truncated}
