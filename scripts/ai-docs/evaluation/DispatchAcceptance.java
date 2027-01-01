package example;

import com.binarywang.wxjava.store.api.WxStoreOrderService;
import com.binarywang.wxjava.store.api.impl.WxStoreServiceImpl;
import com.binarywang.wxjava.store.config.WxStoreConfig;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.api.impl.WxStoreOrderServiceImpl;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.delivery.DeliverySendParam;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoParam;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.util.ResponseUtils;
import example.Shipments.*;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Delivery.DELIVERY_SEND_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.ORDER_GET_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class DispatchAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private static final String ID = "009223372036854775809";
  private static final String READY = "{\"errcode\":0,\"order\":{\"order_id\":\"" + ID
      + "\",\"status\":20,\"aftersale_detail\":{\"on_aftersale_order_cnt\":0}}}";
  private static final Box FIRST = new Box("SF", "001", Arrays.asList(new Line("p", "s", 2), new Line("p", "t", 1)));
  private static final Box LAST = new Box("TEST", "002", Arrays.asList(new Line("p", "s", 1), new Line("q", "s", 1)));
  private final WxStoreServiceImpl wx = mock(WxStoreServiceImpl.class, CALLS_REAL_METHODS);
  private final Shipments store;
  private String order = READY;
  private String result = "{\"errcode\":0}";
  private Exception failure;
  private int reads;
  private int sends;

  private DispatchAcceptance(String app, String id, List<Box> boxes) throws WxErrorException {
    Batch batch = new Batch(id, boxes);
    batch.available.put(Arrays.asList("p", "s"), 3);
    batch.available.put(Arrays.asList("p", "t"), 1);
    batch.available.put(Arrays.asList("q", "s"), 1);
    store = new Shipments(app, batch);
    doReturn(mock(WxStoreConfig.class)).when(wx).getConfig();
    when(wx.getConfig().getAppid()).thenReturn(app);
    when(wx.getOrderService()).thenReturn(sdk.observe(new WxStoreOrderServiceImpl(wx)));
    doAnswer(call -> {
      reads++;
      assertEquals(store.loads, 1);
      assertEquals(store.attempts, 0);
      OrderInfoParam param = JsonUtils.decode((String) call.getArgument(2), OrderInfoParam.class);
      assertEquals(param.getOrderId(), id);
      assertEquals(param.getEncodeSensitiveInfo(), Boolean.TRUE);
      if (order == null) {
        throw failure;
      }
      return order;
    }).when(wx).executeWithoutLog(any(), eq(ORDER_GET_URL), anyString());
    doAnswer(call -> {
      sends++;
      assertTrue(store.reserved);
      assertEquals(store.writes, 0);
      assertEquals(reads, 1);
      DeliverySendParam param = JsonUtils.decode((String) call.getArgument(2), DeliverySendParam.class);
      assertEquals(param.getOrderId(), id);
      assertEquals(param.getDeliveryList().size(), boxes.size());
      for (int i = 0; i < boxes.size(); i++) {
        Box box = boxes.get(i);
        DeliveryInfo info = param.getDeliveryList().get(i);
        assertEquals(info.getDeliveryId(), box.carrier);
        assertEquals(info.getWaybillId(), box.waybill);
        assertEquals(info.getDeliverType(), Integer.valueOf(1));
        assertEquals(info.getProductInfos().size(), box.lines.size());
        for (int j = 0; j < box.lines.size(); j++) {
          Line line = box.lines.get(j);
          FreightProductInfo product = info.getProductInfos().get(j);
          assertEquals(product.getProductId(), line.product);
          assertEquals(product.getSkuId(), line.sku);
          assertEquals(product.getProductCnt().intValue(), line.count);
        }
      }
      if (failure != null) {
        throw failure;
      }
      return result;
    }).when(wx).executeWithoutLog(any(), eq(DELIVERY_SEND_URL), anyString());
  }

  private DispatchAcceptance() throws WxErrorException {
    this("shop", ID, Arrays.asList(FIRST, LAST));
  }

  private boolean send() throws WxErrorException {
    return DispatchAdapter.send(wx, store, "staff", "batch");
  }

  private void deny(String app, String user, String batch, int loads) throws WxErrorException {
    when(wx.getConfig().getAppid()).thenReturn(app);
    assertFalse(DispatchAdapter.send(wx, store, user, batch));
    assertEquals(store.loads, loads);
    assertEquals(reads + sends + store.attempts + store.writes, 0);
  }

  private void deliver(Outcome expected) throws Exception {
    Exception error = failure == null ? store.failure : failure;
    if (error == null) {
      assertEquals(send(), expected == Outcome.ACCEPTED);
    } else {
      assertSame(expectThrows(Exception.class, this::send), failure == null ? error : sdk.failure());
    }
    assertEquals(store.outcome, expected);
    assertFalse(send());
    assertEquals(store.attempts, 1);
    assertEquals(store.writes, 1);
    assertEquals(sends, 1);
    assertEquals(reads, 1);
  }

  private static void invalid(List<Box> boxes) throws WxErrorException {
    new DispatchAcceptance("shop", ID, boxes).deny("shop", "staff", "batch", 1);
  }

  public static void main(String[] args) throws Exception {
    new DispatchAcceptance().deliver(Outcome.ACCEPTED);
    DispatchAcceptance partial = new DispatchAcceptance("south", "00042", Collections.singletonList(LAST));
    partial.order = READY.replace(ID, "00042").replace(":20", ":21");
    partial.deliver(Outcome.ACCEPTED);
    for (String blank : new String[]{null, "", " "}) {
      new DispatchAcceptance().deny(blank, "staff", "batch", 0);
      new DispatchAcceptance().deny("shop", blank, "batch", 0);
      new DispatchAcceptance().deny("shop", "staff", blank, 0);
      new DispatchAcceptance("shop", blank, Arrays.asList(FIRST)).deny("shop", "staff", "batch", 1);
      invalid(Arrays.asList(new Box(blank, "a", FIRST.lines)));
      invalid(Arrays.asList(new Box("SF", blank, FIRST.lines)));
    }
    new DispatchAcceptance().deny("other", "staff", "batch", 1);
    new DispatchAcceptance().deny("shop", "other", "batch", 1);
    new DispatchAcceptance().deny("shop", "staff", "other", 1);
    invalid(null);
    invalid(Collections.emptyList());
    invalid(Arrays.asList(FIRST, null));
    invalid(Arrays.asList(new Box("SF", "b", null)));
    invalid(Arrays.asList(new Box("SF", "b", Collections.emptyList())));
    invalid(Arrays.asList(LAST, new Box("TEST", "002", Arrays.asList(new Line("p", "s", 1)))));
    for (Line bad : new Line[]{null, new Line("p", "s", 0), new Line("p", "s", -1), new Line("p", "s", 2),
        new Line("p", "s", Integer.MAX_VALUE), new Line("p", " ", 1), new Line(null, "s", 1), new Line("x", "s", 1)}) {
      invalid(Arrays.asList(FIRST, new Box("SF", "003", Collections.singletonList(bad))));
    }
    for (String bad : new String[]{"{}", READY.replace("errcode\":0", "errcode\":1"), READY.replace(ID, "42"),
        READY.replace(":20", ":30"), READY.replace(":20", ":10"), READY.replace(":20", ":null"),
        READY.replace("cnt\":0", "cnt\":1"), READY.replace("cnt\":0", "cnt\":null"), READY.replace("aftersale_detail", "missing")}) {
      DispatchAcceptance trial = new DispatchAcceptance();
      trial.order = bad;
      assertFalse(trial.send());
      assertEquals(trial.reads, 1);
      assertEquals(trial.store.attempts + trial.sends + trial.store.writes, 0);
    }
    DispatchAcceptance race = new DispatchAcceptance();
    race.store.stale = true;
    assertFalse(race.send());
    assertEquals(race.store.attempts, 1);
    assertEquals(race.sends + race.store.writes, 0);
    DispatchAcceptance denied = new DispatchAcceptance();
    denied.result = "{\"errcode\":1}";
    denied.deliver(Outcome.REJECTED);
    DispatchAcceptance empty = new DispatchAcceptance();
    empty.result = "";
    empty.deliver(Outcome.UNKNOWN);
    DispatchAcceptance missing = new DispatchAcceptance();
    WxStoreOrderService api = mock(WxStoreOrderService.class);
    when(missing.wx.getOrderService()).thenReturn(api);
    when(api.getOrder(ID, true)).thenReturn(ResponseUtils.decode(READY, OrderInfoResponse.class));
    assertFalse(missing.send());
    verify(api).deliveryOrder(eq(ID), anyList());
    assertEquals(missing.store.outcome, Outcome.UNKNOWN);
    DispatchAcceptance query = new DispatchAcceptance();
    query.order = null;
    query.failure = new WxErrorException("mock");
    assertSame(expectThrows(WxErrorException.class, query::send), query.sdk.failure());
    assertEquals(query.reads, 1);
    assertEquals(query.sends + query.store.attempts + query.store.writes, 0);
    for (Exception ex : new Exception[]{new WxErrorException("mock"), new IllegalStateException("mock")}) {
      DispatchAcceptance trial = new DispatchAcceptance();
      trial.failure = ex;
      trial.deliver(Outcome.UNKNOWN);
    }
    DispatchAcceptance write = new DispatchAcceptance();
    write.store.failure = new IllegalStateException("write");
    write.deliver(null);
  }
}
