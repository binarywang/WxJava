"""Compose read-only integration plans from the selected guides and project evidence."""
import json
from pathlib import Path
import re

if __package__:
  from .acceptance import acceptance, compare_snapshots, snapshot
  from .compiled_injection import CompiledInjections
  from .doctor import auxiliary_source, diagnose, files, guide_placeholders, index_version
  from .http_clients import check_client
  from .business import RULES
  from .call_paths import CallGraph
  from .completeness import collect, opposite_callback_paths, summarize, summarize_injections
  from .guide import guide
  from .local_sdk import code_api_issue, mp_subscription_issue, phone_api_issue, sharing_query_issue
  from .preflight import MP_SERVICES, MULTI_SOLON, NATIVE_MA, account_guide, adapt_notification, preflight, tenant_guide
  from .reuse import clean, include_subservices, inspect_java, targets
  from .reports import attach_reports
  from .routes import RouteChecks
  from .templates import (NATIVE_TEMPLATES, PAY_CHECKOUT, TEMPLATE_FILES, available, encrypted_mp_config, encrypted_mp_service,
                          fixed_keys, flow_references, merge_checks, scoped_configuration,
                          starter_for, suggestion, template, template_spec, valid_package)
  from .wxjava import MP_MODE_QUESTION, MP_PLAIN_NOTE, POST_PAYMENT_FLOWS, normalized, search
else:
  from acceptance import acceptance, compare_snapshots, snapshot
  from compiled_injection import CompiledInjections
  from doctor import auxiliary_source, diagnose, files, guide_placeholders, index_version
  from http_clients import check_client
  from business import RULES
  from call_paths import CallGraph
  from completeness import collect, opposite_callback_paths, summarize, summarize_injections
  from guide import guide
  from local_sdk import code_api_issue, mp_subscription_issue, phone_api_issue, sharing_query_issue
  from preflight import MP_SERVICES, MULTI_SOLON, NATIVE_MA, account_guide, adapt_notification, preflight, tenant_guide
  from reuse import clean, include_subservices, inspect_java, targets
  from reports import attach_reports
  from routes import RouteChecks
  from templates import (NATIVE_TEMPLATES, PAY_CHECKOUT, TEMPLATE_FILES, available, encrypted_mp_config, encrypted_mp_service,
                          fixed_keys, flow_references, merge_checks, scoped_configuration,
                          starter_for, suggestion, template, template_spec, valid_package)
  from wxjava import MP_MODE_QUESTION, MP_PLAIN_NOTE, POST_PAYMENT_FLOWS, normalized, search

ROOT = Path(__file__).resolve().parents[2]
ROLES = {
  "身份与会话": r"auth|login|session|user|account|openid",
  "订单与资金": r"order|payment|refund|transfer|trade|ledger",
  "消息与事件": r"message|notify|event|listener|callback",
  "租户与存储": r"tenant|redis|cache|config",
}


def package_selection(applications):
  if any(item["status"] == "unreadable" for item in applications):
    return {"status": "unreadable"}
  if len(applications) > 1:
    return {"status": "ambiguous"}
  item, = applications
  if item["status"] != "candidate":
    return item
  base = item["base"]
  package = base if base.split(".")[-1] in ("wechat", "wxjava") else base + ".wechat"
  if not valid_package(base) or not valid_package(package):
    return {"status": "unconfirmed"}
  return {**item, "javaPackage": package}


def candidates(root, version, project, builds, selected, steps, review, guide_bindings, *, routes,
               agent_id_type=None, website_config="", sharing=False):
  result = {}
  scenarios = {step["scenario"]: targets(step["examples"]) for step in steps}
  ranked = {name: [] for name in scenarios}
  evidence = {"targets": scenarios, "tests": {name: [] for name in scenarios}, "exceptions": {}, "keys": {},
              "startupConfigs": [], "startupScopes": {}, "configurationChecks": {}, "guideBindings": guide_bindings, "reportInputs": set(),
              "agentIdType": agent_id_type, "authorizations": {}, "profitSharing": sharing,
              "classes": {}, "business": {}, "lombok": {}, "limitedTests": set(), "unreadable": 0}
  evidence["graph"] = CallGraph() if review and scenarios.keys() & RULES.keys() else None
  for step in steps:
    step["reuseEvidence"] = []
  if not selected:
    return result, evidence
  include_subservices(root, version, scenarios)
  evidence["startupModule"] = next(iter(selected))
  if review:
    evidence["oppositeCallbackPaths"] = opposite_callback_paths(root, scenarios)
    evidence["websiteLiterals"] = {}
    for key, variable, optional in guide_placeholders(website_config):
      guide_bindings[key.replace("-", "")] = (variable, optional)
      evidence["websiteLiterals"]['"${' + key + '}"'] = key
    evidence["flows"] = list(flow_references(root, scenarios, evidence["startupModule"]))
  applications = []
  evidence["templateFiles"] = {}
  evidence["testImports"] = set()
  modules = {project / Path(b).parent for b in builds}
  selected_files = ((module, path) for module in selected for path in files(project / module, modules))
  for module, path in selected_files:
    relative = path.relative_to(project)
    startup = module == evidence["startupModule"]
    parts = relative.relative_to(module).parts
    if auxiliary_source(parts):
      continue
    is_test = parts[:2] != ("src", "main") and "test" in parts
    if path.name in TEMPLATE_FILES and parts[:3] in (("src", "main", "java"), ("src", "test", "java")):
      evidence["templateFiles"].setdefault((parts[1], path.name), []).append(relative)
    config = re.fullmatch(r"(application|app)(-[\w.-]+)?\.(properties|ya?ml)", path.name)
    if review:
      collect(path, relative, scenarios, evidence, startup, is_test)
      if config:
        # Test resources can invalidate a run but cannot supply production configuration.
        evidence["reportInputs"].add(relative)
    if is_test:
      if startup and parts[:3] == ("src", "test", "java") and path.suffix == ".java":
        try:
          with path.open(encoding="utf-8") as source:
            imports = clean(source.read(32768))
          for package, framework in (("org.junit.jupiter.api", "junit5"), ("org.testng.annotations", "testng"),
                                     ("org.junit", "junit4")):
            if re.search(r"\bimport\s+" + re.escape(package) + r"\.(?:Test|\*)\s*;", imports):
              evidence["testImports"].add(framework)
        except (OSError, UnicodeError):
          evidence["testImports"].add("unknown")
      continue
    if config:
      role = "配置"
      if startup:
        evidence["startupConfigs"].append(path)
    elif path.suffix == ".java":
      main = startup and parts[:3] == ("src", "main", "java")
      for scenario, rank, hit in inspect_java(path, relative.as_posix(), scenarios,
                                              applications=applications if main else None,
                                              routes=routes if parts[:3] == ("src", "main", "java") else None):
        rows = ranked[scenario]
        rows.append((rank, hit))
        rows.sort(key=lambda item: (item[0], item[1]["file"]))
        del rows[5:]
      role = next((k for k, pattern in ROLES.items() if re.search(pattern, path.stem, re.I)), None)
    else:
      continue
    if role and len(result.setdefault(role, [])) < 5:
      result[role].append(relative.as_posix())
  routes.finish()
  if applications:
    evidence["packageSelection"] = package_selection(applications)
  if evidence["graph"] is not None:
    evidence["graph"].link()
  for step in steps:
    step["reuseEvidence"] = [row for _, row in ranked[step["scenario"]]]
  return result, evidence


