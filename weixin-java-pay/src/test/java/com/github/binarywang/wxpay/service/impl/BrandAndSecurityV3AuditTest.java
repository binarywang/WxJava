package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentCancelRequest;
import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentRequest;
import com.github.binarywang.wxpay.bean.brandapplyment.BrandApplymentResult;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingQueryRequest;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingReceiverDeleteRequest;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingReceiverResult;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingRequest;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingResult;
import com.github.binarywang.wxpay.bean.brandprofitsharing.BrandProfitSharingReturnQueryRequest;
import com.github.binarywang.wxpay.bean.brandstore.BrandStoreBusiness;
import com.github.binarywang.wxpay.bean.brandstore.BrandStoreListResult;
import com.github.binarywang.wxpay.bean.brandstore.BrandStoreRequest;
import com.github.binarywang.wxpay.bean.merchantlimitation.MerchantLimitationResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandApplymentService;
import com.github.binarywang.wxpay.service.BrandProfitSharingService;
import com.github.binarywang.wxpay.service.BrandStoreService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.AutoUpdateCertificatesVerifier;
import com.github.binarywang.wxpay.v3.auth.PrivateKeySigner;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.auth.WxPayCredentials;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jcajce.spec.SM2ParameterSpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Provider;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 品牌入驻、品牌门店、连锁品牌分账、子商户管控与平台/国密证书（#1~#20, #89）契约及安全离线单测.
 */
