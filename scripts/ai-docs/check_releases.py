"""Compare the declared model and guide preflight with pinned, released SDKs in a private Maven fixture."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

from launch import sdk_version
from local_sdk import LocalSdk
from plan import ROOT, plan
from handoff import handoff


def resolve(folder, version, project_version):
  app = folder / "app"
  app.mkdir()
  coords = f"<groupId>example</groupId><artifactId>shop</artifactId><version>{project_version}</version>"
  modules = {f"<groupId>com.github.binarywang</groupId><artifactId>weixin-java-{name}</artifactId>": source
             for name, source in (("miniapp", "${wx.version}"), ("mp", "${wx.version}"),
                                  ("cp", "${wx.version}"), ("pay", "${project.version}"))}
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
  def check_release(self, folder, version, failures, project_version="1"):
    sdk = resolve(folder, version, project_version)
    self.assertEqual(sdk_version("auto", None, folder, "app/pom.xml"), version)
    self.assertEqual(sdk_version("auto", sdk, None), version)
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
    adapted = {}
    for scenario in ("miniapp-login", "miniapp-phone", "miniapp-subscribe", "mp-subscribe", "mp-template",
                     "mp-oauth", "website-login", "cp-oauth", "cp-message",
                     "pay-jsapi", "pay-order-query", "pay-refund", "pay-notify",
                     "pay-refund-query", "pay-refund-notify"):
      with self.subTest(version=version, scenario=scenario):
        result = plan(ROOT, folder, sdk, scenario, {}, build="app/pom.xml", verify=True)
        item, = result["dependencies"]
        self.assertEqual((item["action"], item["resolvedVersion"]), ("reuse", version))
        step, = result["steps"]
        strategy = step["compatibility"]
        if scenario not in failures:
          self.assertEqual(step["preflight"]["status"], "compiled", step["preflight"])
          self.assertEqual(strategy["strategy"], "compiledFallback")
          self.assertTrue(step["examples"])
          self.assertNotIn("adaptation", strategy)
          continue
        expected, hint = failures[scenario]
        self.assertEqual(step["preflight"]["status"], "failed", step["preflight"])
        self.assertTrue(step["preflight"]["diagnostics"])
        self.assertFalse(step["examples"])
        self.assertEqual(strategy["strategy"], expected)
        self.assertIn(hint, strategy["next"])
        if scenario == "miniapp-phone":
          self.assertNotIn("adaptation", strategy)
          continue
        self.assertEqual(result["status"], "review")
        self.assertEqual(strategy["adaptation"]["status"], "compiled")
        self.assertIn("适配示例已编译", handoff(result)["markdown"])
        adapted[scenario], = strategy["adaptation"]["examples"]
    return sdk, adapted

  def test_410(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      sdk, adapted = self.check_release(folder, "4.1.0", {
        "miniapp-phone": ("adapt", "getPhoneNoInfo"),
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
