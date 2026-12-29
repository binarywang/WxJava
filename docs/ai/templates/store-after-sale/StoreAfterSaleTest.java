package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import example.wxjava.StoreAfterSaleService.Cases;
import example.wxjava.StoreAfterSaleService.Grant;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class StoreAfterSaleTest {
  private static final String URL = "/wechat/store/after-sales/{localId}/refresh";
  private static final String ID = "009223372036854775809";
  private static final String ORDER = "000123";
  private static final String REFUNDED = "MERCHANT_REFUND_SUCCESS";
  private static final String RETURNED = "MERCHANT_RETURN_SUCCESS";
  private static final long TIME = 3000000001L;
  private static final Grant FIRST = new Grant("admin", "north", "first", ID, ORDER, TIME - 1);

  private static MockMvc mvc(WxStoreService store, Cases cases) {
    when(store.getConfig().getAppid()).thenReturn("north");
    when(cases.find("admin", "north", "first")).thenReturn(FIRST);
    return MockMvcBuilders.standaloneSetup(new StoreAfterSaleController(new StoreAfterSaleService(store, cases))).build();
  }

  private static AfterSaleInfoResponse response(String id, String order, String type, String status, Long time) {
    AfterSaleInfo info = new AfterSaleInfo();
    info.setAfterSaleOrderId(id);
    info.setOrderId(order);
    info.setType(type);
    info.setStatus(status);
    info.setUpdateTime(time);
    info.setOpenid("private");
    AfterSaleInfoResponse result = new AfterSaleInfoResponse();
    result.setInfo(info);
    return result;
  }

  @Test
  public void separatesTwoCasesForOneOrder() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Cases cases = mock(Cases.class);
    MockMvc mvc = mvc(store, cases);
    Grant second = new Grant("admin", "north", "second", "002", ORDER, 0);
    when(cases.find("admin", "north", "second")).thenReturn(second);
    when(store.getAfterSaleService().get(ID)).thenReturn(response(ID, ORDER, "REFUND", REFUNDED, TIME));
    when(store.getAfterSaleService().get("002")).thenReturn(response("002", ORDER, "RETURN", RETURNED, TIME));
    when(cases.save(FIRST, "REFUND", REFUNDED, TIME)).thenReturn(true);
    when(cases.save(second, "RETURN", RETURNED, TIME)).thenReturn(true);
    for (Grant grant : Arrays.asList(FIRST, second)) {
      String body = mvc.perform(post(URL, grant.localId).principal(() -> "admin"))
          .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
          .andReturn().getResponse().getContentAsString();
      JsonNode data = new ObjectMapper().readTree(body);
      assertEquals(data.size(), 3);
      assertEquals(data.get("type").asText(), grant == FIRST ? "REFUND" : "RETURN");
      assertEquals(data.get("status").asText(), grant == FIRST ? REFUNDED : RETURNED);
      assertEquals(data.get("updateTime").asLong(), TIME);
    }
    verify(store.getAfterSaleService()).get(FIRST.afterSaleId);
    verify(store.getAfterSaleService()).get(second.afterSaleId);
    verify(cases).save(FIRST, "REFUND", REFUNDED, TIME);
    verify(cases).save(second, "RETURN", RETURNED, TIME);
  }

  @Test
  public void blocksUnauthorizedAndMismatchedBindings() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Cases cases = mock(Cases.class);
    MockMvc mvc = mvc(store, cases);
    mvc.perform(post(URL, "first")).andExpect(status().isUnauthorized());
    mvc.perform(post(URL, "first").principal(() -> "other")).andExpect(status().isForbidden());
    for (Grant bad : Arrays.asList(new Grant("admin", "south", "first", ID, ORDER, 0),
        new Grant("other", "north", "first", ID, ORDER, 0), new Grant("admin", "north", "other", ID, ORDER, 0),
        new Grant("admin", "north", "first", " ", ORDER, 0), new Grant("admin", "north", "first", ID, null, 0))) {
      when(cases.find("admin", "north", "first")).thenReturn(bad);
      mvc.perform(post(URL, "first").principal(() -> "admin")).andExpect(status().isForbidden());
    }
    verify(store.getAfterSaleService(), never()).get(any());
  }

  @Test
  public void rejectsStaleOrUnrelatedResponsesBeforeReview() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Cases cases = mock(Cases.class);
    MockMvc mvc = mvc(store, cases);
    AfterSaleInfoResponse failed = response(ID, ORDER, "REFUND", REFUNDED, TIME);
    failed.setErrCode(1);
    for (AfterSaleInfoResponse bad : Arrays.asList(failed, null, new AfterSaleInfoResponse(),
        response("002", ORDER, "REFUND", REFUNDED, TIME), response(ID, "123", "REFUND", REFUNDED, TIME),
        response(ID, ORDER, "REFUND", REFUNDED, null), response(ID, ORDER, "REFUND", REFUNDED, TIME - 1),
        response(ID, ORDER, "unknown", "unknown", TIME - 2))) {
      when(store.getAfterSaleService().get(ID)).thenReturn(bad);
      mvc.perform(post(URL, "first").principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(cases, never()).review(any(), anyLong());
    verify(cases, never()).save(any(), any(), any(), anyLong());
  }

  @Test
  public void queuesNewUnknownValuesWithoutOverwriting() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Cases cases = mock(Cases.class);
    MockMvc mvc = mvc(store, cases);
    for (AfterSaleInfoResponse unknown : Arrays.asList(response(ID, ORDER, "REFUND_GOODS", RETURNED, TIME),
        response(ID, ORDER, "REFUND", "new", TIME), response(ID, ORDER, null, REFUNDED, TIME),
        response(ID, ORDER, "RETURN", null, TIME))) {
      when(store.getAfterSaleService().get(ID)).thenReturn(unknown);
      mvc.perform(post(URL, "first").principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(cases, times(4)).review(FIRST, TIME);
    verify(cases, never()).save(any(), any(), any(), anyLong());
  }

  @Test
  public void handlesWriteConflictAndUpstreamFailure() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Cases cases = mock(Cases.class);
    MockMvc mvc = mvc(store, cases);
    when(store.getAfterSaleService().get(ID)).thenReturn(response(ID, ORDER, "REFUND", REFUNDED, TIME))
        .thenThrow(WxErrorException.class);
    when(cases.save(FIRST, "REFUND", REFUNDED, TIME)).thenReturn(false);
    mvc.perform(post(URL, "first").principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(URL, "first").principal(() -> "admin")).andExpect(status().isBadGateway());
    verify(store.getAfterSaleService(), times(2)).get(ID);
    verify(cases).save(FIRST, "REFUND", REFUNDED, TIME);
  }
}
