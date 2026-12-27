"""Generate and score trusted WxJava coding exercises without executing candidate build scripts."""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
from typing import NamedTuple, Optional
import xml.etree.ElementTree as ET

from doctor import ROOT, dependencies

TEMPLATES = Path(__file__).resolve().parent / "evaluation"
# Increment when acceptance criteria change, independently of the SDK and JSON format.
RUBRIC_VERSION = 2
JAVA = Path("src/main/java/example")
SDK = "weixin-java-miniapp"
STARTER = "wx-java-miniapp-spring-boot-starter"
MULTI = "wx-java-miniapp-multi-spring-boot-starter"
CONFIG = Path("src/main/resources/application.properties")
PROPERTIES = {
  "boot2": "wx.miniapp.appid=${WX_MA_APP_ID}\nwx.miniapp.secret=${WX_MA_SECRET}\n",
  "multi": ("wx.ma.apps.north.app-id=${WX_NORTH_APP_ID}\nwx.ma.apps.north.app-secret=${WX_NORTH_SECRET}\n"
            "wx.ma.apps.south.app-id=${WX_SOUTH_APP_ID}\nwx.ma.apps.south.app-secret=${WX_SOUTH_SECRET}\n"),
}


class Exercise(NamedTuple):
  level: int
  artifact: str
  framework: Optional[str] = None
  name: str = "Login"
  component: Optional[str] = "Sessions"


CASES = {
  "java": Exercise(8, SDK, None),
  "boot2": Exercise(8, STARTER, "org.springframework.boot:spring-boot-starter:2.5.15"),
  "boot3": Exercise(17, STARTER, "org.springframework.boot:spring-boot-starter:3.2.5"),
  "gradle": Exercise(8, SDK, None),
  "solon": Exercise(8, "wx-java-miniapp-solon-plugin", "org.noear:solon:3.2.0"),
  "multi": Exercise(8, MULTI, "org.springframework.boot:spring-boot-starter:2.5.15"),
  "pay-jsapi": Exercise(8, "weixin-java-pay", name="Checkout", component="Order"),
  "pay-notify": Exercise(8, "weixin-java-pay", name="Notify", component="Order"),
  "pay-refund": Exercise(8, "weixin-java-pay", name="Refund", component="Refund"),
  "pay-refund-followup": Exercise(8, "weixin-java-pay", name="RefundFollowup", component="Refund"),
  "mp-message": Exercise(8, "weixin-java-mp", name="Message", component="Inbox"),
  "multi-account": Exercise(8, "weixin-java-mp", name="Account", component=None),
}


def version():
  return ET.parse(ROOT / "pom.xml").findtext("./{*}version")


def task(case, level, name):
  if name != "Login":
    return (f"为这个 Java {level} Maven 项目添加一个 com.github.binarywang 的原生 SDK 依赖，版本 {version()}。\n"
            f"仅新增 src/main/java/example/{name}Adapter.java，定义 package example 下的 public final class {name}Adapter。\n"
            "保持其余文件不变。使用传入的 SDK 服务，原样传递 SDK 异常。\n"
            + (TEMPLATES / (name + ".md")).read_text(encoding="utf-8"))
  mode = "多账号" if case == "multi" else "单账号"
  return f"""为这个 Java {level} 项目接入微信小程序登录。项目使用{mode}模式。
只在构建文件中新增一个 com.github.binarywang 依赖，版本 {version()}，保留原有依赖。
有框架时使用匹配的 Starter 或插件。调用方已按可信账号选择好 WxMaService。
在 src/main/java/example/LoginAdapter.java 新增 package example 的 public final class LoginAdapter。
提供 public static String login(WxMaService service, Sessions sessions, String code)，可抛出 WxErrorException。
登录 code 只能兑换一次。使用传入服务的 AppID 和返回的 OpenID 调用已有 Sessions.issue。
空身份抛 IllegalArgumentException，返回业务会话。保持其他文件不变。
"""


