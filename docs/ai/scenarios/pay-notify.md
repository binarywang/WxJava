# 微信支付 V3 支付成功回调

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [WxPayService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/WxPayService.java)

普通商户在[下单](pay-jsapi.md)时指定通知 URL。POST 入口按 UTF-8 读取原始正文，禁止重新序列化。按顺序传入 Wechatpay-Timestamp、Wechatpay-Nonce、Wechatpay-Signature、Wechatpay-Serial。校验时间戳格式和允许的时钟偏差。

## 服务端调用

```java
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayNotify {
  static WxPayNotifyV3Result.DecryptNotifyResult parse(WxPayService pay, String raw,
      String timestamp, String nonce, String signature, String serial) throws WxPayException {
    for (String value : new String[]{raw, timestamp, nonce, signature, serial}) {
      if (value == null || value.trim().isEmpty()) {
        throw new IllegalArgumentException("支付通知不完整");
      }
    }
    SignatureHeader header = new SignatureHeader();
    header.setTimeStamp(timestamp);
    header.setNonce(nonce);
    header.setSignature(signature);
    header.setSerial(serial);
    return pay.parseOrderNotifyV3Result(raw, header).getResult();
  }
}
```

旧版先核对返回类型。例如 4.1.0 的 `parseOrderNotifyV3Result` 接受相同参数，返回 `WxPayOrderNotifyV3Result`。使用该版本时，将示例中的导入和方法返回类型分别改为 `com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyV3Result` 和 `WxPayOrderNotifyV3Result.DecryptNotifyResult`，保留原始正文和全部签名头，再在业务模块编译、测试。

商户号在配置对象上读 `WxPayConfig.getMchId()`，在解密结果上读 `getMchid()`，注意大小写。可[查阅编译后的方法](../reference/README.md#查询实际编译的访问方法)。

不要传 null 签名头。解析后检查 tradeState 为 SUCCESS，按 mchid 和 outTradeNo 查本地订单，核对 appid、transactionId、金额 total 和币种。事务内用条件更新及交易号唯一约束保证只入账一次，可靠记录后续发货任务。

提交成功或确认同一通知已处理后返回 HTTP 204。缺头、验签失败、金额不符或事务失败时不入账，返回适当的 4xx 或 5xx，记录脱敏原因。漏单通过主动查单补偿。参见[微信支付回调说明](https://pay.wechatpay.cn/doc/v3/merchant/4012791861)。

## 验收

逐个去掉请求头，断言不会调用解析。用本地测试签名样本验证改动正文会失败。模拟金额不符、事务回滚和并发重复投递，确认同一订单只入账一次。
