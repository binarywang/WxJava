package com.github.binarywang.wxpay.service.impl;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.github.binarywang.wxpay.bean.ecommerce.SubWithdrawStatusResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.EcommerceService;
import com.github.binarywang.wxpay.service.WxPayService;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 平台收付通二级商户按微信提现单号查询预约提现状态单元测试.
 */
public class EcommerceSubWithdrawQueryTest {

  @Test
  public void queriesSubWithdrawByWithdrawIdOnBothClients() throws Exception {
    String respJson = "{"
      + "\"sp_mchid\":\"222212131\","
      + "\"sub_mchid\":\"1900000109\","
      + "\"status\":\"CREATE_SUCCESS\","
      + "\"withdraw_id\":\"12321937198237912739132791732912\","
      + "\"out_request_no\":\"20190611222222222200000000012122\","
      + "\"amount\":100,"
      + "\"create_time\":\"2015-05-20T13:29:35.120+08:00\","
      + "\"update_time\":\"2015-05-20T13:29:35.120+08:00\","
      + "\"reason\":\"\","
      + "\"remark\":\"交易提现\","
      + "\"bank_memo\":\"xx平台提现\","
      + "\"account_type\":\"BASIC\","
      + "\"account_number\":\"1178\","
      + "\"account_bank\":\"招商银行\","
      + "\"bank_name\":\"中国工商银行股份有限公司深圳软件园支行\""
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();

      WxPayConfig config = new WxPayConfig();
      config.setApiV3HttpClient(new MockHttpClient(methodRef, uriRef, 200, respJson));
      service.setConfig(config);

      Logger logger = (Logger) LoggerFactory.getLogger(service.getClass());
      ListAppender<ILoggingEvent> appender = new ListAppender<>();
      appender.start();
      logger.addAppender(appender);
      try {
        SubWithdrawStatusResult result = service.getEcommerceService()
          .querySubWithdrawByWithdrawId("1900000109", "wd 001&+");
        assertEquals(methodRef.get(), "GET");
        assertEquals(uriRef.get(),
          "https://api.mch.weixin.qq.com/v3/ecommerce/fund/withdraw/wd%20001%26%2B?sub_mchid=1900000109");

        assertEquals(result.getSpMchid(), "222212131");
        assertEquals(result.getSubMchid(), "1900000109");
        assertEquals(result.getStatus(), "CREATE_SUCCESS");
        assertEquals(result.getWithdrawId(), "12321937198237912739132791732912");
        assertEquals(result.getOutRequestNo(), "20190611222222222200000000012122");
        assertEquals(result.getAmount(), Integer.valueOf(100));
        assertEquals(result.getAccountType(), "BASIC");
        assertEquals(result.getAccountNumber(), "1178");
        assertEquals(result.getAccountBank(), "招商银行");
        assertEquals(result.getBankName(), "中国工商银行股份有限公司深圳软件园支行");
        assertFalse(result.toString().contains("1178"));

        StringBuilder logs = new StringBuilder();
        for (ILoggingEvent event : appender.list) {
          logs.append(event.getFormattedMessage()).append('\n');
        }
        String logText = logs.toString();
        assertTrue(logText.contains("[ecommerce-fund-withdraw]"));
        assertFalse(logText.contains("wd%20001"));
        assertFalse(logText.contains("1900000109"));
        assertFalse(logText.contains("12321937198237912739132791732912"));
        assertFalse(logText.contains("20190611222222222200000000012122"));
        assertFalse(logText.contains("1178"));
        assertFalse(logText.contains("招商银行"));
        assertFalse(logText.contains("深圳软件园支行"));
      } finally {
        logger.detachAppender(appender);
        appender.stop();
      }
    }
  }

  @Test
  public void rejectsInvalidParametersAndSupportsDefaultCompatibility() throws Exception {
    assertTrue(EcommerceService.class
      .getMethod("querySubWithdrawByWithdrawId", String.class, String.class).isDefault());

    WxPayServiceApacheHttpImpl service = new WxPayServiceApacheHttpImpl();
    String tooLongSubMch = new String(new char[33]).replace('\0', '1');
    for (String badSubMch : new String[]{null, "", "  ", ".", "..", tooLongSubMch}) {
      try {
        service.getEcommerceService().querySubWithdrawByWithdrawId(badSubMch, "wd-1");
        fail("非法 subMchid 应当被拒绝: " + badSubMch);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("subMchid"));
      }
    }

    String tooLongWithdrawId = new String(new char[129]).replace('\0', 'w');
    for (String badWithdrawId : new String[]{null, "", "  ", ".", "..", tooLongWithdrawId}) {
      try {
        service.getEcommerceService().querySubWithdrawByWithdrawId("1900000109", badWithdrawId);
        fail("非法 withdrawId 应当被拒绝: " + badWithdrawId);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("withdrawId"));
      }
    }
  }

  private static class MockHttpClient extends CloseableHttpClient {
    private final AtomicReference<String> methodRef;
    private final AtomicReference<String> uriRef;
    private final int status;
    private final String respJson;

    MockHttpClient(AtomicReference<String> methodRef, AtomicReference<String> uriRef,
                   int status, String respJson) {
      this.methodRef = methodRef;
      this.uriRef = uriRef;
      this.status = status;
      this.respJson = respJson;
    }

    @Override
    protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
      methodRef.set(request.getRequestLine().getMethod());
      uriRef.set(request.getRequestLine().getUri());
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
