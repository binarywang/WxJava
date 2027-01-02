"""Compare bounded review summaries. No source text, paths to findings or test names in metrics."""
from collections import Counter
import json

if __package__:
  from .business import LAUNCH_PREFIX, MESSAGE_ID_SCENARIOS, NOTIFICATION_SCENARIOS, PAY_QUERIES, RULES
  from .reuse import CHANNELS
else:
  from business import LAUNCH_PREFIX, MESSAGE_ID_SCENARIOS, NOTIFICATION_SCENARIOS, PAY_QUERIES, RULES
  from reuse import CHANNELS


def metrics(step):
  review = step["review"]
  business = review.get("business", {})
  traces = business.get("traces", {})
  candidates = review["testCandidates"]
  methods = [method for test in candidates for method in test["methods"]]
  executions = Counter(method["execution"]["status"] for method in methods)
  starter = review.get("starterTest", {}).get("execution", {}).get("status")
  gaps = {
    "unresolvedDependency": int(review["dependency"] != "resolved"),
    "missingKeys": sum(not row["location"] for row in review["configuration"]),
    "configurationChecks": len(review.get("configurationChecks", [])),
    "unconfirmedKeys": len(review.get("unconfirmedKeys", [])),
    "httpClient": int("httpClient" in review and review["httpClient"]["status"] != "classesFound"),
    "starterTest": int(starter is not None and starter != "passed"),
    "noSdkSite": int(not business.get("sites")),
    "emptyCatch": sum(item["kind"] == "emptyCatch" for item in review["exceptionMarkers"]),
    "unreadableFiles": review["unreadableFiles"],
    "ignoredReports": review["ignoredReports"],
    "truncated": int(bool(business.get("truncated") or traces.get("truncated") or review.get("testFilesTruncated") or
                          any(test["truncated"] for test in candidates))),
    "failedPreflight": int(step["preflight"]["status"] == "failed"),
    "blockedPreflight": int(step["preflight"]["status"] == "blocked"),
    "missingTests": int(not methods),
    "noAssertions": sum(not method["assertions"] for method in methods),
    "failedMethods": executions["failed"] + executions["flaky"],
    "failedClasses": sum(test["execution"]["status"] in ("failed", "flaky") for test in candidates),
    "unverifiedMethods": len(methods) - executions["passed"] - executions["failed"] - executions["flaky"],
    "injectionWarnings": sum(row["reason"] not in ("singleMatch", "noCandidates")
                             for row in review.get("injectionChecks", [])),
  }
  if step["scenario"] in CHANNELS or step["scenario"] == "pay-refund":
    gaps["callbackSource"] = review.get("callbackSourceWarnings", 0)
  if step["scenario"] in CHANNELS:
    gaps["paymentChannel"] = review.get("paymentChannelWarnings", 0)
    if step.get("template", {}).get("profitSharing"):
      gaps["profitSharing"] = review.get("profitSharingWarnings", 0)
  if step["scenario"] in PAY_QUERIES:
    gaps["queryWrites"] = review.get("queryWrites", {}).get("count", 0)
  if step["scenario"] == "pay-profit-sharing-query":
    gaps["sharingQuery"] = review.get("sharingQueryWarnings", 0)
  if step["scenario"] in LAUNCH_PREFIX:
    prefix = LAUNCH_PREFIX[step["scenario"]]
    gaps[prefix] = review.get(prefix + "Warnings", 0)
  if step["scenario"] == "multi-account":
    gaps["mpSwitchIgnored"] = review.get("mpSwitchIgnoredWarnings", 0)
    gaps["mpCleanup"] = review.get("mpCleanupWarnings", 0)
  if step["scenario"] == "multi-tenant":
    gaps["tenantLookup"] = review.get("tenantLookupWarnings", 0)
    gaps["tenantCleanup"] = review.get("tenantCleanupWarnings", 0)
  if step["scenario"] == "miniapp-phone":
    gaps["phoneOpenId"] = review.get("phoneOpenIdWarnings", 0)
  if step["scenario"] in MESSAGE_ID_SCENARIOS:
    gaps["messageIdUse"] = review.get("messageIdUseWarnings", 0)
  if step["scenario"] in NOTIFICATION_SCENARIOS:
    gaps["notificationClaim"] = review.get("notificationClaimWarnings", 0)
  for key, location in business.get("mpEncryption", {}).items():
    gaps[key] = int(location is None)
  if "authorization" in business:
    gaps["missingAuthorizationUrl"] = int(not business["authorization"]["sites"])
    if business["authorization"]["truncated"]:
      gaps["truncated"] = 1
    gaps["oauthState"] = review.get("oauthStateWarnings", 0)
  evidence = {"compiled": int(step["preflight"]["status"] == "compiled"), "passedMethods": executions["passed"],
              "starterTestPassed": int(starter == "passed")}
  for prefix in ("flow", "eventIsolation", "checkout"):
    key = prefix + "Test"
    if key in review:
      gaps[key] = int(review[key]["execution"]["status"] != "passed")
      evidence[prefix + "MethodsPassed"] = review[key]["passedMethods"]
  for check in RULES.get(step["scenario"], (None, ()))[1]:
    evidence["assertion." + check.id] = sum(any(check.id in assertion["checks"] for assertion in method["assertions"])
                                           for method in methods)
  return {"gaps": gaps, "evidence": evidence, "sdkVersions": step["compatibility"]["sdkVersions"]}


