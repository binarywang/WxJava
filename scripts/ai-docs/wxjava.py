"""Local WxJava guide search and Skill management. No network calls."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
PROFILES = {"codex": ".agents/skills", "claude": ".claude/skills",
            "cursor": ".cursor/skills", "copilot": ".github/skills"}
RECEIPT = ".wxjava-installed.json"


def normalized(value):
  return re.sub(r"[\s_-]+", "", value.casefold())


def search(query, root=ROOT):
  data = json.loads((root / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
  text = normalized(query)
  matches = []
  for item in data["capabilities"]:
    for term in [item["id"], item["title"], *item["aliases"]]:
      word = normalized(term)
      if word in text:
        matches.append((word, item["id"]))
  for group in data["clarifications"]:
    for term in group["aliases"]:
      word = normalized(term)
      if word in text and not any(word in other and other != word for other, _ in matches):
        return {"question": group["question"], "candidates": group["candidates"]}
  keys = {key for word, key in matches if not any(word != longer and word in longer for longer, _ in matches)}
  return {"matches": [item for item in data["capabilities"] if item["id"] in keys]}


def content(directory):
  files = {}
  for file in sorted(directory.rglob("*")):
    if file.is_symlink():
      raise ValueError(f"不处理符号链接 {file}")
    if file.is_file() and file != directory / RECEIPT:
      files[file.relative_to(directory).as_posix()] = file.read_text(encoding="utf-8")
  return files


def fingerprints(files):
  return {name: hashlib.sha256(text.encode("utf-8")).hexdigest() for name, text in files.items()}


def manage(action, dest, root=ROOT):
  sources = sorted((root / "skills").glob("wxjava*/SKILL.md"))
  if not sources:
    raise ValueError("找不到 WxJava Skills")
  changes = {}
  for source in sources:
    name = source.parent.name
    target = dest / name
    if source.parent.is_symlink() or target.is_symlink() or target.resolve() == source.parent.resolve():
      raise ValueError(f"不能使用源目录或链接 {target}")
    desired = content(source.parent)
    if target.exists():
      if not target.is_dir():
        raise ValueError(f"目标不是目录 {target}")
      receipt = target / RECEIPT
      current = content(target)
      if not receipt.is_file() or json.loads(receipt.read_text(encoding="utf-8")) != fingerprints(current):
        raise ValueError(f"保留未托管或手动修改的目录 {target}，请先移至其他位置")
      if action != "uninstall" and current == desired:
        continue
      if action == "install":
        raise ValueError(f"{name} 已安装，请使用 update")
    elif action == "uninstall":
      continue
    changes[name] = desired

  if not changes:
    return []
  dest.mkdir(parents=True, exist_ok=True)
  with tempfile.TemporaryDirectory(dir=dest) as tmp:
    stage = Path(tmp)
    for name, files in changes.items():
      if action != "uninstall":
        folder = stage / name
        for relative, text in files.items():
          path = folder / relative
          path.parent.mkdir(parents=True, exist_ok=True)
          path.write_text(text, encoding="utf-8")
        (folder / RECEIPT).write_text(json.dumps(fingerprints(files), ensure_ascii=False), encoding="utf-8")
    replaced = []
    try:
      for name in changes:
        target = dest / name
        backup = stage / ("old-" + name)
        if target.exists():
          target.rename(backup)
        replaced.append((target, backup))
        if action != "uninstall":
          (stage / name).rename(target)
    except OSError:
      for target, backup in reversed(replaced):
        if target.exists():
          shutil.rmtree(target)
        if backup.exists():
          backup.rename(target)
      raise
  return list(changes)


def main():
  parser = argparse.ArgumentParser()
  actions = parser.add_subparsers(required=True, dest="action")
  planner = actions.add_parser("plan")
  planner.add_argument("topic")
  planner.add_argument("--answers", default="{}")
  planner.add_argument("--project", type=Path)
  planner.add_argument("--build", default="")
  planner.add_argument("--classpath-file", type=Path)
  planner.add_argument("--verify", action="store_true")
  planner.add_argument("--review", action="store_true", help="检查接入线索、业务约束和已有测试记录")
  planner.add_argument("--compare-qualifiers", action="store_true",
                       help="配合 --review 比对注入点与接口实现、候选工厂的限定注解和名称，按优先级列出 injectionChecks，不输出原值")
  planner.add_argument("--injection-summary", action="store_true",
                       help="配合 --review 和 --compare-qualifiers 仅汇总跨场景注入核对项、候选位置和扫描范围")
  planner.add_argument("--injection-detail", metavar="DETAIL_REF",
                       help="保留 --review 和 --compare-qualifiers，用摘要中的 detailRef 回查单个注入点")
  check = actions.add_parser("preflight")
  check.add_argument("scenario")
  check.add_argument("--classpath-file", type=Path, required=True)
  actions.add_parser("doctor").add_argument("project", type=Path)
  actions.add_parser("search").add_argument("query")
  for action in ("install", "update", "uninstall"):
    command = actions.add_parser(action)
    command.add_argument("--agent", choices=PROFILES, default="codex")
    scope = command.add_mutually_exclusive_group(required=True)
    scope.add_argument("--project", type=Path)
    scope.add_argument("--user", action="store_true")
    scope.add_argument("--dest", type=Path)
  args = parser.parse_args()
  if args.action == "plan":
    sys.dont_write_bytecode = True
    from zipfile import BadZipFile
    from local_sdk import LocalSdk
    from plan import plan
    try:
      sdk = LocalSdk(args.classpath_file.expanduser()) if args.classpath_file else None
      project = args.project.expanduser().resolve() if args.project else None
      result = plan(ROOT, project, sdk, args.topic, json.loads(args.answers), args.build, args.verify,
                    args.review, args.compare_qualifiers, args.injection_summary, args.injection_detail)
    except (ValueError, OSError, BadZipFile, KeyError) as error:
      parser.error(str(error))
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return
  if args.action == "preflight":
    sys.dont_write_bytecode = True
    from zipfile import BadZipFile
    from local_sdk import LocalSdk
    from preflight import preflight
    try:
      report = preflight(ROOT, LocalSdk(args.classpath_file.expanduser()), args.scenario)
    except (ValueError, OSError, BadZipFile, KeyError) as error:
      parser.error(str(error))
    print(json.dumps(report, ensure_ascii=False, indent=2))
    sys.exit({"compiled": 0, "failed": 1, "blocked": 2}[report["status"]])
  if args.action == "doctor":
    sys.dont_write_bytecode = True
    from doctor import diagnose
    try:
      print(json.dumps(diagnose(args.project), ensure_ascii=False, indent=2))
    except (ValueError, OSError) as error:
      parser.error(str(error))
    return
  if args.action == "search":
    print(json.dumps(search(args.query), ensure_ascii=False, indent=2))
    return
  if args.dest:
    dest = args.dest.expanduser()
  elif args.project:
    dest = args.project.expanduser() / PROFILES[args.agent]
  elif args.agent == "codex":
    dest = Path(os.getenv("CODEX_HOME") or Path.home() / ".codex") / "skills"
  elif args.agent == "copilot":
    dest = Path.home() / ".copilot/skills"
  else:
    dest = Path.home() / PROFILES[args.agent]
  try:
    changed = manage(args.action, dest)
  except (ValueError, OSError) as error:
    parser.error(str(error))
  print(f"{dest.resolve()}  {args.action}  {len(changed)}  {' '.join(changed)}")


if __name__ == "__main__":
  main()
