"""Scenario review prompts and bounded, method-local evidence. No business code runs."""
import re
from typing import NamedTuple

if __package__:
  from .reuse import CHANNELS, calls, declarations
else:
  from reuse import CHANNELS, calls, declarations


class Check(NamedTuple):
  id: str
  signals: tuple
  verify: str
  regression: str


BINDING = Check("app_identity", ("appId", "openId", "identityPair"),
                "核对服务端取得的非空 OpenID 和当前应用 AppID 是否共同确定绑定，再签发会话。",
                "两个 AppID 使用同一 OpenID 时账号不串用，同一应用并发首次登录只创建一份绑定。")
STATE = Check("oauth_state", ("state",),
              "换取身份前校验 state 的会话归属、有效期和一次性消费。",
              "过期、跨会话及重复 state 均不触发换取身份。")
ORDER = Check("order_amount", ("setOutTradeNo", "setTotal", "setNotifyUrl"),
              "核实订单归属和待支付状态，从本地订单读取整数分金额及订单号，使用服务端通知地址。",
              "客户端价格变化不影响下单金额，客户端回跳不会直接触发发货。")


# The anchor must also be present in the selected version's guide and on a matching SDK type.
RULES = {
  "pay-notify": ("parseOrderNotifyV3Result", (
    Check("notify_input", ("setTimeStamp", "setNonce", "setSignature", "setSerial"),
          "核对原始通知正文和四个请求头的传递路径，解析失败时中止业务处理。",
          "分别省略各请求头，确认不会入账。"),
    Check("notify_order", ("getTradeState", "getMchid", "getAppid", "getOutTradeNo"),
          "从解析结果中核对支付成功状态、商户、应用和本地订单。",
          "缺头、非成功状态、商户或应用不匹配时均不入账。"),
    Check("notify_amount", ("getTotal", "getCurrency", "totalComparison"),
          "按本地订单逐项比对 total 整数分和币种，确认比较失败会终止入账。",
          "订单 1000 分，通知 999 分或币种不符时，订单和发货记录均不变。"),
    Check("notify_once", ("getTransactionId", "conditionalWrite"),
          "跟踪通知和查单的共同入账路径，核对交易号唯一约束、条件更新与提交后的成功应答。",
          "重复通知与查单并发到达仅入账和发货一次。模拟事务回滚后重试。"),
  )),
  "pay-refund": ("refundV3", (
    Check("refund_balance", ("setTotal", "setRefund"),
          "区分原单总额和本次退款额，并发校验时扣除处理中额度。",
          "原单 1000 分退 300 分时 total 仍为 1000，另一次并发退款不得超过剩余额度。"),
    Check("refund_once", ("setOutRefundNo", "getStatus"),
          "同一次超时重试复用退款单号，核对明确成功后才更新已退金额。",
          "处理中转成功并重复通知时只扣减一次，同单不同部分退款使用独立单号。"),
  )),
  "miniapp-login": ("getSessionInfo", (BINDING,)),
  "miniapp-phone": ("getPhoneNumber", (
    Check("phone_binding", ("openId", "getCountryCode", "getPurePhoneNumber"),
          "核实手机号授权 code 与登录 code 的来源，检查目标重载、当前绑定 OpenID 和换绑归属。",
          "授权过期、账号不匹配或号码已被占用时保留原绑定。"),
  )),
  "mp-oauth": ("getAccessToken", (STATE, BINDING)),
  "cp-oauth": ("getUserInfo", (
    STATE,
    Check("corp_identity", ("corpId", "getUserId"),
          "按企业和有效成员 UserID 查绑定，核实内部会话签发条件。",
          "不同企业的同名成员不串号，非成员不能建立内部会话。"),
  )),
  "multi-account": ("switchover", (
    Check("mp_selection", ("switchover", "finally", "WxMpConfigStorageHolder.remove", "cleanupInFinally"),
          "核对公众号选择失败时中止调用，顶层任务清理线程选择，嵌套调用恢复外层选择。",
          "同线程依次处理 A、未知账号、B，插入异常后确认不会沿用 A。"),
  )),
  "multi-tenant": ("getWxMaService", (
    Check("tenant_selection", ("getWxMaService", "null", "finally", "WxMaConfigHolder.remove", "cleanupInFinally"),
          "核对可信租户选择与空服务处理。共享模式检查执行线程上的选择、异常清理和嵌套恢复。",
          "交替处理两个租户、未知租户和异常请求，核对后续调用所用应用。"),
    BINDING,
  )),
}
for scenario, channel in CHANNELS.items():
  checks = [ORDER, Check("pay_channel", ("TradeTypeEnum." + channel,),
                         f"核对下单渠道 {channel} 和返回给终端的调起参数。",
                         f"捕获请求确认使用 {channel}，超时后先查原单。")]
  if channel == "JSAPI":
    checks.append(Check("jsapi_payer", ("setOpenid", "setPayer"),
                        "付款人 OpenID 应来自下单应用下的当前用户绑定。",
                        "切换应用后不得复用原应用付款人。"))
  RULES[scenario] = ("createOrderV3", tuple(checks))

