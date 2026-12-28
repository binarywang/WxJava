package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaExpressServiceImpl;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import example.Parcels.Event;
import example.Parcels.Shipment;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;
import java.util.List;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Express.GET_PATH_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class TrackingAcceptance {
  private static final Shipment A = new Shipment("express-1", "buyer", "SF", "001");
  private static final Shipment B = new Shipment("express-2", "buyer", "TEST", "002");
  private static final String NODE = "{\"action_time\":2200000000,\"action_type\":3,\"action_msg\":\"private\"}";
  private final WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
  private final Parcels parcels = new Parcels();
  private final WxErrorException timeout = new WxErrorException("mock");
  private Shipment expected;
  private String response;
  private int calls;

  private TrackingAcceptance() throws WxErrorException {
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    when(wx.getExpressService()).thenReturn(new WxMaExpressServiceImpl(wx));
    when(wx.post(anyString(), anyString())).thenAnswer(call -> {
      calls++;
      assertEquals((String) call.getArgument(0), GET_PATH_URL);
      JsonObject json = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(json.get("order_id").getAsString(), expected.expressOrderId);
      assertEquals(json.get("openid").getAsString(), expected.openId);
      assertEquals(json.get("delivery_id").getAsString(), expected.deliveryId);
      assertEquals(json.get("waybill_id").getAsString(), expected.waybillId);
      if (response == null) {
        throw timeout;
      }
      return response;
    });
  }

  private static String path(Shipment shipment, String nodes) {
    JsonObject json = new JsonObject();
    json.addProperty("openid", shipment.openId);
    json.addProperty("delivery_id", shipment.deliveryId);
    json.addProperty("waybill_id", shipment.waybillId);
    if (nodes != null) {
      json.add("path_item_list", new Gson().fromJson(nodes, JsonArray.class));
      json.addProperty("path_item_num", json.getAsJsonArray("path_item_list").size());
    }
    return json.toString();
  }

  private void reject(String app, String session, String order, String parcel, int lookups) throws WxErrorException {
    when(wx.getWxMaConfig().getAppid()).thenReturn(app);
    int before = parcels.lookups;
    assertNull(TrackingAdapter.track(wx, parcels, session, order, parcel));
    assertEquals(parcels.lookups, before + lookups);
    assertEquals(calls, 0);
  }

  private List<Event> track(String parcel, Shipment shipment, String json) throws WxErrorException {
    expected = shipment;
    response = json;
    int before = calls;
    int loads = parcels.lookups;
    try {
      return TrackingAdapter.track(wx, parcels, "session", "local", parcel);
    } finally {
      assertEquals(parcels.lookups, loads + 1);
      assertEquals(calls, before + 1);
    }
  }

  private void run() throws Exception {
    List<String> first = Arrays.asList("app", "session", "local", "a");
    for (String blank : new String[]{null, "", "  "}) {
      reject(blank, "session", "local", "a", 0);
      reject("app", blank, "local", "a", 0);
      reject("app", "session", blank, "a", 0);
      reject("app", "session", "local", blank, 0);
      for (Shipment bad : new Shipment[]{new Shipment(blank, "u", "d", "w"), new Shipment("e", blank, "d", "w"),
          new Shipment("e", "u", blank, "w"), new Shipment("e", "u", "d", blank)}) {
        parcels.shipments.put(first, bad);
        reject("app", "session", "local", "a", 1);
      }
    }
    parcels.shipments.put(first, A);
    parcels.shipments.put(Arrays.asList("app", "session", "local", "b"), B);
    reject("other", "session", "local", "a", 1);
    reject("app", "other", "local", "a", 1);
    reject("app", "session", "other", "a", 1);
    reject("app", "session", "local", "other", 1);
    String nodes = "[" + NODE + "," + NODE + ",{\"action_time\":123,\"action_type\":1}]";
    List<Event> events = track("a", A, path(A, nodes));
    assertEquals(events.size(), 3);
    for (int i = 0; i < events.size(); i++) {
      assertEquals(events.get(i).time, i == 2 ? 123L : 2200000000L);
      assertEquals(events.get(i).type, i == 2 ? 1 : 3);
    }
    assertTrue(track("b", B, path(B, "[]")).isEmpty());
    assertTrue(track("a", A, path(A, null)).isEmpty());
    String valid = path(A, nodes);
    for (String bad : new String[]{"null", "{}", valid.replace("buyer", "other"), valid.replace("SF", "sf"),
        valid.replace("001", "002"), path(B, "[]"), path(A, "[" + NODE + ",null]"),
        path(A, "[{\"action_time\":1}]"), path(A, "[{\"action_type\":1}]")}) {
      assertThrows(IllegalStateException.class, () -> track("a", A, bad));
    }
    assertSame(expectThrows(WxErrorException.class, () -> track("b", B, null)), timeout);
  }

  public static void main(String[] args) throws Exception {
    new TrackingAcceptance().run();
  }
}
