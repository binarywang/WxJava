"""Read class and exact method JUnit XML evidence without exposing test output."""
from pathlib import Path
from stat import S_ISREG
import xml.etree.ElementTree as ET

if __package__:
  from .doctor import owner_build
  from .gradle_catalog import SETTINGS, gradle_directories
  from .templates import STARTER_METHOD, STARTER_TEST, template_spec
else:
  from doctor import owner_build
  from gradle_catalog import SETTINGS, gradle_directories
  from templates import STARTER_METHOD, STARTER_TEST, template_spec

MAX_FILE = 8 * 1024 * 1024
MAX_TOTAL = 32 * 1024 * 1024

STARTUP_ADVICE = {
  "missingBean": "核对组件扫描、@Profile 和业务接口实现，启动测试需提供对应实现或 Mock",
  "ambiguousBean": "核对重复注册、@Qualifier 和 @Primary，确认注入目标唯一",
  "unresolvedPlaceholder": "核对激活配置、占位符和启动环境的变量名，勿输出变量值",
  "bindingFailed": "核对属性前缀、类型、配置层级和 Starter 版本",
  "contextFailed": "在本地查看首次 Spring 上下文启动失败的根因，修复后重跑启动测试",
}

# Only fixed markers survive XML parsing. Keep a short overlap for split callbacks.
STARTUP_MARKERS = {
  "Failed to load ApplicationContext": "contextFailed",
  "org.springframework.beans.factory.NoSuchBeanDefinitionException": "missingBean",
  "org.springframework.beans.factory.NoUniqueBeanDefinitionException": "ambiguousBean",
  "Could not resolve placeholder": "unresolvedPlaceholder",
  "org.springframework.util.PlaceholderResolutionException": "unresolvedPlaceholder",
  "org.springframework.boot.context.properties.bind.BindException": "bindingFailed",
  "org.springframework.boot.context.properties.ConfigurationPropertiesBindException": "bindingFailed",
}
OVERLAP = max(map(len, STARTUP_MARKERS)) - 1


class Counts:
  """Count test outcomes and optionally classify Spring failures without returning XML text."""
  def __init__(self, names, startup=False):
    self.in_log = False
    self.startup = startup
    self.failures = set()
    self.markers = None
    self.names = names
    self.root = None
    self.rows = {}
    self.active = None
    self.outcome = None

  def doctype(self, *args):
    raise ValueError("不支持 DTD")

  def start(self, tag, attributes):
    if self.root is None:
      if tag not in ("testsuite", "testsuites"):
        raise ValueError("非 JUnit XML")
      self.root = tag
    if tag in ("system-out", "system-err"):
      self.in_log = True
    if tag == "testcase":
      self.active = attributes.get("classname")
      self.method = attributes.get("name", "")
      if self.method.endswith("()"):
        self.method = self.method[:-2]
      self.outcome = "skipped" if attributes.get("status") in ("notrun", "disabled") else "passed"
    elif self.active:
      if tag in ("failure", "error", "rerunFailure", "rerunError"):
        self.outcome = "failed"
        if self.startup:
          self.markers = set()
          self.tail = ""
          self.data(attributes.get("message", ""))
          self.tail = ""
      elif tag in ("flakyFailure", "flakyError") and self.outcome != "failed":
        self.outcome = "flaky"
      elif tag == "skipped" and self.outcome == "passed":
        self.outcome = "skipped"

  def data(self, text):
    if self.markers is not None and not self.in_log:
      chunk = self.tail + text
      self.markers.update(code for marker, code in STARTUP_MARKERS.items() if marker in chunk)
      self.tail = chunk[-OVERLAP:]

  def end(self, tag):
    if tag in ("system-out", "system-err"):
      self.in_log = False
      self.tail = ""
    if self.markers is not None and tag in ("failure", "error", "rerunFailure", "rerunError"):
      if "contextFailed" in self.markers:
        self.failures.update(self.markers - {"contextFailed"} or {"contextFailed"})
      self.markers = None
      self.tail = ""
    if tag == "testcase":
      if self.active in self.names:
        counts, methods = self.rows.setdefault(self.active, (empty_counts(), {}))
        counts[self.outcome] += 1
        if self.method in self.names[self.active]:
          methods.setdefault(self.method, empty_counts())[self.outcome] += 1
      self.active = None

  def close(self):
    return self.rows


