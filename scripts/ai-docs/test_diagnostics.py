import json
import os
from pathlib import Path
import tempfile
import unittest

from doctor import diagnose
from evaluate import CASES, CONFIG, JAVA, compare_reports, grade, prepare, report


class DiagnosticsTest(unittest.TestCase):
  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name) / "cases"
    prepare(self.root, True)

  def test_reference_builds(self):
    report = diagnose(self.root)
    modules = {p["build"].split("/")[0]: p for p in report["projects"]}
    self.assertEqual(set(modules), set(CASES))
    self.assertEqual(modules["multi"]["modules"], {"miniapp": ["multi"]})
    self.assertEqual(modules["boot3"]["java"], "17")
    self.assertEqual(modules["boot2"]["frameworks"], {"spring-boot": "2.5.15"})
    self.assertEqual(modules["solon"]["frameworks"], {"solon": "3.2.0"})
    self.assertEqual(modules["gradle"]["modules"], {"miniapp": ["sdk"]})
    self.assertEqual(modules["pay-jsapi"]["modules"], {"pay": ["sdk"]})
    self.assertEqual(modules["multi-account"]["modules"], {"mp": ["sdk"]})
    self.assertFalse(any(p["findings"] for p in modules.values()))

  def test_diagnose_without_printing_values_or_writing(self):
    module = self.root / "boot2"
    (module / "application-dev.yml").write_text("wx:\n  ma:\n    secret: never-print-me\n")
    (module / JAVA / "Old.java").write_text(
      "WxMaService ma = new WxMaServiceImpl();\nma.getUserService().getPhoneNoInfo(code);\n")
    (module / "target").mkdir()
    (module / "target/application.properties").write_text("wx.ma.app-id=test")
    before = {p: p.read_bytes() for p in module.rglob("*") if p.is_file()}
    report = diagnose(module)
    self.assertNotIn("never-print-me", json.dumps(report))
    self.assertCountEqual([f["code"] for f in report["projects"][0]["findings"]],
                          ["manual_service_with_starter", "deprecated_in_index", "miniapp_prefix_mismatch"])
    self.assertEqual(before, {p: p.read_bytes() for p in module.rglob("*") if p.is_file()})

  def test_mixed_and_unresolved(self):
    build = self.root / "gradle/build.gradle"
    build.write_text(build.read_text() + '''
implementation("com.github.binarywang:wx-java-miniapp-multi-spring-boot-starter:1.0")
implementation("com.github.binarywang:wx-java-miniapp-spring-boot-starter:$version")
''')
    result = diagnose(build.parent)["projects"][0]
    self.assertEqual(result["dependencies"][-1]["version"], None)
    self.assertCountEqual([f["code"] for f in result["findings"]],
                          ["mixed_account_modes", "mixed_declared_versions"])

  def test_changed_scope_and_dependency(self):
    project = self.root / "java"
    build = project / "pom.xml"
    build.write_text(build.read_text().replace("weixin-java-miniapp", "weixin-java-mp"))
    (project / JAVA / "Sessions.java").write_text("changed")
    result = grade(self.root, "java", None)
    self.assertFalse(result["scope"])
    self.assertFalse(result["dependencies"])
    self.assertEqual(result["compile"], "not_run")

  def test_reject_incorrect_candidate(self):
    adapter = self.root / "java" / JAVA / "LoginAdapter.java"
    adapter.write_text(adapter.read_text().replace("service.getWxMaConfig().getAppid()", '"constant"'))
    result = grade(self.root, "java", os.environ["JAVA_HOME"])
    self.assertEqual(result["compile"], "pass")
    self.assertEqual(result["behavior"], "fail")
    self.assertEqual(result["diagnostics"][0]["file"], "LoginAcceptance.java")
    self.assertEqual(result["diagnostics"][0]["stage"], "behavior")
    self.assertGreater(result["diagnostics"][0]["line"], 0)
    self.assertNotIn("constant", json.dumps(result))
    adapter.write_text(adapter.read_text().replace("getSessionInfo(", "notAnApi("))
    result = grade(self.root, "java", os.environ["JAVA_HOME"])
    self.assertEqual(result["compile"], "fail")
    self.assertEqual(result["behavior"], "not_run")
    failure, = result["diagnostics"]
    self.assertEqual(failure["file"], "LoginAdapter.java")
    self.assertTrue(failure["code"].startswith("compiler.err."))
    self.assertIn("notAnApi(", adapter.read_text().splitlines()[failure["line"] - 1])
    self.assertNotIn("notAnApi", json.dumps(result))
    self.assertNotIn(str(self.root), json.dumps(result))

  def test_configuration_mistakes(self):
    for case, correct, broken in (("boot2", "wx.miniapp.", "wx.ma."),
                                  ("multi", "WX_NORTH_SECRET", "WX_SOUTH_SECRET")):
      with self.subTest(case=case):
        config = self.root / case / CONFIG
        source = config.read_text()
        self.assertIn(correct, source)
        config.write_text(source.replace(correct, broken))
        result = grade(self.root, case, os.environ["JAVA_HOME"])
        self.assertTrue(result["dependencies"] and result["scope"])
        self.assertEqual(result["compile"], "pass")
        self.assertEqual(result["configuration"], "fail")
        self.assertEqual(result["behavior"], "pass")
        self.assertEqual(result["diagnostics"][0]["stage"], "configuration")
        self.assertIn("application.properties", result["diagnostics"][0]["next"])
        self.assertNotIn(broken, json.dumps(result))
        self.assertEqual(report([result], "candidate")["passed"], 0)

  def test_regression_comparison(self):
    passed = dict(case="java", dependencies=True, scope=True, compile="pass", configuration="not_required",
                  behavior="pass")
    failed = dict(passed, case="pay-refund", behavior="fail")
    original = report([passed, failed], "candidate")
    changed = report([dict(failed, behavior="pass"), dict(passed, compile="fail", behavior="not_run")], "candidate")
    self.assertEqual(changed["passRate"], 0.5)
    diff = compare_reports(original, changed)
    self.assertEqual(diff["regressions"], ["java"])
    self.assertEqual(diff["improvements"], ["pay-refund"])
    self.assertEqual(diff["passRateDelta"], 0)
    for invalid in [report([passed], "candidate"), dict(original, kind="reference"),
                    dict(original, sdkVersion="0.0.0"), dict(original, passed=2)]:
      with self.assertRaises(ValueError):
        compare_reports(original, invalid)

  def test_comparison_rejects_malformed_results(self):
    row = dict(case="java", dependencies=True, scope=True, compile="pass", behavior="pass",
               configuration="not_required")
    valid = report([row], "candidate")
    for invalid in [dict(valid, total=True), dict(valid, format=True), dict(valid, passed=True),
                    report([dict(row, dependencies="false")], "candidate"),
                    report([dict(row, scope=1)], "candidate"),
                    report([dict(row, compile="not_run")], "candidate"),
                    report([dict(row, behavior="unknown")], "candidate"),
                    report([dict(row, configuration="pass")], "candidate"),
                    dict(valid, results=[dict(row, **{"pass": 1})])]:
      with self.subTest(invalid=invalid), self.assertRaises(ValueError):
        compare_reports(valid, invalid)

  def test_prepare_only_exposes_the_task_and_existing_components(self):
    trial = self.root.parent / "trial"
    prepare(trial, cases=["pay-notify", "multi-account"])
    self.assertEqual({path.name for path in trial.iterdir()}, {"pay-notify", "multi-account"})
    self.assertEqual([p.name for p in trial.rglob("*.java")], ["Order.java"])
    for project in trial.iterdir():
      self.assertNotIn("com.github.binarywang", (project / "pom.xml").read_text())
      self.assertNotIn("Acceptance", (project / "TASK.md").read_text())
    with self.assertRaises(FileExistsError):
      prepare(trial)

  def test_business_exercises_reject_compilable_mistakes(self):
    mistakes = [
      ("pay-jsapi", "Checkout", "amount.setTotal(order.cents)", "amount.setTotal(order.cents / 100)"),
      ("pay-notify", "Notify", "order.credit(tx)", "true"),
      ("pay-refund", "Refund", "return false;", "return refund.confirm();"),
      ("mp-message", "Message", ".toUser(in.getFromUser())", ".toUser(in.getToUser())"),
      ("multi-account", "Account", "WxMpConfigStorageHolder.remove();", ""),
    ]
    for case, name, correct, broken in mistakes:
      with self.subTest(case=case):
        adapter = self.root / case / JAVA / (name + "Adapter.java")
        source = adapter.read_text()
        self.assertIn(correct, source)
        adapter.write_text(source.replace(correct, broken, 1))
        result = grade(self.root, case, os.environ["JAVA_HOME"])
        self.assertTrue(result["scope"] and result["dependencies"])
        self.assertEqual(result["compile"], "pass")
        self.assertEqual(result["behavior"], "fail")


if __name__ == "__main__":
  unittest.main()