# Only fixed labels and locations leave this module. A match is not proof of a comparison or write.
SPECIAL = {
  "appId": r"\b(?:appId|appid|getAppId|getAppid)\b",
  "openId": r"\b(?:openId|openid|getOpenId|getOpenid)\b",
  "identityPair": r"(?i)\b(?:get)?appid\b(?:\s*\(\s*\))?\s*,\s*(?:\w+\s*\.\s*)*(?:get)?openid\b",
  "totalComparison": (r"\bgetTotal\s*\(\s*\)\s*(?:[!=]=|\.\s*(?:equals|compareTo)\s*\()"
                      r"|(?:[!=]=|\bObjects\.equals\s*\()[\w.,() \t]{0,160}\bgetTotal\s*\("),
  "corpId": r"\b(?:corpId|corpid|getCorpId|getCorpid)\b",
  "state": r"\b(?:state|getState|consumeState|verifyState|validateState)\b",
  "conditionalWrite": r"\b(?:insertIfAbsent|markPaidIfPending|updateIfUnpaid|compareAndSet|putIfAbsent)\s*\(",
  "finally": r"\bfinally\s*\{",
  "null": r"\b(?:null|isNull|requireNonNull)\b",
}


def expression(signal):
  if signal in SPECIAL:
    return SPECIAL[signal]
  name = r"\s*\.\s*".join(map(re.escape, signal.split(".")))
  return r"\b" + name + r"\s*\("


class Method(NamedTuple):
  header: int
  body: int
  end: int
  name: str
  declaration: int


def method_signature(header, previous):
  end = re.search(r"\)\s*(?:throws\s+[\w.,$\s]+)?$", header)
  if end:
    depth = 1
    for i in range(end.start() - 1, -1, -1):
      if header[i] == ")":
        depth += 1
      elif header[i] == "(":
        depth -= 1
        if depth == 0:
          word = re.search(r"([\w$]+)\s*$", header[:i])
          if word and word[1] not in ("if", "for", "while", "catch", "switch", "try", "synchronized"):
            return word[1], previous + word.start()
          break
  return None


def method_ranges(source):
  """Pair braces and recognize method bodies, including annotated parameters and throws."""
  stack = []
  previous = 0
  for token in re.finditer(r"[{};]", source):
    if token[0] == "{":
      header = source[previous:token.start()]
      method = method_signature(header, previous)
      stack.append((previous, token.end(), method))
    elif token[0] == "}" and stack:
      header_start, start, method = stack.pop()
      if method:
        yield Method(header_start, start, token.start(), *method)
    previous = token.end()


def cleanup_in_finally(source, start, end, holder):
  depth = 0
  for token in re.compile(r"\bfinally\s*\{|[{}]|" + expression(holder)).finditer(source, start, end):
    if token[0].startswith("finally"):
      depth += 1
    elif depth:
      if token[0] == "{":
        depth += 1
      elif token[0] == "}":
        depth -= 1
      else:
        return token.start()
  return None


def sites(source, relative, scenarios, ranges, injected=None):
  """Match only typed SDK receivers. Keep separate calls and separate methods distinct."""
  active = {name: target for name, target in scenarios.items() if name in RULES}
  if not active or "Wx" not in source:
    return
  types = {sdk for target in active.values() for sdk in target}
  declared = [(sdk, var, offset) for sdk, var, offset, factory in declarations(source, types) if not factory]
  if not declared:
    return

  def enclosing(offset):
    return next((bounds for bounds in ranges if bounds.header <= offset < bounds.end), None)

  receivers = {(sdk, var, enclosing(offset)) for sdk, var, offset in declared}
  for receiver, chain, offset, channel in calls(source):
    for name, target in active.items():
      anchor, checks = RULES[name]
      if chain.split(".")[-1] != anchor:
        continue
      bounds = enclosing(offset)
      if not bounds or offset < bounds.body:
        continue
      sdk = next((sdk for sdk, methods in target.items() if chain in methods
                  and ((sdk, receiver, bounds) in receivers or (sdk, receiver, None) in receivers)), None)
      if not sdk:
        continue
      observed = {}
      if channel:
        if channel[1] != CHANNELS.get(name):
          continue
        observed["TradeTypeEnum." + CHANNELS[name]] = source.count("\n", 0, channel.start(1)) + 1
      observed.update(observations(source, bounds, checks))
      site = {"file": relative, "line": source.count("\n", 0, offset) + 1, "observed": observed}
      if injected and (offset, sdk) in injected:
        site["sdk"] = sdk
        site["injection"] = injected[(offset, sdk)]
      yield name, site, bounds


def observations(source, bounds, checks):
  """Return only allowlisted signal names and line numbers inside this method."""
  start, end = bounds.body, bounds.end
  observed = {}
  for check in checks:
    for signal in check.signals:
      if signal.startswith("TradeTypeEnum."):
        continue
      if signal == "cleanupInFinally":
        holder = next(label for label in check.signals if label.endswith(".remove"))
        location = cleanup_in_finally(source, start, end, holder)
        if location is not None:
          observed[signal] = source.count("\n", 0, location) + 1
        continue
      match = re.compile(expression(signal)).search(source, start, end)
      if match:
        observed[signal] = source.count("\n", 0, match.start()) + 1
  return observed


def business_review(name, locations, graph):
  anchor, checks = RULES[name]
  selected = locations[:5]
  # Factory files can follow the caller in the module scan.
  for site, _ in selected:
    if "injection" in site:
      site.update(graph.factories(site["sdk"]))
  return {"anchor": anchor, "sites": [site for site, _ in selected], "truncated": len(locations) > 5,
          "traces": graph.trace(selected, checks, observations),
          "checks": [check._asdict() for check in checks]}