def dependency(module, scenario, context, resolved, config, notes, included):
  product = "miniapp" if module == "ma" else module
  sdk = "weixin-java-" + product
  prefix = "wx-java-" + product
  declared = [d["artifact"] for d in context.get("dependencies", [])]

  def matches(name):
    return name == sdk or (name.startswith(prefix + "-") and
                           name.endswith(("-spring-boot-starter", "-solon-plugin")))

  for finding in context.get("findings", []):
    name = finding.get("detail")
    if not name or not matches(name):
      continue
    if finding["code"] == "gradle_constraint_only":
      notes.append(f"{name} 仅出现在 Gradle constraints 版本约束中。检查 compileClasspath，缺少依赖时再添加 implementation")
    elif finding["code"] == "runtime_only_dependency":
      notes.append(f"{name} 仅声明在运行时范围，主代码编译可能缺少 SDK。核对 Maven compile 或 Gradle implementation 及编译类路径")
    elif finding["code"] == "compile_only_dependency":
      notes.append(f"{name} 仅声明在编译时范围。核对启动模块的运行时类路径和部署容器，确认由谁提供对应版本，避免重复引入")
    elif finding["code"] == "runtime_version_mismatch":
      notes.append(f"{name} 的编译与运行时版本声明不一致。用 dependencyInsight 分别检查 compileClasspath 和 runtimeClasspath，确认实际版本后再接入")

  existing = sorted({name for name in declared + resolved if matches(name)})
  related = [item for row in included for item in row["dependencies"] if matches(item["artifact"])]
  if related and not existing:
    notes.append(f"附加模块已声明 {product} 依赖，请先核对启动模块的依赖树和已有服务实例，避免重复引入或装配")
    return {"group": "com.github.binarywang", "module": product, "artifact": None,
            "existing": [], "action": "review", "includedDeclarations": related,
            "configurationReview": "核实附加模块的配置是否在启动模块生效"}
  wrappers = [name for name in existing if name != sdk]
  frameworks = context.get("frameworks", {})
  artifact = None
  if not existing and any(f["code"] == "unresolved_gradle_catalog" for f in context.get("findings", [])):
    notes.append("Gradle 版本目录未完整识别，先核对启动模块的实际依赖，避免重复引入 SDK")
  elif len(wrappers) > 1:
    notes.append(f"{product} 有多种装配方式，请确认实际启用的依赖")
  elif wrappers:
    artifact = wrappers[0]
  elif module == "ma":
    if sdk in existing:
      artifact = sdk
    elif set(frameworks) == {"solon"}:
      artifact = MULTI_SOLON
    else:
      artifact = starter_for("ma")
    if artifact == starter_for("ma") and "spring-boot" not in frameworks:
      notes.append("多租户示例依赖 Spring Boot 多账号 Starter，请先确认项目装配方式")
  elif sdk in existing or scenario in ("multi-account", "shared-redis", "http-proxy", "website-login"):
    artifact = sdk
  elif len(frameworks) == 1:
    artifact = prefix + ("-spring-boot-starter" if "spring-boot" in frameworks else "-solon-plugin")
    notes.append(f"请确认 {product} 是否使用单账号自动装配")
  else:
    artifact = sdk
    notes.append(f"暂列 {product} 原生 SDK，请确认框架与账号模式")
  if artifact and artifact not in existing:
    notes.append(f"确认是否引入 {artifact} 并核对项目 BOM 或依赖版本")
  if module == "ma" and artifact not in (starter_for("ma"), MULTI_SOLON, NATIVE_MA):
    artifact = None
    notes.append("当前依赖与小程序多账号示例不匹配，请先核对账号模式")
  if wrappers and (scenario == "shared-redis" or (scenario == "http-proxy" and artifact != starter_for("mp"))
                   or (scenario == "multi-account" and artifact not in MP_SERVICES)):
    artifact = None
    notes.append("指南使用原生初始化，请核对现有自动配置，避免重复创建服务")
  if scenario == "website-login":
    notes.append("单独配置网站应用的 WxMpService，核对实际实例和 AppID，不覆盖公众号配置")
    if wrappers:
      artifact = sdk if sdk in declared and len(wrappers) == 1 else None
  result = {"group": "com.github.binarywang", "module": product, "artifact": artifact,
            "existing": existing, "action": "review" if not artifact else
            ("reuse" if artifact in existing else "consider")}
  section = "ma" if artifact == starter_for("ma") else product
  if artifact == f"{prefix}-spring-boot-starter" or section == "ma":
    match = re.search(r"^## " + section + r"\s+(?:(?!^## ).)*?^```yaml\n(.*?)^```", config, re.M | re.S)
    if match:
      result["configurationExample"] = match[1].strip()
  if artifact in MP_SERVICES:
    result["configurationReview"] = ("按 wx.mp.apps 的可信配置键调用 WxMpMultiServices.getWxMpService，"
                                     "核对各账号的 app-id 和 app-secret，未知账号停止操作")
  elif artifact == MULTI_SOLON:
    result["configurationReview"] = "复用 Solon 的 WxMaMultiServices，核对 app.properties 中 wx.ma.apps 的租户键、app-id 和 app-secret"
  elif artifact == NATIVE_MA and module == "ma":
    result["configurationReview"] = "由服务端维护可信租户到独立 WxMaService 的映射，未知租户拒绝登录，不回退默认账号"
  elif artifact == sdk:
    result["configurationReview"] = "核对原生 SDK 实例的账号选择、配置来源和凭据加载方式"
  elif "configurationExample" not in result:
    result["configurationReview"] = "核对所选版本插件配置或现有 SDK 初始化与凭据来源，不套用单账号 Starter 配置"
  return result