public class BrandAndSecurityV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_BRAND_001";
  private static final Provider BC = new BouncyCastleProvider();

  @Test
  public void shouldHandleBrandApplymentStoreProfitSharingAndLimitationSafely() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> serialRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respJsonRef = new AtomicReference<>();

    WxPayService service = createStubService(wechatPayPair, uriRef, serialRef, bodyRef, respJsonRef);

    // #1~#4 品牌入驻：脱敏 AdminInfo、副本加密不篡改、路径防穿越与编码
    BrandApplymentService applymentService = service.getBrandApplymentService();
    BrandApplymentRequest applyReq = new BrandApplymentRequest();
    applyReq.setBusinessCode("BIZ_BRAND_001");
    BrandApplymentRequest.AdminInfo adminInfo = new BrandApplymentRequest.AdminInfo();
    adminInfo.setAdminName("林品牌管理员");
    adminInfo.setIdDocType("IDENTIFICATION_TYPE_MAINLAND_ID_CARD");
    adminInfo.setIdCardNumber("440301199103033333");
    applyReq.setAdminInfo(adminInfo);

    respJsonRef.set("{\"applyment_id\":\"900001\",\"business_code\":\"BIZ_BRAND_001\"}");
    BrandApplymentResult applyRes = applymentService.createApplyment(applyReq);
    assertEquals(applyRes.getApplymentId(), "900001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/applyments");
    assertEquals(serialRef.get(), PUBLIC_KEY_ID);
    JsonObject applyBody = GSON.fromJson(bodyRef.get(), JsonObject.class);
    assertEquals(RsaCryptoUtil.decryptOAEP(
      applyBody.getAsJsonObject("admin_info").get("admin_name").getAsString(),
      wechatPayPair.getPrivate()), "林品牌管理员");
    assertEquals(applyReq.getAdminInfo().getAdminName(), "林品牌管理员");
    assertFalse(applyReq.toString().contains("林品牌管理员"));
    assertFalse(applyReq.toString().contains("440301199103033333"));
    assertFalse(adminInfo.toString().contains("林品牌管理员"));
    assertFalse(adminInfo.toString().contains("440301199103033333"));

    applymentService.queryApplymentByBusinessCode("BIZ 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/applyments/business-code/BIZ%20001");
    applymentService.queryApplymentByApplymentId("900 001");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/applyments/applyment-id/900%20001");

    // #5~#9 品牌门店：新增 list 列表接口（不拼 null）及 BrandStoreBusiness 脱敏
    BrandStoreService storeService = service.getBrandStoreService();
    respJsonRef.set("{\"brand_id\":\"B001\",\"offset\":0,\"limit\":20,\"total_count\":1,"
      + "\"data\":[{\"brand_id\":\"B001\",\"store_id\":\"S001\",\"store_state\":\"OPEN\"}]}");
    BrandStoreListResult storeList = storeService.list("B001", null, 0, 20);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/partner/store/brandstores?brand_id=B001&offset=0&limit=20");
    assertEquals(storeList.getTotalCount(), Integer.valueOf(1));
    assertEquals(storeList.getData().get(0).getStoreId(), "S001");

    storeService.list("B001", "OPEN", null, null);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/partner/store/brandstores?brand_id=B001&store_state=OPEN");

    for (String badPath : new String[]{"../secret", "a/..", "a\\b"}) {
      try {
        storeService.query("B001", badPath);
        fail("storeService 非法路径参数应被拒绝: " + badPath);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("storeId"));
      }
      try {
        applymentService.queryProductAuthorities(badPath);
        fail("queryProductAuthorities 非法路径参数应被拒绝: " + badPath);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("brandId"));
      }
    }

    BrandStoreBusiness business = new BrandStoreBusiness();
    business.setBusinessHours("09:00-21:00");
    business.setServicePhone("13800138999");
    assertFalse(business.toString().contains("13800138999"));
    assertTrue(business.toString().contains("09:00-21:00"));

    // #10~#18 连锁品牌分账：全部敏感 Bean 脱敏、副本加密及空白 query 条件忽略
    BrandProfitSharingService bpsService = service.getBrandProfitSharingService();
    BrandProfitSharingRequest.Receiver bpsReceiver = BrandProfitSharingRequest.Receiver.newBuilder()
      .type("PERSONAL_OPENID")
      .account("secret_bps_openid")
      .name("林分账收款人")
      .amount(100)
      .description("品牌分账")
      .build();
    BrandProfitSharingRequest bpsReq = BrandProfitSharingRequest.newBuilder()
      .brandMchId("1900000108")
      .subMchId("1900000109")
      .appid("wx123")
      .transactionId("4200000001")
      .outOrderNo("BPS_001")
      .receivers(Collections.singletonList(bpsReceiver))
      .finish(true)
      .build();

    respJsonRef.set("{\"order_id\":\"BPS_ORD_1\",\"sub_mchid\":\"1900000109\",\"receivers\":[{\"account\":\"secret_bps_openid\",\"result\":\"SUCCESS\"}]}");
    BrandProfitSharingResult bpsRes = bpsService.profitSharing(bpsReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/profitsharing/orders");
    assertEquals(bpsReq.getReceivers().get(0).getName(), "林分账收款人");
    assertFalse(bpsReq.toString().contains("林分账收款人"));
    assertFalse(bpsReq.toString().contains("secret_bps_openid"));
    assertFalse(bpsReq.toString().contains("1900000109"));
    assertFalse(bpsRes.toString().contains("secret_bps_openid"));
    assertFalse(bpsRes.toString().contains("1900000109"));

    bpsService.queryReturn(BrandProfitSharingReturnQueryRequest.newBuilder()
      .subMchId("1900000109").outReturnNo("RET_01").orderId("  ").outOrderNo("ORD 01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/brand/profitsharing/returnorders?sub_mchid=1900000109&out_return_no=RET_01&out_order_no=ORD%2001");

    BrandProfitSharingReceiverRequest addReceiverReq = BrandProfitSharingReceiverRequest.newBuilder()
      .brandMchId("1900000108").appid("wx123").type("MERCHANT_ID").account("1900000200").name("示例接收商户").relationType("SUPPLIER").build();
    assertFalse(addReceiverReq.toString().contains("1900000200"));
    assertFalse(addReceiverReq.toString().contains("示例接收商户"));

    BrandProfitSharingReceiverDeleteRequest delReceiverReq = BrandProfitSharingReceiverDeleteRequest.newBuilder()
      .brandMchId("1900000108").appid("wx123").type("MERCHANT_ID").account("1900000200").build();
    assertFalse(delReceiverReq.toString().contains("1900000200"));

    BrandProfitSharingReceiverResult receiverRes = BrandProfitSharingReceiverResult.newBuilder()
      .brandMchId("1900000108").type("MERCHANT_ID").account("1900000200").build();
    assertFalse(receiverRes.toString().contains("1900000200"));

    // #19 子商户管控情况查询
    respJsonRef.set("{\"mchid\":\"1900000109\",\"limited_functions\":[\"NO_TRANSACTION_AND_RECHARGE\"]}");
    MerchantLimitationResult limRes = service.getMerchantLimitationService().fetchLimitations("1900000109");
    assertEquals(limRes.getMchId(), "1900000109");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mch-operation-manage/merchant-limitations/sub-mchid/1900000109");

    // 统一路径防穿越与空参拦截校验
    for (String bad : new String[]{null, "", "  ", ".", ".."}) {
      try {
        applymentService.queryApplymentByBusinessCode(bad);
        fail("非法 businessCode 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("businessCode"));
      }
      try {
        storeService.query("B001", bad);
        fail("非法 storeId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("storeId"));
      }
      try {
        bpsService.queryRemainingAmount(bad);
        fail("非法 transactionId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("transactionId"));
      }
      try {
        bpsService.queryMaxRatio(bad);
        fail("非法 brandMchId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("brandMchId"));
      }
      try {
        service.getMerchantLimitationService().fetchLimitations(bad);
        fail("非法 subMchId 应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("subMchId"));
      }
    }
    try {
      applymentService.queryApplymentByBusinessCode("a/b");
      fail("非法 businessCode 斜杠应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("businessCode"));
    }
    try {
      service.getMerchantLimitationService().fetchLimitations("a/b");
      fail("非法 subMchId 斜杠应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("subMchId"));
    }

    try {
      applymentService.createApplyment(null);
      fail("createApplyment null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      storeService.create((BrandStoreRequest) null);
      fail("store.create null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      bpsService.profitSharing(null);
      fail("bps.profitSharing null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    // 日志 URL 脱敏校验
    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/brand/applyments"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/brand/profitsharing/orders"));
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/mch-operation-manage/merchant-limitations/sub-mchid/1900000109"));

    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/brand/applyments"), "[brand-applyments]");
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/brand/profitsharing/orders"), "[brand-profitsharing]");
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/mch-operation-manage/merchant-limitations/sub-mchid/1900000109"), "[mch-operation-manage]");
  }

  @Test
  public void shouldDownloadPlatformAndSm2CertificatesWithCorrectEndpoint() throws Exception {
    // #20 & #89 离线测试 RSA 与国密 SM2 凭证调用 /v3/certificates 与 /v3/certificates?algorithm_type=SM2
    KeyPairGenerator sm2Gen = KeyPairGenerator.getInstance("EC", BC);
    sm2Gen.initialize(new ECGenParameterSpec("sm2p256v1"));
    KeyPair sm2Pair = sm2Gen.generateKeyPair();

    Date notBefore = new Date(System.currentTimeMillis() - 60_000L);
    Date notAfter = new Date(System.currentTimeMillis() + 86_400_000L);
    X500Name dn = new X500Name("CN=WxPayTestSM2");
    JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
      dn, BigInteger.ONE, notBefore, notAfter, dn, sm2Pair.getPublic());
    X509Certificate cert = new org.bouncycastle.cert.jcajce.JcaX509CertificateConverter()
      .setProvider(BC)
      .getCertificate(certBuilder.build(
        new JcaContentSignerBuilder("SM3withSM2")
          .setProvider(BC)
          .build(sm2Pair.getPrivate())));

    String pem = "-----BEGIN CERTIFICATE-----\n"
      + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8)).encodeToString(cert.getEncoded())
      + "\n-----END CERTIFICATE-----\n";

    byte[] apiV3Key = "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8);
    byte[] nonce = "123456789012".getBytes(StandardCharsets.UTF_8);
    byte[] aad = "certificate".getBytes(StandardCharsets.UTF_8);
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(apiV3Key, "AES"), new GCMParameterSpec(128, nonce));
    cipher.updateAAD(aad);
    String ciphertext = Base64.getEncoder().encodeToString(cipher.doFinal(pem.getBytes(StandardCharsets.UTF_8)));

    String respJson = "{\"data\":[{\"serial_no\":\"1\",\"encrypt_certificate\":{\"algorithm\":\"AEAD_AES_256_GCM\","
      + "\"nonce\":\"123456789012\",\"associated_data\":\"certificate\",\"ciphertext\":\"" + ciphertext + "\"}}]}";

    AtomicReference<String> requestUriRef = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/v3/certificates", exchange -> {
      requestUriRef.set(exchange.getRequestURI().toString());
      byte[] body = respJson.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, body.length);
      try (OutputStream os = exchange.getResponseBody()) {
        os.write(body);
      }
    });
    server.start();
    try {
      String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
      WxPayCredentials sm2Cred = new WxPayCredentials("1900000109", new PrivateKeySigner("1", sm2Pair.getPrivate()));
      AutoUpdateCertificatesVerifier sm2Verifier = new AutoUpdateCertificatesVerifier(sm2Cred, apiV3Key, 60, baseUrl) {
        @Override
        public void customHttpClientBuilder(com.github.binarywang.wxpay.v3.WxPayV3HttpClientBuilder builder) {
          builder.withTrustedHost("127.0.0.1");
        }
      };
      assertEquals(requestUriRef.get(), "/v3/certificates?algorithm_type=SM2");
      assertNotNull(sm2Verifier.getValidCertificate());

      KeyPairGenerator rsaGen = KeyPairGenerator.getInstance("RSA");
      rsaGen.initialize(2048);
      KeyPair rsaPair = rsaGen.generateKeyPair();
      WxPayCredentials rsaCred = new WxPayCredentials("1900000109", new PrivateKeySigner("1", rsaPair.getPrivate()));
      new AutoUpdateCertificatesVerifier(rsaCred, apiV3Key, 60, baseUrl) {
        @Override
        public void customHttpClientBuilder(com.github.binarywang.wxpay.v3.WxPayV3HttpClientBuilder builder) {
          builder.withTrustedHost("127.0.0.1");
        }
      };
      assertEquals(requestUriRef.get(), "/v3/certificates");
    } finally {
      server.stop(0);
    }
  }

  private static WxPayService createStubService(KeyPair wechatPayPair,
                                                AtomicReference<String> uriRef,
                                                AtomicReference<String> serialRef,
                                                AtomicReference<String> bodyRef,
                                                AtomicReference<String> respJsonRef) {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId(PUBLIC_KEY_ID);
    config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        uriRef.set(request.getRequestLine().getUri());
        Header serial = request.getFirstHeader("Wechatpay-Serial");
        serialRef.set(serial == null ? null : serial.getValue());
        if (request instanceof HttpEntityEnclosingRequest) {
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ((HttpEntityEnclosingRequest) request).getEntity().writeTo(baos);
          bodyRef.set(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        }
        BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
        resp.setEntity(new StringEntity(respJsonRef.get() == null ? "{}" : respJsonRef.get(), ContentType.APPLICATION_JSON));
        return new CloseableResponse(resp);
      }

      @Override
      public void close() {
      }

      @Override
      public org.apache.http.params.HttpParams getParams() {
        return null;
      }

      @Override
      public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
        return null;
      }
    });
    service.setConfig(config);
    return service;
  }

  private static class CloseableResponse extends BasicHttpResponse implements CloseableHttpResponse {
    CloseableResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
