"""Compile a selected guide against exported JARs, without running application code."""
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile

if __package__:
  from .templates import template as read_template
else:
  from templates import template as read_template


def preflight(root, sdk, scenario, template=""):
  if not re.fullmatch(r"[a-z0-9-]+", scenario):
    raise ValueError("请输入场景 ID")
  page = root / "docs/ai/scenarios" / (scenario + ".md")
  if not page.is_file() or page.is_symlink():
    raise ValueError("当前版本无此场景，请先查询场景 ID")
  if template not in ("", "main", "all"):
    raise ValueError("模板预检应选择 main 或 all")
  sources = {}
  if template:
    roles = ("controller", "service", "test") if template == "all" else ("controller", "service")
    for role in roles:
      row, = read_template(root, scenario, role)["files"]
      sources[Path(row["path"]).name] = (row["content"], 0)
  else:
    guide = page.read_text(encoding="utf-8")
    for index, block in enumerate(re.finditer(r"^```java\n(.*?)^```$", guide, re.M | re.S)):
      sources[f"Example{index}.java"] = (block.group(1), guide.count("\n", 0, block.start(1)))
    if not sources:
      raise ValueError("场景缺少 Java 示例")
  marker = root / "api/version.txt"
  if not marker.exists():
    marker = root / "target/ai-reference/version.txt"
  version = marker.read_text().strip() if marker.is_file() else None
  report = {**sdk.report(), "scenario": scenario, "indexVersion": version,
            "status": "blocked", "diagnostics": []}
  if template:
    report["template"] = template
  if sdk.missing or sdk.duplicates:
    return {**report, "next": "重新导出完整依赖并排除重复 SDK 类后重试"}
  compiler = shutil.which("javac")
  if not compiler:
    return {**report, "next": "将业务项目使用的 JDK 的 javac 加入 PATH"}
  with tempfile.TemporaryDirectory() as tmp:
    work = Path(tmp)
    for name, (code, _) in sources.items():
      (work / name).write_text(code, encoding="utf-8")
    command = [compiler, "-proc:none", "-implicit:none", "-sourcepath", tmp,
               "-encoding", "UTF-8", "-XDrawDiagnostics", "-Xmaxerrs", "10",
               "-classpath", os.pathsep.join(sdk.jars), "-d", tmp, *sources]
    env = {k: v for k, v in os.environ.items() if k not in
           ("JDK_JAVAC_OPTIONS", "JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS")}
    try:
      result = subprocess.run(command, cwd=tmp, env=env, capture_output=True, timeout=20)
    except (OSError, subprocess.TimeoutExpired):
      return {**report, "next": "编译器启动失败或超时，请检查 JDK 和导出依赖"}
    if result.returncode == 0:
      return {**report, "status": "compiled", "next": "在实际业务模块编译并执行测试"}
    for line in result.stderr.decode("utf-8", errors="replace").splitlines():
      error = re.match(r"(\w+\.java):(\d+):(\d+): (compiler\.err\.[\w.]+)", line)
      if error and error[1] in sources:
        row = {"line": sources[error[1]][1] + int(error[2]), "column": int(error[3]), "code": error[4]}
        if template:
          row["file"] = error[1]
        report["diagnostics"].append(row)
    if not report["diagnostics"]:
      return {**report, "next": "未取得示例行号，请检查编译器与依赖文件"}
    action = "按指南行号检查缺失依赖、参数和返回类型，使用 check_method_available 核对重载"
    if template:
      action = "按模板文件及行号核对 SDK 和 Spring MVC 依赖"
      if template == "all":
        action += "，并检查 Spring Test、Mockito 和 TestNG 测试依赖"
    return {**report, "status": "failed", "next": action}
