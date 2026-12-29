"""Exercise only this checkout's exported templates in fresh Maven projects with pinned releases."""
import argparse
from collections import Counter
import hashlib
import json
import re
import os
import shlex
from pathlib import Path
import subprocess
import sys
import tempfile
import xml.etree.ElementTree as ET

from acceptance import metrics
from check import require
from local_sdk import LocalSdk
from plan import ROOT, plan
from templates import ALL_TEMPLATES, FLOW_CASES, NATIVE_TEMPLATES, PAYMENT_DELIVERIES, SINGLE_ACCOUNT_TEMPLATES
from templates import compose, export_template, flow_role, template_spec

SDK = "4.8.7.B"
ISOLATED_PACKAGE = "com.shop.wechat"
FLOWS = {"+".join(required): phrase for required, _, phrase in FLOW_CASES}
FLOWS.update({f"pay-notify+pay-refund-notify+{delivery}": f"支付和退款回调后发送{label}"
              for delivery, _, label in PAYMENT_DELIVERIES})


def flow_tests(selection):
  selected = set(selection)
  return [(required[0], test) for required, test, _ in FLOW_CASES if selected.issuperset(required)]


def flow_answers(name):
  if "pay-jsapi" in name.split("+"):
    return {"merchant": "direct", "refund": "no", "sharing": "no"}
  return {}


def flow_fields(name):
  selection = name.split("+")
  tests = [test for _, test in flow_tests(selection)]
  # Preserve the original single-test field for two-step reports.
  evidence = {"flowTest": tests[0]} if len(selection) == 2 else {"flowTests": tests}
  return {"flow": name, "scenarios": selection, **evidence}


def flow_selection(result, expected):
  """Reject ambiguous routes and plans that suggest a different or incomplete export."""
  steps = result.get("steps", [])
  require([step.get("scenario") for step in steps] == expected, f"Expected ordered flow {expected}")
  require(all(step.get("template", {}).get("scenarios") == expected for step in steps),
          f"Missing or inconsistent combined template for {expected}")
  return steps[0]["template"]["scenarios"]


def plan_flow(name):
  return flow_selection(plan(ROOT, None, None, FLOWS[name], flow_answers(name)), name.split("+"))


def maven(project, profile, offline):
  env = os.environ.copy()
  java = "JAVA17_HOME" if profile else "JAVA_HOME"
  require(env.get(java), f"Set {java} before verifying the standalone project")
  env["JAVA_HOME"] = env[java]
  env["PATH"] = str(Path(env[java]) / "bin") + os.pathsep + env["PATH"]
  args = [os.getenv("MVN", "./mvnw"), "-B", "-ntp", "-f", project / "pom.xml"]
  if offline:
    args.append("-o")
  if profile:
    args.append("-Pboot3")
  return args, env


def passed_tests(project):
  """TestNG can group multiple classes in TEST-TestSuite.xml."""
  passed = Counter()
  for report in (project / "target/surefire-reports").glob("TEST-*.xml"):
    for case in ET.parse(report).iter("testcase"):
      require(not any(case.find(tag) is not None for tag in ("skipped", "failure", "error")), "Test did not pass")
      passed[case.get("classname")] += 1
  return passed


def check_web_reference(offline):
  """Run Maven only on our own WebLogin reference, never on an Agent submission."""
  from evaluate import WEB, prepare

  with tempfile.TemporaryDirectory() as tmp:
    folder = Path(tmp) / "reference"
    prepare(folder, solved=True, cases=[WEB])
    project = folder / WEB
    args, env = maven(project, False, offline)
    subprocess.run([*args, f"-Dwxjava.version={SDK}", "test"], cwd=ROOT, check=True, env=env, timeout=300)
    passed = passed_tests(project)
    require(set(passed) == {"example.wxjava.MiniappLoginTest"} and sum(passed.values()) >= 2,
            "WebLogin reference must run only the task's MockMvc tests")
    print(f"WebLogin reference: {sum(passed.values())} tests OK", flush=True)


