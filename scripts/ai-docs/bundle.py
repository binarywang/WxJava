"""Package the verified checkout and its generated method/bean indexes."""
import argparse
import json
from pathlib import Path
import posixpath
import re
import subprocess
from zipfile import ZipFile, ZIP_DEFLATED

ROOT = Path(__file__).resolve().parents[2]
REPO = "https://github.com/binarywang/WxJava"


def version_for(tag, pom):
  if not tag:
    return pom
  if not re.fullmatch(r"v\d+\.\d+\.\d+", tag) or pom not in (tag[1:], tag[1:] + ".B"):
    raise ValueError(f"正式标签 {tag} 与源码版本 {pom} 不匹配")
  return tag[1:]


def render(name, text, files, ref):
  def link(match):
    address = match[1]
    prefix = f"{REPO}/blob/{ref}/"
    if name == "llms.txt" and address.startswith(prefix):
      relative = address[len(prefix):]
      if relative.partition("#")[0] in files:
        return f"]({relative})"
    if address.startswith(("https:", "http:", "#", "mailto:")):
      return match[0]
    path, _, anchor = address.partition("#")
    target = posixpath.normpath(posixpath.join(posixpath.dirname(name), path))
    if target in files:
      return match[0]
    kind = "blob" if Path(target).suffix else "tree"
    suffix = "#" + anchor if anchor else ""
    return f"]({REPO}/{kind}/{ref}/{target}{suffix})"

  text = text.replace("/blob/develop/", f"/blob/{ref}/").replace("/tree/develop/", f"/tree/{ref}/")
  if name == "llms.txt":
    text = text.replace("指向 develop", f"优先指向包内文件，包外源码链接指向 {ref}")
    text += "\n## Offline exercises\n\n- [按场景选择空白接入项目](exercises/README.md)\n"
  return re.sub(r"\]\(([^)]+)\)", link, text)


def exercise_files():
  from evaluate import catalog, fixture
  data = catalog()
  titles = {row["id"]: row["title"] for row in data["scenarios"]}
  files = {"exercises/catalog.json": json.dumps(data, ensure_ascii=False, indent=2) + "\n"}
  lines = ["# 离线接入练习", "",
           f"评分使用源码版本 `{data['sdkVersion']}`。复制一个完整用例目录到空工作区，保留目录名，按 TASK.md 完成接入。",
           "参见[评分说明](../docs/ai/evaluation.md)和[机器可读目录](catalog.json)。", ""]
  for row in data["cases"]:
    case = row["case"]
    title = "、".join(titles[key] for key in row["scenarios"])
    lines.append(f"- [{case}]({case}/TASK.md) {title}（Java {row['java']}，{row['build']}）")
    for path, content in fixture(case, solved=False).items():
      files[f"exercises/{case}/{path.as_posix()}"] = content
  files["exercises/README.md"] = "\n".join(lines) + "\n"
  return files


def bundle(tag=None, directory=ROOT / "target"):
  def revision(value):
    return subprocess.check_output(["git", "rev-parse", "--verify", value], cwd=ROOT, text=True).strip()

  api = ROOT / "target/ai-reference"
  pom = (api / "version.txt").read_text().strip()
  version = version_for(tag, pom)
  commit = revision("HEAD")
  dirty = bool(subprocess.check_output(["git", "status", "--porcelain", "--untracked-files=normal"],
                                      cwd=ROOT, text=True).strip())
  if tag and dirty:
    raise ValueError("正式发布需要干净的工作区")
  if tag and revision(f"refs/tags/{tag}^{{commit}}") != commit:
    raise ValueError("当前提交与标签不一致")
  ref = tag or commit
  sources = ["llms.txt", "LICENSE", "docs/ai", "skills", "scripts/ai-docs/standalone-pom.xml"]
  sources.extend("scripts/ai-docs/" + file for file in
                 ("wxjava.py", "templates.py", "doctor.py", "maven.py", "gradle_catalog.py", "guide.py", "launch.py",
                  "local_sdk.py", "preflight.py", "api_index.py", "http_clients.py",
                  "plan.py", "reuse.py", "routes.py", "completeness.py", "assertions.py", "acceptance.py", "reports.py",
                  "business.py", "call_paths.py", "handoff.py",
                  "spring_beans.py", "compiled_injection.py", "wxjava_mcp.py", "mcp-requirements.txt"))
  files = {}
  for item in sources:
    source = ROOT / item
    if source.is_file():
      files[item] = source
    else:
      for path in source.rglob("*"):
        if path.is_file() and path.suffix in (".java", ".json", ".md", ".yaml") and not path.is_symlink():
          files[path.relative_to(ROOT).as_posix()] = path
  for path in api.rglob("*.json"):
    files["api/" + path.relative_to(api).as_posix()] = path
  output = directory / f"wxjava-ai-{version}.zip"
  metadata = {"version": version, "sourcePom": pom, "commit": commit, "tag": tag, "dirty": dirty}
  exercises = exercise_files()
  packaged = files.keys() | exercises.keys()
  with ZipFile(output, "w", compression=ZIP_DEFLATED) as archive:
    archive.writestr("manifest.json", json.dumps(metadata, indent=2) + "\n")
    archive.writestr("api/version.txt", version + "\n")
    for name, content in exercises.items():
      archive.writestr(name, content)
    for name, path in sorted(files.items()):
      if name.endswith(".md") or name == "llms.txt":
        text = render(name, path.read_text(encoding="utf-8"), packaged, ref)
        if name == "llms.txt" and dirty:
          text = text.replace("优先指向包内文件", "优先指向包内文件，预览包含本地变更")
        archive.writestr(name, text)
      else:
        archive.write(path, name)
  print(output)
  return output


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  parser.add_argument("--tag")
  bundle(parser.parse_args().tag or None)
