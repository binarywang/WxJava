package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.order.OrderInfo;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import example.wxjava.StoreOrderService.Grant;
import example.wxjava.StoreOrderService.Snapshots;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class StoreOrderTest {
  private static final String URL = "/wechat/store/orders/local/refresh";
  private static final String ID = "009223372036854775809";
  private static final Grant GRANT = new Grant("admin", "north", "local", ID, 100);

  private static MockMvc mvc(WxStoreService store, Snapshots snapshots) {
    when(store.getConfig().getAppid()).thenReturn("north");
    when(snapshots.authorize("admin", "north", "local")).thenReturn(GRANT);
    return MockMvcBuilders.standaloneSetup(new StoreOrderController(new StoreOrderService(store, snapshots))).build();
  }

  private static OrderInfoResponse response(String id, Integer status, Integer time) {
    OrderInfo order = new OrderInfo();
    order.setOrderId(id);
    order.setStatus(status);
    order.setUpdateTime(time);
    order.setOpenid("private");
    OrderInfoResponse response = new OrderInfoResponse();
    response.setOrder(order);
    return response;
  }

  @Test
  public void queriesMaskedOrderByAuthorizedStringAndReturnsOnlySavedFields() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Snapshots snapshots = mock(Snapshots.class);
    MockMvc mvc = mvc(store, snapshots);
    when(store.getOrderService().getOrder(ID, true)).thenReturn(response(ID, 21, 101));
    when(snapshots.saveIfNewer(GRANT, 21, 101)).thenReturn(true);
    byte[] body = mvc.perform(post(URL).principal(() -> "admin").param("orderId", "other").param("appId", "south"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
        .andReturn().getResponse().getContentAsByteArray();
    JsonNode saved = new ObjectMapper().readTree(body);
    assertEquals(saved.size(), 2);
    assertEquals(saved.get("status").asInt(), 21);
    assertEquals(saved.get("updateTime").asInt(), 101);
    verify(store.getOrderService()).getOrder(GRANT.storeOrderId, true);
    verify(snapshots).saveIfNewer(GRANT, 21, 101);
  }

  @Test
  public void rejectsUnauthenticatedCrossShopOrUnboundOrders() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Snapshots snapshots = mock(Snapshots.class);
    MockMvc mvc = mvc(store, snapshots);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "other")).andExpect(status().isForbidden());
    for (Grant wrong : new Grant[]{new Grant("admin", "south", "local", ID, 100),
        new Grant("other", "north", "local", ID, 100), new Grant("admin", "north", "other", ID, 100),
        new Grant("admin", "north", "local", " ", 100)}) {
      when(snapshots.authorize("admin", "north", "local")).thenReturn(wrong);
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isForbidden());
    }
    verify(store.getOrderService(), never()).getOrder(anyString(), anyBoolean());
    verify(store.getOrderService(), never()).getOrder(anyString());
  }

  @Test
  public void rejectsInvalidResponsesWithoutLeakingOrSavingThem() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Snapshots snapshots = mock(Snapshots.class);
    MockMvc mvc = mvc(store, snapshots);
    OrderInfoResponse failed = response(ID, 20, 101);
    failed.setErrCode(1);
    failed.setErrMsg("private");
    when(store.getOrderService().getOrder(ID, true)).thenReturn(null)
        .thenReturn(failed, new OrderInfoResponse(), response("other", 20, 101), response(ID, null, 101),
            response(ID, 20, null), response(ID, 20, 0)).thenThrow(new WxErrorException("private"));
    for (int i = 0; i < 8; i++) {
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verify(snapshots, never()).saveIfNewer(any(), anyInt(), anyInt());
  }

  @Test
  public void rejectsSameSecondLateUnknownAndLostConcurrentUpdates() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Snapshots snapshots = mock(Snapshots.class);
    MockMvc mvc = mvc(store, snapshots);
    when(store.getOrderService().getOrder(ID, true)).thenReturn(response(ID, 100, 100), response(ID, 250, 99),
        response(ID, 9999, 101), response(ID, 20, 102));
    when(snapshots.saveIfNewer(GRANT, 20, 102)).thenReturn(false);
    for (int i = 0; i < 4; i++) {
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict()).andExpect(content().string(""));
    }
    verify(snapshots).saveIfNewer(any(), anyInt(), anyInt());
    verify(snapshots).saveIfNewer(GRANT, 20, 102);
  }
}