def check_exported_context(profile, offline, framework, *, selection=None, version=SDK):
  """Run exactly the files available to users without adding any evaluation fixtures."""
  selection = selection or {
    (False, "testng"): ["miniapp-login", "miniapp-subscribe"],
    (False, "junit5"): ["mp-oauth"],  # The complete export also tests callbacks with a token.
    (True, "testng"): ["pay-jsapi", "pay-order-query", "pay-notify", "pay-refund", "pay-refund-query", "pay-refund-notify"],
    (True, "junit5"): ["cp-oauth", "cp-message"],
  }[profile, framework]
  with tempfile.TemporaryDirectory() as tmp:
    project = Path(tmp) / "export"
    export = compose(ROOT, selection, maven_sdk=version, test_framework=framework)
    export_template(export, project)
    args, env = maven(project, profile, offline)
    env.update(WX_MP_APP_ID="ignored", WX_MA_APP_ID="ignored", WX_CP_AGENT_ID="ignored", WX_PAY_MCH_ID="ignored")
    subprocess.run([*args, "test"], cwd=ROOT, check=True, env=env, timeout=300)
    passed = passed_tests(project)
    require(passed[export["maven"]["starterTest"]] == 1, "Exported Starter test did not run exactly once")
    for name in selection:
      stem = template_spec(name, selection).stem
      require(passed[f"example.wxjava.{stem}Test"] >= 2, f"{name}: missing MockMvc tests")
      step, = plan(ROOT, project, None, name, {}, review=True)["steps"]
      require(step["review"]["starterTest"]["execution"]["status"] == "passed",
              f"{name}: review missed the exported Starter test")
    print(f"Exported Starter: {version}, {framework}, {', '.join(selection)}, {sum(passed.values())} tests OK", flush=True)


