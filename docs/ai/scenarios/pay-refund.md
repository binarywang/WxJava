# 微信支付 V3 申请退款

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

仅查看进度时使用[退款查询](pay-refund-query.md)，接收微信推送时使用[退款结果通知](pay-refund-notify.md)。这两个入口都不调用 `refundV3`。只提到“退款”时，先[确认具体操作和商户模式](../onboarding.md#用户提到退款时)。

申请退款时，普通商户从已支付订单读取原订单总额，按整数分计算退款金额。先校验退款权限，在事务内锁定可退余额，计入处理中退款。为本次退款持久化唯一商户退款单号。

## 服务端调用

```java
import com.github.binarywang.wxpay.bean.request.WxPayRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayRefund {
  static WxPayRefundV3Result apply(WxPayService pay, String orderNo, String refundNo,
      int total, int refund) throws WxPayException {
    if (refund <= 0 || refund > total) {
      throw new IllegalArgumentException("退款金额无效");
    }
    WxPayRefundV3Request req = new WxPayRefundV3Request();
    req.setOutTradeNo(orderNo);
    req.setOutRefundNo(refundNo);
    WxPayRefundV3Request.Amount amount = new WxPayRefundV3Request.Amount();
    amount.setTotal(total);
    amount.setRefund(refund);
    amount.setCurrency("CNY");
    req.setAmount(amount);
    return pay.refundV3(req);
  }
}
```

模板没有给请求设置通知地址。SDK 在请求地址为空时读取 `WxPayConfig.getRefundNotifyUrl()`。可在 [支付配置](../configuration.md#pay) 设置 `wx.pay.refund-notify-url`，不要复用支付成功通知的 `wx.pay.notify-url`。若商户平台已配置退款通知地址，核实请求没有意外覆盖它。

受理后保存微信退款单号和状态。用 pay.refundQueryV3(refundNo) 查询结果，成功后才更新已退款金额。处理中继续对账，异常或关闭进入核查。超时先查原单，同一次重试复用退款单号，新的部分退款另建单号。

## 验收

运行[退款测试](../templates/pay-refund/PayRefundTest.java)，用不同的支付和退款地址核对实际序列化的 `notify_url`。Mock 原单 1000 分、部分退款 300 分，断言 total 仍为 1000。申请和查询超时均返回 502，不自动重试。每次刷新只查一次原退款单，金额不符、处理中和关闭均不确认。重复成功会再次调用 confirm。

接入真实存储后，另用并发测试验证多笔部分退款的预留总额不超过原单金额，并验证重复成功只更新一次余额。Mock 测试无法证明数据库事务和幂等约束生效。
