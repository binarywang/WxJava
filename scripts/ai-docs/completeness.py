"""Collect evidence for a manual integration review, without executing business code."""
from pathlib import Path
import re

if __package__:
  from .business import RULES, business_review, method_ranges, sites
  from .doctor import config_keys
  from .reuse import clean, inspect_java
else:
  from business import RULES, business_review, method_ranges, sites
  from doctor import config_keys
  from reuse import clean, inspect_java


def collect(path, relative, scenarios, evidence):
  if path.suffix != ".java":
    if path.name == "lombok.config" and "test" not in relative.parts:
      evidence["lombok"][relative.parent] = relative.as_posix()
      return
    if "test" not in relative.parts and re.fullmatch(r"(application|app)(-[\w.-]+)?\.(properties|ya?ml)", path.name):
      try:
        for key, line in config_keys(path):
          if key.startswith("wx."):
            evidence["keys"].setdefault(key.lower().replace("-", ""), {"file": relative.as_posix(), "line": line})
      except (OSError, UnicodeError):
        evidence["unreadable"] += 1
    return
  try:
    source = clean(path.read_text(encoding="utf-8"))
  except (OSError, UnicodeError):
    evidence["unreadable"] += 1
    return
  if "test" in relative.parts:
    if re.search(r"@(?:[\w.]+\.)?(?:Test|ParameterizedTest)\b", source):
      for name, rank, hit in inspect_java(path, relative.as_posix(), scenarios):
        if rank == 0 and len(evidence["tests"][name]) < 5:
          evidence["tests"][name].append(hit)
          package = re.search(r"\bpackage\s+([\w.]+)\s*;", source)
          if re.search(r"\bclass\s+" + re.escape(path.stem) + r"\b", source):
            evidence["classes"][hit["file"]] = (package[1] + "." if package else "") + path.stem
    return
  ranges = []
  injected = None
  if evidence["graph"] is not None:
    ranges = list(method_ranges(source))
    injected = evidence["graph"].add(relative.as_posix(), source, ranges)
  for name, site, method in sites(source, relative.as_posix(), scenarios, ranges, injected):
    entries = evidence["business"].setdefault(name, [])
    entries.append((site, method))
    entries.sort(key=lambda entry: (entry[0]["file"], entry[0]["line"]))
    del entries[6:]
  for match in re.finditer(r"\b(catch\s*\([^)]*\)\s*\{|throws\s+[\w.]+)", source):
    marker = "throws" if match[1].startswith("throws") else "catch"
    if marker == "catch" and re.match(r"\s*}", source[match.end():]):
      marker = "emptyCatch"
    evidence["exceptions"].setdefault(relative.as_posix(), {}).setdefault(marker, source.count("\n", 0, match.start()) + 1)


def factory_bindings(graph, rows):
  """Keep the displayed factory order and reject duplicate definitions or overloaded methods."""
  result = []
  for row in rows:
    file = row["file"]
    binding = graph.beans.bindings.get((file, row["line"]))
    if binding and (graph.types.get(binding[0]) != file or not graph.definitions.get(binding[:2])):
      binding = None
    result.append((binding, file))
  return result


def implementation_bindings(graph, binding, context):
  """Use the displayed order, including the single implementation on a resolved call."""
  rows = [context["implementation"]] if "implementation" in context else context.get("candidates", ())
  if not binding or not rows:
    return ()
  choices = graph.implementations.get(binding[2], {})
  owners = {row["file"]: name for name, row in choices.items() if graph.types.get(name) == row["file"]}
  return [(owners.get(row["file"]), row["file"]) for row in rows]


