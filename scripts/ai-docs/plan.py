"""Compose read-only integration plans from the selected guides and project evidence."""
import json
from pathlib import Path
import re

if __package__:
  from .compiled_injection import CompiledInjections
  from .doctor import diagnose, files
  from .business import RULES
  from .call_paths import CallGraph
  from .completeness import collect, summarize, summarize_injections
  from .guide import guide
  from .preflight import preflight
  from .reuse import inspect_java, targets
  from .reports import attach_reports
else:
  from compiled_injection import CompiledInjections
  from doctor import diagnose, files
  from business import RULES
  from call_paths import CallGraph
  from completeness import collect, summarize, summarize_injections
  from guide import guide
  from preflight import preflight
  from reuse import inspect_java, targets
  from reports import attach_reports

ROOT = Path(__file__).resolve().parents[2]
ROLES = {
  "身份与会话": r"auth|login|session|user|account|openid",
  "订单与资金": r"order|payment|refund|transfer|trade|ledger",
  "消息与事件": r"message|notify|event|listener|callback",
  "租户与存储": r"tenant|redis|cache|config",
}


def candidates(project, builds, build, steps, review):
  result = {}
  scenarios = {step["scenario"]: targets(step["examples"]) for step in steps}
  ranked = {name: [] for name in scenarios}
  evidence = {"tests": {name: [] for name in scenarios}, "exceptions": {}, "keys": {},
              "classes": {}, "business": {}, "lombok": {}, "unreadable": 0}
  evidence["graph"] = CallGraph() if review and scenarios.keys() & RULES.keys() else None
  for step in steps:
    step["reuseEvidence"] = []
  if not build:
    return result, evidence
  modules = {Path(b).parent for b in builds}
  for path in files(project / Path(build).parent):
    relative = path.relative_to(project)
    if next(p for p in relative.parents if p in modules) != Path(build).parent:
      continue
    if review:
      collect(path, relative, scenarios, evidence)
    if "test" in relative.parts:
      continue
    if re.fullmatch(r"(application|app)(-[\w.-]+)?\.(properties|ya?ml)", path.name):
      role = "配置"
    elif path.suffix == ".java":
      for scenario, rank, hit in inspect_java(path, relative.as_posix(), scenarios):
        rows = ranked[scenario]
        rows.append((rank, hit))
        rows.sort(key=lambda item: (item[0], item[1]["file"]))
        del rows[5:]
      role = next((k for k, pattern in ROLES.items() if re.search(pattern, path.stem, re.I)), None)
    else:
      continue
    if role and len(result.setdefault(role, [])) < 5:
      result[role].append(relative.as_posix())
  if evidence["graph"] is not None:
    evidence["graph"].link()
  for step in steps:
    step["reuseEvidence"] = [row for _, row in ranked[step["scenario"]]]
  return result, evidence


