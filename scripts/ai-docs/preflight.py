"""Compile a selected guide against exported JARs, without running application code."""
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile

if __package__:
  from .doctor import index_version
  from .local_sdk import code_api_issue, mp_subscription_issue, phone_api_issue
  from .templates import NATIVE_TEMPLATES, compose, select_test_framework
else:
  from doctor import index_version
  from local_sdk import code_api_issue, mp_subscription_issue, phone_api_issue
  from templates import NATIVE_TEMPLATES, compose, select_test_framework


MULTI_SOLON = "wx-java-miniapp-multi-solon-plugin"
NATIVE_MA = "weixin-java-miniapp"


MP_SERVICES = {
  "wx-java-mp-multi-spring-boot-starter": "com.binarywang.spring.starter.wxjava.mp.service",
  "wx-java-mp-multi-solon-plugin": "com.binarywang.solon.wxjava.mp_multi.service",
}


def account_guide(page, artifact=None, sdk=None):
  """Use the configured account registry, including its null result for unknown accounts."""
  if artifact is None and sdk and not sdk.missing and not sdk.duplicates:
    wrappers = {row["artifact"] for row in sdk.artifacts if row["artifact"].startswith("wx-java-mp-")}
    if len(wrappers) == 1:
      artifact = next(iter(wrappers))
  if artifact not in MP_SERVICES:
    return page
  signature = "read(WxMpService mp, String account)"
  selection = " || !mp.switchover(account)"
  read = "      return mp.getMenuService().menuGet();"
  if any(page.count(marker) != 1 for marker in (signature, selection, read)):
    raise ValueError("当前版本的公众号指南无法适配多账号组件，请核对 WxMpMultiServices 和实际 JAR")
  return (page.replace("适用于原生 Java 已用 setMultiConfigStorages 注册多个公众号的顶层任务。",
                       f"使用 `{artifact}` 的顶层任务按 `wx.mp.apps` 配置键选择服务。")
          .replace("import me.chanjar.weixin.mp.api.WxMpService;",
                   f"import {MP_SERVICES[artifact]}.WxMpMultiServices;\nimport me.chanjar.weixin.mp.api.WxMpService;")
          .replace(signature, "read(WxMpMultiServices services, String account)")
          .replace(selection, "")
          .replace(read, """      WxMpService mp = services.getWxMpService(account);
      if (mp == null) {
        throw new IllegalArgumentException("未知公众号");
      }
""" + read))


def tenant_guide(page, artifact=None, sdk=None):
  """Keep the tenant checks identical across Spring, Solon and native SDK examples."""
  if artifact is None and sdk and not sdk.missing and not sdk.duplicates:
    names = {row["artifact"] for row in sdk.artifacts}
    wrappers = {name for name in names if name.startswith("wx-java-miniapp-")}
    if wrappers == {MULTI_SOLON}:
      artifact = MULTI_SOLON
    elif not wrappers and NATIVE_MA in names:
      artifact = NATIVE_MA
  intro = "下方示例使用 Spring Boot 多账号 Starter。"
  spring = "import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;"
  if artifact == MULTI_SOLON:
    return (page.replace(intro, "下方示例使用 Solon 多账号插件。")
            .replace(spring, "import com.binarywang.solon.wxjava.miniapp.service.WxMaMultiServices;"))
  if artifact == NATIVE_MA:
    return (page.replace(intro, "下方示例使用原生 SDK 和服务端维护的租户服务映射。")
            .replace(spring, "import java.util.Map;")
            .replace("WxMaMultiServices services", "Map<String, WxMaService> services")
            .replace("services.getWxMaService(tenant)", "services.get(tenant)"))
  return page


