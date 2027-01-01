package example;

import com.binarywang.wxjava.store.api.WxStoreOrderService;
import com.binarywang.wxjava.store.api.impl.WxStoreServiceImpl;
import com.binarywang.wxjava.store.config.WxStoreConfig;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.api.impl.WxStoreOrderServiceImpl;
import com.binarywang.wxjava.store.bean.order.OrderInfoParam;
import com.binarywang.wxjava.store.enums.WxOrderStatus;
import me.chanjar.weixin.common.error.WxErrorException;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.ORDER_GET_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class ShopOrderAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private static final String ORDER = "009223372036854775809";
  private final WxStoreServiceImpl wx = mock(WxStoreServiceImpl.class, CALLS_REAL_METHODS);
  private final Snapshots store;
  private final WxErrorException timeout = new WxErrorException("mock");
  private int calls;
  private String response;
  private Runnable duringQuery = () -> { };

  private ShopOrderAcceptance(String app, String orderId) throws WxErrorException {
    store = new Snapshots("admin", app, "local", orderId, 20, 100);
    doReturn(mock(WxStoreConfig.class)).when(wx).getConfig();
    when(wx.getConfig().getAppid()).thenReturn(app);
    when(wx.getOrderService()).thenReturn(sdk.observe(new WxStoreOrderServiceImpl(wx)));
    doAnswer(call -> {
      calls++;
      assertEquals(store.reads, calls);
      OrderInfoParam param = JsonUtils.decode((String) call.getArgument(2), OrderInfoParam.class);
      assertEquals(param.getOrderId(), orderId);
      assertEquals(param.getEncodeSensitiveInfo(), Boolean.TRUE);
      if (response == null) {
        throw timeout;
      }
      duringQuery.run();
      return response;
    }).when(wx).executeWithoutLog(any(), eq(ORDER_GET_URL), anyString());
  }

  private ShopOrderAcceptance() throws WxErrorException {
    this("north", ORDER);
  }

  private static String json(String id, Integer status, Integer time) {
    return "{\"errcode\":0,\"order\":{\"order_id\":\"" + id + "\",\"status\":" + status
        + ",\"create_time\":42,\"update_time\":" + time + "}}";
  }

  private boolean refresh(String json) throws WxErrorException {
    response = json;
    return ShopOrderAdapter.refresh(wx, store, "admin", "local");
  }

  private void deny(String app, String user, String local, int reads) throws WxErrorException {
    when(wx.getConfig().getAppid()).thenReturn(app);
    assertFalse(ShopOrderAdapter.refresh(wx, store, user, local));
    assertEquals(store.reads, reads);
    assertEquals(store.writes + calls, 0);
  }

  private void unchanged(String json) throws WxErrorException {
    int writes = store.writes;
    int time = store.updatedAt;
    int status = store.status;
    int before = calls;
    assertFalse(refresh(json));
    assertEquals(calls, before + 1);
    assertEquals(store.writes, writes);
    assertEquals(store.updatedAt, time);
    assertEquals(store.status, status);
  }

  private void accept(String id, int status, int time) throws WxErrorException {
    assertTrue(refresh(json(id, status, time)));
    assertEquals(calls, 1);
    assertEquals(store.writes, 1);
    assertEquals(store.status, status);
    assertEquals(store.updatedAt, time);
    unchanged(json(id, status, time));
    unchanged(json(id, 250, time));
    unchanged(json(id, 100, time - 1));
  }

  public static void main(String[] args) throws Exception {
    for (WxOrderStatus status : WxOrderStatus.values()) {
      new ShopOrderAcceptance().accept(ORDER, status.getKey(), 1700000001);
    }
    new ShopOrderAcceptance("south", "00012").accept("00012", 21, 101);
    for (String blank : new String[]{null, "", "  "}) {
      new ShopOrderAcceptance().deny(blank, "admin", "local", 0);
      new ShopOrderAcceptance().deny("north", blank, "local", 0);
      new ShopOrderAcceptance().deny("north", "admin", blank, 0);
      new ShopOrderAcceptance("north", blank).deny("north", "admin", "local", 1);
    }
    new ShopOrderAcceptance().deny("other", "admin", "local", 1);
    new ShopOrderAcceptance().deny("north", "other", "local", 1);
    new ShopOrderAcceptance().deny("north", "admin", "other", 1);
    String valid = json(ORDER, 30, 102);
    for (String bad : new String[]{"", "{}", valid.replace("errcode\":0", "errcode\":1"),
        valid.replace("order_id", "missing"), json(ORDER.substring(2), 30, 102),
        json(ORDER, null, 102), json(ORDER, 999, 102), json(ORDER, 30, null)}) {
      new ShopOrderAcceptance().unchanged(bad);
    }
    ShopOrderAcceptance initial = new ShopOrderAcceptance();
    initial.store.updatedAt = -1;
    initial.unchanged(json(ORDER, 30, 0));
    ShopOrderAcceptance missing = new ShopOrderAcceptance();
    WxStoreOrderService api = mock(WxStoreOrderService.class);
    when(missing.wx.getOrderService()).thenReturn(api);
    assertFalse(missing.refresh(valid));
    verify(api).getOrder(ORDER, true);
    assertEquals(missing.store.writes, 0);
    ShopOrderAcceptance late = new ShopOrderAcceptance();
    late.duringQuery = () -> {
      late.store.updatedAt = 103;
      late.store.status = 100;
    };
    assertFalse(late.refresh(valid));
    assertEquals(late.store.writes, 1);
    assertEquals(late.store.status, 100);
    assertEquals(late.store.updatedAt, 103);
    ShopOrderAcceptance revoked = new ShopOrderAcceptance();
    revoked.duringQuery = () -> revoked.store.revoked = true;
    assertFalse(revoked.refresh(valid));
    assertEquals(revoked.store.status, 20);
    ShopOrderAcceptance failed = new ShopOrderAcceptance();
    assertSame(expectThrows(WxErrorException.class, () -> failed.refresh(null)), failed.sdk.failure());
    assertEquals(failed.calls, 1);
    assertEquals(failed.store.writes, 0);
    failed.store.failure = new IllegalStateException("mock");
    assertSame(expectThrows(IllegalStateException.class, () -> failed.refresh(valid)), failed.store.failure);
    assertEquals(failed.store.writes, 1);
  }
}
