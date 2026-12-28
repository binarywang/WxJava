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

受理后保存微信退款单号和状态。用 pay.refundQueryV3(refundNo) 查询结果，成功后才更新已退款金额。处理中继续对账，异常或关闭进入核查。超时先查原单，同一次重试复用退款单号，新的部分退款另建单号。

## 验收

Mock 原单 1000 分、部分退款 300 分，断言 total 仍为 1000。覆盖并发超额、超时重试、处理中转成功和重复成功，余额只扣一次。
