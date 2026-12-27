package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.global.GlobalPapayChargeRequest;
import com.github.binarywang.wxpay.bean.global.GlobalPapayTransaction;
import java.util.Collections;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalPapayTransactionTest {

  @Test
  public void chargeSendsOnlyGlobalFieldsAndReadsSingleGoodsObject() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"transaction_id\":\"001\",\"trade_state\":\"SUCCESS\","
      + "\"amount\":{\"total\":500,\"currency\":\"HKD\",\"payer_total\":450,\"payer_currency\":\"CNY\","
      + "\"exchange_rate\":{\"type\":\"SETTLEMENT_RATE\",\"rate\":90000000}},\"payer\":{\"sub_openid\":\"u\"},"
      + "\"promotion_detail\":[{\"wxpay_contribute_amount\":20,\"goods_detail\":{\"goods_id\":\"g\",\"price\":500}}]}");
    client.getConfig().setNotifyUrl("https://test.example/notify");
    GlobalPapayChargeRequest request = new GlobalPapayChargeRequest().setAppId("unused").setSubMchId("sub")
      .setMerchantCategoryCode("5812").setContractId("c1").setOutTradeNo("o1").setDescription("商品")
      .setGoodsTag("tag").setAttach("a").setSceneInfo(new GlobalPapayChargeRequest.SceneInfo().setDeviceIp("::1"))
      .setAmount(new GlobalPapayChargeRequest.Amount().setTotal(500L).setCurrency("HKD"))
      .setDetail(new GlobalPapayChargeRequest.Detail().setGoodsDetail(Collections.singletonList(
        new GlobalPapayChargeRequest.Goods().setGoodsName("item").setQuantity(1).setCategory("food"))));
    GlobalPapayTransaction result = client.getGlobalPapayService().charge(request);
    client.check("POST", "/v3/global/papay/transactions",
      "{\"sp_appid\":\"configured\",\"sub_mchid\":\"sub\",\"description\":\"商品\",\"attach\":\"a\","
        + "\"notify_url\":\"https://test.example/notify\",\"out_trade_no\":\"o1\",\"goods_tag\":\"tag\","
        + "\"merchant_category_code\":\"5812\",\"contract_id\":\"c1\",\"amount\":{\"total\":500,\"currency\":\"HKD\"},"
        + "\"scene_info\":{\"device_ip\":\"::1\"},"
        + "\"detail\":{\"goods_detail\":[{\"goods_name\":\"item\",\"quantity\":1,\"category\":\"food\"}]}}");
    assertNull(request.getNotifyUrl());
    assertEquals(result.getTradeState(), "SUCCESS");
    assertEquals(result.getTransactionId(), "001");
    assertEquals(result.getPayer().getSubOpenId(), "u");
    assertEquals(result.getAmount().getExchangeRate().getRate().longValue(), 90000000L);
    assertEquals(result.getPromotionDetail().get(0).getWxpayContributeAmount().longValue(), 20L);
    assertEquals(result.getPromotionDetail().get(0).getGoodsDetail().get(0).getGoodsId(), "g");
  }

  @Test
  public void queriesTransactionWithoutMerchantQueryForDirectMode() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"trade_state\":\"SUCCESS\","
      + "\"scene_info\":{\"device_id\":\"device\"},\"promotion_detail\":[{\"wechatpay_contribute_amount\":4,"
      + "\"goods_detail\":[{\"goods_id\":\"g1\"},{\"goods_id\":\"g2\",\"discount_amount\":4}]}]}");
    GlobalPapayTransaction result = client.getGlobalPapayService().queryTransaction("001", null);
    client.check("GET", "/v3/global/papay/transactions/001", null);
    assertEquals(result.getSceneInfo().getDeviceId(), "device");
    assertEquals(result.getPromotionDetail().get(0).getWxpayContributeAmount().longValue(), 4L);
    assertEquals(result.getPromotionDetail().get(0).getGoodsDetail().get(1).getDiscountAmount().longValue(), 4L);
  }

  @Test
  public void queriesByEscapedMerchantOrderNumber() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("{\"trade_state\":\"USERPAYING\",\"out_trade_no\":\"o1\"}");
    GlobalPapayTransaction result = client.getGlobalPapayService().queryTransactionByOutTradeNo("a/b+1", "a+b");
    client.check("GET", "/v3/global/papay/transactions/out-trade-no/a%2Fb%2B1?sub_mchid=a%2Bb", null);
    assertEquals(result.getTradeState(), "USERPAYING");
    assertNull(result.getAmount());
  }

  @Test
  public void reversesWithoutPuttingOrderNumberInBody() throws Exception {
    GlobalPayTestClient client = new GlobalPayTestClient("");
    client.getGlobalPapayService().reverse("a/b", "sub");
    client.check("POST", "/v3/global/papay/transactions/out-trade-no/a%2Fb/reverse", "{\"sub_mchid\":\"sub\"}");
    client.getGlobalPapayService().reverse("002", null);
    client.check("POST", "/v3/global/papay/transactions/out-trade-no/002/reverse", "{}");
  }
}
