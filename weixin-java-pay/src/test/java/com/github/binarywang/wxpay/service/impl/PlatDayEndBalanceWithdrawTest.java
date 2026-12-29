package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.PlatDayEndBalanceWithdrawRequest;
import com.github.binarywang.wxpay.bean.ecommerce.PlatDayEndBalanceWithdrawResult;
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
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 平台收付通二级商户按日终余额预约提现单元测试.
 */
public class PlatDayEndBalanceWithdrawTest {

  @Test
  public void platDayEndBalanceWithdrawSendsExpectedPayloadAndParsesResult() throws Exception {
    String respJson = "{"
      + "\"sp_mchid\":\"222212131\","
      + "\"sub_mchid\":\"1900000109\","
      + "\"status\":\"CREATED\","
      + "\"withdraw_id\":\"12321937198237912739132791732912793127931279317929791239112123\","
      + "\"out_request_no\":\"T20240611222222222200\","
      + "\"total_amount\":3,"
      + "\"success_amount\":0,"
      + "\"fail_amount\":0,"
      + "\"refund_amount\":0,"
      + "\"create_time\":\"2024-08-20T13:29:35+08:00\","
      + "\"update_time\":\"2024-08-20T13:29:35+08:00\","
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
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      PlatDayEndBalanceWithdrawRequest request = PlatDayEndBalanceWithdrawRequest.newBuilder()
        .subMchid("1900000109")
        .outRequestNo("T20240611222222222200")
        .calculateAmountType("ONLY_DAY_END_BALANCE")
        .remark("交易提现")
        .bankMemo("xx平台提现")
        .notifyUrl("https://yourapp.com/notify")
        .reserveAmount(1L)
        .build();

      PlatDayEndBalanceWithdrawResult result = service.getEcommerceService().platDayEndBalanceWithdraw(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/platsolution/ecommerce/withdraw/day-end-balance-withdraw");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("sub_mchid").getAsString(), "1900000109");
      assertEquals(reqJson.get("out_request_no").getAsString(), "T20240611222222222200");
      assertEquals(reqJson.get("calculate_amount_type").getAsString(), "ONLY_DAY_END_BALANCE");
      assertEquals(reqJson.get("reserve_amount").getAsLong(), 1L);

      assertEquals(result.getStatus(), "CREATED");
      assertEquals(result.getTotalAmount(), Long.valueOf(3L));
      assertEquals(result.getAccountType(), "BASIC");
      assertEquals(result.getAccountNumber(), "1178");
    }
  }

  @Test
  public void rejectsInvalidCalculateTypeAndNotifyUrl() {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    try {
      service.getEcommerceService().platDayEndBalanceWithdraw(
        PlatDayEndBalanceWithdrawRequest.newBuilder()
          .subMchid("1900000109")
          .outRequestNo("T1")
          .calculateAmountType("UNKNOWN")
          .build());
      fail("非法计算提现方式应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }

    try {
      service.getEcommerceService().platDayEndBalanceWithdraw(
        PlatDayEndBalanceWithdrawRequest.newBuilder()
          .subMchid("1900000109")
          .outRequestNo("T1")
          .calculateAmountType("ALLOW_CURRENT_BALANCE")
          .notifyUrl("https://yourapp.com/notify?a=1")
          .build());
      fail("携带参数的通知地址应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
  }

  @Test
  public void queryPlatDayEndBalanceWithdrawRequestsExpectedUrlAndParsesResult() throws Exception {
    String respJson = "{"
      + "\"sp_mchid\":\"222212131\","
      + "\"sub_mchid\":\"1900000109\","
      + "\"status\":\"FINISHED\","
      + "\"withdraw_id\":\"12321937198237912739132791732912793127931279317929791239112123\","
      + "\"out_request_no\":\"T20240611222222222200\","
      + "\"total_amount\":1000,"
      + "\"success_amount\":1000,"
      + "\"fail_amount\":0,"
      + "\"refund_amount\":0,"
      + "\"account_type\":\"BASIC\","
      + "\"account_number\":\"1178\","
      + "\"account_bank\":\"招商银行\""
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      PlatDayEndBalanceWithdrawResult result = service.getEcommerceService()
        .queryPlatDayEndBalanceWithdraw("1900000109", "T20240611222222222200");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/platsolution/ecommerce/withdraw/day-end-balance-withdraw/out-request-no/T20240611222222222200?sub_mchid=1900000109");
      assertEquals(result.getStatus(), "FINISHED");
      assertEquals(result.getSuccessAmount(), Long.valueOf(1000L));
    }

    try {
      new WxPayServiceApacheHttpImpl().getEcommerceService().queryPlatDayEndBalanceWithdraw("1900000109", "..");
      fail("非法路径参数应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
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
