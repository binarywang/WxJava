# 微信支付 V3 只读查单

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

适用于境内普通商户查看已有人民币订单的支付状态。已有订单、支付结果不明或支付通知延迟时，按[商户订单号查询订单](https://pay.wechatpay.cn/doc/v3/merchant/4012791838)。查询本身不需要通知 URL，也不需要重新下单。要查退款进度请用[退款查询](pay-refund-query.md)，微信小店履约订单请用[小店订单查询](store-order.md)。

先按登录用户、当前商户和应用查本地订单并校验读权限。示例参数来自已授权订单，`pay` 是该订单对应的商户服务。不要从请求中接受待核对的身份、金额或交易号。仅在本地尚未记录微信支付订单号时，`knownTransactionId` 才传 null。

## 服务端调用

`queryOrderV3(transactionId, outTradeNo)` 的第一个参数是微信支付订单号，第二个是商户订单号。每次只传一个。未支付时也可按商户订单号查询。若已持有可信的微信支付订单号，可改用 `pay.queryOrderV3(knownTransactionId, null)`，仍需核对原商户订单号。

```java
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayOrderQuery {
  static String status(WxPayService pay, String appId, String merchant, String orderNo,
      int cents, String knownTransactionId) throws WxPayException {
    if (blank(appId) || blank(merchant) || orderNo == null || !orderNo.matches("[a-zA-Z0-9_*-]{6,32}")
        || cents <= 0 || (knownTransactionId != null && blank(knownTransactionId))) {
      throw new IllegalArgumentException("本地订单信息不完整");
    }
    WxPayOrderQueryV3Result row = pay.queryOrderV3(null, orderNo);
    if (row == null || !appId.equals(row.getAppid()) || !merchant.equals(row.getMchid())
        || !orderNo.equals(row.getOutTradeNo())
        || (knownTransactionId != null && !knownTransactionId.equals(row.getTransactionId()))) {
      throw new WxPayException("支付查询结果与订单不符");
    }
    String state = row.getTradeState();
    WxPayOrderQueryV3Result.Amount amount = row.getAmount();
    if (amount != null && ((amount.getTotal() != null && amount.getTotal() != cents)
        || (amount.getCurrency() != null && !"CNY".equals(amount.getCurrency())))) {
      throw new WxPayException("支付金额或币种不符");
    }
    if ("SUCCESS".equals(state) || "REFUND".equals(state)) {
      if (blank(row.getTransactionId()) || amount == null || amount.getTotal() == null
          || amount.getCurrency() == null) {
        throw new WxPayException("支付结果待核实");
      }
      return state;
    }
    if ("NOTPAY".equals(state) || "CLOSED".equals(state) || "USERPAYING".equals(state)
        || "REVOKED".equals(state) || "PAYERROR".equals(state)) {
      return state;
    }
    throw new WxPayException("未知支付状态");
  }

  private static boolean blank(String value) {
    return value == null || value.trim().isEmpty();
  }
}
```

金额字段可能缺省。示例对 `SUCCESS` 和 `REFUND` 采用更严格的本地核对规则，要求交易号、订单总额 `total`（整数分）和币种齐全。不要用优惠后的 `payer_total` 比对订单总额。`REFUND` 表示转入退款，具体退款结果另查退款单。

只向调用方返回状态。查询失败时保留原单并提示稍后核实，限制用户和订单的查询频率。后台补偿如需入账，与[支付回调](pay-notify.md)共用幂等事务，避免两条路径重复入账或发货。

## Spring MVC 接入

[只读查询模板](../templates/pay-order-query/PayOrderQueryService.java)通过 `Orders.findAuthorized` 读取本地订单。接入项目的认证和订单仓储后，用 [MockMvc 测试](../templates/pay-order-query/PayOrderQueryTest.java)核对返回状态和异常处理。

```shell
python3 -B scripts/ai-docs/wxjava.py template pay-order-query --dest target/order-query
```

## 验收

未授权或商户订单号无效时不请求微信。模拟尚未付款且没有交易号、金额的响应。分别篡改 AppID、商户号、订单号、交易号、总额和币种，断言拒绝返回成功。覆盖未知状态、空结果和 SDK 异常，确认无下单、退款或记账操作。
