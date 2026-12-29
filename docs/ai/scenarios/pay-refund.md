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

申请超时后，用有权限的操作员调用模板的 `refresh` 对账。核对单号、交易号、金额和币种后，`PROCESSING`、`ABNORMAL`、`CLOSED` 通过 `Refunds.record` 补记微信退款单号和状态，不更新已退款金额。若首次查询已是 `SUCCESS`，`Refunds.confirm` 在同一事务中绑定或核对微信退款单号并幂等记账。两种写入都必须拒绝覆盖已绑定的不同单号，迟到的响应不得回退已确认状态。[用户查询](pay-refund-query.md)只读，无法代替此对账操作。

## 模板仓储测试

模板中的 `concurrentRefundsShareTheOrderBalance` 用内存仓储模拟同一订单的两笔 600 分退款。并发申请只能发出一笔，超时后仍占用额度。两次并发刷新都收到成功结果，累计已退款金额应为 600 分，剩余 400 分仍可预留。

验证真实数据库时，在同包测试中复用 `PayRefundTest.checkBalance(refunds, credited)`。传入真实的 `Refunds` 实现和从数据库读取该订单累计已退款分数的 `IntSupplier`。

1. 在隔离测试库为商户 `merchant` 准备已支付订单 `order`，交易号 `tx`，总额 1000 分，已退 0 分。授权 `operator` 处理已审批但尚未预留的 `r1`、`r2`（各 600 分）和 `r3`（400 分）。
2. 先提交测试数据。让两个工作线程各自使用独立事务，避免外层测试事务使数据对线程不可见。SDK 调用仍由模板模拟。
3. 每轮使用新数据或清理测试记录，包括最后预留的 `r3`。内存用例通过只能验证示例行为，数据库隔离和唯一约束需用实际仓储复测。

## 验收

运行[退款测试](../templates/pay-refund/PayRefundTest.java)，用不同的支付和退款地址核对实际序列化的 `notify_url`。Mock 原单 1000 分、部分退款 300 分，断言 total 仍为 1000。申请和查询超时均返回 502，不自动重试。每次刷新只查一次原退款单，金额不符、处理中和关闭均不确认。重复成功会再次调用 confirm。

验证两笔 600 分的并发申请只能预留一笔，重复成功只记账一次，剩余 400 分仍可预留。接入通知时，检查申请超时后按原单对账能补记微信退款单号，通知重投与主动对账共用幂等确认。
