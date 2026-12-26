import json
import os
from pathlib import Path
import tempfile
import unittest

from doctor import diagnose
from evaluate import CASES, JAVA, grade, prepare


class DiagnosticsTest(unittest.TestCase):
  def setUp(self):
    temp = tempfile.TemporaryDirectory()
    self.addCleanup(temp.cleanup)
    self.root = Path(temp.name) / "cases"
    prepare(self.root, True)

  def test_six_builds(self):
    report = diagnose(self.root)
    modules = {p["build"].split("/")[0]: p for p in report["projects"]}
    self.assertEqual(set(modules), set(CASES))
    self.assertEqual(modules["multi"]["modules"], {"miniapp": ["multi"]})
    self.assertEqual(modules["boot3"]["java"], "17")
    self.assertEqual(modules["boot2"]["frameworks"], {"spring-boot": "2.5.15"})
    self.assertEqual(modules["solon"]["frameworks"], {"solon": "3.2.0"})
    self.assertEqual(modules["gradle"]["modules"], {"miniapp": ["sdk"]})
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
    adapter.write_text(adapter.read_text().replace("getSessionInfo(", "notAnApi("))
    result = grade(self.root, "java", os.environ["JAVA_HOME"])
    self.assertEqual(result["compile"], "fail")
    self.assertEqual(result["behavior"], "not_run")


if __name__ == "__main__":
  unittest.main()