def dependency(module, scenario, context, resolved, config, notes):
  product = "miniapp" if module == "ma" else module
  sdk = "weixin-java-" + product
  prefix = "wx-java-" + product
  declared = [d["artifact"] for d in context.get("dependencies", [])]
  existing = sorted({name for name in declared + resolved if name == sdk or
                     name.startswith(prefix + "-") and name.endswith(("-spring-boot-starter", "-solon-plugin"))})
  wrappers = [name for name in existing if name != sdk]
  frameworks = context.get("frameworks", {})
  artifact = None
  if len(wrappers) > 1:
    notes.append(f"{product} 有多种装配方式，请确认实际启用的依赖")
  elif wrappers:
    artifact = wrappers[0]
  elif module == "ma":
    artifact = "wx-java-miniapp-multi-spring-boot-starter"
    if "spring-boot" not in frameworks or sdk in existing:
      notes.append("多租户示例依赖 Spring Boot 多账号 Starter，请先确认项目装配方式")
  elif sdk in existing or scenario in ("multi-account", "shared-redis", "http-proxy"):
    artifact = sdk
  elif len(frameworks) == 1:
    artifact = prefix + ("-spring-boot-starter" if "spring-boot" in frameworks else "-solon-plugin")
    notes.append(f"请确认 {product} 是否使用单账号自动装配")
  else:
    artifact = sdk
    notes.append(f"暂列 {product} 原生 SDK，请确认框架与账号模式")
  if artifact and artifact not in existing:
    notes.append(f"确认是否引入 {artifact} 并核对项目 BOM 或依赖版本")
  if module == "ma" and artifact != "wx-java-miniapp-multi-spring-boot-starter":
    artifact = None
    notes.append("当前依赖与小程序多账号示例不匹配，请先核对账号模式")
  if scenario in ("multi-account", "shared-redis", "http-proxy") and wrappers:
    artifact = None
    notes.append("指南使用原生初始化，请核对现有自动配置，避免重复创建服务")
  result = {"group": "com.github.binarywang", "module": product, "artifact": artifact,
            "existing": existing, "action": "review" if not artifact else
            ("reuse" if artifact in existing else "consider")}
  section = "ma" if artifact == "wx-java-miniapp-multi-spring-boot-starter" else product
  if artifact == f"{prefix}-spring-boot-starter" or section == "ma":
    match = re.search(r"^## " + section + r"\s+(?:(?!^## ).)*?^```yaml\n(.*?)^```", config, re.M | re.S)
    if match:
      result["configurationExample"] = match[1].strip()
  if "configurationExample" not in result:
    result["configurationReview"] = "核对所选版本插件配置或现有 SDK 初始化与凭据来源，不套用单账号 Starter 配置"
  return result