def check_configuration(dependency, local, notes, scenarios):
  """Check only fixed starter keys. A dynamic account map needs binding tests."""
  module = dependency["module"]
  if "configurationExample" in dependency:
    example = scoped_configuration(module, dependency["configurationExample"], scenarios).strip()
    if module in ("miniapp", "mp", "store") and "      http-client-type: HttpClient" in example:
      example = scoped_configuration(module, example, scenarios, required_only=True).strip()
      dependency["configurationReview"] = (
        f"保留已验证的 HTTP 客户端。核对 wx.{module}.config-storage.http-client-type 和运行时依赖。"
        "HttpComponents 需要兼容的 HttpClient 5 和 HttpCore 5，仅有 Apache HttpClient 4 时可显式选择 HttpClient。")
    dependency["configurationExample"] = example
    if module == "pay" and "    refund-notify-url: " in example:
      dependency["configurationReview"] = "wx.pay.refund-notify-url 可选。使用请求指定地址或商户平台设置时可省略"
  if not local:
    return
  artifact = dependency["artifact"]
  versions = {row["version"] for row in local.artifacts if row["artifact"] == artifact}
  if len(versions) == 1:
    dependency["resolvedVersion"] = versions.pop()
  example = dependency.get("configurationExample", "")
  if not example.startswith(f"wx:\n  {module}:"):
    return
  keys = fixed_keys(module, example)
  missing = []
  for row in local.keys(keys)["keys"]:
    sources = [item for item in row["sources"] if item["artifact"] == artifact]
    if not sources:
      missing.append(row["key"])
    elif (row["key"] == "wx.cp.agent-id" and artifact == "wx-java-cp-spring-boot-starter"
          and dependency.get("resolvedVersion") and not local.missing and not local.duplicates
          and len(sources) == 1 and "type" in sources[0]):
      dependency["agentIdType"] = sources[0]["type"].split(".")[-1]
  if "wx.pay.refund-notify-url" in missing:
    missing.remove("wx.pay.refund-notify-url")
    dependency["configurationExample"] = scoped_configuration(module, example, scenarios, required_only=True).strip()
    dependency["configurationReview"] = "未确认可选退款通知地址属性，已省略。请核对请求指定的地址或商户平台设置"
  dependency["unconfirmedKeys"] = missing
  if missing:
    dependency.pop("configurationExample")
    dependency["configurationReview"] = "按实际 Starter 的属性类核对 unconfirmedKeys，再用占位值验证绑定"
    notes.append(f"{module} 有配置键未在对应 Starter 元数据中确认，请检查实际绑定")


def legacy_notify_result(local):
  """Only suggest the old result type when both links in the call chain match."""
  package = "com.github.binarywang.wxpay.bean.notify."
  old = package + "WxPayOrderNotifyV3Result"
  try:
    parse = local.check("com.github.binarywang.wxpay.service.WxPayService", "parseOrderNotifyV3Result",
                        ["java.lang.String", package + "SignatureHeader"])
    if not any(row["returns"] == [old] for row in parse["matches"]):
      return False
    result = local.check(old, "getResult", [])
    return any(row["returns"] == [old + ".DecryptNotifyResult"] for row in result["matches"])
  except ValueError:
    return False


