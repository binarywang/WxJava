# 微信支付 V3 只读分账查询

[接入准备](../README.md) · [单账号配置](../configuration.md#pay) · [ProfitSharingService](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/ProfitSharingService.java)

适用于境内普通商户已有分账单，查询单据处理进度。先按登录用户、当前商户和本地记录授权。查找商户分账单号 `out_order_no` 和微信支付订单号 `transaction_id`，不要把原商户支付订单号 `out_trade_no` 或微信分账单号 `order_id` 填到第一个参数。只有支付订单时先定位具体分账单。服务商请核对带 `subMchId` 的重载和子商户归属。

## 服务端调用

以下参数来自已授权记录。SDK 将两个标识拼入请求地址，示例按本地编号策略限制字符和长度。接入时核对已有编号规则。

```java
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PaySharingQuery {
  static String query(WxPayService pay, String sharingNo, String transactionId, String orderId) throws WxPayException {
    if (sharingNo == null || !sharingNo.matches("[a-zA-Z0-9_@*|-]{1,64}")
        || transactionId == null || !transactionId.matches("[0-9]{1,64}")) {
      throw new IllegalArgumentException("分账单号或交易号无效");
    }
    ProfitSharingV3Result row = pay.getProfitSharingService().profitSharingQueryV3(sharingNo, transactionId);
    if (row == null || !sharingNo.equals(row.getOutOrderNo()) || !transactionId.equals(row.getTransactionId())
        || (row.getSubMchId() != null && !row.getSubMchId().trim().isEmpty())
        || row.getOrderId() == null || row.getOrderId().trim().isEmpty()
        || (orderId != null && !orderId.equals(row.getOrderId()))) {
      throw new WxPayException("分账查询结果与原记录不符");
    }
    String state = row.getState();
    if ("PROCESSING".equals(state) || "FINISHED".equals(state)) {
      return state;
    }
    throw new WxPayException("分账单状态待核实");
  }
}
```

[查询模板](../templates/pay-profit-sharing-query/PaySharingQueryService.java)仅返回单据状态。已有微信分账单号时传入核对，尚未取得时传 `null`。按用户和单据限流，查询超时保留待核实状态。判断各接收方结果时还需在服务端核对 [receivers 中的 result](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/bean/profitsharing/result/ProfitSharingV3Result.java)，不要向调用方返回完整账户信息。

## 验收

运行[离线测试](../templates/pay-profit-sharing-query/PaySharingQueryTest.java)。未授权不查询，客户端传入的交易号不能覆盖本地值。模拟处理中、整单完成但有接收方关闭、串单、未知状态和 SDK 异常。只读查询不重新下单、不发起分账、不改账。
