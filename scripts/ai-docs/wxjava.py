"""Local WxJava guide search and Skill management. No network calls."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile

ROOT = Path(__file__).resolve().parents[2]
PROFILES = {"codex": ".agents/skills", "claude": ".claude/skills",
            "cursor": ".cursor/skills", "copilot": ".github/skills"}
RECEIPT = ".wxjava-installed.json"
# These merchant choices start from an existing payment, without a checkout channel.
POST_PAYMENT_FLOWS = {
  "direct-callbacks": "支付和退款回调",
  "direct-refund-followup": "退款查询和退款通知",
  "direct-refund-query": "申请退款和查询进度",
  "direct-refund-notify": "申请退款和退款通知",
  "direct-refund-full": "退款申请、查询和通知",
}
REFUND_OPERATIONS = ("pay-refund", "pay-refund-query", "pay-refund-notify")
# Only remove a whole excluded feature clause. “不要申请退款，只查进度” still needs refund context.
PAY_OPTION = r"(?:退款(?:通知|回调|查询)?|分账)"
EXCLUDED_PAY_OPTIONS = re.compile(
  rf"(?:^|[，,。；;])(?:不需要|无需|不用|不要|不涉及|不做)(?:接入|支持)?"
  rf"{PAY_OPTION}(?:[和与及、]{PAY_OPTION})*(?=$|[，,。；;])")
PAY_CHANNEL = r"(?:小程序|公众号|jsapi|native|app|h5|扫码|移动应用|原生应用)"
WEB_PAY = re.compile(
  r"(?:(?P<unclear>微信内(?:[和或与、]微信)?外|(?:企业微信|企微|小程序)内)"
  r"|(?P<inside>公众号内?|(?<!企业)微信(?:内(?:置浏览器)?|浏览器内?))"
  r"|微信外部?(?:(?:移动|手机)?浏览器)?|外部(?:移动|手机)?浏览器|手机(?=h5网页))"
  r"(?:打开|中|里)?的?(?:手机)?(?P<channel>h5|jsapi)?(?:网页|页面)?(?:发起|调起|接入)?(?:微信)?支付")
WECHAT_PAY = r"微信支付(?:apiv3|v3)?"
PAY_CONTEXT = rf"(?:{WECHAT_PAY}(?:{PAY_CHANNEL}(?:支付)?|支付)?|(?:{PAY_CHANNEL})?(?:微信)?支付(?:apiv3|v3)?)"
# Only consume a channel immediately qualifying this operation. Keep separate order requests intact.
PAY_NOTICE = re.compile(
  rf"{PAY_CONTEXT}的?(?P<refund>(?:部分)?退款)?的?(?:交易)?(?:成功后?|状态|结果|完成后?)?的?(?:异步)?(?:回调|通知)")
READ = r"(?:查(?:询|看|一下|下)?|补查)"
LOOKUP = rf"(?:{READ}|确认|核对)"
REFUND_QUERY = rf"{READ}(?:单笔|部分)?退款"
REFUND_LOOKUP = rf"(?:{REFUND_QUERY}(?:状态|结果|进度)?|(?:部分)?退款(?:单|状态|结果|进度)?查询)"
REFUND_NOTICE = r"(?:接收|处理|监听)?(?:退款(?:结果|状态|成功)?)?(?:异步)?(?:通知|回调)"
REFUND_JOIN = r"(?:和|与|及|以及|并且?|、|[+]|或者?|还是)"
REFUND_PRODUCT = r"(?:微信(?:支付)?(?:api)?(?:v3)?的?)?(?:部分)?退款"
REFUND_APPLY = rf"(?:(?:申请|发起|提交){REFUND_PRODUCT}|{REFUND_PRODUCT}申请)"
PRIOR_REFUND = re.compile(
  rf"(?:(?:(?:之前|此前|刚刚)(?:已经?)?|已经?|已有|不要|不用|不需要|无需|禁止|不能|不再|不|别|勿)(?:再次?|重复|重新|接入|实现)?{REFUND_APPLY}"
  rf"|{REFUND_APPLY}(?:已经?(?:完成|接入|实现|提交|发起)|(?:请求)?(?:一直|已|发生)?(?:超时|失败)了?))")
REFUND_STEP = rf"(?:[，,]?(?:{REFUND_JOIN}|后[，,]?再?|然后)|[，,])"
REFUND_PROGRESS = rf"(?:{REFUND_LOOKUP}|{READ}(?:状态|结果|进度|到账情况)?)"
REFUND_SUBMISSION = re.compile(
  rf"(?:请帮我|请)?(?:境内)?(?:普通商户v3[，,]?)?(?:{PAY_CONTEXT})?(?:接入|实现|支持)?"
  rf"{REFUND_APPLY}(?P<join>{REFUND_STEP})"
  rf"(?:(?P<lookup>{REFUND_PROGRESS})(?:(?P<next>{REFUND_STEP}){REFUND_NOTICE})?"
  rf"|{REFUND_NOTICE}(?:(?P<reverse>{REFUND_STEP}){REFUND_PROGRESS})?)[。！!？?]?")
REFUND_FOLLOWUP = re.compile(
  rf"(?:请帮我|请)?(?:境内)?(?:普通商户v3[，,]?)?(?:{PAY_CONTEXT})?(?P<existing>(?:我们?)?已有退款单?了?[，,]?(?:现在|怎么|如何)?)?"
  rf"(?:只需要|只需|只要|只)?(?:接入|接|实现|支持)?"
  rf"(?:(?(existing){REFUND_PROGRESS}|{REFUND_LOOKUP})(?P<join>{REFUND_JOIN}){REFUND_NOTICE}"
  rf"|(?:接收|处理)?退款(?:结果|状态)?(?:异步)?(?:通知|回调)(?P<reverse>{REFUND_JOIN})(?:{REFUND_LOOKUP}|查询))[。！!？?]?")
BY_NUMBER = rf"(?:{PAY_CONTEXT}(?:按|用|通过|根据))?"
REFUND_BY_NUMBER = re.compile(rf"{BY_NUMBER}(?:商户退款单号|outrefundno)(?:查询|查单)")
REFUND_WRONG_ID = re.compile(
  rf"{BY_NUMBER}(?:商户订单号|微信支付订单号|交易号|outtradeno|transactionid|refundid)[，,]?(?:怎么|如何)?{REFUND_QUERY}")
ORDER_DETAIL = r"(?:(?:订单|交易)(?:支付)?(?:状态|结果)?|状态|结果|是否已?成功)"
PAY_LOOKUP = rf"(?:{PAY_CONTEXT}|jsapi|native)"
ORDER_QUERY = re.compile(
  rf"{LOOKUP}(?:已有的?|现有的?)?{PAY_LOOKUP}的?{ORDER_DETAIL}"
  rf"|{PAY_LOOKUP}的?(?:(?:主动|只需|只要|只)?查单|(?:只需|只要|只)?{LOOKUP}(?:支付)?{ORDER_DETAIL}"
  rf"|订单状态|{ORDER_DETAIL}(?:查询|怎么查))"
  rf"|{PAY_CONTEXT}查询(?=$|[。？?])"
  rf"|{LOOKUP}(?:这笔)?订单的?(?:支付状态|是否(?:已经?)?支付)"
  rf"|{BY_NUMBER}(?:商户订单号|微信支付订单号|outtradeno)(?:查单|查询)")
# A previous, timed-out or declined checkout qualifies only the adjacent follow-up.
# Keep explicit combinations like “JSAPI 下单和查询支付状态” as two independent operations.
ONLY = r"(?:只|仅)(?:需要?|想|要)?"
SKIP_CREATE = (r"(?:已经?(?:有|完成|接入|实现)|不需要|不要|不用|无需|不再|禁止|不能|不|别|勿)"
               r"(?:再次?|重新|重复)?(?:发起|新增|接入|实现|做)?")
CHECKOUT = r"(?:出码|下单|生成二维码)"
PRIOR_ORDER = (rf"(?:{PAY_CONTEXT}(?:订单已经?创建|已经?(?:下单|生成|接入)|下单(?:已经?接好|后|超时)|(?=[，,]?{ONLY}))"
               rf"|{SKIP_CREATE}(?:{PAY_CONTEXT}{CHECKOUT}?|{PAY_CHANNEL}下单)"
               rf"|{PAY_CONTEXT}[，,]?{SKIP_CREATE}{CHECKOUT}"
               rf"|{PAY_CHANNEL}下单(?:已经?接好|后|超时))")
FOLLOWUP = rf"{PRIOR_ORDER}[，,]?(?:想知道|如何|怎么|需要|{ONLY})?"
ORDER_FOLLOWUP = re.compile(
  rf"{FOLLOWUP}(?:支付查单|查单|{READ}(?:订单|交易)(?:状态|结果)?|是否已?支付成功)")
NOTICE_FOLLOWUP = re.compile(
  rf"{FOLLOWUP}(?:接入|接收|接|处理|监听)?(?:支付)?(?:成功|结果|异步)?(?:回调(?:通知)?|通知)")
STATUS_LOOKUP = rf"(?:(?:支付)?查单|{READ}(?:支付|订单|交易)(?:状态|结果))"
STATUS_NOTICE = r"(?:接收|处理|监听)?(?:支付)?(?:成功|结果|异步)?(?:通知|回调)"
STATUS_JOIN = r"(?:和|并|及|与|[、，,+]|或(?:者)?|还是)"
STATUS_PAIR = (rf"(?:接入|接|做|补充)?(?:{STATUS_LOOKUP}{STATUS_JOIN}{STATUS_NOTICE}"
               rf"|{STATUS_NOTICE}{STATUS_JOIN}{STATUS_LOOKUP})")
STATUS_ONLY = re.compile(FOLLOWUP + STATUS_PAIR)
APP_CHANNEL = r"(?:(?<![a-z])(?:原生)?app|移动应用|原生应用)"
CHECKOUT_STATUS = re.compile(
  rf"(?P<before>{SKIP_CREATE})?(?P<channel>(?P<scan>native|(?:微信)?扫码)|h5|jsapi|公众号|小程序|{APP_CHANNEL})"
  rf"支付(?:apiv3|v3)?[，,：:]?(?P<after>{SKIP_CREATE})?(?:接入|新增|实现)?"
  rf"(?(scan){CHECKOUT}|下单){STATUS_JOIN}(?:{ONLY})?{STATUS_PAIR}")
STATUS_STEPS = ("pay-order-query", "pay-notify")
STATUS_FLOWS = {"existing": STATUS_STEPS, "app-query": ("pay-app", *STATUS_STEPS),
                "native-query": ("pay-native", *STATUS_STEPS),
                "h5-query": ("pay-h5", *STATUS_STEPS), "jsapi-query": ("pay-jsapi", *STATUS_STEPS)}
RECIPIENT = r"(?:用户|买家|客户|付款人)"
SEND_TO = rf"(?:给|向){RECIPIENT}(?:发送|推送|发)?"
CP_DELIVERY = (r"(?:(?:(?:给|向)(?:员工|成员|财务))?(?:发送|推送|发)(?:企微|企业微信)应用消息"
               r"|(?:给|向)员工(?:发送|推送|发)通知)")
CALLBACK_KIND = r"的?(?:成功|结果)?(?:异步)?"
CALLBACK_JOIN = rf"{CALLBACK_KIND}(?:回调|通知)?(?:和|与|及|、|\+)"
BOTH_CALLBACKS = (
  rf"{PAY_CONTEXT}{CALLBACK_JOIN}(?:部分)?退款"
  rf"|(?:部分)?退款{CALLBACK_JOIN}{PAY_CONTEXT}")
CALLBACK_END = rf"{CALLBACK_KIND}(?:回调|通知)"
MERCHANT_CALLBACK = (
  rf"(?:商户|服务端)?(?:(?P<both>{BOTH_CALLBACKS})|(?P<refund>(?:{PAY_CONTEXT}|微信)?的?(?:部分)?退款)|{PAY_CONTEXT})"
  rf"{CALLBACK_END}")
DUAL_CALLBACK = re.compile(rf"(?:{BOTH_CALLBACKS}){CALLBACK_END}")
CALLBACK_CHECK = r"(?:验签|验证签名|解密|幂等(?:处理)?|去重)"
CALLBACK_HANDLING = (
  rf"[，,]?(?:都|均)?(?:需要?|要|并|做)?(?:接入|接|处理|{CALLBACK_CHECK}"
  rf"(?:(?:[，,、和及与并]|以及)?{CALLBACK_CHECK}){{0,3}}(?:后处理)?)")
DELIVERY = (
  rf"(?:(?P<member>{CP_DELIVERY})|(?:(?:向|给){RECIPIENT})?(?:发送|推送|发)"
  r"(?:(?P<mini>小程序)订阅(?:通知|消息)|公众号(?:(?P<template>模板消息)|订阅(?:通知|消息))))[。！!]?")
RECEIVE = r"(?:接收|接入|处理|监听|收到)"
CALLBACK_REQUEST = re.compile(
  rf"(?:已有下单和退款[，,]?)?(?:需要|想要?)?(?:同时)?(?:{ONLY})?(?:{RECEIVE}|接)?{MERCHANT_CALLBACK}"
  rf"(?:{CALLBACK_HANDLING})?"
  r"(?:(?:之?后|时)?[，,]?(?:不需要|无需|不用|不要|暂不|不)(?:再)?(?:发送|推送|发)(?:消息|通知))?[。！!]?")
CALLBACK_THEN = re.compile(
  rf"{RECEIVE}?{MERCHANT_CALLBACK}(?:{CALLBACK_HANDLING})?(?:之?后|时)[，,]?(?:再)?")
CALLBACK_ONLY = re.compile(
  rf"(?:{ONLY})?{RECEIVE}?{MERCHANT_CALLBACK}(?:之?后|时)?[，,]?(?:不需要|无需|不用|不要|暂不|不){DELIVERY}")
EXISTING_CALLBACK = re.compile(
  rf"(?P<prior>已经?(?:有|接入|实现|完成))?{MERCHANT_CALLBACK}(?P<ready>已经?(?:接好|完成|实现|接入))?"
  rf"[，,]?{ONLY}")
PAY_EVENT = rf"(?:(?:{PAY_CONTEXT}的?)?(?:部分)?退款|{PAY_CONTEXT})(?:成功|完成|到账|结果)?"
# Consume only an event qualifying an outbound message. Explicit operations remain separate choices.
MESSAGE_CONTEXT = re.compile(
  rf"(?P<operation>申请|发起|提交|{READ})?{PAY_EVENT}"
  rf"(?:(?:之?后|时|(?<=成功))[，,]?(?:(?:给|向){RECIPIENT})?(?:发送|推送|发)|后?通知给?{RECIPIENT}[，,]?(?:使用|通过|用))"
  r"(?=(?:小程序|公众号)?订阅(?:消息|通知)|(?:公众号)?模板消息)")
USER_NOTICE = re.compile(
  rf"{PAY_EVENT}(?:之?后|时)?[，,]?(?:通知给?{RECIPIENT}|{SEND_TO}通知)|{SEND_TO}{PAY_EVENT}通知")


def normalized(value):
  return re.sub(r"[\s_-]+", "", value.casefold())


def refund_terms(text):
  text = text.replace("已有退款", "退款")
  # A channel can qualify a refund record. Keep separate requests such as “小程序支付和退款查询”.
  text = re.sub(PAY_CONTEXT + rf"(?:的?订单)?的?(?={READ}?(?:单笔|部分)?退款)", "", text)
  text = re.sub(REFUND_QUERY, "查询退款", text)
  text = re.sub(r"(查询|查|申请|发起|提交)" + REFUND_PRODUCT, r"\1退款", text).replace("退款的", "退款")
  return re.sub(r"(?:申请|提交|发起)退款(?=(?:结果|成功|完成|异步)?(?:回调|通知))", "退款", text)


def web_payment_terms(text):
  """Select the trade type by browser and preserve explicit conflicts for the payment guide."""
  conflict = False
  # Treat Native and 扫码 as one channel before removing the payment event from a follow-up.
  text = re.sub(rf"(?:{WECHAT_PAY})?native(?:扫码)?(?:支付|(?=下单))|(?:微信)?(?:支付二维码|扫码收款)",
                "native支付", text)

  def channel(match):
    nonlocal conflict
    if match["inside"]:
      # Keep the original product for subscription messages.
      return "公众号支付" if match["inside"].startswith("公众号") else "jsapi支付"
    if match["unclear"] == "小程序内" and match["channel"] != "h5":
      return "小程序支付"
    if match["unclear"] or match["channel"] == "jsapi":
      conflict = True
    return "h5支付"

  text = re.sub(rf"(?:{WECHAT_PAY})?(h5|jsapi|{APP_CHANNEL})(?=下单)", r"\1支付", text)
  text = WEB_PAY.sub(channel, text)
  return text, conflict


def payment_status_terms(text):
  """Require an explicit checkout before adding it to a query and notification request."""
  checkout = CHECKOUT_STATUS.search(text)
  match = checkout or STATUS_ONLY.search(text)
  if not match:
    return text, None
  flow = "existing"
  operations = "支付查单和支付回调"
  if checkout and not (checkout["before"] or checkout["after"]):
    trade = "native" if checkout["scan"] else checkout["channel"]
    if trade in ("公众号", "小程序"):
      trade = "jsapi"
    elif re.fullmatch(APP_CHANNEL, trade):
      trade = "app"
    flow = trade + "-query"
    operations = trade + "支付和" + operations
  return text[:match.start()] + operations + text[match.end():], flow


def message_terms(text):
  # Preserve the product even when its payment event is removed. Never overwrite an explicit recipient product.
  products = [name for name in ("小程序", "公众号") if name in text]
  text = re.sub(r"(?:给|向)(小程序|公众号)用户(?:发送|推送|发)订阅(?:通知|消息)", r"发送\1订阅消息", text)
  text = MESSAGE_CONTEXT.sub(lambda m: m[0] if m["operation"] else "", text)
  if len(products) == 1:
    text = re.sub(r"(?<!小程序)(?<!公众号)订阅(?:通知|消息)", products[0] + "订阅消息", text)
  return text


def delivery_scenario(message):
  for group, scenario in (("member", "cp-message"), ("mini", "miniapp-subscribe"), ("template", "mp-template")):
    if message[group]:
      return scenario
  return "mp-subscribe"


def delivery_choices(request):
  if not re.fullmatch(rf"(?:(?:给|向){RECIPIENT})?(?:发送|推送|发)"
                      r"(?:企微|企业微信|公众号|订阅|模板)?(?:消息|通知)[。！!]?", request):
    return []
  if re.search(r"企微|企业微信", request):
    # A buyer is not an internal group or application member.
    if re.search(RECIPIENT, request):
      return ["miniapp-subscribe", "mp-subscribe", "mp-template"]
    return ["cp-message", "cp-robot"]
  if "公众号" in request:
    return ["mp-subscribe", "mp-template"]
  if "订阅" in request:
    return ["miniapp-subscribe", "mp-subscribe"]
  if "模板" in request:
    return ["mp-template"]
  choices = ["miniapp-subscribe", "mp-subscribe", "mp-template"]
  if not re.search(RECIPIENT, request):
    choices.extend(("cp-message", "cp-robot"))
  return choices


def callback_scope(text, capabilities):
  """Keep the confirmed merchant operation while resolving the delivery channel."""
  receive = CALLBACK_ONLY.fullmatch(text)
  request = CALLBACK_REQUEST.fullmatch(text)
  if request and request["both"]:
    receive = request
  flow = CALLBACK_THEN.match(text)
  existing = EXISTING_CALLBACK.match(text)
  if existing and not (existing["prior"] or existing["ready"]):
    return None
  context = receive or flow or existing
  if not context:
    return None
  event = "both" if context["both"] else "refunded" if context["refund"] else "paid"
  callbacks = {"paid": ["pay-notify"], "refunded": ["pay-refund-notify"], "both": ["pay-notify", "pay-refund-notify"]}
  selected = [] if existing else callbacks[event]
  catalog = {row["id"]: row for row in capabilities}
  if not set(selected) <= catalog.keys():
    raise ValueError("所选版本缺少商户回调指南，请核对实际 JAR")
  if receive:
    matches = [catalog[name] for name in selected]
    if event == "both":
      return {"topic": "payment", "answers": {"merchant": "direct-callbacks"}, "matches": matches}
    return {"matches": matches}

  answers = ({"recipient": "existing-event", "source": event} if existing else
             {"recipient": "payment-event", "event": event})
  request = text[context.end():]
  message = re.fullmatch(DELIVERY, request)
  if message:
    delivery = delivery_scenario(message)
  elif re.fullmatch(
      r"(?:(?:发送|推送|发)(?:企微|企业微信)群机器人|(?:给|向|通过)(?:企微|企业微信)群机器人(?:发送|推送|发))"
      r"(?:消息|通知|提醒)[。！!]?", request):
    delivery = "cp-robot"
  else:
    choices = delivery_choices(request)
    if not choices:
      return None
    label = {"paid": "支付", "refunded": "退款", "both": "支付和退款"}[event]
    scope = "已有商户回调" if existing else f"接收{label}回调后"
    return {"topic": "messaging", "id": "delivery", "candidates": choices, "answers": answers,
            "question": scope + "，请确认收件产品和消息类型。"}
  if delivery not in catalog:
    raise ValueError("所选版本缺少用户消息指南，请核对实际 JAR，勿自动替换接收产品")
  selected.append(delivery)
  return {"topic": "messaging", "answers": {**answers, "delivery": delivery},
          "matches": [catalog[name] for name in selected]}


def cp_login_message_terms(text):
  """Recognize member delivery only when the intended login product is unambiguous."""
  login = "企业微信网页授权"
  if login not in text:
    return text, False
  send = (r"(?:(?:给|向)(?:当前)?(?:登录)?(?:员工|成员|用户))?(?:发送|推送|发)(?:企业微信|企微)?应用消息"
          r"|(?:给|向)(?:员工|成员)(?:发送|推送|发)通知")
  reuse = rf"(?:已有{login}|{login}已(?:接好|接入|实现))[，,]?(?:只需|只|仅)?(?:{send})"
  follow = rf"{login}(?:成功)?[，,]?(?:后|并|然后|再|和|及)[，,]?再?"
  scope = re.sub(r"(?:无需|不用|不要|不需要)(?:群发|广播|机器人)", "", text)
  if re.search(follow + r".{0,8}群机器人", scope):
    return text, {"question": "请确认先接入企业微信网页登录还是群机器人通知。",
                  "candidates": ["cp-oauth", "cp-robot"]}
  if ("应用消息" in scope and re.search(r"客户群|外部联系人|群发|广播|@all|(?:全体|所有|全部)(?:员工|成员|用户)", scope)):
    return text, {"question": "应用消息示例仅向单个企业成员发送，请先确认收件人范围。",
                  "candidates": ["cp-oauth", "cp-message"]}
  text, reused = re.subn(reuse, "企业微信应用消息", text)
  if reused or re.search(r"(?:不要|不用|无需|不需要|已有)" + login + r"|还是|或者", text):
    return text, False
  return text, bool(re.search(follow + rf"(?:{send}|(?:企业微信|企微)?应用消息)", text))


def web_login_terms(text):
  """Resolve the client before interpreting a scope shared by MP and CP."""
  def entry(match):
    return "企业微信网页授权" if match[1] in ("企业微信", "企微") else "公众号网页授权"

  text = re.sub(r"(企业微信|企微|公众号|微信内|微信浏览器内?)内?"
                r"(?:(?:h5|oauth2|网页){0,2}(?:静默授权|(?:静默|微信|授权)?登录)"
                r"|(?:h5|oauth2|网页){1,2}(?:授权|获取openid))", entry, text)
  if "snsapibase" in text:
    cp = bool(re.search(r"企业微信|企微", text))
    mp = bool(re.search(r"公众号|(?<!企业)微信(?:内|浏览器)", text))
    if cp != mp:
      text = text.replace("snsapibase", "企业微信网页授权" if cp else "公众号网页授权")
  return text


def identity_terms(text):
  """Keep an existing login distinct from a request to implement login and phone binding."""
  if not any(word in text for word in ("小程序", "wx.login", "code2session", "wxmamultiservices")):
    return text
  text = re.sub(r"小程序(?:(?:一键|静默|授权)?登录|(?:端|服务端|后端)?(?:使用|用|通过)?(?:登录码|code)?"
                r"(?:换取?|获取)(?:用户)?openid)", "小程序登录", text)
  text = re.sub(r"(?:获取|绑定|只绑|仅绑)(?:用户)?(?:电话号码|手机号(?:码)?)|手机号授权", "获取手机号", text)
  # Remove only explicit exclusions. “不强制绑定” may still require an optional binding endpoint.
  exclude = r"(?:不需要|不要|无需|不用|不)(?:再)?"
  text = re.sub(exclude + r"(?:接入|接|调用)?(?:小程序)?(?:获取手机号|getphonenumber(?:获取手机号)?)", "", text)
  if "获取手机号" in text or "getphonenumber" in text:
    # Keep the product so account_intent can still resolve an existing tenant login.
    login = r"(?:(?:微信)?小程序登录|wx\.login|code2session)"
    text = re.sub(rf"(?:已经?(?:有|接入|实现|完成)|{exclude}(?:接入|重复接入)?){login}"
                  rf"|{login}已经?(?:接好|完成|实现|接入)", "小程序", text)
    text = re.sub(r"已经?(?:有|接入|完成|实现)?登录(?:态)?", "", text)
  return text


def login_entry(text):
  """Distinguish website and native clients before matching shared login phrases."""
  website = re.search(r"(?:网站(?:应用)?|pc端?|电脑端?|web端)(?:接入|使用|用)?(?:微信)?(?:扫码|授权)?登录"
                      r"|微信扫码登录(?:网站|pc端)|snsapilogin|qrconnect", text)
  app = re.search(r"(?<![a-z])(?:app|ios|安卓|android|移动应用|原生应用)(?:端)?(?:接入|使用|用)?(?:微信)?(?:授权)?登录", text)
  if not (website or app):
    return None
  if (website and app) or re.search(r"公众号|企业微信|企微|微信内|小程序|第三方平台|snsapibase|wx\.login", text):
    return "question"
  return "website" if website else "app"


def account_intent(text):
  """An account count alone says nothing about the product or ownership of the credentials."""
  if not re.search(r"(?:多|多个|两个|两套|不同)(?:微信)?(?:小程序(?!码|二维码)|公众号(?!模板消息|订阅通知))"
                   r"|(?:多|多个|不同|各)租户|多(?:个)?账号|wxmamultiservices", text):
    return None
  if re.search(r"支付|退款|商户", text):
    return "payment"
  miniapp = any(term in text for term in ("小程序", "wx.login", "code2session", "wxmamultiservices"))
  if (miniapp == ("公众号" in text) or
      re.search(r"第三方平台|代开发|代运营|授权方|企业微信|企微|微信小店", text)):
    return "account-mode"
  return "multi-tenant" if miniapp else "multi-account"


def add_exercise_listing(actions, command):
  listing = actions.add_parser(command, help="按场景或中文需求查找接入练习")
  listing.add_argument("--project", type=Path, help="从已有项目的构建声明筛选练习")
  listing.add_argument("--classpath-file", type=Path, help="用所选模块已解析的 WxJava JAR 核对练习版本")
  listing.add_argument("--build", help="多模块项目中 doctor 返回的相对构建路径")
  selection = listing.add_mutually_exclusive_group()
  selection.add_argument("--scenario", action="append", help="指南场景 ID，可重复")
  selection.add_argument("--query", help="自然语言接入需求")


def exercise_constraints(query):
  """Match project declarations only, independently of the WeChat product search."""
  text = query.casefold()
  if re.search(r"(?:不|不要|无需|排除|非|避免)\s*(?:再|需要)?(?:使用|用|是|支持|采用)?\s*"
               r"(?:java\s*\d|jdk|maven|gradle|(?:spring[ -]*)?boot|solon|[单多]账号)", text):
    return None
  versions = re.findall(r"(?<![a-z])(?:java|jdk)[ -]*(?:1\.)?(\d+)", text)
  frameworks = re.findall(r"(?<![a-z])((?:spring[ -]*)?boot|solon)[ -]*(\d*)", text)
  values = {
    "java": {int(v) for v in versions},
    "build": set(re.findall(r"maven|gradle", text)),
    "framework": {"solon" if name == "solon" else "spring-boot" for name, _ in frameworks},
    "frameworkMajor": {int(v) for _, v in frameworks if v},
    "accounts": {"single" if mode == "单" else "multi" for mode in re.findall(r"([单多])账号", text)},
  }
  if any(len(items) > 1 for items in values.values()):
    return None
  return {key: next(iter(items)) for key, items in values.items() if items}


def exercise_sdk(module, classpath):
  """Compare only fixed SDK coordinates. Never infer a version from a JAR filename."""
  from doctor import fixed_version
  findings = {item["code"] for item in module["findings"]}
  if classpath:
    from local_sdk import LocalSdk
    from zipfile import BadZipFile
    try:
      sdk = LocalSdk(classpath.expanduser())
    except (BadZipFile, KeyError, ValueError):
      return {"source": "classpath", "version": None}, []
    required = {row["artifact"] for row in module["dependencies"]} - {"wx-java-bom"}
    if sdk.missing or sdk.duplicates or required - {row["artifact"] for row in sdk.artifacts}:
      return {"source": "classpath", "version": None}, []
    rows = sdk.artifacts
    source = "classpath"
  else:
    rows = module["dependencies"]
    source = "declared"
    if findings & {"runtime_version_mismatch", "runtime_only_dependency", "gradle_constraint_only"}:
      return {"source": source, "version": None}, []
    if not rows:
      return {"source": "not_declared", "version": None}, []
  versions = {row["version"] for row in rows}
  version = versions.pop() if len(versions) == 1 else None
  return {"source": source, "version": version if fixed_version(version) else None}, rows


def exercise_product(artifact):
  from doctor import ARTIFACT
  match = ARTIFACT.fullmatch(artifact)
  return (match[1] or match[2]) if match else None


def exercise_dependencies(rows):
  """Prefer each product's existing wrapper over the SDK it brings in transitively."""
  products = {}
  for row in rows:
    product = exercise_product(row["artifact"])
    if product:
      products.setdefault(product, set()).add(row["artifact"])
  for product, artifacts in products.items():
    if len(artifacts) > 1:
      artifacts.discard("weixin-java-" + product)
  return products


