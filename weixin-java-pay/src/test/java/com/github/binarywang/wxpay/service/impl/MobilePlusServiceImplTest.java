package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderQueryResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPlateInfo;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusSceneInfo;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.HttpVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/**
 * 高速手机+免密支付服务离线单元测试.
 */
public class MobilePlusServiceImplTest {

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddClientThrowsUnsupportedOperationException() {
    new WxPayServiceJoddHttpImpl().getMobilePlusService();
  }

  @Test
  public void preSignWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{\"pre_sign_token\":\"0044de6c799739c2e8534b\"}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      MobilePlusPreSignRequest request = MobilePlusPreSignRequest.newBuilder()
        .appid("wx8888888888888888")
        .openid("oUpF8uMuAJOM2pxb1Q")
        .planId("101164396123311331")
        .outContractCode("OUT_CONTRACT_001")
        .notifyUrl("https://example.com/notify")
        .signScene("MINIPROGRAM")
        .plate(MobilePlusPlateInfo.newBuilder()
          .plateNo("京A12345")
          .plateColor("BLUE")
          .carType("CAR")
          .build())
        .build();

      MobilePlusPreSignResult result = service.getMobilePlusService().preSign(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mobileplus/contract/presign");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("out_contract_code").getAsString(), "OUT_CONTRACT_001");
      assertEquals(reqJson.getAsJsonObject("plate").get("plate_no").getAsString(), "京A12345");
      assertFalse(request.toString().contains("oUpF8uMuAJOM2pxb1Q"));
      assertFalse(request.toString().contains("京A12345"));
      assertFalse(request.getPlate().toString().contains("京A12345"));
      assertFalse(result.toString().contains("0044de6c799739c2e8534b"));
      assertEquals(result.getPreSignToken(), "0044de6c799739c2e8534b");
    }
  }

