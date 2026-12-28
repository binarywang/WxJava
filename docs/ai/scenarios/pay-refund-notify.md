# 微信支付 V3 退款结果通知

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

普通商户为[退款申请](pay-refund.md)配置独立的公网 HTTPS 入口。当前 `refundV3` 优先使用 `WxPayRefundV3Request.setNotifyUrl` 指定的地址，未指定时使用 `WxPayConfig.getRefundNotifyUrl()`，单账号 Starter 对应 `wx.pay.refund-notify-url`。两者都为空时按[商户平台配置](https://pay.wechatpay.cn/doc/v3/merchant/4013071031)接收。通知地址由服务端维护，不携带查询参数。

## 服务端调用

按可信路由选取当前商户服务。读取 UTF-8 原始请求正文，保留空格与换行。按顺序取 Wechatpay-Timestamp、Wechatpay-Nonce、Wechatpay-Signature、Wechatpay-Serial，校验时间戳和允许的时钟偏差。不得传入空签名头或自行重组 JSON。

```java
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayRefundNotify {
  static WxPayRefundNotifyV3Result parse(WxPayService pay, String raw, String timestamp,
      String nonce, String signature, String serial) throws WxPayException {
    for (String value : new String[]{raw, timestamp, nonce, signature, serial}) {
      if (value == null || value.trim().isEmpty()) {
        throw new IllegalArgumentException("退款通知不完整");
      }
    }
    SignatureHeader header = new SignatureHeader();
    header.setTimeStamp(timestamp);
    header.setNonce(nonce);
    header.setSignature(signature);
    header.setSerial(serial);
    WxPayRefundNotifyV3Result notice = pay.parseRefundNotifyV3Result(raw, header);
    if (notice == null || notice.getResult() == null || notice.getResult().getAmount() == null) {
      throw new IllegalStateException("缺少退款明细");
    }
    Integer refund = notice.getResult().getAmount().getRefund();
    if (refund == null || refund <= 0) {
      throw new IllegalStateException("退款金额无效");
    }
    return notice;
  }
}
```

先用已选择商户的 `pay.getConfig().getMchId()` 与 `notice.getResult().getMchid()` 核对商户号。两个方法的拼写可通过[编译后的方法索引](../reference/README.md#查询实际编译的访问方法)确认。

核对 `getRawData().getEventType()` 与 `getResult().getRefundStatus()` 的对应关系。按商户和商户退款单号查本地记录，逐项核对微信退款单号、原订单号、交易号及金额。境内人民币场景按整数分比对 `total` 与 `refund`。使用优惠券时，用户收到的现金 `payer_refund` 可能与本次退款金额不同。4.1.0 的通知金额 `getRefund()` 返回 String，需严格校验并转为整数分后再比较，4.8.0 返回 Integer。

按[微信支付退款结果通知说明](https://pay.wechatpay.cn/doc/v3/merchant/4013071196)，在 5 秒内完成验签和应答。[通知模板](../templates/pay-refund-notify/PayRefundNotifyService.java)先可靠保存通过校验的事件，提交后或确认相同事件已保存时返回 204。失败返回 4xx 或 5xx。后台异步消费，与[主动查询](pay-refund-query.md)共用状态转换。只有 `REFUND.SUCCESS` 对应的成功结果才能确认已退款，`REFUND.ABNORMAL` 和 `REFUND.CLOSED` 留给核查流程，迟到的事件不得回退成功状态。

## 验收

测试缺头、验签失败、错误商户、事件与状态不一致、金额不符、存储失败与重复投递。对同一订单的两笔部分退款分别确认，通知和主动查单同时到达时同一笔只确认一次。使用获授权的测试样本单独验证真实验签和解密。