MP_MODE_QUESTION = "所选模块声明了 wx.mp.aes-key。请核对生效配置和公众号后台，本次接入明文还是加密回调？"
MP_PLAIN_NOTE = ("所选模块声明了 wx.mp.aes-key。模板在运行时密钥非空时使用加密链路，"
                 "请先核对生效的配置、账号和公众号后台模式，勿直接移除已有密钥")


def project_exercises(data, args):
  if args.classpath_file and not args.project:
    raise ValueError("--classpath-file 需要同时指定 --project")
  if args.build and not args.project:
    raise ValueError("--build 需要同时指定 --project")
  if not args.project:
    return select_exercises(data, args.scenario, args.query)

  from doctor import diagnose
  builds = {row["build"]: row for row in diagnose(args.project)["projects"]}
  pending = {"sdkVersion": data["sdkVersion"], "status": "clarify", "cases": [], "scenarios": []}
  if not args.build and len(builds) > 1:
    return {**pending, "question": "请用 --build 指定业务模块的构建文件。", "builds": sorted(builds)}
  if args.build and args.build not in builds:
    raise ValueError("请选择 doctor 返回的构建文件")
  path = args.build or next(iter(builds))
  module = builds[path]
  pending["projectBuild"] = path
  if any(f["code"] in ("unreadable_build", "unresolved_gradle_catalog") for f in module["findings"]):
    return {**pending, "question": "构建声明未能完整读取，请先用 doctor 核对项目。"}
  sdk, rows = exercise_sdk(module, args.classpath_file)
  pending["projectSdk"] = sdk
  if sdk["source"] != "not_declared":
    if not sdk["version"]:
      return {**pending, "question": "请核对模块的编译和运行时依赖，提供完整、版本唯一且无重复类的 --classpath-file。"}
    if sdk["version"] != data["sdkVersion"]:
      return {**pending, "question": "项目和练习的 WxJava 版本不同。请改用对应版本的练习，或用 plan --verify 核对实际 JAR。"}
  declared = {"build": "maven" if path.endswith("pom.xml") else "gradle"}
  java = re.fullmatch(r"(?:1\.)?(\d+)", module["java"] or "")
  if java:
    declared["java"] = int(java[1])
  frameworks = module["frameworks"]
  if len(frameworks) > 1:
    return {**pending, "question": "模块声明了多个框架，请确认目标框架后改用 --query 单独筛选。"}
  if frameworks:
    name, version = next(iter(frameworks.items()))
    declared["framework"] = name
    major = re.match(r"(\d+)(?:\.|$)", version or "")
    if major:
      declared["frameworkMajor"] = int(major[1])
  result = select_exercises(data, args.scenario, args.query, declared, path, exercise_dependencies(rows))
  # A key in a profile is a reason to check the active mode, not proof that it is enabled.
  if (module.get("mpAesKeyDeclared") and (args.query or args.scenario)
      and [row["id"] for row in result["scenarios"]] == ["mp-message"]):
    encrypted = result.get("constraints", {}).get("mpEncrypted")
    if encrypted is None and result["cases"]:
      return {**pending, "question": MP_MODE_QUESTION + "请用 --query 明确消息模式。"}
    if encrypted is False:
      result["notes"] = [MP_PLAIN_NOTE]
  return {**result, "projectSdk": sdk}