def snapshot(plan, builds, answers, verify, compare):
  scope = {"topic": plan["topic"], "answers": answers, "builds": list(builds),
           "verify": verify, "compareQualifiers": compare}
  if any(step.get("template", {}).get("mpEncrypted") for step in plan["steps"]):
    # Preserve the scope of snapshots created before the encrypted reply wizard option.
    scope.update(topic="mp-message", answers={}, mpEncrypted=True)
  if "reportsAfterMs" in plan:
    scope["reportsAfterRunStart"] = True
  return {"format": 1, "scope": scope,
          "indexVersion": plan["indexVersion"], "scenarios": {s["scenario"]: metrics(s) for s in plan["steps"]}}


def compare_snapshots(before, after):
  """Only emit known metric keys. Reject missing data rather than treating it as a zero."""
  if (not isinstance(before, dict) or set(before) != set(after) or before.get("format") != 1 or
      before.get("scope") != after["scope"] or not isinstance(before.get("scenarios"), dict) or
      before["scenarios"].keys() != after["scenarios"].keys()):
    raise ValueError("验收快照格式或范围不同，请保持场景、答案、模块和检查选项一致")
  regressions, improvements, remaining, versions = [], [], [], []
  for index, (name, row) in enumerate(after["scenarios"].items()):
    old = before["scenarios"][name]
    if not isinstance(old, dict) or set(old) != set(row) or not isinstance(old["sdkVersions"], list):
      raise ValueError("场景快照不完整")
    if old["sdkVersions"] != row["sdkVersions"]:
      versions.append(name)
    for group in ("gaps", "evidence"):
      if not isinstance(old[group], dict) or set(old[group]) != set(row[group]):
        raise ValueError("验收指标不同，请使用同版工具重新生成快照")
      for key, value in row[group].items():
        previous = old[group][key]
        if type(previous) is not int or previous < 0:
          raise ValueError("快照计数无效")
        item = {"scenario": name, "metric": key, "before": previous, "after": value, "at": f"/steps/{index}/review"}
        if previous != value:
          target = regressions if (value > previous) == (group == "gaps") else improvements
          target.append(item)
        if group == "gaps" and value:
          remaining.append(item)
  index_changed = before["indexVersion"] != after["indexVersion"]
  status = "review" if remaining or versions or index_changed else "noRegression"
  return {"status": "regression" if regressions else status, "regressions": regressions,
          "improvements": improvements, "remaining": remaining, "sdkChanges": versions, "indexChanged": index_changed}


def load_snapshot(path):
  if path.is_symlink() or not path.is_file():
    raise ValueError("基线必须为已有的快照文件")
  with path.open("rb") as stream:
    raw = stream.read(1024 * 1024 + 1)
  if len(raw) > 1024 * 1024:
    raise ValueError("验收快照过大")
  try:
    data = json.loads(raw)
  except (ValueError, RecursionError) as error:
    raise ValueError("验收快照不是有效 JSON") from error
  if not isinstance(data, dict):
    raise ValueError("验收快照应为 JSON 对象")
  return data


def acceptance(result):
  """Collect actionable offline evidence gaps without treating missing reports as passes."""
  issues = []

  def add(scope, codes, action):
    if codes:
      issues.append({"scope": scope, "checks": sorted(codes), "action": action})

  for failure in result.get("startupReview", {}).get("failures", []):
    add("startup", [failure["code"]], failure["next"])
  if "reportsAfterMs" not in result:
    add("project", ["reportWindow"], "运行测试前记录 Unix 毫秒时间戳，再用 --reports-after-ms 核对本次报告")
  for project in [result["project"], *result.get("includedProjects", [])]:
    add(project["build"], {f["code"] for f in project.get("findings", [])},
        "按 doctor 的文件和行号核对依赖版本、配置及 Bean 注册条件")
  for step in result["steps"]:
    name = step["scenario"]
    row = metrics(step)
    gaps = {key for key, count in row["gaps"].items() if count}
    if not row["evidence"]["compiled"]:
      gaps.add("preflight")
    for keys, action in (
        ({"preflight", "blockedPreflight", "failedPreflight", "unresolvedDependency", "httpClient"},
         "重新导出启动模块 classpath，核对 SDK 和 HTTP 客户端，使用 --verify 预检"),
        ({"missingKeys", "configurationChecks", "unconfirmedKeys", "injectionWarnings", "starterTest"},
         "核实生效配置和注入候选，补齐启动装配测试"),
        ({"missingTests", "noAssertions", "failedMethods", "failedClasses", "unverifiedMethods",
          "ignoredReports", "flowTest", "eventIsolationTest", "checkoutTest"},
         "补充成功和失败路径断言，修复失败测试并重新运行目标模块")):
      add(name, gaps & keys, action)
      gaps -= keys
    add(name, gaps, "检查该场景 review 中的调用位置、业务规则及未读文件，修复后复查")
  return {"status": "review" if issues or not result["steps"] else "passed", "issues": issues}