def missing_guide_api(local, name, examples):
  """Check only calls made by this guide. An unreadable signature needs a compiler check."""
  ma = "cn.binarywang.wx.miniapp."
  pay = "com.github.binarywang.wxpay."
  text = "java.lang.String"

  def missing(service, method, *params):
    return not local.check(service, method, list(params))["available"]

  code = "".join(examples)
  try:
    if name in ("miniapp-code", "open-miniapp"):
      issue = code_api_issue(local, examples)
      if issue:
        return issue + "。核对页面检查与发布环境，保留这两项要求后重新预检"
    if name == "miniapp-content" and "getSecurityService().checkMessage(request)" in code:
      if (missing(ma + "api.WxMaService", "getSecurityService") or
          missing(ma + "api.WxMaSecurityService", "checkMessage", ma + "bean.security.WxMaMsgSecCheckCheckRequest")):
        return ("实际 JAR 缺少 getSecurityService 或文本审核请求对象重载。保留 OpenID、场景和审核建议，"
                "旧版布尔结果无法区分复核与风险")
    if name == "pay-profit-sharing-query" and "getProfitSharingService().profitSharingQueryV3(" in code:
      issue = sharing_query_issue(local)
      if issue:
        return issue + "。请核对 SDK 版本，勿改用支付查单"
    if name == "pay-transfer" and "getTransferService().transferBills(" in code:
      if (missing(pay + "service.WxPayService", "getTransferService") or
          missing(pay + "service.TransferService", "transferBills", pay + "bean.transfer.TransferBillsRequest") or
          ("getBillsByOutBillNo(" in code and missing(pay + "service.TransferService", "getBillsByOutBillNo", text))):
        return ("实际 JAR 未提供完整的新版 transferBills 和 getBillsByOutBillNo 调用链。"
                "核对商户已开通的转账方式，勿替换为旧版企业付款或批量转账")
    if name == "pay-bill" and "applyTradeBill(request)" in code and "downloadBill(bill.getDownloadUrl())" in code:
      if (missing(pay + "service.WxPayService", "applyTradeBill", pay + "bean.request.WxPayApplyTradeBillV3Request") or
          missing(pay + "service.WxPayService", "downloadBill", text)):
        return ("实际 JAR 未提供完整的 V3 applyTradeBill 和 downloadBill(String) 调用链。"
                "旧版按日期下载的重载不能接收下载地址。保留原始文件校验后重新预检")
  except ValueError:
    return None
  return None


def compatibility(local, version, dependency, name, test, examples):
  """Keep the compile result distinct from the version and business contract."""
  module = "weixin-java-" + dependency["module"]
  artifacts = local.artifacts if local else []
  versions = sorted({row["version"] for row in artifacts if row["artifact"] == module})

  def result(strategy, action):
    return {"sdk": module, "sdkVersions": versions, "strategy": strategy, "next": action}

  def notification(action):
    recommendation = result("adapt", action)
    retry = adapt_notification(local, name, examples)
    if retry:
      recommendation["adaptation"] = retry
    return recommendation

  if not local:
    return result("resolveClasspath", "从启动模块导出实际 classpath，再用 verify 逐项编译")
  if local.missing or local.duplicates:
    return result("resolveClasspath", "补齐依赖并排除重复 SDK 类后重新导出")
  if len({row["version"] for row in artifacts}) != 1:
    return result("alignVersions", "检查依赖树与 BOM，确认 SDK、公共模块和 Starter 的版本，再编译")
  if not versions:
    return result("missingModule", f"核实启动模块是否包含 {module}，检查装配方式和传递依赖")
  # A missing overload can be established from the JAR without compiling or executing the example.
  if test["status"] in ("unchecked", "failed"):
    hint = missing_guide_api(local, name, examples)
    if hint:
      return result("adapt", hint)
  if name == "miniapp-phone" and test["status"] in ("unchecked", "failed"):
    issue = phone_api_issue(local, examples)
    if issue:
      return result(*issue)
  if name == "mp-subscribe" and test["status"] in ("unchecked", "failed"):
    issue = mp_subscription_issue(local)
    if issue:
      action = issue + "。正常返回只登记受理，不能判定送达。业务必须关联消息 ID 时先核对支持返回 String 的版本，不要改用 sendOnce"
      strategy = notification(action) if test["status"] == "failed" else result("adapt", action)
      strategy["subscriptionSendReturn"] = "void"
      return strategy
  if test["status"] == "failed":
    if name == "pay-refund-notify":
      try:
        amount = local.check("com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result$Amount",
                             "getRefund", [])
      except ValueError:
        amount = None
      if amount and any(row["returns"] == ["java.lang.String"] for row in amount["matches"]):
        return notification("实际退款通知的 getRefund() 返回 String。严格校验十进制正整数和范围后按分解析，"
                            "核对本地退款金额。不要改用 payerRefund 或退款手续费，修改后重新编译并测试")
    if name == "pay-notify" and legacy_notify_result(local):
      return notification("实际 parseOrderNotifyV3Result 返回 WxPayOrderNotifyV3Result。"
                          "将示例的导入和嵌套类型改为 WxPayOrderNotifyV3Result 及其 DecryptNotifyResult，"
                          "保留原始正文、签名头和业务校验，在项目中重新编译并测试")
    return result("adapt", "按 preflight.diagnostics 定位行号，用实际 JAR 核对类型和重载，适配后重新编译")
  if test["status"] != "compiled":
    return result("verify", test.get("next", "启用 verify，用已解析依赖编译本场景示例"))
  if versions != [version]:
    return result("compiledFallback", "示例在实际依赖上可编译，沿用项目版本并核对行为差异、配置绑定和异常路径")
  return result("sameVersion", "复用已解析版本，在业务模块编译并验证配置和场景断言")


def route(root, topic, catalog):
  """Resolve a phrase without retaining it in reports, prompts or snapshot identifiers."""
  topics = {page.stem for page in (ROOT / "docs/ai/decisions").glob("*.json")}
  if topic in topics or topic in catalog:
    return topic
  intent = search(topic, root)
  if "channelHint" in intent:
    return intent
  if "topics" in intent:
    return {"status": "question", "id": "topic", "question": intent["question"], "choices": intent["topics"]}
  if "answers" in intent:
    if "question" in intent:
      if "entries" in intent:
        node = guide(ROOT, intent["topic"], intent["answers"])
        choices = {key: node["choices"][key] for key in intent["entries"] if key in node["choices"]}
      else:
        choices = {name: catalog[name]["title"] for name in intent["candidates"] if name in catalog}
      if not choices:
        raise ValueError("所选版本缺少对应消息指南，请核对实际 JAR")
      return {"status": "question", "id": intent["id"], "question": intent["question"], "choices": choices,
              "topic": intent["topic"], "answers": intent["answers"]}
    return {"topic": intent["topic"], "answers": intent["answers"]}
  candidates = intent.get("candidates", [item["id"] for item in intent.get("matches", [])])
  if intent.get("topic") in ("payment", "login", "account-mode"):
    return intent["topic"]
  if len(candidates) == 1 and "question" not in intent:
    return candidates[0]
  channels = {"pay-jsapi", "pay-app", "pay-native", "pay-h5"}
  if channels.intersection(candidates) and set(candidates) <= channels.union(
      {"miniapp-login", "mp-oauth", "pay-notify", "pay-refund"}):
    return "payment"
  if not candidates:
    raise ValueError("未匹配业务场景，请用产品名称与功能短语搜索，或提供场景 ID 或向导主题")
  return {"status": "question", "id": "topic", "question": intent.get("question", "涉及多个场景，先处理哪一个？"),
          "choices": {name: catalog[name]["title"] for name in candidates if name in catalog}}