def select_exercises(data, scenarios=None, query=None, declared=None, path=None, products=None):
  """Filter either the source catalog or its offline snapshot."""
  result = {"sdkVersion": data["sdkVersion"], "cases": [], "scenarios": []}
  if path:
    result["projectBuild"] = path
  guides = {row["id"]: row for row in data["scenarios"]}
  constraints = {}
  if query is not None:
    match = search(query)
    if "question" in match:
      return {**result, **match, "status": "clarify"}
    scenarios = [row["id"] for row in match["matches"]]
    if not scenarios:
      return {**result, "status": "no_match"}
    constraints = exercise_constraints(query)
    if constraints is None:
      return {**result, "status": "clarify", "question": "请直接说明需要使用的一组技术栈和账号模式。"}
  if products and scenarios and set(scenarios) <= {"miniapp-login", "multi-tenant"}:
    wrappers = products.get("miniapp", set()) - {"weixin-java-miniapp"}
    if len(wrappers) == 1:
      declared = {**declared, "accounts": "multi" if "-multi-" in next(iter(wrappers)) else "single"}
  if query is not None and scenarios == ["mp-message"]:
    direction = match.get("answers", {}).get("direction")
    if direction in ("reply", "encrypted-reply"):
      constraints["mpEncrypted"] = direction == "encrypted-reply"
  if declared:
    if any(key in constraints and constraints[key] != value for key, value in declared.items()):
      return {**result, "status": "clarify", "declared": declared, "constraints": constraints,
              "question": "项目声明与需求不一致，请核对目标模块和技术栈。"}
    constraints.update(declared)
  if constraints:
    result["constraints"] = constraints
  selected = list(dict.fromkeys(scenarios if scenarios is not None else guides))
  unknown = set(selected) - guides.keys()
  if unknown:
    raise ValueError("未知场景 " + ", ".join(sorted(unknown)))

  candidates = [row for row in data["cases"] if set(row["scenarios"]).intersection(selected)]
  existing = {}
  for row in candidates:
    if products:
      product = exercise_product(row["artifact"])
      artifacts = products.get(product)
      if artifacts:
        if len(artifacts) > 1:
          return {**result, "cases": [], "status": "clarify",
                  "question": f"请确认 {product} 实际启用的 Starter 或插件。"}
        existing[product] = next(iter(artifacts))
        if row["artifact"] not in artifacts:
          continue
    if all(row.get(key) == value for key, value in constraints.items()):
      result["cases"].append(row)
  if existing:
    result["projectArtifacts"] = existing
  covered = {key for row in result["cases"] for key in row["scenarios"]}
  result["scenarios"] = [{**guides[key], "hasExercise": key in covered} for key in selected]
  if scenarios is None and not declared:
    result["status"] = "catalog"
  elif not result["cases"]:
    result["status"] = "no_exercise"
  else:
    result["status"] = "partial" if any(not row["hasExercise"] for row in result["scenarios"]) else "matched"
  return result


