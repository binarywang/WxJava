"""Offline checks for the onboarding flow, version selection and JDK inspection."""
from io import BytesIO
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

from bundle import ROOT
from guide import guide
from launch import select_root
from local_sdk import LocalSdk, types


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
