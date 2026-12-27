# V3 交易账单下载

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

从已授权的商户配置发起对账。按账单所属日传入 yyyy-MM-dd，使用专用临时目录和全新文件名。

```java
import com.github.binarywang.wxpay.bean.request.WxPayApplyTradeBillV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

class PayBill {
  static WxPayApplyBillV3Result download(WxPayService pay, String date, Path temporary)
      throws WxPayException, IOException {
    WxPayApplyTradeBillV3Request request = new WxPayApplyTradeBillV3Request();
    request.setBillDate(date);
    request.setBillType("ALL");
    WxPayApplyBillV3Result bill = pay.applyTradeBill(request);
    try (InputStream stream = pay.downloadBill(bill.getDownloadUrl())) {
      Files.copy(stream, temporary);
    }
    return bill;
  }
}
```

只使用本次申请返回的地址。按返回的 hashType 和 hashValue 校验原始文件后再导入。失败清理临时文件，不记录下载链接或账单明细。

## 验收

模拟空账单、下载中断和校验失败，确认资源关闭且不会导入残缺数据。按商户、日期和账单类型去重。