MP_NEGATION = r"(?:不需要|无需|不用|不要|不能|禁止|不允许|不再|不)(?:使用|启用|采用|用|支持|走|接受)?"
MP_MODE = r"(?:安全模式|兼容模式|明文(?:模式)?|加密(?:模式)?|加解密|解密|msgsignature|encodingaeskey)"
MP_REPLY_MODE = re.compile(rf"(?P<negative>{MP_NEGATION})?(?P<mode>{MP_MODE})")


MP_TEXT = r"(?:文本(?:消息)?|文字(?:消息)?|消息)"
MP_SENDER = r"(?:用户|粉丝|关注者)"
MP_INBOUND = rf"(?:(?:接收|收到|接到)(?:{MP_SENDER}(?:发来|发送)?的?)?|{MP_SENDER}(?:发来|发送)的?){MP_TEXT}"
MP_REPLY = r"(?:自动|被动)?回复(?:文本|文字|消息)?"
MP_STACK = r"(?:(?:java|jdk)(?:1\.)?\d{1,2}|maven|gradle|(?:springboot|boot|solon)(?:\d+(?:\.\d+)*)?)"
MP_TEXT_REQUEST = re.compile(
  rf"(?:请|帮我|我要)?(?:{MP_STACK}[，,、+]?){{0,4}}(?:项目)?(?:接入|实现)?(?:微信)?公众号(?:接入|实现)?"
  rf"(?:{MP_INBOUND}(?:[，,]?(?:并|后|时|然后)?{MP_REPLY})?|(?:消息|关键[词字])自动回复)[。！!]?")
MP_MODE_CLAUSE = re.compile(
  rf"[，,]?(?:是否需要|要不要|需不需要|需要|采用|使用|启用)?(?:{MP_NEGATION})?{MP_MODE}"
  rf"(?:(?:还是|或者?|和|、){MP_MODE})?")


def mp_reply_intent(text, result):
  directions = set()
  for match in MP_REPLY_MODE.finditer(text):
    if re.search(r"(?:是否|要不要|需不需要)(?:需要|使用|启用)?$", text[:match.start('mode')]):
      directions.update(("reply", "encrypted-reply"))
      break
    plain = match["mode"].startswith("明文")
    if match["negative"]:
      if not plain and match["mode"] not in ("加密", "加密模式", "加解密"):
        # 排除一种模式或一个参数，不能推断用户允许明文。
        directions.update(("reply", "encrypted-reply"))
      plain = not plain
    directions.add("reply" if plain else "encrypted-reply")
  if len(directions) > 1:
    return {"topic": "messaging", "id": "direction", "answers": {"recipient": "follower"},
            "question": "请核对公众号后台的消息加解密方式，本次要接入明文还是加密回调？",
            "entries": ["reply", "encrypted-reply"], "candidates": ["mp-message"]}
  if directions:
    result.update(topic="messaging", answers={"recipient": "follower", "direction": directions.pop()})
  return result


DIRECT_MERCHANT = r"(?:境内)?(?:普通直连|普通|直连)商户"
CHECKOUT_OPTIONS = (
  (DIRECT_MERCHANT + r"(?:api)?v3", {"merchant": "direct"}),
  (DIRECT_MERCHANT, {}),  # The protocol still needs confirmation.
  (r"(?:仅|只)收款", {"refund": "no", "sharing": "no"}),
  (r"(?:申请)?退款[、和及](?:查询退款|退款查询|查询)[、和及]退款(?:通知|回调)", {"refund": "full"}),
  (r"(?:不需要|不做|无需|不用|不要|不)(?:退款[和与及、]分账|分账[和与及、]退款)", {"refund": "no", "sharing": "no"}),
  (r"(?:不需要|不做|无需|不用|不要|不)(?:接入|支持)?退款", {"refund": "no"}),
  (r"(?:不需要|不做|无需|不用|不要|不)(?:接入|支持)?分账", {"sharing": "no"}),
  (r"(?:需要|支持|接入|申请)退款(?:和|及|并|、)(?:接收|处理)?退款(?:通知|回调)", {"refund": "notify"}),
  (r"(?:需要|支持|接入|申请)退款", {"refund": "yes"}),
  (r"(?:需要|支持|接入)分账", {"sharing": "yes"}),
)


# An OpenID is scoped to its application. Only bind a checkout to an explicit client.
CHECKOUT_OPENID = r"(?:静默)?(?:获取|拿到|换取?)(?:用户的?)?openid"
MP_CHECKOUT_PAGE = (
  r"(?:在?微信(?:内(?:置浏览器)?|浏览器内?)|(?:微信)?公众号内?)"
  r"(?:打开|中|里)?的?(?:h5)?(?:网页|页面)?[，,]?先?")
MP_CHECKOUT_LOGIN = (
  rf"{MP_CHECKOUT_PAGE}(?:(?:(?:通过)?网页授权|静默授权|(?:静默)?登录)(?:{CHECKOUT_OPENID})?"
  rf"|(?:授权)?{CHECKOUT_OPENID})")
MINI_CHECKOUT_LOGIN = (
  rf"(?:微信)?小程序[，,]?先?(?:(?:静默)?登录(?:{CHECKOUT_OPENID})?|(?:(?:使用|用|通过)?code)?{CHECKOUT_OPENID})")
CHECKOUT_ACTION = (r"(?:成功|完成)?[，,]?(?:后|并|再|然后)[，,]?(?:再)?(?:接入|发起|调起|实现)?"
                   r"(?:(?:微信)?(?:jsapi)?(?:下单)?支付(?:下单)?|jsapi下单)"
                   r"(?:[，,]?(?:并|和|及|、)(?:接收|处理)?(?:微信)?支付(?:成功|结果|异步)?(?:通知|回调))?")


BOUND_CHECKOUT = re.compile(
  r"(?P<binding>已有(?:微信)?(?:小程序登录|公众号网页授权|小程序openid|公众号openid|openid)"
  rf"|(?:微信)?小程序(?:已登录[，,]?)?已有openid|{MP_CHECKOUT_PAGE}已有openid)"
  r"[，,]?(?:只需要|需要|只接入|只接|接入|直接|发起|调起)?"
  r"(?P<product>小程序|公众号)?(?:微信)?(?P<jsapi>jsapi)?(?:下单支付|支付下单|下单|支付)"
  r"(?:[，,]?(?:并|和|及|、)(?:接收|处理)?(?:支付)?(?:成功|结果|异步)?(?:通知|回调))?")


def checkout_intent(text, capabilities, root):
  """Only consume complete trailing choices, never a refund lookup or notification fragment."""
  if not re.search(r"支付|jsapi|下单|查单", text):
    return None
  clauses = re.split(r"[，,；;]", text.rstrip("。！!"))
  options = []
  while len(clauses) > 1:
    choice = next((answer for pattern, answer in CHECKOUT_OPTIONS if re.fullmatch(pattern, clauses[-1])), None)
    if choice is None:
      break
    clauses.pop()
    options.append(choice)
  request = "，".join(clauses)
  checkout = re.fullmatch(
    rf"(?:请|帮我|请帮我|我要)?(?:接入|实现)?(?P<identity>{MINI_CHECKOUT_LOGIN}|{MP_CHECKOUT_LOGIN})"
    rf"{CHECKOUT_ACTION}", request)
  if not checkout and options:
    checkout = re.fullmatch(r"(?:请|帮我|请帮我|我要)?(?:给(?:现有|已有)?(?:商城|系统|项目))?(?:接入|实现)?(?P<identity>小程序|公众号)(?:jsapi)?支付", request)
  bound = BOUND_CHECKOUT.fullmatch(request)
  if bound:
    binding, product = bound["binding"], bound["product"]
    unknown_app = binding in ("已有openid", "已有微信openid")
    mismatch = product and (product == "小程序") != ("小程序" in binding)
    if (unknown_app and (product or not bound["jsapi"])) or mismatch:
      return {"question": "已有 OpenID 属于哪个应用？请核对支付 AppID 和登录应用，再选择支付入口。",
              "topics": {"payment": "核对支付入口", "login": "核对已有登录应用"}, "candidates": []}
    channel = "jsapi-bound"
  elif checkout:
    channel = "miniapp" if "小程序" in checkout["identity"] else "wechat"
  elif options and "查" in request and re.search(r"通知|回调", request):
    # Reuse the status router on the prefix after removing every trailing option.
    # Do not inherit its implicit no-refund and no-sharing defaults.
    base = search(request, root, _skip_checkout=True)
    channel = base.get("answers", {}).get("channel")
    if channel not in STATUS_FLOWS:
      return None
    # Explicit exclusions alone preserve the plain collection-only plan.
    if all(option and set(option.values()) == {"no"} for option in options):
      return base
  else:
    # Do not collapse a mixed client or an unresolved merchant clause into a login-only plan.
    if "openid" in request and re.search(rf"{CHECKOUT_OPENID}{CHECKOUT_ACTION}(?=，|$)", request):
      return {"question": "请确认 OpenID 所属应用、支付入口及商户模式，再核对下单和回调需求。",
              "topics": {"payment": "选择支付入口和商户模式", "login": "确认登录身份"}, "candidates": []}
    return None
  answers = {}
  for choice in options:
    if any(key in answers and answers[key] != value for key, value in choice.items()):
      raise ValueError("退款或分账需求冲突，请确认后重新规划")
    answers.update(choice)
  if answers.get("merchant") == "direct":
    answers["channel"] = channel
  if __package__:
    from .guide import guide
  else:
    from guide import guide
  decision = guide(ROOT, "payment", answers)
  result = {"topic": "payment", "channelHint": channel, "answers": answers}
  if decision["status"] == "question":
    choices = decision["choices"]
    for option in POST_PAYMENT_FLOWS:
      choices.pop(option, None)
    candidates = list(STATUS_FLOWS.get(channel, ("pay-jsapi", "pay-notify")))
    if checkout and not bound:
      candidates.insert(0, "miniapp-login" if channel == "miniapp" else "mp-oauth")
    return {**result, "id": decision["id"], "question": decision["question"], "choices": choices,
            "candidates": candidates}
  catalog = {item["id"]: item for item in capabilities}
  if not set(decision["scenarios"]) <= catalog.keys():
    raise ValueError("所选版本缺少登录、支付或退款流程指南，请按当前应用和实际 JAR 核对")
  return {**result, "matches": [catalog[name] for name in decision["scenarios"]]}


