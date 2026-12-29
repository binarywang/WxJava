package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.compliance.InactiveMerchantIdentityVerificationCreateResult;
import com.github.binarywang.wxpay.bean.compliance.InactiveMerchantIdentityVerificationResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 不活跃商户身份核实服务单元测试.
 */
public class InactiveMerchantIdentityServiceImplTest {

  @Test
  public void createVerificationSendsExpectedPayloadAndParsesResult() throws Exception {
    String respJson = "{\"verification_id\":\"28011678863778000000123124312\"}";
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      InactiveMerchantIdentityVerificationCreateResult result =
        service.getInactiveMerchantIdentityService().createVerification("1900000000");

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/compliance/inactive-merchant-identity-verification/merchants");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("sub_mchid").getAsString(), "1900000000");
      assertEquals(result.getVerificationId(), "28011678863778000000123124312");
    }
  }

  @Test
  public void createVerificationRejectsInvalidSubMchid() {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    for (String bad : new String[]{null, "", "  ", ".."}) {
      try {
        service.getInactiveMerchantIdentityService().createVerification(bad);
        fail("非法 subMchid 应被拒绝");
      } catch (WxPayException expected) {
        assertNotNull(expected.getMessage());
      }
    }
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientRejectsInactiveMerchantIdentityService() {
    new WxPayServiceJoddHttpImpl().getInactiveMerchantIdentityService();
  }

  @Test
  public void queryVerificationRequestsExpectedUrlAndParsesResult() throws Exception {
    String respJson = "{"
      + "\"sub_mchid\":\"1900000000\","
      + "\"verification_id\":\"28011678863778000000123124312\","
      + "\"state\":\"FAIL\","
      + "\"fail_reason\":\"MATERIALS_ABNORMAL\","
      + "\"create_time\":\"2020-01-01T00:00:00+08:00\","
      + "\"finish_time\":\"2020-01-01T00:00:00+08:00\""
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      InactiveMerchantIdentityVerificationResult result =
        service.getInactiveMerchantIdentityService().queryVerification("1900000000", "28011678863778000000123124312");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/compliance/inactive-merchant-identity-verification/merchants/1900000000/verifications/28011678863778000000123124312");
      assertEquals(result.getState(), "FAIL");
      assertEquals(result.getFailReason(), "MATERIALS_ABNORMAL");
      assertEquals(result.getSubMchid(), "1900000000");
    }

    try {
      new WxPayServiceApacheHttpImpl().getInactiveMerchantIdentityService().queryVerification("1900000000", "..");
      fail("非法 verificationId 应被拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
  }

  @Test
  public void requestLoggingMasksInactiveMerchantIdentityPathAndPayloads() throws Exception {
    String respJson = "{\"verification_id\":\"VID_SECRET_999\"}";
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> appender = new ListAppender<>();
      appender.start();
      logger.addAppender(appender);
      try {
        service.getInactiveMerchantIdentityService().createVerification("1900000000");
        service.getInactiveMerchantIdentityService().queryVerification("1900000000", "VID_SECRET_999");

        StringBuilder allLogs = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
          allLogs.append(event.getFormattedMessage()).append('\n');
        }
        String logs = allLogs.toString();
        assertTrue(logs.contains("[inactive-merchant-identity]"));
        assertFalse(logs.contains("1900000000"));
        assertFalse(logs.contains("VID_SECRET_999"));
      } finally {
        logger.detachAppender(appender);
      }
    }
  }

  protected static void configureMock(WxPayService service, String respJson,
                                      AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                                      AtomicReference<String> bodyRef) {
    WxPayConfig config = new WxPayConfig();
    config.setPublicKeyId("PUB_KEY_ID_TEST");
    config.setApiV3HttpClient(new CloseableHttpClient() {
      @Override
      protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
        methodRef.set(request.getRequestLine().getMethod());
        uriRef.set(request.getRequestLine().getUri());
        if (request instanceof HttpEntityEnclosingRequest) {
          bodyRef.set(EntityUtils.toString(((HttpEntityEnclosingRequest) request).getEntity(), StandardCharsets.UTF_8));
        }
        return new JsonResponse(200, respJson);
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
  }

  private static class JsonResponse extends BasicHttpResponse implements CloseableHttpResponse {
    JsonResponse(int statusCode, String json) {
      super(new ProtocolVersion("HTTP", 1, 1), statusCode, "OK");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
      setHeader("Content-Type", "application/json; charset=UTF-8");
    }

    @Override
    public void close() {
    }
  }
}
