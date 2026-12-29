package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressGetOrderRequest;
import example.wxjava.MiniappLogisticsService.Parcels;
import example.wxjava.MiniappLogisticsService.Shipment;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MiniappLogisticsTest {
  private static final String URL = "/wechat/miniapp/orders/local/parcels/{parcelId}/track";
  private static final Shipment FIRST = new Shipment("express1", "buyer", "carrier", "bill1");

  private static MockMvc endpoint(WxMaService wx, Parcels parcels) {
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(
        new MiniappLogisticsController(new MiniappLogisticsService(wx, parcels))).build();
  }

  private static WxMaExpressPath path(String bill, String items) {
    return WxMaExpressPath.fromJson("{\"openid\":\"buyer\",\"delivery_id\":\"carrier\",\"waybill_id\":\""
        + bill + "\",\"path_item_list\":" + items + "}");
  }

  @Test
  public void isolatesParcelsAndOmitsCourierMessages() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Parcels parcels = mock(Parcels.class);
    MockMvc mvc = endpoint(wx, parcels);
    when(parcels.find("app", "user", "local", "one")).thenReturn(FIRST);
    when(parcels.find("app", "user", "local", "two")).thenReturn(new Shipment("express2", "buyer", "carrier", "bill2"));
    String item = "{\"action_time\":4000000000,\"action_type\":3,\"action_msg\":\"private\"}";
    when(wx.getExpressService().getPath(WxMaExpressGetOrderRequest.builder()
        .orderId("express1").openid("buyer").deliveryId("carrier").waybillId("bill1").build()))
        .thenReturn(path("bill1", "[" + item + "," + item + "]"));
    when(wx.getExpressService().getPath(WxMaExpressGetOrderRequest.builder()
        .orderId("express2").openid("buyer").deliveryId("carrier").waybillId("bill2").build()))
        .thenReturn(path("bill2", "null"));
    mvc.perform(get(URL, "one").principal(() -> "user").param("waybillId", "bill2").param("openid", "other"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(content().string("[{\"time\":4000000000,\"type\":3},{\"time\":4000000000,\"type\":3}]"));
    mvc.perform(get(URL, "two").principal(() -> "user")).andExpect(status().isOk()).andExpect(content().string("[]"));
    verify(wx.getExpressService()).getPath(WxMaExpressGetOrderRequest.builder()
        .orderId("express1").openid("buyer").deliveryId("carrier").waybillId("bill1").build());
  }

  @Test
  public void rejectsMissingOwnershipAndIncompleteRecordsLocally() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Parcels parcels = mock(Parcels.class);
    MockMvc mvc = endpoint(wx, parcels);
    mvc.perform(get(URL, "one")).andExpect(status().isUnauthorized());
    verifyNoInteractions(parcels);
    when(parcels.find("app", "user", "local", "one")).thenReturn(new Shipment("express1", " ", "carrier", "bill1"));
    mvc.perform(get(URL, "one").principal(() -> "other")).andExpect(status().isNotFound());
    mvc.perform(get(URL, "one").principal(() -> "user")).andExpect(status().isNotFound());
    verify(wx.getExpressService(), never()).getPath(any());
  }

  @Test
  public void neverReturnsMismatchedOrPartialResults() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Parcels parcels = mock(Parcels.class);
    MockMvc mvc = endpoint(wx, parcels);
    when(parcels.find("app", "user", "local", "one")).thenReturn(FIRST);
    WxMaExpressPath otherBuyer = path("bill1", "[]");
    otherBuyer.setOpenid("other");
    WxMaExpressPath otherCarrier = path("bill1", "[]");
    otherCarrier.setDeliveryId("other");
    when(wx.getExpressService().getPath(any())).thenReturn(null, otherBuyer, otherCarrier, path("bill2", "[]"),
        path("bill1", "[{\"action_time\":123,\"action_type\":1},{}]")).thenThrow(new WxErrorException("private"));
    for (int i = 0; i < 6; i++) {
      mvc.perform(get(URL, "one").principal(() -> "user")).andExpect(status().isBadGateway())
          .andExpect(content().string(""));
    }
    verify(wx.getExpressService(), times(6)).getPath(any());
  }
}
