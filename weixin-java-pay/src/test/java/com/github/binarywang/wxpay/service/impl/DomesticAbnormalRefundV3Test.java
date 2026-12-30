package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.request.WxPayApplyAbnormalRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 国内退款发起异常退款接口单元测试.
 */
public class DomesticAbnormalRefundV3Test {
  private static final String PUBLIC_KEY_ID = "PUB_KEY_ID_0123456789ABCDEF";
  private static final String BANK_ACCOUNT = "6222020200001234567";
  private static final String REAL_NAME = "测试退款人";

  @Test
  public void applyAbnormalRefundToUserCardEncryptsSensitiveFieldsAndLogsSafely() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair wechatPayPair = generator.generateKeyPair();

    String respJson = "{"
      + "\"refund_id\":\"50000000382019052709732678859\","
      + "\"out_refund_no\":\"1217752501201407033233368018\","
      + "\"transaction_id\":\"1217752501201407033233368018\","
      + "\"out_trade_no\":\"1217752501201407033233368018\","
      + "\"channel\":\"OTHER_BANKCARD\","
      + "\"user_received_account\":\"招商银行借记卡\","
      + "\"success_time\":\"2020-12-01T16:18:12+08:00\","
      + "\"create_time\":\"2020-12-01T16:18:12+08:00\","
      + "\"status\":\"SUCCESS\","
      + "\"funds_account\":\"UNSETTLED\","
      + "\"amount\":{\"total\":100,\"refund\":100,\"payer_total\":90,\"payer_refund\":90,"
      + "\"settlement_refund\":100,\"settlement_total\":100,\"discount_refund\":10,\"currency\":\"CNY\",\"refund_fee\":10},"
      + "\"promotion_detail\":[{\"promotion_id\":\"109519\",\"scope\":\"GLOBAL\",\"type\":\"CASH\",\"amount\":5,\"refund_amount\":100}]"
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> serialRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setPublicKeyId(PUBLIC_KEY_ID);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), PUBLIC_KEY_ID));
      config.setApiV3HttpClient(new MockHttpClient(methodRef, uriRef, serialRef, bodyRef, 200, respJson));
      service.setConfig(config);

      WxPayApplyAbnormalRefundV3Request request = WxPayApplyAbnormalRefundV3Request.newBuilder()
        .refundId("50000000382019052709732678859")
        .outRefundNo("1217752501201407033233368018")
        .type("USER_BANK_CARD")
        .bankType("CMB_DEBIT")
        .bankAccount(BANK_ACCOUNT)
        .realName(REAL_NAME)
        .build();

      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> appender = new ListAppender<>();
      appender.start();
      logger.addAppender(appender);
      try {
        WxPayRefundV3Result result = service.applyAbnormalRefundV3(request);

        assertEquals(methodRef.get(), "POST");
        assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/refund/domestic/refunds/50000000382019052709732678859/apply-abnormal-refund");
        assertEquals(serialRef.get(), PUBLIC_KEY_ID);

        JsonObject json = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
        assertFalse(json.has("refund_id"));
        assertEquals(json.get("out_refund_no").getAsString(), "1217752501201407033233368018");
        assertEquals(json.get("type").getAsString(), "USER_BANK_CARD");
        assertEquals(json.get("bank_type").getAsString(), "CMB_DEBIT");
        assertNotEquals(json.get("bank_account").getAsString(), BANK_ACCOUNT);
        assertEquals(RsaCryptoUtil.decryptOAEP(json.get("bank_account").getAsString(), wechatPayPair.getPrivate()), BANK_ACCOUNT);
        assertEquals(RsaCryptoUtil.decryptOAEP(json.get("real_name").getAsString(), wechatPayPair.getPrivate()), REAL_NAME);

        // 原请求保持明文可重复调用且 toString 不泄露敏感信息
        assertEquals(request.getBankAccount(), BANK_ACCOUNT);
        assertEquals(request.getRealName(), REAL_NAME);
        assertFalse(request.toString().contains(BANK_ACCOUNT));
        assertFalse(request.toString().contains(REAL_NAME));

        assertEquals(result.getRefundId(), "50000000382019052709732678859");
        assertEquals(result.getChannel(), "OTHER_BANKCARD");
        assertEquals(result.getStatus(), "SUCCESS");
        assertEquals(result.getAmount().getRefundFee(), Integer.valueOf(10));

        StringBuilder logs = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
          logs.append(event.getFormattedMessage()).append('\n');
        }
        String logContent = logs.toString();
        assertTrue(logContent.contains("[domestic-abnormal-refund]"));
        assertFalse(logContent.contains(BANK_ACCOUNT));
        assertFalse(logContent.contains(REAL_NAME));
        assertFalse(logContent.contains("/v3/refund/domestic/refunds/"));
      } finally {
        logger.detachAppender(appender);
        appender.stop();
      }
    }
  }

  @Test
  public void applyAbnormalRefundToMerchantBankCardEncodesPathWithoutSerial() throws Exception {
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> serialRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setApiV3HttpClient(new MockHttpClient(methodRef, uriRef, serialRef, bodyRef, 200,
        "{\"refund_id\":\"ref-1\",\"status\":\"PROCESSING\"}"));
      service.setConfig(config);

      WxPayApplyAbnormalRefundV3Request request = WxPayApplyAbnormalRefundV3Request.newBuilder()
        .outRefundNo("out_ref_001")
        .type("MERCHANT_BANK_CARD")
        .build();

      WxPayRefundV3Result result = service.applyAbnormalRefundV3("ref id+1", request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/refund/domestic/refunds/ref%20id%2B1/apply-abnormal-refund");
      assertTrue(serialRef.get() == null || serialRef.get().isEmpty());
      assertEquals(result.getStatus(), "PROCESSING");
    }
  }

  @Test
  public void applyAbnormalRefundValidationAndJoddUnsupported() {
    WxPayServiceApacheHttpImpl apacheService = new WxPayServiceApacheHttpImpl();
    try {
      apacheService.applyAbnormalRefundV3("..", WxPayApplyAbnormalRefundV3Request.newBuilder()
        .outRefundNo("out_1").type("MERCHANT_BANK_CARD").build());
      fail("非法 refundId 应抛出异常");
    } catch (WxPayException e) {
      assertTrue(e.getMessage().contains("refundId"));
    }

    try {
      apacheService.applyAbnormalRefundV3("500001", WxPayApplyAbnormalRefundV3Request.newBuilder()
        .outRefundNo("out_1").type("USER_BANK_CARD").bankType("CMB").build());
      fail("缺少银行卡号或姓名应抛出异常");
    } catch (WxPayException e) {
      assertTrue(e.getMessage().contains("bankAccount"));
    }

    WxPayServiceJoddHttpImpl jodd = new WxPayServiceJoddHttpImpl();
    try {
      jodd.applyAbnormalRefundV3(new WxPayApplyAbnormalRefundV3Request());
      fail("Jodd 应抛出 UnsupportedOperationException");
    } catch (UnsupportedOperationException e) {
      assertTrue(e.getMessage().contains("Jodd"));
    }
  }

  private static class MockHttpClient extends CloseableHttpClient {
    private final AtomicReference<String> methodRef;
    private final AtomicReference<String> uriRef;
    private final AtomicReference<String> serialRef;
    private final AtomicReference<String> bodyRef;
    private final int status;
    private final String respJson;

    MockHttpClient(AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                   AtomicReference<String> serialRef, AtomicReference<String> bodyRef,
                   int status, String respJson) {
      this.methodRef = methodRef;
      this.uriRef = uriRef;
      this.serialRef = serialRef;
      this.bodyRef = bodyRef;
      this.status = status;
      this.respJson = respJson;
    }

    @Override
    protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
      methodRef.set(request.getRequestLine().getMethod());
      uriRef.set(request.getRequestLine().getUri());
      Header serial = request.getFirstHeader("Wechatpay-Serial");
      serialRef.set(serial == null ? null : serial.getValue());
      if (request instanceof HttpEntityEnclosingRequest) {
        bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
      }
      BasicHttpResponse response = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), status, "OK");
      response.setEntity(new StringEntity(respJson, "application/json", "UTF-8"));
      return new CloseableResponse(response);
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