def empty_counts():
  return dict(passed=0, failed=0, skipped=0, flaky=0)


def outcome(counts):
  status = next(key for key in ("failed", "flaky", "skipped", "passed") if counts[key])
  return "partial" if status == "skipped" and counts["passed"] else status


def read_reports(project, build, names, remaining, *, startup_since=None):
  module = project / Path(build).parent
  folders = ("target/surefire-reports", "target/failsafe-reports")
  if Path(build).name != "pom.xml":
    folders = ("build/test-results/test",)
  results = {}
  ignored = 0
  failures = set()
  scanned = 0
  if not names and startup_since is None:
    return results, ignored, remaining, failures, scanned
  for folder in folders:
    directory = module / folder
    if any((module / parent).is_symlink() for parent in [Path(folder), *Path(folder).parents]):
      ignored += 1
      continue
    for path in sorted(directory.glob("TEST-*.xml")):
      try:
        if path.is_symlink() or not path.is_file():
          ignored += 1
          continue
        stat = path.stat()
        if remaining <= 0 or stat.st_size > min(MAX_FILE, remaining):
          ignored += 1
          continue
        with path.open("rb") as stream:
          data = stream.read(min(MAX_FILE, remaining) + 1)
        remaining -= len(data)
        if remaining < 0 or len(data) > MAX_FILE:
          ignored += 1
          continue
        counts_target = Counts(names, startup_since is not None and stat.st_mtime_ns >= startup_since)
        rows = ET.fromstring(data, parser=ET.XMLParser(target=counts_target))
        if counts_target.startup:
          scanned += 1
          failures.update(counts_target.failures)
      except (ET.ParseError, ValueError, OSError, LookupError):
        ignored += 1
        continue
      for name, counts in rows.items():
        results.setdefault(name, []).append((stat.st_mtime_ns, folder, counts))
  return results, ignored, remaining, failures, scanned


def business_sources(business):
  """Include the files behind SDK injection sites and related calls, even if dispatch is unresolved."""
  traces = business.get("traces", {})
  items = list(business.get("sites", []))
  for trace in traces.get("paths", []) + traces.get("unresolved", []):
    items.append(trace)
    items.extend(trace["calls"])
  for item in items:
    if "file" in item:
      yield item["file"]
    hint = item.get("injection", {})
    yield from hint.get("configFiles", [])
    compiled = hint.get("compiled", {})
    if "file" in compiled:
      yield compiled["file"]
    for group in ("factoryComparisons", "implementationComparisons"):
      for comparison in compiled.get(group, []):
        if "file" in comparison:
          yield comparison["file"]
    for name in ("interface", "implementation"):
      if name in item:
        yield item[name]["file"]
    for candidate in item.get("candidates", []):
      yield candidate["file"]
    for factory in item.get("factories", []):
      yield factory["file"]
      if "implementation" in factory:
        yield factory["implementation"]["file"]


def input_timestamp(project, sources):
  """Use the latest input change, or unknown for missing files and excluded links."""
  latest = 0
  try:
    for source in sources:
      path = project / source
      if path.parent.is_symlink():
        return None
      info = path.lstat()
      if not S_ISREG(info.st_mode):
        return None
      latest = max(latest, info.st_mtime_ns)
  except OSError:
    return None
  return latest


def latest_result(project, matches, sources, shared_timestamp, method=None):
  if not matches:
    return {"status": "unknown"}, {}
  timestamp, folder, (counts, methods) = max(matches, key=lambda row: row[0])
  if sum(row[0] == timestamp for row in matches) > 1:
    return {"status": "ambiguous"}, {}
  if method:
    if method not in methods:
      return {"status": "unknown"}, {}
    counts = methods[method]
  status = outcome(counts)
  changed = input_timestamp(project, sources)
  if shared_timestamp is None or changed is None:
    status = "unknown"
  elif max(shared_timestamp, changed) > timestamp:
    status = "stale"
  return {"status": status, "directory": folder, "counts": counts, "matchedReports": len(matches)}, methods


