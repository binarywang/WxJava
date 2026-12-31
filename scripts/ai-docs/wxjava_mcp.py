"""Local stdio MCP tools for a WxJava checkout or extracted AI documentation bundle."""
import argparse
from pathlib import Path
import re
import sys
from typing import Optional
from zipfile import BadZipFile

from mcp.server.fastmcp import FastMCP
from mcp.types import ToolAnnotations

if __package__:
  from .api_index import Index, resolve
  from .doctor import diagnose
  from .guide import guide
  from .handoff import handoff as render_handoff
  from .launch import sdk_version, select_root
  from .local_sdk import LocalSdk
  from .preflight import account_guide, preflight, tenant_guide
  from .plan import plan
  from .templates import compose
  from .wxjava import ROOT, search, troubleshoot
else:
  from api_index import Index, resolve
  from doctor import diagnose
  from guide import guide
  from handoff import handoff as render_handoff
  from launch import sdk_version, select_root
  from local_sdk import LocalSdk
  from preflight import account_guide, preflight, tenant_guide
  from plan import plan
  from templates import compose
  from wxjava import ROOT, search, troubleshoot


def window(items, offset, limit):
  if offset < 0 or not 1 <= limit <= 50:
    raise ValueError("offset 不能为负，limit 应在 1 到 50 之间")
  return {"total": len(items), "offset": offset, "items": items[offset:offset + limit]}


