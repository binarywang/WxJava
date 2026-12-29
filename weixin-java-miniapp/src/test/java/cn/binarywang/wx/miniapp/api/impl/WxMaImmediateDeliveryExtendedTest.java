package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.delivery.BindLocalAccountResponse;
import cn.binarywang.wx.miniapp.bean.delivery.DeliveryUpdateOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.DeliveryUpdateOrderResponse;
import cn.binarywang.wx.miniapp.bean.delivery.OpenDeliveryResponse;
import cn.binarywang.wx.miniapp.bean.delivery.RealMockUpdateOrderRequest;
import cn.binarywang.wx.miniapp.bean.delivery.RealMockUpdateOrderResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** 即时配送扩展接口单元测试。 */
public class WxMaImmediateDeliveryExtendedTest {

  private static final String OPEN_DELIVERY_URL =
      "https://api.weixin.qq.com/cgi-bin/express/local/business/open";
  private static final String BIND_LOCAL_ACCOUNT_URL =
      "https://api.weixin.qq.com/cgi-bin/express/local/business/shop/add";
  private static final String REAL_MOCK_UPDATE_ORDER_URL =
      "https://api.weixin.qq.com/cgi-bin/express/local/business/realmock_update_order";
  private static final String DELIVERY_UPDATE_ORDER_URL =
      "https://api.weixin.qq.com/cgi-bin/express/local/delivery/update_order";

  @Test
  public void testOpenDelivery() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(OPEN_DELIVERY_URL, "{}"))
        .thenReturn("{\"resultcode\":0,\"resultmsg\":\"ok\"}");

    OpenDeliveryResponse response = new WxMaImmediateDeliveryServiceImpl(service).openDelivery();
    assertTrue(response.success());
    assertEquals(response.getResultCode().intValue(), 0);
    assertEquals(response.getResultMsg(), "ok");
  }

  @Test
  public void testOpenDeliveryError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(OPEN_DELIVERY_URL, "{}"))
        .thenReturn("{\"errcode\":40001,\"errmsg\":\"invalid credential\"}");
    try {
      new WxMaImmediateDeliveryServiceImpl(service).openDelivery();
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
    }
  }

  @Test
  public void testBindLocalAccount() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(BIND_LOCAL_ACCOUNT_URL, "{\"delivery_id\":\"SFTC\"}"))
        .thenReturn("{\"resultcode\":0,\"resultmsg\":\"ok\"}");

    BindLocalAccountResponse response =
        new WxMaImmediateDeliveryServiceImpl(service).bindLocalAccount("SFTC");
    assertTrue(response.success());
    assertEquals(response.getResultCode().intValue(), 0);
    assertEquals(response.getResultMsg(), "ok");
  }

  @Test
  public void testBindLocalAccountDeliveryError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(BIND_LOCAL_ACCOUNT_URL, "{\"delivery_id\":\"UNKNOWN\"}"))
        .thenReturn("{\"resultcode\":9300501,\"resultmsg\":\"运力不支持\"}");
    try {
      new WxMaImmediateDeliveryServiceImpl(service).bindLocalAccount("UNKNOWN");
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorMsg(), "运力不支持");
    }
  }

  @Test
  public void testRealMockUpdateOrder() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(REAL_MOCK_UPDATE_ORDER_URL), any(Object.class)))
        .thenReturn("{\"resultcode\":0,\"resultmsg\":\"ok\"}");

    RealMockUpdateOrderRequest request =
        new RealMockUpdateOrderRequest()
            .setShopId("1534713176")
            .setShopOrderId("order_001")
            .setOrderStatus(102)
            .setActionTime(1700000000L)
            .setActionMsg("已分配骑手")
            .setDeliverySign("mock-sign");

    RealMockUpdateOrderResponse response =
        new WxMaImmediateDeliveryServiceImpl(service).realMockUpdateOrder(request);
    assertTrue(response.success());

    ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
    verify(service).post(eq(REAL_MOCK_UPDATE_ORDER_URL), captor.capture());
    RealMockUpdateOrderRequest sent = (RealMockUpdateOrderRequest) captor.getValue();
    assertEquals(sent.getShopId(), "1534713176");
    assertEquals(sent.getShopOrderId(), "order_001");
    assertEquals(sent.getOrderStatus().intValue(), 102);
    assertEquals(sent.getDeliverySign(), "mock-sign");
    assertFalse(request.toString().contains("mock-sign"));
  }

  @Test
  public void testUpdateDeliveryOrderAndSanitize() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(DELIVERY_UPDATE_ORDER_URL), any(Object.class)))
        .thenReturn("{\"resultcode\":0,\"resultmsg\":\"ok\"}")
        .thenReturn("{\"errcode\":40097,\"errmsg\":\"rider 13800000000 invalid\"}");

    DeliveryUpdateOrderRequest request =
        new DeliveryUpdateOrderRequest()
            .setWxToken("wx-token-1")
            .setOrderStatus(102)
            .setWaybillId("waybill-1")
            .setActionTime(1700000000L)
            .setActionMsg("骑手已接单")
            .setAgent(
                new DeliveryUpdateOrderRequest.Agent()
                    .setName("李四")
                    .setPhone("13800000000")
                    .setIsPhoneEncrypted(0))
            .setShopId("shop-1")
            .setShopOrderId("order-1")
            .setShopNo("no-1")
            .setWxaPath("pages/order/detail")
            .setExpectedDeliveryTime(1700001800L);

    DeliveryUpdateOrderResponse response =
        new WxMaImmediateDeliveryServiceImpl(service).updateDeliveryOrder(request);
    assertTrue(response.success());
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(DELIVERY_UPDATE_ORDER_URL));
    assertFalse(request.toString().contains("wx-token-1"));
    assertFalse(request.toString().contains("13800000000"));
    assertFalse(request.getAgent().toString().contains("李四"));
    assertFalse(request.getAgent().toString().contains("13800000000"));

    try {
      new WxMaImmediateDeliveryServiceImpl(service).updateDeliveryOrder(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("13800000000"));
    }
  }
}
