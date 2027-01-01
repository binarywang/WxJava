"""Read the reviewed Java and Spring MVC source templates without executing project code."""
from pathlib import Path
import re
from typing import NamedTuple

if __package__:
  from .local_sdk import code_api_issue, mp_subscription_issue, phone_api_issue, sharing_query_issue
else:
  from local_sdk import code_api_issue, mp_subscription_issue, phone_api_issue, sharing_query_issue

PAYMENT_DELIVERIES = (
  ("cp-message", "CpMessage", "企业微信应用消息"),
  ("cp-robot", "CpRobot", "企业微信群机器人消息"),
  ("miniapp-subscribe", "MiniappMessage", "小程序订阅消息"),
  ("mp-template", "MpTemplate", "公众号模板消息"),
  ("mp-subscribe", "MpSubscribe", "公众号订阅通知"),
)

# A combined export may contain several flows. Review each with its own natural-language request.
FLOW_CASES = (
  (("pay-refund", "pay-refund-notify"), "RefundRecoveryTest", "申请退款并接收退款通知"),
  (("pay-refund-query", "pay-refund-notify"), "RefundStatusTest", "退款查询和回调"),
  (("pay-order-query", "pay-notify"), "PaymentStatusTest", "已有扫码支付，只接查单和通知"),
  (("pay-jsapi", "pay-notify"), "BoundCheckoutTest", "已有公众号 OpenID，只接 JSAPI 下单和支付通知，普通商户 V3，只收款"),
  (("mp-oauth", "pay-jsapi", "pay-notify"), "MpCheckoutTest", "公众号网页授权后下单支付，境内普通商户 V3，只收款"),
  (("miniapp-login", "pay-jsapi", "pay-notify"), "MiniappCheckoutTest", "小程序登录后下单支付，境内普通商户 V3，不退款，不分账"),
  (("pay-notify", "pay-refund-notify"), "PaymentEventIsolationTest", "接收支付和退款回调"),
  (("cp-oauth", "cp-message"), "CpOauthMessageTest", "企业微信网页授权后发送应用消息"),
  (("multi-tenant", "miniapp-phone"), "MultiTenantLoginPhoneTest", "多个小程序登录并绑定手机号"),
  (("miniapp-login", "miniapp-phone"), "MiniappLoginPhoneTest", "小程序登录后绑定手机号"),
) + tuple(
  ((callback, delivery), prefix + suffix + "Test", f"处理{event}回调后发送{label}")
  for callback, prefix, event in (("pay-notify", "Paid", "支付"), ("pay-refund-notify", "Refund", "退款"))
  for delivery, suffix, label in PAYMENT_DELIVERIES
)


def matching_flows(scenarios):
  selected = set(scenarios)
  for required, name, _ in FLOW_CASES:
    # Login flows establish their own binding and exercise both payment steps.
    if name == "BoundCheckoutTest" and selected.intersection(("mp-oauth", "miniapp-login")):
      continue
    if selected.issuperset(required):
      yield required, name


def flow_role(name):
  if name in ("MpCheckoutTest", "MiniappCheckoutTest", "BoundCheckoutTest"):
    return "checkoutTest"
  # Isolation and delivery reports can both belong to the payment step.
  return "eventIsolationTest" if name == "PaymentEventIsolationTest" else "flowTest"


