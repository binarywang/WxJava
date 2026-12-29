"""Bounded Java call paths within the selected module. No class loading or symbol execution."""
from collections import defaultdict, deque
import re

if __package__:
  from .reuse import DECLARATION, method_signature
  from .spring_beans import SpringBeans, injection_points
else:
  from reuse import DECLARATION, method_signature
  from spring_beans import SpringBeans, injection_points

MAX_CHARS = 4 * 1024 * 1024
MAX_EDGES = 25000
MAX_VISITS = 64
MAX_PATHS = 5
TYPE = re.compile(r"(?<!\.)\b(class|enum|interface|record)\s+([\w$]+)")
INVOKE = re.compile(r"(?<![\w$.])(?:this\s*\.\s*)?(?:([\w$]+)\s*\.\s*)?([\w$]+)\s*\(")


def interface_methods(source, start):
  """Only explicitly declared abstract methods with a unique name are eligible."""
  result = {}
  depth = 0
  parentheses = 0
  assignment = False
  previous = start
  last = 0
  line = 1
  for token in re.compile(r"[{};()=]").finditer(source, start):
    # Ignore named annotation arguments, but exclude interface field initializers.
    if token[0] == "(":
      parentheses += 1
      continue
    if token[0] == ")":
      parentheses -= 1
      continue
    if parentheses:
      continue
    if token[0] == "=":
      assignment = True
      continue
    if depth == 1 and not assignment and token[0] in ";{":
      header = source[previous:token.start()]
      signature = method_signature(header, previous)
      if signature:
        name, offset = signature
        line += source.count("\n", last, offset)
        last = offset
        result[name] = None if name in result or token[0] == "{" else line
    if token[0] == "{":
      depth += 1
    elif token[0] == "}":
      depth -= 1
    assignment = False
    previous = token.end()
  return result


def direct_interfaces(header):
  """Read a class implements list without treating generic type arguments as interfaces."""
  keyword = re.search(r"\bimplements\b", header)
  if not keyword:
    return
  depth = 0
  name = []
  for char in header[keyword.end():] + ",":
    if char == "<":
      depth += 1
    elif char == ">":
      depth -= 1
    elif not depth and char == ",":
      value = "".join(name).strip()
      if re.fullmatch(r"[\w.$]+", value):
        yield value
      name = []
    elif not depth:
      name.append(char)


def declarations(text, qualify):
  result = defaultdict(set)
  for match in DECLARATION.finditer(text):
    result[match[2]].add(qualify(match[1]))
  return result


def invocations(source, owner, methods, qualify):
  """Index local calls and receivers with an unambiguous declared type."""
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
      binding = None
      if not receiver or receiver == "this":
        target = owner
      else:
        shadowed = receiver in local and not re.match(r"this\s*\.", match[0])
        choices = local[receiver] if shadowed else members.get(receiver)
        if choices and len(choices) == 1:
          target = next(iter(choices))
          binding = (method if shadowed else None, receiver, target)
        elif not choices and receiver[0].isupper():
          target = qualify(receiver)
        else:
          continue
      yield method, (target, name), match, binding


