"""Select immutable, data-only SDK indexes. Download only on explicit startup opt-in."""
import json
from pathlib import Path
import re
import shutil
import tempfile
from urllib.request import urlopen
from zipfile import ZipFile


def sdk_version(requested, local, project, build=""):
  """Prefer resolved JAR coordinates over declarations when selecting a guide."""
  if requested != "auto":
    return requested
  if __package__:
    from .doctor import diagnose
  else:
    from doctor import diagnose
  if local:
    versions = {item["version"] for item in local.artifacts}
  elif project:
    rows = [row for row in diagnose(project)["projects"] if not build or row["build"] == build]
    if any(f["code"] == "unresolved_gradle_catalog" for row in rows for f in row["findings"]):
      raise ValueError("无法完整读取 Gradle 版本目录，请提供已解析 classpath 或显式指定 --sdk-version")
    if any(f["code"] == "runtime_version_mismatch" for row in rows for f in row["findings"]):
      raise ValueError("编译和运行时声明的 WxJava 版本不一致，请核对两份类路径后提供已解析 classpath 或显式指定 --sdk-version")
    versions = {d["version"] for row in rows for d in row["dependencies"]}
  else:
    versions = set()
  if len(versions) != 1 or None in versions:
    raise ValueError("不能确定唯一版本，请提供已解析 classpath 或显式指定 --sdk-version")
  return versions.pop()


def select_root(root, version, cache, fetch=False):
  if not version:
    return root
  if not re.fullmatch(r"\d+\.\d+\.\d+(?:\.B)?", version):
    raise ValueError("SDK 版本应为 X.Y.Z 或 X.Y.Z.B")
  for folder in (root, cache / version):
    for location in ("api", "target/ai-reference"):
      marker = folder / location / "version.txt"
      if marker.exists() and marker.read_text().strip() == version:
        return folder
  if not fetch or version.endswith(".B"):
    raise ValueError(f"无 {version} 本地索引。可用同版源码生成索引，或省略 --sdk-version，"
                     "在 plan 或 preflight 中用 --classpath-file 核对实际 JAR，plan 需加 --verify")
  url = f"https://github.com/binarywang/WxJava/releases/download/v{version}/wxjava-ai-{version}.zip"
  cache.mkdir(parents=True, exist_ok=True)
  dest = cache / version
  if dest.exists():
    raise ValueError("缓存目录版本不符，请检查后再试")
  with tempfile.TemporaryDirectory(dir=cache) as tmp:
    archive = Path(tmp) / "data.zip"
    with urlopen(url, timeout=30) as response, archive.open("wb") as output:
      shutil.copyfileobj(response, output)
    stage = Path(tmp) / "index"
    with ZipFile(archive) as package:
      meta = json.loads(package.read("manifest.json"))
      if meta.get("version") != version or meta.get("tag") != "v" + version or meta.get("dirty"):
        raise ValueError("文档包与 SDK 发布标签不匹配")
      for item in package.infolist():
        name = item.filename
        if (name.startswith(("api/", "docs/ai/")) and name.endswith((".json", ".txt", ".md")) or
            re.fullmatch(r"docs/ai/templates/[a-z0-9-]+/[A-Za-z0-9]+\.java", name)):
          package.extract(item, stage)
    for name in ("api/modules.json", "docs/ai/capabilities.json", "docs/ai/configuration.md"):
      if not (stage / name).is_file():
        raise ValueError("文档包缺少必要数据")
    if (stage / "api/version.txt").read_text().strip() != version:
      raise ValueError("索引版本不一致")
    stage.rename(dest)
  return dest