# Only known templates can be read. A project must provide its own application components.
TEMPLATES = {
  "miniapp-login": ("miniapp", "MiniappLogin", "用现有账号绑定和会话服务实现 Sessions.issue，按应用隔离用户"),
  "multi-tenant": ("ma", "MultiTenant", "由可信路由设置请求属性 verifiedTenant，实现 Sessions.issue，按租户、AppID、OpenID 隔离业务会话"),
  "miniapp-phone": ("miniapp", "MiniappPhone", "用服务端绑定查 OpenID，实现 Phones 并在事务内检查号码冲突"),
  "miniapp-logistics": ("miniapp", "MiniappLogistics", "实现 Parcels.find，按应用、登录用户、订单和包裹查找已授权运单，仅支持绑定买家 OpenID 的记录"),
  "miniapp-content": ("miniapp", "MiniappContent", "实现 Drafts，按应用与用户读取草稿，在事务中复核版本、权限及待审状态后写入审核决定"),
  "miniapp-code": ("miniapp", "MiniappCode", "实现 Store，每次按用户和 AppID 校验链接权限，按应用、环境、页面和 scene 隔离图片缓存"),
  "miniapp-subscribe": ("miniapp", "MiniappSubscribe", "实现 Notifications，校验发送权限和订阅授权，按应用、事件、用户和模板原子领取通知并记录结果"),
  "mp-js-sdk": ("mp", "MpJsSdk", "实现 Hosts.hostFor，按当前公众号 AppID 从服务端配置读取允许签名的完整域名"),
  "website-login": ("website", "WebsiteLogin", "实现 Sessions，按网站 AppID 和浏览器原子消费 state，独立配置 wx.website，不覆盖 wx.mp"),
  "mp-oauth": ("mp", "MpOauth", "实现浏览器会话与一次性 state 存储，绑定公众号身份后更新业务会话"),
  "mp-subscribe": ("mp", "MpSubscribe", "实现 Notifications，核对公众号订阅授权，原子领取授权和事件并保存受理消息 ID"),
  "mp-menu": ("mp", "MpMenu", "实现 Changes，按管理员与公众号串行领取已审批的普通菜单版本，备份后发布并回读核对"),
  "mp-tags": ("mp", "MpTags", "实现 Tasks，按公众号和操作人原子领取已审批任务，逐批确认进度，异常后先核对再恢复"),
  "mp-template": ("mp", "MpTemplate", "实现 Notifications，按公众号核对发送权限、收件人和模板，原子领取事件并保存受理消息 ID"),
  "mp-message": ("mp", "MpMessage", "用现有路由实现 Inbox，核对原始 ID。文本按 MsgId 去重，关注欢迎语需覆盖 welcomeOnce，按账号、发送者和事件时间去重"),
  "store-product": ("store", "StoreProduct", "实现 Catalog，核对操作人和店铺的草稿读取权限，按平台 SKU ID 比较线上与草稿售价，返回分差前复核映射版本"),
  "store-delivery": ("store", "StoreDelivery", "实现 Shipments，按店铺和操作人加载自寄批次，原子预留可发量和运单，结果不明时保留预留并回查"),
  "store-after-sale": ("store", "StoreAfterSale", "实现 Cases，按店铺和操作人授权，核对售后单与原订单，仅保存更新的状态，未知值登记核查，不触发退款或入库"),
  "store-order": ("store", "StoreOrder", "实现 Snapshots，从店铺授权记录取得字符串订单号，请求脱敏，事务内复核归属并仅保存更新的订单状态"),
  "open-miniapp": ("open", "OpenMiniapp", "实现 Grants，按会话和业务链接选择授权小程序，按映射版本隔离正式版码缓存，读写时复核租户和生成权限"),
  "open-mp": ("open", "OpenMp", "实现 Directory，按登录会话核对平台、租户和公众号菜单读取权限，查询后再次检查授权版本，只展示按钮名称"),
  "open-authorize": ("open", "OpenAuthorize", "实现 Approvals，校验管理员与租户，配置固定回调地址，跨实例消费一次性 state，复核授权范围和归属后绑定"),
  "cp-oauth": ("cp", "CpOauth", "实现 Sessions，按企业、应用和浏览器绑定一次性 state，核实成员访问权限并轮换会话"),
  "cp-customers": ("cp", "CpCustomers", "实现 Relations，按企业和应用授权查询跟进成员，只合并可见关系，仅凭已核准事件解除指定本地关系"),
  "cp-directory": ("cp", "CpDirectory", "实现 Departments，按操作人、企业和应用加载授权根，事务内复核版本并合并部门，保留不可见记录"),
  "cp-robot": ("cp", "CpRobot", "实现 Outbox，按企业、业务群和事件授权去重，从服务端取得机器人 Key、已审核正文和字节上限，未知结果先核对"),
  "cp-message": ("cp", "CpMessage", "从已授权通知事件取得单个成员和正文，实现 Deliveries 去重并记录不可达状态"),
  "pay-jsapi": ("pay", "PayJsapi", "实现 Orders.claim，核对登录用户、待支付订单、支付账号和 OpenID，再锁定下单请求"),
  "pay-native": ("pay", "PayNative", "实现 Orders.claim 跨渠道锁定本人待支付订单，按服务端金额下单。recordIssued 只记录出码，超时先查单"),
  "pay-h5": ("pay", "PayH5", "微信外 Wap 页面使用服务端请求属性 verifiedPayerIp，类型 InetAddress。实现 Orders.claim 跨渠道锁单，跳转不入账"),
  "pay-app": ("pay", "PayApp", "使用移动应用绑定的 AppID，实现 Orders.claim 跨渠道锁单和 recordPrepay。客户端调起结果不能作为入账依据"),
  "pay-transfer": ("pay", "PayTransfer", "实现 Ledger，限定直连商户已审批的活动奖励，原子占用单号，超时查原单，核对后幂等记账"),
  "pay-bill": ("pay", "PayBill", "实现 Imports，从已授权的直连商户任务读取账单日、私有目录和字节上限，校验后按商户、日期及类型幂等导入"),
  "pay-order-query": ("pay", "PayOrderQuery", "实现 Orders.findAuthorized，按用户、商户和应用读取获授权的订单，只返回核对后的支付状态"),
  "pay-notify": ("pay", "PayNotify", "用订单仓储实现 Ledger，在事务内校验并幂等入账，提交后才能应答"),
  "pay-refund": ("pay", "PayRefund", "用退款仓储实现 Refunds，校验权限并锁定已审批额度，按原退款单号查询和幂等确认"),
  "pay-profit-sharing-query": ("pay", "PaySharingQuery", "用 Records 按用户和商户读取分账单及交易号，只返回核对后的单据状态"),
  "pay-refund-query": ("pay", "PayRefundQuery", "用 Records 按用户和商户查已授权退款，只返回核对后的状态"),
  "pay-refund-notify": ("pay", "PayRefundNotify", "用 Inbox 幂等保存已核实的退款事件，提交成功后应答，异步与主动查单共用状态转换"),
}
# Native startup code has no HTTP route, YAML or Starter context.
NATIVE_TEMPLATES = {
  "http-proxy": ("mp", "HttpProxy", "从可信部署配置读取出站代理，在初始化客户端之前校验主机和端口，保留已有账号和构建器"),
  "multi-account": ("mp", "MultiAccount", "根据已授权业务账号映射配置键，顶层任务逐次选择公众号，失败立即中止并清理线程选择"),
  "shared-redis": ("mp", "SharedRedis", "在首次使用公众号服务前注入宿主管理的 WxRedisOps，同环境共享前缀，核实跨进程锁和过期行为"),
}
ALL_TEMPLATES = {**TEMPLATES, **NATIVE_TEMPLATES}
SINGLE_ACCOUNT_TEMPLATES = [name for name, (module, _, _) in TEMPLATES.items() if module != "ma"]
PAY_CHECKOUT = {"pay-jsapi", "pay-app", "pay-native", "pay-h5"}
PARTS = ("controller", "service", "test", "config")
STARTER_TEST = "example.starter.WxJavaStarterTest"
STARTER_FILE = "src/test/java/" + STARTER_TEST.replace(".", "/") + ".java"
STARTER_METHOD = "bindExportedYamlAndWireControllers"


