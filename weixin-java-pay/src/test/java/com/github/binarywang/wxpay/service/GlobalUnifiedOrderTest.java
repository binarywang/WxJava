package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3GlobalRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request.Amount;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request.Discount;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request.GoodsDetail;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.GlobalTradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;

public class GlobalUnifiedOrderTest {
  private static final String BASE = "https://apihk.mch.weixin.qq.com/v3/global/transactions/";

  private static RecordingV3PayService pay() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    pay.getConfig().setAppId("app");
    pay.getConfig().setMchId("merchant");
    pay.getConfig().setNotifyUrl("https://example.org/notify");
    return pay;
  }

  private static WxPayUnifiedOrderV3GlobalRequest order() {
    WxPayUnifiedOrderV3GlobalRequest request = new WxPayUnifiedOrderV3GlobalRequest()
      .setTimeStart("2026-01-01T08:00:00+08:00").setMerchantCategoryCode("5812");
    Amount amount = new Amount();
    amount.setCurrency("HKD");
    amount.setTotal(1234);
    request.setAmount(amount).setDescription("test").setOutTradeNo("test-order");
    return request;
  }

  @Test
  public void appOrderUsesGlobalGoodsKeysAndBuildsClientParameters() throws Exception {
    RecordingV3PayService pay = pay();
    WxPayUnifiedOrderV3GlobalRequest request = order();
    WxPayUnifiedOrderV3GlobalRequest.GlobalGoodsDetail goods = new WxPayUnifiedOrderV3GlobalRequest.GlobalGoodsDetail();
    goods.setMerchantGoodsId("sku");
    goods.setWechatpayGoodsId("wx-sku");
    goods.setUnitPrice(1234);
    goods.setQuantity(1);
    goods.setCategory("test");
    Discount detail = new Discount();
    detail.setInvoiceId("receipt");
    detail.setGoodsDetails(Collections.<GoodsDetail>singletonList(goods));
    request.setDetail(detail);
    pay.response = "{\"prepay_id\":\"prepay\"}";
    WxPayUnifiedOrderV3Result.AppResult result = pay.createOrderV3Global(GlobalTradeTypeEnum.APP, request);
    Assert.assertEquals(pay.url, BASE + "app");
    Assert.assertEquals(pay.method, "POST_SERIAL");
    Assert.assertEquals(result.getAppid(), "app");
    Assert.assertEquals(result.getPartnerId(), "merchant");
    Assert.assertEquals(result.getPrepayId(), "prepay");
    Assert.assertNotNull(result.getSign());
    JsonObject body = pay.json();
    Assert.assertEquals(body.get("mchid").getAsString(), "merchant");
    Assert.assertEquals(body.get("trade_type").getAsString(), "APP");
    Assert.assertEquals(body.get("notify_url").getAsString(), "https://example.org/notify");
    Assert.assertEquals(body.get("time_start").getAsString(), request.getTimeStart());
    Assert.assertEquals(body.getAsJsonObject("amount").get("currency").getAsString(), "HKD");
    Assert.assertFalse(body.has("sp_appid"));
    JsonObject sent = body.getAsJsonObject("detail");
    Assert.assertEquals(sent.get("receipt_id").getAsString(), "receipt");
    Assert.assertFalse(sent.has("invoice_id"));
    JsonObject item = sent.getAsJsonArray("goods_detail").get(0).getAsJsonObject();
    Assert.assertEquals(item.get("price").getAsInt(), 1234);
    Assert.assertEquals(item.get("goods_id").getAsString(), "sku");
    Assert.assertEquals(item.get("wxpay_goods_id").getAsString(), "wx-sku");
    Assert.assertEquals(item.get("category").getAsString(), "test");
    Assert.assertFalse(item.has("unit_price"));
    Assert.assertFalse(item.has("merchant_goods_id"));
    Assert.assertFalse(item.has("wechatpay_goods_id"));
    Assert.assertTrue(new Gson().toJson(detail).contains("\"unit_price\":1234"));
  }

  @Test
  public void institutionJsapiUsesSubAppAndOnlyInstitutionFields() throws Exception {
    RecordingV3PayService pay = pay();
    WxPayUnifiedOrderV3GlobalRequest request = order().setSubMchId("sub").setSubAppid("sub-app");
    WxPayUnifiedOrderV3GlobalRequest.GlobalPayer payer = new WxPayUnifiedOrderV3GlobalRequest.GlobalPayer();
    payer.setSubOpenid("sub-user");
    request.setPayer(payer).setAppid("ignored").setMchid("ignored");
    pay.response = "{\"prepay_id\":\"prepay\"}";
    WxPayUnifiedOrderV3Result.JsapiResult result = pay.createOrderV3Global(GlobalTradeTypeEnum.JSAPI, request);
    Assert.assertEquals(result.getAppId(), "sub-app");
    Assert.assertEquals(pay.url, BASE + "jsapi");
    JsonObject body = pay.json();
    Assert.assertEquals(body.get("sp_appid").getAsString(), "app");
    Assert.assertEquals(body.get("sp_mchid").getAsString(), "merchant");
    Assert.assertEquals(body.get("sub_mchid").getAsString(), "sub");
    Assert.assertEquals(body.get("sub_appid").getAsString(), "sub-app");
    Assert.assertEquals(body.getAsJsonObject("payer").get("sub_openid").getAsString(), "sub-user");
    Assert.assertFalse(body.has("appid"));
    Assert.assertFalse(body.has("mchid"));
  }

  @Test
  public void h5UsesMwebAndReturnsRedirectUrl() throws Exception {
    RecordingV3PayService pay = pay();
    WxPayUnifiedOrderV3GlobalRequest request = order().setTradeType("H5");
    WxPayUnifiedOrderV3GlobalRequest.GlobalSceneInfo scene = new WxPayUnifiedOrderV3GlobalRequest.GlobalSceneInfo();
    scene.setDeviceIp("192.0.2.1");
    scene.setOperatorId("operator");
    scene.setPayerClientIp("192.0.2.2");
    request.setSceneInfo(scene);
    pay.response = "{\"mweb_url\":\"https://example.org/pay\"}";
    String url = pay.createOrderV3Global(GlobalTradeTypeEnum.H5, request);
    Assert.assertEquals(url, "https://example.org/pay");
    Assert.assertEquals(pay.url, BASE + "mweb");
    Assert.assertEquals(pay.json().get("trade_type").getAsString(), "MWEB");
    JsonObject info = pay.json().getAsJsonObject("scene_info");
    Assert.assertEquals(info.get("device_ip").getAsString(), "192.0.2.1");
    Assert.assertEquals(info.get("operator_id").getAsString(), "operator");
    Assert.assertEquals(info.get("payer_client_ip").getAsString(), "192.0.2.2");
    Assert.assertEquals(new Gson().fromJson("{\"h5_url\":\"domestic\"}", WxPayUnifiedOrderV3Result.class)
      .getH5Url(), "domestic");
  }

  @Test
  public void nativeHonorsGatewayAndPropagatesFailure() throws Exception {
    RecordingV3PayService pay = pay();
    pay.getConfig().setApiHostUrl("https://example.org/");
    pay.getConfig().setApiHostUrlPath("gateway/");
    pay.response = "{\"code_url\":\"weixin://test\"}";
    String codeUrl = pay.createOrderV3Global(GlobalTradeTypeEnum.NATIVE, order());
    Assert.assertEquals(codeUrl, "weixin://test");
    Assert.assertEquals(pay.url, "https://example.org/gateway/v3/global/transactions/native");
    Assert.assertEquals(pay.json().get("trade_type").getAsString(), "NATIVE");
    pay.failure = new WxPayException("test");
    try {
      pay.unifiedOrderV3Global(GlobalTradeTypeEnum.NATIVE, order());
      Assert.fail();
    } catch (WxPayException e) {
      Assert.assertSame(e, pay.failure);
    }
  }
}
