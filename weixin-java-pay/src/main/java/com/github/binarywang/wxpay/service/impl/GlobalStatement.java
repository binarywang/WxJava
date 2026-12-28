package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.auth.WxPayValidator;
import com.google.common.io.ByteStreams;
import com.google.gson.JsonObject;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** 境外对账单只对 SHA-1 的 JSON 签名，必须再核对文件内容。 */
final class GlobalStatement {
  private GlobalStatement() {
  }

  static String url(WxPayConfig config, String date, boolean institution, String subMchId) throws WxPayException {
    if (StringUtils.isBlank(config.getMchId()) || (!institution && StringUtils.isNotBlank(subMchId))) {
      throw new WxPayException("须配置商户号，且只有机构可以指定子商户号");
    }
    if (date == null || !date.matches("[0-9]{8}")) {
      throw new WxPayException("账单日期应为 yyyyMMdd");
    }
    try {
      LocalDate.parse(date, DateTimeFormatter.BASIC_ISO_DATE);
    } catch (DateTimeParseException e) {
      throw new WxPayException("账单日期无效", e);
    }
    JsonObject params = new JsonObject();
    params.addProperty("date", date);
    params.addProperty(institution ? "sp_mchid" : "mchid", config.getMchId());
    if (StringUtils.isNotBlank(subMchId)) {
      params.addProperty("sub_mchid", subMchId);
    }
    return GlobalPayUtils.baseUrl(config) + "/v3/global/statements" + GlobalPayUtils.query(params);
  }

  static void save(CloseableHttpResponse response, WxPayConfig config, File target) throws IOException, WxPayException {
    String expected;
    try {
      expected = new WxPayValidator(config.getVerifier()).validateStatement(response);
    } catch (RuntimeException e) {
      throw new WxPayException("境外对账单应答验签失败", e);
    }
    if (expected == null) {
      throw new WxPayException("境外对账单应答签名或摘要无效");
    }
    Path destination = target.toPath().toAbsolutePath();
    Path temp = Files.createTempFile(destination.getParent(), ".wx-statement-", ".tmp");
    try {
      try (DigestInputStream input = new DigestInputStream(response.getEntity().getContent(), DigestUtils.getSha1Digest());
           OutputStream output = Files.newOutputStream(temp)) {
        long size = ByteStreams.copy(input, output);
        String actual = Hex.encodeHexString(input.getMessageDigest().digest());
        if (size == 0 || !expected.equalsIgnoreCase(actual)) {
          throw new WxPayException("境外对账单文件为空或完整性校验失败");
        }
      }
      Files.move(temp, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(temp);
    }
  }
}
