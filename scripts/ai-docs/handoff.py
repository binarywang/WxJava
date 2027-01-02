"""Render a compact checklist from known guides, coordinates and review counts."""
from collections import Counter
import re

if __package__:
  from .business import LAUNCH_PREFIX, MP_ENCRYPTION, SHARING_QUERY_ADVICE
  from .reuse import CHANNELS
  from .doctor import configuration_keys, guide_placeholders
  from .templates import checkout_login_key
else:
  from business import LAUNCH_PREFIX, MP_ENCRYPTION, SHARING_QUERY_ADVICE
  from reuse import CHANNELS
  from doctor import configuration_keys, guide_placeholders
  from templates import checkout_login_key


PREFLIGHT = {"compiled": "指南示例编译通过", "blocked": "编译预检受阻", "failed": "指南示例编译失败",
             "unchecked": "尚未预检"}
ACTIONS = {"reuse": "核对并复用", "consider": "待确认是否引入", "review": "先确认装配方式"}


def version(value):
  return value if value and re.fullmatch(r"[\w.+-]{1,64}", value) else "待确认"


def display_key(key):
  return re.sub(r"^wx\.ma\.apps\.[^.]+\.", "wx.ma.apps.{account}.", key)


def configuration(dependency):
  entries = [key for key, _ in configuration_keys(dependency.get("configurationExample", "").splitlines())]
  leaves = [key for key in entries if not any(child.startswith(key + ".") for child in entries)]
  keys = [display_key(key) for key in leaves + dependency.get("unconfirmedKeys", [])]
  return list(dict.fromkeys(keys))


def environment_table(dependencies, scenarios):
  """Read only the selected guide's simple WX placeholders, never project or process values."""
  rows = []
  variables = {}
  for dependency in dependencies:
    for key, name, optional in guide_placeholders(dependency.get("configurationExample", "")):
      variables[key] = name
      usage = "可省略" if optional else "需提供"
      rows.append(f"| `{display_key(key)}` | `{name}` | {usage} |")
  lines = ["", "## 示例环境变量", ""]
  if not rows:
    return lines + ["未找到可列出的 Starter 示例占位符，请按项目实际装配方式核对配置来源。"]
  lines.extend(["以下名称来自所选指南。沿用项目已有变量和配置来源，勿在清单中填写真实值。", "",
                "| 配置键 | 示例变量 | 使用示例时 |", "|---|---|---|", *rows])
  login = checkout_login_key(scenarios)
  if login in variables and "wx.pay.app-id" in variables:
    lines.extend(["", f"JSAPI 下单前确认 `{variables[login]}` 与 `{variables['wx.pay.app-id']}` "
                  "在当前环境绑定到同一个非空 AppID。按该 AppID 获取付款人 OpenID，勿打印实际值。"])
  if any("{account}" in row for row in rows):
    lines.extend(["", "按实际账号替换 `{account}`，为每个账号分配独立变量。"])
  return lines


def test_summary(review):
  """Keep class failures visible even if all matched scenario methods passed."""
  candidates = review["testCandidates"]
  methods = [method for test in candidates for method in test["methods"]]
  status = Counter(method["execution"]["status"] for method in methods)
  labels = {"passed": "通过", "failed": "失败", "flaky": "不稳定", "skipped": "全部跳过",
            "partial": "部分跳过", "unknown": "未匹配", "ambiguous": "报告冲突", "stale": "过期"}
  counts = "，".join(f"{label} {status[key]} 个" for key, label in labels.items() if status[key])
  summary = f"- 静态定位 {len(review['calls'])} 个调用文件、{len(methods)} 个测试方法。"
  yield summary + (counts + "。" if counts else "请确认测试入口和实际执行范围。")
  failed = sum(test["execution"]["status"] in ("failed", "flaky") for test in candidates)
  if failed:
    yield f"- {failed} 个候选测试类存在失败或不稳定记录，请核对类中失败用例与当前场景的关系。"
  if status["stale"]:
    yield "- 测试报告已过期，请按当前依赖、配置和源码重新运行后再验收。"
  if status["skipped"] or status["partial"]:
    yield "- 请检查测试筛选条件、禁用标记和参数化用例，补跑跳过的测试。"
  if status["unknown"] or status["ambiguous"]:
    yield "- 请核对测试方法名、所属模块及报告时间，确认目标方法实际执行。"
  if review.get("testFilesTruncated") or any(test["truncated"] for test in candidates):
    yield "- 测试线索已截断，请缩小模块范围并核对原始报告。"