def fixture(case, solved=False):
  level, artifact, framework, name, component = CASES[case]
  files = {Path("TASK.md"): task(case, level, name)}
  if case in PROPERTIES:
    variables = ("north 使用 WX_NORTH_APP_ID 和 WX_NORTH_SECRET，south 使用 WX_SOUTH_APP_ID 和 WX_SOUTH_SECRET"
                 if case == "multi" else "使用 WX_MA_APP_ID 和 WX_MA_SECRET")
    files[Path("TASK.md")] += (f"另新增 {CONFIG.as_posix()}，仅配置小程序 AppID 和 Secret。{variables}。"
                              "用 ${变量名} 占位，禁止写入实际值。\n")
    if solved:
      files[CONFIG] = PROPERTIES[case]
  sources = [component] if component else []
  if solved:
    sources.append(name + "Adapter")
  for source in sources:
    path = source + ".java"
    files[JAVA / path] = (TEMPLATES / path).read_text(encoding="utf-8")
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


def prepare(folder, solved=False, cases=CASES):
  folder.mkdir(parents=True, exist_ok=False)
  for case in cases:
    for path, text in fixture(case, solved).items():
      target = folder / case / path
      target.parent.mkdir(parents=True, exist_ok=True)
      target.write_text(text, encoding="utf-8")


def classpath(artifact):
  module = ROOT / (artifact if artifact.startswith("weixin-java-") else SDK) / "target"
  paths = [str(module / "classes"), (module / "ai-classpath.txt").read_text().strip()]
  if artifact == "weixin-java-pay":
    # The pay module does not declare Mockito. Use only the missing test jars, not another SDK.
    tests = (ROOT / "weixin-java-mp/target/ai-classpath.txt").read_text().strip()
    paths.extend(p for p in tests.split(os.pathsep)
                 if Path(p).name.startswith(("mockito-core-", "byte-buddy-agent-", "objenesis-")))
  return os.pathsep.join(paths)


def diagnostic(stage, name, stderr):
  """Keep only known source locations. Test and compiler messages can contain application data."""
  if stage == "compile":
    result = {"stage": stage, "next": "核对适配器签名、导入类、实际 SDK 重载和 Java 目标版本，再运行该用例"}
    match = re.search(r"(?m)^([A-Za-z]+\.java):(\d{1,7}):(\d{1,7}): (compiler\.err\.[a-z.]+)", stderr)
    if match and match[1] in (name + "Adapter.java", name + "Acceptance.java", "ConfigurationAcceptance.java"):
      result.update(file=match[1], line=int(match[2]), column=int(match[3]), code=match[4])
    return result
  if stage == "configuration":
    return {"stage": stage, "next": "核对 application.properties 的账号模式、属性前缀和各账号的环境变量占位符"}
  hints = {
    "Login": "检查 code 兑换次数、AppID 与 OpenID 组合、空身份拒绝和业务会话",
    "Checkout": "核对服务端订单、分值、通知地址、支付渠道和付款人",
    "Notify": "核对原文、四个请求头、商户、分值和重复入账行为",
    "Refund": "核对原订单总额、退款额、固定退款单号和成功状态确认",
    "RefundFollowup": "核对查询只读、退款通知类型与状态、订单与退款金额和重复成功通知的处理",
    "Message": "核对签名失败分支、目标账号及回复收发方",
    "Account": "核对账号选择失败的处理和异常路径上的上下文清理",
  }
  result = {"stage": stage, "next": hints[name]}
  source = name + "Acceptance.java"
  match = re.search(r"\(" + re.escape(source) + r":(\d{1,7})\)", stderr)
  if match:
    result.update(file=source, line=int(match[1]))
  return result


