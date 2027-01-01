package example;

import com.binarywang.wxjava.store.api.WxStoreAfterSaleService;
import com.binarywang.wxjava.store.api.impl.WxStoreServiceImpl;
import com.binarywang.wxjava.store.config.WxStoreConfig;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.api.impl.WxStoreAfterSaleServiceImpl;
import com.binarywang.wxjava.store.bean.after.AfterSaleIdParam;
import com.binarywang.wxjava.store.enums.AfterSaleStatus;
import com.google.gson.JsonObject;
import example.Cases.Entry;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Arrays;
import java.util.List;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.AfterSale.AFTER_SALE_GET_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class SaleReviewAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private static final String ORDER = "000456";
  private static final String ID = "009223372036854775809";
  private static final long TIME = 2200000000L;
  private final WxStoreServiceImpl wx = mock(WxStoreServiceImpl.class, CALLS_REAL_METHODS);
  private final WxStoreAfterSaleService api = sdk.observe(new WxStoreAfterSaleServiceImpl(wx));
  private final Cases cases = new Cases();
  private final WxErrorException timeout = new WxErrorException("mock");
  private String expected;
  private String response;
  private int calls;
  private Runnable concurrent = () -> { };

  private static List<String> key(String app, String local) {
    return Arrays.asList("admin", app, local);
  }

  private static Entry initial(String id) {
    return new Entry(id, ORDER, 100, "REFUND", "MERCHANT_PROCESSING");
  }

  private SaleReviewAcceptance() throws WxErrorException {
    cases.entries.put(key("shop", "a"), initial(ID));
    cases.entries.put(key("shop", "b"), initial("002"));
    cases.entries.put(key("south", "a"), initial("003"));
    doReturn(mock(WxStoreConfig.class)).when(wx).getConfig();
    when(wx.getAfterSaleService()).thenReturn(api);
    doAnswer(call -> {
      calls++;
      AfterSaleIdParam request = JsonUtils.decode((String) call.getArgument(2), AfterSaleIdParam.class);
      assertEquals(request.getAfterSaleOrderId(), expected);
      concurrent.run();
      if (response == null) {
        throw timeout;
      }
      return response;
    }).when(wx).executeWithoutLog(any(), eq(AFTER_SALE_GET_URL), anyString());
  }

  private static String json(String id, String type, String status, Long time) {
    JsonObject info = new JsonObject();
    info.addProperty("after_sale_order_id", id);
    info.addProperty("order_id", ORDER);
    info.addProperty("type", type);
    info.addProperty("status", status);
    info.addProperty("create_time", 30);
    info.addProperty("update_time", time);
    return "{\"errcode\":0,\"after_sale_order\":" + info + "}";
  }

  private boolean read(String app, String local, String json) throws WxErrorException {
    when(wx.getConfig().getAppid()).thenReturn(app);
    expected = cases.entries.get(key(app, local)).afterSaleId;
    response = json;
    calls = cases.reads = cases.alerts = cases.writes = 0;
    clearInvocations(api);
    try {
      return SaleReviewAdapter.refresh(wx, cases, "admin", local);
    } finally {
      assertEquals(cases.reads, 1);
      assertEquals(calls, 1);
      verify(api).get(expected);
      verifyNoMoreInteractions(api);
      verify(wx, never()).getOrderService();
    }
  }

  private void deny(String app, String operator, String local, int reads) throws WxErrorException {
    when(wx.getConfig().getAppid()).thenReturn(app);
    cases.reads = 0;
    assertFalse(SaleReviewAdapter.refresh(wx, cases, operator, local));
    assertEquals(cases.reads, reads);
    assertEquals(cases.writes + cases.alerts + calls, 0);
    verifyNoInteractions(api);
  }

  private void accept(String app, String local, String type, String status) throws WxErrorException {
    List<String> key = key(app, local);
    String id = cases.entries.get(key).afterSaleId;
    assertTrue(read(app, local, json(id, type, status, TIME)));
    assertEquals(cases.writes, 1);
    assertEquals(cases.alerts, 0);
    Entry saved = cases.entries.get(key);
    assertEquals(saved.type, type);
    assertEquals(saved.status, status);
    assertEquals(saved.updatedAt, TIME);
  }

  private void skip(String json, boolean review) throws WxErrorException {
    List<String> key = key("shop", "a");
    Entry old = cases.entries.get(key);
    cases.reviews.clear();
    assertFalse(read("shop", "a", json));
    assertSame(cases.entries.get(key), old);
    assertEquals(cases.writes, 0);
    assertEquals(cases.alerts, review ? 1 : 0);
    if (review) {
      assertEquals(cases.reviews.get(key), Long.valueOf(TIME));
    }
  }

  public static void main(String[] args) throws Exception {
    SaleReviewAcceptance trial = new SaleReviewAcceptance();
    for (String blank : new String[]{null, "", "  "}) {
      trial.deny(blank, "admin", "a", 0);
      trial.deny("shop", blank, "a", 0);
      trial.deny("shop", "admin", blank, 0);
      trial.cases.entries.put(key("shop", "invalid"), initial(blank));
      trial.deny("shop", "admin", "invalid", 1);
      trial.cases.entries.put(key("shop", "invalid"), new Entry(ID, blank, 1, null, null));
      trial.deny("shop", "admin", "invalid", 1);
    }
    trial.deny("other", "admin", "a", 1);
    trial.deny("shop", "other", "a", 1);
    trial.deny("shop", "admin", "other", 1);
    trial.accept("shop", "a", "REFUND", "MERCHANT_REFUND_SUCCESS");
    trial.accept("shop", "b", "RETURN", "MERCHANT_RETURN_SUCCESS");
    trial.accept("south", "a", "RETURN", "USER_WAIT_RETURN");
    assertEquals(trial.cases.entries.get(key("shop", "a")).status, "MERCHANT_REFUND_SUCCESS");
    assertEquals(trial.cases.entries.get(key("shop", "b")).status, "MERCHANT_RETURN_SUCCESS");
    for (AfterSaleStatus status : AfterSaleStatus.values()) {
      new SaleReviewAcceptance().accept("shop", "a", "RETURN", status.getKey());
    }
    String valid = json(ID, "REFUND", "MERCHANT_REFUND_SUCCESS", TIME);
    trial.skip(valid, false);
    trial.skip(json(ID, "OTHER", "NEW", TIME - 1), false);
    SaleReviewAcceptance missing = new SaleReviewAcceptance();
    when(missing.wx.getConfig().getAppid()).thenReturn("shop");
    doReturn(null).when(missing.api).get(ID);
    assertFalse(SaleReviewAdapter.refresh(missing.wx, missing.cases, "admin", "a"));
    verify(missing.api).get(ID);
    assertEquals(missing.cases.writes + missing.cases.alerts, 0);
    SaleReviewAcceptance check = new SaleReviewAcceptance();
    check.cases.entries.put(key("shop", "a"), new Entry(ID, ORDER, -1, null, null));
    check.skip(json(ID, "REFUND", "USER_CANCELD", 0L), false);
    check.cases.entries.put(key("shop", "a"), initial(ID));
    for (String bad : new String[]{"", "{}", valid.replace("errcode\":0", "errcode\":1"),
        valid.replace(ORDER, "456"), valid.replace(ID, "002"), valid.replace("after_sale_order_id", "missing"),
        valid.replace("update_time", "missing"), json(ID, "REFUND", "USER_CANCELD", 100L)}) {
      check.skip(bad, false);
    }
    for (String value : new String[]{null, "", "OTHER", "refund", "REFUND_ONLY", "user_canceld"}) {
      check.skip(json(ID, value, "MERCHANT_PROCESSING", TIME), true);
      check.skip(json(ID, "RETURN", value, TIME), true);
    }
    assertSame(expectThrows(WxErrorException.class, () -> check.read("shop", "a", null)), check.sdk.failure());
    assertEquals(check.cases.writes + check.cases.alerts, 0);
    check.cases.failure = new IllegalStateException("mock");
    assertSame(expectThrows(IllegalStateException.class, () -> check.read("shop", "a", valid)), check.cases.failure);
    check.cases.failure = null;
    Entry newer = new Entry(ID, ORDER, TIME + 1, "REFUND", "USER_CANCELD");
    check.concurrent = () -> check.cases.entries.put(key("shop", "a"), newer);
    assertFalse(check.read("shop", "a", valid));
    assertEquals(check.cases.writes, 1);
    assertSame(check.cases.entries.get(key("shop", "a")), newer);
  }
}
