from argparse import Namespace
from contextlib import redirect_stderr, redirect_stdout
from io import StringIO
import json
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
import xml.etree.ElementTree as ET
from zipfile import ZipFile

import check_standalone
from bundle import bundle, render, version_for
from check import publish_index, validate_links
from doctor import deprecations, index_version
from wxjava import ROOT, manage, search


class GuideToolsTest(unittest.TestCase):
  def test_upgrade_hints(self):
    from api_index import migration_changes
    from unittest.mock import Mock
    old, new = Mock(), Mock()
    old.services = new.services = {"shop.Service": "shop"}
    old.declarations.return_value = {"a": {"name": "a"}, "b": {"name": "b"}, "c": {"returnType": "int"}}
    new.declarations.return_value = {"a": {"name": "a", "deprecated": True}, "c": {"returnType": "long"},
                                     "d": {"name": "d"}}
    name, changes = migration_changes(old, new, "Service")
    self.assertEqual(name, "shop.Service")
    self.assertEqual([row["kind"] for row in changes], ["deprecated", "missing", "signature", "added"])
    self.assertTrue(all(row["action"] for row in changes))

  def test_error_guides_match_sdk(self):
    from wxjava import ERROR_GUIDES, PRODUCT_ERRORS, troubleshoot
    folder = ROOT / "weixin-java-common/src/main/java/me/chanjar/weixin/common/error"
    for product, prefix in (("miniapp", "Ma"), ("mp", "Mp"), ("cp", "Cp"), ("channel", "Channel")):
      source = (folder / f"Wx{prefix}ErrorMsgEnum.java").read_text()
      for code in set(ERROR_GUIDES) | {key[1] for key in PRODUCT_ERRORS}:
        result = troubleshoot(product, code)
        self.assertTrue((ROOT / result["guide"]).is_file())
        if result["status"] == "matched":
          self.assertIn("CODE_" + code + "(", source)
    self.assertIn("CorpID", troubleshoot("cp", "40013")["action"])
    self.assertEqual(troubleshoot("cp", "40163")["status"], "unknown")
    with self.assertRaises(ValueError):
      troubleshoot("mp", "40029?secret=PRIVATE")

  def test_quickstart_topics_follow_linked_scenarios(self):
    page = (ROOT / "docs/ai/quickstart.md").read_text()
    rows = re.findall(r"^\| (.+scenarios/.+) \| ([^。|]+)。", page, re.M)
    self.assertGreaterEqual(len(rows), 6)
    for links, topic in rows:
      with self.subTest(topic=topic):
        expected = re.findall(r"\(scenarios/([\w-]+)\.md\)", links)
        self.assertTrue(expected)
        command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "plan", topic]
        result = json.loads(subprocess.check_output(command))
        self.assertEqual([step["scenario"] for step in result["steps"]], expected)

  def test_quickstart_project_skill_paths(self):
    page = (ROOT / "docs/ai/quickstart.md").read_text()
    rows = re.findall(r"^\| [^|]+ \| (\w+) \| `([^`]+/SKILL.md)` \|$", page, re.M)
    self.assertCountEqual([agent for agent, _ in rows], ["codex", "claude", "cursor", "copilot"])
    for agent, path in rows:
      with self.subTest(agent=agent), tempfile.TemporaryDirectory() as project:
        subprocess.check_output([sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"),
                                 "install", "--agent", agent, "--project", project])
        self.assertTrue((Path(project) / path).is_file())

  def test_solon_coordinates_and_prefixes_match_plugins(self):
    plugins = ROOT / "solon-plugins"
    modules = ET.parse(plugins / "pom.xml").findall("{*}modules/{*}module")
    managed = ET.parse(ROOT / "wx-java-bom/pom.xml").findall(
        "{*}dependencyManagement/{*}dependencies/{*}dependency/{*}artifactId")
    guide = (ROOT / "docs/ai/configuration.md").read_text().split("## Solon\n")[1].split("\n## ")[0]
    entries = re.findall(r"`(wx-java-[a-z-]+-solon-plugin)` · `(wx\.[a-z]+)`", guide)
    self.assertCountEqual([name for name, _ in entries], [module.text for module in modules])
    for name, prefix in entries:
      with self.subTest(plugin=name):
        plugin = plugins / name
        self.assertEqual(ET.parse(plugin / "pom.xml").findtext("{*}artifactId"), name)
        self.assertIn(name, {item.text for item in managed})
        sources = (plugin / "src/main/java").rglob("*Properties.java")
        properties = "\n".join(source.read_text() for source in sources)
        self.assertTrue(f'String PREFIX = "{prefix}"' in properties or
                        '@Inject("${' + prefix + '}")' in properties, name)

  def test_template_checker_resolves_missing_matching_jackson_core(self):
    from check_templates import complete_jackson_classpath
    with tempfile.TemporaryDirectory() as tmp:
      cache = Path(tmp)
      deps = ["/deps/jackson-databind-2.18.4.jar"]
      core = cache / "jackson-core-2.18.4.jar"
      def copy(*args, **kwargs):
        core.touch()
      with patch("check_templates.subprocess.run", side_effect=copy) as run:
        self.assertEqual(complete_jackson_classpath(deps, cache, "mvn", "pom.xml", "5.3.39"),
                         [*deps, str(core)])
        self.assertIn("-Dartifact=com.fasterxml.jackson.core:jackson-core:2.18.4", run.call_args.args[0])
        self.assertEqual(complete_jackson_classpath(deps, cache, "mvn", "pom.xml", "5.3.39"),
                         [*deps, str(core)])
        run.assert_called_once()

  def test_template_checker_preserves_existing_jackson_core(self):
    from check_templates import complete_jackson_classpath
    with tempfile.TemporaryDirectory() as tmp:
      cache = Path(tmp)
      deps = ["/deps/jackson-databind-2.18.4.jar", "/deps/jackson-core-2.18.11.jar"]
      with patch("check_templates.subprocess.run") as run:
        self.assertEqual(complete_jackson_classpath(deps, cache, "mvn", "pom.xml", "5.3.39"), deps)
        self.assertEqual(complete_jackson_classpath([], cache, "mvn", "pom.xml", "5.3.39"), [])
        run.assert_not_called()

  def test_links_require_exact_directory_and_file_names(self):
    with tempfile.TemporaryDirectory(dir=ROOT) as tmp:
      docs = Path(tmp).relative_to(ROOT)
      (docs / "api").mkdir()
      (docs / "api/OAuth.java").touch()
      (docs / "guides").mkdir()
      page = docs / "guides/login.md"
      with patch("check.DOCS", docs):
        page.write_text("[API](../api/OAuth.java)")
        validate_links()
        for path in ("../api/Oauth.java", "../API/OAuth.java"):
          page.write_text(f"[API]({path})")
          with self.assertRaisesRegex(ValueError, "login.md"):
            validate_links()

  def test_bean_command_uses_real_public_accessors(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "bean"]
    for name, getter in (("WxPayConfig", "getMchId"), ("WxPayNotifyV3Result$DecryptNotifyResult", "getMchid"),
                         ("WxPayRefundNotifyV3Result.DecryptNotifyResult", "getMchid"),
                         ("WxMaJscode2SessionResult", "getOpenid")):
      result = json.loads(subprocess.check_output([*command, name, "--accessor", getter]))
      self.assertEqual(result["accessors"], [{"name": getter, "parameters": [], "returnType": "java.lang.String"}])
    rejected = subprocess.run([*command, "WxPayConfig", "--accessor", "getMchid"], capture_output=True)
    self.assertEqual(rejected.returncode, 2)
    self.assertNotIn(b"Traceback", rejected.stderr)

  def test_accessor_index_skips_private_static_and_bridge_methods(self):
    from check import compiled_accessors
    with tempfile.TemporaryDirectory() as tmp:
      source = Path(tmp) / "Demo.java"
      source.write_text("""interface Item<T> { T getId(); }
public class Demo implements Item<String> {
  public String getId() { return null; }
  public boolean isReady() { return false; }
  public Demo setFlags(int[] value) { return this; }
  public void setFlags(boolean value) {}
  private void setInternal(String value) {}
  public static String getConstant() { return null; }
  public String getByKey(int key) { return null; }
  public int size() { return 0; }
}""")
      subprocess.run(["javac", "-proc:none", str(source)], check=True)
      data = source.with_suffix(".class").read_bytes()
      methods = compiled_accessors(data, "Demo")
      self.assertCountEqual(methods, [
        {"name": "getId", "parameters": [], "returnType": "java.lang.String"},
        {"name": "isReady", "parameters": [], "returnType": "boolean"},
        {"name": "setFlags", "parameters": ["int[]"], "returnType": "Demo"},
        {"name": "setFlags", "parameters": ["boolean"], "returnType": "void"}])
      with self.assertRaises(ValueError):
        compiled_accessors(data, "other.Demo")

  def test_legacy_field_index_does_not_infer_accessors(self):
    from api_index import Index
    with tempfile.TemporaryDirectory() as tmp:
      api = Path(tmp)
      folder = api / "module"
      (folder / "fields").mkdir(parents=True)
      (api / "version.txt").write_text("1.2.3")
      (api / "modules.json").write_text("{}")
      (folder / "beans.json").write_text('{"example.Order": "Order.java"}')
      (folder / "fields/example.Order.json").write_text('{"example.Order": {"fields": [{"name": "appid"}]}}')
      index = Index(api)
      self.assertNotIn("accessors", index.bean("Order"))
      with self.assertRaisesRegex(ValueError, "未收录"):
        index.bean("Order", "getAppid")

  def test_subservice_targets_require_matching_index_and_exact_method(self):
    from reuse import include_subservices
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      api = root / "api"
      folder = api / "module"
      folder.mkdir(parents=True)
      owner, child = "example.WxService", "other.WxChildService"
      (api / "version.txt").write_text("1")
      (api / "modules.json").write_text(json.dumps({"module": [owner, child]}))
      (folder / "beans.json").write_text("not needed for service lookups")
      (folder / (owner + ".json")).write_text(json.dumps({"imports": [child], "methods": [
        {"name": "getChild", "parameters": [], "returnType": "WxChildService"},
        {"name": "getOther", "parameters": ["int id"], "returnType": child}]}))
      (folder / (child + ".json")).write_text(json.dumps({"methods": [
        {"name": "send", "parameters": ["String text"]}]}))
      scenarios = {"msg": {owner: {"getChild.send", "getChild.missing"}}, "other": {owner: {"getOther.send"}}}
      include_subservices(root, "2", scenarios)
      self.assertNotIn(child, scenarios["msg"])
      include_subservices(root, "1", scenarios)
      self.assertEqual(scenarios["msg"][child], {"send"})
      self.assertNotIn(child, scenarios["other"])

  def test_doctor_discards_partial_scan_during_index_replacement(self):
    def write_service(folder, name):
      (folder / "module").mkdir(parents=True)
      (folder / "version.txt").write_text("same-version")
      service = folder / "module" / (name + ".json")
      service.write_text(json.dumps({"service": name, "methods": [{"name": "old", "deprecated": True}]}))
      return service

    for timing in ("before", "after"):
      with self.subTest(timing=timing), tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        dest = root / "target/ai-reference"
        first = write_service(dest, "OldService")
        new = root / "stage/new"
        write_service(new, "NewService")
        read = Path.read_text
        def replace(path, **kwargs):
          if path == first and new.exists():
            if timing == "after":
              data = read(path, **kwargs)
              publish_index(new, dest)
              return data
            publish_index(new, dest)
          return read(path, **kwargs)

        with patch.object(Path, "read_text", replace):
          self.assertEqual(deprecations(root), ("same-version", {"NewService": {"old"}}))
        self.assertFalse(new.exists())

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

  def test_doctor_is_explicit_when_an_index_cannot_be_read_consistently(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      self.assertEqual(deprecations(root), (None, {}))
      api = root / "api"
      api.mkdir()
      (api / "version.txt").write_text("1.2.3")
      with patch("doctor.deprecated_methods", side_effect=FileNotFoundError) as read:
        with self.assertRaisesRegex(ValueError, "重试"):
          deprecations(root)
        self.assertEqual(read.call_count, 3)
      with patch("doctor.deprecated_methods", side_effect=PermissionError):
        with self.assertRaises(PermissionError):
          deprecations(root)

  def test_version_read_during_the_gap_between_directory_renames(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      target = root / "target"
      target.mkdir()
      stage = root / "stage"
      stage.mkdir()
      (stage / "version.txt").write_text("4.8.7.B")
      with patch("doctor.time.sleep", side_effect=lambda _: stage.rename(target / "ai-reference")):
        self.assertEqual(index_version(root), "4.8.7.B")

  def test_deprecation_summary_matches_legacy_overload_handling(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      api = root / "api"
      (api / "module").mkdir(parents=True)
      (api / "version.txt").write_text("1.2.3")
      methods = [{"name": "removed", "deprecated": True}, {"name": "mixed", "deprecated": True},
                 {"name": "mixed", "deprecated": False}, {"name": "active", "deprecated": False}]
      (api / "module/ExampleService.json").write_text(json.dumps({"service": "pkg.ExampleService", "methods": methods}))
      expected = ("1.2.3", {"ExampleService": {"removed"}})
      self.assertEqual(deprecations(root), expected)
      (api / "deprecated-methods.json").write_text(json.dumps({"ExampleService": ["removed"]}))
      with patch.object(Path, "glob", side_effect=AssertionError("unexpected service scan")):
        self.assertEqual(deprecations(root), expected)
      (api / "deprecated-methods.json").write_text('{"ExampleService":"removed"}')
      with self.assertRaisesRegex(ValueError, "弃用方法索引"):
        deprecations(root)

  def test_service_catalog_in_clean_checkout(self):
    with tempfile.TemporaryDirectory() as tmp:
      root = Path(tmp)
      tools = root / "scripts/ai-docs"
      tools.mkdir(parents=True)
      for file in (ROOT / "scripts/ai-docs").iterdir():
        if file.name == "check.py" or file.suffix == ".java":
          shutil.copyfile(file, tools / file.name)
      module = "weixin-java-demo"
      (root / "pom.xml").write_text(f"<project><modules><module>{module}</module></modules></project>")
      catalog = root / "docs/ai/reference/modules.json"
      catalog.parent.mkdir(parents=True)
      catalog.write_text("{}\n")
      source = root / module / "src/main/java/demo/DemoService.java"
      source.parent.mkdir(parents=True)
      source.write_text("""package demo;
        // public interface DecoyService {}
        @Deprecated public interface DemoService {
          interface NestedService {}
          MissingDependency fetch();
        }
        interface PrivateService {}""")
      source.with_name("OtherService.java").write_text("package demo; public class OtherService {}")
      command = [sys.executable, "-B", "scripts/ai-docs/check.py", "--catalog-only"]
      def run(*args):
        return subprocess.run([*command, *args], cwd=root, capture_output=True, text=True)

      drift = run()
      self.assertEqual(drift.returncode, 2)
      self.assertIn("added weixin-java-demo demo.DemoService", drift.stdout)
      self.assertEqual(catalog.read_text(), "{}\n")
      updated = run("--update")
      self.assertEqual(updated.returncode, 0, updated.stderr)
      self.assertEqual(json.loads(catalog.read_text()),
                       {module: {"demo.DemoService": source.relative_to(root).as_posix()}})
      self.assertEqual(run().returncode, 0)
      before = catalog.read_bytes()
      source.write_text("package demo; public interface DemoService {")
      self.assertEqual(run("--update").returncode, 2)
      self.assertEqual(catalog.read_bytes(), before)
      self.assertFalse(list(root.rglob("target")))
      self.assertFalse(list(root.rglob("*.class")))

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
      cutoff = report.stat().st_mtime_ns // 1000000
      scoped = project / "scoped.json"
      subprocess.check_output([*command, "--reports-after-ms", str(cutoff - 1000), "--save-snapshot", str(scoped)])
      expired = subprocess.run([*command, "--reports-after-ms", str(cutoff), "--baseline", str(scoped),
                                "--fail-on-regression"], capture_output=True)
      self.assertEqual(expired.returncode, 1)
      self.assertIn("passedMethods", [r["metric"] for r in json.loads(expired.stdout)["incremental"]["regressions"]])
      self.assertEqual(subprocess.run([*command, "--reports-after-ms", str(cutoff // 1000)],
                                      capture_output=True).returncode, 2)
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
    self.assertEqual(json.loads(subprocess.check_output([*command, "--env-checklist"])), question)
    invalid = subprocess.run([*command[:-1], "--env-checklist"], capture_output=True, text=True)
    self.assertEqual(invalid.returncode, 2)
    self.assertIn("--handoff", invalid.stderr)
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
      self.assertNotIn("WX_PAY_API_V3_KEY", text)
      (project / "application.yml").write_text(
        "wx:\n  pay:\n    api-v3-key: ${WX_PRIVATE_PROJECT_NAME:never-print-this}")
      checklist = subprocess.check_output([*command, "--answers", json.dumps(answers), "--project", tmp,
                                           "--review", "--env-checklist"], text=True)
      self.assertIn("| `wx.miniapp.appid` | `WX_MA_APP_ID` | 需提供 |", checklist)
      self.assertIn("| `wx.pay.notify-url` | `WX_PAY_NOTIFY_URL` | 需提供 |", checklist)
      self.assertIn("| `wx.pay.refund-notify-url` | `WX_PAY_REFUND_NOTIFY_URL` | 可省略 |", checklist)
      self.assertEqual(checklist.count("WX_PAY_API_V3_KEY"), 1)
      for term in (tmp, "WX_PRIVATE_PROJECT_NAME", "never-print-this", "${", "WX_PAY_FULL_PUBLIC_KEY_MODEL"):
        self.assertNotIn(term, checklist)

  def test_isolated_reports_continue_after_failure_and_never_overwrite(self):
    with tempfile.TemporaryDirectory() as tmp, patch.dict(check_standalone.os.environ, {"JAVA_HOME": tmp}):
      report = Path(tmp) / "results.jsonl"
      args = Namespace(flow=None, case=["mp-menu", "miniapp-login", "http-proxy"], java_target=8, test_framework="testng",
                       offline=True, report=report)
      with patch.object(check_standalone, "check", side_effect=[(4, "a" * 64), ValueError("private-path"), (3, "b" * 64)]) as run:
        with redirect_stderr(StringIO()), redirect_stdout(StringIO()):
          self.assertEqual(check_standalone.run_isolated(args), 1)
        self.assertEqual([call.args for call in run.call_args_list],
                         [(False, True, "testng", [name]) for name in args.case])
        output = report.read_text()
        self.assertNotIn("private-path", output)
        rows = [json.loads(line) for line in output.splitlines()]
        self.assertEqual([(row["scenario"], row["status"], row.get("tests")) for row in rows],
                         [("mp-menu", "passed", 4), ("miniapp-login", "failed", None), ("http-proxy", "passed", 3)])
        self.assertEqual(rows[1]["error"], "ValueError")
        with self.assertRaises(FileExistsError):
          check_standalone.run_isolated(args)
        self.assertEqual(report.read_text(), output)
        self.assertEqual(run.call_count, 3)

  def test_isolated_matrix_covers_the_catalog_once_per_combination(self):
    args = Namespace(flow=None, case=None, java_target=None, test_framework=None, offline=False, report=None)
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text())["capabilities"]
    with patch.dict(check_standalone.os.environ, {"JAVA_HOME": "jdk8", "JAVA17_HOME": "jdk17"}), \
        patch.object(check_standalone, "check", return_value=(3, "a" * 64)) as run, redirect_stdout(StringIO()):
      self.assertEqual(check_standalone.run_isolated(args), 0)
      expected = [(profile, False, framework, row["id"]) for profile in (False, True)
                  for framework in ("testng", "junit5") for row in catalog]
      actual = []
      for call in run.call_args_list:
        profile, offline, framework, scenarios = call.args
        name, = scenarios
        actual.append((profile, offline, framework, name))
        self.assertEqual(call.kwargs["java_package"], "com.shop.wechat")
      self.assertCountEqual(actual, expected)
      run.reset_mock()
      args.case = ["mp-menu", "mp-menu"]
      with self.assertRaisesRegex(ValueError, "Duplicate"):
        check_standalone.run_isolated(args)
      run.assert_not_called()

  def test_isolated_flows_cover_login_and_every_payment_delivery(self):
    decisions = ROOT / "docs/ai/decisions"
    login = json.loads((decisions / "login.json").read_text())["steps"]["entry"]["options"]
    messaging = json.loads((decisions / "messaging.json").read_text())["steps"]
    pairs = {tuple(item for item in option[1:] if not item.startswith("!")) for option in login.values()}
    expected = {pair for pair in pairs if len(pair) == 2}
    payment = json.loads((decisions / "payment.json").read_text())["steps"]
    for channel in ("miniapp", "wechat", "jsapi-bound", "existing"):
      steps = payment["channel"]["options"][channel][1:]
      expected.add((*[step for step in steps if not step.startswith("!")], "pay-notify"))
    for merchant in ("direct-callbacks", "direct-refund-followup", "direct-refund-notify"):
      steps = payment["merchant"]["options"][merchant][1:]
      expected.add(tuple(item for item in steps if not item.startswith("!")))
    for event in messaging["event"]["options"].values():
      triggers = tuple(item for item in event[1:] if not item.startswith(("!", "@")))
      expected.update((*triggers, delivery[1]) for delivery in messaging["delivery"]["options"].values())
    with tempfile.TemporaryDirectory() as tmp, patch.dict(check_standalone.os.environ, {"JAVA17_HOME": tmp}):
      args = Namespace(case=None, flow=["all"], java_target=17, test_framework="junit5", offline=True,
                       report=Path(tmp) / "results.jsonl")
      with patch.object(check_standalone, "check", return_value=(11, "a" * 64)) as run, redirect_stdout(StringIO()):
        self.assertEqual(check_standalone.run_isolated(args), 0)
      self.assertCountEqual([tuple(call.args[3]) for call in run.call_args_list], expected)
      rows = [json.loads(line) for line in args.report.read_text().splitlines()]
      self.assertCountEqual([row["flow"] for row in rows], ["+".join(pair) for pair in expected])
      for row in rows:
        self.assertEqual(row["flow"], "+".join(row["scenarios"]))
        self.assertEqual((row["status"], row["tests"]), ("passed", 11))
        tests = [row["flowTest"]] if len(row["scenarios"]) == 2 else row["flowTests"]
        self.assertEqual(len(set(tests)), 3 if len(row["scenarios"]) == 3 and "pay-jsapi" not in row["scenarios"] else 1)
        for test in tests:
          self.assertTrue((ROOT / "docs/ai/templates/flows" / (test + ".java")).is_file())

  def test_isolated_dual_callbacks_require_all_steps_and_reports(self):
    name = "pay-notify+pay-refund-notify+cp-robot"
    selection = name.split("+")
    result = check_standalone.plan(ROOT, None, None, "支付和退款回调后发送企业微信群机器人消息", {})
    self.assertEqual(check_standalone.flow_selection(result, selection), selection)
    result["steps"][2]["template"]["scenarios"] = selection[1:]
    with self.assertRaisesRegex(ValueError, "inconsistent combined template"):
      check_standalone.flow_selection(result, selection)
    tests = ["PaymentEventIsolationTest", "PaidCpRobotTest", "RefundCpRobotTest"]
    row = dict(flow=name, scenarios=selection, flowTests=tests, sdkVersion=check_standalone.SDK,
               javaTarget=17, testFramework="junit5", status="passed", tests=22)
    counts = {name: check_standalone.expected_tests(name)}
    self.assertEqual(check_standalone.audit_row(row, counts), ((17, "junit5", name), "passed"))
    for changes in (dict(flowTests=tests[1:]), dict(flowTests=tests[:2] + tests[1:2]),
                    dict(scenarios=selection[:2]), dict(tests=18)):
      with self.assertRaises(ValueError):
        check_standalone.audit_row(dict(row, **changes), counts)

  def test_isolated_flow_rejects_wrong_route_before_maven_and_continues(self):
    flows = ["pay-notify+mp-template", "pay-notify+mp-subscribe", "miniapp-login+miniapp-phone"]
    incomplete = {"steps": [{"scenario": name, "template": {"scenarios": [name]}}
                            for name in flows[1].split("+")]}
    valid = check_standalone.plan(ROOT, None, None, "小程序登录后绑定手机号", {})
    with tempfile.TemporaryDirectory() as tmp, patch.dict(check_standalone.os.environ, {"JAVA_HOME": tmp}):
      args = Namespace(case=None, flow=flows, java_target=8, test_framework="testng", offline=True,
                       report=Path(tmp) / "results.jsonl")
      with patch.object(check_standalone, "plan", side_effect=[{"status": "question"}, incomplete, valid]), \
          patch.object(check_standalone, "check", return_value=(10, "a" * 64)) as run, \
          redirect_stdout(StringIO()), redirect_stderr(StringIO()):
        self.assertEqual(check_standalone.run_isolated(args), 1)
      run.assert_called_once_with(False, True, "testng", flows[2].split("+"), java_package="com.shop.wechat")
      rows = [json.loads(line) for line in args.report.read_text().splitlines()]
      self.assertEqual([row["status"] for row in rows], ["failed", "failed", "passed"])
      self.assertEqual([row["flow"] for row in rows], flows)
      for invalid in (["all", flows[0]], [flows[1], flows[1]]):
        args.flow = invalid
        with self.assertRaises(ValueError):
          check_standalone.run_isolated(args)

  def test_audit_isolated_reports_without_build_tools(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/check_standalone.py"), "--isolated",
               "--case", "miniapp-login", "--offline"]
    with tempfile.TemporaryDirectory() as tmp:
      files = [Path(tmp) / f"{name}.jsonl" for name in ("first", "second")]
      row = dict(scenario="miniapp-login", sdkVersion=check_standalone.SDK, status="passed", tests=3)
      for target, file in zip((8, 17), files):
        file.write_text("".join(json.dumps(dict(row, javaTarget=target, testFramework=framework)) + "\n"
                                for framework in ("junit5", "testng")))
      args = [*command, "--audit", *files]
      result = subprocess.run(args, capture_output=True, text=True, env={"PATH": ""}, check=True)
      summary = json.loads(result.stdout)
      self.assertEqual((summary["status"], summary["passed"], summary["tests"]), ("passed", 4, 12))
      self.assertEqual(summary["legacy"], 4)
      strict = subprocess.run([*args, "--require-current"], capture_output=True, text=True, env={"PATH": ""})
      self.assertEqual(strict.returncode, 1)
      self.assertEqual([issue["reason"] for issue in json.loads(strict.stdout)["issues"]], ["unverified"] * 4)
      failed = dict(row, javaTarget=17, testFramework="junit5", status="failed", error="private-detail")
      del failed["tests"]
      files[1].write_text(json.dumps(failed) + "\n")
      result = subprocess.run([*args, files[0]], capture_output=True, text=True)
      self.assertEqual(result.returncode, 1)
      self.assertNotIn("private-detail", result.stdout)
      summary = json.loads(result.stdout)
      self.assertEqual((summary["expected"], summary["passed"], summary["tests"]), (4, 0, 0))
      self.assertCountEqual([issue["reason"] for issue in summary["issues"]],
                            ["duplicate", "duplicate", "missing", "failed"])
      self.assertTrue(all("--case miniapp-login" in issue["retry"] and "--offline" in issue["retry"]
                          for issue in summary["issues"]))
      self.assertEqual(subprocess.run([*args, "--report", files[1]], capture_output=True).returncode, 2)
      self.assertEqual(json.loads(files[1].read_text()), failed)

  def test_audit_detects_changed_export_with_same_test_count(self):
    with tempfile.TemporaryDirectory() as tmp, patch.dict(check_standalone.os.environ, {"JAVA_HOME": tmp}):
      report = Path(tmp) / "results.jsonl"
      options = Namespace(case=None, flow=["multi-tenant+miniapp-phone"], java_target=8, test_framework="testng",
                          offline=True, report=report, audit=[report], require_current=True)
      files = check_standalone.compose(ROOT, options.flow[0].split("+"), maven_sdk=check_standalone.SDK,
                                       test_framework="testng", java_package="com.shop.wechat")["files"]
      digest = check_standalone.export_digest(reversed(files), 8, "testng")
      with patch.object(check_standalone, "check", return_value=(11, digest)), redirect_stdout(StringIO()):
        self.assertEqual(check_standalone.run_isolated(options), 0)
      row = json.loads(report.read_text())
      self.assertEqual(row["exportSha256"], digest)
      self.assertEqual(check_standalone.audit(options)["status"], "passed")
      for suffix, field in ((".java", "content"), (".yaml", "content"), ("pom.xml", "content"), (".java", "path")):
        changed = [dict(file) for file in files]
        next(file for file in changed if file["path"].endswith(suffix))[field] += " "
        with patch.object(check_standalone, "compose", return_value={"files": changed}):
          summary = check_standalone.audit(options)
        self.assertEqual((summary["status"], summary["tests"]), ("failed", 0))
        self.assertEqual(summary["issues"][0]["reason"], "stale")
        self.assertIn("--flow multi-tenant+miniapp-phone", summary["issues"][0]["retry"])
      options.require_current = False
      options.java_target = 17
      report.write_text(json.dumps(dict(row, javaTarget=17)))
      self.assertEqual(check_standalone.audit(options)["issues"][0]["reason"], "stale")

  def test_audit_replays_current_routes_once_per_flow_without_maven(self):
    name = "pay-notify+pay-refund-notify+cp-robot"
    other = "miniapp-login+miniapp-phone"
    with tempfile.TemporaryDirectory() as tmp:
      report = Path(tmp) / "results.jsonl"
      options = Namespace(case=None, flow=[name, other], java_target=8, test_framework=None,
                          offline=True, audit=[report], require_current=True)
      rows = []
      for flow in options.flow:
        for framework in ("testng", "junit5"):
          rows.append(dict(check_standalone.flow_fields(flow), javaTarget=8, testFramework=framework,
                           sdkVersion=check_standalone.SDK, status="passed", tests=check_standalone.expected_tests(flow),
                           exportSha256=check_standalone.current_digest((8, framework, flow))))
      report.write_text("".join(json.dumps(row) + "\n" for row in rows))
      original = check_standalone.plan
      self.assertEqual(check_standalone.audit(options)["passed"], 4)

      def changed(root, project, sdk, phrase, answers):
        if phrase != check_standalone.FLOWS[name]:
          return original(root, project, sdk, phrase, answers)
        if isinstance(bad, Exception):
          raise bad
        return bad

      incomplete = original(ROOT, None, None, check_standalone.FLOWS[name], {})
      incomplete["steps"][-1]["template"]["scenarios"] = ["cp-robot"]
      for bad in ({"status": "question"}, incomplete, ValueError("private-detail")):
        with patch.object(check_standalone, "plan", side_effect=changed) as replay, \
            patch.object(check_standalone, "maven") as build:
          summary = check_standalone.audit(options)
        build.assert_not_called()
        self.assertEqual(replay.call_count, 2)
        self.assertEqual((summary["status"], summary["passed"]), ("failed", 2))
        self.assertEqual(summary["tests"], 2 * check_standalone.expected_tests(other))
        self.assertEqual([issue["reason"] for issue in summary["issues"]], ["routing", "routing"])
        self.assertTrue(all("--flow " + name in issue["retry"] for issue in summary["issues"]))
        command = "python3 -B scripts/ai-docs/wxjava.py plan '支付和退款回调后发送企业微信群机器人消息'"
        self.assertTrue(all(issue["replay"] == command for issue in summary["issues"]))
        self.assertNotIn("private-detail", json.dumps(summary))

  def test_audit_rejects_malformed_and_mismatched_flow_evidence(self):
    pair = ["multi-tenant", "miniapp-phone"]
    flow = "+".join(pair)
    row = dict(flow=flow, scenarios=pair, flowTest="MultiTenantLoginPhoneTest", sdkVersion=check_standalone.SDK,
               javaTarget=8, testFramework="testng", status="passed", tests=11)
    with tempfile.TemporaryDirectory() as tmp:
      report = Path(tmp) / "report.jsonl"
      options = Namespace(flow=[flow], case=None, java_target=8, test_framework="testng", audit=[report], offline=False,
                          require_current=False)
      report.write_bytes(b"")
      missing, = check_standalone.audit(options)["issues"]
      self.assertEqual(missing["reason"], "missing")
      self.assertIn("--flow multi-tenant+miniapp-phone --java-target 8 --test-framework testng", missing["retry"])
      changes = [dict(tests=10), dict(tests=True), dict(javaTarget=8.0), dict(javaTarget=17),
                 dict(flowTest="MiniappLoginPhoneTest"), dict(scenarios=pair[::-1]), dict(sdkVersion="old"),
                 dict(flow="private-input"), dict(status="unknown"), dict(exportSha256="private-input")]
      lines = [json.dumps(dict(row, **change)) for change in changes]
      lines.extend(['{"tests":1,"tests":2}', '["private-input"]', json.dumps(row), '{"partial":'])
      report.write_bytes(("\n".join(lines) + "\n").encode() + b"\xff")
      summary = check_standalone.audit(options)
      self.assertEqual((summary["status"], summary["passed"]), ("failed", 1))
      self.assertNotIn("private-input", json.dumps(summary))
      self.assertEqual([item["reason"] for item in summary["invalidRows"]],
                       ["tests", "tests", "environment", "selection", "flow", "flow", "sdkVersion", "selection",
                        "status", "exportSha256", "json", "object", "json", "json"])
      self.assertEqual(summary["invalidRows"][-1]["line"], len(lines) + 1)

  def test_isolated_filters_require_explicit_mode(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/check_standalone.py")]
    for options in (["--isolated", "--require-current"], ["--isolated", "--case", "mp-menu", "--flow", "all"],
                    ["--isolated", "--flow", "pay-notify+mp-menu"]):
      self.assertEqual(subprocess.run(command + options, capture_output=True).returncode, 2)
    for options in (["--case", "mp-menu"], ["--flow", "all"], ["--java-target", "8"], ["--report", "unused"]):
      result = subprocess.run(command + options, capture_output=True, text=True)
      self.assertEqual(result.returncode, 2)
      self.assertIn("require --isolated", result.stderr)

  def test_template_export_and_selection(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "template"]
    scenarios = json.loads(subprocess.check_output(command))["scenarios"]
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text())["capabilities"]
    self.assertCountEqual(scenarios, [row["id"] for row in catalog])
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
      blocked = folder.parent / "old-mp"
      export = subprocess.run([*command, "mp-subscribe", "--maven-sdk", "4.1.0", "--dest", str(blocked)],
                              capture_output=True, text=True)
      self.assertEqual(export.returncode, 2)
      self.assertIn("send 返回 void", export.stderr)
      self.assertFalse(blocked.exists())
      for version, cases in (("4.1.0", ["miniapp-phone"]), ("4.8.0", ["multi-tenant", "miniapp-phone"])):
        dest = folder.parent / version
        rejected = subprocess.run([*command, *cases, "--maven-sdk", version, "--dest", str(dest)],
                                  capture_output=True, text=True)
        self.assertEqual(rejected.returncode, 2)
        self.assertIn("OpenID", rejected.stderr)
        self.assertIn("getPhoneNumber", rejected.stderr)
        self.assertFalse(dest.exists())
    result = json.loads(subprocess.check_output([*command, "pay-notify", "--part", "service"]))
    self.assertEqual([row["role"] for row in result["files"]], ["service"])
    self.assertIn("parseOrderNotifyV3Result", result["files"][0]["content"])

  def test_combined_template(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "template"]
    with tempfile.TemporaryDirectory() as tmp:
      destination = Path(tmp) / "checkout"
      for extra in ("miniapp-login", "unknown-scenario", "../pay"):
        failed = subprocess.run([*command, "miniapp-login", extra, "--dest", str(destination)], capture_output=True)
        self.assertEqual(failed.returncode, 2)
        self.assertFalse(destination.exists())
      scenarios = ["miniapp-login", "pay-jsapi", "pay-order-query", "pay-notify", "pay-refund",
                   "pay-refund-query", "pay-refund-notify"]
      result = json.loads(subprocess.check_output([*command, *scenarios, "--dest", str(destination)]))
      self.assertEqual(result["scenarios"], scenarios)
      self.assertEqual(list(result["integration"]), scenarios)
      self.assertEqual(result["starters"], ["wx-java-miniapp-spring-boot-starter", "wx-java-pay-spring-boot-starter"])
      isolation = "src/test/java/example/wxjava/PaymentEventIsolationTest.java"
      self.assertEqual(result["paths"].count(isolation), 1)
      self.assertTrue((destination / isolation).is_file())
      self.assertIn("src/test/java/example/wxjava/MiniappCheckoutTest.java", result["paths"])
      self.assertIn("src/test/java/example/wxjava/PaymentStatusTest.java", result["paths"])
      self.assertIn("src/test/java/example/wxjava/RefundStatusTest.java", result["paths"])
      self.assertIn("src/test/java/example/wxjava/RefundRecoveryTest.java", result["paths"])
      self.assertEqual(len(result["paths"]), 3 * len(scenarios) + 6)
      self.assertEqual(len(list(destination.rglob("*Controller.java"))), len(scenarios))
      config = (destination / "src/main/resources/application-wxjava.yaml").read_text()
      self.assertEqual(config.splitlines().count("wx:"), 1)
      self.assertEqual(config.count("  pay:\n"), 1)
      self.assertIn("${WX_PAY_NOTIFY_URL}", config)
      self.assertEqual(config.count("refund-notify-url: ${WX_PAY_REFUND_NOTIFY_URL:}"), 1)
      self.assertIn("${WX_MA_APP_ID}", config)
      combined = json.loads(subprocess.check_output([*command, *scenarios, "--part", "config"]))
      self.assertEqual(len(combined["files"]), 1)
      self.assertEqual(combined["files"][0]["content"], config)

  def test_template_test_framework(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "template"]
    options = ["pay-jsapi", "--part", "test"]
    default = json.loads(subprocess.check_output([*command, *options]))
    self.assertEqual(default["testFramework"], "testng")
    junit = json.loads(subprocess.check_output([*command, *options, "--test-framework", "junit5"]))
    self.assertEqual(junit["testFramework"], "junit5")
    self.assertIn("org.junit.jupiter.api.Test", junit["files"][0]["content"])
    with tempfile.TemporaryDirectory() as tmp:
      version = (ROOT / "target/ai-reference/version.txt").read_text().strip()
      cp = Path(tmp) / "test.txt"
      cp.write_text(str(ROOT / f"weixin-java-miniapp/target/weixin-java-miniapp-{version}.jar"))
      args = [*command, "miniapp-login", "--classpath-file", str(cp), "--sdk-version", "auto"]
      self.assertEqual(json.loads(subprocess.check_output(args))["scenario"], "miniapp-login")
      selected = json.loads(subprocess.check_output([*args, "--test-framework", "junit5"]))
      self.assertEqual(selected["testFramework"], "junit5")
      cp.write_text(cp.read_text() + "\nmissing.jar")
      self.assertEqual(subprocess.run(args, capture_output=True).returncode, 2)
    for args in (["--test-framework", "junit5"], [*options, "--test-framework", "auto"], [*options, "--sdk-version", "auto"],
                 ["pay-jsapi", "--part", "config", "--test-framework", "junit5"]):
      result = subprocess.run([*command, *args], capture_output=True)
      self.assertEqual(result.returncode, 2)
      self.assertNotIn(b"Traceback", result.stderr)

  def test_maven_template_export(self):
    command = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "template"]
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      dest = folder / "standalone"
      for args in ([], ["pay-notify", "--part", "config"], ["pay-notify", "--maven-sdk", "auto"],
                   ["pay-notify", "--maven-sdk", "4.8.7</version>"], ["pay-notify", "--maven-sdk", "LATEST"]):
        options = args if "--maven-sdk" in args else [*args, "--maven-sdk", "4.8.7.B"]
        result = subprocess.run([*command, *options], capture_output=True)
        self.assertEqual(result.returncode, 2)
        self.assertNotIn(b"Traceback", result.stderr)
      options = ["miniapp-login", "pay-refund-query", "pay-refund-notify", "--maven-sdk", "4.8.7.B"]
      result = json.loads(subprocess.check_output([*command, *options, "--dest", str(dest)]))
      self.assertEqual(result["maven"]["sdkVersion"], "4.8.7.B")
      self.assertEqual(result["paths"].count("pom.xml"), 1)
      pom = ET.parse(dest / "pom.xml")
      self.assertEqual(pom.findtext("./{*}properties/{*}wxjava.version"), "4.8.7.B")
      direct = pom.findall("./{*}dependencies/{*}dependency")
      actual = [(dep.findtext("{*}artifactId"), dep.findtext("{*}version")) for dep in direct
                if dep.findtext("{*}groupId") == "com.github.binarywang"]
      self.assertEqual(actual, [(name, "${wxjava.version}") for name in result["starters"]])
      self.assertEqual(len(actual), 2)
      (dest / "pom.xml").write_text("existing")
      failed = subprocess.run([*command, *options, "--dest", str(dest)], capture_output=True)
      self.assertEqual(failed.returncode, 2)
      self.assertEqual((dest / "pom.xml").read_text(), "existing")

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

  def test_offline_index_resolves_exact_packaged_targets_only(self):
    repo = "https://github.com/binarywang/WxJava/blob/develop/"
    text = (f"[guide]({repo}docs/ai/tools.md#install) [other]({repo}docs/ai/tools.md.bak) "
            f"[code]({repo}AGENTS.md) [external](https://example.org/file)")
    files = {"docs/ai/tools.md"}
    for ref in ("v4.8.7", "abc123"):
      index = render("llms.txt", text, files, ref)
      self.assertIn("[guide](docs/ai/tools.md#install)", index)
      self.assertIn(f"/blob/{ref}/docs/ai/tools.md.bak", index)
      self.assertIn(f"/blob/{ref}/AGENTS.md", index)
      self.assertIn("[external](https://example.org/file)", index)
      self.assertIn(f"/blob/{ref}/docs/ai/tools.md#install", render("skills/demo/SKILL.md", text, files, ref))

  def test_archive(self):
    with tempfile.TemporaryDirectory() as output, ZipFile(bundle(directory=Path(output))) as archive:
      self.assertIsNone(archive.testzip())
      meta = json.loads(archive.read("manifest.json"))
      self.assertEqual(archive.read("api/version.txt").decode().strip(), meta["version"])
      index = archive.read("llms.txt").decode()
      links = re.findall(r"\]\(([^)]+)\)", index)
      local = {url.partition("#")[0] for url in links if not url.startswith("https://")}
      packaged = set(archive.namelist())
      self.assertTrue(local <= packaged)
      self.assertTrue({name for name in packaged if name.startswith("docs/ai/scenarios/")} <= local)
      self.assertIn("docs/ai/onboarding.md", local)
      self.assertIn("exercises/README.md", local)
      from evaluate import catalog, full_suite, prepare
      cases = full_suite()
      self.assertEqual(json.loads(archive.read("exercises/catalog.json")), catalog())
      listing = archive.read("exercises/README.md").decode()
      self.assertEqual(re.findall(r"\]\(([\w-]+)/TASK\.md\)", listing), cases)
      with tempfile.TemporaryDirectory() as workspace:
        projects = Path(workspace) / "exercises"
        prepare(projects, cases=cases)
        expected = {path.relative_to(workspace).as_posix(): path.read_bytes()
                    for path in projects.rglob("*") if path.is_file()}
        actual = {name: archive.read(name) for name in packaged
                  if name.startswith("exercises/") and name.count("/") >= 2}
        self.assertEqual(actual, expected)
        self.assertFalse(any(name.endswith("Adapter.java") for name in actual))
      self.assertFalse(any(name.startswith("scripts/ai-docs/evaluat") for name in packaged))
      self.assertIn(f"/blob/{meta['commit']}/AGENTS.md", index)
      self.assertNotIn("/blob/develop/", index)
      self.assertIn("api/modules.json", archive.namelist())
      from doctor import scan_deprecated_methods
      expected = scan_deprecated_methods(ROOT / "target/ai-reference")
      summary = json.loads(archive.read("api/deprecated-methods.json"))
      self.assertEqual(summary, {key: sorted(names) for key, names in expected.items()})
      self.assertIn("scripts/ai-docs/wxjava_mcp.py", archive.namelist())
      self.assertIn("scripts/ai-docs/mcp-requirements.txt", archive.namelist())
      fields = "api/weixin-java-miniapp/fields/cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult.json"
      self.assertIn("session_key", archive.read(fields).decode())
      self.assertIn("api/weixin-java-pay/beans.json", archive.namelist())
      self.assertIn("scripts/ai-docs/wxjava.py", archive.namelist())
      self.assertIn("scripts/ai-docs/doctor.py", archive.namelist())
      self.assertIn("scripts/ai-docs/api_index.py", archive.namelist())
      self.assertIn("scripts/ai-docs/gradle_catalog.py", archive.namelist())
      with tempfile.TemporaryDirectory() as tmp:
        archive.extractall(tmp)
        root = Path(tmp)
        self.assertTrue(search("获取手机号", root)["matches"])
        command = [sys.executable, "-B", str(root / "scripts/ai-docs/wxjava.py"), "exercises"]
        for options in (["--query", "公众号安全模式接收文本消息并自动回复"],
                        ["--query", "公众号多账号"], ["--query", "Spring Boot 3 小程序登录"],
                        ["--query", "查退款和退款通知"], ["--query", "微信登录"], ["--query", "xyz"],
                        ["--scenario", "mp-oauth", "--scenario", "mp-js-sdk"], []):
          result = json.loads(subprocess.check_output(command + options, cwd=tmp))
          for row in result["cases"]:
            task = row.pop("task")
            self.assertEqual(task, f"exercises/{row['case']}/TASK.md")
            self.assertTrue((root / task).is_file())
          source = [sys.executable, "-B", str(ROOT / "scripts/ai-docs/wxjava.py"), "exercises"]
          self.assertEqual(result, json.loads(subprocess.check_output(source + options, cwd=tmp)))
        def select_project(*options):
          return json.loads(subprocess.check_output(command + ["--project", "exercises", *options], cwd=tmp))

        callback = root / "exercises/mp-message/application.yml"
        callback.write_text("wx:\n  mp:\n    aes-key: ${WX_MP_AES_KEY}\n")
        pending = select_project("--build", "mp-message/pom.xml", "--query", "公众号接收文本消息")
        self.assertEqual(pending["status"], "clarify")
        self.assertFalse(pending["cases"])
        secure = select_project("--build", "mp-message/pom.xml", "--query", "Java 8 Maven 公众号安全模式接收文本消息")
        self.assertEqual([row["task"] for row in secure["cases"]], ["exercises/mp-message-encrypted/TASK.md"])
        callback.unlink()
        ambiguous = select_project("--scenario", "miniapp-login")
        self.assertEqual(ambiguous["status"], "clarify")
        self.assertIn("boot3/pom.xml", ambiguous["builds"])
        for build, case in [("gradle/build.gradle", "gradle"), ("boot3/pom.xml", "boot3"), ("solon/pom.xml", "solon")]:
          chosen = select_project("--build", build, "--query", "小程序登录")
          self.assertEqual([row["case"] for row in chosen["cases"]], [case])
          self.assertEqual(chosen["projectBuild"], build)
          self.assertEqual(chosen["projectSdk"]["source"], "not_declared")
        with ZipFile(root / "weixin-java-miniapp-old.jar", "w") as jar:
          jar.writestr("META-INF/maven/com.github.binarywang/weixin-java-miniapp/pom.properties",
                       "artifactId=weixin-java-miniapp\nversion=4.1.0")
        (root / "classpath.txt").write_text("weixin-java-miniapp-old.jar")
        old = select_project("--build", "boot3/pom.xml", "--query", "小程序登录", "--classpath-file", "classpath.txt")
        self.assertEqual(old["status"], "clarify")
        self.assertEqual(old["projectSdk"], {"source": "classpath", "version": "4.1.0"})
        self.assertEqual(old["cases"], [])
        conflict = select_project("--build", "boot3/pom.xml", "--query", "Java 8 小程序登录")
        self.assertEqual(conflict["status"], "clarify")
        self.assertEqual(conflict["cases"], [])
        result = json.loads(subprocess.check_output([sys.executable, "-B", str(root / "scripts/ai-docs/wxjava.py"),
                                                     "template", "mp-message", "--part", "test"]))
        self.assertIn("MockMvc", result["files"][0]["content"])
        standalone = json.loads(subprocess.check_output([sys.executable, "-B", str(root / "scripts/ai-docs/wxjava.py"),
                                                         "template", "mp-message", "--maven-sdk", "4.8.7.B"]))
        self.assertIn("wx-java-mp-spring-boot-starter", standalone["files"][-1]["content"])
        self.assertEqual(standalone["files"][-1]["path"], "pom.xml")
        self.assertEqual(standalone["maven"]["starterTest"], "example.starter.WxJavaStarterTest")
        startup, = [row for row in standalone["files"] if row["path"].endswith("/WxJavaStarterTest.java")]
        self.assertIn("WxMpServiceHttpClientImpl", startup["content"])
        self.assertNotIn("WxMaService", startup["content"])
        manage("install", root / "installed", root)
        skill = (root / "installed/wxjava/SKILL.md").read_text(encoding="utf-8")
        self.assertNotIn("/blob/develop/", skill)
        self.assertIn(meta["commit"], skill)
        for name in ("wxjava-integration-guide", "wxjava-integration-review"):
          guide = (root / "installed" / name / "SKILL.md").read_text(encoding="utf-8")
          self.assertIn("--reports-after-ms", guide)
          self.assertIn("reports_after_ms", guide)
          self.assertIn(meta["commit"] + "/docs/ai/onboarding.md#核对测试执行记录", guide)


if __name__ == "__main__":
  unittest.main()