def review_injections(business, evidence, pending):
  """Associate source injection points with nearby config files and existing compiled evidence."""
  configs = evidence["lombok"]
  graph = evidence["graph"]
  reader = evidence["compiled"]
  traces = business["traces"]
  items = [(site, site) for site in business["sites"]]
  for trace in traces["paths"] + traces.get("unresolved", []):
    for call in trace["calls"]:
      # Unresolved dispatch stores the last hop's factories on the issue itself.
      items.append((call, trace if "reason" in trace and call is trace["calls"][-1] else call))
  found = False
  statuses = set()
  comparisons = set()
  explicit = set()
  components = False
  for item, context in items:
    hint = item.get("injection", {})
    kind = hint.get("kind")
    files = []
    if kind == "lombokConstructor":
      found = True
      files = [configs[parent] for parent in Path(item["file"]).parents if parent in configs]
      if files:
        hint["configFiles"] = files[:5]
        if len(files) > 5:
          traces["truncated"] = True
      expected = {"Qualifier", "Named"}.intersection(hint.get("fieldAnnotations", {}))
    elif reader.compare and kind == "field":
      expected = {"Qualifier", "Named", "Resource"}.intersection(hint.get("annotations", {}))
    elif reader.compare and kind in ("constructor", "method"):
      expected = {"Qualifier", "Named"}.intersection(hint.get("parameterAnnotations", {}))
    else:
      continue
    if not expected:
      continue
    binding = graph.injection_binding(item["file"], hint)
    factories = factory_bindings(graph, context.get("factories", ())) if reader.compare else ()
    implementations = implementation_bindings(graph, binding, context) if reader.compare else ()
    compiled = reader.inspect(kind, binding, expected, [item["file"], *files], factories, implementations)
    hint["compiled"] = compiled
    if "implementationComparisons" in compiled:
      components = True
    if kind == "lombokConstructor":
      statuses.add(compiled["status"])
      if "valueComparison" in compiled:
        comparisons.add(compiled["valueComparison"])
    else:
      explicit.add(compiled.get("valueStatus", compiled["status"]))
  if components:
    pending.append("按 candidateIndex 核对接口实现的组件名、限定注解和注册条件，不能按名称直接选定实现")
  if "literal" in explicit:
    pending.append("核对字段或参数的限定值、候选 Bean 的注册条件和实际注入账号")
  if explicit - {"literal"}:
    pending.append("部分字段或参数的限定值无法静态比对，请核对编译产物、动态名称和实际装配")
  if found:
    pending.append("核对 Lombok 实际生成的构造器、参数类型和 Spring 装配结果")
  if "missing" in statuses:
    pending.append("编译产物的构造器参数缺少字段上的限定注解，请核对 lombok.copyableAnnotations 或显式标注构造器参数")
  if statuses - {"present", "missing"}:
    pending.append("核对 lombok.copyableAnnotations 和生成的参数注解，不能仅凭字段限定注解决定实际账号")
  if "different" in comparisons:
    pending.append("编译产物中字段和构造器参数的限定值不一致，请核对生成代码和实际注入的微信账号")
  if "same" in comparisons:
    pending.append("字段与参数的限定值相同，仍需核对候选工厂的名称、限定注解、注册条件和微信账号隔离")
  if "unknown" in comparisons or ("present" in statuses and not comparisons):
    pending.append("已在构造器参数发现同类型限定注解，仍需核对限定值和实际注入的微信账号")


def summarize(step, dependency, evidence, resolved):
  artifact = dependency["artifact"]
  state = "unconfirmed"
  if artifact and artifact in resolved:
    state = "resolved"
  elif artifact and artifact in dependency["existing"]:
    state = "declared"
  calls = [hit for hit in step["reuseEvidence"] if hit["kind"] == "call"]
  markers = []
  for call in calls:
    for kind, line in evidence["exceptions"].get(call["file"], {}).items():
      markers.append({"file": call["file"], "line": line, "kind": kind})
  keys = []
  sample = dependency.get("configurationExample", "")
  prefix = dependency["module"]
  # Dynamic account names are not fixed configuration keys.
  if sample.startswith(f"wx:\n  {prefix}:"):
    for prop in re.findall(r"(?m)^    ([\w-]+):", sample):
      name = f"wx.{prefix}.{prop}"
      keys.append({"key": name, "location": evidence["keys"].get(name.replace("-", ""))})
  tests = evidence["tests"][step["scenario"]]
  pending = []
  if state != "resolved":
    pending.append("核实启动模块实际解析的依赖")
  if not keys or any(not k["location"] for k in keys):
    pending.append("核实生效配置、动态绑定及外部配置来源")
  if not calls:
    pending.append("跟踪业务入口和间接封装，确认场景调用")
  if any(row["kind"] == "emptyCatch" for row in markers):
    pending.append("核对同文件空 catch 是否吞掉业务异常")
  pending.append("检查实际调用的异常传播、补偿及日志脱敏")
  pending.append("运行相关隔离测试并核对验收项" if tests else "查找间接测试或补充失败路径测试")
  review = {"dependency": state, "configuration": keys, "calls": calls,
            "exceptionMarkers": markers, "testCandidates": tests,
            "unreadableFiles": evidence["unreadable"], "pending": pending}
  scenario = step["scenario"]
  if scenario in RULES:
    review["business"] = business_review(scenario, evidence["business"].get(scenario, []), evidence["graph"])
    review_injections(review["business"], evidence, pending)
    traces = review["business"]["traces"]
    if traces.get("unresolved") or any("interface" in hop for path in traces["paths"] for hop in path["calls"]):
      pending.append("核对接口注入点、候选实现、@Bean 工厂方法和实际生效的装配条件")
    if any("injection" in site for site in review["business"]["sites"]):
      pending.append("按 injection 行号核对 SDK 注入点、限定条件及实际使用的微信账号")
    if not review["business"]["sites"]:
      pending.append("未定位专项调用，请按 business.anchor 追踪封装或其他重载")
    pending.append("核对 business.checks 中的业务约束与回归用例，字段出现不代表已校验")
  return review