def create_server(project=None, previous=None, local=None, root=ROOT):
  index = Index(root)
  docs = root / "docs/ai"
  guides = {p.stem: p for p in (docs / "scenarios").glob("*.md")}
  config = (docs / "configuration.md").read_text(encoding="utf-8")
  sections = re.split(r"^## ([a-z]+)\s*$", config, flags=re.M)
  configurations = dict(zip(sections[1::2], sections[2::2]))
  server = FastMCP("WxJava", log_level="WARNING", instructions="本地只读 WxJava SDK 索引。先查业务场景，再按实际依赖版本核对接口。")
  hints = ToolAnnotations(readOnlyHint=True, destructiveHint=False, openWorldHint=False)

  @server.tool(annotations=hints)
  def troubleshoot_error(product: str, code: str) -> dict:
    """按 miniapp、mp、cp 或 channel 和五位错误码查询排查步骤，不传原始日志。"""
    return troubleshoot(product, code)

  @server.tool(annotations=hints)
  def search_capability(query: str) -> dict:
    """按中文业务需求检索指南。无追问时将返回的 topic 和 answers 一起传入 plan_integration，避免丢失加密等要求。"""
    if not query.strip():
      raise ValueError("请输入业务需求")
    return {"version": index.version, **search(query, root)}

  @server.tool(annotations=hints)
  def search_api(query: str, module: str = "", offset: int = 0, limit: int = 10) -> dict:
    """按服务名、方法名或 Javadoc 关键词搜索。module 可用 miniapp、pay 等简称。"""
    term = query.strip().casefold()
    if not term:
      raise ValueError("请输入关键词")
    hits = []
    for name, group in sorted(index.services.items()):
      if module and group not in (module, "weixin-java-" + module):
        continue
      service = index.service(name)
      for item in service["methods"]:
        text = " ".join([item["name"], name, item["description"]]).casefold()
        if term in text:
          hits.append({"module": group, "service": name, "method": item["name"],
                       "parameters": item["parameters"], "deprecated": item["deprecated"] or service["deprecated"],
                       "summary": item["description"][:160]})
    hits.sort(key=lambda hit: (hit["method"].casefold() != term, hit["deprecated"]))
    return {"version": index.version, **window(hits, offset, limit)}

  @server.tool(annotations=hints)
  def get_method(service: str, method: str) -> dict:
    """返回指定 Service 直接声明的全部同名重载、异常、源码行和相关导入。"""
    data = index.service(service)
    matches = [m for m in data["methods"] if m["name"] == method]
    if not matches:
      raise ValueError("未找到直接声明的方法，请检查父接口和版本")
    used = " ".join(str(row) for row in matches)
    imports = [imp for imp in data["imports"] if imp.endswith(".*") or imp.split(".")[-1] in used]
    return {"version": index.version, **data, "methods": matches, "imports": imports}

  @server.tool(annotations=hints)
  def get_bean(name: str, accessor: str = "") -> dict:
    """查询 Bean 或配置类的字段、序列化注解和已编译的公开 getter/setter。支持全限定名及外部类.内部类。
    accessor 可按精确方法名筛选重载，如 getMchId。仅含本类直接声明，接入前按业务项目的实际 JAR 核对。"""
    return index.bean(name, accessor)

  @server.tool(annotations=hints)
  def get_example(scenario: str, template: str = "", include_scenarios: Optional[list[str]] = None,
                  maven_sdk: Optional[str] = None, test_framework: Optional[str] = None,
                  miniapp_mode: Optional[str] = None, java_package: Optional[str] = None, mp_encrypted: bool = False) -> dict:
    """按场景 ID 读取指南。plan_integration 步骤含 template 时可用 template 参数读取模板。Java 配置模板仅支持 all、service 或 test，单独导出。
    multi-account 按 classpath 复用公众号多账号组件，未提供清单时使用原生 SDK。Spring MVC 模板
    取 all、controller、service、test 或 config。include_scenarios 可追加共用同一产品账号的模板。
    若有 template.scenarios，首项用作 scenario，其余作为 include_scenarios。已有多租户登录时只选 miniapp-phone，
    miniapp_mode 取 template.miniappMode（single 或 multi），省略时按实际 Starter 判断，无依据时默认单账号。
    若 template.mpEncrypted 为 true，导出与预检均传 mp_encrypted=true。
    源码模板可用 java_package 指定业务包名，默认 example.wxjava。
    组合模板按产品合并配置，按 integration 对接现有业务组件。all 或 test 可指定 test_framework 为
    junit5、testng（默认）或 auto（从测试 classpath 确认唯一框架），请与预检保持一致。
    template=all 时可用 maven_sdk 指定 WxJava 版本或 auto，附带独立测试 POM。
    若含 maven.starterTest，运行测试还会验证示例 Starter 的真实装配。只返回文件，不执行 Maven。"""
    if scenario not in guides:
      raise ValueError("未知场景，请先调用 search_capability")
    if template:
      return {"version": index.version, **compose(root, [scenario, *(include_scenarios or [])], template,
                                                 maven_sdk=maven_sdk, local=local, test_framework=test_framework,
                                                 miniapp_mode=miniapp_mode, java_package=java_package, mp_encrypted=mp_encrypted)}
    if mp_encrypted:
      raise ValueError("加密回调需要 mp-message 模板")
    if java_package is not None:
      raise ValueError("指定 Java 包名需要源码模板")
    if miniapp_mode is not None:
      raise ValueError("选择小程序账号模式需要模板")
    if test_framework is not None:
      raise ValueError("选择测试框架需要 template=all 或 test")
    if maven_sdk is not None:
      raise ValueError("独立 Maven 测试工程需要 template=all")
    if include_scenarios:
      raise ValueError("include_scenarios 只适用于模板")
    page = guides[scenario].read_text(encoding="utf-8")
    if scenario == "multi-tenant":
      page = tenant_guide(page, sdk=local)
    elif scenario == "multi-account":
      page = account_guide(page, sdk=local)
    return {"version": index.version, "scenario": scenario, "guide": page}

  @server.tool(annotations=hints)
  def get_configuration(module: str) -> dict:
    """查询单账号 Starter 配置 mp、miniapp、pay、cp、open、store，或小程序多账号 ma。"""
    if module not in configurations:
      raise ValueError("可用配置为 " + ", ".join(configurations))
    artifact = "miniapp-multi" if module == "ma" else module
    return {"version": index.version, "artifact": f"com.github.binarywang:wx-java-{artifact}-spring-boot-starter",
            "configuration": configurations[module].strip()}

  @server.tool(annotations=hints)
  def compare_versions(service: str, method: str = "", offset: int = 0, limit: int = 20) -> dict:
    """对比启动时 --compare 指定的旧索引与当前索引，按服务筛选，可选具体方法。"""
    if previous is None:
      raise ValueError("需在启动时用 --compare 指定旧版索引目录")
    name = resolve(set(index.services) | set(previous.services), service)
    old = previous.declarations(name, method)
    new = index.declarations(name, method)
    if not old and not new and method:
      raise ValueError("两版均无此方法")
    changes = []
    for key in sorted(old.keys() | new.keys()):
      before, after = old.get(key), new.get(key)
      if before != after:
        changes.append({"before": before, "after": after})
    return {"service": name, "from": previous.version, "to": index.version, **window(changes, offset, limit)}

  @server.tool(annotations=hints)
  def diagnose_project() -> dict:
    """只读检查启动参数 --project 指定的业务目录。仅分析声明，不运行候选项目。"""
    if project is None:
      raise ValueError("项目诊断未启用，请在启动时指定 --project")
    return diagnose(project, root)

  def sdk():
    if local is None:
      raise ValueError("需要在启动时用 --classpath-file 指定已解析的 classpath")
    return local

  @server.tool(annotations=hints)
  def guide_integration(topic: str, answers: dict[str, str]) -> dict:
    """逐步选择 login、payment、messaging、authorization、transfer 或 account-mode。初次 answers 传空对象。"""
    return guide(ROOT, topic, answers)

  @server.tool(annotations=hints)
  def resolve_project_dependencies() -> dict:
    """返回导出的 classpath 中的 SDK 坐标。无 classpath 时只报告声明版本。"""
    if local:
      return {"indexVersion": index.version, **local.report()}
    if not project:
      raise ValueError("请指定 --project 或 --classpath-file")
    return diagnose(project, root)

  @server.tool(annotations=hints)
  def inspect_local_sdk(service: str, offset: int = 0, limit: int = 20) -> dict:
    """读取实际 SDK JAR 中的公开方法，使用 JDK javap，不加载业务类。"""
    return window(sdk().methods(service), offset, limit)

  @server.tool(annotations=hints)
  def check_method_available(service: str, method: str, parameter_types: list[str]) -> dict:
    """按 JVM 擦除后的参数顺序精确核对重载。引用类型传全限定名，数组用 []。"""
    return sdk().check(service, method, parameter_types)

  @server.tool(annotations=hints)
  def find_compatible_api(service: str, keyword: str) -> dict:
    """在已安装的服务中按方法名片段查候选重载。必须另行核对业务语义。"""
    if not keyword.strip():
      raise ValueError("请输入方法名片段")
    rows = [m for m in sdk().methods(service) if keyword.casefold() in m["method"].casefold()]
    return window(rows, 0, 50)

  @server.tool(annotations=hints)
  def check_configuration_keys(keys: list[str]) -> dict:
    """用本地 Starter JAR 的 Spring 配置元数据核对键名，不传配置值。"""
    return sdk().keys(keys)

  @server.tool(annotations=hints)
  def preflight_scenario(scenario: str, template: str = "", test_framework: Optional[str] = None,
                         include_scenarios: Optional[list[str]] = None, miniapp_mode: Optional[str] = None,
                         java_package: Optional[str] = None, mp_encrypted: bool = False) -> dict:
    """用实际 JAR 编译指南或模板。template=main 编译 Controller 和 Service，all 包含测试。
    模板可传与 get_example 相同的 include_scenarios、java_package、mp_encrypted 和 miniapp_mode，在同一模块内一起编译多个场景。
    all 可指定 test_framework 为 junit5、testng（默认）或 auto（从测试 classpath 确认唯一框架）。仅编译，不执行。"""
    return preflight(root, sdk(), scenario, template, test_framework=test_framework,
                     include_scenarios=include_scenarios, miniapp_mode=miniapp_mode, java_package=java_package, mp_encrypted=mp_encrypted)

  @server.tool(annotations=hints)
  def plan_integration(topic: str, answers: dict[str, str], build: str = "", verify: bool = False,
                       review: bool = False, compare_qualifiers: bool = False, injection_summary: bool = False,
                       injection_detail: Optional[str] = None, include_builds: Optional[list[str]] = None,
                       with_snapshot: bool = False, baseline: Optional[dict] = None, handoff: bool = False,
                       env_checklist: bool = False, reports_after_ms: Optional[int] = None) -> dict:
    """按中文业务短语、向导主题或场景 ID 生成接入方案。歧义时先回答问题，id=topic 时改传选中的场景 ID。
    reuseEvidence 标出已有 SDK 调用候选位置。优先沿用搜索返回的 topic 和 answers，未提供答案时传 {}，多模块用 build 选诊断中的构建文件。
    channelHint 表示支付入口，jsapi-bound 复用已有 OpenID。仍需确认商户模式。追问带 answers 时保留原始需求作为 topic，用问题 id 和候选 ID 补充 answers 后再调用。
    template.routeChecks 提供同方法和路径的 Spring MVC 映射线索，按 matches[].constantSources 核对路径常量及实际注册。
    合并源码前检查 template.mergeChecks，核对推荐路径已有文件和其他同名文件，避免覆盖实现或重复注册。
    若步骤提供 template.javaPackage，先核对业务组件扫描范围，再将该值作为 get_example 和 preflight_scenario 的 java_package。
    include_builds 可追加诊断结果中的业务模块一起分析，依赖与 classpath 仍以 build 指定的启动模块为准。
    完整 review 时可传测试前记录的 13 位 Unix 毫秒时间戳 reports_after_ms，只采信此后更新的报告。
    完整 review 时用 with_snapshot 获取验收快照，之后将 snapshot 对象传给 baseline 比较同范围的指标变化。
    handoff=true 仅返回 Markdown 交付清单，包含依赖、配置键、验收及联调建议。需完整方案时关闭此选项。
    同时启用 env_checklist 可附上指南示例变量名与配置键的对照表，不读取部署环境变量值。
    verify 启用逐项编译，review 只读检查接入线索、业务约束、调用路径、Spring 注入、Lombok 编译产物及已有测试报告。
    支付或退款通知预检失败时，若 compatibility.adaptation.status 为 compiled，可参考其中的 examples，并在项目中验证。
    review 时可选 compare_qualifiers，在本地比对注入点与接口实现、候选工厂的限定注解和名称，不输出原值。
    两者均启用时可用 injection_summary 汇总跨场景 injectionChecks、候选位置和 coverage。
    单项回查时关闭 injection_summary，将该项的 detailRef 传给 injection_detail。摘要的 at 从完整方案根节点回查，
    完整方案中 review.injectionChecks 的 at 从当前 review 回查。"""
    if env_checklist and not handoff:
      raise ValueError("env_checklist 需要 handoff=true")
    if handoff and (injection_summary or injection_detail is not None or with_snapshot):
      raise ValueError("生成交付清单时请关闭注入摘要、详情和快照输出")
    result = plan(root, project, local, topic, answers, build, verify, review, compare_qualifiers,
                  injection_summary, injection_detail, include_builds, with_snapshot, baseline,
                  reports_after_ms=reports_after_ms)
    return render_handoff(result, env_checklist=env_checklist) if handoff else result

  return server


def main():
  parser = argparse.ArgumentParser()
  parser.add_argument("--project", type=Path)
  parser.add_argument("--compare", type=Path)
  parser.add_argument("--classpath-file", type=Path)
  parser.add_argument("--sdk-version", help="X.Y.Z、X.Y.Z.B 或 auto")
  parser.add_argument("--cache", type=Path, default=Path.home() / ".cache/wxjava-mcp")
  parser.add_argument("--fetch", action="store_true", help="允许启动时下载指定正式版本的 GitHub Release 文档包")
  args = parser.parse_args()
  try:
    project = args.project.expanduser().resolve(strict=True) if args.project else None
    if project and not project.is_dir():
      parser.error("--project 应指向业务项目目录")
    old = Index(args.compare.expanduser()) if args.compare else None
    local = LocalSdk(args.classpath_file.expanduser()) if args.classpath_file else None
    version = sdk_version(args.sdk_version, local, project)
    root = select_root(ROOT, version, args.cache.expanduser(), args.fetch)
    create_server(project, old, local, root).run(transport="stdio")
  except (ValueError, OSError, BadZipFile, KeyError) as error:
    sys.exit(str(error))


if __name__ == "__main__":
  main()