class TemplateSpec(NamedTuple):
  folder: str
  module: str
  stem: str
  integration: str


TENANT_PHONE = TemplateSpec("multi-tenant-phone", "ma", "MultiTenantPhone",
                            "从当前业务会话设置 verifiedIdentity，核对 verifiedTenant，实现 Bindings 并在事务内复核号码归属")
CONTROLLER_SCENARIOS = {stem: name for name, (_, stem, _) in TEMPLATES.items()}
CONTROLLER_SCENARIOS[TENANT_PHONE.stem] = "miniapp-phone"


JAVA_ROLES = ("controller", "service", "test")
TEMPLATE_FILES = {stem + role.capitalize() + ".java" for stem in CONTROLLER_SCENARIOS for role in JAVA_ROLES}
TEMPLATE_FILES.update(stem + role + ".java" for _, stem, _ in NATIVE_TEMPLATES.values() for role in ("Service", "Test"))
TEMPLATE_FILES.update(name + ".java" for _, name, _ in FLOW_CASES)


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


def account_registry(local):
  if not local:
    return None
  if local.missing or local.duplicates:
    raise ValueError("请补齐公众号 classpath 并排除重复类后再选择多账号实现")
  wrappers = {row["artifact"] for row in local.artifacts if row["artifact"].startswith("wx-java-mp-")}
  if not wrappers:
    return None
  if len(wrappers) != 1 or not wrappers.issubset(MP_SERVICES):
    raise ValueError("请确认公众号多账号组件，单账号或多个组件不能自动选择服务")
  return next(iter(wrappers))


def template_spec(scenario, selection=(), miniapp_mode=None):
  """Resolve the source, Starter and business port together, independent of argument order."""
  if scenario == "miniapp-phone" and ("multi-tenant" in selection or miniapp_mode == "multi"):
    return TENANT_PHONE
  return TemplateSpec(scenario, *ALL_TEMPLATES[scenario])


def java_roles(scenario):
  return ("service", "test") if scenario in NATIVE_TEMPLATES else JAVA_ROLES


def merge_checks(root, scenario, selection, mode, template, module, sources):
  """Compare selected template names with observed files, without reading or replacing their contents."""
  stem = template_spec(scenario, selection, mode).stem
  names = {role: stem + role.capitalize() + ".java" for role in java_roles(scenario)}
  combined = template.get("scenarios", ())
  for required, path, role in selected_flows(root, combined):
    if required[0] == scenario:
      names[role] = path.name
  package = template.get("javaPackage")
  checks = []
  for role, filename in names.items():
    scope = "test" if role in ("test", "flowTest", "eventIsolationTest", "checkoutTest") else "main"
    paths = sources.get((scope, filename), ())
    if not paths:
      continue
    target = module / "src" / scope / "java" / package.replace(".", "/") / filename if package else None
    ordered = sorted(paths, key=lambda path: (path != target, path))
    checks.append({"role": role, "count": len(paths), "matches": [
      {"file": path.as_posix(), "kind": "targetPath" if path == target else "sameName"} for path in ordered[:5]]})
  return checks


def starter_for(module):
  product = "miniapp-multi" if module == "ma" else module
  return f"wx-java-{product}-spring-boot-starter"


def phone_mode(scenarios, requested, local):
  """Choose a phone template without adding a login endpoint to an existing project."""
  if requested is not None and (requested not in ("single", "multi") or "miniapp-phone" not in scenarios):
    raise ValueError("小程序账号模式仅适用于 miniapp-phone 模板，请选择 single 或 multi")
  if "miniapp-phone" not in scenarios:
    return None
  if "multi-tenant" in scenarios:
    if requested == "single":
      raise ValueError("多租户登录不能搭配单账号手机号模板")
    return "multi"
  if local:
    artifacts = {row["artifact"] for row in local.artifacts}
    modes = {mode for mode, module in (("single", "miniapp"), ("multi", "ma"))
             if starter_for(module) in artifacts}
    if len(modes) > 1:
      raise ValueError("classpath 同时包含两种小程序 Starter，请确认启动模块的账号模式")
    if requested and modes and requested not in modes:
      raise ValueError("所选单账号或多账号模式与实际小程序 Starter 不一致")
    if modes and not requested:
      if local.missing or local.duplicates:
        raise ValueError("自动选择手机号模板前请补齐 classpath 并排除重复 SDK 类")
      return modes.pop()
  return requested or "single"


def fixed_keys(module, example):
  """Check proxy properties individually, since config-storage is a group."""
  keys = [f"wx.{module}.{prop}" for prop in re.findall(r"(?m)^    ([\w-]+):", example)]
  if module == "mp" and "wx.mp.config-storage" in keys:
    keys.remove("wx.mp.config-storage")
    keys.extend("wx.mp.config-storage." + leaf for leaf in re.findall(r"(?m)^      (http-proxy-(?:host|port)):", example))
  return keys