def plan(root, project, local, topic, answers, build="", verify=False, review=False, compare_qualifiers=False,
         injection_summary=False, injection_detail=None):
  if injection_detail is not None:
    if injection_summary:
      raise ValueError("不能同时请求注入摘要和单项详情")
    if not isinstance(injection_detail, str) or not re.fullmatch(r"[0-9a-f]{24}", injection_detail):
      raise ValueError("请使用注入摘要中返回的 detailRef")
  if (injection_summary or injection_detail is not None) and not compare_qualifiers:
    raise ValueError("注入摘要或详情需要启用 --compare-qualifiers 或 compare_qualifiers=true")
  if compare_qualifiers and not review:
    raise ValueError("比较限定值需要启用 review 接入检查")
  if review and not project:
    raise ValueError("接入检查需要 --project 指定业务项目")
  if not isinstance(answers, dict) or any(not isinstance(v, str) for v in answers.values()):
    raise ValueError("answers 应为问题 ID 到选项 ID 的对象")
  docs = root / "docs/ai"
  catalog = {r["id"]: r for r in json.loads((docs / "capabilities.json").read_text(encoding="utf-8"))["capabilities"]}
  if topic in catalog:
    if answers:
      raise ValueError("直接指定场景时无需决策答案")
    decision = {"scenarios": [topic], "notes": [], "status": "ready"}
  else:
    decision = guide(ROOT, topic, answers)
    if decision["status"] == "question":
      return decision
  if not decision["scenarios"]:
    return decision
  diagnosis = diagnose(project, root) if project else {"projects": []}
  builds = {row["build"]: row for row in diagnosis["projects"]}
  if build and build not in builds:
    raise ValueError("请选择诊断结果中的构建文件")
  if not build and len(builds) > 1:
    return {"status": "question", "id": "build", "question": "哪个是业务启动模块？", "builds": sorted(builds)}
  build = build or next(iter(builds), "")
  context = builds.get(build, {})
  notes = decision["notes"]
  if not context:
    notes.append("未指定业务项目，请确认启动模块和可复用组件")
  if context.get("findings"):
    notes.append("请核查项目诊断提示")
  resolved = [d["artifact"] for d in local.artifacts] if local else []
  marker = root / "api/version.txt"
  if not marker.exists():
    marker = root / "target/ai-reference/version.txt"
  version = marker.read_text().strip() if marker.exists() else None
  if not local:
    notes.append("未提供实际依赖，请导出启动模块 classpath")
  else:
    if {d["version"] for d in local.artifacts} != {version}:
      notes.append("实际 SDK 版本与指南不完全一致，请核对版本及行为差异")
    if local.missing or local.duplicates:
      notes.append("依赖文件缺失或存在重复类，请重新导出")
    declared = {(d["artifact"], d["version"]) for d in context.get("dependencies", []) if d["artifact"] != "wx-java-bom"}
    if any(not any(d["artifact"] == a and (not v or v == d["version"]) for d in local.artifacts) for a, v in declared):
      notes.append("构建声明与导出的依赖不符，请确认启动模块、版本和 profile")
  config = (docs / "configuration.md").read_text(encoding="utf-8")
  dependencies = {}
  steps = []
  for name in dict.fromkeys(decision["scenarios"]):
    if not re.fullmatch(r"[a-z0-9-]+", name) or name not in catalog:
      notes.append(f"所选版本缺少场景 {name}，请先核实接口")
      continue
    row = catalog[name]
    page = (docs / "scenarios" / (name + ".md")).read_text(encoding="utf-8")
    module = row["module"]
    if module not in dependencies:
      dependencies[module] = dependency(module, name, context, resolved, config, notes)
    test = preflight(root, local, name) if verify and local else {"status": "unchecked"}
    if test["status"] != "compiled":
      notes.append(f"{name} 尚未通过示例编译预检")
    stem = "".join(part.capitalize() for part in name.split("-")) + "Adapter"
    if "## 验收" not in page or "```java" not in page:
      notes.append(f"{name} 的指南缺少示例或验收项，请人工核对")
    steps.append({"scenario": name, "title": row["title"], "requires": row["requires"],
                  "guide": "scenarios/" + name + ".md",
                  "suggestedFiles": [stem + ".java", stem + "Test.java"],
                  "preflight": {k: v for k, v in test.items() if k in ("status", "diagnostics", "next")},
                  "examples": re.findall(r"^```java\n(.*?)^```$", page, re.M | re.S),
                  "acceptance": page.partition("## 验收")[2].strip()})
  reuse, evidence = candidates(project, builds, build, steps, review)
  if review:
    evidence["compiled"] = CompiledInjections(project, build, compare_qualifiers)
    for step in steps:
      module = catalog[step["scenario"]]["module"]
      step["review"] = summarize(step, dependencies[module], evidence, resolved)
    if injection_summary or injection_detail is not None:
      if injection_summary:
        notes.append("空清单不代表通过。用 detailRef 查询单项详情，或按 at 从完整方案根节点回查证据")
      else:
        notes.append("仅展示选中注入点的静态证据，需核实实际装配和账号隔离")
      return {"status": "review", "topic": topic, "indexVersion": version, "build": build,
              "unreadableFiles": evidence["unreadable"],
              **summarize_injections(steps, topic, build, injection_detail), "notes": notes}
    attach_reports(project, build, steps, evidence["classes"])
    notes.append("静态检查和历史测试报告仅提供线索，请逐项核实 review.pending")
  file_checks = []
  if build:
    file_checks.append({"file": build, "task": "仅补充缺少的依赖，沿用现有版本管理"})
    for path in reuse.get("配置", []):
      file_checks.append({"file": path, "task": "确认生效的 profile 后合并配置占位符"})
  return {"status": "review" if notes else "ready", "topic": topic, "indexVersion": version,
          "project": context, "classpath": local.report() if local else None,
          "reuseCandidates": reuse, "fileChecks": file_checks,
          "dependencies": list(dependencies.values()), "steps": steps, "notes": notes,
          "checklist": ["核对构建文件、激活配置与候选组件，优先复用现有实现",
                        "按场景验收项补充 Mock 和失败路径测试，在实际模块编译并运行",
                        "获授权后在测试环境联调，核对回调和业务结果，日志脱敏"]}
