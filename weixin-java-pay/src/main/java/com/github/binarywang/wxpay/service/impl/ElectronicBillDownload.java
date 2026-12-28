package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.merchanttransfer.ElectronicBillResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.util.Sm2Provider;
import com.google.common.io.ByteStreams;
import me.chanjar.weixin.common.error.WxRuntimeException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** 转账电子回单使用查单返回的原始下载地址和文件摘要。 */
final class ElectronicBillDownload {
  private ElectronicBillDownload() {
  }

  static void save(WxPayService pay, ElectronicBillResult bill, File target) throws IOException, WxPayException {
    if (bill == null || target == null || !"FINISHED".equals(bill.getSignatureStatus())
      || StringUtils.isAnyBlank(bill.getDownloadUrl(), bill.getHashType(), bill.getHashValue())) {
      throw new WxPayException("请提供生成完成的电子回单、下载地址、摘要及目标文件");
    }
    String url = bill.getDownloadUrl();
    checkUrl(url);
    MessageDigest digest = newDigest(bill.getHashType());
    String expected = bill.getHashValue();
    if (expected.length() != digest.getDigestLength() * 2 || !expected.matches("[0-9a-fA-F]+")) {
      throw new WxPayException("电子回单摘要格式无效");
    }
    Path destination = target.toPath().toAbsolutePath();
    Path temp = Files.createTempFile(destination.getParent(), ".wx-receipt-", ".tmp");
    try {
      try (DigestInputStream input = new DigestInputStream(pay.downloadV3(url), digest);
           OutputStream output = Files.newOutputStream(temp)) {
        long size = ByteStreams.copy(input, output);
        if (size == 0 || !expected.equalsIgnoreCase(Hex.encodeHexString(digest.digest()))) {
          throw new WxPayException("电子回单为空或摘要不一致");
        }
      }
      Files.move(temp, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(temp);
    }
  }

  private static MessageDigest newDigest(String type) throws WxPayException {
    try {
      switch (type.toUpperCase(Locale.ROOT)) {
        case "SHA256":
          return MessageDigest.getInstance("SHA-256");
        case "SM3":
          return MessageDigest.getInstance("SM3", Sm2Provider.get());
        case "SHA1":
          return MessageDigest.getInstance("SHA-1");
        default:
          throw new WxPayException("不支持的电子回单摘要类型");
      }
    } catch (NoSuchAlgorithmException | WxRuntimeException e) {
      throw new WxPayException("电子回单摘要算法不可用", e);
    }
  }

  private static void checkUrl(String url) throws WxPayException {
    // 域名、路径和参数可能变化，只校验微信支付域名和传输协议，不重新拼接带签名参数的地址。
    try {
      URI uri = new URI(url);
      if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
        && uri.getHost().toLowerCase(Locale.ROOT).endsWith(".mch.weixin.qq.com")
        && (uri.getPort() == -1 || uri.getPort() == 443) && uri.getUserInfo() == null && uri.getFragment() == null) {
        return;
      }
    } catch (URISyntaxException e) {
      // 原始异常含临时下载参数。
      throw new WxPayException("电子回单下载地址格式无效");
    }
    throw new WxPayException("电子回单下载地址必须使用微信支付 HTTPS 域名");
  }
}
