"""Compare the declared model and guide preflight with pinned, released SDKs in a private Maven fixture."""
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

from launch import sdk_version
from local_sdk import LocalSdk
from plan import ROOT, plan
from preflight import preflight


def resolve(folder, version):
  app = folder / "app"
  app.mkdir()
  coords = "<groupId>example</groupId><artifactId>shop</artifactId><version>1</version>"
  modules = ["<groupId>com.github.binarywang</groupId><artifactId>weixin-java-" + name + "</artifactId>"
             for name in ("miniapp", "pay")]
  managed = "".join("<dependency>" + entry + "<version>${wx.version}</version></dependency>" for entry in modules)
  direct = "".join("<dependency>" + entry + "</dependency>" for entry in modules)
  (folder / "pom.xml").write_text(f"""<project><modelVersion>4.0.0</modelVersion>{coords}<packaging>pom</packaging>
    <properties><wx.version>{version}</wx.version></properties>
    <dependencyManagement><dependencies>{managed}</dependencies></dependencyManagement></project>""")
  (app / "pom.xml").write_text(f"""<project><modelVersion>4.0.0</modelVersion>
    <parent>{coords}</parent><artifactId>app</artifactId><dependencies>{direct}</dependencies></project>""")
  cp = folder / "classpath.txt"
  subprocess.run([os.getenv("MVN", "./mvnw"), "-B", "-ntp", "-f", app / "pom.xml",
                  "org.apache.maven.plugins:maven-dependency-plugin:3.6.1:build-classpath",
                  f"-Dmdep.outputFile={cp}"], cwd=ROOT, check=True, timeout=180)
  return LocalSdk(cp)


class ReleasedSdkTest(unittest.TestCase):
  def check_release(self, folder, version, failures):
    sdk = resolve(folder, version)
    self.assertEqual(sdk_version("auto", None, folder, "app/pom.xml"), version)
    self.assertEqual(sdk_version("auto", sdk, None), version)
    for scenario in ("miniapp-login", "miniapp-phone", "pay-jsapi", "pay-refund", "pay-notify",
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
          continue
        expected, hint = failures[scenario]
        self.assertEqual(step["preflight"]["status"], "failed", step["preflight"])
        self.assertTrue(step["preflight"]["diagnostics"])
        self.assertFalse(step["examples"])
        self.assertEqual(strategy["strategy"], expected)
        self.assertIn(hint, strategy["next"])
    return sdk

  def test_410(self):
    with tempfile.TemporaryDirectory() as tmp:
      folder = Path(tmp)
      sdk = self.check_release(folder, "4.1.0", {"miniapp-phone": ("adapt", "getPhoneNoInfo"),
                                                 "pay-notify": ("adapt", "WxPayOrderNotifyV3Result"),
                                                 "pay-refund-notify": ("adapt", "getRefund() 返回 String")})
      # Recompile each documented change in the private fixture.
      for scenario, old, new in (
          ("pay-notify", "WxPayNotifyV3Result", "WxPayOrderNotifyV3Result"),
          ("pay-refund-notify", "Integer refund = notice.getResult().getAmount().getRefund();",
           'String rawRefund = notice.getResult().getAmount().getRefund();\n'
           '    Integer refund = rawRefund != null && rawRefund.matches("[0-9]{1,10}") ? Integer.valueOf(rawRefund) : null;')):
        guide = Path(f"docs/ai/scenarios/{scenario}.md")
        (folder / guide).parent.mkdir(parents=True, exist_ok=True)
        text = (ROOT / guide).read_text(encoding="utf-8")
        self.assertIn(old, text)
        (folder / guide).write_text(text.replace(old, new), encoding="utf-8")
        result = preflight(folder, sdk, scenario)
        self.assertEqual(result["status"], "compiled", result["diagnostics"])

  def test_480(self):
    with tempfile.TemporaryDirectory() as tmp:
      self.check_release(Path(tmp), "4.8.0", {"miniapp-phone": ("bindingRequired", "OpenID")})


if __name__ == "__main__":
  unittest.main()
