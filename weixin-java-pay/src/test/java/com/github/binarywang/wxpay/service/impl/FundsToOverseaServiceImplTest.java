package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.fundstooversea.AvailableAbroadAmountResult;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaBillDownloadUrlResult;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaOrderRequest;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaOrderResult;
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
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.*;

/**
 * 平台收付通跨境付款服务单元测试.
 */
public class FundsToOverseaServiceImplTest {

  @Test
  public void getAvailableAbroadAmountRequestsExpectedUrlAndParsesResult() throws Exception {
    String respJson = "{\"transaction_id\":\"4208450740201411110007820472\",\"available_abroad_amount\":21}";
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      AvailableAbroadAmountResult result = service.getFundsToOverseaService()
        .getAvailableAbroadAmount("4208450740201411110007820472", "1900000109");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/funds-to-oversea/transactions/4208450740201411110007820472/available_abroad_amounts?sub_mchid=1900000109");
      assertEquals(result.getTransactionId(), "4208450740201411110007820472");
      assertEquals(result.getAvailableAbroadAmount(), Long.valueOf(21L));
    }
  }

  @Test
  public void getAvailableAbroadAmountRejectsInvalidParams() {
    WxPayService service = new WxPayServiceApacheHttpImpl();
    try {
      service.getFundsToOverseaService().getAvailableAbroadAmount("..", "1900000109");
      fail("非法 transactionId 应拒绝");
    } catch (WxPayException expected) {
      assertNotNull(expected.getMessage());
    }
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientRejectsFundsToOverseaService() {
    new WxPayServiceJoddHttpImpl().getFundsToOverseaService();
  }

  @Test
  public void createOrderSendsExpectedPayloadAndExcludesSensitiveToString() throws Exception {
    String respJson = "{"
      + "\"out_order_id\":\"merchant_1123123\","
      + "\"sub_mchid\":\"123456\","
      + "\"order_id\":\"42000000000_123123\","
      + "\"result\":\"ACCEPT\","
      + "\"amount\":10,"
      + "\"foreign_currency\":\"USD\","
      + "\"estimate_exchange_rate_time\":\"2015-05-20T13:29:35+08:00\","
      + "\"departure_amount\":9,"
      + "\"fee\":1,"
      + "\"charge_mchid\":\"123456\","
      + "\"charge_account_type\":\"BASIC\""
      + "}";

    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      FundsToOverseaOrderRequest request = FundsToOverseaOrderRequest.newBuilder()
        .outOrderId("merchant_1123123")
        .subMchid("123456")
        .transactionId("4208450740201411110007820472")
        .amount(10L)
        .foreignCurrency("USD")
        .goodsInfo(Collections.singletonList(FundsToOverseaOrderRequest.GoodsInfo.newBuilder()
          .goodsName("橘子")
          .goodsCategory("家用电器")
          .goodsUnitPrice(1L)
          .goodsQuantity(1L)
          .build()))
        .sellerInfo(FundsToOverseaOrderRequest.SellerInfo.newBuilder()
          .overseaBusinessName("香港测试主体公司")
          .overseaShopName("香港测试店铺")
          .sellerId("seller_secret_001")
          .build())
        .expressInfo(FundsToOverseaOrderRequest.ExpressInfo.newBuilder()
          .courierNumber("SF1234567890")
          .expressCompanyName("国际物流")
          .build())
        .payeeInfo(FundsToOverseaOrderRequest.PayeeInfo.newBuilder()
          .payeeId("PAYEE_SECRET_001")
          .build())
        .build();

      FundsToOverseaOrderResult result = service.getFundsToOverseaService().createOrder(request);

      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/funds-to-oversea/orders");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("out_order_id").getAsString(), "merchant_1123123");
      assertEquals(reqJson.getAsJsonObject("payee_info").get("payee_id").getAsString(), "PAYEE_SECRET_001");
      assertFalse(request.toString().contains("PAYEE_SECRET_001"));
      assertFalse(request.toString().contains("SF1234567890"));
      assertFalse(request.getSellerInfo().toString().contains("香港测试主体公司"));

      assertEquals(result.getOrderId(), "42000000000_123123");
      assertEquals(result.getResult(), "ACCEPT");
      assertEquals(result.getChargeAccountType(), "BASIC");
    }
  }

  @Test
  public void queryOrderWorksAcrossHttpClientsAndValidatesRequiredIds() throws Exception {
    String respJson = "{"
      + "\"out_order_id\":\"merchant123123\","
      + "\"sub_mchid\":\"1231231\","
      + "\"order_id\":\"42000000000_123123\","
      + "\"result\":\"SUCCESS\","
      + "\"amount\":21,"
      + "\"foreign_amount\":20,"
      + "\"foreign_currency\":\"USD\","
      + "\"rate\":650000000,"
      + "\"exchange_rate_time\":\"2015-05-20T13:29:35+08:00\","
      + "\"departure_amount\":20,"
      + "\"fee\":1,"
      + "\"charge_mchid\":\"1231231\","
      + "\"charge_account_type\":\"BASIC\""
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      FundsToOverseaOrderResult result = service.getFundsToOverseaService()
        .queryOrder("merchant123123", "1231231", "4208450740201411110007820472");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/funds-to-oversea/orders/merchant123123?sub_mchid=1231231&transaction_id=4208450740201411110007820472");
      assertEquals(result.getOutOrderId(), "merchant123123");
      assertEquals(result.getResult(), "SUCCESS");
      assertEquals(result.getForeignAmount(), Long.valueOf(20L));
      assertEquals(result.getRate(), Long.valueOf(650000000L));
      assertEquals(result.getExchangeRateTime(), "2015-05-20T13:29:35+08:00");
    }

    WxPayService apacheService = new WxPayServiceApacheHttpImpl();
    try {
      apacheService.getFundsToOverseaService().queryOrder("..", "1231231", "tx1");
      throw new AssertionError("expected WxPayException");
    } catch (com.github.binarywang.wxpay.exception.WxPayException expected) {
      // expected
    }
  }

  @Test
  public void getBillDownloadUrlWorksWithAndWithoutSubMchidAndExcludesSensitiveToString() throws Exception {
    String respJson = "{"
      + "\"hash_type\":\"SHA1\","
      + "\"hash_value\":\"79bb0f45fc4c42234a918000b2668d689e2bde04\","
      + "\"download_url\":\"https://api.mch.weixin.qq.com/v3/bill/downloadurl?token=SECRET_BILL_TOKEN\""
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      FundsToOverseaBillDownloadUrlResult withSub = service.getFundsToOverseaService()
        .getBillDownloadUrl("2021-01-01", "19000000001");
      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/funds-to-oversea/bill-download-url?bill_date=2021-01-01&sub_mchid=19000000001");
      assertEquals(withSub.getHashType(), "SHA1");
      assertEquals(withSub.getHashValue(), "79bb0f45fc4c42234a918000b2668d689e2bde04");
      assertEquals(withSub.getDownloadUrl(), "https://api.mch.weixin.qq.com/v3/bill/downloadurl?token=SECRET_BILL_TOKEN");
      assertFalse(withSub.toString().contains("SECRET_BILL_TOKEN"));

      FundsToOverseaBillDownloadUrlResult withoutSub = service.getFundsToOverseaService()
        .getBillDownloadUrl("2021-01-01", null);
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/funds-to-oversea/bill-download-url?bill_date=2021-01-01");
      assertEquals(withoutSub.getHashType(), "SHA1");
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
