"""Bounded method-level JUnit/TestNG evidence. Input is already stripped of literals."""
from collections import Counter
import re

if __package__:
  from .business import expression, rule_for, sdk_calls
  from .reuse import CHANNELS, method_ranges
else:
  from business import expression, rule_for, sdk_calls
  from reuse import CHANNELS, method_ranges


TEST = re.compile(r"@(?:[\w.]+\.)?(?:Test|ParameterizedTest)\b")
VERIFY = re.compile(r"\b(?:Mockito\s*\.\s*)?verify\s*\(\s*([\w$]+(?:\s*\.\s*\w+\s*\(\s*\))*)\s*"
                    r"(?:,\s*(?:Mockito\s*\.\s*)?(\w+\s*\([^()]*\))\s*)?\)(?=\s*\.)")
KINDS = {
  "equality": "assertEquals assertNotEquals assertArrayEquals assertSame assertNotSame",
  "condition": "assertTrue assertFalse assertNull assertNotNull",
  "exception": "assertThrows assertDoesNotThrow expectThrows assertThrowsExactly",
  "interaction": "verify verifyNoInteractions verifyNoMoreInteractions verifyZeroInteractions",
  "http": "andExpect andExpectAll",
  "matcher": "assertThat",
}
ASSERTIONS = {word: kind for kind, words in KINDS.items() for word in words.split()}
ASSERT = re.compile(r"\b(" + "|".join(ASSERTIONS) + r")\s*\(")
PARENS = re.compile(r"[()]")
NEXT = re.compile(r"\s*\.\s*(\w+)\s*\(")


def mentions(fragment, signal):
  if signal.startswith("TradeTypeEnum."):
    return re.search(r"\bTradeTypeEnum\s*\.\s*" + signal.split(".")[1] + r"\b", fragment)
  if signal.startswith("set") and re.search(expression("get" + signal[3:]), fragment):
    return True
  return signal not in ("cleanupInFinally", "serviceMapLookup") and re.search(expression(signal), fragment)


# These checks use the verified SDK argument (tag, authorizer, member or department).
VERIFIED_ARGUMENTS = {
  "mp-tags": "tag_batch",
  "open-miniapp": "authorizer_miniapp",
  "cp-customers": "external_relation",
  "cp-directory": "directory_scope",
}


def assertion_rows(source, bounds, checks):
  for match in ASSERT.finditer(source, bounds.body, bounds.end):
    kind = ASSERTIONS[match[1]]
    depth = 1
    end = None
    # Follow the terminal interaction in verify(mock).operation(...) and fluent assertThat.
    for token in PARENS.finditer(source, match.end(), min(bounds.end, match.end() + 2048)):
      depth += 1 if token[0] == "(" else -1
      if not depth:
        end = token.end()
        if match[1] not in ("verify", "assertThat") or not NEXT.match(source, end):
          break
    if depth or end is None:
      continue
    fragment = source[match.start():end]
    if match[1] == "verify" and not re.search(r"\)\s*\.", fragment):
      continue
    if kind == "matcher" and "," not in fragment and not re.search(r"\)\s*\.\s*(is|has|contains|does)", fragment):
      continue
    observed = [check.id for check in checks if any(mentions(fragment, signal) for signal in check.signals)]
    yield match.start(), {"kind": kind, "line": source.count("\n", 0, match.start()) + 1, "checks": observed}


def outer_method_bodies(source, stem):
  """Only a method directly in the file's sole top-level class can use its XML report."""
  depth = 0
  types = []
  bodies = set()
  for token in re.finditer(r"[{}]|\b(class|interface|enum|record)\s+([\w$]+)", source):
    if token[0] == "{":
      if depth == 1:
        bodies.add(token.end())
      depth += 1
    elif token[0] == "}":
      depth -= 1
      if depth < 0:
        return set()
    elif depth == 0:
      types.append(token.groups())
  return bodies if depth == 0 and types == [("class", stem)] else set()


def collect_tests(source, relative, scenarios, evidence, *, wiring_method=None):
  if not TEST.search(source):
    return
  file = relative.as_posix()
  ranges = list(method_ranges(source))
  verified = {}

  def unwrap(match):
    # Keep offsets unchanged so declarations and annotations refer to the original positions.
    mode = re.sub(r"\s", "", match[2] or "")
    kind = "never" if mode in ("never()", "times(0)") else "verify"
    verified[match.start(1)] = kind, match.start()
    return re.sub(r"[^\n]", " ", source[match.start():match.start(1)]) + match[1] + re.sub(
      r"[^\n]", " ", source[match.end(1):match.end()])

  unwrapped = VERIFY.sub(unwrap, source)
  candidates, methods, assertions = {}, {}, {}
  for name, sdk, chain, offset, channel, bounds in sdk_calls(unwrapped, scenarios, ranges):
    if bounds.name == wiring_method:
      continue
    # A generic Mockito matcher such as any() provides no evidence for a specific payment channel.
    if name in CHANNELS and not channel:
      continue
    if not TEST.search(source, bounds.header, bounds.declaration):
      continue
    line = source.count("\n", 0, offset) + 1
    if name not in candidates:
      hit = {"file": file, "line": line, "type": sdk, "kind": "call", "method": chain,
             "methods": [], "truncated": False}
      candidates[name] = hit
    hit = candidates[name]
    key = (name, bounds)
    if key not in methods:
      if len(hit["methods"]) >= 8:
        hit["truncated"] = True
        continue
      row = {"line": source.count("\n", 0, bounds.declaration) + 1, "calls": [], "assertions": []}
      methods[key] = row
      hit["methods"].append(row)
      for start, assertion in assertion_rows(source, bounds, rule_for(name, scenarios[name])[1]):
        if len(row["assertions"]) >= 16:
          hit["truncated"] = True
          break
        row["assertions"].append(assertion)
        assertions[name, start] = assertion
    calls = methods[key]["calls"]
    if len(calls) >= 8:
      hit["truncated"] = True
      continue
    kind = "direct"
    if offset in verified:
      kind, start = verified[offset]
      check = VERIFIED_ARGUMENTS.get(name)
      assertion = assertions.get((name, start))
      if kind == "verify" and check and assertion and check not in assertion["checks"]:
        assertion["checks"].append(check)
    elif re.search(r"\b(?:when|given)\s*\(\s*$", source[max(bounds.body, offset - 128):offset]):
      kind = "stub"
    calls.append({"line": line, "kind": kind})
  for name, hit in candidates.items():
    # A query test may forbid submission. Keep its guard, without counting it as a submission test.
    if all(call["kind"] == "never" for row in hit["methods"] for call in row["calls"]):
      continue
    if len(evidence["tests"][name]) >= 5:
      evidence["limitedTests"].add(name)
      continue
    evidence["tests"][name].append(hit)
  if not candidates:
    return
  outer = outer_method_bodies(source, relative.stem)
  if not outer:
    return
  package = re.search(r"\bpackage\s+([\w.]+)\s*;", source)
  qualified = (package[1] + "." if package else "") + relative.stem
  names = Counter(method.name for method in ranges)
  lines = Counter(source.count("\n", 0, method.declaration) + 1 for method in ranges)
  evidence["classes"][file] = (qualified, {
    row["line"]: method.name for (_, method), row in methods.items()
    if method.body in outer and names[method.name] == 1 and lines[row["line"]] == 1
  })