def scoped_configuration(module, content, scenarios, *, required_only=False):
  """Scope callback settings and keep standalone client choices out of required settings."""
  if module == "mp" and "mp-message" not in scenarios:
    content = re.sub(r"(?m)^    token: .*\n?", "", content)
  if required_only and module in ("miniapp", "mp", "store"):
    return re.sub(r"(?m)^    config-storage:\n      http-client-type: HttpClient$\n?", "", content)
  if module != "pay":
    return content
  if not PAY_CHECKOUT.intersection(scenarios):
    content = re.sub(r"(?m)^    notify-url: .*\n?", "", content)
  if required_only or not {"pay-refund", "pay-refund-notify"}.intersection(scenarios):
    content = re.sub(r"(?m)^    refund-notify-url: .*\n?", "", content)
  return content


def available(root, scenario, selection=(), miniapp_mode=None):
  if scenario not in ALL_TEMPLATES:
    return False
  spec = template_spec(scenario, selection, miniapp_mode)
  folder = root / "docs/ai/templates" / spec.folder
  sources = [folder / (spec.stem + part.capitalize() + ".java") for part in java_roles(scenario)]
  return all(source.is_file() and not source.is_symlink() for source in sources)


def suggestion(scenario, dependency, strategy, selection=(), miniapp_mode=None):
  folder, module, _, integration = template_spec(scenario, selection, miniapp_mode)
  if scenario == "multi-account" and dependency["artifact"] in MP_SERVICES:
    return {"status": "review", "registry": dependency["artifact"], "framework": "Java",
            "path": "templates/" + folder, "integration": integration,
            "next": "导出与预检时使用同一份 --classpath-file，复用 WxMpMultiServices 和 wx.mp.apps 配置键"}
  if scenario in NATIVE_TEMPLATES:
    action = {
      "http-proxy": "复用尚未初始化的公众号服务，按实际客户端验证请求携带代理，避免重复安装配置",
      "multi-account": "复用已注册多账号的 WxMpService，按已授权配置键选择，顶层任务结束时清理线程上下文",
      "shared-redis": "仅用于原生 SDK 初始化，复用已有服务和存储，合并前预检实际依赖",
    }[scenario]
    return {"status": "review", "sdk": "weixin-java-mp", "framework": "Java", "integration": integration,
            "path": "templates/" + folder, "next": action}
  if module == "website":
    return {"status": "review", "sdk": "weixin-java-mp", "integration": integration,
            "path": "templates/" + folder, "next": "核对网站应用凭据与回调域，已有网站专用服务时复用该实例"}
  starter = starter_for(module)
  ready = (dependency["artifact"] == starter and dependency.get("resolvedVersion")
           and "configurationExample" in dependency and not dependency.get("unconfirmedKeys")
           and strategy in ("sameVersion", "compiledFallback"))
  artifact = dependency["artifact"] or ""
  if scenario == "mp-subscribe" and strategy == "adapt":
    action = "请先按旧版指南适配，不能直接使用依赖消息 ID 的模板"
  elif ready and "httpClient" in dependency and dependency["httpClient"]["status"] != "classesFound":
    ready = False
    action = "先核对 configurationReview 中的 HTTP 客户端和运行时依赖，验证 Starter 启动后再合并模板"
  elif ready and module == "ma":
    action = "确认租户来源和 wx.ma.apps 绑定，验证实际账号切换与异常清理，按项目依赖预检 main 和 all"
  elif ready:
    action = "确认使用 Spring MVC，按实际依赖预检 main 和 all，再合并模板"
  elif dependency.get("includedDeclarations"):
    action = "先确认附加模块如何提供服务实例，核实启动模块实际装配后再选取业务逻辑和测试"
  elif module == "ma" and artifact in ("weixin-java-miniapp", "wx-java-miniapp-multi-solon-plugin"):
    action = "保留现有租户服务选择和请求入口，仅参考业务校验和测试，不引入 Spring MVC 模板或 Starter"
  elif module == "ma":
    action = "先确认使用小程序多账号 Starter，核对 wx.ma.apps、可信租户路由和实际依赖，不混用单账号配置"
  elif "-multi-" in artifact:
    action = "保留多账号映射，由服务端按可信账号选择对应服务，避免套用单账号配置或直接注入默认服务"
  elif artifact.endswith("-solon-plugin"):
    action = "保留 Solon 插件和路由，选用服务层逻辑，按项目测试框架改写 MockMvc 用例"
  elif artifact.startswith("weixin-java-") and dependency.get("action") == "reuse":
    action = "复用原生 SDK 的初始化和服务实例，按现有框架迁移业务校验和测试，不额外引入单账号 Starter"
  else:
    action = "先核对框架、单账号 Starter、配置及指南预检结果，按已有装配方式选择可复用部分"
  result = {"status": "candidate" if ready else "review", "starter": starter, "integration": integration,
            "path": "templates/" + folder, "next": action}
  if folder == TENANT_PHONE.folder:
    if "multi-tenant" in selection:
      result["scenarios"] = ["multi-tenant", "miniapp-phone"]
      result["next"] = "组合选择 multi-tenant 和 miniapp-phone。" + action
    else:
      result.update(scenarios=["miniapp-phone"], miniappMode="multi",
                    next="复用已有登录，使用 --miniapp-mode multi 或 MCP 的 miniapp_mode=multi。" + action)
  return result


