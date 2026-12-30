package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.ecommerce.ApplymentsResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EcommerceService;
import com.github.binarywang.wxpay.service.WxPayService;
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
 * 平台收付通商户进件撤销申请单接口单元测试.
 */
public class EcommerceApplymentRevokeTest {

  @Test
  public void revokesApplymentByApplymentIdAndOutRequestNoOnBothClients() throws Exception {
    String respJson = "{\"applyment_id\":2000002124775691,\"out_request_no\":\"APPLYMENT_00000000001\"}";
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setApiV3HttpClient(new MockHttpClient(methodRef, uriRef, bodyRef, 200, respJson));
      service.setConfig(config);

      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> appender = new ListAppender<>();
      appender.start();
      logger.addAppender(appender);
      try {
        ApplymentsResult byId = service.getEcommerceService().revokeApplyByApplymentId("2000002124775691");
        assertEquals(methodRef.get(), "POST");
        assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/applyments/2000002124775691/revoke");
        assertEquals(bodyRef.get(), "");
        assertEquals(byId.getApplymentId(), "2000002124775691");
        assertEquals(byId.getOutRequestNo(), "APPLYMENT_00000000001");

        ApplymentsResult byOutReq = service.getEcommerceService().revokeApplyByOutRequestNo("REQ 001&+");
        assertEquals(methodRef.get(), "POST");
        assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/ecommerce/applyments/out-request-no/REQ%20001%26%2B/revoke");
        assertEquals(bodyRef.get(), "");
        assertEquals(byOutReq.getApplymentId(), "2000002124775691");
        assertEquals(byOutReq.getOutRequestNo(), "APPLYMENT_00000000001");

        StringBuilder logs = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
          logs.append(event.getFormattedMessage()).append('\n');
        }
        String logText = logs.toString();
        assertTrue(logText.contains("[ecommerce-applyments]"));
        assertFalse(logText.contains("2000002124775691"));
        assertFalse(logText.contains("APPLYMENT_00000000001"));
        assertFalse(logText.contains("REQ%20001"));
      } finally {
        logger.detachAppender(appender);
        appender.stop();
      }
    }
  }

  @Test
  public void rejectsInvalidIdentifiersAndSupportsDefaultCompatibility() throws Exception {
    assertTrue(EcommerceService.class.getMethod("revokeApplyByApplymentId", String.class).isDefault());
    assertTrue(EcommerceService.class.getMethod("revokeApplyByOutRequestNo", String.class).isDefault());

    WxPayServiceApacheHttpImpl service = new WxPayServiceApacheHttpImpl();
    String tooLongId = new String(new char[33]).replace('\0', '1');
    for (String invalid : new String[]{null, "", "  ", ".", "..", tooLongId}) {
      try {
        service.getEcommerceService().revokeApplyByApplymentId(invalid);
        fail("非法 applymentId 应当被拒绝: " + invalid);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("applymentId"));
      }
    }

    String tooLongReqNo = new String(new char[125]).replace('\0', 'a');
    for (String invalid : new String[]{null, "", "  ", ".", "..", tooLongReqNo}) {
      try {
        service.getEcommerceService().revokeApplyByOutRequestNo(invalid);
        fail("非法 outRequestNo 应当被拒绝: " + invalid);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("outRequestNo"));
      }
    }
  }

  private static class MockHttpClient extends CloseableHttpClient {
    private final AtomicReference<String> methodRef;
    private final AtomicReference<String> uriRef;
    private final AtomicReference<String> bodyRef;
    private final int status;
    private final String respJson;

    MockHttpClient(AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                   AtomicReference<String> bodyRef, int status, String respJson) {
      this.methodRef = methodRef;
      this.uriRef = uriRef;
      this.bodyRef = bodyRef;
      this.status = status;
      this.respJson = respJson;
    }

    @Override
    protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
      methodRef.set(request.getRequestLine().getMethod());
      uriRef.set(request.getRequestLine().getUri());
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
