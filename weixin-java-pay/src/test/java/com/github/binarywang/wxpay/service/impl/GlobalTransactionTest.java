package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalDepositRequest;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayBase;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayRequest;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionResult;
import java.util.Collections;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalTransactionTest {

  @Test
  public void queriesGlobalOrderWithProviderAndSubMerchant() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"0001\",\"sub_mchid\":\"sub\","
      + "\"payer\":{\"sub_openid\":\"user\"},\"amount\":{\"total\":900,\"currency\":\"HKD\","
      + "\"exchange_rate\":{\"type\":\"SETTLEMENT_RATE\",\"rate\":123456789}},\"promotion_detail\":[{"
      + "\"wechatpay_contribute_amount\":10,\"goods_detail\":[{\"discount_amount\":8}]}]}");
    GlobalTransactionResult result = client.getGlobalTransactionService().queryOrder("0001", "sub");
    client.check("GET", "/v3/global/transactions/id/0001?sp_mchid=merchant&sub_mchid=sub", null);
    assertEquals(result.getId(), "0001");
    assertEquals(result.getPayer().getSubOpenId(), "user");
    assertEquals(result.getAmount().getExchangeRate().getRate().longValue(), 123456789L);
    assertEquals(result.getPromotionDetail().get(0).getWechatpayContributeAmount().longValue(), 10L);
    assertEquals(result.getPromotionDetail().get(0).getGoodsDetail().get(0).getDiscountAmount().longValue(), 8L);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedJoddClient() {
    new WxPayServiceJoddHttpImpl().getGlobalTransactionService();
  }

  @Test
  public void queriesMerchantNumberInDirectMode() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"out_trade_no\":\"order\",\"trade_state\":\"NOTPAY\"}");
    GlobalTransactionResult result = client.getGlobalTransactionService().queryOrderByOutTradeNo("a/b", null);
    client.check("GET", "/v3/global/transactions/out-trade-no/a%2Fb?mchid=merchant", null);
    assertEquals(result.getTradeState(), "NOTPAY");
    assertNull(result.getAmount());
  }

  @Test
  public void closesUnpaidOrderWithoutQueryString() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("");
    client.getGlobalTransactionService().closeOrder("001", "sub");
    client.check("POST", "/v3/global/transactions/out-trade-no/001/close",
      "{\"sp_mchid\":\"merchant\",\"sub_mchid\":\"sub\"}");
    client.getGlobalTransactionService().closeOrder("002", null);
    client.check("POST", "/v3/global/transactions/out-trade-no/002/close", "{\"mchid\":\"merchant\"}");
  }

  @Test
  public void paysWithCodeAndSingleReceipt() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"tx\",\"trade_state\":\"USERPAYING\"}");
    GlobalMicropayRequest request = new GlobalMicropayRequest();
    request.setPayer(new GlobalMicropayBase.Payer().setAuthCode("test-code"))
      .setOutTradeNo("order").setDescription("商品").setMerchantCategoryCode("4111")
      .setAmount(new GlobalMicropayBase.Amount().setTotal(500L).setCurrency("HKD"))
      .setSceneInfo(new GlobalMicropayBase.SceneInfo().setDeviceIp("::1").setOperatorId("operator")
        .setStoreInfo(new GlobalMicropayBase.Store().setId("01").setName("store").setAddress("address")));
    request.setDetail(new GlobalMicropayBase.Detail().setReceiptId("receipt").setCostPrice(500L)
      .setGoodsDetail(Collections.singletonList(new GlobalMicropayBase.Goods().setGoodsId("g")
        .setWxpayGoodsId("wx").setPrice(500L).setQuantity(1))));
    GlobalTransactionResult result = client.getGlobalTransactionService().micropay(request);
    client.check("POST", "/v3/global/micropay/transactions/pay",
      "{\"trade_type\":\"MICROPAY\",\"appid\":\"configured\",\"mchid\":\"merchant\",\"out_trade_no\":\"order\","
        + "\"description\":\"商品\",\"merchant_category_code\":\"4111\",\"payer\":{\"auth_code\":\"test-code\"},"
        + "\"amount\":{\"total\":500,\"currency\":\"HKD\"},\"scene_info\":{\"device_ip\":\"::1\",\"operator_id\":\"operator\","
        + "\"store_info\":{\"id\":\"01\",\"name\":\"store\",\"address\":\"address\"}},"
        + "\"detail\":{\"receipt_id\":\"receipt\",\"cost_price\":500,\"goods_detail\":[{\"goods_id\":\"g\","
        + "\"wxpay_goods_id\":\"wx\",\"price\":500,\"quantity\":1}]}}");
    assertNull(request.getMchId());
    assertEquals(result.getTradeState(), "USERPAYING");
  }

  @Test
  public void depositUsesArrayOfReceiptsAndPartnerIdentity() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"id\":\"deal\",\"trade_state\":\"SUCCESS\"}");
    GlobalDepositRequest request = new GlobalDepositRequest().setDeposit("Y");
    request.setSubMchId("sub").setSubAppId("child").setMchId("unused").setDescription("押金")
      .setMerchantCategoryCode("4111").setOutTradeNo("o")
      .setPayer(new GlobalMicropayBase.Payer().setAuthCode("test-code"))
      .setAmount(new GlobalMicropayBase.Amount().setTotal(500L).setCurrency("HKD"));
    request.setDetail(Collections.singletonList(new GlobalMicropayBase.Detail().setGoodsDetail(
      Collections.singletonList(new GlobalMicropayBase.Goods().setGoodsId("g").setQuantity(1).setPrice(500L)))));
    assertEquals(client.getGlobalTransactionService().deposit(request).getId(), "deal");
    client.check("POST", "/v3/global/micropay/transactions/pay",
      "{\"trade_type\":\"MICROPAY\",\"deposit\":\"Y\",\"sp_appid\":\"configured\",\"sp_mchid\":\"merchant\","
        + "\"sub_appid\":\"child\",\"sub_mchid\":\"sub\",\"out_trade_no\":\"o\",\"description\":\"押金\","
        + "\"merchant_category_code\":\"4111\",\"payer\":{\"auth_code\":\"test-code\"},"
        + "\"amount\":{\"total\":500,\"currency\":\"HKD\"},\"detail\":[{\"goods_detail\":[{\"goods_id\":\"g\","
        + "\"quantity\":1,\"price\":500}]}]}");
  }

  @Test
  public void reversesByWechatTransactionId() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("");
    client.getGlobalTransactionService().reverseMicropay("001", null);
    client.check("POST", "/v3/global/micropay/transactions/id/001/reverse", "{\"mchid\":\"merchant\"}");
  }

  @Test
  public void reversesPartnerMicropayByMerchantOrderNumber() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("");
    client.getGlobalTransactionService().reverseMicropayByOutTradeNo("a+b", "sub");
    client.check("POST", "/v3/global/micropay/transactions/out-trade-no/a%2Bb/reverse",
      "{\"sp_mchid\":\"merchant\",\"sub_mchid\":\"sub\"}");
  }
}