def search(query, root=ROOT, *, _skip_checkout=False):
  data = json.loads((root / "docs/ai/capabilities.json").read_text(encoding="utf-8"))
  original = normalized(query)
  if (re.search(r"反向代理|入站代理|回调代理", original)
      or (re.search(r"正向代理|http代理|出站代理|出口代理", original)
          and re.search(r"小程序|企业微信|微信支付|微信小店", original))):
    return {"matches": []}
  if re.search(r"查(?:询)?(?:已有|单笔)?分账|分账(?:单号?|结果|状态|进度)?(?:怎么)?查|分账(?:状态|进度)"
               r"|分账(?:回退|退回|剩余待分金额|账单)查询|profitsharingqueryv3", original):
    if re.search(r"服务商|子商户|submchid|v2|境外|跨境|全球支付|电商平台|微信小店", original):
      raise ValueError("请核对商户模式和协议。服务商查询分账需核对子商户和带 subMchId 的重载，普通商户模板不适用")
    scope = EXCLUDED_PAY_OPTIONS.sub("", original)
    scope = re.sub(r"(?:不需要|无需|不用|不要|不)(?:重新)?(?:下单|发起分账|申请分账)", "", scope)
    if re.search(r"回退|退回|剩余|待分|分账账单|比例|接收方|解冻|回调|通知|退款|发起分账|申请分账|下单"
                 r"|(?:不需要|无需|不用|不要|不)(?:查询?|分账)", scope):
      raise ValueError("请区分分账单查询与其他操作，仅查询已有普通商户 V3 分账单时使用 pay-profit-sharing-query")
    rows = [row for row in data["capabilities"] if row["id"] == "pay-profit-sharing-query"]
    if not rows:
      raise ValueError("所选版本缺少分账查询指南，请核对 profitSharingQueryV3，勿重新下单")
    return {"matches": rows}
  if not _skip_checkout:
    checkout = checkout_intent(original, data["capabilities"], root)
    if checkout:
      return checkout
  original, excluded = EXCLUDED_PAY_OPTIONS.subn("", original)
  if excluded and not original.strip("，,。；;"):
    return {"topic": "payment", "question": "本次需要接入哪些支付操作？", "candidates": []}
  original = re.sub(r"(?:不需要|无需|不用|不要)(?:支持)?多(?:租户|账号)(?:切换)?", "", original)
  callback_request = re.sub(r"(?:不能|不允许|不得|禁止)不(?=加密|使用明文)", "", original)
  # Match only inbound text. Keep the original mode qualifiers for encryption and clarification.
  if "公众号" in callback_request and MP_TEXT_REQUEST.fullmatch(MP_MODE_CLAUSE.sub("", callback_request)):
    rows = [item for item in data["capabilities"] if item["id"] == "mp-message"]
    if not rows:
      raise ValueError("所选版本缺少公众号消息接收指南，请核对实际 JAR")
    return mp_reply_intent(callback_request, {"matches": rows})
  original = re.sub(rf"公众号(?:消息)?(?:{MP_NEGATION})?{MP_MODE}(?:(?:还是|或者?|和|、){MP_MODE})?"
                    r"(?=回调|自动回复|消息接收|消息回调|关注)", "公众号", callback_request)
  original = original.replace("公众号消息回调", "公众号回调")
  entry = login_entry(original)
  if entry and re.search(r"支付|下单|退款", original):
    return {"question": "需要先接入登录还是支付？请分开核对应用身份和支付渠道。",
            "topics": {"login": "登录", "payment": "支付"}, "candidates": []}
  if entry == "question":
    return {"topic": "login", "question": "涉及多个登录入口，请先确认本次要接入的客户端。", "candidates": []}
  if entry == "app":
    return {"topic": "login", "answers": {"entry": "app"}, "matches": []}
  if entry == "website":
    website = [row for row in data["capabilities"] if row["id"] == "website-login"]
    if not website:
      raise ValueError("所选版本缺少网站扫码登录指南，请核对 buildQrConnectUrl，勿改用公众号网页授权")
    return {"matches": website}
  if "公众号" in original and ("一次性订阅" in original or "sendonce" in original):
    return {"question": "请核对公众号授权流程。需要返回布尔值的 sendOnce，还是返回消息 ID 的订阅通知 send？仅后者适用 mp-subscribe。",
            "candidates": ["mp-subscribe"]}
  if re.search(r"小程序(?:用)?手机号(?:码)?(?:一键)?登录", original):
    question = "是否已有可信的小程序登录态，只需绑定手机号？手机号授权码不能替代 wx.login 的 code。"
    account = account_intent(original)
    if account in (None, "multi-tenant") and not re.search(
        r"第三方平台|代开发|授权方|代运营|公众号|企微|企业微信|支付|退款|订阅|还是|或者", original):
      multi = account == "multi-tenant"
      entry = "multi-tenant-phone" if multi else "miniapp-phone"
      return {"topic": "login", "id": "entry", "answers": {}, "question": question,
              "entries": [entry + "-only", entry],
              "candidates": ["multi-tenant" if multi else "miniapp-login", "miniapp-phone"]}
    return {"question": question, "candidates": ["miniapp-login", "miniapp-phone"]}
  if re.fullmatch(r"(?:请|帮我|我要)?(?:主动)?(?:(?:给|向)公众号(?:粉丝|用户|关注者)(?:主动)?(?:发送|推送|发)"
                  r"|公众号(?:给|向)(?:粉丝|用户|关注者)(?:主动)?(?:发送|推送|发)|公众号(?:主动)?(?:发送|推送))"
                  r"(?:消息|通知)[。！!]?", original):
    return {"topic": "messaging", "id": "direction", "answers": {"recipient": "follower"},
            "question": "公众号主动通知使用模板消息，还是用户已订阅的通知？",
            "entries": ["push", "subscribe"], "candidates": ["mp-template", "mp-subscribe"]}
  original, web_conflict = web_payment_terms(original)
  original = identity_terms(web_login_terms(message_terms(original)))
  original, cp_flow = cp_login_message_terms(original)
  if isinstance(cp_flow, dict):
    return cp_flow
  original = re.sub(r"(公众号网页授权(?:后|并))(?=支付)", r"\1jsapi", original)
  if root != ROOT and "snsapibase" in original:
    # Older catalogs treated the shared scope as a unique MP alias.
    return search("snsapi_base")
  if (("公众号" in original and "snsapiuserinfo" in original) or
      ("公众号网页授权" in original and re.search(r"头像|昵称|用户资料|用户信息", original))):
    return {"question": "只需要登录身份，还是还需用户资料？公众号示例使用 snsapi_base，仅获取身份。"
                        "需要资料时另行核对 snsapi_userinfo 授权和 getUserInfo 调用。",
            "candidates": ["mp-oauth"]}
  if root != ROOT and re.search(r"公众号订阅(?:消息|通知)|wxmpsubscribemessage|getsubscribemsgservice|bizsend", original):
    if not any(row["id"] == "mp-subscribe" for row in data["capabilities"]):
      raise ValueError("所选版本缺少公众号订阅通知指南，请核对实际 JAR，勿改用小程序接口")
  # Keep an existing, timed-out or excluded application out of submission and alias matching.
  refund_request = PRIOR_REFUND.sub("已有退款", original)
  text, status_channel = payment_status_terms(refund_request)
  operations = STATUS_FLOWS.get(status_channel, ())
  text = PAY_NOTICE.sub(lambda m: "退款回调" if m["refund"] else "支付回调", text)
  text = NOTICE_FOLLOWUP.sub("支付回调", text)
  text = re.sub(WECHAT_PAY + r"[，,：:]?[只仅]?(?:接收|处理|监听|收到)(?=支付回调)", "", text)
  if "已有退款" in text:
    # Expand omitted objects before checking whether a supplied lookup identifier is valid.
    text = re.sub(READ + r"(?:单|进度|状态|结果|到账情况|(?=[。！!？?]?$))", "查询退款", text)
    text = re.sub(r"(?:接收|监听|处理|只接入?)(?:异步)?(通知|回调)", r"退款\1", text)
  text, wrong_refund_id = REFUND_WRONG_ID.subn("查询退款", text)
  text = REFUND_BY_NUMBER.sub("查询退款", text)
  if "退款" in text:
    text = re.sub(rf"{FOLLOWUP}(?:接收|处理|监听)?(?=(?:{READ}|申请|发起|提交)?(?:单笔|部分)?退款)", "", text)
    text = refund_terms(text)
  text = ORDER_FOLLOWUP.sub("支付查单", ORDER_QUERY.sub("支付查单", text))
  text = re.sub(r"同步(?:企业微信|企微)(?:的)?(?=通讯录|部门|组织架构)", "同步", text)
  matches = []
  for item in data["capabilities"]:
    for term in [item["id"], item["title"], *item["aliases"]]:
      word = normalized(term)
      if word in text:
        matches.append((word, item["id"]))
  if (any(term in original for term in ("服务商", "子商户", "v2", "境外", "跨境", "全球支付")) and
      ("支付" in text or "微信收款" in text or "退款" in text or any(key.startswith("pay-") for _, key in matches))):
    return {"topic": "payment", "question": "请确认境内外交易、商户模式和支付协议，避免误用境内普通商户 V3 示例。",
            "candidates": []}
  client_callback = re.search(rf"{PAY_CONTEXT}的?(?:前端|客户端)(?:的)?(?:支付)?(?:成功|结果)?回调", original)
  if client_callback or re.search(r"(?:前端|客户端)(?:的)?(?:微信)?支付回调", text):
    return {"question": "要处理客户端支付结果，还是接收微信发给商户服务端的支付通知？客户端回调不能作为入账依据。",
            "candidates": ["pay-notify"]}
  submission = REFUND_SUBMISSION.fullmatch(original)
  if submission:
    if submission["next"] or submission["reverse"]:
      merchant, operations = "direct-refund-full", REFUND_OPERATIONS
    elif submission["lookup"]:
      merchant, operations = "direct-refund-query", REFUND_OPERATIONS[:2]
    else:
      merchant, operations = "direct-refund-notify", ("pay-refund", "pay-refund-notify")
    catalog = {row["id"]: row for row in data["capabilities"]}
    if not set(operations) <= catalog.keys():
      raise ValueError("所选版本缺少所需退款指南，请核对实际 JAR 和通知处理能力")
    if re.search(r"或|还是", original):
      return {"question": "需要申请退款、查询进度还是接收通知？", "candidates": list(operations)}
    return {"topic": "payment", "answers": {"merchant": merchant}, "matches": [catalog[key] for key in operations]}
  followup = REFUND_FOLLOWUP.fullmatch(refund_request)
  if followup:
    catalog = {row["id"]: row for row in data["capabilities"]}
    if not set(REFUND_OPERATIONS[1:]) <= catalog.keys():
      raise ValueError("所选版本缺少退款查询或通知指南，请核对实际 JAR，勿改用申请退款示例")
    if (followup["join"] or followup["reverse"]) in ("或", "或者", "还是"):
      return {"question": "要查询已有退款单，还是接收退款结果通知？", "candidates": list(REFUND_OPERATIONS[1:])}
    return {"topic": "payment", "answers": {"merchant": "direct-refund-followup"},
            "matches": [catalog[key] for key in REFUND_OPERATIONS[1:]]}
  scope = callback_scope(original, data["capabilities"])
  if scope:
    return scope
  # A partial keyword match here would silently drop one of the merchant endpoints.
  if DUAL_CALLBACK.search(original):
    return {"question": "是否同时接收商户服务端支付和退款通知？两种通知都需验签。请区分客户端回调和其他操作。",
            "topics": {"payment": "同时接收两种商户通知", "pay-notify": "仅支付通知",
                       "pay-refund-notify": "仅退款通知"}, "candidates": ["pay-notify", "pay-refund-notify"]}
  if "支付回调" in text:
    if status_channel and status_channel != "existing":
      if re.search(SKIP_CREATE + CHECKOUT, text):
        return {"topic": "payment", "question": "要新增下单，还是复用原下单系统，只接查单和支付通知？",
                "candidates": list(operations)}
      if not any(row["id"] == operations[0] for row in data["capabilities"]):
        raise ValueError(f"所选版本缺少 {operations[0]} 下单指南，请核对实际 JAR 和支付渠道")
    if not any(row["id"] == "pay-notify" for row in data["capabilities"]):
      raise ValueError("所选版本缺少支付通知指南，请核对实际 JAR，勿改用下单示例")
    if re.search(r"下单[并和及与、]|[并和及与、](?:统一|微信)?下单", text):
      return {"topic": "payment", "question": "下单和支付通知使用哪种商户模式与支付协议？", "candidates": []}
  if re.fullmatch(rf"{PAY_EVENT}(?:之?后|时)[，,]?(?:再)?{CP_DELIVERY}[。！!]?", original):
    member = [row for row in data["capabilities"] if row["id"] == "cp-message"]
    if not member:
      raise ValueError("所选版本缺少企业微信应用消息指南，请核对实际 JAR")
    return {"matches": member}
  if re.fullmatch(rf"(?:处理|接收|收到)?{PAY_EVENT}(?:回调|通知)?(?:之?后|时)[，,]?(?:再)?"
                  r"(?:发送|推送|发)(?:企微|企业微信)(?:通知|消息)[。！!]?", original):
    return {"question": "企业微信通知发给单个应用成员，还是发到已配置机器人的群？",
            "candidates": ["cp-message", "cp-robot"]}
  notice = USER_NOTICE.search(original)
  if notice or ("支付回调" in text and (re.search(rf"通知给?{RECIPIENT}", original)
                                     or re.search(rf"{SEND_TO}支付回调", text))):
    refund = notice is not None and "退款" in notice[0]
    kind = "退款" if refund else "支付"
    return {"question": f"要接收商户服务端{kind}通知，还是向用户发送小程序订阅消息、公众号订阅通知或模板消息？",
            "candidates": ["pay-refund-notify" if refund else "pay-notify", "miniapp-subscribe", "mp-subscribe", "mp-template"]}
  if root != ROOT and ("退款" in text or "refund" in text or "支付查单" in text
                       or "queryorderv3" in text or "payorderquery" in text):
    current = search(query)
    requested = set(current.get("candidates", [row["id"] for row in current.get("matches", [])]))
    if "pay-order-query" in requested and not any(row["id"] == "pay-order-query" for row in data["capabilities"]):
      raise ValueError("所选版本缺少支付查单指南，请核对实际 JAR，勿改用下单示例")
    followups = requested.intersection(REFUND_OPERATIONS[1:])
    if followups - {row["id"] for row in data["capabilities"]}:
      raise ValueError("所选版本缺少对应退款查询或通知指南。请核对实际 JAR，勿改用申请退款示例")
    if followups:
      if "question" in current:
        return current
      # The selected version may have older aliases. Return only its own guide rows.
      return {"matches": [row for row in data["capabilities"] if row["id"] in requested]}
  keys = {key for word, key in matches if not any(word != longer and word in longer for longer, _ in matches)}
  if cp_flow:
    if not {"cp-oauth", "cp-message"} <= {item["id"] for item in data["capabilities"]}:
      raise ValueError("所选版本缺少企业微信网页授权或应用消息指南，请核对实际 JAR")
    keys.update(("cp-oauth", "cp-message"))
  if "open-authorize" in keys and re.search(r"事件|推送|取消授权|撤权|verifyticket|updateauthorized|unauthorized", original):
    raise ValueError("请按开放平台事件流程验签和处理推送，浏览器授权回调模板不接收平台事件，避免重复换码")
  if ("pay-transfer" in keys and re.search(r"旧版|批量|企业付款|佣金|授权|免确认|无需确认|撤销|回调|afterauthorization|withauthorization", original)):
    raise ValueError("请核对转账产品、场景与收款授权方式，活动奖励逐笔确认模板不适用")
  if ("store-product" in keys
      and (re.search(r"上架|下架|发布|提交审核|删除|新建|创建|新增|添加|修改|更新|改价|调价|库存|列表|批量|回调|订单", original)
           or ("小店" not in original and re.search(r"公众号|小程序|企业微信", original)))):
    keys.discard("store-product")
  if "小店" in original and re.search(r"列表|批量|回调|推送|通知|取消|删除|发货|售后|电子面单|修改|改价|导出", original):
    keys.discard("store-order")
  if "store-delivery" in keys and re.search(r"电子面单|无需物流|同城配送|虚拟|自提|取消|修改|回调|通知|查询|提醒|催发货", original):
    keys.discard("store-delivery")
  if "store-after-sale" in keys and re.search(r"同意|拒绝|审核|入库|取消|列表|批量|回调|推送|通知|申请售后", original):
    keys.discard("store-after-sale")
  if re.search(r"企业微信|企微|微信小店|资金账单|资金流水|分账账单|电商平台", original):
    keys.discard("pay-bill")
  if re.search(r"markdown|图文|图片|文件|卡片|回调|接收消息|智能机器人|长连接|@所有人|@all", original):
    keys.discard("cp-robot")
  if (re.search(r"客户群|客户朋友圈|客户继承|在职继承|离职继承|群发|(?:客户|外部联系人)(?:的)?(?:标签|详情|备注|画像|转接|分配|统计)", original)
      or re.search(r"(?:删除|移除|添加).{0,8}(?:客户|外部联系人)|(?:客户|外部联系人)(?:删除|移除|添加)", original)
      or ("回调" in original and re.search(r"客户联系|外部联系人|企微客户|企业微信客户", original))
      or (not re.search(r"企业微信|企微", original) and re.search(r"公众号|小程序|微信小店", original))):
    keys.discard("cp-customers")
  if (("部门" not in original and re.search(r"成员|员工|用户|联系人", original))
      or re.search(r"部门(?:下的?|的)?(?:成员|员工|用户)|(?:成员|员工)列表", original)
      or (not re.search(r"企业微信|企微", original) and re.search(r"公众号|小程序|微信小店|手机通讯录", original))
      or re.search(r"(?:删除|创建|新建|解散|移除).{0,6}部门", original)):
    keys.discard("cp-directory")
  if re.search(r"第三方平台|代小程序|授权小程序|授权方小程序", original):
    if re.search(r"小程序码|小程序二维码|无限码|小程序.{0,8}生成(?:二维)?码|createwxacodeunlimitbytes", original):
      if not any(row["id"] == "open-miniapp" for row in data["capabilities"]):
        raise ValueError("所选版本缺少代小程序生成码指南，勿回退到自有小程序")
      keys.discard("miniapp-code")
      keys.add("open-miniapp")
    else:
      keys.discard("open-miniapp")
  if re.search(r"代公众号|授权公众号|第三方平台.{0,12}公众号", original):
    if re.search(r"客服消息|模板消息|订阅通知|用户标签", original):
      raise ValueError("代公众号调用需要按授权方选择服务，不能使用自有公众号模板。请核对授权范围和具体接口")
    if re.search(r"发布|删除|创建|清空|修改|更新|设置|menucreate|menudelete", original):
      keys.discard("open-mp")
    elif (re.search(r"查询|读取|查看|获取|预览|menuget", original)
          and re.search(r"菜单|menuget", original)):
      if not any(row["id"] == "open-mp" for row in data["capabilities"]):
        raise ValueError("所选版本缺少代公众号读取菜单指南，请核对授权方服务，勿改用自有公众号示例")
      keys.add("open-mp")
    elif "菜单" not in original:
      # Older catalogs matched unrelated calls via 代公众号调用 or 代公众号管理.
      keys.discard("open-mp")
  if (re.search(r"第三方平台|代公众号|授权公众号|个性化菜单|条件菜单|menudelete|(?:删除|清空|移除).{0,8}菜单|菜单(?:删除|清空)", original)
      or ("公众号" not in original and re.search(r"企业微信|企微|微信小店|小程序", original))):
    keys.discard("mp-menu")
  if "小程序" not in original and re.search(r"公众号|企业微信|微信小店", original):
    keys.difference_update({"miniapp-content", "miniapp-logistics"})
  if re.search(r"图片|音频|视频", original) and not re.search(r"文本|文字|msgseccheck", original):
    keys.discard("miniapp-content")
  if (re.search(r"企业微信|企微|微信小店|小程序|第三方平台", original)
      or re.search(r"(?:删除|移除|取消|清空|查询|查看|创建|新建|获取|修改|重命名|解绑).{0,10}标签|标签(?:列表|删除|查询)|untagging", original)):
    keys.discard("mp-tags")
  if web_conflict and keys.intersection({"pay-jsapi", "pay-h5"}):
    return {"topic": "payment", "question": "请先确认付款人实际打开页面的客户端和支付渠道。",
            "candidates": ["pay-jsapi", "pay-h5"]}
  refunds = [key for key in REFUND_OPERATIONS if key in keys]
  if "退款" in text and ("微信小店" in text or "小店售后" in text):
    return {"question": "要核对微信小店售后单，还是处理微信支付商户退款单？小店售后查询不能接收支付通知。",
            "candidates": ["store-after-sale", *(refunds or REFUND_OPERATIONS)]}
  if wrong_refund_id and keys == {"pay-refund-query"}:
    return {"question": "能从已授权的本地退款记录取得商户退款单号 out_refund_no 吗？支付订单号、交易号和 refund_id 不能直接代入。",
            "candidates": ["pay-refund-query"]}
  account = account_intent(original)
  if account == "account-mode":
    return {"topic": account, "question": "谁持有应用凭据？",
            "candidates": ["multi-account", "multi-tenant", "open-authorize"]}
  if account:
    # Older catalogs used unqualified aliases for both products.
    keys.difference_update({"multi-account", "multi-tenant"})
  if account == "payment":
    if not any(key.startswith("pay-") for key in keys):
      return {"topic": account, "question": "支付或退款使用哪种商户模式和协议？", "candidates": []}
  elif account:
    if not any(row["id"] == account for row in data["capabilities"]):
      raise ValueError("所选版本缺少对应多账号指南，请核实产品和装配方式，勿套用单账号示例")
    if account == "multi-tenant":
      keys.discard("miniapp-login")
    keys.add(account)
  for group in data["clarifications"]:
    for term in group["aliases"]:
      word = normalized(term)
      if account and word in ("多租户", "多账号", "多账号切换"):
        continue
      if refunds and word in ("微信支付", "退款"):
        continue
      if keys.intersection({"pay-order-query", "pay-bill", "pay-transfer"}) and word == "微信支付":
        continue
      if word in text and not any(word in other and other != word for other, _ in matches):
        if word == "退款" and "已有退款" in refund_request:
          return {"question": "需要按原商户退款单号查询进度，还是接收退款结果通知？",
                  "candidates": list(REFUND_OPERATIONS[1:])}
        if word in ("订阅消息", "订阅通知") and keys:
          return {"question": "涉及多个场景，请确认订阅产品和要先处理的操作。",
                  "candidates": sorted(keys.union(group["candidates"]))}
        result = {"question": group["question"], "candidates": group["candidates"]}
        if word in ("微信登录", "微信扫码登录", "扫码登录"):
          result["topic"] = "login"
        return result
  if account == "multi-tenant" and not re.search(r"登录|wx\.login|code2session|还是|或者", text):
    if keys == {"multi-tenant", "miniapp-phone"}:
      return {"matches": [row for row in data["capabilities"] if row["id"] == "miniapp-phone"],
              "topic": "login", "answers": {"entry": "multi-tenant-phone-only"}}
    if root != ROOT and search(query).get("answers", {}).get("entry") == "multi-tenant-phone-only":
      raise ValueError("所选版本未匹配多租户手机号指南，请核对实际 JAR，勿重复接入登录")
  result = {"matches": [item for item in data["capabilities"] if item["id"] in keys]}
  if keys == {"mp-message"}:
    return mp_reply_intent(callback_request, result)
  if cp_flow and keys == {"cp-oauth", "cp-message"}:
    result["matches"].sort(key=lambda row: row["id"] == "cp-message")
    result.update(topic="login", answers={"entry": "enterprise-message"})
  if "open-authorize" in keys and re.search(r"(?:第三方平台|代运营)授权(?:成功)?(?:后|并|再|然后)", original):
    for product, operations in (("mp", {"open-mp"}), ("miniapp", {"open-miniapp"}), ("both", {"open-mp", "open-miniapp"})):
      if keys == {"open-authorize"} | operations:
        result.update(topic="authorization", answers={"subject": "platform", "product": product})
  if (status_channel and not re.search(r"或|还是|退款|分账", original)
      and not re.search(CHECKOUT, re.sub(SKIP_CREATE + CHECKOUT, "", text))):
    if keys == set(operations):
      result["matches"].sort(key=lambda row: operations.index(row["id"]))
      result.update(topic="payment", answers={"merchant": "direct", "channel": status_channel,
                                              "refund": "no", "sharing": "no"})
  if (re.search(r"(?:小程序登录|wx\.login|code2session)(?:成功|完成)?[，,]?(?:后|并|和|及|再|同时|、|\+)", text)
      and not re.search(r"还是|或|二选一", text)):
    if keys in ({"miniapp-login", "miniapp-phone"}, {"multi-tenant", "miniapp-phone"}):
      result["matches"].sort(key=lambda row: row["id"] == "miniapp-phone")
      entry = "multi-tenant-phone" if "multi-tenant" in keys else "miniapp-phone"
      result.update(topic="login", answers={"entry": entry})
    elif root != ROOT and search(query).get("topic") == "login":
      raise ValueError("所选版本未匹配完整的小程序登录和手机号指南，请分别核对两个场景和实际 JAR")
  return result


