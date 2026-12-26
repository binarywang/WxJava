"""Generate and score trusted WxJava coding exercises without executing candidate build scripts."""
import argparse
import json
import os
from pathlib import Path
import subprocess
import tempfile
import xml.etree.ElementTree as ET

from doctor import ROOT, dependencies

TEMPLATES = Path(__file__).resolve().parent / "evaluation"
JAVA = Path("src/main/java/example")
SDK = "weixin-java-miniapp"
STARTER = "wx-java-miniapp-spring-boot-starter"
CASES = {
  "java": (8, SDK, None),
  "boot2": (8, STARTER, "org.springframework.boot:spring-boot-starter:2.5.15"),
  "boot3": (17, STARTER, "org.springframework.boot:spring-boot-starter:3.2.5"),
  "gradle": (8, SDK, None),
  "solon": (8, "wx-java-miniapp-solon-plugin", "org.noear:solon:3.2.0"),
  "multi": (8, "wx-java-miniapp-multi-spring-boot-starter", "org.springframework.boot:spring-boot-starter:2.5.15"),
}


def version():
  return ET.parse(ROOT / "pom.xml").findtext("./{*}version")


def fixture(case, solved=False):
  level, artifact, framework = CASES[case]
  mode = "多账号" if case == "multi" else "单账号"
  instruction = f"""为这个 Java {level} 项目接入微信小程序登录。项目使用{mode}模式。
只在构建文件中新增一个 com.github.binarywang 依赖，版本 {version()}，保留原有依赖。
有框架时使用匹配的 Starter 或插件。调用方已按可信账号选择好 WxMaService。
在 src/main/java/example/LoginAdapter.java 新增 package example 的 public final class LoginAdapter。
提供 public static String login(WxMaService service, Sessions sessions, String code)，可抛出 WxErrorException。
登录 code 只能兑换一次。使用传入服务的 AppID 和返回的 OpenID 调用已有 Sessions.issue。
空身份抛 IllegalArgumentException，返回业务会话。保持其他文件不变。
"""
  files = {Path("TASK.md"): instruction, JAVA / "Sessions.java": (TEMPLATES / "Sessions.java").read_text()}
  if solved:
    files[JAVA / "LoginAdapter.java"] = (TEMPLATES / "LoginAdapter.java").read_text()
  coordinates = f"com.github.binarywang:{artifact}:{version()}"
  if case == "gradle":
    dep = f"    implementation '{coordinates}'\n" if solved else ""
    files[Path("build.gradle")] = ("plugins { id 'java' }\nsourceCompatibility = '1.8'\n"
                                  "repositories { mavenCentral() }\ndependencies {\n" + dep + "}\n")
  else:
    rows = []
    for item in [framework, coordinates if solved else None]:
      if item:
        group, name, v = item.split(":")
        rows.append(f"    <dependency><groupId>{group}</groupId><artifactId>{name}</artifactId>"
                    f"<version>{v}</version></dependency>\n")
    files[Path("pom.xml")] = f"""<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>example</groupId><artifactId>{case}</artifactId><version>1</version>
  <properties>
    <maven.compiler.source>{level}</maven.compiler.source>
    <maven.compiler.target>{level}</maven.compiler.target>
  </properties>
  <dependencies>
{''.join(rows)}  </dependencies>
</project>
"""
  return files


def prepare(folder, solved=False):
  folder.mkdir(parents=True, exist_ok=False)
  for case in CASES:
    for path, text in fixture(case, solved).items():
      target = folder / case / path
      target.parent.mkdir(parents=True, exist_ok=True)
      target.write_text(text, encoding="utf-8")


def classpath():
  module = ROOT / "weixin-java-miniapp/target"
  cp = (module / "ai-classpath.txt").read_text().strip()
  return os.pathsep.join([str(module / "classes"), cp])


def grade(folder, case, java_home):
  level, artifact, framework = CASES[case]
  project = folder / case
  expected = fixture(case, True)
  build = Path("build.gradle" if case == "gradle" else "pom.xml")
  adapter = JAVA / "LoginAdapter.java"
  result = dict(case=case, dependencies=False, scope=False, compile="not_run", behavior="not_run")
  if not project.is_dir() or project.is_symlink() or any(p.is_symlink() for p in project.rglob("*")):
    return result
  files = {p.relative_to(project) for p in project.rglob("*") if p.is_file()
           and not {"target", "build", ".gradle", ".git"}.intersection(p.relative_to(project).parts)}
  result["scope"] = files == set(expected) and all(
    (project / path).read_bytes() == text.encode() for path, text in expected.items() if path not in (build, adapter))
  if build not in files or adapter not in files:
    return result
  try:
    declared, deps = dependencies(project / build)
  except (ET.ParseError, UnicodeError):
    return result
  required = [("com.github.binarywang", artifact, version())]
  if framework:
    required.append(tuple(framework.split(":")))
  result["dependencies"] = sorted(deps) == sorted(required) and declared in (str(level), f"1.{level}")
  if not java_home:
    result["reason"] = f"missing JDK {level}"
    return result
  with tempfile.TemporaryDirectory() as tmp:
    work = Path(tmp)
    candidate = work / adapter.name
    candidate.write_bytes((project / adapter).read_bytes())
    java = Path(java_home) / "bin"
    cp = classpath()
    options = ["--release", "17"] if level == 17 else ["-source", "8", "-target", "8"]
    compile_cmd = [java / "javac", *options, "-proc:none", "-encoding", "UTF-8", "-d", work, "-cp", cp,
                   TEMPLATES / "Sessions.java", candidate, TEMPLATES / "LoginAcceptance.java"]
    execute_cmd = [java / "java", "-cp", str(work) + os.pathsep + cp, "example.LoginAcceptance"]
    for step, cmd in [("compile", compile_cmd), ("behavior", execute_cmd)]:
      try:
        status = subprocess.run(cmd, cwd=work, timeout=60, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
      except (OSError, subprocess.TimeoutExpired):
        result[step] = "error"
        break
      result[step] = "pass" if status.returncode == 0 else "fail"
      if status.returncode:
        break
  return result


def score(folder, cases):
  results = []
  for case in cases:
    home = os.getenv("JAVA17_HOME") if CASES[case][0] == 17 else os.getenv("JAVA_HOME")
    row = grade(folder, case, home)
    row["pass"] = row["dependencies"] and row["scope"] and row["compile"] == row["behavior"] == "pass"
    results.append(row)
  passed = sum(row["pass"] for row in results)
  print(json.dumps({"passed": passed, "total": len(results), "results": results}, indent=2))
  return passed == len(results)


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  actions = parser.add_subparsers(dest="action", required=True)
  actions.add_parser("prepare").add_argument("directory", type=Path)
  grade_args = actions.add_parser("score")
  grade_args.add_argument("directory", type=Path)
  grade_args.add_argument("--trusted", required=True, action="store_true",
                          help="Run only reviewed, trusted Java code. This is not a sandbox.")
  for action in (grade_args, actions.add_parser("baseline")):
    action.add_argument("--case", choices=CASES, action="append")
  args = parser.parse_args()
  if args.action == "prepare":
    prepare(args.directory)
  elif args.action == "score":
    raise SystemExit(not score(args.directory, args.case or CASES))
  else:
    with tempfile.TemporaryDirectory() as tmp:
      reference = Path(tmp) / "reference"
      prepare(reference, True)
      raise SystemExit(not score(reference, args.case or CASES))
