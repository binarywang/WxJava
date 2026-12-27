import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
from zipfile import ZipFile

from bundle import bundle, render, version_for
from check import publish_index
from wxjava import ROOT, manage, search


class GuideToolsTest(unittest.TestCase):
  def test_index_replacement_keeps_the_previous_tree_intact(self):
    with tempfile.TemporaryDirectory() as tmp:
      dest = Path(tmp) / "ai-reference"
      dest.mkdir()
      (dest / "version.txt").write_text("old")
      with tempfile.TemporaryDirectory(dir=tmp) as stage:
        with self.assertRaises(OSError):
          publish_index(Path(stage) / "missing", dest)
        self.assertEqual((dest / "version.txt").read_text(), "old")
        source = Path(stage) / "reference"
        source.mkdir()
        (source / "version.txt").write_text("new")
        publish_index(source, dest)
        self.assertEqual((dest / "version.txt").read_text(), "new")
        self.assertEqual((Path(stage) / "previous/version.txt").read_text(), "old")
      self.assertEqual(list(Path(tmp).iterdir()), [dest])

  def test_service_catalog_matches_full_index(self):
    catalog = ROOT / "docs/ai/reference/modules.json"
    generated = ROOT / "target/ai-reference/modules.json"
    before = (catalog.read_bytes(), generated.stat().st_mtime_ns)
    subprocess.run([sys.executable, "-B", "scripts/ai-docs/check.py", "--catalog-only"],
                   cwd=ROOT, check=True, stdout=subprocess.PIPE)
    self.assertEqual(before, (catalog.read_bytes(), generated.stat().st_mtime_ns))
    self.assertEqual(catalog.read_bytes(), generated.read_bytes())

  def test_coverage(self):
    docs = ROOT / "docs/ai"
    data = json.loads((docs / "capabilities.json").read_text(encoding="utf-8"))
    ids = set()
    for row in data["capabilities"]:
      key = row["id"]
      self.assertNotIn(key, ids)
      ids.add(key)
      self.assertEqual(row["guide"], f"scenarios/{key}.md")
      self.assertTrue(row["requires"])
      for phrase in [key, row["title"], *row["aliases"]]:
        self.assertEqual([m["id"] for m in search(phrase)["matches"]], [key])
    self.assertEqual(ids, {p.stem for p in (docs / "scenarios").glob("*.md")})
    for group in data["clarifications"]:
      self.assertTrue(set(group["candidates"]) <= ids)
      for alias in group["aliases"]:
        self.assertEqual(search(alias)["question"], group["question"])

  def test_intent(self):
    self.assertIn("question", search("请帮我实现微信收款"))
    self.assertEqual(search("我要接入微信支付回调")["matches"][0]["id"], "pay-notify")
    self.assertEqual({r["id"] for r in search("小程序登录和 JSAPI 支付")["matches"]},
                     {"miniapp-login", "pay-jsapi"})
    self.assertEqual(search("没有匹配的意图"), {"matches": []})
    self.assertEqual(search("小程序手机号授权")["matches"][0]["id"], "miniapp-phone")
    self.assertEqual(search("微信支付 JSAPI 下单")["matches"][0]["id"], "pay-jsapi")
    self.assertIn("question", search("给企业微信发消息"))
    for phrase in ("微信支付 V2 退款", "服务商 JSAPI 支付", "给子商户接入支付通知"):
      self.assertEqual(search(phrase)["topic"], "payment")
      self.assertNotIn("matches", search(phrase))

  def test_incremental_acceptance(self):
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "pom.xml").write_text("<project/>")
      command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "plan",
                 "miniapp-login", "--project", str(project), "--review"]
      before, after = project / "before.json", project / "after.json"
      initial = json.loads(subprocess.check_output([*command, "--save-snapshot", str(before)]))
      self.assertEqual(initial["snapshot"], json.loads(before.read_text()))
      tests = project / "src/test"
      tests.mkdir(parents=True)
      (tests / "LoginTest.java").write_text("""import cn.binarywang.wx.miniapp.api.WxMaService;
class LoginTest {
  @Test void privateCase(WxMaService client) {
    assertEquals(client.getUserService().getSessionInfo(code).getOpenid(), openId);
  }
}""")
      report = project / "target/surefire-reports/TEST-LoginTest.xml"
      report.parent.mkdir(parents=True)
      report.write_text('<testsuite><testcase classname="LoginTest" name="privateCase"/></testsuite>')
      result = json.loads(subprocess.check_output([*command, "--baseline", str(before), "--save-snapshot",
                                                   str(after), "--fail-on-regression"]))
      self.assertNotIn("privateCase", after.read_text())
      self.assertNotIn("LoginTest.java", after.read_text())
      self.assertIn("passedMethods", [item["metric"] for item in result["incremental"]["improvements"]])
      self.assertEqual(result["incremental"]["status"], "review")
      report.write_text('<testsuite><testcase classname="LoginTest" name="privateCase"><failure/></testcase></testsuite>')
      run = subprocess.run([*command, "--baseline", str(after), "--fail-on-regression"], capture_output=True)
      self.assertEqual(run.returncode, 1)
      delta = json.loads(run.stdout)["incremental"]
      self.assertEqual(delta["status"], "regression")
      self.assertIn("failedMethods", [item["metric"] for item in delta["regressions"]])
      previous = before.read_bytes()
      for args in [["--save-snapshot", str(before)], ["--baseline", str(after), "--verify"],
                   ["--fail-on-regression"], ["--baseline", str(report)]]:
        self.assertEqual(subprocess.run([*command, *args], capture_output=True).returncode, 2)
      self.assertEqual(previous, before.read_bytes())

  def test_handoff(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "plan", "payment", "--handoff"]
    question = json.loads(subprocess.check_output(command))
    self.assertEqual(question["id"], "merchant")
    with tempfile.TemporaryDirectory() as tmp:
      project = Path(tmp)
      (project / "build.gradle").write_text(
        "implementation 'com.github.binarywang:wx-java-miniapp-spring-boot-starter:4.8.0'\n"
        "implementation 'com.github.binarywang:wx-java-pay-spring-boot-starter:4.8.0'")
      (project / "application.yml").write_text("wx:\n  pay:\n    api-v3-key: never-print-this")
      answers = {"merchant": "direct", "channel": "miniapp", "refund": "yes", "sharing": "no"}
      text = subprocess.check_output([*command, "--answers", json.dumps(answers), "--project", tmp, "--review"],
                                     text=True)
      self.assertIn("wx.pay.api-v3-key", text)
      self.assertIn("4.8.0", text)
      self.assertEqual(text.count("wx-java-pay-spring-boot-starter"), 1)
      for term in ("miniapp-login", "pay-jsapi", "pay-notify", "pay-refund", "尚未预检", "待联调", "回退"):
        self.assertIn(term, text)
      for term in (tmp, "never-print-this", "public class", "WxPayUnifiedOrderV3Request", "private-key-path:"):
        self.assertNotIn(term, text)

  def test_template_export_and_selection(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "template"]
    scenarios = json.loads(subprocess.check_output(command))["scenarios"]
    self.assertTrue({"miniapp-login", "miniapp-phone", "mp-oauth", "mp-message", "cp-message",
                     "pay-jsapi", "pay-notify", "pay-refund"}.issubset(scenarios))
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp) / "example"
      info = json.loads(subprocess.check_output([*command, "miniapp-login", "--dest", str(folder)]))
      self.assertEqual(info["starter"], "wx-java-miniapp-spring-boot-starter")
      self.assertEqual(len(info["paths"]), 4)
      for path in info["paths"]:
        self.assertTrue((folder / path).is_file())
      properties = folder / "src/main/resources/application-wxjava.yaml"
      self.assertIn("${WX_MA_SECRET}", properties.read_text())
      properties.write_text("keep")
      for args in [["miniapp-login", "--dest", str(folder)], ["../configuration"], ["miniapp-login", "--part", "test", "--dest", str(folder)]]:
        self.assertNotEqual(subprocess.run([*command, *args], capture_output=True).returncode, 0)
      self.assertEqual(properties.read_text(), "keep")
    result = json.loads(subprocess.check_output([*command, "pay-notify", "--part", "service"]))
    self.assertEqual([row["role"] for row in result["files"]], ["service"])
    self.assertIn("parseOrderNotifyV3Result", result["files"][0]["content"])

  def test_combined_template(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "template"]
    with tempfile.TemporaryDirectory() as tmp:
      destination = Path(tmp) / "checkout"
      for extra in ("miniapp-login", "store-order", "../pay"):
        failed = subprocess.run([*command, "miniapp-login", extra, "--dest", str(destination)], capture_output=True)
        self.assertEqual(failed.returncode, 2)
        self.assertFalse(destination.exists())
      scenarios = ["miniapp-login", "pay-jsapi", "pay-notify", "pay-refund", "pay-refund-query", "pay-refund-notify"]
      result = json.loads(subprocess.check_output([*command, *scenarios, "--dest", str(destination)]))
      self.assertEqual(result["scenarios"], scenarios)
      self.assertEqual(list(result["integration"]), scenarios)
      self.assertEqual(result["starters"], ["wx-java-miniapp-spring-boot-starter", "wx-java-pay-spring-boot-starter"])
      self.assertEqual(len(result["paths"]), 19)
      self.assertEqual(len(list(destination.rglob("*Controller.java"))), 6)
      config = (destination / "src/main/resources/application-wxjava.yaml").read_text()
      self.assertEqual(config.splitlines().count("wx:"), 1)
      self.assertEqual(config.count("  pay:\n"), 1)
      self.assertIn("${WX_PAY_NOTIFY_URL}", config)
      self.assertEqual(config.count("refund-notify-url: ${WX_PAY_REFUND_NOTIFY_URL:}"), 1)
      self.assertIn("${WX_MA_APP_ID}", config)
      combined = json.loads(subprocess.check_output([*command, *scenarios, "--part", "config"]))
      self.assertEqual(len(combined["files"]), 1)
      self.assertEqual(combined["files"][0]["content"], config)

  def test_lifecycle(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      dest = root / "project/.agents/skills"
      shutil.copytree(ROOT / "skills", root / "skills")
      names = manage("install", dest, root)
      self.assertIn("wxjava", names)
      self.assertEqual(manage("install", dest, root), [])
      source = root / "skills/wxjava/SKILL.md"
      source.write_text("updated", encoding="utf-8")
      self.assertEqual(manage("update", dest, root), ["wxjava"])
      self.assertEqual((dest / "wxjava/SKILL.md").read_text(), "updated")
      extra = dest / names[-1] / "custom.md"
      extra.write_text("keep")
      for action in ("update", "uninstall"):
        with self.assertRaises(ValueError):
          manage(action, dest, root)
        self.assertTrue((dest / "wxjava/SKILL.md").exists())
      extra.unlink()
      self.assertEqual(manage("uninstall", dest, root), names)
      self.assertFalse(list(dest.iterdir()))

  def test_project_directories(self):
    with tempfile.TemporaryDirectory() as tmp:
      for agent, folder in (("codex", ".agents"), ("claude", ".claude"),
                            ("cursor", ".cursor"), ("copilot", ".github")):
        command = [sys.executable, str(ROOT / "scripts/ai-docs/wxjava.py")]
        options = ["--project", tmp, "--agent", agent]
        target = Path(tmp) / folder / "skills/wxjava/SKILL.md"
        for action in ("install", "update", "uninstall"):
          subprocess.run([*command, action, *options], check=True, stdout=subprocess.PIPE)
          self.assertEqual(target.is_file(), action != "uninstall")

  def test_existing_directory(self):
    with tempfile.TemporaryDirectory() as tmp:
      dest = Path(tmp)
      existing = dest / "wxjava"
      existing.mkdir()
      with self.assertRaises(ValueError):
        manage("install", dest)
      self.assertEqual(list(dest.iterdir()), [existing])

  def test_release(self):
    self.assertEqual(version_for("v4.8.7", "4.8.7.B"), "4.8.7")
    self.assertEqual(version_for("v4.8.7", "4.8.7"), "4.8.7")
    for tag in ("v4.8.6", "v4.8.7.B", "latest"):
      with self.assertRaises(ValueError):
        version_for(tag, "4.8.7.B")
    link = render("docs/ai/README.md", "[x](../../README.md#test)", {}, "v4.8.7")
    self.assertIn("/blob/v4.8.7/README.md#test", link)

  def test_archive(self):
    with tempfile.TemporaryDirectory() as output, ZipFile(bundle(directory=Path(output))) as archive:
      self.assertIsNone(archive.testzip())
      meta = json.loads(archive.read("manifest.json"))
      self.assertEqual(archive.read("api/version.txt").decode().strip(), meta["version"])
      self.assertIn("api/modules.json", archive.namelist())
      self.assertIn("scripts/ai-docs/wxjava_mcp.py", archive.namelist())
      self.assertIn("scripts/ai-docs/mcp-requirements.txt", archive.namelist())
      fields = "api/weixin-java-miniapp/fields/cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult.json"
      self.assertIn("session_key", archive.read(fields).decode())
      self.assertIn("api/weixin-java-pay/beans.json", archive.namelist())
      self.assertIn("scripts/ai-docs/wxjava.py", archive.namelist())
      self.assertIn("scripts/ai-docs/doctor.py", archive.namelist())
      with tempfile.TemporaryDirectory() as tmp:
        archive.extractall(tmp)
        root = Path(tmp)
        self.assertTrue(search("获取手机号", root)["matches"])
        result = json.loads(subprocess.check_output([sys.executable, "-B", str(root / "scripts/ai-docs/wxjava.py"),
                                                     "template", "mp-message", "--part", "test"]))
        self.assertIn("MockMvc", result["files"][0]["content"])
        manage("install", root / "installed", root)
        skill = (root / "installed/wxjava/SKILL.md").read_text(encoding="utf-8")
        self.assertNotIn("/blob/develop/", skill)
        self.assertIn(meta["commit"], skill)


if __name__ == "__main__":
  unittest.main()
