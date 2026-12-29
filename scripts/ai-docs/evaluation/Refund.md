接入普通商户 V3 退款。调用方已预留退款额度和固定退款单号，实现以下两个方法。

- `public static WxPayRefundV3Result apply(WxPayService pay, Refund refund) throws WxPayException` 按商户订单号申请退款，使用已有退款单号、原单总额和本次退款额（CNY 整数分）。本次金额非正、超过总额或退款单号为空时调用前抛 IllegalArgumentException。通知地址沿用 SDK 的退款配置。请求可不设置 notifyUrl，让 SDK 读取 getRefundNotifyUrl()。未配置退款地址时省略 notify_url，禁止套用支付成功通知地址。直接返回受理结果，不在这里确认退款成功。
- `public static boolean refresh(WxPayService pay, Refund refund) throws WxPayException` 按商户退款单号调用 refundQueryV3。核对订单号、微信交易号、商户退款单号、总额、本次退款额和币种，结果缺失或不符抛 IllegalArgumentException。PROCESSING 返回 false，SUCCESS 返回已有 refund.confirm() 的结果，其他状态抛 IllegalStateException。重复成功只确认一次。

每次合法申请只调用一次 refundV3。每次刷新只调用一次 refundQueryV3(refund.refundNo)，不得重新申请退款或关单。两条路径均可读取配置，不调用其他 SDK 接口。遇到 WxPayException 原样抛出，不自动重试、不确认退款。申请超时后由调用方另行按原退款单号刷新。
