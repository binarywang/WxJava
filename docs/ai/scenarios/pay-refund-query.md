# 微信支付 V3 单笔退款查询

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

普通商户已有退款记录，用户想查看进度，或后台需要补查结果时使用。先按登录用户、当前商户和本地退款记录鉴权，取持久化的商户退款单号 `out_refund_no`。微信退款单号 `refund_id`、支付订单号与它用途不同。

若用户只提供原商户订单号 `out_trade_no` 或微信支付订单号 `transaction_id`，先在本地按权限关联退款记录。有多笔退款时明确目标退款单，再传入对应的 `out_refund_no`。若只想知道支付状态，使用[支付查单](pay-order-query.md)。

## 服务端调用

```java
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayRefundQuery {
  static WxPayRefundQueryV3Result query(WxPayService pay, String refundNo) throws WxPayException {
    if (refundNo == null || !refundNo.matches("[a-zA-Z0-9_@*|-]{1,64}")) {
      throw new IllegalArgumentException("商户退款单号无效");
    }
    WxPayRefundQueryV3Result result = pay.refundQueryV3(refundNo);
    if (result == null || !refundNo.equals(result.getOutRefundNo())) {
      throw new IllegalStateException("查询结果与退款单不符");
    }
    return result;
  }
}
```

对照本地记录核对订单号、交易号、已知微信退款单号、原单金额、退款金额及币种。只向调用方返回获准查看的状态，避免返回完整 SDK 对象和收款账户。参考[只读查询模板](../templates/pay-refund-query/PayRefundQueryService.java)。

`PROCESSING` 时按[微信支付查询单笔退款说明](https://pay.wechatpay.cn/doc/v3/merchant/4012791863)退避查询。`ABNORMAL` 或 `CLOSED` 转人工核查。查单超时或结果未知时不重新发起退款。后台需要确认退款到账时，复用[退款模板](../templates/pay-refund/PayRefundService.java)的 refresh 和[退款通知](pay-refund-notify.md)共用的幂等确认逻辑。

## 验收

未授权时禁止调用微信。Mock 原单 1000 分退 300 分，分别覆盖处理中、成功、关闭、异常、其他交易和金额不符。查询接口不调用 `refundV3`，不改账，不泄露退款入账账户。
