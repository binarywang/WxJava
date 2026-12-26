import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
from zipfile import ZipFile

from bundle import bundle, render, version_for
from wxjava import ROOT, manage, search


class GuideToolsTest(unittest.TestCase):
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
        manage("install", root / "installed", root)
        skill = (root / "installed/wxjava/SKILL.md").read_text(encoding="utf-8")
        self.assertNotIn("/blob/develop/", skill)
        self.assertIn(meta["commit"], skill)


if __name__ == "__main__":
  unittest.main()
