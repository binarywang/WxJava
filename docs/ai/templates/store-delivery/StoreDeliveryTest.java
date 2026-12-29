package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.delivery.FreightProductInfo;
import com.binarywang.wxjava.store.bean.order.AfterSaleDetail;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import example.wxjava.StoreDeliveryService.Batch;
import example.wxjava.StoreDeliveryService.Outcome;
import example.wxjava.StoreDeliveryService.Shipments;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.InOrder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class StoreDeliveryTest {
  private static final String URL = "/wechat/store/shipments/local/send";
  private static final String ID = "001234567890123456789";

  private static DeliveryInfo box(String label, int count) {
    FreightProductInfo item = new FreightProductInfo();
    item.setProductId("01");
    item.setSkuId("02");
    item.setProductCnt(count);
    DeliveryInfo box = new DeliveryInfo();
    box.setDeliverType(1);
    box.setDeliveryId("SF");
    box.setWaybillId(label);
    box.setProductInfos(Collections.singletonList(item));
    return box;
  }

  private static Batch batch(DeliveryInfo... boxes) {
    return new Batch("admin", "north", "local", ID, 1, Arrays.asList(boxes),
        Collections.singletonMap("01", Collections.singletonMap("02", 3)));
  }

  private static OrderInfoResponse order(String id, int status, Integer active) {
    AfterSaleDetail detail = new AfterSaleDetail();
    detail.setOnAfterSaleOrderCnt(active);
    OrderInfo order = new OrderInfo();
    order.setOrderId(id);
    order.setStatus(status);
    order.setAfterSaleDetail(detail);
    OrderInfoResponse response = new OrderInfoResponse();
    response.setOrder(order);
    return response;
  }

  private static MockMvc mvc(WxStoreService store, Shipments shipments) {
    when(store.getConfig().getAppid()).thenReturn("north");
    return MockMvcBuilders.standaloneSetup(new StoreDeliveryController(new StoreDeliveryService(store, shipments))).build();
  }

  @Test
  public void reservesBeforeSendingSplitShipmentOnlyOnce() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Shipments shipments = mock(Shipments.class);
    Batch batch = batch(box("001", 1), box("002", 2));
    when(shipments.find("admin", "north", "local")).thenReturn(batch);
    when(shipments.reserve(batch)).thenReturn(true, false);
    when(store.getOrderService().getOrder(ID, true)).thenReturn(order(ID, 21, 0));
    when(store.getOrderService().deliveryOrder(ID, batch.packages)).thenReturn(new WxStoreBaseResponse());
    MockMvc mvc = mvc(store, shipments);
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isNoContent());
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    verify(store.getOrderService()).deliveryOrder(ID, batch.packages);
    InOrder sequence = inOrder(shipments, store.getOrderService());
    sequence.verify(shipments).reserve(batch);
    sequence.verify(store.getOrderService()).deliveryOrder(ID, batch.packages);
    sequence.verify(shipments).record(batch, Outcome.ACCEPTED);
  }

  @Test
  public void blocksUnauthorizedAndInvalidPackagesBeforeQuery() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Shipments shipments = mock(Shipments.class);
    MockMvc mvc = mvc(store, shipments);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "other")).andExpect(status().isForbidden());
    DeliveryInfo unknown = box("001", 1);
    unknown.getProductInfos().get(0).setSkuId("03");
    for (Batch bad : Arrays.asList(batch(), batch(unknown), batch(box("001", 0)), batch(box(" ", 1)),
        batch(box("001", 1), box("001", 1)), batch(box("001", 2), box("002", 2)),
        batch(box("001", 1), box("002", Integer.MAX_VALUE)))) {
      when(shipments.find("admin", "north", "local")).thenReturn(bad);
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(store.getOrderService(), never()).getOrder(any(), anyBoolean());
    verify(store.getOrderService(), never()).deliveryOrder(any(), any());
  }

  @Test
  public void checksOrderAndAfterSaleBeforeReservation() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Shipments shipments = mock(Shipments.class);
    Batch batch = batch(box("001", 1));
    when(shipments.find("admin", "north", "local")).thenReturn(batch);
    when(shipments.reserve(batch)).thenReturn(true);
    MockMvc mvc = mvc(store, shipments);
    for (OrderInfoResponse bad : Arrays.asList(order("other", 20, 0), order(ID, 30, 0),
        order(ID, 20, 1), order(ID, 21, null))) {
      when(store.getOrderService().getOrder(ID, true)).thenReturn(bad);
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(shipments, never()).reserve(any());
    verify(store.getOrderService(), never()).deliveryOrder(any(), any());
  }

  @Test
  public void separatesUncertainDeliveryFromExplicitFailure() throws Exception {
    // 用本地用例名区分 SDK 返回值、请求异常和登记失败。
    for (String scenario : Arrays.asList("decode", "rejected", "timeout", "empty", "write", "transport")) {
      WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
      Shipments shipments = mock(Shipments.class);
      Batch batch = batch(box("001", 1));
      when(shipments.find("admin", "north", "local")).thenReturn(batch);
      when(shipments.reserve(batch)).thenReturn(true, false);
      when(store.getOrderService().getOrder(ID, true)).thenReturn(order(ID, 20, 0));
      WxStoreBaseResponse result = new WxStoreBaseResponse();
      result.setErrCode("decode".equals(scenario) ? -99 : 1);
      if ("timeout".equals(scenario)) {
        when(store.getOrderService().deliveryOrder(ID, batch.packages)).thenThrow(WxErrorException.class);
      } else if ("transport".equals(scenario)) {
        when(store.getOrderService().deliveryOrder(ID, batch.packages)).thenThrow(IllegalStateException.class);
      } else {
        when(store.getOrderService().deliveryOrder(ID, batch.packages)).thenReturn("empty".equals(scenario) ? null : result);
      }
      if ("write".equals(scenario)) {
        doThrow(new IllegalStateException()).when(shipments).record(batch, Outcome.REJECTED);
      }
      MockMvc mvc = mvc(store, shipments);
      int expected = 202;
      switch (scenario) {
        case "timeout": expected = 502; break;
        case "transport":
        case "write": expected = 500; break;
        case "rejected": expected = 422; break;
        default: break;
      }
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().is(expected));
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
      verify(store.getOrderService()).deliveryOrder(ID, batch.packages);
      verify(shipments).record(batch, "rejected".equals(scenario) || "write".equals(scenario) ? Outcome.REJECTED : Outcome.UNKNOWN);
    }
  }
}
