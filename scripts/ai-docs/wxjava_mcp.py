"""Local stdio MCP tools for a WxJava checkout or extracted AI documentation bundle."""
import argparse
import json
from pathlib import Path
import re
import sys
from typing import Optional
from zipfile import BadZipFile

from mcp.server.fastmcp import FastMCP
from mcp.types import ToolAnnotations

if __package__:
  from .doctor import diagnose
  from .guide import guide
  from .handoff import handoff as render_handoff
  from .launch import sdk_version, select_root
  from .local_sdk import LocalSdk
  from .preflight import preflight
  from .plan import plan
  from .templates import compose
  from .wxjava import ROOT, search
else:
  from doctor import diagnose
  from guide import guide
  from handoff import handoff as render_handoff
  from launch import sdk_version, select_root
  from local_sdk import LocalSdk
  from preflight import preflight
  from plan import plan
  from templates import compose
  from wxjava import ROOT, search


def read(path):
  return json.loads(path.read_text(encoding="utf-8"))


def resolve(names, query):
  if query in names:
    return query
  matches = [name for name in names if name.endswith("." + query)]
  if not matches:
    raise ValueError("未找到该类型，请核对版本和类名")
  if len(matches) > 1:
    raise ValueError("请使用全限定类名 " + ", ".join(sorted(matches)))
  return matches[0]


def window(items, offset, limit):
  if offset < 0 or not 1 <= limit <= 50:
    raise ValueError("offset 不能为负，limit 应在 1 到 50 之间")
  return {"total": len(items), "offset": offset, "items": items[offset:offset + limit]}


class Index:
  def __init__(self, path):
    if (path / "api/version.txt").is_file():
      path = path / "api"
    elif (path / "target/ai-reference/version.txt").is_file():
      path = path / "target/ai-reference"
    if not (path / "version.txt").is_file():
      raise ValueError("缺少索引，请先运行 scripts/ai-docs/check.sh 或解压同版 AI 文档包")
    self.path = path
    self.version = (path / "version.txt").read_text(encoding="utf-8").strip()
    self.services = {name: module for module, names in read(path / "modules.json").items() for name in names}
    self.beans = {}
    for file in sorted(path.glob("*/beans.json")):
      for name, source in read(file).items():
        self.beans[name] = (file.parent, source)
    self.cache = {}

  def service(self, name):
    name = resolve(self.services, name)
    if name not in self.cache:
      self.cache[name] = read(self.path / self.services[name] / (name + ".json"))
    return self.cache[name]

  def bean(self, query):
    parts = query.replace("$", ".").split(".")
    for end in range(len(parts), 0, -1):
      top = ".".join(parts[:end])
      if top not in self.beans and not any(name.endswith("." + top) for name in self.beans):
        continue
      name = resolve(self.beans, top)
      folder, source = self.beans[name]
      path = folder / "fields" / (name + ".json")
      if not path.is_file():
        raise ValueError("此索引没有该类型的字段信息，请重新生成或查阅 " + source)
      types = read(path)
      key = ".".join([name, *parts[end:]])
      if key not in types:
        raise ValueError("未找到该嵌套类型")
      nested = [t for t in types if t.startswith(key + ".")]
      return {"version": self.version, "bean": key, "source": source, "nested": nested, **types[key]}
    raise ValueError("未找到 Bean，请使用完整包名或外部类.内部类")

  def declarations(self, service, method):
    if service not in self.services:
      return {}
    return {(m["name"], tuple(m["parameters"])): {k: v for k, v in m.items() if k not in ("line", "description")}
            for m in self.service(service)["methods"] if not method or m["name"] == method}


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
  def search_capability(query: str) -> dict:
    """按中文业务需求检索指南。歧义时返回澄清问题和候选场景 ID。"""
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
  def get_bean(name: str) -> dict:
    """查询 Bean 声明字段和显式序列化注解，支持全限定名及外部类.内部类。"""
    return index.bean(name)

  @server.tool(annotations=hints)
  def get_example(scenario: str, template: str = "", include_scenarios: Optional[list[str]] = None) -> dict:
    """按场景 ID 读取指南。plan_integration 步骤含 template 时可用 template 参数读取 Spring MVC 模板，
    取 all、controller、service、test 或 config。include_scenarios 可追加共用同一产品账号的模板。
    组合模板按产品合并配置，按 integration 对接现有业务组件。"""
    if scenario not in guides:
      raise ValueError("未知场景，请先调用 search_capability")
    if template:
      return {"version": index.version, **compose(root, [scenario, *(include_scenarios or [])], template)}
    if include_scenarios:
      raise ValueError("include_scenarios 只适用于模板")
    return {"version": index.version, "scenario": scenario, "guide": guides[scenario].read_text(encoding="utf-8")}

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
  def preflight_scenario(scenario: str, template: str = "") -> dict:
    """用实际 JAR 编译指南或模板。template=main 编译 Controller 和 Service，all 包含测试。仅编译，不执行。"""
    return preflight(root, sdk(), scenario, template)

  @server.tool(annotations=hints)
  def plan_integration(topic: str, answers: dict[str, str], build: str = "", verify: bool = False,
                       review: bool = False, compare_qualifiers: bool = False, injection_summary: bool = False,
                       injection_detail: Optional[str] = None, include_builds: Optional[list[str]] = None,
                       with_snapshot: bool = False, baseline: Optional[dict] = None, handoff: bool = False) -> dict:
    """按中文业务短语、向导主题或场景 ID 生成接入方案。歧义时先回答问题，id=topic 时改传选中的场景 ID。
    reuseEvidence 标出已有 SDK 调用候选位置。answers 初始传 {}，多模块用 build 选诊断中的构建文件。
    include_builds 可追加诊断结果中的业务模块一起分析，依赖与 classpath 仍以 build 指定的启动模块为准。
    完整 review 时用 with_snapshot 获取验收快照，之后将 snapshot 对象传给 baseline 比较同范围的指标变化。
    handoff=true 仅返回 Markdown 交付清单，包含依赖、配置键、验收及联调建议。需完整方案时关闭此选项。
    verify 启用逐项编译，review 只读检查接入线索、业务约束、调用路径、Spring 注入、Lombok 编译产物及已有测试报告。
    review 时可选 compare_qualifiers，在本地比对注入点与接口实现、候选工厂的限定注解和名称，不输出原值。
    两者均启用时可用 injection_summary 汇总跨场景 injectionChecks、候选位置和 coverage。
    单项回查时关闭 injection_summary，将该项的 detailRef 传给 injection_detail。摘要的 at 从完整方案根节点回查，
    完整方案中 review.injectionChecks 的 at 从当前 review 回查。"""
    if handoff and (injection_summary or injection_detail is not None or with_snapshot):
      raise ValueError("生成交付清单时请关闭注入摘要、详情和快照输出")
    result = plan(root, project, local, topic, answers, build, verify, review, compare_qualifiers,
                  injection_summary, injection_detail, include_builds, with_snapshot, baseline)
    return render_handoff(result) if handoff else result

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