def maven_inputs(project, builds):
  """Match Maven's nearest .mvn directory for each selected POM, without reading its contents."""
  for build in builds:
    if Path(build).name != "pom.xml":
      continue
    for parent in Path(build).parents:
      folder = project / parent / ".mvn"
      if folder.is_symlink():
        yield folder.relative_to(project)  # input_timestamp rejects links as unknown.
        break
      if not folder.is_dir():
        continue
      for name in ("maven.config", "jvm.config", "extensions.xml", "wrapper/maven-wrapper.properties"):
        path = folder / name
        if path.parent.is_symlink() or path.is_symlink() or path.is_file():
          yield path.relative_to(project)
      break


def gradle_inputs(project, builds):
  """Parent scripts can configure subprojects. Compare timestamps without reading property values."""
  folders = {folder for build in builds if Path(build).name != "pom.xml"
             for folder in gradle_directories(project / build, project)}
  for folder in folders:
    for name in (*SETTINGS, "build.gradle", "build.gradle.kts", "gradle.properties", "gradle.lockfile"):
      path = folder / name
      if path.is_symlink() or path.is_file():
        yield path.relative_to(project)


def flow_result(project, flow, matches, step_sources, shared_timestamp):
  """Require every reference method in the same current class report."""
  sources = {flow["file"]}
  folder = flow["module"] / "src/main/java" / flow["package"].replace(".", "/")
  for scenario, files in step_sources.items():
    sources.update(files)
    stem = template_spec(scenario, step_sources).stem
    for role in ("Controller", "Service"):
      sources.add(folder / (stem + role + ".java"))
  execution, methods = latest_result(project, matches, sources, shared_timestamp)
  if flow["fixture"] != "matched":
    execution, methods = {"status": "unknown"}, {}
  missing = set(flow["methods"]) - methods.keys()
  passed = sum(outcome(methods[name]) == "passed" for name in flow["methods"] if name in methods)
  if execution["status"] == "passed" and missing:
    execution["status"] = "partial" if passed else "unknown"
  return {"file": flow["file"], "fixture": flow["fixture"], "execution": execution,
          "expectedMethods": len(flow["methods"]), "matchedMethods": len(flow["methods"]) - len(missing),
          "passedMethods": passed if execution["status"] not in ("unknown", "stale", "ambiguous") else 0}


