"""Compare the declared model and guide preflight with pinned, released SDKs in a private Maven fixture."""
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

from launch import sdk_version
from local_sdk import LocalSdk
from plan import ROOT, plan
from handoff import handoff
from templates import compose

MODULE_VERSIONS = {"miniapp": "${wx.version}", "mp": "${wx.version}", "cp": "${wx.version}",
                   "pay": "${project.version}"}
SEPARATE_RELEASES = {
  "open": {"4.1.0": {"open-miniapp": ("adapt", "checkPath")}, "4.8.0": {}},
  "ma": {"4.8.0": {}, "4.8.7.B": {}},
  "store": {"4.8.7.B": {}},
}


def artifact(module):
  return "wx-java-miniapp-multi-spring-boot-starter" if module == "ma" else "weixin-java-" + module


def resolve(folder, version, project_version, module_versions):
  app = folder / "app"
  app.mkdir()
  coords = f"<groupId>example</groupId><artifactId>shop</artifactId><version>{project_version}</version>"
  modules = {f"<groupId>com.github.binarywang</groupId><artifactId>{artifact(name)}</artifactId>": source
             for name, source in module_versions.items()}
  # Exercise a named property and the child module's project.version in the same managed model.
  managed = "".join(f"<dependency>{entry}<version>{source}</version></dependency>"
                    for entry, source in modules.items())
  direct = "".join("<dependency>" + entry + "</dependency>" for entry in modules)
  (folder / "pom.xml").write_text(f"""<project><modelVersion>4.0.0</modelVersion>{coords}<packaging>pom</packaging>
    <properties><revision>1.2.3</revision><sha1/><changelist>-SNAPSHOT</changelist><wx.version>{version}</wx.version></properties>
    <dependencyManagement><dependencies>{managed}</dependencies></dependencyManagement></project>""")
  (app / "pom.xml").write_text(f"""<project><modelVersion>4.0.0</modelVersion>
    <parent>{coords}</parent><artifactId>app</artifactId><version>{version}</version>
    <dependencies>{direct}</dependencies></project>""")
  cp = folder / "classpath.txt"
  subprocess.run([os.getenv("MVN", "./mvnw"), "-B", "-ntp", "-f", app / "pom.xml",
                  "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                  f"-Dmdep.outputFile={cp}"], cwd=ROOT, check=True, timeout=180)
  return LocalSdk(cp)


class ReleasedSdkTest(unittest.TestCase):
  @classmethod
  def setUpClass(cls):
    catalog = json.loads((ROOT / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
    cls.scenarios = {row["id"]: row["module"] for row in catalog["capabilities"]}

  def test_release_coverage(self):
    self.assertEqual(set(self.scenarios.values()), set(MODULE_VERSIONS) | set(SEPARATE_RELEASES))

  def test_separate_releases(self):
    # Avoid satisfying missing transitive dependencies with a direct dependency from the main fixture.
    for module, releases in SEPARATE_RELEASES.items():
      for version, failures in releases.items():
        with self.subTest(module=module, version=version), tempfile.TemporaryDirectory() as tmp:
          folder = Path(tmp)
          sdk = resolve(folder, version, "1", {module: "${wx.version}"})
          self.check_scenarios(folder, sdk, version, (module,), failures)
          if module == "ma":
            result = plan(ROOT, folder, sdk, "小程序登录", {}, build="app/pom.xml", verify=True)
            login, = result["steps"]
            self.assertEqual(login["scenario"], "multi-tenant")
            self.assertEqual(login["preflight"]["status"], "compiled")
            self.assertEqual(login["template"]["status"], "candidate")
            self.assertEqual(login["template"]["starter"], artifact(module))
            combined = plan(ROOT, folder, sdk, "多个小程序登录并绑定手机号", {}, build="app/pom.xml", verify=True)
            dependency, = combined["dependencies"]
            self.assertEqual(dependency["artifact"], artifact(module))
            login, phone = combined["steps"]
            self.assertEqual(login["preflight"]["status"], "compiled")
            self.assertTrue(login["examples"])
            self.assertEqual(phone["template"]["starter"], artifact(module))
            existing = plan(ROOT, folder, sdk, "小程序登录已接好，只需要绑定手机号", {}, build="app/pom.xml")
            standalone, = existing["steps"]
            self.assertEqual(standalone["template"]["scenarios"], ["miniapp-phone"])
            self.assertEqual(standalone["template"]["miniappMode"], "multi")
            if version == "4.8.0":
              with self.assertRaisesRegex(ValueError, "OpenID"):
                compose(ROOT, ["miniapp-phone"], maven_sdk="auto", local=sdk)
              self.assertEqual(phone["template"]["status"], "review")
              self.assertEqual(phone["preflight"]["status"], "failed")
              self.assertEqual(phone["compatibility"]["strategy"], "bindingRequired")
              self.assertFalse(phone["examples"])
              self.check_phone_rejection(sdk, "multi-tenant", phone)
            else:
              self.assertEqual(phone["template"]["status"], "candidate")
              self.assertEqual(phone["preflight"]["status"], "compiled", phone["preflight"])
              self.assertTrue(phone["examples"])
              export = compose(ROOT, ["multi-tenant", "miniapp-phone"], maven_sdk="auto", local=sdk)
              self.assertEqual(export["maven"]["sdkVersion"], version)
              standalone = compose(ROOT, ["miniapp-phone"], maven_sdk="auto", local=sdk)
              self.assertEqual(standalone["starter"], artifact(module))

  def check_phone_rejection(self, sdk, login, phone):
    self.assertIn("OpenID", phone["preflight"]["next"])
    with self.assertRaisesRegex(ValueError, "OpenID"):
      compose(ROOT, [login, "miniapp-phone"], maven_sdk="auto", local=sdk)
    self.assertIn("maven", compose(ROOT, [login], maven_sdk="auto", local=sdk))

  def check_subscription_results(self, folder, sdk, version):
    legacy = version == "4.1.0"
    source = folder / "app/Subscription.java"
    try:
      for prefix, usage in (("", "standalone"), ("String id = ", "assigned"), ("return ", "returned")):
        result_type = "String" if usage == "returned" else "void"
        source.write_text("""import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;
class Subscription {
  %s publish(WxMpService sdk, WxMpSubscribeMessage message) throws Exception {
    %ssdk.getSubscribeMsgService().send(message);
  }
}""" % (result_type, prefix))
        compiled = subprocess.run(["javac", "-proc:none", "-cp", os.pathsep.join(sdk.jars), "-d", folder, source],
                                  capture_output=True, timeout=30)
        self.assertEqual(compiled.returncode == 0, not legacy or usage == "standalone", compiled.stderr)
        result = plan(ROOT, folder, sdk, "mp-subscribe", {}, build="app/pom.xml", review=True, with_snapshot=True)
        step, = result["steps"]
        review = step["review"]
        self.assertEqual(review["business"]["sites"][0]["messageIdUse"], usage)
        self.assertEqual(step["compatibility"].get("subscriptionSendReturn") == "void", legacy)
        warning = int((usage != "standalone") if legacy else (usage == "standalone"))
        self.assertEqual(review.get("messageIdUseWarnings", 0), warning)
        self.assertEqual(result["snapshot"]["scenarios"]["mp-subscribe"]["gaps"]["messageIdUse"], warning)
        self.assertEqual("把 `void` 当作消息 ID" in handoff(result)["markdown"], legacy and bool(prefix))
    finally:
      source.unlink()

  def check_release(self, folder, version, failures, project_version="1"):
    sdk = resolve(folder, version, project_version, MODULE_VERSIONS)
    self.check_subscription_results(folder, sdk, version)
    flow = plan(ROOT, folder, sdk, "处理支付回调后发送公众号订阅通知", {}, build="app/pom.xml", review=True)
    self.assertEqual([step["scenario"] for step in flow["steps"]], ["pay-notify", "mp-subscribe"])
    for step in flow["steps"]:
      self.assertEqual("scenarios" in step["template"], version != "4.1.0")
    if version == "4.1.0":
      with self.assertRaisesRegex(ValueError, "send 返回 void"):
        compose(ROOT, ["mp-template", "mp-subscribe"], maven_sdk="auto", local=sdk)
      self.assertIn("maven", compose(ROOT, ["mp-template"], maven_sdk="auto", local=sdk))
      step, = plan(ROOT, folder, sdk, "mp-subscribe", {}, build="app/pom.xml")["steps"]
      self.assertFalse(step["examples"])
      self.assertIn("旧版", step["template"]["next"])
      self.assertNotIn("adaptation", step["compatibility"])
    else:
      self.assertIn("maven", compose(ROOT, ["mp-subscribe"], maven_sdk="auto", local=sdk))
    for verify in (False, True):
      with self.subTest(version=version, verify=verify, scenario="miniapp-login-phone"):
        combined = plan(ROOT, folder, sdk, "小程序登录并绑定手机号", {}, build="app/pom.xml", verify=verify)
        dependency, = combined["dependencies"]
        self.assertEqual(dependency["resolvedVersion"], version)
        login, phone = combined["steps"]
        self.assertEqual(login["preflight"]["status"], "compiled" if verify else "unchecked")
        self.assertTrue(login["examples"])
        self.assertEqual(phone["preflight"]["status"], "failed" if verify else "unchecked")
        self.assertFalse(phone["examples"])
        strategy, hint = failures["miniapp-phone"]
        self.assertEqual(phone["compatibility"]["strategy"], strategy)
        self.assertIn(hint, handoff(combined)["markdown"])
        if verify:
          self.check_phone_rejection(sdk, "miniapp-login", phone)
    return sdk, self.check_scenarios(folder, sdk, version, MODULE_VERSIONS, failures)

  def check_scenarios(self, folder, sdk, version, modules, failures):
    self.assertEqual(sdk_version("auto", None, folder, "app/pom.xml"), version)
    self.assertEqual(sdk_version("auto", sdk, None), version)
    adapted = {}
    scenarios = [name for name, module in self.scenarios.items() if module in modules]
    self.assertTrue(scenarios)
    self.assertTrue(failures.keys() <= set(scenarios))
    for scenario in scenarios:
      with self.subTest(version=version, scenario=scenario):
        result = plan(ROOT, folder, sdk, scenario, {}, build="app/pom.xml", verify=True)
        item, = result["dependencies"]
        self.assertEqual(item["artifact"], artifact(self.scenarios[scenario]))
        self.assertEqual((item["action"], item["resolvedVersion"]), ("reuse", version))
        step, = result["steps"]
        self.assertEqual(step["scenario"], scenario)
        strategy = step["compatibility"]
        if scenario == "pay-profit-sharing-query":
          if scenario in failures:
            with self.assertRaisesRegex(ValueError, "profitSharingQueryV3"):
              compose(ROOT, [scenario], maven_sdk="auto", local=sdk)
          else:
            self.assertIn("maven", compose(ROOT, [scenario], maven_sdk="auto", local=sdk))
        if scenario in ("miniapp-code", "open-miniapp"):
          if scenario in failures:
            self.assertIn("checkPath", step["preflight"]["next"])
            with self.assertRaisesRegex(ValueError, "envVersion"):
              compose(ROOT, [scenario], maven_sdk="auto", local=sdk)
          else:
            self.assertIn("maven", compose(ROOT, [scenario], maven_sdk="auto", local=sdk))
        if scenario not in failures:
          self.assertEqual(step["preflight"]["status"], "compiled", step["preflight"])
          expected = "sameVersion" if result["indexVersion"] == version else "compiledFallback"
          self.assertEqual(strategy["strategy"], expected)
          self.assertTrue(step["examples"])
          self.assertNotIn("adaptation", strategy)
          continue
        expected, hint = failures[scenario]
        self.assertEqual(step["preflight"]["status"], "failed", step["preflight"])
        self.assertTrue(step["preflight"]["diagnostics"])
        self.assertFalse(step["examples"])
        self.assertEqual(strategy["strategy"], expected)
        self.assertIn(hint, strategy["next"])
        if scenario not in ("mp-subscribe", "pay-notify", "pay-refund-notify"):
          self.assertNotIn("adaptation", strategy)
          unchecked = plan(ROOT, folder, sdk, scenario, {}, build="app/pom.xml")
          unverified, = unchecked["steps"]
          self.assertEqual(unverified["preflight"]["status"], "unchecked")
          self.assertEqual(unverified["compatibility"]["strategy"], expected)
          self.assertFalse(unverified["examples"])
          self.assertIn(hint, handoff(unchecked)["markdown"])
          continue
        self.assertEqual(result["status"], "review")
        self.assertEqual(strategy["adaptation"]["status"], "compiled")
        self.assertIn("适配示例已编译", handoff(result)["markdown"])
        adapted[scenario], = strategy["adaptation"]["examples"]
    return adapted

  def test_410(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      sdk, adapted = self.check_release(folder, "4.1.0", {
        "miniapp-phone": ("adapt", "getPhoneNoInfo"),
        "miniapp-code": ("adapt", "checkPath"),
        "miniapp-content": ("adapt", "getSecurityService"),
        "pay-transfer": ("adapt", "transferBills"),
        "pay-bill": ("adapt", "applyTradeBill"),
        "pay-profit-sharing-query": ("adapt", "profitSharingQueryV3"),
        "mp-subscribe": ("adapt", "send 返回 void"),
        "pay-notify": ("adapt", "WxPayOrderNotifyV3Result"),
        "pay-refund-notify": ("adapt", "getRefund() 返回 String")})
      self.assertEqual(set(adapted), {"mp-subscribe", "pay-notify", "pay-refund-notify"})
      # Run only our own guides with pinned releases in this fixture, never a user project or classpath.
      sources = [Path(__file__).parent / "evaluation/LegacyNotifyAcceptance.java"]
      for name, code in adapted.items():
        path = folder / (name + ".java")
        path.write_text(code, encoding="utf-8")
        sources.append(path)
      cp = os.pathsep.join(sdk.jars)
      subprocess.run(["javac", "-proc:none", "-encoding", "UTF-8", "-cp", cp, "-d", folder, *sources],
                     check=True, timeout=30)
      subprocess.run(["java", "-cp", str(folder) + os.pathsep + cp, "LegacyNotifyAcceptance"],
                     check=True, timeout=30)

  def test_480(self):
    with tempfile.TemporaryDirectory() as tmp:
      self.check_release(Path(tmp), "4.8.0", {"miniapp-phone": ("bindingRequired", "OpenID")},
                         project_version="${revision}${sha1}${changelist}")


if __name__ == "__main__":
  unittest.main()