def check_context(profile, offline):
  """Start the exported application with only the two relevant Starters and no web listener."""
  with tempfile.TemporaryDirectory() as tmp:
    project = Path(tmp) / "starter"
    export = compose(ROOT, ["miniapp-login", "mp-message"], maven_sdk=SDK, test_framework="testng")
    export_template(export, project)
    for name in ("ShopApplication", "Sessions", "wxjava/SessionBridge", "StarterContextTest"):
      scope = "test" if name.endswith("Test") else "main"
      source = Path(__file__).with_name("evaluation") / (Path(name).name + ".java")
      (project / f"src/{scope}/java/example/{name}.java").write_bytes(source.read_bytes())
    args, env = maven(project, profile, offline)
    cp = project / "target/runtime.txt"
    subprocess.run([*args, "-Dtest=StarterContextTest", "test",
                    "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                    "-DincludeScope=runtime", f"-Dmdep.outputFile={cp}"], cwd=ROOT, check=True, env=env, timeout=300)
    sdk = LocalSdk(cp)
    require(not sdk.test_frameworks, "Expected the runtime classpath without test dependencies")
    for name in ("miniapp-login", "mp-message"):
      dependency, = plan(ROOT, project, sdk, name, {})["dependencies"]
      client = dependency["httpClient"]
      require(client["source"] == "profile" and client["status"] == "classesFound",
              f"{name}: HTTP client check does not match the running Starter")
    require(passed_tests(project)["example.StarterContextTest"] == 1, "Real Starter context test did not pass")


def test_count(folder, test):
  source = ROOT / f"docs/ai/templates/{folder}/{test}.java"
  return sum(line.strip() == "@Test" for line in source.read_text(encoding="utf-8").splitlines())


def export_digest(files, target, framework):
  inputs = sorted((row["path"], row["content"]) for row in files)
  data = json.dumps([SDK, target, framework, inputs], ensure_ascii=False, separators=(",", ":"))
  return hashlib.sha256(data.encode("utf-8")).hexdigest()


def check(profile, offline, framework, scenarios, miniapp_mode=None, java_package=None, mp_encrypted=False):
  boot = "3.2.5" if profile else "2.5.15"
  with tempfile.TemporaryDirectory() as tmp:
    project = Path(tmp) / "mockmvc"
    cli = [sys.executable, "-B", "scripts/ai-docs/wxjava.py"]
    command = [*cli, "template", *scenarios, "--maven-sdk", SDK, "--test-framework", framework, "--dest", project]
    package = java_package or "example.wxjava"
    package_args = ["--java-package", package] if java_package else []
    if mp_encrypted:
      package_args.append("--mp-encrypted")
    command.extend(package_args)
    if miniapp_mode:
      command.extend(["--miniapp-mode", miniapp_mode])
    export = json.loads(subprocess.check_output(command, cwd=ROOT))
    files = ({"path": path.relative_to(project).as_posix(), "content": path.read_text(encoding="utf-8")}
             for path in project.rglob("*") if path.is_file())
    digest = export_digest(files, 17 if profile else 8, framework)
    cp = project / "target/classpath.txt"
    args, env = maven(project, profile, offline)
    subprocess.run([*args, "test", "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                    f"-Dmdep.outputFile={cp}"], cwd=ROOT, check=True, env=env, timeout=300)
    sdk = LocalSdk(cp)
    require(not sdk.duplicates and not sdk.missing, "Incomplete or ambiguous classpath")
    require({item["version"] for item in sdk.artifacts} == {SDK}, "Wrong SDK version")
    require(sdk.test_frameworks == {framework}, "Wrong test framework")
    starters = export["starters"] if "starters" in export else [export["starter"]]
    require(set(starters + export.get("sdks", [])) <= {item["artifact"] for item in sdk.artifacts}, "Missing WxJava dependency")
    native = scenarios[0] in NATIVE_TEMPLATES
    jars = {Path(jar).name for jar in sdk.jars}
    if native:
      require(not starters and not any(jar.startswith("spring-boot-") for jar in jars), "Unexpected Starter")
    else:
      require(f"spring-boot-{boot}.jar" in jars, "Wrong Spring Boot version")
    selection = ["--test-framework", "auto", "--classpath-file", cp, *package_args]
    preview = json.loads(subprocess.check_output([*cli, "template", *scenarios, "--maven-sdk", "auto", *selection],
                                                 cwd=ROOT, env=env))
    for row in preview["files"]:
      require(row["content"] == (project / row["path"]).read_text(encoding="utf-8"), "Automatic export differs")
    report = json.loads(subprocess.check_output([*cli, "preflight", *scenarios, "--template", "all", *selection],
                                                cwd=ROOT, env=env))
    require(report.get("scenarios", [report["scenario"]]) == scenarios, "Preflight did not cover the exported selection")
    require(report["status"] == "compiled" and report["testFramework"] == framework, "Wrong preflight selection")
    if mp_encrypted:
      require(all(row.get("mpEncrypted") for row in (export, preview, report)), "Missing encrypted mode")
    if java_package:
      require(export["javaPackage"] == preview["javaPackage"] == report["javaPackage"] == package, "Package mismatch")
    passed = passed_tests(project)
    if not native:
      require(passed[export["maven"]["starterTest"]] == 1, "Combined Starter test did not run exactly once")
    if {"mp-oauth", "pay-jsapi", "pay-notify"} <= set(scenarios):
      checkout = ["mp-oauth", "pay-jsapi", "pay-notify"]
      flow_selection(plan(ROOT, project, sdk, "公众号网页授权后下单支付", flow_answers("+".join(checkout)), review=True), checkout)
    for name, phrase in FLOWS.items():
      expected = name.split("+")
      if not set(expected) <= set(scenarios):
        continue
      # Each callback/delivery pair is already checked separately in larger exports.
      if len(flow_tests(expected)) > 1 and expected != scenarios:
        continue
      result = plan(ROOT, project, sdk, phrase, flow_answers(name), review=True)
      flow_selection(result, expected)
      reviews = {step["scenario"]: step["review"] for step in result["steps"]}
      for trigger, test in flow_tests(expected):
        require(passed[f"{package}.{test}"] == 4, f"{name}: missing {test}")
        flow = reviews[trigger].get(flow_role(test))
        require(flow and flow["file"].endswith(f"/{test}.java") and flow["fixture"] == "matched"
                and flow["execution"]["status"] == "passed" and flow["passedMethods"] == 4,
                f"{test}: incomplete flow evidence {flow}")
    for name in scenarios:
      spec = template_spec(name, scenarios, miniapp_mode)
      stem = spec.stem
      suffix = "Service" if native else "Controller"
      bytecode = project / "target/classes" / package.replace(".", "/") / f"{stem}{suffix}.class"
      require(int.from_bytes(bytecode.read_bytes()[6:8], "big") == (61 if profile else 52), "Unexpected Java target")
      expected = test_count(spec.folder, stem + "Test")
      require(passed[f"{package}.{stem}Test"] == expected >= 2, f"{name}: incorrect test count")
      secure_callback = mp_encrypted and name == "mp-message"
      answers = {}
      if secure_callback:
        question = plan(ROOT, project, sdk, name, {})
        require(question.get("id") == "direction" and set(question["choices"]) == {"reply", "encrypted-reply"},
                "Expected callback mode clarification for existing AES configuration")
        answers = {**question["answers"], question["id"]: "encrypted-reply"}
      step, = plan(ROOT, project, sdk, name, answers, review=True)["steps"]
      if secure_callback:
        require(step["template"].get("mpEncrypted") and not step["examples"], "Unexpected plaintext guidance")
      if not native:
        require(step["review"]["starterTest"]["execution"]["status"] == "passed",
                f"{name}: missing combined Starter execution evidence")
      gaps = metrics(step)["gaps"]
      require(not any(gaps.values()), f"{name}: standalone project review failed {gaps}")
    platform = "Native Java" if native else f"Spring Boot {boot}"
    print(f"{platform}, WxJava {SDK}, {framework}: {len(scenarios)} templates, "
          f"{sum(passed.values())} tests OK", flush=True)
    return sum(passed.values()), digest


def isolated(scenarios, target, framework, offline, report):
  """Run each CLI export in a fresh project. Keep partial results if interrupted."""
  failures = 0
  for scenario in scenarios:
    print(f"Checking {scenario} (Java {target}, {framework})", flush=True)
    row = {"javaTarget": target, "testFramework": framework, "sdkVersion": SDK}
    try:
      if scenario in FLOWS:
        row.update(flow_fields(scenario))
        selection = plan_flow(scenario)
      else:
        row["scenario"] = scenario
        selection = [scenario]
      count, digest = check(target == 17, offline, framework, selection, java_package=ISOLATED_PACKAGE)
    except (OSError, ValueError, subprocess.SubprocessError, ET.ParseError) as error:
      failures += 1
      print(f"{scenario}: {error}", file=sys.stderr, flush=True)
      row.update(status="failed", error=type(error).__name__)
    else:
      row.update(status="passed", tests=count, exportSha256=digest)
    if report:
      print(json.dumps(row), file=report, flush=True)
  print(f"Java {target}, {framework}: {len(scenarios) - failures}/{len(scenarios)} isolated projects passed")
  return failures


def isolated_selection(options):
  flows = options.flow
  if flows:
    require("all" not in flows or flows == ["all"], "Use --flow all alone")
    scenarios = list(FLOWS) if flows == ["all"] else flows
  else:
    scenarios = options.case or list(ALL_TEMPLATES)
  require(len(scenarios) == len(set(scenarios)), "Duplicate scenario or flow")
  targets = [options.java_target] if options.java_target else [8, 17]
  frameworks = [options.test_framework] if options.test_framework else ["testng", "junit5"]
  return scenarios, targets, frameworks


def run_isolated(options):
  scenarios, targets, frameworks = isolated_selection(options)
  for target in targets:
    key = "JAVA_HOME" if target == 8 else "JAVA17_HOME"
    require(os.environ.get(key), f"Set {key} before verifying the standalone project")
  report = options.report.open("x", encoding="utf-8") if options.report else None
  try:
    failures = sum(isolated(scenarios, target, framework, options.offline, report)
                   for target in targets for framework in frameworks)
  finally:
    if report:
      report.close()
  return 1 if failures else 0


def expected_tests(name):
  selection = name.split("+")
  count = 0 if name in NATIVE_TEMPLATES else 1  # Starter assembly
  for item in selection:
    spec = template_spec(item, selection)
    count += test_count(spec.folder, spec.stem + "Test")
  for _, test in flow_tests(selection):
    count += test_count("flows", test)
  return count


def unique_fields(pairs):
  row = dict(pairs)
  require(len(row) == len(pairs), "Duplicate JSON field")
  return row


def audit_row(row, counts):
  """Validate a runner record without echoing untrusted values into retry commands."""
  require(isinstance(row, dict), "object")
  target, framework = row.get("javaTarget"), row.get("testFramework")
  require(type(target) is int and target in (8, 17) and framework in ("testng", "junit5"), "environment")
  require(row.get("sdkVersion") == SDK, "sdkVersion")
  name = row.get("flow", row.get("scenario"))
  require(isinstance(name, str) and name in counts, "selection")
  fields = {"javaTarget", "testFramework", "sdkVersion", "status"}
  if name in FLOWS:
    expected = flow_fields(name)
    fields.update(expected)
    require(all(row.get(key) == value for key, value in expected.items()), "flow")
  else:
    fields.add("scenario")
  if row.get("status") == "passed":
    if "exportSha256" in row:
      fields.add("exportSha256")
      digest = row["exportSha256"]
      require(isinstance(digest, str) and re.fullmatch("[0-9a-f]{64}", digest), "exportSha256")
    require(row.keys() == fields | {"tests"} and type(row["tests"]) is int and row["tests"] == counts[name], "tests")
  else:
    require(row.get("status") == "failed" and row.keys() == fields | {"error"}
            and isinstance(row["error"], str) and row["error"], "status")
  return (target, framework, name), row["status"]


def current_digest(key):
  target, framework, name = key
  selection = name.split("+")
  current = compose(ROOT, selection, maven_sdk=SDK, test_framework=framework, java_package=ISOLATED_PACKAGE)
  return export_digest(current["files"], target, framework)


def audit(options):
  """Check coverage against the requested matrix, never inferring scope from the input rows."""
  scenarios, targets, frameworks = isolated_selection(options)
  counts = {name: expected_tests(name) for name in scenarios}
  matrix = {(target, framework, name): "missing" for target in targets for framework in frameworks for name in scenarios}
  invalid = []
  for index, path in enumerate(options.audit, 1):
    with path.open("rb") as stream:
      for number, line in enumerate(stream, 1):
        try:
          row = json.loads(line.decode("utf-8"), object_pairs_hook=unique_fields)
        except (ValueError, RecursionError):
          invalid.append({"input": index, "line": number, "reason": "json"})
          continue
        try:
          key, status = audit_row(row, counts)
          require(key in matrix, "selection")
        except ValueError as error:
          invalid.append({"input": index, "line": number, "reason": str(error)})
        else:
          if matrix[key] != "missing":
            status = "duplicate"
          elif status == "passed":
            if "exportSha256" not in row:
              status = "unverified"
            elif row["exportSha256"] != current_digest(key):
              status = "stale"
          matrix[key] = status
  issues = []
  tests = 0
  routes = {}
  for (target, framework, name), status in matrix.items():
    if status == "passed" or (status == "unverified" and not options.require_current):
      # The export digest cannot detect a planner regression. Replay each built-in phrase once.
      if name in FLOWS and name not in routes:
        try:
          plan_flow(name)
        except ValueError:
          routes[name] = False
        else:
          routes[name] = True
      if routes.get(name, True):
        tests += counts[name]
        continue
      status = "routing"
    flag, field = ("--flow", "flow") if name in FLOWS else ("--case", "scenario")
    command = ["python3", "-B", "scripts/ai-docs/check_standalone.py", "--isolated", flag, name,
               "--java-target", str(target), "--test-framework", framework]
    if options.offline:
      command.append("--offline")
    issue = {"reason": status, "javaTarget": target, "testFramework": framework,
             field: name, "retry": shlex.join(command)}
    if status == "routing":
      replay = ["python3", "-B", "scripts/ai-docs/wxjava.py", "plan", FLOWS[name]]
      if flow_answers(name):
        replay.extend(["--answers", json.dumps(flow_answers(name))])
      issue["replay"] = shlex.join(replay)
    issues.append(issue)
  return {"status": "failed" if issues or invalid else "passed", "sdkVersion": SDK,
          "expected": len(matrix), "passed": len(matrix) - len(issues), "tests": tests,
          "legacy": list(matrix.values()).count("unverified"), "issues": issues, "invalidRows": invalid}


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  parser.add_argument("--offline", action="store_true", help="Use only the local Maven cache")
  parser.add_argument("--test-framework", choices=("testng", "junit5"), help="Limit to one framework")
  parser.add_argument("--isolated", action="store_true", help="Check each scenario in its own Maven project")
  group = parser.add_mutually_exclusive_group()
  group.add_argument("--case", choices=sorted(ALL_TEMPLATES), action="append", help="Limit isolated checks (repeatable)")
  group.add_argument("--flow", choices=["all", *sorted(FLOWS)], action="append",
                     help="Check a registered flow per project (repeatable), or all flows")
  parser.add_argument("--java-target", choices=(8, 17), type=int, help="Limit isolated checks to one bytecode target")
  output = parser.add_mutually_exclusive_group()
  output.add_argument("--report", type=Path, help="Write isolated results as JSON Lines to a new file")
  output.add_argument("--audit", type=Path, nargs="+", help="Check existing JSON Lines reports without running Maven")
  parser.add_argument("--require-current", action="store_true", help="Reject reports without export digests")
  options = parser.parse_args()
  if options.require_current and not options.audit:
    parser.error("--require-current requires --audit")
  if options.isolated:
    try:
      if options.audit:
        result = audit(options)
        print(json.dumps(result))
        sys.exit(0 if result["status"] == "passed" else 1)
      sys.exit(run_isolated(options))
    except (ValueError, OSError) as error:
      parser.error(str(error))
  if options.case or options.flow or options.java_target or options.report or options.audit:
    parser.error("--case, --flow, --java-target, --report and --audit require --isolated")
  if options.test_framework != "junit5":
    check_web_reference(options.offline)
    check_exported_context(False, options.offline, "testng", selection=["website-login"])
    check_exported_context(False, options.offline, "testng", selection=["cp-oauth", "cp-message"], version="4.8.0")
    check_exported_context(False, options.offline, "testng", selection=["multi-tenant"], version="4.8.0")
    check_exported_context(False, options.offline, "testng", selection=["mp-template", "mp-subscribe"], version="4.8.0")
    for channel in ("pay-jsapi", "pay-app"):
      check_exported_context(False, options.offline, "testng", selection=[channel], version="4.8.0")
    for channel in ("pay-native", "pay-h5", "pay-app"):
      check_exported_context(False, options.offline, "testng", selection=[channel, "pay-order-query", "pay-notify"])
  for boot3 in (False, True):
    for selected in ([options.test_framework] if options.test_framework else ("testng", "junit5")):
      for scenario in NATIVE_TEMPLATES:
        check(boot3, options.offline, selected, [scenario], java_package="com.shop.wechat")
      check(boot3, options.offline, selected, SINGLE_ACCOUNT_TEMPLATES)
      check(boot3, options.offline, selected, ["mp-message"], mp_encrypted=True, java_package="com.shop.wechat")
      check(boot3, options.offline, selected, ["multi-tenant", "miniapp-phone"])
      check(boot3, options.offline, selected, ["miniapp-phone"], miniapp_mode="multi")
      check(boot3, options.offline, selected, ["pay-notify", "pay-refund-notify", "miniapp-subscribe"],
            java_package="com.shop.wechat")
      check_exported_context(boot3, options.offline, selected)
    if options.test_framework != "junit5":
      check_context(boot3, options.offline)