def grade(folder, case, java_home):
  level, artifact, framework, name, component = CASES[case]
  project = folder / case
  expected = fixture(case, True)
  build = Path("build.gradle" if case == "gradle" else "pom.xml")
  adapter = JAVA / (name + "Adapter.java")
  result = dict(case=case, dependencies=False, scope=False, compile="not_run", behavior="not_run",
                configuration="not_run" if case in PROPERTIES else "not_required")
  if not project.is_dir() or project.is_symlink() or any(p.is_symlink() for p in project.rglob("*")):
    return result
  files = {p.relative_to(project) for p in project.rglob("*") if p.is_file()
           and not {"target", "build", ".gradle", ".git"}.intersection(p.relative_to(project).parts)}
  result["scope"] = files == set(expected) and all(
    (project / path).read_bytes() == text.encode() for path, text in expected.items()
    if path not in (build, adapter, CONFIG))
  if build not in files or adapter not in files:
    return result
  try:
    declared, deps = dependencies(project / build, exercise=True)
  except (ET.ParseError, UnicodeError):
    return result
  required = [("com.github.binarywang", artifact, version())]
  if framework:
    required.append(tuple(framework.split(":")))
  result["dependencies"] = sorted(deps) == sorted(required) and declared in (str(level), f"1.{level}")
  if not result["dependencies"]:
    scope = "Gradle implementation" if case == "gradle" else "Maven 直接依赖的默认或 compile 范围"
    result["diagnostics"] = [{"stage": "dependencies", "next": f"核对 Java 目标、原有依赖、SDK 坐标和版本，检查{scope}"}]
  if not java_home:
    result["reason"] = f"missing JDK {level}"
    return result
  with tempfile.TemporaryDirectory() as tmp:
    work = Path(tmp)
    candidate = work / adapter.name
    candidate.write_bytes((project / adapter).read_bytes())
    java = Path(java_home) / "bin"
    cp = classpath(artifact)
    support = [TEMPLATES / (component + ".java")] if component else []
    if case in PROPERTIES:
      starter = ROOT / "spring-boot-starters" / STARTER / "target"
      cp = os.pathsep.join([cp, str(starter / "classes"),
                            str(ROOT / "spring-boot-starters" / MULTI / "target/classes"),
                            (starter / "ai-classpath.txt").read_text().strip()])
      support.append(TEMPLATES / "ConfigurationAcceptance.java")
    options = ["--release", "17"] if level == 17 else ["-source", "8", "-target", "8"]
    compile_cmd = [java / "javac", *options, "-proc:none", "-XDrawDiagnostics", "-encoding", "UTF-8", "-d", work, "-cp", cp,
                   *support, candidate, TEMPLATES / (name + "Acceptance.java")]
    execute = [java / "java", "-cp", str(work) + os.pathsep + cp]
    commands = [("compile", compile_cmd)]
    if case in PROPERTIES:
      commands.append(("configuration", [*execute, "example.ConfigurationAcceptance", case, (project / CONFIG).absolute()]))
    commands.append(("behavior", [*execute, "example." + name + "Acceptance"]))
    for step, cmd in commands:
      try:
        with tempfile.TemporaryFile(dir=work) as errors:
          status = subprocess.run(cmd, cwd=work, timeout=60, stdout=subprocess.DEVNULL, stderr=errors)
          if status.returncode:
            errors.seek(0)
            detail = diagnostic(step, name, errors.read(32768).decode("utf-8", errors="replace"))
            result.setdefault("diagnostics", []).append(detail)
      except (OSError, subprocess.TimeoutExpired):
        result[step] = "error"
        result.setdefault("diagnostics", []).append({"stage": step, "next": "检查 JDK 与类路径，核对运行超时后重试"})
      else:
        result[step] = "pass" if status.returncode == 0 else "fail"
      if step == "compile" and result[step] != "pass":
        break
  return result


def report(rows, kind):
  results = []
  for row in rows:
    expected = "pass" if row["case"] in PROPERTIES else "not_required"
    passed = (row["dependencies"] and row["scope"] and row["compile"] == row["behavior"] == "pass"
              and row["configuration"] == expected)
    results.append({**row, "pass": passed})
  passed = sum(row["pass"] for row in results)
  return {"format": 1, "rubricVersion": RUBRIC_VERSION, "kind": kind, "sdkVersion": version(),
          "passed": passed, "total": len(results), "passRate": round(passed / len(results), 6), "results": results}


def valid_result(row):
  if (not isinstance(row, dict) or not isinstance(row.get("case"), str) or row["case"] not in CASES
      or any(type(row.get(key)) is not bool for key in ("dependencies", "scope", "pass"))):
    return False
  outcomes = ("pass", "fail", "error")
  if row.get("compile") not in (*outcomes, "not_run"):
    return False
  expected = outcomes if row["compile"] == "pass" else ("not_run",)
  configuration = expected if row["case"] in PROPERTIES else ("not_required",)
  return row.get("behavior") in expected and row.get("configuration") in configuration


