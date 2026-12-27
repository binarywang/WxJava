"""Compile a selected guide against exported JARs, without running application code."""
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile


def preflight(root, sdk, scenario):
  if not re.fullmatch(r"[a-z0-9-]+", scenario):
    raise ValueError("请输入场景 ID")
  page = root / "docs/ai/scenarios" / (scenario + ".md")
  if not page.is_file() or page.is_symlink():
    raise ValueError("当前版本无此场景，请先查询场景 ID")
  guide = page.read_text(encoding="utf-8")
  blocks = list(re.finditer(r"^```java\n(.*?)^```$", guide, re.M | re.S))
  if not blocks:
    raise ValueError("场景缺少 Java 示例")
  marker = root / "api/version.txt"
  if not marker.exists():
    marker = root / "target/ai-reference/version.txt"
  version = marker.read_text().strip() if marker.is_file() else None
  report = {**sdk.report(), "scenario": scenario, "indexVersion": version,
            "status": "blocked", "diagnostics": []}
  if sdk.missing or sdk.duplicates:
    return {**report, "next": "重新导出完整依赖并排除重复 SDK 类后重试"}
  compiler = shutil.which("javac")
  if not compiler:
    return {**report, "next": "将业务项目使用的 JDK 的 javac 加入 PATH"}
  with tempfile.TemporaryDirectory() as tmp:
    work = Path(tmp)
    sources = {}
    for i, block in enumerate(blocks):
      name = f"Example{i}.java"
      sources[name] = guide.count("\n", 0, block.start(1))
      (work / name).write_text(block.group(1), encoding="utf-8")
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
      error = re.match(r"(Example\d+\.java):(\d+):(\d+): (compiler\.err\.[\w.]+)", line)
      if error and error[1] in sources:
        report["diagnostics"].append({"line": sources[error[1]] + int(error[2]),
                                      "column": int(error[3]), "code": error[4]})
    if not report["diagnostics"]:
      return {**report, "next": "未取得示例行号，请检查编译器与依赖文件"}
    return {**report, "status": "failed", "next": "按指南行号检查缺失依赖、参数和返回类型，使用 check_method_available 核对重载"}
