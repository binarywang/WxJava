# V3 交易账单下载

[场景索引](../business.md) · [依赖与配置](../configuration.md#pay) · `WxPayService`

调用方按已授权的直连商户选择 `WxPayService`，传入账单所属日和仅应用可写的专用临时目录。示例申请未压缩的 `ALL` 交易账单，只处理响应声明的 SHA1 摘要，按原始字节校验，避免文本解码或换行转换影响结果。

`BillImports` 由业务系统实现。在方法返回前同步解析并导入文件，用商户号、账单日和账单类型作为唯一键，在同一事务中完成去重和入库。已导入时返回 false，失败回滚并抛出异常。示例退出时会删除临时文件，异步处理需先将已校验的文件转存到受控位置。

```java
import com.github.binarywang.wxpay.bean.request.WxPayApplyTradeBillV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

class PayBill {
  interface BillImports {
    boolean importOnce(String merchant, LocalDate date, String type, Path file) throws IOException;
  }

  public static boolean load(WxPayService pay, BillImports imports, LocalDate date, Path directory)
      throws WxPayException, IOException {
    String merchant = pay.getConfig().getMchId();
    if (merchant == null || merchant.trim().isEmpty() || date == null) {
      throw new IllegalArgumentException();
    }
    WxPayApplyTradeBillV3Request request = new WxPayApplyTradeBillV3Request();
    request.setBillDate(date.toString());
    request.setBillType("ALL");
    WxPayApplyBillV3Result bill = pay.applyTradeBill(request);
    if (bill == null || bill.getDownloadUrl() == null || bill.getDownloadUrl().trim().isEmpty()
        || !"SHA1".equalsIgnoreCase(bill.getHashType()) || bill.getHashValue() == null
        || !bill.getHashValue().matches("[0-9a-fA-F]{40}")) {
      return false;
    }
    MessageDigest digest;
    try {
      digest = MessageDigest.getInstance("SHA-1");
    } catch (NoSuchAlgorithmException e) {
      throw new IOException(e);
    }
    Path file = Files.createTempFile(directory, "trade-", ".tmp");
    try (Closeable cleanup = () -> Files.deleteIfExists(file)) {
      try (InputStream in = pay.downloadBill(bill.getDownloadUrl());
           OutputStream out = Files.newOutputStream(file)) {
        if (in == null) {
          return false;
        }
        byte[] buffer = new byte[8192];
        int count;
        while ((count = in.read(buffer)) != -1) {
          digest.update(buffer, 0, count);
          out.write(buffer, 0, count);
        }
      }
      StringBuilder hex = new StringBuilder();
      for (byte value : digest.digest()) {
        hex.append(String.format("%02x", value & 255));
      }
      return Files.size(file) > 0 && bill.getHashValue().equalsIgnoreCase(hex.toString())
          && imports.importOnce(merchant, date, "ALL", file);
    }
  }
}
```

- `false` 表示未新增导入，可能是申请信息不完整、下载内容无效或重复账单。生产系统应分别计数，禁止记录下载地址、账单明细或商户配置。
- 当前默认 Apache HttpClient 4 下载流需要关闭。当前 [Jodd 实现](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/service/impl/WxPayServiceJoddHttpImpl.java) 的 `downloadV3` 返回 null。使用旧版本时先确认同时支持 `applyTradeBill` 和 `downloadBill(String)`。
- 如改为 GZIP，按[响应类说明](../../../weixin-java-pay/src/main/java/com/github/binarywang/wxpay/bean/result/WxPayApplyBillV3Result.java)解压后校验原始账单。实际业务还需设置下载超时和临时目录容量限制。

## 验收

按[账单离线评测](../evaluation.md#v3-交易账单下载)模拟分段下载、空文件、摘要不符、下载中断和导入失败，确认流已关闭，仅删除本次文件。重复处理同一账单只入库一次，不同商户和日期独立处理。
