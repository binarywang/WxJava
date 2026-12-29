"""Scenario review prompts and bounded, method-local evidence. No business code runs."""
from collections import deque
import re
from typing import NamedTuple

if __package__:
  from .reuse import CALL, CHANNELS, IMPORT, declarations, typed_calls
else:
  from reuse import CALL, CHANNELS, IMPORT, declarations, typed_calls


class Check(NamedTuple):
  id: str
  signals: tuple
  verify: str
  regression: str


APP_GETTERS = {
  "appid": "getAppid", "partnerid": "getPartnerId", "prepayid": "getPrepayId", "package": "getPackageValue",
  "noncestr": "getNoncestr", "timestamp": "getTimestamp", "sign": "getSign",
}
JSAPI_GETTERS = {
  "appId": "getAppId", "timeStamp": "getTimeStamp", "nonceStr": "getNonceStr",
  "package": "getPackageValue", "signType": "getSignType", "paySign": "getPaySign",
}
LAUNCH_GETTERS = {"pay-app": APP_GETTERS, "pay-jsapi": JSAPI_GETTERS}
LAUNCH_PREFIX = {name: CHANNELS[name].lower() + "Launch" for name in LAUNCH_GETTERS}
LAUNCH_KEYS = {name: {key: key for key in getters} for name, getters in LAUNCH_GETTERS.items()}
LAUNCH_KEYS["pay-app"].update(partnerId="partnerid", prepayId="prepayid", packageValue="package", appId="appid",
                              nonceStr="noncestr", timeStamp="timestamp")
LAUNCH_KEYS["pay-jsapi"].update({key.lower(): key for key in JSAPI_GETTERS}, packageValue="package", sign="paySign")
LAUNCH_LITERALS = frozenset(f'"{key}"' for keys in LAUNCH_KEYS.values() for key in keys)


BINDING = Check("app_identity", ("appId", "openId", "identityPair"),
                "核对服务端取得的非空 OpenID 和当前应用 AppID 是否共同确定绑定，再签发会话。",
                "两个 AppID 使用同一 OpenID 时账号不串用，同一应用并发首次登录只创建一份绑定。")
STATE = Check("oauth_state", ("state",),
              "换取身份前校验 state 的会话归属、有效期和一次性消费。",
              "过期、跨会话及重复 state 均不触发换取身份。")
AUTHORIZATION_METHODS = {"mp-oauth": "buildAuthorizationUrl", "cp-oauth": "buildAuthorizationUrl",
                         "website-login": "buildQrConnectUrl", "open-authorize": "getPreAuthUrl"}
ORDER = Check("order_amount", ("setOutTradeNo", "setTotal", "setNotifyUrl"),
              "核实订单归属和待支付状态，从本地订单读取整数分金额及订单号，使用服务端通知地址。",
              "客户端价格变化不影响下单金额，客户端回跳不会直接触发发货。")


