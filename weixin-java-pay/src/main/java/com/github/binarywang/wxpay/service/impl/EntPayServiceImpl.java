package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.entpay.*;
import com.github.binarywang.wxpay.bean.entwxpay.EntWxEmpPayRequest;
import com.github.binarywang.wxpay.bean.request.WxPayDefaultRequest;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EntPayService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * <pre>
 *  Created by BinaryWang on 2017/12/19.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class EntPayServiceImpl implements EntPayService {
  // DER AlgorithmIdentifier for rsaEncryption (1.2.840.113549.1.1.1), with NULL parameters.
  private static final byte[] RSA_ALGORITHM_IDENTIFIER = {
    0x30, 0x0d, 0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x01, 0x05, 0x00
  };

  private static final OAEPParameterSpec BANK_OAEP_PARAMETERS =
    new OAEPParameterSpec("SHA-1", "MGF1", MGF1ParameterSpec.SHA1, PSource.PSpecified.DEFAULT);

  private final WxPayService payService;

  @Override
  public EntPayResult entPay(EntPayRequest request) throws WxPayException {
    request.checkAndSign(this.payService.getConfig());
    String url = this.payService.getPayBaseUrl() + "/mmpaymkttransfers/promotion/transfers";

    String responseContent = this.payService.post(url, request.toXML(), true);
    EntPayResult result = BaseWxPayResult.fromXML(responseContent, EntPayResult.class);
    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  @Override
  public EntPayQueryResult queryEntPay(String partnerTradeNo) throws WxPayException {
    EntPayQueryRequest request = new EntPayQueryRequest();
    request.setPartnerTradeNo(partnerTradeNo);
    request.checkAndSign(this.payService.getConfig());

    String url = this.payService.getPayBaseUrl() + "/mmpaymkttransfers/gettransferinfo";
    String responseContent = this.payService.post(url, request.toXML(), true);
    EntPayQueryResult result = BaseWxPayResult.fromXML(responseContent, EntPayQueryResult.class);
    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  @Override
  public EntPayQueryResult queryEntPay(EntPayQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询企业付款请求参数不能为空");
    }
    request.checkAndSign(this.payService.getConfig());

    String url = this.payService.getPayBaseUrl() + "/mmpaymkttransfers/gettransferinfo";
    String responseContent = this.payService.post(url, request.toXML(), true);
    EntPayQueryResult result = BaseWxPayResult.fromXML(responseContent, EntPayQueryResult.class);
    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  @Override
  public String getPublicKey() throws WxPayException {
    WxPayDefaultRequest request = new WxPayDefaultRequest();
    request.setMchId(this.payService.getConfig().getMchId());
    request.setNonceStr(String.valueOf(System.currentTimeMillis()));

    request.checkAndSign(this.payService.getConfig());

    String url = "https://fraud.mch.weixin.qq.com/risk/getpublickey";
    String responseContent = this.payService.post(url, request.toXML(), true);
    GetPublicKeyResult result = BaseWxPayResult.fromXML(responseContent, GetPublicKeyResult.class);
    result.checkResult(this.payService, request.getSignType(), true);
    return result.getPubKey();
  }

  @Override
  public EntPayBankResult payBank(EntPayBankRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("付款到银行卡请求参数不能为空");
    }
    if (StringUtils.isAnyBlank(request.getEncBankNo(), request.getEncTrueName())) {
      throw new WxPayException("收款方银行卡号和用户名不能为空");
    }
    EntPayBankRequest copy = copyBankRequest(request);
    File publicKeyFile = this.buildPublicKeyFile();
    try {
      copy.setEncBankNo(this.encryptRSA(publicKeyFile, request.getEncBankNo()));
      copy.setEncTrueName(this.encryptRSA(publicKeyFile, request.getEncTrueName()));

      copy.checkAndSign(this.payService.getConfig());

      String url = this.payService.getPayBaseUrl() + "/mmpaysptrans/pay_bank";
      String responseContent = this.payService.post(url, copy.toXML(), true);
      EntPayBankResult result = BaseWxPayResult.fromXML(responseContent, EntPayBankResult.class);
      result.checkResult(this.payService, copy.getSignType(), true);
      return result;
    } finally {
      // 使用完毕后立即删除临时公钥文件，避免运行期间临时文件堆积
      publicKeyFile.delete();
    }
  }

  private EntPayBankRequest copyBankRequest(EntPayBankRequest source) {
    EntPayBankRequest copy = new EntPayBankRequest();
    copy.setAppid(source.getAppid());
    copy.setMchId(source.getMchId());
    copy.setSubAppId(source.getSubAppId());
    copy.setSubMchId(source.getSubMchId());
    copy.setNonceStr(source.getNonceStr());
    copy.setSign(source.getSign());
    copy.setSignType(source.getSignType());
    copy.setWorkWxSign(source.getWorkWxSign());
    copy.setPartnerTradeNo(source.getPartnerTradeNo());
    copy.setEncBankNo(source.getEncBankNo());
    copy.setEncTrueName(source.getEncTrueName());
    copy.setBankCode(source.getBankCode());
    copy.setAmount(source.getAmount());
    copy.setDescription(source.getDescription());
    return copy;
  }

  @Override
  public EntPayBankQueryResult queryPayBank(String partnerTradeNo) throws WxPayException {
    if (StringUtils.isBlank(partnerTradeNo)) {
      throw new WxPayException("商户企业付款单号不能为空");
    }
    EntPayBankQueryRequest request = new EntPayBankQueryRequest();
    request.setPartnerTradeNo(partnerTradeNo);
    return this.queryPayBank(request);
  }

  @Override
  public EntPayBankQueryResult queryPayBank(EntPayBankQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询付款到银行卡请求参数不能为空");
    }
    request.checkAndSign(this.payService.getConfig());

    String url = this.payService.getPayBaseUrl() + "/mmpaysptrans/query_bank";
    String responseContent = this.payService.post(url, request.toXML(), true);
    EntPayBankQueryResult result = BaseWxPayResult.fromXML(responseContent, EntPayBankQueryResult.class);
    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  @Override
  public EntPayRedpackResult sendEnterpriseRedpack(EntPayRedpackRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("发送企业红包请求参数不能为空");
    }
    //企业微信签名,需要在请求签名之前
    request.setNonceStr(String.valueOf(System.currentTimeMillis()));
    request.setWorkWxSign(SignUtils.createEntSign(request.getActName(), request.getMchBillNo(), request.getMchId(), request.getNonceStr(), request.getReOpenid(), request.getTotalAmount(), request.getWxAppId(), payService.getConfig().getEntPayKey(), WxPayConstants.SignType.MD5));

    request.checkAndSign(this.payService.getConfig());

    String url = this.payService.getPayBaseUrl() + "/mmpaymkttransfers/sendworkwxredpack";
    String responseContent = this.payService.post(url, request.toXML(), true);
    final EntPayRedpackResult result = BaseWxPayResult.fromXML(responseContent, EntPayRedpackResult.class);

    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  @Override
  public EntPayRedpackQueryResult queryEnterpriseRedpack(EntPayRedpackQueryRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("查询企业红包请求参数不能为空");
    }
    request.checkAndSign(this.payService.getConfig());
    String url = this.payService.getPayBaseUrl() + "/mmpaymkttransfers/queryworkwxredpack";
    String responseContent = this.payService.post(url, request.toXML(), true);
    final EntPayRedpackQueryResult result = BaseWxPayResult.fromXML(responseContent, EntPayRedpackQueryResult.class);
    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  @Override
  public EntPayResult toEmpPay(EntWxEmpPayRequest request) throws WxPayException {
    if (request == null) {
      throw new WxPayException("向员工付款请求参数不能为空");
    }
    //企业微信签名,需要在请求签名之前
    request.setNonceStr(String.valueOf(System.currentTimeMillis()));
    request.setWorkWxSign(SignUtils.createEntSign(request.getAmount(), request.getAppid(), request.getDescription(),
      request.getMchId(), request.getNonceStr(), request.getOpenid(), request.getPartnerTradeNo(),
      request.getWwMsgType(), payService.getConfig().getEntPayKey(), WxPayConstants.SignType.MD5));

    request.checkAndSign(this.payService.getConfig());

    String url = this.payService.getPayBaseUrl() + "/mmpaymkttransfers/promotion/paywwsptrans2pocket";
    String responseContent = this.payService.post(url, request.toXML(), true);
    final EntPayResult result = BaseWxPayResult.fromXML(responseContent, EntPayResult.class);

    result.checkResult(this.payService, request.getSignType(), true);
    return result;
  }

  /**
   * 读取付款公钥并按照微信支付 V2 的 OAEP 规则加密字段。
   *
   * @param publicKeyFile 微信支付返回的 PEM 公钥文件，支持 PKCS#1 和 SPKI
   * @param srcString     原始银行卡号或姓名
   * @return Base64 编码的密文
   * @throws WxPayException 公钥读取或字段加密失败时
   */
  private String encryptRSA(File publicKeyFile, String srcString) throws WxPayException {
    try {
      PublicKey publicKey = loadBankPublicKey(publicKeyFile.toPath());
      Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-1AndMGF1Padding");
      cipher.init(Cipher.ENCRYPT_MODE, publicKey, BANK_OAEP_PARAMETERS);
      byte[] encrypt = cipher.doFinal(srcString.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(encrypt);
    } catch (Exception e) {
      throw new WxPayException("加密出错", e);
    }
  }

  /**
   * 读取第一个 PEM 对象，兼容微信支付默认的 PKCS#1 公钥和 SPKI 公钥。
   *
   * @param path PEM 公钥文件路径
   * @return RSA 公钥
   * @throws IOException              文件无法读取或 PEM 边界无效时
   * @throws GeneralSecurityException 公钥无法加载时
   * @throws IllegalArgumentException PEM 内容不是有效的 Base64 时
   */
  private PublicKey loadBankPublicKey(Path path) throws IOException, GeneralSecurityException {
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      String line;
      do {
        line = reader.readLine();
      } while (line != null && !line.startsWith("-----BEGIN "));

      String header = line == null ? "" : line.trim();
      boolean pkcs1 = "-----BEGIN RSA PUBLIC KEY-----".equals(header);
      if (!pkcs1 && !"-----BEGIN PUBLIC KEY-----".equals(header)) {
        throw new IOException("无效的 RSA 公钥 PEM 头");
      }
      String footer = pkcs1 ? "-----END RSA PUBLIC KEY-----" : "-----END PUBLIC KEY-----";
      StringBuilder encoded = new StringBuilder();
      while ((line = reader.readLine()) != null && !line.startsWith(footer)) {
        if (line.indexOf(':') < 0) {
          encoded.append(line);
        }
      }
      if (line == null) {
        throw new IOException("缺少 RSA 公钥 PEM 结束标记");
      }
      byte[] der = Base64.getDecoder().decode(encoded.toString().replaceAll("\\s+", ""));
      return KeyFactory.getInstance("RSA")
        .generatePublic(new X509EncodedKeySpec(pkcs1 ? wrapPkcs1PublicKey(der) : der));
    }
  }

  /**
   * 将 PKCS#1 公钥放入 JDK 所需的 SubjectPublicKeyInfo 结构。
   *
   * @param pkcs1 DER 编码的 PKCS#1 公钥
   * @return DER 编码的 SubjectPublicKeyInfo
   */
  private byte[] wrapPkcs1PublicKey(byte[] pkcs1) {
    byte[] bits = new byte[pkcs1.length + 1];
    // DER BIT STRING 的首字节是未使用的位数，整字节数据的该值为零。
    System.arraycopy(pkcs1, 0, bits, 1, pkcs1.length);

    ByteArrayOutputStream content = new ByteArrayOutputStream();
    content.write(RSA_ALGORITHM_IDENTIFIER, 0, RSA_ALGORITHM_IDENTIFIER.length);
    writeDer(content, 0x03, bits);

    ByteArrayOutputStream spki = new ByteArrayOutputStream();
    writeDer(spki, 0x30, content.toByteArray());
    return spki.toByteArray();
  }

  /**
   * 写入一个 DER 标签及其定长内容。
   *
   * @param output 编码输出
   * @param tag    单字节 DER 标签
   * @param value  待写入的内容
   */
  private void writeDer(ByteArrayOutputStream output, int tag, byte[] value) {
    output.write(tag);
    int length = value.length;
    if (length < 128) {
      output.write(length);
    } else {
      int bytes = (Integer.SIZE - Integer.numberOfLeadingZeros(length) + 7) / 8;
      output.write(0x80 | bytes);
      for (int shift = (bytes - 1) * 8; shift >= 0; shift -= 8) {
        output.write(length >>> shift);
      }
    }
    output.write(value, 0, length);
  }

  private File buildPublicKeyFile() throws WxPayException {
    try {
      String publicKeyStr = this.getPublicKey();
      Path tmpFile = Files.createTempFile("payToBank", ".pem");
      Files.write(tmpFile, publicKeyStr.getBytes(StandardCharsets.UTF_8));
      return tmpFile.toFile();
    } catch (Exception e) {
      throw new WxPayException("生成加密公钥文件时发生异常", e);
    }
  }
}