def content(directory):
  files = {}
  for file in sorted(directory.rglob("*")):
    if file.is_symlink():
      raise ValueError(f"不处理符号链接 {file}")
    if file.is_file() and file != directory / RECEIPT:
      files[file.relative_to(directory).as_posix()] = file.read_text(encoding="utf-8")
  return files


def fingerprints(files):
  return {name: hashlib.sha256(text.encode("utf-8")).hexdigest() for name, text in files.items()}


def manage(action, dest, root=ROOT):
  sources = sorted((root / "skills").glob("wxjava*/SKILL.md"))
  if not sources:
    raise ValueError("找不到 WxJava Skills")
  changes = {}
  for source in sources:
    name = source.parent.name
    target = dest / name
    if source.parent.is_symlink() or target.is_symlink() or target.resolve() == source.parent.resolve():
      raise ValueError(f"不能使用源目录或链接 {target}")
    desired = content(source.parent)
    if target.exists():
      if not target.is_dir():
        raise ValueError(f"目标不是目录 {target}")
      receipt = target / RECEIPT
      current = content(target)
      if not receipt.is_file() or json.loads(receipt.read_text(encoding="utf-8")) != fingerprints(current):
        raise ValueError(f"保留未托管或手动修改的目录 {target}，请先移至其他位置")
      if action != "uninstall" and current == desired:
        continue
      if action == "install":
        raise ValueError(f"{name} 已安装，请使用 update")
    elif action == "uninstall":
      continue
    changes[name] = desired

  if not changes:
    return []
  dest.mkdir(parents=True, exist_ok=True)
  with tempfile.TemporaryDirectory(dir=dest) as tmp:
    stage = Path(tmp)
    for name, files in changes.items():
      if action != "uninstall":
        folder = stage / name
        for relative, text in files.items():
          path = folder / relative
          path.parent.mkdir(parents=True, exist_ok=True)
          path.write_text(text, encoding="utf-8")
        (folder / RECEIPT).write_text(json.dumps(fingerprints(files), ensure_ascii=False), encoding="utf-8")
    replaced = []
    try:
      for name in changes:
        target = dest / name
        backup = stage / ("old-" + name)
        if target.exists():
          target.rename(backup)
        replaced.append((target, backup))
        if action != "uninstall":
          (stage / name).rename(target)
    except OSError:
      for target, backup in reversed(replaced):
        if target.exists():
          shutil.rmtree(target)
        if backup.exists():
          backup.rename(target)
      raise
  return list(changes)