def preflight(root, sdk, scenario, template="", test_framework=None, *, include_scenarios=None,
              miniapp_mode=None, java_package=None, tenant_artifact=None):
  if include_scenarios and not template:
    raise ValueError("组合预检仅支持模板，请选择 --template main 或 all")
  scenarios = [scenario, *(include_scenarios or [])]
  for name in scenarios:
    if not re.fullmatch(r"[a-z0-9-]+", name):
      raise ValueError("请输入场景 ID")
    page = root / "docs/ai/scenarios" / (name + ".md")
    if not page.is_file() or page.is_symlink():
      raise ValueError("当前版本无此场景，请先查询场景 ID")
  if template not in ("", "main", "all"):
    raise ValueError("模板预检应选择 main 或 all")
  if test_framework is not None and template != "all":
    raise ValueError("选择测试框架需要预检完整模板 all")
  if java_package is not None and not template:
    raise ValueError("指定 Java 包名需要预检模板 main 或 all")
  if miniapp_mode is not None and not template:
    raise ValueError("选择小程序账号模式需要预检模板 main 或 all")
  sources = {}
  if template:
    framework = select_test_framework(test_framework, sdk)
    roles = ("controller", "service", "test") if template == "all" else ("controller", "service")
    if scenario in NATIVE_TEMPLATES:
      roles = ("service", "test") if template == "all" else ("service",)
    for role in roles:
      selection = compose(root, scenarios, role, test_framework=framework if role == "test" else None,
                          local=None if sdk.missing or sdk.duplicates else sdk, miniapp_mode=miniapp_mode,
                          java_package=java_package)
      for row in selection["files"]:
        sources[Path(row["path"]).name] = (row["content"], 0)
  else:
    guide = page.read_text(encoding="utf-8")
    if scenario == "multi-tenant":
      guide = tenant_guide(guide, tenant_artifact, sdk)
    elif scenario == "multi-account":
      guide = account_guide(guide, tenant_artifact, sdk)
    for index, block in enumerate(re.finditer(r"^```java\n(.*?)^```$", guide, re.M | re.S)):
      sources[f"Example{index}.java"] = (block.group(1), guide.count("\n", 0, block.start(1)))
    if not sources:
      raise ValueError("场景缺少 Java 示例")
  report = {**sdk.report(), "scenario": scenario, "indexVersion": index_version(root),
            "status": "blocked", "diagnostics": []}
  if template:
    report["template"] = template
    if java_package is not None:
      report["javaPackage"] = java_package
    if include_scenarios:
      report["scenarios"] = scenarios
    if template == "all":
      report["testFramework"] = framework
  result = _compile(sdk, sources, report, template)
  if result["status"] == "failed" and {"miniapp-code", "open-miniapp"}.intersection(scenarios):
    issue = code_api_issue(sdk, (source for source, _ in sources.values()))
    if issue:
      result["next"] = issue + "。请保留页面检查与正式版环境。" + result["next"]
  if template and "mp-subscribe" in scenarios and result["status"] == "failed":
    issue = mp_subscription_issue(sdk)
    if issue:
      result["next"] = issue + "。请按旧版公众号订阅通知指南适配。" + result["next"]
  if "miniapp-phone" in scenarios and result["status"] == "failed":
    issue = phone_api_issue(sdk, (source for source, _ in sources.values()))
    if issue:
      result["next"] = issue[1] + "。" + result["next"]
  return result


def adapt_notification(sdk, scenario, examples):
  """Recompile only known changes to a single notification guide, never an application source."""
  if len(examples) != 1:
    return None
  code, = examples
  if scenario == "mp-subscribe":
    signature = "static String send(WxMpService mp, String openId, String templateId, Map<String, String> fields)"
    call = "return mp.getSubscribeMsgService().send(message);"
    if code.count(signature) != 1 or code.count(call) != 1:
      return None
    code = code.replace(signature, signature.replace("static String", "static void"))
    code = code.replace(call, "mp.getSubscribeMsgService().send(message);")
  elif scenario == "pay-notify":
    old = "WxPayNotifyV3Result"
    if code.count(old) != 2 or ("import com.github.binarywang.wxpay.bean.notify." + old + ";") not in code:
      return None
    code = code.replace(old, "WxPayOrderNotifyV3Result")
  elif scenario == "pay-refund-notify":
    old = "Integer refund = notice.getResult().getAmount().getRefund();"
    if code.count(old) != 1 or "if (refund == null || refund <= 0)" not in code:
      return None
    code = code.replace(old, '''String rawRefund = notice.getResult().getAmount().getRefund();
    long cents = rawRefund != null && rawRefund.matches("[0-9]{1,10}") ? Long.parseLong(rawRefund) : 0;
    Integer refund = cents > 0 && cents <= Integer.MAX_VALUE ? Integer.valueOf((int) cents) : null;''')
  else:
    return None
  result = _compile(sdk, {"Adapted.java": (code, 0)}, {"status": "blocked", "diagnostics": []})
  if result["status"] == "compiled":
    return {"status": "compiled", "examples": [code]}
  return {"status": result["status"]}


def _compile(sdk, sources, report, template=""):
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
      native = report["scenario"] in NATIVE_TEMPLATES
      action = "按模板文件及行号核对 SDK 依赖" if native else "按模板文件及行号核对 SDK 和 Spring MVC 依赖"
      if template == "all":
        framework = report["testFramework"]
        action += ("，并检查 Mockito 和 " if native else "，并检查 Spring Test、Mockito 和 ") + ("JUnit 5" if framework == "junit5" else "TestNG") + " 测试依赖"
        if framework not in sdk.test_frameworks and len(sdk.test_frameworks) == 1:
          other = next(iter(sdk.test_frameworks))
          action += f"。当前清单识别到 {other}，确认后用 --test-framework {other} 或 MCP 的 test_framework 重新预检和导出"
    return {**report, "status": "failed", "next": action}
