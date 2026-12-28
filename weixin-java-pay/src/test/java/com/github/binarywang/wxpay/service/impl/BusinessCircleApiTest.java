package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.businesscircle.PointsNotifyRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BusinessCircleService;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class BusinessCircleApiTest {
  private static final String TIME = "2026-01-01T12:00:00+08:00";
  private MarketingApiTestClient client;
  private BusinessCircleService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getBusinessCircleService();
  }

  @Test
  public void keepsOriginalPointsConstructorAndWireFormat() throws Exception {
    client.expect("POST_SERIAL", "/v3/businesscircle/points/notify", "");
    service.notifyPoints(new PointsNotifyRequest("sub", "tx", "app", "user", false, 0, TIME, "不积分", 25));
    assertEquals(client.body.toString(), "{\"sub_mchid\":\"sub\",\"transaction_id\":\"tx\",\"appid\":\"app\","
      + "\"openid\":\"user\",\"earn_points\":false,\"increased_points\":0,\"points_update_time\":\"" + TIME
      + "\",\"no_points_remarks\":\"不积分\",\"total_points\":25}");
  }

  private PointsNotifyRequest unifiedPoints() {
    return PointsNotifyRequest.builder().transactionId("order").pointType("UNIFIED_MCH_POINTS")
      .shopName("商圈门店").shopNumber("001").pointsUpdateTime(TIME).earnPoints(true).increasedPoints(1).build();
  }

  @Test
  public void syncsUnifiedMerchantPointsWithoutUserIds() throws Exception {
    client.expect("POST_SERIAL", "/v3/businesscircle/points/notify", null);
    service.notifyPoints(unifiedPoints());
    assertEquals(client.body.get("point_type").getAsString(), "UNIFIED_MCH_POINTS");
    assertEquals(client.body.get("shop_number").getAsString(), "001");
    assertEquals(client.body.get("shop_name").getAsString(), "商圈门店");
    assertFalse(client.body.has("appid"));
    assertFalse(client.body.has("openid"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresShopForUnifiedMerchant() throws Exception {
    PointsNotifyRequest request = unifiedPoints();
    request.setShopName(null);
    service.notifyPoints(request);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresOpenIdWithAppId() throws Exception {
    PointsNotifyRequest request = unifiedPoints();
    request.setAppid("app");
    service.notifyPoints(request);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCustomerForDefaultPoints() throws Exception {
    PointsNotifyRequest request = unifiedPoints();
    request.setPointType(null);
    service.notifyPoints(request);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedNetworkClient() throws Exception {
    new WxPayServiceJoddHttpImpl().getBusinessCircleService().notifyPoints(unifiedPoints());
  }
}
