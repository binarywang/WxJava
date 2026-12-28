package example;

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

public final class TradeBillAdapter {
  public static boolean load(WxPayService pay, BillImports imports, LocalDate date)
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
    Path file = Files.createTempFile(imports.directory, "trade-", ".tmp");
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