def template(root, scenario, part="all", *, selection=None, spec=None, registry=None):
  if scenario not in ALL_TEMPLATES:
    raise ValueError("可用模板为 " + ", ".join(ALL_TEMPLATES))
  if part != "all" and part not in PARTS:
    raise ValueError("模板部分应为 all、controller、service、test 或 config")
  folder, module, stem, integration = spec or template_spec(scenario, selection or ())
  docs = root / "docs/ai"
  files = []
  native = scenario in NATIVE_TEMPLATES
  if native and part not in ("all", "service", "test"):
    raise ValueError("原生 Java 配置模板仅支持 all、service 或 test")
  for role in (java_roles(scenario) if native else PARTS):
    if part not in (role, "all"):
      continue
    if role == "config":
      config = docs / "scenarios/website-login.md" if module == "website" else docs / "configuration.md"
      source = config.read_text(encoding="utf-8")
      section = source.split("## " + module + "\n", 1)[-1].split("\n## ", 1)[0]
      match = re.search(r"^```yaml\n(wx:\n  " + module + r":\n.*?)^```$", section, re.M | re.S)
      if not match:
        raise ValueError("缺少对应 Starter 配置，请检查文档版本")
      content = scoped_configuration(module, match[1], selection or [scenario])
      path = "src/main/resources/application-wxjava.yaml"
    else:
      name = stem + role.capitalize() + ".java"
      source = docs / "templates" / folder / name
      if registry and role == "test":
        source = source.parent / "registry" / name
      if not source.is_file() or source.is_symlink() or (registry and role == "test" and source.parent.is_symlink()):
        raise ValueError("此版本未提供对应模板，请使用该版本场景指南并执行预检")
      content = source.read_text(encoding="utf-8")
      if registry and role == "service":
        content = account_guide(content, registry)
      elif registry:
        content = content.replace("com.binarywang.spring.starter.wxjava.mp.service.WxMpMultiServices",
                                  MP_SERVICES[registry] + ".WxMpMultiServices")
      scope = "test" if role == "test" else "main"
      path = f"src/{scope}/java/example/wxjava/{name}"
    files.append({"role": role, "path": path, "content": content})
  dependencies = {"starters": [], "sdks": ["weixin-java-mp"]} if native or module == "website" else {"starter": starter_for(module)}
  if registry:
    dependencies["registry"] = registry
    dependencies["starters" if registry.endswith("-starter") else "plugins"] = [registry]
  return {"scenario": scenario, **dependencies,
          "framework": "Java" if native else "Spring MVC", "integration": integration, "files": files}


def select_test_framework(requested, local):
  if requested is None:
    return "testng"
  if requested == "auto":
    if not local or local.missing or len(local.test_frameworks) != 1:
      raise ValueError("无法确定唯一测试框架。请提供完整测试 classpath，或显式选择 junit5 或 testng")
    return next(iter(local.test_frameworks))
  if requested not in ("testng", "junit5"):
    raise ValueError("测试框架仅支持 junit5、testng 或 auto")
  return requested


def junit_test(code):
  """Adapt only the simple statements in our reviewed templates, never application code."""
  if code.count("import org.testng.annotations.Test;") != 1 or re.search(r"@Test\s*\(", code):
    raise ValueError("模板使用了未支持的测试注解，请用 TestNG 版本核对")
  code = code.replace("import org.testng.annotations.Test;", "import org.junit.jupiter.api.Test;")
  code = code.replace("import static org.testng.Assert.", "import static org.junit.jupiter.api.Assertions.")
  # TestNG uses actual first. Keep the expected value first in Jupiter's failure reports.
  calls = len(re.findall(r"\bassertEquals\s*\(", code))
  code, swapped = re.subn(r"(?m)^([ \t]*)assertEquals\(([^,\n]+), ([^,\n]+)\);$", r"\1assertEquals(\3, \2);", code)
  if swapped != calls or "org.testng." in code:
    raise ValueError("模板包含未支持的 TestNG 调用，请先核对断言")
  return code


DEFAULT_PACKAGE = "example.wxjava"
JAVA_RESERVED = set("""
  abstract assert boolean break byte case catch char class const continue default do double else enum extends
  final finally float for goto if implements import instanceof int interface long native new package private
  protected public return short static strictfp super switch synchronized this throw throws transient try void
  volatile while true false null _
""".split())


def valid_package(name):
  return (isinstance(name, str) and len(name) <= 200
          and re.fullmatch(r"[A-Za-z_][A-Za-z_0-9]*(?:\.[A-Za-z_][A-Za-z_0-9]*)*", name) is not None
          and not JAVA_RESERVED.intersection(name.split("."))
          and name.split(".")[0] != "java" and name != "example.starter")


def relocate(result, package):
  """Rewrite only reviewed template sources, never files in the user's application."""
  for row in result["files"]:
    if row["path"].endswith(".java"):
      row["path"] = row["path"].replace("/example/wxjava/", "/" + package.replace(".", "/") + "/")
      row["content"] = row["content"].replace(DEFAULT_PACKAGE, package)
  result["javaPackage"] = package


def selected_flows(root, scenarios):
  for required, name in matching_flows(scenarios):
    path = root / "docs/ai/templates/flows" / (name + ".java")
    if path.is_file() and not path.is_symlink():
      yield required, path, flow_role(name)


def flow_references(root, scenarios, module):
  """Each triggering step in a plan has its own test for the selected delivery."""
  for required, path, role in selected_flows(root, scenarios):
    code = path.read_text(encoding="utf-8")
    methods = re.findall(r"@Test\s+public void (\w+)\(\)", code)
    if not methods or len(set(methods)) != code.count("@Test"):
      continue
    yield {"scenarios": required, "role": role, "module": module,
           "file": (module / "src/test/java/example/wxjava" / path.name).as_posix(),
           "class": DEFAULT_PACKAGE + "." + path.stem, "package": DEFAULT_PACKAGE, "methods": methods,
           "sources": (code, junit_test(code)), "fixture": "missing"}