def attach_reports(project, builds, steps, classes, shared_inputs, starter=None, *, flows=(), routes,
                   reports_after_ms=None):
  step_sources = {}
  for step in steps:
    review = step["review"]
    sources = {call["file"] for call in review["calls"]}
    sources.update(business_sources(review.get("business", {})))
    sources.update(routes.report_inputs(step["scenario"], sources))
    step_sources[step["scenario"]] = sources
  names = {build: {} for build in builds.values()}
  for file, (name, lines) in classes.items():
    names[owner_build(file, builds)][name] = set(lines.values())
  if starter:
    startup = owner_build(starter["file"], builds)
    names[startup][STARTER_TEST] = {STARTER_METHOD}
    module = Path(startup).parent
    inputs = {starter["file"], module / "src/main/resources/application-wxjava.yaml"}
    folder = module / "src/main/java" / starter["package"].replace(".", "/")
    for stem, scenario in starter["controllers"].items():
      for role in ("Controller", "Service"):
        inputs.add(folder / (stem + role + ".java"))
      inputs.update(routes.report_inputs(scenario, [folder / (stem + "Controller.java")]))
  for flow in flows:
    flow_build = owner_build(flow["file"], builds)
    names[flow_build].setdefault(flow["class"], set()).update(flow["methods"])
  selected = builds.values()
  inputs_to_check = {*selected, *shared_inputs, *gradle_inputs(project, selected), *maven_inputs(project, selected)}
  shared_timestamp = input_timestamp(project, inputs_to_check)
  if shared_timestamp is not None and reports_after_ms is not None:
    # Require a later millisecond, even if the filesystem provides finer precision.
    shared_timestamp = max(shared_timestamp, (reports_after_ms + 1) * 1_000_000)
  reports = {}
  ignored, remaining = 0, MAX_TOTAL
  failures = set()
  scanned = 0
  startup_build = next(iter(selected), None)
  for build, methods in names.items():
    since = shared_timestamp if reports_after_ms is not None and build == startup_build else None
    reports[build], skipped, remaining, found, count = read_reports(
      project, build, methods, remaining, startup_since=since)
    scanned += count
    failures.update(found)
    ignored += skipped
  reviews = {step["scenario"]: step["review"] for step in steps}
  for flow in flows:
    matches = reports[owner_build(flow["file"], builds)].get(flow["class"], [])
    flow_sources = {name: step_sources[name] for name in flow["scenarios"]}
    result = flow_result(project, flow, matches, flow_sources, shared_timestamp)
    trigger = flow["scenarios"][0]
    review = reviews[trigger]
    review[flow["role"]] = result
    if result["execution"]["status"] != "passed":
      if flow["role"] == "checkoutTest" and trigger == "mp-oauth":
        review["pending"].append("核对公众号授权、JSAPI 下单和通知入账测试，另验跨浏览器授权、state 重放和支付 AppID")
      elif flow["role"] == "checkoutTest" and trigger == "pay-jsapi":
        review["pending"].append("核对已有 OpenID 的 JSAPI 下单和通知入账测试，另验绑定归属和并发去重")
      elif flow["role"] == "checkoutTest":
        review["pending"].append("核对登录、JSAPI 下单和通知入账测试，另验跨应用身份、订单归属和并发去重")
      elif flow["role"] == "eventIsolationTest":
        review["pending"].append("用同号订单和退款单核对共享事件表，验证多笔部分退款、乱序和重复回调")
      elif trigger == "pay-refund":
        review["pending"].append("核对申请超时后的主动对账、通知重投和幂等确认")
      elif trigger == "pay-refund-query":
        review["pending"].append("核对只读退款查询与通知存储测试，另验多笔部分退款、乱序和并发去重")
      elif trigger == "pay-order-query":
        review["pending"].append("核对只读查单和通知入账测试，另验延迟通知、交易号冲突和并发去重")
      elif trigger == "cp-oauth":
        review["pending"].append("核对企业微信网页登录到应用消息发送的流程测试。另验事件权限、应用切换和超时去重")
      elif trigger == "multi-tenant":
        review["pending"].append("核对多租户登录到手机号绑定的流程测试。另验跨租户请求、绑定变更和线程清理")
      elif trigger == "miniapp-login":
        review["pending"].append("核对登录到手机号绑定的完整流程测试。自定义实现需另验会话失效和跨应用绑定")
      else:
        review["pending"].append("核对回调到消息发送的完整流程测试。自定义实现需另验重复回调和发送失败")
  for step in steps:
    review = step["review"]
    review["ignoredReports"] = ignored
    if ignored:
      review["pending"].append("部分测试报告未读取，请确认报告格式与大小")
    sources = step_sources[step["scenario"]]
    if starter and step["scenario"] in starter["controllers"].values():
      matches = reports[startup].get(STARTER_TEST, [])
      execution, _ = latest_result(project, matches, sources | inputs, shared_timestamp, STARTER_METHOD)
      review["starterTest"] = {"file": starter["file"], "execution": execution}
      if execution["status"] != "passed":
        review["pending"].append("核对独立工程的 WxJavaStarterTest 报告并重新验证配置与装配")
    for test in review["testCandidates"]:
      name, lines = classes.get(test["file"], (None, {}))
      build = owner_build(test["file"], builds)
      if len(builds) > 1:
        test["build"] = build
      matches = reports[build].get(name, [])
      test["execution"], methods = latest_result(project, matches, sources | {test["file"]}, shared_timestamp)
      status = test["execution"]["status"]
      for method in test["methods"]:
        method["execution"] = {"status": "ambiguous" if status == "ambiguous" else "unknown"}
        row = methods.get(lines.get(method["line"]))
        if row:
          result = status if status in ("unknown", "stale") else outcome(row)
          method["execution"] = {"status": result, "counts": row}
      if not matches or status == "ambiguous":
        continue
      if any(m["execution"]["status"] == "unknown" for m in test["methods"]):
        review["pending"].append(f"核对报告是否包含目标测试方法（{test['file']}）")
      if status != "passed":
        review["pending"].append(f"核对测试类报告并重跑隔离测试（{test['file']}，{status}）")
  return {"reportsScanned": scanned,
          "failures": [{"code": code, "next": STARTUP_ADVICE[code]} for code in sorted(failures)]}