# The anchor must also be present in the selected version's guide and on a matching SDK type.
RULES = {
  "pay-order-query": ("queryOrderV3", (
    Check("query_order", ("getMchid", "getAppid", "getOutTradeNo", "getTransactionId"),
          "先按当前用户授权，用本地订单查询，核对商户、应用、订单号和已有交易号。",
          "他人订单不调用微信，返回不同商户、应用、订单或交易号时拒绝展示。"),
    Check("query_status", ("getTradeState", "getTotal", "getCurrency"),
          "核对支付状态和原单总额（整数分）、币种。只返回状态，不下单或记账。",
          "未支付可缺少交易号，成功但缺金额、总额不符或未知状态时不返回成功。"),
  )),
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
  "pay-profit-sharing-query": ("profitSharingQueryV3", (
    Check("sharing_owner", ("getMchId", "findAuthorized", "getOutOrderNo", "getTransactionId", "getOrderId", "getState"),
          "按当前用户和商户授权，核对分账单号、交易号及已知微信分账单号，只返回单据状态。",
          "未授权不查微信，标识不符不返回结果，FINISHED 不代表每个接收方成功。"),
  )),
  "pay-refund-query": ("refundQueryV3", (
    Check("refund_owner", ("getMchId", "getOutRefundNo", "getOutTradeNo", "getTransactionId", "getRefundId"),
          "按当前用户、商户和本地退款记录授权查询，核对返回的订单、交易和退款标识。",
          "他人退款单不请求微信，返回其他订单或不同退款单时不展示结果。"),
    Check("refund_snapshot", ("getStatus", "getTotal", "getRefund", "getCurrency"),
          "按原单和本次退款的整数分金额、币种核对查询结果，只返回状态。",
          "金额不符、未知状态或上游异常时不返回成功，不新建退款或改账。"),
  )),
  "pay-refund-notify": ("parseRefundNotifyV3Result", (
    Check("refund_headers", ("setTimeStamp", "setNonce", "setSignature", "setSerial"),
          "原始正文和四个必需头一起传给退款通知解析方法，核对时间窗口。",
          "缺头、过期或验签失败时不保存通知。"),
    Check("refund_notice", ("getEventType", "getRefundStatus", "getMchid", "getOutRefundNo", "getRefundId"),
          "核对事件类型、退款状态、商户及退款单归属，只处理退款通知。",
          "错误商户、状态与事件不符或误投支付成功通知时不更新退款单。"),
    Check("refund_event_once", ("getOutTradeNo", "getTransactionId", "getTotal", "getRefund", "conditionalWrite"),
          "核对原单与本次退款金额，按商户、退款单和状态幂等保存后才应答。",
          "重复通知和主动查单只确认一次，异常或关闭不计入已成功退款额。"),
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
  "miniapp-code": ("createWxaCodeUnlimitBytes", (
    Check("code_target", ("appId", "scene", "page", "null"),
          "校验已发布页面和 scene 对应的业务记录，缓存按应用、环境、页面和场景区分。",
          "同一页面使用两个 scene 时不共用图片，生成失败不覆盖有效缓存。"),
  )),
  "miniapp-content": ("checkMessage", (
    Check("content_decision", ("version", "openid", "scene", "getResult", "getSuggest"),
          "核对当前会话身份、审核场景和版本，只有明确通过才允许发布。",
          "分别模拟复核、风险、空结果、未知建议和超时，确认都不会发布。"),
  )),
  "miniapp-logistics": ("getPath", (
    Check("parcel_owner", ("orderId", "openid", "deliveryId", "waybillId"),
          "从已授权订单取得用户、物流公司和运单号，分别跟踪每个包裹。",
          "拆单后两条运单不能串用，其他用户无权查询，空轨迹不回退发货状态。"),
  )),
  "miniapp-subscribe": ("sendSubscribeMsg", (
    Check("subscribe_consent", ("openId", "toUser", "templateId", "data", "conditionalWrite"),
          "核对当前应用用户的订阅授权与模板字段，按业务事件和接收人去重。",
          "未授权时不调用发送，重复事件只入队一次，接口异常时不标记成功。"),
  )),
  "mp-oauth": ("getAccessToken", (STATE, BINDING)),
  "website-login": ("getAccessToken", (STATE, BINDING,
    Check("website_app", ("getAppId", "getOAuth2Service"),
          "确认使用网站应用专属实例，发起端调用 buildQrConnectUrl 并使用 snsapi_login。",
          "将公众号与网站应用并存，确认授权地址和兑换请求都使用网站 AppID，跨应用回调不兑换。"),
  )),
  "mp-message": ("checkSignature", (
    Check("message_route", ("WxMpXmlMessage.fromXml", "getToUser", "getFromUser", "getMsgType", "getMsgId"),
          "区分 GET 和 POST。明文模式先验签，核对目标原始 ID、收发方和消息去重，另查加密模式处理。",
          "错误签名或目标账号不符时不执行业务，同一消息重复投递只处理一次。"),
  )),
  "mp-js-sdk": ("createJsapiSignature", (
    Check("js_page", ("getScheme", "getHost", "getPort", "indexOf", "substring"),
          "签名前核对页面协议、域名和端口，仅移除片段，保持查询参数编码和顺序。",
          "拒绝非白名单域名，含转义参数和片段的 URL 传给 SDK 时保留原始查询串。"),
  )),
  "mp-menu": ("menuCreate", (
    Check("menu_publish", ("menuGet", "getButtons", "getMenuService"),
          "发布前检查管理员权限、旧菜单备份和变更确认，发布后回读核对。",
          "预览不触发发布，发布失败保留旧菜单，成功后验证按钮顺序和事件路由。"),
  )),
  "mp-tags": ("batchTagging", (
    Check("tag_batch", ("appId", "tagId", "openIds", "partition", "subList"),
          "核实标签和每个 OpenID 属于同一公众号，记录分批结果，仅在返回 true 时确认该批。",
          "两批一成一败时只补偿失败批次，跨应用用户在调用前被拒绝。"),
  )),
  "mp-template": ("sendTemplateMsg", (
    Check("template_delivery", ("toUser", "templateId", "data", "conditionalWrite"),
          "核对公众号下的收件人和模板字段，保存消息 ID，区分接口受理和最终送达。",
          "重复业务事件不重复发送，超时或失败回执不能记为送达。"),
  )),
  "mp-subscribe": ("send", (
    Check("mp_subscription", ("openId", "toUser", "templateId", "dataMap", "conditionalWrite"),
          "核对公众号、订阅授权、收件人和模板字段，按事件去重并关联返回的消息 ID。",
          "未订阅或绑定其他应用时不发送，重复事件不重发，异常或仅返回消息 ID 时不标记送达。"),
  )),
  "cp-customers": ("listExternalContacts", (
    Check("external_relation", ("corpId", "userId", "externalUserId"),
          "以企业、成员和外部联系人共同定位客户关系，区分权限错误和关系解除。",
          "两名成员共享客户时移除一条关系不影响另一条，无权限时保留历史数据。"),
  )),
  "cp-directory": ("list", (
    Check("directory_scope", ("corpId", "departmentRoot", "getId", "getParentId"),
          "核对授权部门范围，按企业与部门 ID 合并层级，仅在确认完整可见时判断删除。",
          "重复同步不重建部门，权限收缩或超时时不删除不可见部门。"),
  )),
  "cp-message": ("send", (
    Check("member_delivery", ("getAgentId", "toUser", "getErrCode", "getInvalidUser", "getUnlicensedUser"),
          "从当前企业应用选择 AgentId 并映射授权成员，限制广播，核对不可达成员列表。",
          "空成员、广播或拼接列表在发送前被拒绝，返回无效成员时不标记全部成功。"),
  )),
  "cp-robot": ("sendText", (
    Check("robot_target", ("webhook", "getGroupRobotService", "conditionalWrite"),
          "按已授权业务群选择服务端 Webhook，核实日志脱敏和事件去重。",
          "目标来自外部输入时拒绝发送，重复事件只触发一次模拟调用。"),
  )),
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
  "open-authorize": ("getQueryAuth", (
    Check("authorizer_binding", ("getPreAuthUrl", "getAuthorizationInfo", "getAuthorizerAppid", "state"),
          "确认平台票据可用，核对租户与一次性授权关联，校验授权结果和权限集再保存绑定。",
          "关联过期、重复回调和空授权结果不替换原租户绑定，撤销授权后停止任务。"),
  )),
  "open-miniapp": ("getWxMaServiceByAppid", (
    Check("authorizer_miniapp", ("appId", "createWxaCodeUnlimitBytes", "scene", "page"),
          "从租户授权记录选择小程序，检查权限和应用维度的码缓存。",
          "两个授权方的相同页面不能共用码，撤权时停止调用且不回退到自有应用。"),
  )),
  "open-mp": ("getWxMpServiceByAppid", (
    Check("authorizer_mp", ("appId", "menuGet", "getMenuService"),
          "按租户绑定选择已授权公众号，调用和读取缓存前核对菜单权限。",
          "不同授权方读取各自菜单，撤销授权后拒绝返回旧缓存。"),
  )),
  "pay-transfer": ("transferBills", (
    Check("transfer_approval", ("getOutBillNo", "getTransferAmount", "getTransferSceneId", "getOpenid"),
          "核对业务审批、场景、应用内收款人和整数分金额，提交前保存唯一商户单号。",
          "审批未通过或收款人不匹配时不发起转账，全部使用模拟服务验证。"),
    Check("transfer_result", ("getBillsByOutBillNo", "getState", "conditionalWrite"),
          "超时按原单号查询，核对金额、收款人和终态，等待用户确认期间不得记为到账。",
          "超时不另建新单，等待确认后连续收到相同成功结果只记账一次。"),
  )),
  "pay-bill": ("applyTradeBill", (
    Check("bill_import", ("setBillDate", "setBillType", "getDownloadUrl", "downloadBill", "getHashType", "getHashValue"),
          "仅使用本次申请的下载地址，关闭文件流并按返回信息校验原始文件，按商户、账单日和类型去重。",
          "下载中断或文件校验失败不导入残缺数据，重跑相同账单不重复入库。"),
  )),
  "store-product": ("getProduct", (
    Check("product_snapshot", ("productId", "dataType", "isSuccess", "getErrCode",
                               "getEditProduct", "getSkuId", "getSalePrice"),
          "核实店铺、权限与商品 ID，区分线上与草稿快照，按平台 SKU ID 唯一匹配并以分比较售价。",
          "同一商品线上与草稿价格不同时不串用，线上数据缺失不删除草稿。"),
  )),
  "store-order": ("getOrder", (
    Check("store_order", ("storeOrderId", "getStatus", "getUpdateTime", "saveIfNewer", "isSuccess", "getErrCode"),
          "校验店铺权限、字符串订单号和响应归属，检查状态更新顺序及返回字段。",
          "其他店铺不能查单，重复查询和晚到的历史快照不覆盖最新状态。"),
  )),
  "store-delivery": ("deliveryOrder", (
    Check("delivery_limit", ("getOrder", "storeOrderId", "setDeliveryId", "setWaybillId", "setProductInfos",
                             "getProductCnt", "getOnAfterSaleOrderCnt", "reserve"),
          "按订单和售后状态核对可发数量，逐包关联商品、物流公司和运单，记录已提交批次。",
          "两次部分发货的累计数量不超过可发数量，重复点击不重复提交。"),
  )),
  "store-after-sale": ("get", (
    Check("after_sale", ("afterSaleId", "getInfo", "getStatus", "isSuccess", "getErrCode",
                         "getAfterSaleOrderId", "getOrderId", "getType", "getUpdateTime"),
          "核实店铺和售后单归属，按售后单推进状态，区分退款与退货入库。",
          "同一订单两笔售后互不影响，未知状态保留待核查，重复事件不重复入库。"),
  )),
  "http-proxy": ("setHttpProxyHost", (
    Check("proxy_target", ("setHttpProxyPort", "trim", "isEmpty"),
          "确认代理主机来自部署配置，端口在有效范围内，初始化客户端前完成设置。",
          "空主机和越界端口在初始化前被拒绝，模拟请求验证代理生效且日志不含凭据。"),
  )),
  "shared-redis": ("setAppId", (
    Check("redis_isolation", ("WxMpRedisConfigImpl", "appId", "redisPrefix"),
          "核实同一应用在各节点共享存储和前缀，不同环境和应用的令牌互相隔离。",
          "用合成令牌验证同一应用跨节点可读，另一应用与另一环境都读不到。"),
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
    checks.append(Check("jsapi_launch", tuple(JSAPI_GETTERS.values()),
                        "使用支付应用的 JSAPI 调起结果，保留六个字符串字段及原始大小写。",
                        "核对 timeStamp 是字符串、package 含 prepay_id= 前缀，缺签名或应用不符时拒绝调起。"))
  if channel == "H5":
    checks.append(Check("h5_scene", ("setSceneInfo", "setPayerClientIp", "setH5Info"),
                        "核对终端 IP 来自受信代理链，并按实际浏览器设置 H5 场景。",
                        "伪造请求参数或转发头不能覆盖服务端取得的终端 IP，缺失地址时不下单。"))
  if channel == "APP":
    checks.append(Check("app_launch", tuple(APP_GETTERS.values()),
                        "核对移动应用 AppID、商户号和 APP 调起字段，保留 SDK 的签名和原始参数。",
                        "校验 HTTP 响应键名与类型，错配应用或商户、缺少签名时不返回调起参数。"))
  RULES[scenario] = ("createOrderV3", tuple(checks))

NATIVE_TENANT = ("getSessionInfo", (
  Check("tenant_selection", ("serviceMapLookup", "null", "finally", "WxMaConfigHolder.remove", "cleanupInFinally"),
        "核对服务端按可信租户选择独立的 WxMaService，未知租户不得回退到默认服务。",
        "同线程交替提交两个租户和未知租户，确认异常清理且未知租户不兑换登录码。"),
  BINDING,
))


MP_REGISTRY = ("getWxMpService", (
  Check("mp_selection", ("getWxMpService", "null", "finally", "WxMpConfigStorageHolder.remove", "cleanupInFinally"),
        "核对可信账号选择和空服务处理，禁止回退默认账号。共享模式还需清理线程选择。",
        "交替请求两个公众号和未知账号，确认未知账号不查询菜单，异常后不沿用之前的选择。"),
))


def rule_for(name, target):
  if name == "multi-account" and any("getWxMpService" in methods for methods in target.values()):
    return MP_REGISTRY
  if name == "multi-tenant" and "getUserService.getSessionInfo" in target.get(
      "cn.binarywang.wx.miniapp.api.WxMaService", ()):
    if not any("getWxMaService" in methods for methods in target.values()):
      return NATIVE_TENANT
  return RULES[name]


def service_map_lookup(source, bounds, offset):
  """Only signal a direct lookup into a typed service map for this call's receiver."""
  call = CALL.match(source, offset)
  if call.start(1) != offset:
    return None
  receiver = re.escape(call[1])
  before = source[bounds.header:offset]
  lookup = re.search(r"\bWxMaService\s+" + receiver + r"\s*=\s*([\w$]+)\s*\.\s*get\s*"
                     r"\(\s*(?!null\b)[a-zA-Z_$][\w$]*\s*\)\s*;", before)
  if not lookup or re.search(r"\b" + receiver + r"\s*=(?!=)", before[lookup.end():]):
    return None
  typed = r"\bMap\s*<\s*String\s*,\s*(?:cn\.binarywang\.wx\.miniapp\.api\.)?WxMaService\s*>\s*"
  if re.search(typed + re.escape(lookup[1]) + r"\b", before[:lookup.start()]):
    return source.count("\n", 0, bounds.header + lookup.start(1)) + 1


# Only fixed labels and locations leave this module. A match is not proof of a comparison or write.
SPECIAL = {
  "scene": r"\b(?:scene|setScene|getScene)\b",
  "page": r"\b(?:page|setPage|getPage)\b",
  "webhook": r"(?i)\b(?:configuredWebhook|webhook|webhookUrl|getWebhook)\b",
  "userId": r"\b(?:userId|userid|getUserId)\b",
  "toUser": r"\b(?:toUser|setToUser)\s*\(",
  "externalUserId": r"\b(?:externalUserId|externalUserid|getExternalUserId)\b",
  "departmentRoot": r"\b(?:root|departmentId|deptId)\b",
  "openIds": r"\b(?:openids|openIds|getOpenIds)\b",
  "tagId": r"\b(?:tagId|getTagId)\b",
  "productId": r"\b(?:productId|getProductId)\b",
  "dataType": r"\b(?:dataType|getDataType)\b",
  "storeOrderId": r"\b(?:storeOrderId|orderId|getOrderId)\b",
  "afterSaleId": r"\b(?:afterSaleId|getAfterSaleId)\b",
  "redisPrefix": r"\b(?:redisPrefix|prefix|keyPrefix|getKeyPrefix)\b",
  "appId": r"\b(?:appId|appid|getAppId|getAppid)\b",
  "openId": r"\b(?:openId|openid|getOpenId|getOpenid)\b",
  "identityPair": r"(?i)\b(?:get)?appid\b(?:\s*\(\s*\))?\s*,\s*(?:\w+\s*\.\s*)*(?:get)?openid\b",
  "totalComparison": (r"\bgetTotal\s*\(\s*\)\s*(?:[!=]=|\.\s*(?:equals|compareTo)\s*\()"
                      r"|(?:[!=]=|\bObjects\.equals\s*\()[\w.,() \t]{0,160}\bgetTotal\s*\("),
  "corpId": r"\b(?:corpId|corpid|getCorpId|getCorpid)\b",
  "state": r"\b(?:state|getState|consumeState|verifyState|validateState)\b",
  "conditionalWrite": (r"\b(?:insertIfAbsent|claimIfPending|markPaidIfPending|creditIfPending|updateIfUnpaid|"
                       r"compareAndSet|putIfAbsent)\s*\("),
  "finally": r"\bfinally\s*\{",
  "null": r"\b(?:null|isNull|requireNonNull)\b",
}


def expression(signal):
  if signal in SPECIAL:
    return SPECIAL[signal]
  name = r"\s*\.\s*".join(map(re.escape, signal.split(".")))
  return r"\b" + name + r"\s*\("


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


def account_cleanup(source, bounds, offset, holder):
  """Only count a finally attached to a try enclosing this account selection."""
  stack = []
  ends = {}
  blocks = []
  for token in re.compile(r"\btry\s*\{|[{}]").finditer(source, bounds.body, bounds.end):
    if token[0] != "}":
      stack.append(token)
    elif stack:
      opening = stack.pop()
      ends[opening.end()] = token.end()
      if opening[0].startswith("try") and opening.end() <= offset < token.start():
        blocks.append(token.end())
  catch = re.compile(r"\s*catch\s*\([^(){}]*\)\s*\{")
  final = re.compile(r"\s*finally\s*\{")
  for end in blocks:
    while (handler := catch.match(source, end, bounds.end)) and handler.end() in ends:
      end = ends[handler.end()]
    cleanup = final.match(source, end, bounds.end)
    if cleanup and cleanup.end() in ends:
      match = re.compile(expression(holder)).search(source, cleanup.end(), ends[cleanup.end()])
      if match:
        return source.count("\n", 0, match.start()) + 1


MP_ENCRYPTION = {
  "mpDecrypt": "核对 WxMpXmlMessage.fromEncryptedXml 的 msg_signature 和解密后的目标原始 ID",
  "mpEncryptReply": "有回复时用同一公众号配置调用 toEncryptedXml",
  "mpRequireEncryption": "确认 Inbox.requireEncryption() 返回 true 或等效的服务端强制加密策略",
  "mpRejectMissingKey": "缺少密钥时停止处理，禁止回退明文，验证 POST 返回 503 或启动失败",
}


def mp_encryption_sites(source, ranges):
  """Find SDK calls and explicit template guards in masked production methods only."""
  package = "me.chanjar.weixin.mp.bean.message."
  incoming = package + "WxMpXmlMessage"
  outgoing = package + "WxMpXmlOutMessage"
  imports = set(IMPORT.findall(source))
  if "fromEncryptedXml" in source:
    receiver = re.escape(incoming)
    if incoming in imports:
      receiver += "|WxMpXmlMessage"
    call = re.compile(r"(?<![\w$.])(?:" + receiver + r")\s*\.\s*fromEncryptedXml\s*\(")
    for method in ranges:
      match = call.search(source, method.body, method.end)
      if match:
        yield "mpDecrypt", match.start()
        break
  if "toEncryptedXml" in source:
    for _, chain, offset, _, method in typed_calls(source, declarations(source, {outgoing}), ranges):
      if method and method.body <= offset and chain == "toEncryptedXml":
        yield "mpEncryptReply", offset
        break
  if "requireEncryption" not in source or "getAesKey" not in source:
    return
  for method in ranges:
    body = source[method.body:method.end]
    if method.name == "requireEncryption" and re.fullmatch(r"\s*return\s+true\s*;\s*", body):
      yield "mpRequireEncryption", method.declaration
    if "getAesKey" in body:
      guard = re.search(r"\bif\s*\(\s*(?:this\s*\.\s*)?\w+\s*\.\s*requireEncryption\s*\(\s*\)\s*\)"
                        r"\s*\{?\s*throw\s+new\s+", body)
      if guard:
        yield "mpRejectMissingKey", method.body + guard.start()


def sdk_calls(source, scenarios, ranges, *, review=False):
  """Match only typed SDK receivers. Keep separate calls and separate methods distinct."""
  active = {name: target for name, target in scenarios.items() if name in RULES}
  if not active:
    return
  types = {sdk for target in active.values() for sdk in target}
  declared = declarations(source, types)
  for sdk, chain, offset, channel, bounds in typed_calls(source, declared, ranges):
    if not bounds or offset < bounds.body:
      continue
    method = chain.split(".")[-1]
    for name, target in active.items():
      anchor, _ = rule_for(name, target)
      query = name == "pay-transfer" and method == "getBillsByOutBillNo"
      # Installation tests can capture the configured instance without calling setAppId themselves.
      if not review and name == "shared-redis" and method == "setWxMpConfigStorage":
        if re.search(r"\bWxMpRedisConfigImpl\b", source[offset:bounds.end].split(";", 1)[0]):
          anchor = method
      if method != anchor and not (review and (query or method == AUTHORIZATION_METHODS.get(name))):
        continue
      if chain not in target.get(sdk, ()):
        continue
      if (not channel or channel["channel"] == CHANNELS.get(name)
          or (review and name in CHANNELS and channel["channel"] in CHANNELS.values())):
        yield name, sdk, chain, offset, channel, bounds


PAY_QUERIES = frozenset(("pay-order-query", "pay-refund-query", "pay-profit-sharing-query"))
PAY_SERVICE = "com.github.binarywang.wxpay.service."
PAY_WRITES = {
  PAY_SERVICE + "WxPayService": {
    "createOrder", "createOrderV3", "createPartnerOrderV3", "createOrderV3Global", "unifiedOrder",
    "unifiedOrderV3", "unifiedPartnerOrderV3", "unifiedOrderV3Global", "micropay", "closeOrder", "closeOrderV3",
    "closePartnerOrderV3", "reverseOrder", "reverseOrderV3", "refund", "refundV2", "refundV3",
  },
  PAY_SERVICE + "ProfitSharingService": {
    "profitSharing", "multiProfitSharing", "profitSharingV3", "profitSharingFinish", "profitSharingReturn",
    "profitSharingReturnV3", "profitSharingUnfreeze", "addReceiver", "removeReceiver", "addReceiverV3", "removeReceiverV3",
  },
  PAY_SERVICE + "TransferService": {
    "transferBatches", "transferBills", "transferBillsWithAuthorization", "transferBillsAfterAuthorization",
    "transformBillsCancel",
  },
}
for service in ("ProfitSharingService", "TransferService"):
  PAY_WRITES[PAY_SERVICE + "WxPayService"].update("get" + service + "." + method
                                                for method in PAY_WRITES[PAY_SERVICE + service])


def payment_writes(source, ranges, methods):
  """Locate typed SDK writes in the selected production methods."""
  if not methods:
    return
  for sdk, chain, offset, _, bounds in typed_calls(source, declarations(source, PAY_WRITES), ranges):
    if bounds in methods and bounds.body <= offset and chain in PAY_WRITES[sdk]:
      yield bounds, chain.split(".")[-1], source.count("\n", 0, offset) + 1


SHARING_QUERY_ADVICE = {
  "reversed": "响应比对与入参顺序相反，请核对商户分账单号在前、微信交易号在后",
  "duplicate": "两个参数使用了同一个值，请分别从授权记录读取分账单号和交易号",
  "outOrderNo": "核对首参与同一响应的 getOutOrderNo()",
  "transactionId": "核对第二个参数与同一响应的 getTransactionId()",
  "unconfirmed": "追踪封装或重载，确认普通商户双参数查询及响应标识校验",
}

SHARING_REFERENCE = r"[a-zA-Z_$][\w$]*(?:\s*\.\s*[\w$]+)*"
SHARING_ARGUMENTS = re.compile(rf"\s*({SHARING_REFERENCE})\s*,\s*({SHARING_REFERENCE})\s*\)\s*;")


def sharing_query_issues(source, offset, bounds):
  """Match direct two-argument queries against comparisons on the assigned result only."""
  start = CALL.match(source, offset).end()
  args = SHARING_ARGUMENTS.match(source, start, min(bounds.end, start + 1024))
  if not args or "null" in args.groups():
    return ["unconfirmed"]
  first, second = (re.sub(r"\s+", "", value) for value in args.groups())
  if first == second:
    return ["duplicate"]
  assigned = re.search(r"(?<![\w$.])([\w$]+)\s*=$", statement_prefix(source, offset, bounds) or "")
  if not assigned:
    return ["unconfirmed"]
  result = re.escape(assigned[1])
  tail = source[args.end():min(bounds.end, args.end() + 4096)]
  tail = re.sub(r"\s*([.,()])\s*", r"\1", tail)
  tracked = {assigned[1], first, second, first.split(".")[0], second.split(".")[0]}
  variables = "|".join(re.escape(name) for name in sorted(tracked))
  stop = re.search(rf"(?<![\w$.])(?:{variables})\s*=(?!=)|\bprofitSharingQueryV3\(", tail)
  if stop:
    tail = tail[:stop.start()]

  def compared(argument, getter):
    arg = re.escape(argument)
    returned = rf"{result}\.{getter}\(\)"
    pattern = (rf"(?<![\w$.])(?:{arg}\.equals\({returned}\)|{returned}\.equals\({arg}\)"
               rf"|(?:java\.util\.)?Objects\.equals\((?:{arg},{returned}|{returned},{arg})\))")
    # Ignore standalone comparisons whose boolean result is discarded.
    return any(not re.search(r"(?:^|[;{}])\s*$", tail[:match.start()]) for match in re.finditer(pattern, tail))

  if compared(second, "getOutOrderNo") and compared(first, "getTransactionId"):
    return ["reversed"]
  return [key for key, argument, getter in (("outOrderNo", first, "getOutOrderNo"),
                                           ("transactionId", second, "getTransactionId"))
          if not compared(argument, getter)]


def phone_openid(source, offset, end):
  """Inspect the masked getPhoneNumber call only. Never infer identity from nearby variables."""
  start = CALL.match(source, offset).end()
  depth = 0
  second = None
  for token in re.compile(r"[(),;{}<>]").finditer(source, start, min(end, start + 2048)):
    if token[0] == "(":
      depth += 1
    elif token[0] == ")" and depth:
      depth -= 1
    elif not depth:
      if token[0] == "," and second is None:
        second = token.end()
      elif token[0] == ")":
        if second is None:
          return "omitted"
        argument = source[second:token.start()].strip()
        if not argument:
          return "unknown"  # Literals have already been masked.
        return "null" if argument == "null" else "argument"
      else:
        break  # Avoid guessing about generics, inline blocks or unsupported overloads.
  return "unknown"


MESSAGE_ID_SCENARIOS = frozenset(("mp-template", "mp-subscribe"))
MESSAGE_ASSIGNMENT = re.compile(
    r"(?:final\s+)?(?:(?:java\.lang\.String|String|var)\s+)?[\w$]+(?:\s*\.\s*[\w$]+)*\s*=")


def statement_prefix(source, offset, bounds):
  """Return the text since a nearby statement boundary, or None when it is out of range."""
  start = max(bounds.body, offset - 512)
  boundary = max(source.rfind(token, start, offset) for token in ";{}")
  if boundary < start and start != bounds.body:
    return None
  return source[max(start, boundary + 1):offset].strip()


def call_result_use(source, offset, bounds):
  """Classify a direct statement only. Masked arguments can contain nested builder calls."""
  prefix = statement_prefix(source, offset, bounds)
  if prefix is None or (prefix and prefix != "return" and not MESSAGE_ASSIGNMENT.fullmatch(prefix)):
    return "unknown"
  opening = CALL.match(source, offset).end()
  end = min(bounds.end, opening + 4096)
  depth = 1
  for token in re.compile(r"[();{}]").finditer(source, opening, end):
    if token[0] in ";{}":
      break
    depth += 1 if token[0] == "(" else -1
    if not depth:
      if not re.compile(r"\s*;").match(source, token.end(), end):
        break
      if prefix == "return":
        return "returned"
      return "assigned" if prefix else "standalone"
  return "unknown"


NOTIFICATION_SCENARIOS = frozenset(("miniapp-subscribe", "mp-subscribe", "mp-template"))
NOTIFICATION_CLAIM = re.compile(
    r"\b(?:claimIfPending|outbox\s*\.\s*claim|queue\s*\.\s*reserve)\s*\(([^(){};]{1,512})\)")


def notification_claim(source, offset, claims):
  """Use each completed reservation at most once as evidence before a send."""
  earlier = None
  while claims and claims[0].end() <= offset:
    earlier = claims.popleft()
  if not earlier and not claims:
    return {"notificationClaim": "unknown"}
  claim = earlier or claims[0]
  return {"notificationClaim": "before" if earlier else "after",
          "notificationClaimLine": source.count("\n", 0, claim.start()) + 1}


STATE_CONSUMPTION = re.compile(
    r"\b(?:consumeState|(?:states|sessions|approvals)\s*\.\s*consume)\s*\(([^(){};]{0,512})\)")


def oauth_state(source, offset, bounds):
  """Report lexical order only. Skip nested arguments and calls without a direct state argument."""
  for match in STATE_CONSUMPTION.finditer(source, bounds.body, bounds.end):
    if any(arg.strip() == "state" for arg in match[1].split(",")):
      before = match.end() <= offset
      result = {"oauthState": "before" if before else "after",
                "oauthStateLine": source.count("\n", 0, match.start()) + 1}
      if before and re.compile(r"\s*;").match(source, match.end(), bounds.end):
        # A bare call may enforce failure by throwing. Flag it for review without assuming a return type.
        prefix = statement_prefix(source, match.start(), bounds)
        if prefix is not None and re.fullmatch(r"(?:[\w$]+\s*\.\s*)*", prefix):
          result["oauthStateStandalone"] = True
      return result
  return {"oauthState": "unknown"}


def direct_launch_map(body, target, writes):
  """Infer the key set only for an empty local map followed solely by direct puts and return."""
  creation = re.search(r'\b(?:var|(?:(?:Linked)?Hash)?Map\s*<\s*String\s*,\s*String\s*>)'
                       rf'\s+{target}\s*=\s*new\s+(?:java\.util\.)?(?:Linked)?HashMap'
                       r'\s*(?:<\s*(?:String\s*,\s*String\s*)?>\s*)?\(\s*\)\s*;\s*', body)
  if not creation:
    return None
  pos = creation.end()
  fields = {}
  separator = re.compile(r'\s*;\s*')
  while True:
    write = writes.match(body, pos)
    if not write:
      break
    end = separator.match(body, write.end())
    if not end:
      return None
    fields[write[1]] = write
    pos = end.end()
  if re.fullmatch(rf'return\s+{target}\s*;\s*', body[pos:]):
    return fields, pos
  return None


def launch_issues(name, keyed, bounds, offset):
  """Only inspect direct writes from a single checkout result to a returned local map."""
  assigned = re.search(r'\b([\w$]+)\s*=\s*$', keyed[bounds.body:offset])
  body = keyed[offset:bounds.end]
  if not assigned or len(re.findall(r'\bcreateOrderV3\s*\(', keyed[bounds.body:bounds.end])) != 1:
    return []
  returned = set(re.findall(r'\breturn\s+([\w$]+)\s*;', body)) - {"null"}
  if len(returned) != 1:
    return []
  target = re.escape(returned.pop())
  result = re.escape(assigned[1])
  writes = re.compile(rf'(?<![\w$.]){target}\s*\.\s*put\s*\(\s*"([a-zA-Z]+)"\s*,\s*'
                      rf'{result}\s*\.\s*(get\w+)\s*\(\s*\)\s*\)')
  direct = direct_launch_map(body, target, writes)
  getters = LAUNCH_GETTERS[name]
  seen = set()
  issues = {}
  matches = direct[0].values() if direct else writes.finditer(body)
  for match in matches:
    key = LAUNCH_KEYS[name].get(match[1])
    if direct and key != match[1] and key in direct[0]:
      # The correct spelling is also present. Remove the alias instead of renaming it.
      key = None
    if key:
      seen.add(key)
      if key != match[1] or getters[key] != match[2]:
        issues.setdefault(key, {"field": key, "getter": getters[key],
                                "line": keyed.count("\n", 0, offset + match.start()) + 1})
    elif direct and f'"{match[1]}"' in LAUNCH_LITERALS:
      issues[match[1]] = {"field": match[1], "code": "extra",
                          "line": keyed.count("\n", 0, offset + match.start()) + 1}
  if direct:
    line = keyed.count("\n", 0, offset + direct[1]) + 1
    for key, getter in getters.items():
      if key not in seen:
        issues[key] = {"field": key, "getter": getter, "code": "missing", "line": line}
  return list(issues.values())


CALLBACK_WRITE = re.compile(
    r"(?<![\w$.])([\w$]+)\s*(?:(=(?!=)|\+=)|\.\s*setNotifyUrl\s*\()\s*")
CALLBACK_SOURCE = re.compile(
    r"(?P<field>this\s*\.\s*)?(?P<receiver>[\w$]+)"
    r"(?P<config>\s*\.\s*getConfig\s*\(\s*\))?"
    r"(?:\s*\.\s*(?P<getter>getRefundNotifyUrl|getNotifyUrl)\s*\(\s*\))?\s*(?P<end>[;)])")


def callback_write(source, bounds, offset, channel, refund):
  """Bind the last visible setter to this request. Keep no user identifiers in the result."""
  call = CALL.match(source, offset)
  if not call or not (refund or channel):
    return None
  arg = re.match(r"\s*([\w$]+)\s*\)", source[call.end() if refund else channel.end():bounds.end])
  if not arg:
    return None
  request = arg[1]
  wrong = "getNotifyUrl" if refund else "getRefundNotifyUrl"
  configs = {}
  urls = {}
  setter = None
  for write in CALLBACK_WRITE.finditer(source, bounds.body, offset):
    name, assignment = write.groups()
    if not assignment and name != request:
      continue
    value = CALLBACK_SOURCE.match(source, write.end(), offset)
    config = None
    issue = None
    if value and value["end"] == (";" if assignment else ")") and assignment != "+=":
      receiver = value["receiver"]
      if value["config"] and receiver == call[1]:
        if not value["getter"]:
          config = source.count("\n", 0, value.start()) + 1
        elif value["getter"] == wrong:
          issue = {"getter": wrong}
      elif not value["config"] and not value["field"]:
        if not value["getter"]:
          config = configs.get(receiver)
          issue = urls.get(receiver)
        elif receiver in configs and value["getter"] == wrong:
          issue = {"getter": wrong, "configLine": configs[receiver]}
      if issue and value["getter"]:
        issue["getterLine"] = source.count("\n", 0, value.start("getter")) + 1
    if assignment:
      configs.pop(name, None)
      urls.pop(name, None)
      if config:
        configs[name] = config
      if issue:
        urls[name] = issue
      if name == request:
        setter = None
    else:
      setter = {"line": source.count("\n", 0, write.start()) + 1, **(issue or {})}
  return setter


SHARING_WRITE = re.compile(
    r"(?<![\w$.])([\w$]+)\s*(?:=(?!=)|\.\s*(setSettleInfo|setProfitSharing)\s*\(\s*(?:(Boolean\.(?:TRUE|FALSE)|[\w$]+)\s*\))?)")


def profit_sharing(source, bounds, channel, offset):
  """Report direct local writes before this call, without inferring runtime branch coverage."""
  unknown = {"status": "unconfirmed"}
  if not channel:
    return unknown
  argument = re.match(r"\s*([\w$]+)\s*\)", source[channel.end():bounds.end])
  if not argument:
    return unknown
  request = argument[1]
  info = None
  markers = {}
  for write in SHARING_WRITE.finditer(source, bounds.body, offset):
    variable, setter, value = write.groups()
    if not setter:
      markers.pop(variable, None)
      if variable in (request, info):
        info = None
    elif setter == "setSettleInfo" and variable == request:
      info = value if value != "null" else None
    elif setter == "setProfitSharing":
      markers[variable] = write
  marker = markers.get(info)
  if not marker:
    return unknown
  if marker[3] in ("true", "Boolean.TRUE"):
    status = "literalTrue"
  elif marker[3] in ("false", "Boolean.FALSE", "null"):
    status = "disabled"
  else:
    status = "unconfirmed"
  return {"status": status, "line": source.count("\n", 0, marker.start()) + 1}


def sites(source, relative, scenarios, ranges, injected=None, keyed=None, *, sharing=False, callback_source=None):
  reservations = {}
  for name, sdk, chain, offset, channel, bounds in sdk_calls(source, scenarios, ranges, review=True):
    site = {"file": relative, "line": source.count("\n", 0, offset) + 1}
    if name == "pay-transfer":
      site["method"] = chain.split(".")[-1]
    if channel and channel["channel"] != CHANNELS[name]:
      yield name, dict(site, channel=channel["channel"]), None
      continue
    if chain.split(".")[-1] == AUTHORIZATION_METHODS.get(name):
      # The entry can be in a different controller. Keep it out of callback traces and state counts.
      yield name, site, None
      continue
    observed = {}
    if name in CHANNELS:
      site["paymentChannel"] = CHANNELS[name] if channel else "unknown"
      if sharing:
        site["profitSharing"] = profit_sharing(source, bounds, channel, offset)
    if channel:
      observed["TradeTypeEnum." + CHANNELS[name]] = source.count("\n", 0, channel.start("channel")) + 1
    rule = rule_for(name, scenarios[name])
    observed.update(observations(source, bounds, rule[1]))
    if name in CHANNELS or name == "pay-refund":
      setter = callback_write(callback_source or source, bounds, offset, channel, name == "pay-refund")
      if name in CHANNELS:
        observed.pop("setNotifyUrl", None)
        if setter:
          observed["setNotifyUrl"] = setter["line"]
      if setter and "getter" in setter:
        site["callbackSourceMismatch"] = setter
    if name in ("multi-tenant", "multi-account"):
      observed.pop("cleanupInFinally", None)
      holder = "WxMaConfigHolder.remove" if name == "multi-tenant" else "WxMpConfigStorageHolder.remove"
      cleanup = account_cleanup(source, bounds, offset, holder)
      if cleanup:
        observed["cleanupInFinally"] = cleanup
    if name == "multi-account" and chain == rule[0] and call_result_use(source, offset, bounds) == "standalone":
      site["switchResultIgnored"] = True
    if rule is NATIVE_TENANT and chain == "getUserService.getSessionInfo":
      line = service_map_lookup(source, bounds, offset)
      if line:
        observed["serviceMapLookup"] = line
    site["observed"] = observed
    if name in LAUNCH_PREFIX and channel and keyed:
      issues = launch_issues(name, keyed, bounds, offset)
      if issues:
        site[LAUNCH_PREFIX[name] + "Issues"] = issues
    if name == "pay-profit-sharing-query":
      issues = sharing_query_issues(source, offset, bounds)
      if issues:
        site["sharingQueryIssues"] = issues
    if name == "miniapp-phone":
      site["phoneOpenId"] = phone_openid(source, offset, bounds.end)
    if name in MESSAGE_ID_SCENARIOS:
      site["messageIdUse"] = call_result_use(source, offset, bounds)
    if name in NOTIFICATION_SCENARIOS:
      if bounds not in reservations:
        reservations[bounds] = deque(
            m for m in NOTIFICATION_CLAIM.finditer(source, bounds.body, bounds.end)
            if re.search(r"\b(?!null\b)[a-zA-Z_$]\w*", m[1]))
      site.update(notification_claim(source, offset, reservations[bounds]))
    if name in AUTHORIZATION_METHODS:
      site.update(oauth_state(source, offset, bounds))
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
      if signal == "serviceMapLookup" or signal.startswith("TradeTypeEnum."):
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


def business_review(name, locations, graph, target):
  anchor, checks = rule_for(name, target)
  selected = locations[:5]
  # Factory files can follow the caller in the module scan.
  for site, _ in selected:
    if "injection" in site:
      site.update(graph.factories(site["sdk"]))
  return {"anchor": anchor, "sites": [site for site, _ in selected], "truncated": len(locations) > 5,
          "traces": graph.trace(selected, checks, observations),
          "checks": [check._asdict() for check in checks]}