def encrypted_mp_config(content):
  token = "    token: ${WX_MP_TOKEN}"
  if content.splitlines().count(token) != 1 or re.search(r"(?m)^    aes-key:", content):
    raise ValueError("请核对公众号 token 和 aes-key 配置，无法自动生成加密回调配置")
  return content.replace(token, token + "\n    aes-key: ${WX_MP_AES_KEY}")


def encrypted_mp_service(root):
  source = root / "docs/ai/templates/mp-message/MpMessageService.java"
  if available(root, "mp-message"):
    code = source.read_text(encoding="utf-8")
    default = "default boolean requireEncryption() {\n      return false;"
    if code.count(default) == 1 and "if (inbox.requireEncryption())" in code:
      return code.replace(default, default.replace("false", "true"))
  raise ValueError("所选版本没有公众号加密回调模板，勿套用明文示例")


def compose(root, scenarios, part="all", *, maven_sdk=None, local=None, test_framework=None, miniapp_mode=None,
            java_package=None, mp_encrypted=False):
  """Optionally add a standalone Maven build without running it or reading a project's POM."""
  if java_package is not None and (part == "config" or not valid_package(java_package)):
    raise ValueError("Java 包名仅适用于源码模板，请用点分隔合法英文标识符，避开 java 命名空间和 example.starter")
  if test_framework is not None and part not in ("all", "test"):
    raise ValueError("选择测试框架需要 all 或 test 模板")
  framework = select_test_framework(test_framework, local)
  if not scenarios or len(scenarios) != len(set(scenarios)):
    raise ValueError("请指定不重复的模板场景")
  if len(scenarios) > 1 and set(scenarios).intersection(NATIVE_TEMPLATES):
    raise ValueError("原生 Java 配置模板请单独导出，避免与自动配置重复初始化")
  if any(name not in ALL_TEMPLATES for name in scenarios):
    raise ValueError("可用模板为 " + ", ".join(ALL_TEMPLATES))
  if mp_encrypted and "mp-message" not in scenarios:
    raise ValueError("加密回调选项需要 mp-message 模板")
  mode = phone_mode(scenarios, miniapp_mode, local)
  specs = {name: template_spec(name, scenarios, mode) for name in scenarios}
  if "multi-account" in specs:
    result = template(root, "multi-account", part, registry=account_registry(local))
  else:
    result = _compose(root, scenarios, part, specs)
  if mp_encrypted:
    service = encrypted_mp_service(root)
    result["mpEncrypted"] = True
    for row in result["files"]:
      if row["role"] == "config":
        row["content"] = encrypted_mp_config(row["content"])
      elif row["path"].endswith("/MpMessageService.java"):
        row["content"] = service
  if part in ("all", "test"):
    result["testFramework"] = framework
    if framework == "junit5":
      for row in result["files"]:
        if row["role"] == "test":
          row["content"] = junit_test(row["content"])
  if maven_sdk is not None:
    if part != "all":
      raise ValueError("独立 Maven 测试工程仅支持完整模板 all")
    result = add_maven(result, specs, maven_sdk, local)
    if result["framework"] != "Java":
      add_starter_test(root, result, specs.values())
  if java_package is not None:
    relocate(result, java_package)
  return result


def checkout_login_key(scenarios):
  """Only a single login entry determines which AppID a JSAPI order must use."""
  if "pay-jsapi" not in scenarios:
    return None
  keys = [key for scenario, key in (("miniapp-login", "wx.miniapp.appid"), ("mp-oauth", "wx.mp.app-id"))
          if scenario in scenarios]
  return keys[0] if len(keys) == 1 else None


def add_starter_test(root, result, specs):
  """Keep only the product and business mocks needed by this isolated project."""
  source = root / "docs/ai/templates/standalone/WxJavaStarterTest.java"
  if not source.is_file() or source.is_symlink():
    return  # Older guide bundles have only MockMvc tests.
  selected = {spec.folder for spec in specs} | {spec.module for spec in specs}
  code = source.read_text(encoding="utf-8")
  pattern = r"(?ms)^ *// <([a-z0-9-]+)>\n(.*?)^ *// </\1>\n"
  if not selected <= {match[1] for match in re.finditer(pattern, code)}:
    return  # A cached version may support only a subset of the requested Starters.
  if result.get("mpEncrypted"):
    if "// <mp-encrypted>" not in code:
      raise ValueError("所选版本缺少公众号加密配置装配测试")
    selected.add("mp-encrypted")
  if "pay" in selected:
    login_key = checkout_login_key(selected)
    if login_key:
      selected.add("linked-pay-app")
      selected.add("miniapp-jsapi" if login_key == "wx.miniapp.appid" else "mp-jsapi")
    else:
      selected.add("independent-pay-app")
  if PAY_CHECKOUT.intersection(selected):
    selected.add("pay-checkout")
  code = re.sub(pattern, lambda match: match[2] if match[1] in selected else "", code)
  if result["testFramework"] == "junit5":
    code = junit_test(code)
  result["files"].insert(-1, {"role": "test", "path": STARTER_FILE, "content": code})
  result["maven"]["starterTest"] = STARTER_TEST


