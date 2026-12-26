# 新版商家转账

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

适用于新版单笔转账。先确认商户开通的转账场景和授权方式。仅在业务审批通过后，由服务端构造请求，保存唯一商户单号、对应应用的收款人、整数分金额、场景及所需报备信息。

```java
import com.github.binarywang.wxpay.bean.transfer.TransferBillsGetResult;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsRequest;
import com.github.binarywang.wxpay.bean.transfer.TransferBillsResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;

class PayTransfer {
  static TransferBillsResult submit(WxPayService pay, TransferBillsRequest approved) throws WxPayException {
    return pay.getTransferService().transferBills(approved);
  }

  static TransferBillsGetResult query(WxPayService pay, String outBillNo) throws WxPayException {
    return pay.getTransferService().getBillsByOutBillNo(outBillNo);
  }
}
```

按[新版转账说明](../../NEW_TRANSFER_API_USAGE.md)区分用户确认与授权后转账。提交超时按原单号查询，等待确认不算到账。只在核对收款方、金额与终态后更新账务。

## 验收

仅 Mock 调用。覆盖审批拒绝、超时查原单、等待确认、终态重复到达。确认没有新建第二笔转账。
