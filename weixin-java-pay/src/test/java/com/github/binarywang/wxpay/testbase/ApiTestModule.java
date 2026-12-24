package com.github.binarywang.wxpay.testbase;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.github.binarywang.wxpay.util.SignUtils;
import com.github.binarywang.wxpay.v3.auth.Verifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.inject.Binder;
import com.google.inject.Module;
import com.thoughtworks.xstream.XStream;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.xml.XStreamInitializer;
import org.apache.http.impl.client.CloseableHttpClient;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.Security;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;

/**
 * The type Api test module.
 */
public class ApiTestModule implements Module {
  private final Logger log = LoggerFactory.getLogger(this.getClass());
  private static final String TEST_CONFIG_XML = "test-config.xml";
  public static final String MOCK_APP_ID = "wxmock1234567890ab";
  public static final String MOCK_MCH_ID = "1900000109";
  public static final String MOCK_MCH_KEY = "0123456789abcdef0123456789abcdef";
  public static final String MOCK_API_V3_KEY = "0123456789abcdef0123456789abcdef";
  public static final String MOCK_OPENID = "oUpF8uMuAJO_M2pxb1Q9zNjWeS6o";

  private static volatile MockWeixinServer sharedMockServer;
  private static volatile KeyPair merchantKeyPair;
  private static volatile X509Certificate merchantCert;
  private static volatile byte[] merchantP12Bytes;
  private static volatile String merchantPrivateKeyPem;
  private static volatile String merchantCertPem;
  private static volatile KeyPair platformKeyPair;
  private static volatile X509Certificate platformCert;
  private static volatile String platformCertSerial;
  private static volatile String platformCertPem;