def add_maven(result, specs, maven_sdk, local):
  if maven_sdk == "auto" and not local:
    raise ValueError("自动选择 Maven 测试版本需要 --classpath-file")
  if local:
    versions = {row["version"] for row in local.artifacts}
    if local.missing or local.duplicates or len(versions) != 1:
      raise ValueError("请先补齐 classpath、排除重复类并统一 WxJava 版本")
    if maven_sdk == "auto":
      artifacts = {row["artifact"] for row in local.artifacts}
      for module in sorted({spec.module for spec in specs.values()}):
        product = {"ma": "miniapp", "website": "mp"}.get(module, module)
        if "weixin-java-" + product not in artifacts:
          raise ValueError(f"classpath 缺少 weixin-java-{product}，无法自动确定该产品的实际版本")
        other = {"ma": "miniapp", "miniapp": "ma"}.get(module)
        if other and starter_for(other) in artifacts:
          raise ValueError("实际 classpath 含另一种小程序 Starter，请核对单账号与多账号装配方式")
      maven_sdk = versions.pop()
    elif maven_sdk not in versions:
      raise ValueError("Maven 测试版本与已加载的 WxJava 依赖不符，请核对实际版本")
  if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+(?:\.B)?", maven_sdk):
    raise ValueError("Maven 测试需要明确的 WxJava 版本 X.Y.Z、X.Y.Z.B 或 auto")
  if {"open-miniapp", "miniapp-code"}.intersection(specs):
    sources = (row["content"] for row in result["files"] if row["role"] == "service")
    issue = code_api_issue(local, sources, maven_sdk)
    if issue:
      raise ValueError(issue + "。请选择支持页面检查和正式版环境的实现后重新预检")
  if "pay-profit-sharing-query" in specs:
    issue = sharing_query_issue(local, maven_sdk)
    if issue:
      raise ValueError(issue + "。请核对依赖后重新预检，勿改用支付查单")
  if "mp-subscribe" in specs:
    issue = mp_subscription_issue(local, maven_sdk)
    if issue:
      raise ValueError(issue + "。此模板需要返回 String，请按旧版公众号订阅通知指南预检并适配")
  if "miniapp-phone" in specs:
    sources = (row["content"] for row in result["files"] if row["role"] == "service")
    issue = phone_api_issue(local, sources, maven_sdk)
    if issue:
      raise ValueError(issue[1] + "。如需先验证登录，请移除 miniapp-phone 后单独导出登录模板")
  starters = result["starters"] if "starters" in result else [result["starter"]]
  rows = "\n".join(f"""    <dependency>
      <groupId>com.github.binarywang</groupId>
      <artifactId>{starter}</artifactId>
      <version>${{wxjava.version}}</version>
    </dependency>""" for starter in starters + result.get("plugins", []) + result.get("sdks", []))
  # The build instructions always come from the installed tool, even with a different guide cache.
  pom = Path(__file__).with_name("standalone-pom.xml").read_text(encoding="utf-8")
  if result.get("framework") == "Java":
    before, web = pom.split("    <!-- mvc-start -->\n")
    pom = (before + web.split("    <!-- mvc-end -->\n")[1]).replace("wxjava-mockmvc", "wxjava-native")
  pom = pom.replace("@wxjava.version@", maven_sdk).replace("    <!-- wxjava-starters -->", rows)
  if result["testFramework"] == "junit5":
    test = """      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>"""
  else:
    test = """      <groupId>org.testng</groupId>
      <artifactId>testng</artifactId>
      <version>7.5.1</version>"""
  pom = pom.replace("      <!-- test-framework -->", test)
  result["files"].append({"role": "build", "path": "pom.xml", "content": pom})
  result["maven"] = {"sdkVersion": maven_sdk, "java8": "mvn test", "java17": "mvn -Pboot3 test"}
  return result


def _compose(root, scenarios, part, specs):
  """Build the whole selection before any write, with one configuration per shared product."""
  if {"ma", "miniapp"} <= {spec.module for spec in specs.values()}:
    raise ValueError("小程序单账号与多账号 Starter 不能混合导出。按现有账号模式选取登录模板，其他操作需复用所选租户服务")
  if TENANT_PHONE in specs.values() and not available(root, "miniapp-phone", miniapp_mode="multi"):
    raise ValueError("此版本缺少多租户手机号模板，请核对指南，不要混入单账号模板")
  if len(scenarios) == 1:
    return template(root, scenarios[0], part, spec=specs[scenarios[0]])
  files, starters, sdks, settings, integration = {}, [], [], {}, {}
  for scenario in scenarios:
    item = template(root, scenario, part, selection=scenarios, spec=specs[scenario])
    integration[scenario] = item["integration"]
    if item.get("starter") and item["starter"] not in starters:
      starters.append(item["starter"])
    for sdk in item.get("sdks", []):
      if sdk not in sdks:
        sdks.append(sdk)
    for row in item["files"]:
      if row["role"] == "config":
        module = specs[scenario].module
        if settings.setdefault(module, row["content"]) != row["content"]:
          raise ValueError("同一产品包含不同的模板配置，请分别核对")
      elif row["path"] in files:
        raise ValueError("模板源码路径冲突，请分别导出")
      else:
        files[row["path"]] = row
  if part in ("all", "test"):
    for _, flow, _ in selected_flows(root, specs):
      path = "src/test/java/example/wxjava/" + flow.name
      files[path] = {"role": "test", "path": path, "content": flow.read_text(encoding="utf-8")}
  if settings:
    path = "src/main/resources/application-wxjava.yaml"
    content = "wx:\n" + "".join(value.removeprefix("wx:\n") for value in settings.values())
    files[path] = {"role": "config", "path": path, "content": content}
  native = {"sdks": sdks} if sdks else {}
  return {"scenarios": scenarios, "starters": starters, **native, "framework": "Spring MVC",
          "integration": integration, "files": list(files.values())}