def handoff(result, *, env_checklist=False):
  """Keep routing questions and out-of-scope decisions intact."""
  if "steps" not in result:
    return result
  scope = "配置仅列键名和示例变量名" if env_checklist else "配置仅列键名"
  lines = ["# WxJava 接入核对单", "", "## 依赖与配置", "",
           f"指南索引版本为 {version(result['indexVersion'])}。{scope}，按实际环境核对生效值。", ""]
  if stack := result.get("stack"):
    frameworks = ", ".join(stack["frameworks"]) or "待确认框架"
    tests = stack.get("testFramework") or stack["testReview"]
    lines.extend([f"启动模块使用 {stack['buildTool']}，Java {stack['java'] or '版本待确认'}，{frameworks}。测试建议为 {tests}。", ""])
  declared = result["project"].get("dependencies", [])
  for item in result["dependencies"]:
    artifact = item["artifact"]
    if artifact:
      selected = {row["version"] for row in declared if row["artifact"] == artifact and row.get("version")}
      evidence = "待确认版本"
      if item.get("resolvedVersion"):
        evidence = "实际解析 " + version(item["resolvedVersion"])
      elif len(selected) == 1:
        evidence = "项目声明 " + version(selected.pop())
      lines.append(f"- {ACTIONS[item['action']]} " + "`com.github.binarywang:" + artifact + "`" + f"（{evidence}）")
    else:
      lines.append(f"- {item['module']} 需要确认装配方式")
      declarations = dict.fromkeys((d["artifact"], version(d["version"])) for d in item.get("includedDeclarations", []))
      for name, declared_version in declarations:
        lines.append(f"  - 附加模块声明 `com.github.binarywang:{name}`（{declared_version}），待核实启动模块实际依赖")
    keys = configuration(item)
    if keys:
      lines.append("  - 核对 " + "、".join("`" + key + "`" for key in keys))
    if item.get("configurationReview"):
      lines.append("  - " + item["configurationReview"])
  cp = result.get("classpath") or {}
  if cp.get("testFrameworks") and any(step.get("template") for step in result["steps"]):
    if len(cp["testFrameworks"]) == 1 and not cp["missingJars"]:
      framework = cp["testFrameworks"][0]
      lines.append(f"- 测试依赖识别到 {framework}，完整模板的预检和导出可同时使用 `--test-framework auto`。")
    else:
      lines.append("- 请核对测试依赖，预检和导出时明确选择 `--test-framework junit5` 或 `--test-framework testng`。")
  if "packageSelection" in result:
    status = result["packageSelection"]["status"]
    if status == "candidate":
      lines.append("- 按启动类默认扫描范围推断了候选包名。核对已有组件后，用完整方案中的 "
                   "`template.javaPackage` 同步设置模板导出和预检的 `--java-package`。")
    else:
      reason = {"ambiguous": "存在多个启动类候选", "customScan": "检测到自定义组件扫描",
                "unreadable": "部分 Java 源码无法读取"}.get(status, "未能确认启动类包名")
      lines.append(f"- {reason}。请核对实际启动类和组件扫描范围后指定 `--java-package`。")
  startup = result.get("startupReview")
  if startup:
    for field, label in (("missingKeys", "未定位配置"), ("conditionalKeys", "仅在条件配置中发现，请确认激活范围"),
                         ("configurationIssues", "需要核对绑定")):
      if startup[field]:
        lines.append(f"- {label} " + "、".join(f"`{key}`" for key in startup[field]))
    for failure in startup["failures"]:
      lines.append(f"- 启动测试 `{failure['code']}` {failure['next']}。")
  if env_checklist:
    templates = [step["template"] for step in result["steps"] if step.get("template", {}).get("configurationExample")]
    lines.extend(environment_table(result["dependencies"] + templates, {step["scenario"] for step in result["steps"]}))
    if templates:
      lines.extend(["", "`wx.website` 仅用于网站扫码登录模板。已有网站应用配置时按原名称映射，勿复用公众号凭据。"])
  scenarios = [step["scenario"] for step in result["steps"]]
  if len(scenarios) > 1 and all(step.get("template", {}).get("scenarios") == scenarios for step in result["steps"]):
    lines.extend(["", "## 组合导出", "",
                  "预检和导出使用相同的场景顺序。将首项传给 MCP 的 `scenario`，其余项传给 `include_scenarios`。",
                  "", "`" + " ".join(scenarios) + "`"])
  lines.extend(["", "## 分场景接入与验收", ""])
  if any("review" in step for step in result["steps"]):
    if "reportsAfterMs" in result:
      lines.append("仅统计指定起点后更新的测试报告，请结合构建日志核实执行范围。")
    else:
      lines.append("以下统计来自历史报告，未限定本次构建起点。")
    ignored = max(step.get("review", {}).get("ignoredReports", 0) for step in result["steps"])
    if ignored:
      lines.append(f"有 {ignored} 份报告未读取，请核对报告格式、大小和路径。")
    lines.append("")
  for step in result["steps"]:
    lines.extend([f"### {step['title']}（{step['scenario']}）", "", "- 前提为" + step["requires"]])
    if step.get("template"):
      template = step["template"]
      keys = configuration(template)
      if keys:
        lines.append("- 采用该模板时核对 " + "、".join("`" + key + "`" for key in keys))
      for route in template.get("routeChecks", []):
        lines.append(f"- 模板路由 `{route['method']} {route['path']}` 匹配到 {route['count']} 处已有映射。"
                     "核对 `template.routeChecks` 中的入口、请求条件和实际装配，优先复用。")
      if template.get("mergeChecks"):
        checks = template["mergeChecks"]
        total = sum(row["count"] for row in checks)
        exact = sum(match["kind"] == "targetPath" for row in checks for match in row["matches"])
        location = f"其中 {exact} 个位于推荐路径。" if template.get("javaPackage") else "目标包名尚待确认。"
        lines.append(f"- 发现 {total} 个同名 Java 文件。{location}"
                     "先核对 `template.mergeChecks`，保留原有实现和测试，避免重复注册路由或 Bean。")
      if template["status"] == "candidate":
        lines.append("- 可选 Spring MVC 模板。" + template["next"] + "。" + template["integration"])
      else:
        lines.append("- 模板待核对。" + template["next"])
        if template.get("profitSharing"):
          lines.append("- " + template["integration"])
    lines.append("- " + PREFLIGHT[step["preflight"]["status"]] + "。" + step["compatibility"]["next"])
    retry = step["compatibility"].get("adaptation")
    if retry and retry["status"] == "compiled":
      lines.append("- 适配示例已编译，见方案中的 compatibility.adaptation.examples。合并前仍须验证业务校验和异常路径。")
    elif retry:
      lines.append("- 适配示例未通过编译预检，需在项目中核查依赖和调用方式。")
    if "review" in step:
      review = step["review"]
      other = review.get("otherPaymentChannels")
      if other:
        channels = "、".join(sorted({site["channel"] for site in other["sites"]}))
        lines.append(f"- 未定位 `{other['expected']}` 下单，已发现其他渠道（{channels}）。"
                     "核对入口及返回值，保留仍在使用的渠道，单独验证目标渠道。")
      if step["scenario"] == "website-login":
        for entry in review["configuration"]:
          if not entry["location"]:
            lines.append(f"- 未定位 `{entry['key']}`，核对启动环境的外部配置与实际注入。")
      for check in review.get("configurationChecks", []):
        lines.append(f"- `{check['key']}` {check['next']}。")
      for key, location in review.get("business", {}).get("mpEncryption", {}).items():
        if not location:
          lines.append(f"- 未定位 `{key}`。{MP_ENCRYPTION[key]}。")
      if review.get("paymentChannelWarnings"):
        lines.append(f"- {review['paymentChannelWarnings']} 处下单渠道无法静态确认。"
                     "分别模拟各入口，捕获 createOrderV3 首参并断言渠道和返回值。")
      if review.get("queryWrites"):
        writes = review["queryWrites"]
        methods = "、".join(sorted({site["method"] for site in writes["sites"]}))
        lines.append(f"- 查询方法及其下游调用中发现 {writes['count']} 处 SDK 写调用，包括 {methods}。"
                     "核对只读入口可达的分支，用 Mock 验证正常、超时和异常时均不触发写操作。")
      if review.get("sharingQueryWarnings"):
        issues = {code for site in review["business"]["sites"] for code in site.get("sharingQueryIssues", [])}
        advice = [text for key, text in SHARING_QUERY_ADVICE.items() if key in issues]
        lines.append("- `profitSharingQueryV3` 需核实。" + "。".join(advice) + "。用不同编号模拟串单并验证拒绝返回。")
      if review.get("callbackSourceWarnings"):
        getter = "getRefundNotifyUrl" if step["scenario"] == "pay-refund" else "getNotifyUrl"
        lines.append(f"- {review['callbackSourceWarnings']} 处请求疑似使用了另一类通知地址。"
                     f"核对 setNotifyUrl 的来源，应使用 {getter}() 对应的地址。用 Mock 捕获请求并核对实际通知路径。")
      if review.get("profitSharingWarnings"):
        lines.append(f"- {review['profitSharingWarnings']} 处下单需核对分账标记。"
                     "检查 setProfitSharing 和 setSettleInfo 是否作用于同一笔请求，"
                     "用 Mock 捕获 createOrderV3 第二个参数，验证分账订单传 true，普通订单省略标记。")
      prefix = LAUNCH_PREFIX.get(step["scenario"])
      if prefix and review.get(prefix + "Warnings"):
        fields = set()
        for site in review["business"]["sites"]:
          for issue in site.get(prefix + "Issues", []):
            if issue.get("code") == "extra":
              fields.add(f"核实并移除多余的 `{issue['field']}`")
            else:
              action = "补上" if issue.get("code") == "missing" else "核对"
              fields.add(f"{action} `{issue['field']}` 对应的 `{issue['getter']}()`")
        lines.append(f"- {CHANNELS[step['scenario']]} 调起字段映射需确认，" + "，".join(sorted(fields))
                     + "。用 HTTP 测试确认键名与字符串值。")
      if review.get("messageIdUseWarnings"):
        count = review["messageIdUseWarnings"]
        if step["compatibility"].get("subscriptionSendReturn") == "void":
          lines.append(f"- {count} 处订阅通知把 `void` 当作消息 ID 使用。按事件登记受理，修改后重新编译。")
        else:
          lines.append(f"- {count} 处公众号发送调用单独执行。"
                       "先核对 SDK 返回类型，若返回消息 ID，请按字符串原样保存并关联业务事件，区分受理和送达。")
      if review.get("notificationClaimWarnings"):
        lines.append(f"- {review['notificationClaimWarnings']} 处通知发送前未确认原子领取事件。"
                     "沿调用链核对授权和唯一约束，用重复事件及写回失败验证不会重发。")
      if review.get("mpSwitchIgnoredWarnings"):
        method = review["business"]["anchor"]
        failure = "返回 null" if method == "getWxMpService" else "返回 false"
        lines.append(f"- {review['mpSwitchIgnoredWarnings']} 处公众号选择忽略了 `{method}` 返回值。"
                     f"{failure} 时立即停止，验证未知账号不会读取上一个账号的数据。")
      if review.get("mpCleanupWarnings"):
        lines.append(f"- {review['mpCleanupWarnings']} 处公众号切换未确认对应的 finally 清理。"
                     "顶层任务调用 `WxMpConfigStorageHolder.remove()`，嵌套调用恢复外层选择。")
      if review.get("tenantLookupWarnings"):
        lines.append(f"- {review['tenantLookupWarnings']} 处登录未确认租户映射。核实服务端选取的租户，测试未知租户不兑换登录码。")
      if review.get("tenantCleanupWarnings"):
        lines.append(f"- {review['tenantCleanupWarnings']} 处租户调用未确认对应的 finally 清理。"
                     "核对线程选择的清理或恢复，模拟同线程异常后切换租户。")
      if review.get("phoneOpenIdWarnings"):
        lines.append(f"- {review['phoneOpenIdWarnings']} 处 `getPhoneNumber` 调用缺少或无法确认 OpenID 参数。"
                     "核对 SDK 版本和实际实现，传入当前用户在该小程序绑定的非空 OpenID。")
      authorization = review.get("business", {}).get("authorization")
      if authorization and not authorization["sites"]:
        lines.append(f"- 未定位 `{authorization['method']}`。请核对授权入口和回调是否使用同一应用，"
                     "检查授权范围和一次性状态的保存路径。")
      if review.get("oauthStateWarnings"):
        lines.append(f"- {review['oauthStateWarnings']} 处授权码兑换前未确认一次性消费 `state`。"
                     "核对原浏览器会话和应用，模拟过期、跨会话与重复回调，确认均不请求微信。")
        if any(site.get("oauthStateStandalone") for site in review["business"]["sites"]):
          lines.append("- 发现单独成句的消费调用。若返回布尔值，失败时立即停止兑换。若失败时抛异常，核实异常不会被吞掉。")
      if "starterTest" in review:
        startup = review["starterTest"]["execution"]["status"]
        lines.append(f"- 独立工程 WxJavaStarterTest 报告为 `{startup}`。需在业务应用中另行验证实际装配。")
      for key in ("flowTest", "eventIsolationTest", "checkoutTest"):
        if key not in review:
          continue
        flow = review[key]
        if key == "checkoutTest" and step["scenario"] == "mp-oauth":
          label, cases = "公众号网页授权到 JSAPI 下单及通知入账", "浏览器会话轮换、state 重放和跨应用支付"
        elif key == "checkoutTest" and step["scenario"] == "pay-jsapi":
          label, cases = "已有 OpenID 的 JSAPI 下单及通知入账", "跨应用绑定、订单归属、金额核对和并发去重"
        elif key == "checkoutTest":
          label, cases = "登录到 JSAPI 下单及通知入账", "跨应用身份、订单归属、金额核对和重复通知"
        elif key == "eventIsolationTest":
          label, cases = "支付与退款事件隔离", "同号单据、多笔部分退款、乱序和重复回调"
        elif step["scenario"] == "pay-refund":
          label, cases = "退款申请与通知恢复", "超时补记微信退款单号、通知重投和幂等确认"
        elif step["scenario"] == "pay-refund-query":
          label, cases = "只读退款查询与通知存储", "部分退款隔离、提前到达的通知和重复事件"
        elif step["scenario"] == "pay-order-query":
          label, cases = "只读查单与通知入账", "订单权限、延迟通知、交易号冲突和并发去重"
        elif step["scenario"] == "cp-oauth":
          label, cases = "企业微信网页授权到应用消息发送", "跨会话授权、应用切换和重复发送"
        elif step["scenario"] == "multi-tenant":
          label, cases = "多租户登录到手机号绑定", "跨租户请求、绑定变更和线程清理"
        elif step["scenario"] == "miniapp-login":
          label, cases = "登录到手机号绑定", "会话失效、跨应用绑定和授权码过期"
        else:
          label, cases = "回调到消息发送", "事件传递、去重和发送失败"
        lines.append(f"- {label}的参考流程测试为 `{flow['execution']['status']}`，"
                     f"可确认通过 {flow['passedMethods']}/{flow['expectedMethods']} 个方法。")
        if flow["fixture"] != "matched":
          lines.append(f"- 未找到与当前模板一致的流程测试，请核对项目自有的{cases}用例。")
        elif flow["execution"]["status"] != "passed":
          lines.append("- 请在启动模块完整重跑流程测试，核对最新报告。")
      lines.extend(test_summary(review))
    acceptance = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", step["acceptance"])
    lines.extend(["- 待联调与回归，" + " ".join(acceptance.split()), ""])
  if result.get("incremental"):
    delta = result["incremental"]
    lines.extend([f"增量检查发现 {len(delta['regressions'])} 项退步、{len(delta['improvements'])} 项改善，"
                  f"仍有 {len(delta['remaining'])} 项需核对。详见完整审查结果。", ""])
  if result["notes"]:
    lines.extend(["## 待确认事项", ""])
    lines.extend("- " + note for note in dict.fromkeys(result["notes"]))
    lines.append("")
  lines.extend(["## 上线与回退", "",
                "1. 复核生效的账号、权限、配置来源和密钥挂载，确认真实凭据及用户数据不会写入日志。",
                "2. 取得授权后在测试环境联调。按场景核对请求、业务结果和失败重试，记录实际测试结果。",
                "3. 小范围启用并观察错误和重复处理。保留上一版依赖及配置，异常时暂停新入口并按原版本回退。"])
  if any(step["scenario"].startswith("pay-") for step in result["steps"]):
    lines.append("4. 支付回退期间保持通知和对账可用。核对在途订单与退款，先查原单再决定是否重试。")
  return {"topic": result["topic"], "status": result["status"], "markdown": "\n".join(lines) + "\n"}