  static {
    if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
      Security.addProvider(new BouncyCastleProvider());
    }
  }

  public static MockWeixinServer getMockServer() {
    return sharedMockServer;
  }

  public static synchronized MockWeixinServer getOrStartMockServer() throws IOException {
    ensureCryptoMaterial();
    if (sharedMockServer != null) {
      return sharedMockServer;
    }
    MockWeixinServer mockServer = new MockWeixinServer().start();
    Runtime.getRuntime().addShutdownHook(new Thread(mockServer::close));

    mockServer.stubHandler("/v3/certificates", req -> {
      try {
        String nonce = "mocknonce123";
        String aad = "certificate";
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        SecretKeySpec keySpec = new SecretKeySpec(MOCK_API_V3_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
        cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
        byte[] encrypted = cipher.doFinal(platformCertPem.getBytes(StandardCharsets.UTF_8));

        JsonObject encCert = new JsonObject();
        encCert.addProperty("algorithm", "AEAD_AES_256_GCM");
        encCert.addProperty("nonce", nonce);
        encCert.addProperty("associated_data", aad);
        encCert.addProperty("ciphertext", Base64.getEncoder().encodeToString(encrypted));

        JsonObject item = new JsonObject();
        item.addProperty("serial_no", platformCertSerial);
        item.addProperty("effective_time", "2020-01-01T00:00:00+08:00");
        item.addProperty("expire_time", "2036-01-01T00:00:00+08:00");
        item.add("encrypt_certificate", encCert);

        JsonObject root = new JsonObject();
        com.google.gson.JsonArray data = new com.google.gson.JsonArray();
        data.add(item);
        root.add("data", data);
        return signedV3Json(200, root.toString());
      } catch (Exception e) {
        throw new WxRuntimeException("Failed to build mock /v3/certificates response", e);
      }
    });

    // CustomizedWxPayConfigTest expects PARAM_ERROR on /v3/pay/transactions/id/a
    mockServer.stubHandler("/v3/pay/transactions/id/a", req ->
      signedV3Json(400, "{\"code\":\"PARAM_ERROR\",\"message\":\"mock param error\"}"));

    mockServer.stubHandler("/pay/unifiedorder", req -> {
      Map<String, String> extra = new LinkedHashMap<>();
      extra.put("trade_type", "JSAPI");
      extra.put("prepay_id", "wx_mock_prepay_id_123456");
      extra.put("code_url", "weixin://wxpay/bizpayurl?pr=mock");
      extra.put("mweb_url", "https://wx.tenpay.com/mock");
      return signedV2Xml(extra, req.getBody());
    });

    mockServer.stubHandler("/tools/shorturl", req ->
      signedV2Xml(Collections.singletonMap("short_url", "https://w.url.cn/s/mock"), req.getBody()));

    mockServer.stubHandler("/tools/authcodetoopenid", req ->
      signedV2Xml(Collections.singletonMap("openid", MOCK_OPENID), req.getBody()));

    mockServer.stubHandler("/risk/getpublickey", req ->
      signedV2Xml(Collections.singletonMap("pub_key", toPem("PUBLIC KEY", platformKeyPair.getPublic().getEncoded())), req.getBody()));

    mockServer.stubHandler("/pay/downloadbill", req -> {
      String reqBody = req.getBody() != null ? req.getBody() : "";
      String csv = buildMockBillCsv(reqBody);
      byte[] bytes = reqBody.contains("GZIP") ? gzipBytes(csv.getBytes(StandardCharsets.UTF_8)) : csv.getBytes(StandardCharsets.UTF_8);
      return new MockWeixinServer.MockResponse(200, "text/plain; charset=UTF-8", bytes);
    });

    mockServer.stubHandler("/pay/downloadfundflow", req -> {
      String reqBody = req.getBody() != null ? req.getBody() : "";
      String csv = "记账时间,微信支付业务单号,资金流水单号,业务名称,业务类型,收支类型,收支金额(元),账户结余(元),资金变更提交申请人,备注,业务凭证号\n" +
        "`2018-02-01 04:21:23,`50000305742018020103387128253,`1900009231201802015884652186,`退款,`退款,`支出,`0.02,`0.17,`system,`缺货,`REF4200000068201801293084726067\n" +
        "资金流水总笔数,收入笔数,收入金额,支出笔数,支出金额\n" +
        "`20.0,`17.0,`0.35,`3.0,`0.18\n";
      byte[] bytes = reqBody.contains("GZIP") ? gzipBytes(csv.getBytes(StandardCharsets.UTF_8)) : csv.getBytes(StandardCharsets.UTF_8);
      return new MockWeixinServer.MockResponse(200, "text/plain; charset=UTF-8", bytes);
    });

    mockServer.stubHandler("/pay/profitsharingquery", req ->
      signedV2Xml(Collections.singletonMap("receivers", "[]"), req.getBody()));

    mockServer.setDefaultHandler(req -> {
      String path = req.getPath();
      if (path != null && path.contains("getsignkey")) {
        return signedV2Xml(Collections.singletonMap("sandbox_signkey", MOCK_MCH_KEY), req.getBody());
      }
      if (path != null && (path.contains("batchquerycomment") || path.contains("/v3/billdownload/"))) {
        return new MockWeixinServer.MockResponse(200, "text/plain; charset=UTF-8", "mock_bill_data\n".getBytes(StandardCharsets.UTF_8));
      }
      if (path != null && (path.startsWith("/v3/") || path.contains("/v3/"))) {
        if (path.endsWith("/bill/tradebill") || path.endsWith("/bill/fundflowbill") || path.endsWith("/bill/sub-merchant-fundflowbill")) {
          return signedV3Json(200, "{\"download_url\":\"" + mockServer.getBaseUrl() + "/v3/billdownload/file\",\"hash_type\":\"SHA1\",\"hash_value\":\"0000\"}");
        }
        if (path.contains("/subscription-billing/")) {
          if (path.endsWith("/cancel")) {
            return signedV3Json(200, "{\"subscription_id\":\"sub_mock_001\",\"status\":\"CANCELLED\"}");
          }
          return signedV3Json(200, "{\"subscription_id\":\"sub_mock_001\",\"status\":\"SCHEDULED\",\"transaction_id\":\"tx_mock_001\",\"total_count\":1}");
        }
        if (path.contains("transactions")) {
          return signedV3Json(200, "{\"prepay_id\":\"wx_mock_prepay_id_123456\",\"code_url\":\"weixin://wxpay/bizpayurl?pr=mock\"}");
        }
        if (path.contains("profitsharing")) {
          return signedV3Json(200, "{\"receivers\":[]}");
        }
        if (path.contains("/merchant-service/complaints-v2")) {
          return signedV3Json(200, "{\"data\":[]}");
        }
        if (path.contains("/partner-transfer/batches/") && path.contains("/details/")) {
          try {
            String encryptedUserName = RsaCryptoUtil.encryptOAEP("张三", merchantCert);
            JsonObject detail = new JsonObject();
            detail.addProperty("username", encryptedUserName);
            return signedV3Json(200, detail.toString());
          } catch (Exception e) {
            throw new WxRuntimeException("Failed to encrypt mock username", e);
          }
        }
        return signedV3Json(200, "{}");
      }
      return signedV2Xml(new LinkedHashMap<>(), req.getBody());
    });

    sharedMockServer = mockServer;
    return mockServer;
  }

  public static MockWeixinServer.MockResponse signedV3Json(int status, String json) {
    try {
      ensureCryptoMaterial();
      String timestamp = String.valueOf(System.currentTimeMillis() / 1000L);
      String nonce = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
      String message = timestamp + "\n" + nonce + "\n" + json + "\n";
      Signature sig = Signature.getInstance("SHA256withRSA");
      sig.initSign(platformKeyPair.getPrivate());
      sig.update(message.getBytes(StandardCharsets.UTF_8));
      String signature = Base64.getEncoder().encodeToString(sig.sign());

      return MockWeixinServer.MockResponse.json(status, json)
        .withHeader("Wechatpay-Serial", platformCertSerial)
        .withHeader("Wechatpay-TimeStamp", timestamp)
        .withHeader("Wechatpay-Nonce", nonce)
        .withHeader("Wechatpay-Signature", signature)
        .withHeader("Wechatpay-Signature-Type", "WECHATPAY2-SHA256-RSA2048");
    } catch (Exception e) {
      throw new WxRuntimeException("Failed to sign mock V3 response", e);
    }
  }

  public static MockWeixinServer.MockResponse signedV2Xml(Map<String, String> extraFields, String reqBody) {
    Map<String, String> map = new LinkedHashMap<>();
    map.put("return_code", "SUCCESS");
    map.put("return_msg", "OK");
    map.put("result_code", "SUCCESS");
    map.put("appid", MOCK_APP_ID);
    map.put("mch_id", MOCK_MCH_ID);
    map.put("nonce_str", "mocknonce123456");
    if (extraFields != null) {
      map.putAll(extraFields);
    }
    String signType = (reqBody != null && reqBody.contains("HMAC-SHA256"))
      ? WxPayConstants.SignType.HMAC_SHA256
      : WxPayConstants.SignType.MD5;
    String sign = SignUtils.createSign(map, signType, MOCK_MCH_KEY, new String[0]);
    map.put("sign", sign);

    StringBuilder sb = new StringBuilder("<xml>");
    for (Map.Entry<String, String> entry : map.entrySet()) {
      sb.append("<").append(entry.getKey()).append("><![CDATA[")
        .append(entry.getValue()).append("]]></").append(entry.getKey()).append(">");
    }
    sb.append("</xml>");
    return new MockWeixinServer.MockResponse(200, "application/xml; charset=UTF-8", sb.toString().getBytes(StandardCharsets.UTF_8));
  }

  public static XmlWxPayConfig createMockConfig() {
    try {
      MockWeixinServer mockServer = getOrStartMockServer();
      MockXmlWxPayConfig config = new MockXmlWxPayConfig(mockServer);
      config.setAppId(MOCK_APP_ID);
      config.setMchId(MOCK_MCH_ID);
      config.setMchKey(MOCK_MCH_KEY);
      config.setApiV3Key(MOCK_API_V3_KEY);
      config.setOpenid(MOCK_OPENID);
      config.setNotifyUrl("https://localhost/notify");
      config.setKeyContent(merchantP12Bytes);
      config.setPrivateKeyString(merchantPrivateKeyPem);
      config.setPrivateCertString(merchantCertPem);
      config.setCertSerialNo(merchantCert.getSerialNumber().toString(16).toUpperCase());
      config.setFullPublicKeyModel(false);
      config.setServiceId("00004000000000161477738910000000");
      config.setPayScoreNotifyUrl("https://localhost/notify");
      config.setPayScorePermissionNotifyUrl("https://localhost/notify");
      config.setApiHostUrl(mockServer.getBaseUrl());
      config.setIfSaveApiData(true);
      return config;
    } catch (Exception e) {
      throw new WxRuntimeException("初始化微信支付Mock配置失败", e);
    }
  }

  public static String getMerchantPrivateKeyPem() {
    ensureCryptoMaterial();
    return merchantPrivateKeyPem;
  }

  public static String getMerchantCertPem() {
    ensureCryptoMaterial();
    return merchantCertPem;
  }

  public static String getPlatformCertPem() {
    ensureCryptoMaterial();
    return platformCertPem;
  }

  public static String getPlatformCertSerial() {
    ensureCryptoMaterial();
    return platformCertSerial;
  }

  public static String signV3Message(String message) {
    try {
      ensureCryptoMaterial();
      Signature sig = Signature.getInstance("SHA256withRSA");
      sig.initSign(platformKeyPair.getPrivate());
      sig.update(message.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(sig.sign());
    } catch (Exception e) {
      throw new WxRuntimeException("Failed to sign mock V3 message", e);
    }
  }

  public static String buildEncryptedV3Notify(String associatedData, String plainJson) {
    try {
      String nonce = "mocknonce123";
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      SecretKeySpec keySpec = new SecretKeySpec(MOCK_API_V3_KEY.getBytes(StandardCharsets.UTF_8), "AES");
      cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8)));
      if (associatedData != null) {
        cipher.updateAAD(associatedData.getBytes(StandardCharsets.UTF_8));
      }
      byte[] encrypted = cipher.doFinal(plainJson.getBytes(StandardCharsets.UTF_8));

      JsonObject resource = new JsonObject();
      resource.addProperty("algorithm", "AEAD_AES_256_GCM");
      resource.addProperty("ciphertext", Base64.getEncoder().encodeToString(encrypted));
      resource.addProperty("associated_data", associatedData);
      resource.addProperty("nonce", nonce);
      resource.addProperty("original_type", "transaction");

      JsonObject root = new JsonObject();
      root.addProperty("id", "EV-MOCK-0001");
      root.addProperty("create_time", "2024-01-01T00:00:00+08:00");
      root.addProperty("resource_type", "encrypt-resource");
      root.addProperty("event_type", "TRANSACTION.SUCCESS");
      root.addProperty("summary", "mock notify");
      root.add("resource", resource);
      return root.toString();
    } catch (Exception e) {
      throw new WxRuntimeException("Failed to encrypt mock V3 notify", e);
    }
  }

  private static String buildMockBillCsv(String reqBody) {
    if (reqBody.contains("RECHARGE_REFUND")) {
      return "交易时间,公众账号ID,商户号,子商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,退款申请时间,退款成功时间,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,返还手续费,费率,订单金额,申请退款金额\n" +
        "`2019-07-23 20:53:36,`wxmock,`1900000109,`0,`,`tx1,`out1,`open1,`JSAPI,`REFUND,`CFT,`CNY,`0.00,`0.00,`2019-07-23 20:53:36,`2019-07-23 20:53:40,`rf1,`orf1,`0.01,`0.00,`ORIGINAL,`SUCCESS,`item,`att,`0.00000,`0.60%,`0.00,`0.01\n" +
        "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
        "`1,`0.00,`0.01,`0.00,`0.00000,`0.00,`0.01";
    }
    if (reqBody.contains("<bill_type><![CDATA[REFUND]]>") || reqBody.contains("<bill_type>REFUND</bill_type>")) {
      return "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,退款申请时间,退款成功时间,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率,订单金额,申请退款金额,费率备注\n" +
        "`2019-07-23 20:53:36,`wxmock,`1900000109,`0,`,`tx1,`out1,`open1,`JSAPI,`REFUND,`CFT,`CNY,`0.00,`0.00,`2019-07-23 20:53:36,`2019-07-23 20:53:40,`rf1,`orf1,`0.01,`0.00,`ORIGINAL,`SUCCESS,`item,`att,`0.00000,`0.60%,`0.00,`0.01,`\n" +
        "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
        "`1,`0.00,`0.01,`0.00,`0.00000,`0.00,`0.01";
    }
    if (reqBody.contains("SUCCESS")) {
      return "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,商品名称,商户数据包,手续费,费率,订单金额,费率备注\n" +
        "`2019-07-23 18:46:41,`wxmock,`1900000109,`0,`,`tx1,`out1,`open1,`JSAPI,`SUCCESS,`CFT,`CNY,`0.01,`0.00,`item,`att,`0.00000,`0.60%,`0.01,`\n" +
        "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
        "`1,`0.01,`0.00,`0.00,`0.00000,`0.01,`0.00";
    }
    return "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率,订单金额,申请退款金额,费率备注\n" +
      "`2019-07-25 08:35:41,`wxmock,`1900000109,`0,`,`tx1,`out1,`open1,`JSAPI,`SUCCESS,`PSBC_DEBIT,`CNY,`6.00,`0.00,`0,`0,`0.00,`0.00,`,`,`item,`att,`0.04000,`0.60%,`6.00,`0.00,`\n" +
      "总交易单数,应结订单总金额,退款总金额,充值券退款总金额,手续费总金额,订单总金额,申请退款总金额\n" +
      "`1,`6.00,`0.00,`0.00,`0.04000,`6.00,`0.00\n";
  }

  private static byte[] gzipBytes(byte[] raw) {
    try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
         GZIPOutputStream gzos = new GZIPOutputStream(baos)) {
      gzos.write(raw);
      gzos.finish();
      return baos.toByteArray();
    } catch (IOException e) {
      throw new WxRuntimeException("Failed to gzip mock response", e);
    }
  }

  private static synchronized void ensureCryptoMaterial() {
    if (platformCert != null) {
      return;
    }
    try {
      KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
      kpg.initialize(2048);

      merchantKeyPair = kpg.generateKeyPair();
      BigInteger merchantSerial = new BigInteger("1122334455667788", 16);
      merchantCert = generateSelfSignedCert(merchantKeyPair, "CN=WxPayMockMerchant", merchantSerial);
      merchantPrivateKeyPem = toPem("PRIVATE KEY", merchantKeyPair.getPrivate().getEncoded());
      merchantCertPem = toPem("CERTIFICATE", merchantCert.getEncoded());

      KeyStore ks = KeyStore.getInstance("PKCS12");
      ks.load(null, null);
      ks.setKeyEntry("1", merchantKeyPair.getPrivate(), MOCK_MCH_ID.toCharArray(), new Certificate[]{merchantCert});
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ks.store(baos, MOCK_MCH_ID.toCharArray());
      merchantP12Bytes = baos.toByteArray();

      platformKeyPair = kpg.generateKeyPair();
      platformCertSerial = "9988776655443322";
      platformCert = generateSelfSignedCert(platformKeyPair, "CN=WxPayMockPlatform", new BigInteger(platformCertSerial, 16));
      platformCertPem = toPem("CERTIFICATE", platformCert.getEncoded());
    } catch (Exception e) {
      throw new WxRuntimeException("Failed to generate mock RSA keys/certificates", e);
    }
  }

  private static X509Certificate generateSelfSignedCert(KeyPair kp, String dn, BigInteger serial) throws Exception {
    long now = System.currentTimeMillis();
    Date from = new Date(now - 24L * 3600L * 1000L);
    Date to = new Date(now + 3650L * 24L * 3600L * 1000L);
    X500Name owner = new X500Name(dn);
    JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(owner, serial, from, to, owner, kp.getPublic());
    ContentSigner signer = new JcaContentSignerBuilder("SHA256WithRSA").setProvider("BC").build(kp.getPrivate());
    return new JcaX509CertificateConverter().setProvider("BC").getCertificate(builder.build(signer));
  }

  private static String toPem(String type, byte[] encoded) {
    String b64 = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8)).encodeToString(encoded);
    return "-----BEGIN " + type + "-----\n" + b64 + "\n-----END " + type + "-----\n";
  }

  public static class MockXmlWxPayConfig extends XmlWxPayConfig {
    private final MockWeixinServer mockServer;
    private volatile CloseableHttpClient redirectingHttpClient;
    private volatile CloseableHttpClient redirectingSslHttpClient;
    private volatile CloseableHttpClient redirectingApiV3HttpClient;

    public MockXmlWxPayConfig(MockWeixinServer mockServer) {
      this.mockServer = mockServer;
    }

    @Override
    public Verifier getVerifier() {
      Verifier verifier = super.getVerifier();
      if (verifier == null) {
        try {
          initApiV3HttpClient();
          verifier = super.getVerifier();
        } catch (WxPayException e) {
          throw new WxRuntimeException("Failed to lazily initialize V3 verifier", e);
        }
      }
      return verifier;
    }

    @Override
    public CloseableHttpClient getHttpClient() {
      if (this.redirectingHttpClient != null) {
        return this.redirectingHttpClient;
      }
      CloseableHttpClient delegate = super.getHttpClient();
      if (delegate != null) {
        this.redirectingHttpClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
        return this.redirectingHttpClient;
      }
      return null;
    }

    @Override
    public CloseableHttpClient initHttpClient() throws WxPayException {
      CloseableHttpClient delegate = super.initHttpClient();
      this.redirectingHttpClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
      return this.redirectingHttpClient;
    }

    @Override
    public CloseableHttpClient getSslHttpClient() {
      if (this.redirectingSslHttpClient != null) {
        return this.redirectingSslHttpClient;
      }
      CloseableHttpClient delegate = super.getSslHttpClient();
      if (delegate != null) {
        this.redirectingSslHttpClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
        return this.redirectingSslHttpClient;
      }
      return null;
    }

    @Override
    public CloseableHttpClient initSslHttpClient() throws WxPayException {
      CloseableHttpClient delegate = super.initSslHttpClient();
      this.redirectingSslHttpClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
      return this.redirectingSslHttpClient;
    }

    @Override
    public CloseableHttpClient getApiV3HttpClient() {
      if (this.redirectingApiV3HttpClient != null) {
        return this.redirectingApiV3HttpClient;
      }
      CloseableHttpClient delegate = super.getApiV3HttpClient();
      if (delegate != null) {
        this.redirectingApiV3HttpClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
        return this.redirectingApiV3HttpClient;
      }
      return null;
    }

    @Override
    public CloseableHttpClient initApiV3HttpClient() throws WxPayException {
      CloseableHttpClient delegate = super.initApiV3HttpClient();
      this.redirectingApiV3HttpClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
      return this.redirectingApiV3HttpClient;
    }
  }

  @Override
  public void configure(Binder binder) {
    try {
      XmlWxPayConfig config;
      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException("测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          config = this.fromXml(XmlWxPayConfig.class, inputStream);
          config.setIfSaveApiData(true);
        }
      } else {
        config = createMockConfig();
      }
      WxPayService wxService = new WxPayServiceImpl();
      wxService.setConfig(config);

      binder.bind(WxPayService.class).toInstance(wxService);
      binder.bind(WxPayConfig.class).toInstance(config);
    } catch (IOException e) {
      this.log.error(e.getMessage(), e);
      throw new WxRuntimeException("初始化微信支付测试模块失败", e);
    }
  }

  @SuppressWarnings("unchecked")
  private <T> T fromXml(Class<T> clazz, InputStream is) {
    XStream xstream = XStreamInitializer.getInstance();
    xstream.alias("xml", clazz);
    xstream.processAnnotations(clazz);
    return (T) xstream.fromXML(is);
  }

}