ERROR_GUIDES = {
  "40001": ("miniapp mp channel", "access-token", "核对令牌所属账号和 AppSecret 的配置来源，检查刷新记录"),
  "40013": ("miniapp mp channel", "multi-account", "检查 AppID 的大小写、空白字符和账号绑定关系"),
  "40014": ("mp cp", "access-token", "检查令牌是否有效，确认缓存按账号隔离"),
  "40029": ("mp cp", "callback", "核对 OAuth 授权应用和回调，重新授权获得新 code"),
  "40163": ("mp", "callback", "授权码已使用，排查重复回调和重复兑换，重新发起授权"),
  "42001": ("miniapp mp cp channel", "access-token", "令牌已过期，检查刷新时机、多节点共享存储和并发刷新"),
  "45009": ("miniapp mp cp channel", "README", "检查接口频率和配额，暂停密集重试并按实际限额削峰"),
  "48001": ("miniapp mp channel", "README", "核对账号具备的接口权限和授权范围"),
}
PRODUCT_ERRORS = {
  ("miniapp", "40029"): ("miniapp-login", "检查登录 code 是否来自当前小程序，避免混用手机号授权码并重新登录"),
  ("cp", "40001"): ("multi-account", "检查企业应用使用的 secret 来源，核对应用类型"),
  ("cp", "40013"): ("multi-account", "检查 CorpID 与当前企业是否一致"),
}


def troubleshoot(product, code):
  """Route a bare error code without collecting or returning raw API logs."""
  if product not in ("miniapp", "mp", "cp", "channel") or not re.fullmatch("[0-9]{5}", code):
    raise ValueError("请指定 miniapp、mp、cp 或 channel，仅传五位错误码，不要提供日志")
  products, page, action = ERROR_GUIDES.get(code, ("", "", ""))
  if (product, code) in PRODUCT_ERRORS:
    page, action = PRODUCT_ERRORS[product, code]
  elif product not in products.split():
    return {"status": "unknown", "guide": "docs/ai/troubleshooting/README.md",
            "action": "请按产品和接口核对错误定义，保留脱敏错误码和调用阶段"}
  return {"status": "matched", "product": product, "code": code, "action": action,
          "guide": "docs/ai/troubleshooting/" + page + ".md"}


async def check_mcp_connection(server, topic="小程序登录"):
  """Exercise the generated stdio command with a local guide lookup."""
  import asyncio
  from mcp import ClientSession, StdioServerParameters
  from mcp.client.stdio import stdio_client

  async def query():
    async with stdio_client(StdioServerParameters(**server)) as streams:
      async with ClientSession(*streams) as session:
        await session.initialize()
        return await session.call_tool("search_capability", {"query": topic})

  try:
    result = await asyncio.wait_for(query(), timeout=20)
  except asyncio.TimeoutError as error:
    raise ValueError("MCP 自检超时，请检查本地服务启动和 stdio 通信") from error
  except Exception as error:
    # Transport failures may be wrapped in an exception group by the MCP SDK.
    raise ValueError("MCP 自检连接失败，请核对虚拟环境依赖和服务启动日志") from error
  if result.isError or not result.content:
    raise ValueError("MCP 自检调用 search_capability 失败，请检查服务和文档包版本")
  data = json.loads(result.content[0].text)
  if data.get("question"):
    raise ValueError("MCP 已连接，需求待确认：" + data["question"])
  scenarios = [match["id"] for match in data.get("matches", [])]
  if topic == "小程序登录" and scenarios[:1] != ["miniapp-login"]:
    raise ValueError("MCP 自检未找到 miniapp-login，请核对场景目录")
  if not scenarios:
    raise ValueError("MCP 已连接，未匹配业务场景，请补充微信产品和操作名称")
  print("MCP 自检通过：search_capability → " + ", ".join(scenarios), file=sys.stderr)


def mcp_config(output_format, project, check=False, topic="小程序登录"):
  """Validate the local server and print a client snippet without changing client files."""
  if sys.version_info < (3, 10):
    raise ValueError("MCP 需要 Python 3.10+，请使用安装 MCP 依赖的虚拟环境")
  try:
    from wxjava_mcp import create_server
  except ImportError as error:
    raise ValueError("请用当前解释器安装 scripts/ai-docs/mcp-requirements.txt 中的依赖") from error
  args = ["-B", str(Path(__file__).with_name("wxjava_mcp.py").resolve(strict=True))]
  if project:
    project = project.expanduser().resolve(strict=True)
    if not project.is_dir():
      raise ValueError("--project 应指向业务项目目录")
    args.extend(["--project", str(project)])
  create_server(project)
  # Keep the virtual environment's interpreter path even when it is a symlink.
  server = {"command": sys.executable, "args": args}
  if check:
    import asyncio
    asyncio.run(check_mcp_connection(server, topic))
  if output_format == "codex":
    print("[mcp_servers.wxjava]")
    for key, value in server.items():
      print(f"{key} = {json.dumps(value, ensure_ascii=False)}")
  else:
    print(json.dumps({"mcpServers": {"wxjava": server}}, ensure_ascii=False, indent=2))


