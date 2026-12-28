package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.businesscircle.ParkingStatusRequest;
import com.github.binarywang.wxpay.bean.businesscircle.PointsAuthorization;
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

  @Test
  public void queriesAuthorizationForBothMerchantTypes() throws Exception {
    String path = "/v3/businesscircle/user-authorizations/u%2F%2B%20x?appid=a%26b";
    client.expect("GET_SERIAL", path, "{\"openid\":\"u/+ x\",\"authorize_state\":\"UNAUTHORIZED\"}");
    PointsAuthorization state = service.queryAuthorization("u/+ x", "a&b", null);
    assertEquals(state.getOpenId(), "u/+ x");
    assertEquals(state.getAuthorizeState(), "UNAUTHORIZED");
    assertNull(state.getAuthorizeTime());
    client.expect("GET_SERIAL", path + "&sub_mchid=01",
      "{\"authorize_state\":\"DEAUTHORIZED\",\"authorize_time\":\"2025-01-01T00:00:00Z\","
        + "\"deauthorize_time\":\"2025-02-01T00:00:00Z\"}");
    state = service.queryAuthorization("u/+ x", "a&b", "01");
    assertEquals(state.getAuthorizeTime(), "2025-01-01T00:00:00Z");
    assertEquals(state.getDeauthorizeTime(), "2025-02-01T00:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresValidMemberId() throws Exception {
    service.queryAuthorization("..", "app", null);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsBlankSubMerchant() throws Exception {
    service.queryAuthorization("user", "app", "");
  }

  @Test
  public void distinguishesPendingAndAbsentPointsStatus() throws Exception {
    String path = "/v3/businesscircle/users/u%2B1/points/commit_status?appid=app";
    client.expect("GET_SERIAL", path + "&sub_mchid=002&brandid=3000000000", "{\"points_commit_status\":\"PENDING\"}");
    assertEquals(service.queryPointsCommitStatus("u+1", "app", 3000000000L, "002").getPointsCommitStatus(), "PENDING");
    client.expect("GET_SERIAL", path + "&brandid=1", "{}");
    assertNull(service.queryPointsCommitStatus("u+1", "app", 1L, null).getPointsCommitStatus());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPointsBrandId() throws Exception {
    service.queryPointsCommitStatus("open", "app", null, "002");
  }

  private ParkingStatusRequest parking() {
    return new ParkingStatusRequest().setBrandId(3000000000L).setAppId("app").setOpenId("user")
      .setPlateNumber("粤A00000").setState("IN").setTime(TIME);
  }

  @Test
  public void syncsEntryAndExitWithoutResponseBody() throws Exception {
    client.expect("POST_SERIAL", "/v3/businesscircle/parkings", "");
    ParkingStatusRequest request = parking();
    service.syncParking(request);
    assertEquals(client.body.toString(), "{\"brandid\":3000000000,\"appid\":\"app\",\"openid\":\"user\","
      + "\"plate_number\":\"粤A00000\",\"state\":\"IN\",\"time\":\"" + TIME + "\"}");
    service.syncParking(request.setSubMchId("002").setState("OUT"));
    assertEquals(client.body.get("state").getAsString(), "OUT");
    assertEquals(client.body.get("sub_mchid").getAsString(), "002");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnknownParkingState() throws Exception {
    service.syncParking(parking().setState("UNKNOWN"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPlateNumber() throws Exception {
    service.syncParking(parking().setPlateNumber(null));
  }
}
