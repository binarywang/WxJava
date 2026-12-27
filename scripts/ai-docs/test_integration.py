"""Offline checks for the onboarding flow, version selection and JDK inspection."""
from io import BytesIO
import json
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from bundle import ROOT
from guide import guide
from launch import select_root
from local_sdk import LocalSdk, types
from preflight import preflight
from plan import plan
from reuse import targets


def fixture_classpath(folder):
  version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
  artifacts = ["weixin-java-miniapp", "spring-boot-starters/wx-java-miniapp-spring-boot-starter"]
  jars = [ROOT / module / "target" / f"{Path(module).name}-{version}.jar" for module in artifacts]
  path = folder / "classpath.txt"
  path.write_text("\n".join(map(str, jars)), encoding="utf-8")
  return path


class IntegrationTests(unittest.TestCase):
  def test_decisions(self):
    docs = ROOT / "docs/ai"
    scenarios = {p.stem for p in (docs / "scenarios").glob("*.md")}
    topics = sorted((docs / "decisions").glob("*.json"))
    self.assertEqual(len(topics), 6)
    for path in topics:
      pending = [{}]
      visited = set()
      while pending:
        answers = pending.pop()
        result = guide(ROOT, path.stem, answers)
        self.assertTrue(set(result["scenarios"]) <= scenarios)
        if result["status"] == "question":
          key = result["id"]
          self.assertNotIn(key, answers)
          visited.add(key)
          pending.extend({**answers, key: choice} for choice in result["choices"])
        else:
          self.assertTrue(result["scenarios"] or result["notes"])
      self.assertEqual(visited, set(json.loads(path.read_text(encoding="utf-8"))["steps"]))

  def test_payment(self):
    answers = dict(merchant="direct", channel="miniapp", refund="yes", sharing="no")
    self.assertEqual(guide(ROOT, "payment", answers)["scenarios"],
                     ["miniapp-login", "pay-jsapi", "pay-notify", "pay-refund"])
    self.assertEqual(guide(ROOT, "payment", {"merchant": "partner"})["status"], "review")
    with self.assertRaises(ValueError):
      guide(ROOT, "payment", {"merchant": "other"})

  def test_local(self):
    self.assertEqual(types("[[ILjava/lang/String;[B"), ["int[][]", "java.lang.String", "byte[]"])
    with tempfile.TemporaryDirectory() as tmp:
      path = fixture_classpath(Path(tmp))
      sdk = LocalSdk(path)
      self.assertEqual(len(sdk.report()["dependencies"]), 2)
      self.assertTrue(sdk.check("WxMaUserService", "getPhoneNumber", ["java.lang.String"] * 2)["available"])
      self.assertFalse(sdk.check("WxMaUserService", "getPhoneNumber", ["int"])["available"])
      rows = sdk.keys(["wx.miniapp.appid", "wx.miniapp.unknown"])["keys"]
      self.assertTrue(rows[0]["sources"])
      self.assertFalse(rows[1]["sources"])

  def test_preflight(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      path = fixture_classpath(folder)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      common = ROOT / "weixin-java-common/target" / f"weixin-java-common-{version}.jar"
      path.write_text(path.read_text() + "\n" + str(common))
      sdk = LocalSdk(path)
      self.assertEqual(preflight(ROOT, sdk, "miniapp-phone")["status"], "compiled")
      with self.assertRaises(ValueError):
        preflight(ROOT, sdk, "../configuration")
      with patch("preflight.shutil.which", return_value=None):
        self.assertEqual(preflight(ROOT, sdk, "miniapp-login")["status"], "blocked")
      docs = folder / "docs/ai/scenarios"
      docs.mkdir(parents=True)
      page = docs / "sample.md"
      page.write_text("# Test\n```java\nclass Sample {\n  MissingType value;\n}\n```\n")
      report = preflight(folder, sdk, "sample")
      self.assertEqual(report["status"], "failed")
      self.assertEqual(report["diagnostics"][0]["line"], 4)
      self.assertNotIn(tmp, json.dumps(report))
      self.assertNotIn("MissingType", json.dumps(report))
      path.write_text(path.read_text() + "\nmissing.jar")
      self.assertEqual(preflight(ROOT, LocalSdk(path), "miniapp-login")["status"], "blocked")

  def test_plan_catalog(self):
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
    for item in catalog["capabilities"]:
      result = plan(ROOT, None, None, item["id"], {})
      step = result["steps"][0]
      self.assertTrue(any(targets(step["examples"]).values()), item["id"])
      self.assertTrue(step["acceptance"] and step["examples"], item["id"])
      self.assertEqual(step["preflight"]["status"], "unchecked")
      self.assertEqual(result["status"], "review")
    self.assertEqual(plan(ROOT, None, None, "payment", {})["id"], "merchant")
    partner = plan(ROOT, None, None, "payment", {"merchant": "partner"})
    self.assertTrue(partner["notes"])
    self.assertFalse(partner["scenarios"])

  def test_plan_modules(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      app = project / "app"
      app.mkdir()
      (project / "pom.xml").write_text("<project/>")
      (project / "OtherOrder.java").touch()
      (app / "OrderService.java").touch()
      (app / "application.yml").write_text("wx:\n  miniapp:\n    secret: not-for-report")
      (app / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:1.0'")
      answers = dict(merchant="direct", channel="miniapp", refund="yes", sharing="no")
      question = plan(ROOT, project, None, "payment", answers)
      self.assertEqual(question["id"], "build")
      with self.assertRaises(ValueError):
        plan(ROOT, project, None, "payment", answers, "../pom.xml")
      result = plan(ROOT, project, None, "payment", answers, "app/build.gradle")
      self.assertEqual(len(result["steps"]), 4)
      self.assertEqual(len(result["dependencies"]), 2)
      self.assertEqual(result["dependencies"][0]["action"], "reuse")
      self.assertIn("WX_MA_SECRET", result["dependencies"][0]["configurationExample"])
      self.assertEqual(result["dependencies"][1]["artifact"], "wx-java-pay-spring-boot-starter")
      self.assertEqual(result["reuseCandidates"]["订单与资金"], ["app/OrderService.java"])
      self.assertNotIn("not-for-report", json.dumps(result))
      self.assertNotIn("OtherOrder", json.dumps(result))
      self.assertNotIn("OrderService", json.dumps(plan(ROOT, project, None, "miniapp-login", {}, "pom.xml")))
      conflict = plan(ROOT, project, LocalSdk(fixture_classpath(project)), "multi-tenant", {}, "app/build.gradle")
      self.assertTrue(any("构建声明" in msg for msg in conflict["notes"]))
      self.assertTrue(any("账号模式" in msg for msg in conflict["notes"]))
      self.assertNotIn("configurationExample", conflict["dependencies"][0])
      (app / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-solon-plugin:1.0'")
      solon = plan(ROOT, app, None, "miniapp-login", {})["dependencies"][0]
      self.assertEqual(solon["artifact"], "wx-java-miniapp-solon-plugin")
      self.assertNotIn("configurationExample", solon)

  def test_reuse_evidence(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "pom.xml").write_text("<project/>")
      sdk_type = "cn.binarywang.wx.miniapp.api.WxMaService"
      header = f"import {sdk_type};\n"
      call = 'this.internalClient.getUserService()\n  .getSessionInfo("not-for-report");'
      source = header + "class Gateway {\n  private WxMaService internalClient;\n  void apply() {\n" + call + "\n}}"
      (project / "Gateway.java").write_text(source)
      (project / "Factory.java").write_text(f"class Factory {{ {sdk_type} make() {{return null;}} }}")
      (project / "Other.java").write_text(source.replace(sdk_type, "other.WxMaService"))
      (project / "Ignored.java").write_text(header + """
        /* WxMaService mock; */
        // WxMaService mock;
        class Ignored {
          String note = "WxMaService mock;";
          String block = \"\"\"
            WxMaService mock;
          \"\"\";
        }
      """)
      for folder in ("test", "target", "another"):
        (project / folder).mkdir()
        (project / folder / "Hidden.java").write_text(source)
      (project / "another/pom.xml").write_text("<project/>")
      (project / "Mirror.java").symlink_to(project / "Gateway.java")

      def evidence(name):
        result = plan(ROOT, project, None, name, {}, "pom.xml")
        self.assertNotIn("internalClient", json.dumps(result))
        self.assertNotIn("not-for-report", json.dumps(result))
        return result["steps"][0]["reuseEvidence"]

      rows = evidence("miniapp-login")
      self.assertEqual([row["file"] for row in rows], ["Gateway.java", "Factory.java"])
      self.assertEqual(rows[0], {"file": "Gateway.java", "line": 5, "kind": "call", "type": sdk_type,
                                 "method": "getUserService.getSessionInfo"})
      self.assertEqual(rows[1]["kind"], "returnType")
      self.assertEqual(evidence("miniapp-phone")[1]["kind"], "declaration")
      self.assertEqual(evidence("pay-notify"), [])
      for i in range(7):
        (project / f"A{i}.java").write_text(header + f"class A{i} {{ WxMaService service; }}")
      self.assertEqual([row["file"] for row in evidence("miniapp-login")],
                       ["Gateway.java", "Factory.java", "A0.java", "A1.java", "A2.java"])

  def test_review(self):
    with self.assertRaises(ValueError):
      plan(ROOT, None, None, "miniapp-login", {}, review=True)
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text("implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:1.0'")
      (project / "application.properties").write_text("wx.miniapp.app-id=private-value")
      source = ("import cn.binarywang.wx.miniapp.api.WxMaService;\n"
                "class Gateway { void run(WxMaService ma) { try { ma.getUserService().getSessionInfo(\"private-value\"); }\n"
                "catch (Exception e) { /* ignored */ } }}")
      (project / "Gateway.java").write_text(source)
      tests = project / "src/test/java"
      tests.mkdir(parents=True)
      (tests / "DemoTest.java").write_text(source.replace("void run", "@Test void run"))
      (tests / "application.properties").write_text("wx.miniapp.secret=private-value")
      result = plan(ROOT, project, None, "miniapp-login", {}, review=True)
      self.assertEqual(result["status"], "review")
      self.assertNotIn("private-value", json.dumps(result))
      row = result["steps"][0]["review"]
      self.assertEqual(row["dependency"], "declared")
      self.assertEqual(row["configuration"][0]["location"]["line"], 1)
      self.assertIsNone(row["configuration"][1]["location"])
      self.assertEqual(row["calls"][0]["file"], "Gateway.java")
      self.assertEqual(row["exceptionMarkers"][0]["kind"], "emptyCatch")
      self.assertEqual(row["testCandidates"][0]["file"], "src/test/java/DemoTest.java")
      other = plan(ROOT, project, None, "miniapp-phone", {}, review=True)["steps"][0]["review"]
      self.assertFalse(other["calls"] or other["testCandidates"] or other["exceptionMarkers"])

  def test_report_evidence(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      (root / "pom.xml").write_text("<project/>")
      tests = root / "src/test/java"
      tests.mkdir(parents=True)
      java = tests / "DemoTest.java"
      java.write_text("package shop; import cn.binarywang.wx.miniapp.api.WxMaService; "
                      "class DemoTest { @Test void login(WxMaService ma) { ma.getUserService().getSessionInfo(null); }}")
      directory = root / "target/surefire-reports"
      directory.mkdir(parents=True)
      report = directory / "TEST-TestSuite.xml"

      def check(status):
        row = plan(ROOT, root, None, "miniapp-login", {}, review=True)["steps"][0]["review"]
        self.assertNotIn("secret-data", json.dumps(row))
        execution = row["testCandidates"][0]["execution"]
        self.assertEqual(execution["status"], status)
        return row

      def write(*cases):
        report.write_text('<testsuite><testcase classname="other.DemoTest"><failure/></testcase>' +
                          ''.join('<testcase classname="shop.DemoTest" name="secret-data">' + case +
                                  '</testcase>' for case in cases) + '</testsuite>')

      write()
      check("unknown")
      for status, case in [("passed", ""), ("skipped", "<skipped/>"), ("flaky", "<flakyError/>"),
                           ("failed", "<error/>"), ("failed", "<failure>secret-data</failure>")]:
        write(case)
        check(status)
      with patch("reports.MAX_FILE", 1):
        self.assertEqual(check("unknown")["ignoredReports"], 1)
      with patch("reports.MAX_TOTAL", 1):
        self.assertEqual(check("unknown")["ignoredReports"], 1)
      write("", "<skipped/>")
      check("partial")
      os.utime(report, (1, 1))
      check("stale")
      report.write_text("<testsuite>")
      self.assertEqual(check("unknown")["ignoredReports"], 1)
      report.write_text('<!DOCTYPE testsuite><testsuite/>')
      self.assertEqual(check("unknown")["ignoredReports"], 1)
      write("")
      extra = root / "target/failsafe-reports"
      extra.mkdir()
      copy = extra / report.name
      copy.write_bytes(report.read_bytes())
      os.utime(copy, ns=(report.stat().st_mtime_ns,) * 2)
      check("ambiguous")
      copy.unlink()
      copy.symlink_to(report)
      self.assertEqual(check("passed")["ignoredReports"], 1)

  def test_verified_plan(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      (project / "build.gradle").write_text(f"implementation 'com.github.binarywang:weixin-java-miniapp:{version}'")
      cp = ROOT / "spring-boot-starters/wx-java-miniapp-spring-boot-starter/target/ai-classpath.txt"
      result = plan(ROOT, project, LocalSdk(cp), "login", {"entry": "miniapp"}, verify=True)
      self.assertEqual(result["status"], "ready", result["notes"])
      self.assertEqual(result["steps"][0]["preflight"]["status"], "compiled")

  def test_cache(self):
    with tempfile.TemporaryDirectory() as tmp, patch("launch.urlopen") as fetch:
      cache = Path(tmp)
      with self.assertRaises(ValueError):
        select_root(ROOT, "1.2.3", cache)
      fetch.assert_not_called()
      buf = BytesIO()
      with ZipFile(buf, "w") as z:
        z.writestr("manifest.json", '{"version":"1.2.3","tag":"v1.2.3"}')
        z.writestr("api/version.txt", "1.2.3")
        z.writestr("api/modules.json", "{}")
        z.writestr("docs/ai/capabilities.json", "{}")
        z.writestr("docs/ai/configuration.md", "")
        z.writestr("scripts/ai-docs/wxjava.py", "ignored")
      buf.seek(0)
      fetch.return_value = buf
      selected = select_root(ROOT, "1.2.3", cache, True)
      self.assertFalse((selected / "scripts").exists())
      self.assertEqual(select_root(ROOT, "1.2.3", cache), selected)
      fetch.assert_called_once()


if __name__ == "__main__":
  unittest.main()