def export_template(result, destination):
  """Write only a new staging directory. Never merge into an existing application."""
  folder = Path(destination).expanduser()
  folder.mkdir(parents=True, exist_ok=False)
  paths = []
  for row in result["files"]:
    path = folder / row["path"]
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("x", encoding="utf-8") as stream:
      stream.write(row["content"])
    paths.append(row["path"])
  return {**{key: value for key, value in result.items() if key != "files"}, "paths": paths}


def patch_conflicts(steps):
  """Report one example per conflict group without including source text."""
  def location(hit):
    path = hit["file"]
    if not path.isprintable():
      path = repr(path)
    return path + (f":{hit['line']}" if "line" in hit else "")

  for step in steps:
    name = step["scenario"]
    for key in ("routeChecks", "mergeChecks"):
      for group in step["template"].get(key, []):
        label = group["role"] if key == "mergeChecks" else f"{group['method']} {group['path']}"
        yield f"{name} {key} {label} → {location(group['matches'][0])}（共 {group['count']} 处）"
    for hit in step.get("reuseEvidence", []):
      if hit["kind"] == "call":
        yield f"{name} reuseEvidence {hit['method']} → {location(hit)}"


def missing_patch_steps(root, steps):
  """Skip only direct call candidates; keep template variants and remaining conflict checks."""
  pending, skipped = [], []
  for step in steps:
    if any(hit["kind"] == "call" for hit in step.get("reuseEvidence", [])):
      skipped.append(step)
    else:
      pending.append(step)
  if not skipped:
    return steps, []
  flows = {path.name for _, path, _ in selected_flows(root, [step["scenario"] for step in pending])}
  remaining = []
  for step in pending:
    template = dict(step["template"])
    if template.get("mergeChecks"):
      # A combined test is not exported when one of its required steps is skipped.
      template["mergeChecks"] = [
        group for group in template["mergeChecks"]
        if group["role"] in JAVA_ROLES or Path(group["matches"][0]["file"]).name in flows]
    if step["scenario"] == "miniapp-phone" and template["path"] == "templates/" + TENANT_PHONE.folder:
      template["miniappMode"] = "multi"
    remaining.append({**step, "template": template})
  return remaining, list(patch_conflicts(skipped))


def project_patch(root, project, result, local=None, *, missing_only=False, profile=None, report=None):
  """Render an add-only Java patch relative to the project. Never modify the application."""
  package = result.get("packageSelection", {}).get("javaPackage")
  framework = result.get("stack", {}).get("testFramework")
  if not project or not package or not framework:
    raise ValueError("生成补丁需指定 --project 并确认唯一启动包和测试框架，请先查看 plan 的 packageSelection 和 stack")
  steps = result["steps"]
  if not steps or any(not step.get("template") for step in steps):
    raise ValueError("需要所有步骤均有可用模板")
  if profile is not None and not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9_.-]*(?: *& *!?[A-Za-z0-9][A-Za-z0-9_.-]*)*", profile):
    raise ValueError("--patch-profile 仅支持单个名称或形如 wechat & !offline 的条件")
  if missing_only:
    steps, skipped = missing_patch_steps(root, steps)
    if skipped and report:
      report("跳过已有 SDK 调用候选，请人工核对业务逻辑和跨场景测试。\n" + "\n".join(skipped))
    if not steps:
      return ""
  templates = [step["template"] for step in steps]
  conflicts = list(patch_conflicts(steps))
  if conflicts:
    raise ValueError("检测到已有实现，请核对并复用或手动合并，仅为缺少的场景生成补丁。"
                     "去掉 --patch 查看完整计划。\n" + "\n".join(conflicts))
  module = Path(result["project"]["build"]).parent
  scenarios = [step["scenario"] for step in steps]
  selection = compose(root, scenarios, local=local, java_package=package, test_framework=framework,
                      miniapp_mode=next((t["miniappMode"] for t in templates if "miniappMode" in t), None),
                      mp_encrypted=any(t.get("mpEncrypted") for t in templates))
  lines = []
  for row in selection["files"]:
    if not row["path"].endswith(".java"):
      continue
    path = module / row["path"]
    if path.is_absolute() or any(not re.fullmatch(r"[\w.-]+", part) or part in ("..", ".git") for part in path.parts):
      raise ValueError("补丁路径含不支持的字符或目录")
    target = project / path
    if target.exists() or any((project / part).is_symlink() for part in (path, *path.parents)):
      raise ValueError("补丁目标已存在或经过符号链接，请手动合并")
    name = path.as_posix()
    source = row["content"]
    if profile is not None and row["path"].startswith("src/main/java/"):
      annotation = f'@org.springframework.context.annotation.Profile("{profile}")'
      source, count = re.subn(r"(?m)^@(Service|RestController)$", lambda m: annotation + "\n" + m[0], source)
      if count != 1:
        raise ValueError("--patch-profile 仅适用于具有明确组件注解的 Spring MVC 模板")
    content = source.splitlines()
    lines.extend([f"diff --git a/{name} b/{name}", "new file mode 100644", "--- /dev/null",
                  f"+++ b/{name}", f"@@ -0,0 +1,{len(content)} @@"])
    lines.extend("+" + line for line in content)
  if not lines:
    raise ValueError("模板缺少 Java 文件")
  if missing_only and report:
    for step in steps:
      report(f"{step['scenario']} 接入要求：{step['template']['integration']}")
  return "\n".join(lines) + "\n"