class CallGraph:
  def __init__(self):
    self.remaining = MAX_CHARS
    self.limited = False
    self.sources = {}
    self.types = {}
    self.definitions = {}
    self.contracts = {}
    self.implementations = defaultdict(dict)
    self.beans = SpringBeans()
    self.injection_bindings = defaultdict(list)
    self.candidate_locations = {}
    self.unresolved = defaultdict(list)
    self.edges = []
    self.forward = defaultdict(list)
    self.reverse = defaultdict(list)

  def add(self, file, source, methods):
    types = list(TYPE.finditer(source))
    if len(types) != 1:
      return
    package = re.search(r"\bpackage\s+([\w.]+)\s*;", source)
    prefix = package[1] + "." if package else ""
    declaration = types[0]
    owner = prefix + declaration[2]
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

    registration = self.beans.add(file, source, declaration, methods, qualify)
    points = injection_points(source, declaration, methods, qualify, registration)
    # Keep private identifiers out of review JSON, including the parameter behind this.field = arg.
    for (_, _, declared_type), point in points.items():
      if point:
        location = (file, point.hint["kind"], point.hint["line"])
        binding = (owner, point.member, declared_type, point.parameter)
        self.injection_bindings[location].append((point.hint, binding))
    if declaration[1] == "interface":
      self.contracts[owner] = interface_methods(source, declaration.end())
    elif declaration[1] == "class" and not re.search(r"\babstract\b", source[:declaration.start()]):
      header = source[declaration.end():source.find("{", declaration.end())]
      for parent in direct_interfaces(header):
        self.implementations[qualify(parent)][owner] = {
          "file": file, "line": source.count("\n", 0, declaration.start()) + 1, **registration}
    for method in methods:
      key = (owner, method.name)
      self.definitions[key] = None if key in self.definitions else (file, method)
    last = 0
    line = 1
    injected = {}
    for method, dest, match, binding in invocations(source, owner, methods, qualify):
      if len(self.edges) >= MAX_EDGES:
        self.limited = True
        break
      offset = match.start(2)
      line += source.count("\n", last, offset)
      last = offset
      point = points.get(binding)
      injection = point.hint if point else None
      if injection:
        injected[(match.start(), dest[0])] = injection
      self.edges.append(((owner, method.name), dest, line, binding, injection))
    return injected

  def injection_binding(self, file, hint):
    # Several arguments can have identical line numbers. The call retains its exact source hint.
    points = self.injection_bindings.get((file, hint["kind"], hint["line"]), ())
    if hint["kind"] == "lombokConstructor" and len(points) != 1:
      return None
    binding = next((binding for source, binding in points if source is hint), None)
    if not binding or self.types.get(binding[0]) != file:
      return None
    if binding[3] and not self.definitions.get(binding[:2]):
      return None
    return binding

  def factories(self, owner):
    return self.beans.evidence(owner, self.implementations.get(owner, {}), MAX_PATHS)

  def dispatch(self, caller, target, hop):
    owner, name = target
    line = self.contracts[owner].get(name)
    if not line:
      return None
    contract = {"file": self.types[owner], "line": line}
    choices = self.implementations.get(owner, {})
    factories = self.factories(owner)
    if self.limited:
      reason = "incompleteIndex"
    elif len(choices) > 1:
      reason = "multipleImplementations"
    elif self.beans.has_factory(owner):
      # An interface-returning factory may supply a proxy or a class outside this module.
      reason = "factoryMethod"
    elif not choices:
      reason = "noImplementation"
    else:
      impl = next(iter(choices))
      callee = self.definitions.get((impl, name))
      if callee and self.types.get(impl):
        file, method = callee
        source = self.sources[file]
        modifiers = source[method.header:method.declaration]
        if re.search(r"\bpublic\b", modifiers) and not re.search(r"\bstatic\b", modifiers):
          hop["interface"] = contract
          hop["implementation"] = {**choices[impl], "line": source.count("\n", 0, method.declaration) + 1}
          hop.update(factories)
          return callee
      reason = "unresolvedMethod"
    if owner not in self.candidate_locations:
      self.candidate_locations[owner] = sorted(choices.values(), key=lambda item: item["file"])[:MAX_PATHS]
    self.unresolved[caller].append((hop, {
      "interface": contract, "reason": reason, "candidates": self.candidate_locations[owner],
      "candidateCount": len(choices), **factories,
    }))
    return None

  def link(self):
    # Resolve after indexing all files so duplicate types and overloads remain ambiguous.
    seen = set()
    for origin, target, line, binding, injection in self.edges:
      caller = self.definitions.get(origin)
      if not caller or not self.types.get(origin[0]) or not self.types.get(target[0]):
        continue
      # Keep distinct injected receivers when several fields call the same interface method.
      key = (origin, target, binding if injection else bool(binding))
      if key in seen:
        continue
      seen.add(key)
      hop = {"file": caller[0], "line": line}
      if injection:
        hop["injection"] = injection
      if target[0] in self.contracts and binding:
        callee = self.dispatch(caller, target, hop)
      else:
        callee = self.definitions.get(target)
      if callee:
        self.forward[caller].append((callee, hop))
        self.reverse[callee].append((caller, hop))
    self.edges.clear()

  def callees(self, starts):
    """Keep one shortest path per downstream method, independent of positive review signals."""
    queue = deque(dict.fromkeys(starts))
    visited = set(queue)
    paths = {}
    while queue:
      node = queue.popleft()
      for other, hop in self.forward.get(node, ()):
        if other in visited:
          continue
        if len(visited) >= MAX_VISITS:
          return paths, True
        visited.add(other)
        paths[other] = paths.get(node, []) + [{"file": hop["file"], "line": hop["line"]}]
        if len(paths[other]) < 2:
          queue.append(other)
    return paths, self.limited

  def trace(self, selected, checks, observe):
    """Walk each direction separately. Never merge a related signal into direct evidence."""
    paths = []
    unresolved = []
    limited = self.limited or any(site.get("factoryCount", 0) > MAX_PATHS for site, _ in selected)
    result = {"paths": paths, "truncated": limited}
    for index, (site, method) in enumerate(selected):
      start = (site["file"], method)
      for direction, graph in (("caller", self.reverse), ("callee", self.forward)):
        queue = deque([(start, [], None)])
        visited = {(None, start)}
        while queue:
          node, hops, branch = queue.popleft()
          if direction == "callee":
            for hop, issue in self.unresolved.get(node, ()):
              if len(unresolved) >= MAX_PATHS:
                result["truncated"] = True
                break
              if issue["candidateCount"] > MAX_PATHS or any(
                  item.get("factoryCount", 0) > MAX_PATHS for item in [*hops, issue]):
                result["truncated"] = True
              unresolved.append({"siteIndex": index, "calls": hops + [hop], **issue})
              result["unresolved"] = unresolved
          for edge, (other, hop) in enumerate(graph.get(node, ())):
            # Keep the first injected receiver distinct even if both paths reach the same helper.
            visit = (branch, node, edge) if "injection" in hop else (branch, other)
            if other in (start, node) or visit in visited:
              continue
            if len(visited) >= MAX_VISITS:
              result["truncated"] = True
              queue.clear()
              break
            visited.add(visit)
            path = [hop] + hops if direction == "caller" else hops + [hop]
            if len(path) < 2:
              queue.append((other, path, edge if "injection" in hop else None))
            relative, bounds = other
            source = self.sources[relative]
            signals = observe(source, bounds, checks)
            if signals:
              if any(item.get("factoryCount", 0) > MAX_PATHS for item in path):
                result["truncated"] = True
              if len(paths) >= MAX_PATHS:
                result["truncated"] = True
                return result
              paths.append({"siteIndex": index, "direction": direction, "calls": path,
                            "file": relative, "line": source.count("\n", 0, bounds.declaration) + 1,
                            "observed": signals})
    return result