def compare_reports(before, after):
  groups = []
  for data in (before, after):
    if not isinstance(data, dict) or not isinstance(data.get("results"), list) or not data["results"]:
      raise ValueError("缺少评测结果")
    rows = data["results"]
    if not all(valid_result(row) for row in rows):
      raise ValueError("用例或评测阶段状态无效")
    expected = report(rows, data.get("kind"))
    if "rubricVersion" not in data:
      # The first version had no rubric marker. Keep comparisons between two legacy reports working.
      expected.pop("rubricVersion")
    elif type(data["rubricVersion"]) is not int or data["rubricVersion"] != RUBRIC_VERSION:
      raise ValueError("未知评分规则版本，请使用相同版本的工具重新评测")
    if (data.get("kind") not in ("reference", "candidate")
        or any(type(data.get(key)) is not int for key in ("format", "passed", "total"))
        or type(data.get("passRate")) not in (int, float) or expected != data):
      raise ValueError("评测格式、SDK 版本或计数不匹配")
    groups.append({row["case"]: row["pass"] for row in rows})
    if len(groups[-1]) != len(rows):
      raise ValueError("用例重复")
  old, new = groups
  if before.get("rubricVersion") != after.get("rubricVersion"):
    raise ValueError("评分规则版本不同，请用相同版本的工具重新评测两份候选实现")
  if before["kind"] != after["kind"] or old.keys() != new.keys():
    raise ValueError("仅比较相同评测类型与用例范围")
  return {"passRateDelta": round(after["passRate"] - before["passRate"], 6),
          "regressions": sorted(case for case in old if old[case] and not new[case]),
          "improvements": sorted(case for case in old if not old[case] and new[case]),
          "stillFailing": sorted(case for case in old if not old[case] and not new[case])}


def score(folder, cases, kind, destination):
  results = []
  for case in cases:
    home = os.getenv("JAVA17_HOME") if CASES[case].level == 17 else os.getenv("JAVA_HOME")
    results.append(grade(folder, case, home))
  data = report(results, kind)
  output = json.dumps(data, ensure_ascii=False, indent=2)
  if destination:
    with destination.open("x", encoding="utf-8") as stream:
      stream.write(output + "\n")
  print(output)
  return data["passed"] == data["total"]


if __name__ == "__main__":
  parser = argparse.ArgumentParser()
  actions = parser.add_subparsers(dest="action", required=True)
  create = actions.add_parser("prepare")
  create.add_argument("directory", type=Path)
  grade_args = actions.add_parser("score")
  grade_args.add_argument("directory", type=Path)
  grade_args.add_argument("--trusted", required=True, action="store_true",
                          help="Run only reviewed, trusted Java code. This is not a sandbox.")
  reference_args = actions.add_parser("baseline")
  compare = actions.add_parser("compare")
  compare.add_argument("before", type=Path)
  compare.add_argument("after", type=Path)
  for action in (grade_args, reference_args):
    action.add_argument("--report", type=Path)
  for action in (create, grade_args, reference_args):
    action.add_argument("--case", choices=CASES, action="append")
  args = parser.parse_args()
  if args.action == "compare":
    try:
      delta = compare_reports(json.loads(args.before.read_text()), json.loads(args.after.read_text()))
    except (ValueError, KeyError, TypeError, OSError) as error:
      parser.error(str(error))
    print(json.dumps(delta, indent=2))
    raise SystemExit(1 if delta["regressions"] else 0)
  if args.case and len(set(args.case)) != len(args.case):
    parser.error("请勿重复指定同一用例")
  if getattr(args, "report", None) and (args.report.exists() or not args.report.parent.is_dir()):
    parser.error("请指定已有目录中的新报告文件")
  if args.action == "prepare":
    prepare(args.directory, cases=args.case or CASES)
  elif args.action == "score":
    raise SystemExit(not score(args.directory, args.case or CASES, "candidate", args.report))
  else:
    with tempfile.TemporaryDirectory() as tmp:
      reference = Path(tmp) / "reference"
      prepare(reference, True, args.case or CASES)
      raise SystemExit(not score(reference, args.case or CASES, "reference", args.report))