def main():
  parser = argparse.ArgumentParser()
  actions = parser.add_subparsers(required=True, dest="action")
  upgrade = actions.add_parser("upgrade", help="比较旧版和当前服务声明并生成迁移建议")
  upgrade.add_argument("service")
  upgrade.add_argument("--compare", required=True, type=Path)
  upgrade.add_argument("--method", default="")
  errors = actions.add_parser("troubleshoot", help="按产品和错误码排查问题")
  errors.add_argument("product")
  errors.add_argument("code")
  config = actions.add_parser("mcp-config", help="检查本地 MCP 服务并输出客户端配置")
  config.add_argument("--format", choices=("json", "codex"), default="json")
  config.add_argument("--check", nargs="?", const="小程序登录", metavar="需求",
                      help="通过 stdio 查询指定业务场景，省略需求时检查小程序登录")
  config.add_argument("--project", type=Path, help="可选，启用指定业务目录的只读诊断")
  planner = actions.add_parser("plan")
  planner.add_argument("topic")
  planner.add_argument("--answers", default="{}")
  planner.add_argument("--project", type=Path)
  planner.add_argument("--build", default="")
  planner.add_argument("--include-build", action="append", help="附加分析诊断结果中的业务模块，可重复指定")
  planner.add_argument("--classpath-file", type=Path)
  planner.add_argument("--sdk-version", help="从本地选择同版指南，支持 X.Y.Z、X.Y.Z.B 或 auto")
  planner.add_argument("--cache", type=Path, default=Path.home() / ".cache/wxjava-mcp")
  planner.add_argument("--verify", action="store_true")
  planner.add_argument("--review", action="store_true", help="检查接入线索、业务约束和已有测试记录")
  planner.add_argument("--reports-after-ms", type=int,
                       help="配合 --review，仅采信晚于指定 Unix 毫秒时间戳的测试报告")
  planner.add_argument("--save-snapshot", type=Path, help="将本次完整 review 的验收指标保存到新文件")
  planner.add_argument("--baseline", type=Path, help="与之前保存的同范围 review 快照比较")
  planner.add_argument("--fail-on-gaps", action="store_true", help="完整 review 未通过离线验收时返回 1")
  planner.add_argument("--fail-on-regression", action="store_true", help="配合 --baseline 在指标退步时返回 1")
  planner.add_argument("--patch-profile", help="为补丁中的 Spring MVC 组件指定 Profile 条件")
  planner.add_argument("--missing-only", action="store_true", help="配合 --patch 跳过已发现 SDK 调用的场景")
  planner.add_argument("--patch", action="store_true", help="仅输出新增 Java 源码与测试的 Git 补丁")
  planner.add_argument("--handoff", action="store_true", help="以 Markdown 输出配置清单、验收和上线注意事项")
  planner.add_argument("--env-checklist", action="store_true", help="配合 --handoff 列出指南示例的环境变量名和配置键")
  planner.add_argument("--compare-qualifiers", action="store_true",
                       help="配合 --review 比对注入点与接口实现、候选工厂的限定注解和名称，按优先级列出 injectionChecks，不输出原值")
  planner.add_argument("--injection-summary", action="store_true",
                       help="配合 --review 和 --compare-qualifiers 仅汇总跨场景注入核对项、候选位置和扫描范围")
  planner.add_argument("--injection-detail", metavar="DETAIL_REF",
                       help="保留 --review 和 --compare-qualifiers，用摘要中的 detailRef 回查单个注入点")
  check = actions.add_parser("preflight")
  check.add_argument("scenarios", nargs="+", help="单个指南场景 ID，使用 --template 时可指定多个场景")
  check.add_argument("--classpath-file", type=Path, required=True)
  check.add_argument("--template", choices=("main", "all"), default="", help="编译业务模板，all 包含测试")
  actions.add_parser("doctor").add_argument("project", type=Path)
  actions.add_parser("search").add_argument("query")
  add_exercise_listing(actions, "exercises")
  bean_args = actions.add_parser("bean", help="查询 Bean 或配置类的字段和实际编译出的 getter/setter")
  bean_args.add_argument("name", help="简单类名、全限定名或外部类.内部类")
  bean_args.add_argument("--accessor", default="", help="按 getter/setter 的精确名称筛选")
  bean_args.add_argument("--sdk-version", help="选择指定版本的本地索引")
  bean_args.add_argument("--cache", type=Path, default=Path.home() / ".cache/wxjava-mcp")
  template_args = actions.add_parser("template", help="查看 Java 模板，或导出到新目录")
  template_args.add_argument("scenarios", nargs="*", help="一个或多个模板场景 ID")
  template_args.add_argument("--part", default="all", help="all、controller、service、test 或 config")
  template_args.add_argument("--dest", type=Path, help="仅导出完整模板，目标目录必须不存在")
  template_args.add_argument("--maven-sdk", help="附带独立 MockMvc 测试 POM，传 WxJava 版本或 auto")
  template_args.add_argument("--classpath-file", type=Path, help="从已解析的 JAR 确认 WxJava 版本、测试框架或小程序账号模式")
  for action in (check, template_args):
    action.add_argument("--java-package", help="模板业务类与测试的 Java 包名，默认 example.wxjava")
    action.add_argument("--mp-encrypted", action="store_true", help="mp-message 强制加密并导出 AES 密钥占位符")
    action.add_argument("--miniapp-mode", choices=("single", "multi"),
                        help="miniapp-phone 模板的账号模式，默认按小程序 Starter 判断，无依据时使用单账号")
    action.add_argument("--test-framework", choices=("auto", "testng", "junit5"),
                        help="默认 testng，auto 从测试 classpath 确认唯一框架")
    action.add_argument("--sdk-version", help="选择本地同版模板或指南，auto 按 classpath 确认版本")
    action.add_argument("--cache", type=Path, default=Path.home() / ".cache/wxjava-mcp")
  for action in ("install", "update", "uninstall"):
    command = actions.add_parser(action)
    command.add_argument("--agent", choices=PROFILES, default="codex")
    scope = command.add_mutually_exclusive_group(required=True)
    scope.add_argument("--project", type=Path)
    scope.add_argument("--user", action="store_true")
    scope.add_argument("--dest", type=Path)
  args = parser.parse_args()
  if args.action == "upgrade":
    from api_index import Index, migration_changes
    try:
      previous, current = Index(args.compare.expanduser()), Index(ROOT)
      name, changes = migration_changes(previous, current, args.service, args.method)
    except (ValueError, OSError, KeyError) as error:
      parser.error(str(error))
    print(json.dumps({"service": name, "from": previous.version, "to": current.version,
                      "total": len(changes), "items": changes}, ensure_ascii=False, indent=2))
    return
  if args.action == "troubleshoot":
    try:
      print(json.dumps(troubleshoot(args.product, args.code), ensure_ascii=False, indent=2))
    except ValueError as error:
      parser.error(str(error))
    return
  if args.action == "mcp-config":
    try:
      if args.check is not None and not args.check.strip():
        parser.error("自检需求不能为空")
      mcp_config(args.format, args.project, check=args.check is not None, topic=(args.check or "").strip())
    except (ValueError, OSError, KeyError) as error:
      parser.error(str(error))
    return
  if args.action == "bean":
    sys.dont_write_bytecode = True
    from api_index import Index
    from launch import select_root
    try:
      root = select_root(ROOT, args.sdk_version, args.cache.expanduser())
      result = Index(root).bean(args.name, args.accessor)
    except (ValueError, OSError, KeyError) as error:
      parser.error(str(error))
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return
  if args.action == "template":
    sys.dont_write_bytecode = True
    from zipfile import BadZipFile
    from launch import sdk_version, select_root
    from local_sdk import LocalSdk
    from templates import ALL_TEMPLATES, available, compose, export_template
    if (args.classpath_file and args.maven_sdk is None and not args.test_framework and args.sdk_version != "auto"
        and not {"miniapp-phone", "multi-account"}.intersection(args.scenarios)):
      parser.error("--classpath-file 需配合 --maven-sdk、--test-framework、--sdk-version auto 或 miniapp-phone、multi-account 使用")
    if not args.scenarios and (args.dest or args.part != "all" or args.maven_sdk is not None
                               or args.test_framework or args.miniapp_mode or args.mp_encrypted or args.java_package is not None):
      parser.error("请指定模板场景")
    if args.dest and args.part != "all":
      parser.error("--dest 仅支持完整模板")
    try:
      local = LocalSdk(args.classpath_file.expanduser()) if args.classpath_file else None
      if args.sdk_version == "auto" and (not local or local.missing or local.duplicates):
        parser.error("--sdk-version auto 需要完整、无重复 SDK 类的 --classpath-file")
      root = select_root(ROOT, sdk_version(args.sdk_version, local, None), args.cache.expanduser())
      if args.scenarios:
        result = compose(root, args.scenarios, args.part, maven_sdk=args.maven_sdk, local=local,
                         test_framework=args.test_framework, miniapp_mode=args.miniapp_mode, java_package=args.java_package,
                         mp_encrypted=args.mp_encrypted)
      else:
        result = {"scenarios": sorted(name for name in ALL_TEMPLATES if available(root, name))}
      if args.dest:
        result = export_template(result, args.dest)
    except (ValueError, OSError, BadZipFile, KeyError) as error:
      parser.error(str(error))
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return
  if args.action == "plan":
    sys.dont_write_bytecode = True
    from zipfile import BadZipFile
    from local_sdk import LocalSdk
    from acceptance import load_snapshot
    from handoff import handoff
    from launch import sdk_version, select_root
    from plan import plan
    try:
      if args.patch_profile is not None and not args.patch:
        parser.error("--patch-profile 需要 --patch")
      if args.missing_only and not args.patch:
        parser.error("--missing-only 需要 --patch")
      if args.fail_on_gaps and (not args.review or args.injection_summary or args.injection_detail is not None or args.handoff):
        parser.error("--fail-on-gaps 需要完整的 JSON review")
      if args.fail_on_regression and not args.baseline:
        parser.error("--fail-on-regression 需要 --baseline")
      if args.env_checklist and not args.handoff:
        parser.error("--env-checklist 需要 --handoff")
      if args.handoff and (args.injection_summary or args.injection_detail is not None):
        parser.error("--handoff 需要完整接入方案")
      baseline = load_snapshot(args.baseline.expanduser()) if args.baseline else None
      sdk = LocalSdk(args.classpath_file.expanduser()) if args.classpath_file else None
      project = args.project.expanduser().resolve() if args.project else None
      version = sdk_version(args.sdk_version, sdk, project, args.build)
      root = select_root(ROOT, version, args.cache.expanduser())
      result = plan(root, project, sdk, args.topic, json.loads(args.answers), args.build, args.verify,
                    args.review, args.compare_qualifiers, args.injection_summary, args.injection_detail, args.include_build,
                    bool(args.save_snapshot), baseline, reports_after_ms=args.reports_after_ms)
      if args.patch:
        if args.handoff or args.save_snapshot or args.baseline or args.review or args.injection_summary or args.injection_detail:
          parser.error("--patch 仅用于生成初始接入方案，不可与交付、验收或快照模式组合")
        from templates import project_patch
        print(project_patch(root, project, result, sdk, missing_only=args.missing_only, profile=args.patch_profile,
                            report=lambda message: print(message, file=sys.stderr)), end="")
        return
      if (args.save_snapshot or args.baseline) and "snapshot" not in result:
        parser.error("需先完成场景选择、指定构建模块并取得完整方案")
      if args.save_snapshot:
        with args.save_snapshot.expanduser().open("x", encoding="utf-8") as stream:
          json.dump(result["snapshot"], stream, ensure_ascii=False, indent=2)
          stream.write("\n")
    except (ValueError, OSError, BadZipFile, KeyError) as error:
      parser.error(str(error))
    if args.handoff and "steps" in result:
      print(handoff(result, env_checklist=args.env_checklist)["markdown"], end="")
    else:
      print(json.dumps(result, ensure_ascii=False, indent=2))
    if args.fail_on_gaps and result.get("acceptance", {}).get("status") != "passed":
      raise SystemExit(1)
    if args.fail_on_regression and result["incremental"]["regressions"]:
      raise SystemExit(1)
    return
  if args.action == "preflight":
    sys.dont_write_bytecode = True
    from zipfile import BadZipFile
    from local_sdk import LocalSdk
    from launch import sdk_version, select_root
    from preflight import preflight
    try:
      sdk = LocalSdk(args.classpath_file.expanduser())
      version = sdk_version(args.sdk_version, sdk, None)
      root = select_root(ROOT, version, args.cache.expanduser())
      report = preflight(root, sdk, args.scenarios[0], args.template, test_framework=args.test_framework,
                         include_scenarios=args.scenarios[1:], miniapp_mode=args.miniapp_mode, java_package=args.java_package,
                         mp_encrypted=args.mp_encrypted)
    except (ValueError, OSError, BadZipFile, KeyError) as error:
      parser.error(str(error))
    print(json.dumps(report, ensure_ascii=False, indent=2))
    sys.exit({"compiled": 0, "failed": 1, "blocked": 2}[report["status"]])
  if args.action == "doctor":
    sys.dont_write_bytecode = True
    from doctor import diagnose
    try:
      print(json.dumps(diagnose(args.project), ensure_ascii=False, indent=2))
    except (ValueError, OSError) as error:
      parser.error(str(error))
    return
  if args.action == "exercises":
    try:
      if (ROOT / "manifest.json").is_file():
        data = json.loads((ROOT / "exercises/catalog.json").read_text(encoding="utf-8"))
        result = project_exercises(data, args)
        for row in result["cases"]:
          row["task"] = f"exercises/{row['case']}/TASK.md"
      else:
        from evaluate import catalog
        result = project_exercises(catalog(), args)
      print(json.dumps(result, ensure_ascii=False, indent=2))
    except (OSError, ValueError) as error:
      parser.error(str(error))
    return
  if args.action == "search":
    try:
      print(json.dumps(search(args.query), ensure_ascii=False, indent=2))
    except (OSError, ValueError) as error:
      parser.error(str(error))
    return
  if args.dest:
    dest = args.dest.expanduser()
  elif args.project:
    dest = args.project.expanduser() / PROFILES[args.agent]
  elif args.agent == "codex":
    dest = Path(os.getenv("CODEX_HOME") or Path.home() / ".codex") / "skills"
  elif args.agent == "copilot":
    dest = Path.home() / ".copilot/skills"
  else:
    dest = Path.home() / PROFILES[args.agent]
  try:
    changed = manage(args.action, dest)
  except (ValueError, OSError) as error:
    parser.error(str(error))
  print(f"{dest.resolve()}  {args.action}  {len(changed)}  {' '.join(changed)}")


if __name__ == "__main__":
  main()
