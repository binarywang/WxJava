package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.entpay.EntPayBankRequest;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import me.chanjar.weixin.common.util.XmlUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 企业付款到银行卡的公钥兼容性测试
 *
 * @author zhangyl
 * @since 2026-12-02
 */
public class EntPayBankEncryptionTest {
  private static final String TEST_MCH_KEY = "test-only-placeholder";

  /**
   * 验证 PKCS#1 和 SPKI 公钥均能加密付款请求的银行卡号和姓名，并在加密后签名。
   *
   * @throws Exception 生成测试密钥、提交模拟请求或解密失败时
   */
  @Test
  public void testPayBankEncryptsWithBothPublicKeyFormats() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair keyPair = generator.generateKeyPair();
    byte[] spki = keyPair.getPublic().getEncoded();
    // 2048 位 RSA 和默认公钥指数的 JDK SPKI 编码，前 24 字节是 RSA 算法和 BIT STRING 外层。
    byte[] pkcs1 = Arrays.copyOfRange(spki, 24, spki.length);

    for (String pem : Arrays.asList(toPem("RSA PUBLIC KEY", pkcs1, "\r\n"), toPem("PUBLIC KEY", spki, "\n"))) {
      AtomicReference<String> paymentXml = new AtomicReference<>();
      new EntPayServiceImpl(mockPayService(pem, paymentXml)).payBank(newBankRequest());

      Map<String, Object> fields = XmlUtils.xml2Map(paymentXml.get());
      assertThat(fields).containsEntry("mch_id", "test-merchant")
        .containsEntry("partner_trade_no", "test123456")
        .containsEntry("bank_code", "1001")
        .containsEntry("amount", "1");
      assertThat((String) fields.get("nonce_str")).isNotEmpty().hasSizeLessThanOrEqualTo(32);
      assertMd5Signature(fields);
      Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
      cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate(), OAEPParameterSpec.DEFAULT);
      byte[] bankNo = Base64.getDecoder().decode((String) fields.get("enc_bank_no"));
      byte[] trueName = Base64.getDecoder().decode((String) fields.get("enc_true_name"));
      assertThat(new String(cipher.doFinal(bankNo), StandardCharsets.UTF_8))
        .isEqualTo("1234567890123456");
      assertThat(new String(cipher.doFinal(trueName), StandardCharsets.UTF_8))
        .isEqualTo("测试收款人");
    }
  }

  /**
   * 按微信支付 V2 的签名规则，从实际发送的 XML 字段重新计算 MD5。
   *
   * @param fields 付款请求 XML 中的字段和值
   */
  private void assertMd5Signature(Map<String, Object> fields) {
    String parameters = new TreeMap<>(fields).entrySet().stream()
      .filter(field -> !"sign".equals(field.getKey()) && !"".equals(field.getValue()))
      .map(field -> field.getKey() + "=" + field.getValue())
      .collect(Collectors.joining("&"));
    String signature = DigestUtils.md5Hex(parameters + "&key=" + TEST_MCH_KEY).toUpperCase(Locale.ROOT);
    assertThat(fields.get("sign")).isEqualTo(signature);
  }

  /**
   * 验证公钥无效时保留加密异常，且不会发送付款请求。
   */
  @Test
  public void testPayBankRejectsInvalidPublicKeyBeforePosting() {
    AtomicReference<String> paymentXml = new AtomicReference<>();
    String pem = toPem("RSA PUBLIC KEY", new byte[]{0x30, 0x00}, "\n");
    EntPayServiceImpl service = new EntPayServiceImpl(mockPayService(pem, paymentXml));

    assertThatThrownBy(() -> service.payBank(newBankRequest()))
      .isInstanceOf(WxPayException.class)
      .hasMessageContaining("加密出错");
    assertThat(paymentXml.get()).isNull();
  }

  /**
   * 构造包含指定公钥的模拟微信支付服务。
   *
   * @param pem        模拟接口返回的 PEM 公钥
   * @param paymentXml 接收付款接口的请求 XML
   * @return 模拟支付服务
   */
  private WxPayServiceImpl mockPayService(String pem, AtomicReference<String> paymentXml) {
    WxPayServiceImpl service = new WxPayServiceImpl() {
      @Override
      public String post(String url, String requestStr, boolean useKey) {
        assertThat(useKey).isTrue();
        String success = "<xml><return_code>SUCCESS</return_code><result_code>SUCCESS</result_code>";
        if ("https://fraud.mch.weixin.qq.com/risk/getpublickey".equals(url)) {
          return success + "<pub_key><![CDATA[" + pem + "]]></pub_key></xml>";
        }
        assertThat(url).isEqualTo("https://api.mch.weixin.qq.com/mmpaysptrans/pay_bank");
        paymentXml.set(requestStr);
        return success + "</xml>";
      }
    };
    WxPayConfig config = new WxPayConfig();
    config.setMchId("test-merchant");
    config.setMchKey(TEST_MCH_KEY);
    service.setConfig(config);
    return service;
  }

  private EntPayBankRequest newBankRequest() {
    return EntPayBankRequest.builder()
      .partnerTradeNo("test123456")
      .bankCode("1001")
      .amount(1)
      .encBankNo("1234567890123456")
      .encTrueName("测试收款人")
      .build();
  }

  /**
   * 编码指定 PEM 类型，使用 64 字符折行。
   *
   * @param label PEM 类型
   * @param der   公钥的 DER 编码
   * @param eol   换行符
   * @return PEM 文本
   */
  private String toPem(String label, byte[] der, String eol) {
    return "-----BEGIN " + label + "-----" + eol
      + Base64.getMimeEncoder(64, eol.getBytes(StandardCharsets.US_ASCII)).encodeToString(der) + eol
      + "-----END " + label + "-----" + eol;
  }
}