def plan(root, project, local, topic, answers, build="", verify=False, review=False, compare_qualifiers=False,
         injection_summary=False, injection_detail=None, include_builds=None, with_snapshot=False, baseline=None,
         reports_after_ms=None):
  if reports_after_ms is not None:
    if not review or injection_summary or injection_detail is not None:
      raise ValueError("限定测试报告时间需要完整 review")
    if type(reports_after_ms) is not int or not 10**12 <= reports_after_ms < 10**13:
      raise ValueError("请传入测试开始前记录的 13 位 Unix 毫秒时间戳")
  if (with_snapshot or baseline is not None) and (not review or injection_summary or injection_detail is not None):
    raise ValueError("增量验收需要完整 review，不能与注入摘要或单项详情同时使用")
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
  # A scenario ID pins a guide. Only infer the account mode for unqualified login requests.
  infer_login = topic not in catalog and not re.search(
    r"单账号|单租户|单个小程序|(?:不需要|无需|不用|不要)(?:支持)?多(?:租户|账号)", normalized(topic))
  topic = route(root, topic, catalog)
  checkout_channel = topic.get("channelHint") if isinstance(topic, dict) else None
  if checkout_channel:
    inferred = topic["answers"]
    if any(key in answers and answers[key] != value for key, value in inferred.items()):
      raise ValueError("支付需求与向导答案冲突，请核对商户模式、退款和分账选择")
    answers = {**inferred, **answers}
    if (answers.get("merchant") in POST_PAYMENT_FLOWS
        or answers.get("channel", checkout_channel) != checkout_channel):
      raise ValueError("支付入口与原需求冲突，请核对商户模式和支付渠道")
    if answers.get("merchant") == "direct":
      answers["channel"] = checkout_channel
    elif answers.get("merchant") in ("partner", "legacy", "global"):
      # Direct merchant follow-ups are not valid on these review-only paths.
      for key in ("refund", "sharing"):
        if key in inferred:
          answers.pop(key)
    topic = "payment"
  if isinstance(topic, dict):
    if "answers" not in topic:
      return topic
    inferred = topic["answers"]
    if "choices" in topic:
      key = topic["id"]
      if any(inferred.get(k) != v for k, v in answers.items() if k != key):
        raise ValueError("需求与向导答案冲突，请核对业务场景及所需功能")
      if key not in answers:
        return topic
      if answers[key] not in topic["choices"]:
        raise ValueError("选择与原需求冲突，请从给出的候选项中选择")
      answers = {**inferred, **answers}
    elif answers and answers != inferred:
      raise ValueError("需求与向导答案冲突，请核对业务场景及所需功能")
    else:
      answers = inferred
    topic = topic["topic"]
  if topic == "mp-message" and answers:
    if answers.get("recipient", "follower") != "follower" or answers.get("direction") not in ("reply", "encrypted-reply"):
      raise ValueError("公众号回调只能选择明文或加密回复")
    topic, answers = "messaging", {"recipient": "follower", **answers}
  if topic in catalog:
    if answers:
      raise ValueError("直接指定场景时无需决策答案")
    decision = {"scenarios": [topic], "notes": [], "status": "ready"}
  else:
    decision = guide(ROOT, topic, answers)
    if decision["status"] == "question":
      if checkout_channel:
        decision.update(answers=answers, channelHint=checkout_channel)
        if decision["id"] == "merchant":
          for option in POST_PAYMENT_FLOWS:
            decision["choices"].pop(option, None)
      return decision
  if not decision["scenarios"]:
    return decision
  encrypted_mp = topic == "messaging" and answers.get("direction") == "encrypted-reply"
  tenant_phone = topic == "login" and answers.get("entry") in ("multi-tenant-phone", "multi-tenant-phone-only")
  authorization_flow = decision["scenarios"] if topic == "authorization" else []
  if not set(authorization_flow) <= catalog.keys():
    raise ValueError("所选版本缺少第三方平台授权或代调用指南，请核对实际 JAR 和授权方服务")
  # Keep all selected operations, including optional refunds, in the same export.
  payment_flow = decision["scenarios"] if topic == "payment" else []
  sharing = topic == "payment" and answers.get("sharing") == "yes"
  identity_checkout = topic == "payment" and answers.get("channel") in ("miniapp", "wechat")
  if not set(payment_flow) <= catalog.keys():
    raise ValueError("所选版本缺少支付流程需要的登录、支付或退款指南，请核对实际 JAR")
  if topic == "messaging" and answers.get("recipient") == "follower" and not set(decision["scenarios"]) <= catalog.keys():
    raise ValueError("所选版本缺少对应公众号消息指南，请核对实际 JAR")
  if topic == "messaging" and answers.get("recipient") in ("payment-event", "existing-event"):
    if not set(decision["scenarios"]) <= catalog.keys():
      raise ValueError("所选版本缺少商户回调或用户消息指南，请核对实际 JAR，勿自动替换接收产品")
    if answers["recipient"] == "payment-event":
      payment_flow = decision["scenarios"]
  if topic == "login" and answers.get("entry") == "enterprise-message" and not set(decision["scenarios"]) <= catalog.keys():
    raise ValueError("所选版本缺少企业微信网页授权或应用消息指南，请核对实际 JAR")
  if topic == "login" and "miniapp-phone" in decision["scenarios"] and not set(decision["scenarios"]) <= catalog.keys():
    raise ValueError("所选版本未匹配完整的小程序登录和手机号指南，请核对实际 JAR")
  if tenant_phone and not {"multi-tenant", "miniapp-phone"} <= catalog.keys():
    raise ValueError("所选版本未匹配完整的多租户登录和手机号指南，请核对两个场景和实际 JAR")
  diagnosis = diagnose(project, root) if project else {"projects": []}
  builds = {row["build"]: row for row in diagnosis["projects"]}
  if build and build not in builds:
    raise ValueError("请选择诊断结果中的构建文件")
  if not build and len(builds) > 1:
    return {"status": "question", "id": "build", "question": "哪个是业务启动模块？", "builds": sorted(builds)}
  build = build or next(iter(builds), "")
  context = builds.get(build, {})
  notes = decision["notes"]
  if sharing and answers.get("channel") == "existing":
    notes.append("核对已有订单的 settle_info.profit_sharing，勿为补充分账标记重新下单")
  selected = {Path(build).parent: build} if build else {}
  scope = {}
  if include_builds is not None and not isinstance(include_builds, list):
    raise ValueError("include_builds 应为构建文件列表")
  for other in include_builds or []:
    if not isinstance(other, str) or other not in builds or Path(other).parent in selected:
      raise ValueError("附加模块应使用诊断结果中与已选模块目录不同的构建文件")
    selected[Path(other).parent] = other
  if decision["scenarios"] == ["mp-message"] and any(builds[b].get("mpAesKeyDeclared") for b in selected.values()):
    if topic == "mp-message":
      answers = {"recipient": "follower"}
      options = guide(ROOT, "messaging", answers)["choices"]
      return {"status": "question", "topic": "messaging", "id": "direction", "answers": answers,
              "question": MP_MODE_QUESTION,
              "choices": {key: options[key] for key in ("reply", "encrypted-reply")}}
    if not encrypted_mp:
      notes.append(MP_PLAIN_NOTE)
  if include_builds:
    scope["includedProjects"] = [builds[other] for other in include_builds]
    notes.append("已合并指定模块的源码线索，请核实模块依赖、配置加载与实际运行范围。依赖方案以启动模块为准")
  if not context:
    notes.append("未指定业务项目，请确认启动模块和可复用组件")
  if context.get("findings"):
    notes.append("请核查项目诊断提示")
  resolved = [d["artifact"] for d in local.artifacts] if local else []
  version = diagnosis["indexVersion"] if project else index_version(root)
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
  step_dependencies = {}
  guide_bindings = {}
  steps = []
  for name in dict.fromkeys(decision["scenarios"]):
    if not re.fullmatch(r"[a-z0-9-]+", name) or name not in catalog:
      notes.append(f"所选版本缺少场景 {name}，请先核实接口")
      continue
    module = catalog[name]["module"]
    if tenant_phone and name == "miniapp-phone":
      # The phone guide takes an already selected WxMaService. Reuse the login account map.
      module = "ma"
    if module not in dependencies:
      dependencies[module] = dependency(module, name, context, resolved, config, notes, scope.get("includedProjects", []))
      if name == "mp-message" and encrypted_mp:
        encrypted_mp_service(root)
        notes.append("导出和预检使用 --mp-encrypted，MCP 传 mp_encrypted=true。保持 requireEncryption() 返回 true。"
                     "配置公众号 token 和 EncodingAESKey，"
                     "加密 POST 使用 msg_signature，校验解密后的目标原始 ID，禁止回退明文。")
        item = dependencies[module]
        if item.get("configurationExample"):
          item["configurationExample"] = encrypted_mp_config(item["configurationExample"])
      if name == "http-proxy" and dependencies[module]["artifact"] == starter_for("mp"):
        proxy_page = (docs / "scenarios/http-proxy.md").read_text(encoding="utf-8")
        proxy = re.search(r"^```yaml\n(wx:\n  mp:\n.*?)^```$", proxy_page, re.M | re.S)
        item = dependencies[module]
        item.pop("configurationExample", None)
        if proxy:
          item["configurationExample"] = proxy[1].strip()
        item["configurationReview"] = "复用单账号 Starter，在 config-storage 下核对 http-proxy-host 和 http-proxy-port，不再手工安装配置"
      if review:
        # Keep the product's full mapping before narrowing the example to the requested operations.
        for key, variable, optional in guide_placeholders(dependencies[module].get("configurationExample", "")):
          if key.count(".") == 2 or name == "http-proxy":
            guide_bindings[key.replace("-", "")] = (variable, optional)
      check_configuration(dependencies[module], local, notes, decision["scenarios"])
    item = dependencies[module]
    if name == "miniapp-login" and item["artifact"] in (starter_for("ma"), MULTI_SOLON) and item["action"] == "reuse":
      if infer_login and (not local or (item.get("resolvedVersion") and not local.missing and not local.duplicates)):
        if "multi-tenant" not in catalog:
          raise ValueError("所选版本缺少多租户登录指南，请核对 WxMaMultiServices，勿套用单账号示例")
        name = "multi-tenant"
        if topic == "miniapp-login":
          topic = name
        if item["artifact"] != MULTI_SOLON:
          item["configurationReview"] = "已识别小程序多账号 Starter，按可信租户选择服务，后续操作复用同一租户与 AppID"
      else:
        notes.append("当前项目使用小程序多账号映射，合并单账号登录模板前请核对装配方式，按需选用 multi-tenant")
    step_dependencies[name] = item
    if name == "miniapp-phone" and (tenant_phone or item["artifact"] in (starter_for("ma"), MULTI_SOLON)):
      notes.append("手机号请求按可信租户重新选择 WxMaService。先核对当前会话的租户、AppID 和 OpenID，"
                   "不匹配时不兑换授权码。顶层请求在 finally 中调用 WxMaConfigHolder.remove()。"
                   "勿引入单账号 Starter")
    row = catalog[name]
    page = (docs / "scenarios" / (name + ".md")).read_text(encoding="utf-8")
    if name == "multi-tenant":
      page = tenant_guide(page, item["artifact"])
    elif name == "multi-account":
      page = account_guide(page, item["artifact"])
    sharing_order = sharing and name in PAY_CHECKOUT
    if sharing_order:
      code = template(root, name, "service")["files"][0]["content"] if available(root, name) else ""
      if "setProfitSharing(true)" not in code or "request.setSettleInfo(" not in code:
        raise ValueError(f"所选版本缺少 {name} 分账下单模板，请核对实际 JAR 和下单参数")
    secure_callback = name == "mp-message" and encrypted_mp
    test = (preflight(root, local, name, template="main" if secure_callback or sharing_order else "",
                      tenant_artifact=item["artifact"] or "", mp_encrypted=secure_callback)
            if verify and local else {"status": "unchecked"})
    examples = re.findall(r"^```java\n(.*?)^```$", page, re.M | re.S)
    strategy = compatibility(local, version, item, name, test, examples)
    if test["status"] != "compiled":
      notes.append(f"{name} 尚未通过示例编译预检")
    elif strategy["strategy"] != "sameVersion":
      notes.append(f"{name} 需核对实际版本与业务行为")
    stem = "".join(part.capitalize() for part in name.split("-")) + "Adapter"
    if "## 验收" not in page or "```java" not in page:
      notes.append(f"{name} 的指南缺少示例或验收项，请人工核对")
    steps.append({"scenario": name, "title": row["title"], "requires": row["requires"],
                  "guide": "scenarios/" + name + ".md", "compatibility": strategy,
                  "suggestedFiles": [stem + ".java", stem + "Test.java"],
                  "preflight": {k: v for k, v in test.items() if k in ("status", "diagnostics", "next")},
                  "examples": examples,
                  "acceptance": page.partition("## 验收")[2].strip()})
  selection = [step["scenario"] for step in steps]
  modes = {}
  if "miniapp-phone" in selection and "miniapp-login" not in selection:
    if tenant_phone or step_dependencies["miniapp-phone"]["artifact"] in (starter_for("ma"), MULTI_SOLON):
      modes["miniapp-phone"] = "multi"
  specs = {name: template_spec(name, selection, modes.get(name)) for name in selection
           if name not in NATIVE_TEMPLATES and available(root, name, selection, modes.get(name))}
  website_config = ""
  if "website-login" in specs:
    website_config = template(root, "website-login", "config")["files"][0]["content"]
  routes = RouteChecks(root, specs if selected else {})
  reuse, evidence = candidates(root, version, project, builds, selected, steps, review, guide_bindings,
                               routes=routes, website_config=website_config, sharing=sharing,
                               agent_id_type=dependencies.get("cp", {}).get("agentIdType"))
  for item in dependencies.values():
    check_client(local, item, evidence["startupConfigs"], notes)
  if authorization_flow and (not set(authorization_flow) <= specs.keys()
                             or any(step["compatibility"]["strategy"] == "adapt" for step in steps)):
    authorization_flow = []
  if identity_checkout:
    notes.append("按支付 AppID 和当前用户查找登录时绑定的 OpenID，不能跨应用复用。服务端核对订单归属与金额，"
                 "预支付成功不入账，支付通知验签解密并核对原单后幂等入账")
  if payment_flow:
    if selection != payment_flow or any(
        step["compatibility"]["strategy"] in ("adapt", "bindingRequired") for step in steps):
      flow_label = POST_PAYMENT_FLOWS.get(
        answers.get("merchant"), "商户回调和用户消息" if topic == "messaging" else "收款流程")
      notes.append(f"请先核对账号装配和实际 SDK，按各场景调整后再组合验证{flow_label}")
      payment_flow = []
    elif not set(payment_flow) <= specs.keys():
      notes.append("当前版本未提供完整的支付流程模板，请分别核对指南，不要重复下单或申请退款")
      payment_flow = []
  for step in steps:
    name = step["scenario"]
    item = step_dependencies[name]
    mode = modes.get(name)
    registry = name == "multi-account" and item["artifact"] in MP_SERVICES
    if registry and (not local or local.missing or local.duplicates or
                     item["artifact"] not in {row["artifact"] for row in local.artifacts}):
      notes.append("导出公众号多账号模板需要包含对应组件的完整 --classpath-file，确保使用当前项目的 WxMpMultiServices")
      registry = False
    if name in specs or (name in NATIVE_TEMPLATES and available(root, name)
                         and (item["artifact"] == "weixin-java-mp" or registry)):
      step["template"] = suggestion(name, item, step["compatibility"]["strategy"], selection, mode)
      if name == "mp-message" and encrypted_mp:
        step["template"]["mpEncrypted"] = True
        step["template"]["integration"] += "。使用 --mp-encrypted，保持 requireEncryption() 返回 true 并配置 wx.mp.aes-key"
        step["examples"] = []  # The guide's minimal snippet handles only plaintext.
      if sharing and name in PAY_CHECKOUT:
        step["template"]["profitSharing"] = True
        step["template"]["integration"] += (
          "。实现 Orders.claim 时按服务端订单决定是否分账，符合条件时返回 Order(..., true)，"
          "核对请求中的 settle_info.profit_sharing，忽略客户端标记")
        step["examples"] = []
      if name == "website-login":
        step["template"]["configurationExample"] = website_config
      package = evidence.get("packageSelection", {}).get("javaPackage")
      if package:
        step["template"]["javaPackage"] = package
      if topic == "login" and len(selection) > 1 and all(key in specs for key in selection):
        step["template"]["scenarios"] = selection
      if name in payment_flow:
        step["template"]["scenarios"] = payment_flow
      if name in authorization_flow:
        step["template"]["scenarios"] = authorization_flow
      if routes.matches(name):
        step["template"]["routeChecks"] = routes.matches(name)
      if evidence.get("templateFiles"):
        checks = merge_checks(root, name, selection, mode, step["template"], evidence["startupModule"],
                              evidence["templateFiles"])
        if checks:
          step["template"]["mergeChecks"] = checks
    elif name == "miniapp-phone" and ("multi-tenant" in selection or mode == "multi"):
      notes.append("所选版本缺少多租户手机号模板，请按指南复用租户服务，勿套用单账号模板")
    if ((name == "http-proxy" and item["artifact"] != "weixin-java-mp")
        or step["compatibility"]["strategy"] in ("adapt", "bindingRequired")
        or step["preflight"]["status"] in ("failed", "blocked")):
      step["examples"] = []
  if review:
    evidence["compiled"] = CompiledInjections(project, selected, compare_qualifiers)
    for step in steps:
      step["review"] = summarize(step, step_dependencies[step["scenario"]], evidence, resolved)
      if step["review"].get("configurationChecks") and step.get("template", {}).get("status") == "candidate":
        step["template"].update(status="review", next="按 configurationChecks 核实配置并验证启动后再合并模板")
    if injection_summary or injection_detail is not None:
      if injection_summary:
        notes.append("空清单不代表通过。用 detailRef 查询单项详情，或按 at 从完整方案根节点回查证据")
      else:
        notes.append("仅展示选中注入点的静态证据，需核实实际装配和账号隔离")
      identity = list(selected.values()) if include_builds else build
      return {"status": "review", "topic": topic, "indexVersion": version, "build": build, **scope,
              "unreadableFiles": evidence["unreadable"],
              **summarize_injections(steps, topic, identity, injection_detail), "notes": notes}
    inputs = evidence["reportInputs"]
    for item in selected.values():
      inputs.update(builds[item].get("mavenParents", []))
      if "gradleCatalog" in builds[item]:
        inputs.add(builds[item]["gradleCatalog"])
    startup_reports = attach_reports(
      project, selected, steps, evidence["classes"], inputs, evidence.get("starterTest"),
      flows=evidence.get("flows", ()), routes=routes, reports_after_ms=reports_after_ms)
    if reports_after_ms is not None:
      notes.append("仅采信测试起点之后更新的报告，同一毫秒或更早的报告按过期处理")
    notes.append("静态检查和历史测试报告仅提供线索，请逐项核实 review.pending")
  if any(step.get("template", {}).get("routeChecks") for step in steps):
    notes.append("发现与模板重合的请求映射，请按 template.routeChecks 核对已有入口及其生效条件，避免重复注册")
  if any(step.get("template", {}).get("mergeChecks") for step in steps):
    notes.append("所选模块存在与模板同名的 Java 文件，请逐项核对 template.mergeChecks，优先复用并保留已有修改")
  file_checks = []
  if build:
    file_checks.append({"file": build, "task": "仅补充缺少的依赖，沿用现有版本管理"})
    for path in reuse.get("配置", []):
      file_checks.append({"file": path, "task": "确认生效的 profile 后合并配置占位符"})
  result = {"status": "review" if notes else "ready", "topic": topic, "indexVersion": version,
            "project": context, **scope, "classpath": local.report() if local else None,
            "reuseCandidates": reuse, "fileChecks": file_checks,
            "dependencies": list(dependencies.values()), "steps": steps, "notes": notes,
            "checklist": ["核对构建文件、激活配置与候选组件，优先复用现有实现",
                          "按场景验收项补充 Mock 和失败路径测试，在实际模块编译并运行",
                          "获授权后在测试环境联调，核对回调和业务结果，日志脱敏"]}
  if build:
    detected = sorted(evidence.get("testImports", set()))
    resolved_tests = sorted(local.test_frameworks) if local else []
    stack = {"buildTool": "maven" if build.endswith("pom.xml") else "gradle",
             "java": context.get("java"), "frameworks": context.get("frameworks", {}),
             "testImports": detected, "testClasspath": resolved_tests}
    choices = detected or resolved_tests
    if (len(choices) == 1 and choices[0] in ("junit5", "testng")
        and (not resolved_tests or choices[0] in resolved_tests)):
      stack["testFramework"] = choices[0]
      for step in steps:
        if "template" in step:
          step["template"]["testFramework"] = choices[0]
    else:
      stack["testReview"] = "请核对启动模块的测试源码与测试 classpath，再选择 junit5 或 testng"
    result["stack"] = stack
  if "packageSelection" in evidence and any("template" in step for step in steps):
    result["packageSelection"] = evidence["packageSelection"]
  if reports_after_ms is not None:
    result["reportsAfterMs"] = reports_after_ms
  if review:
    keys = [item for step in steps for item in step["review"]["configuration"]]
    result["startupReview"] = {
      "missingKeys": sorted({item["key"] for item in keys if not item["location"]}),
      "conditionalKeys": sorted({item["key"] for item in keys
                                 if evidence["startupScopes"].get(item["key"].replace("-", "")) == {"profile"}}),
      "configurationIssues": sorted({item["key"] for step in steps
                                     for item in step["review"].get("configurationChecks", [])}),
      **startup_reports,
    }
    result["acceptance"] = acceptance(result)
  if with_snapshot or baseline is not None:
    result["snapshot"] = snapshot(result, selected.values(), answers, verify, compare_qualifiers)
    if baseline is not None:
      result["incremental"] = compare_snapshots(baseline, result["snapshot"])
  return result