  @Test
  public void queryContractByContractNoWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{"
      + "\"contract_no\":\"2045011120563805041758214605\","
      + "\"appid\":\"wx8888888888888888\","
      + "\"openid\":\"oUpF8uMuAJOM2pxb1Q\","
      + "\"plan_id\":\"101164396123311331\","
      + "\"contract_state\":\"SIGNED\","
      + "\"out_contract_no\":\"20190806125346\","
      + "\"plate\":{\"plate_no\":\"京A12345\",\"plate_color\":\"BLUE\",\"car_type\":\"CAR\"}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      MobilePlusContractResult result = service.getMobilePlusService()
        .queryContractByContractNo("oUpF8uMuAJOM2pxb1Q", "2045011120563805041758214605");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mobileplus/contract/querycontractbycontractno?openid=oUpF8uMuAJOM2pxb1Q&contract_no=2045011120563805041758214605");
      assertEquals(result.getContractState(), "SIGNED");
      assertEquals(result.getPlate().getPlateNo(), "京A12345");
      assertFalse(result.toString().contains("oUpF8uMuAJOM2pxb1Q"));
      assertFalse(result.toString().contains("京A12345"));
    }
  }

  @Test
  public void queryContractByOutContractNoWorksAcrossHttpClients() throws Exception {
    String respJson = "{"
      + "\"contract_no\":\"2045011120563805041758214605\","
      + "\"openid\":\"oUpF8uMuAJOM2pxb1Q\","
      + "\"plan_id\":\"101164396123311331\","
      + "\"contract_state\":\"SIGNED\","
      + "\"out_contract_no\":\"20190806125346\""
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      MobilePlusContractResult result = service.getMobilePlusService()
        .queryContractByOutContractNo("oUpF8uMuAJOM2pxb1Q", "101164396123311331", "20190806125346");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mobileplus/contract/querycontractbyoutcontractno?openid=oUpF8uMuAJOM2pxb1Q&plan_id=101164396123311331&out_contract_no=20190806125346");
      assertEquals(result.getOutContractNo(), "20190806125346");
      assertEquals(result.getContractState(), "SIGNED");
    }
  }

  @Test
  public void terminateContractWorksAcrossHttpClientsAndExcludesOpenidToString() throws Exception {
    String respJson = "{}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      MobilePlusTerminateContractRequest request = MobilePlusTerminateContractRequest.newBuilder()
        .openid("oUpF8uMuAJOM2pxb1Q")
        .contractNo("2045011120563805041758214605")
        .terminateScene("MERCHANT_TERMINATE")
        .build();

      MobilePlusTerminateContractResult result = service.getMobilePlusService().terminateContract(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mobileplus/contract/terminatecontract");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("contract_no").getAsString(), "2045011120563805041758214605");
      assertFalse(request.toString().contains("oUpF8uMuAJOM2pxb1Q"));
      assertEquals(result.getErrorMessage(), null);
    }
  }

  @Test
  public void createOrderWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{\"appid\":\"wx8888888888888888\"}";
    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> bodyRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, bodyRef);

      MobilePlusOrderRequest request = MobilePlusOrderRequest.newBuilder()
        .appid("wx8888888888888888")
        .openid("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
        .body("高速通行费")
        .outTradeNo("1217752501201407033233368018")
        .totalFee(100L)
        .notifyUrl("https://example.com/notify")
        .contractNo("2045011120563805041758214605")
        .sceneInfo(MobilePlusSceneInfo.Wrapper.newBuilder()
          .mobilePlusInfo(MobilePlusSceneInfo.newBuilder()
            .plateNumber("粤B888888")
            .plateColor("BLUE")
            .startTime("2017-08-26T09:43:39+08:00")
            .endTime("2017-08-26T10:43:39+08:00")
            .channelType("MOBILE_PLUS")
            .carType("CAR")
            .entrance("沿江深圳-大铲湾")
            .exit("广珠东线-珠海站")
            .build())
          .build())
        .build();

      MobilePlusOrderResult result = service.getMobilePlusService().createOrder(request);
      assertEquals(methodRef.get(), "POST");
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/mobileplus/orders");
      JsonObject reqJson = new JsonParser().parse(bodyRef.get()).getAsJsonObject();
      assertEquals(reqJson.get("total_fee").getAsLong(), 100L);
      assertEquals(reqJson.getAsJsonObject("scene_info").getAsJsonObject("mobile_plus_info")
        .get("plate_number").getAsString(), "粤B888888");
      assertFalse(request.toString().contains("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o"));
      assertFalse(request.toString().contains("粤B888888"));
      assertEquals(result.getAppid(), "wx8888888888888888");
    }
  }

  @Test
  public void queryOrderByOutTradeNoWorksAcrossHttpClientsAndExcludesSensitiveToString() throws Exception {
    String respJson = "{"
      + "\"appid\":\"wx8888888888888888\","
      + "\"mchid\":\"1900000109\","
      + "\"out_trade_no\":\"1217752501201407033233368018\","
      + "\"transaction_id\":\"4200000001202609031234567890\","
      + "\"contract_no\":\"2045011120563805041758214605\","
      + "\"trade_type\":\"PAP\","
      + "\"trade_state\":\"SUCCESS\","
      + "\"payer\":{\"openid\":\"oUpF8uMuAJO_M2pxb1Q9zNjWeS6o\"},"
      + "\"amount\":{\"total\":100,\"currency\":\"CNY\"},"
      + "\"scene_info\":{\"mobile_plus_info\":{\"plate_number\":\"粤B888888\",\"plate_color\":\"BLUE\",\"car_type\":\"CAR\"}}"
      + "}";

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      AtomicReference<String> methodRef = new AtomicReference<>();
      AtomicReference<String> uriRef = new AtomicReference<>();
      configureMock(service, respJson, methodRef, uriRef, new AtomicReference<>());

      MobilePlusOrderQueryResult result = service.getMobilePlusService()
        .queryOrderByOutTradeNo("1217752501201407033233368018");

      assertEquals(methodRef.get(), "GET");
      assertEquals(uriRef.get(),
        "https://api.mch.weixin.qq.com/v3/mobileplus/orders/out-trade-no/1217752501201407033233368018");
      assertEquals(result.getTradeState(), "SUCCESS");
      assertEquals(result.getAmount().getTotal(), Long.valueOf(100L));
      assertEquals(result.getSceneInfo().getMobilePlusInfo().getPlateNumber(), "粤B888888");
      assertFalse(result.toString().contains("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o"));
      assertFalse(result.toString().contains("粤B888888"));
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
      super(HttpVersion.HTTP_1_1, statusCode, "OK");
      setHeader("Content-Type", "application/json; charset=UTF-8");
      setEntity(new StringEntity(json, StandardCharsets.UTF_8));
    }

    @Override
    public Locale getLocale() {
      return Locale.CHINA;
    }

    @Override
    public void close() {
    }
  }
}
