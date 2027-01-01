package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.Deliveries.Notification;
import example.Deliveries.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpMessageService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpMessageServiceImpl;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Message.MESSAGE_SEND;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class WorkMessageAcceptance {
  private static final Long APP = 4294967303L;
  private static final Notification VALID = new Notification("member", " 支付完成 A ");
  private final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
  private final WxCpMessageService api = wx.getMessageService();
  private final Deliveries store;

  private WorkMessageAcceptance(String corp, Long app, Notification event) {
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    when(wx.getWxCpConfigStorage().getAgentId()).thenReturn(app);
    store = new Deliveries("operator", "corp", APP, "event", event);
  }

  private void reject(String operator, String id, int attempts, Outcome outcome) throws WxErrorException {
    assertFalse(WorkMessageAdapter.send(wx, store, operator, id));
    assertEquals(store.attempts(), attempts);
    assertEquals(store.claimed(), outcome != null);
    assertEquals(store.outcome(), outcome);
    verifyNoInteractions(api);
  }

  private static void invalid(String member, String text) throws WxErrorException {
    WorkMessageAcceptance trial = new WorkMessageAcceptance("corp", APP, new Notification(member, text));
    trial.reject("operator", "event", 1, Outcome.INVALID_EVENT);
    trial.reject("operator", "event", 2, Outcome.INVALID_EVENT);
  }

  private static void deliver(Notification event, String json, Exception failure, Outcome expected) throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Long app = event == VALID ? APP : 23L;
    String corp = event == VALID ? "corp" : "south";
    Deliveries store = new Deliveries("operator", corp, app, "event", event);
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    when(wx.getWxCpConfigStorage().getAgentId()).thenReturn(app);
    when(wx.getWxCpConfigStorage().getApiUrl(MESSAGE_SEND)).thenReturn(MESSAGE_SEND);
    SdkCalls sdk = new SdkCalls();
    when(wx.getMessageService()).thenReturn(sdk.observe(new WxCpMessageServiceImpl(wx)));
    when(wx.post(anyString(), anyString())).thenAnswer(call -> {
      assertTrue(store.claimed());
      assertNull(store.outcome());
      assertEquals((String) call.getArgument(0), MESSAGE_SEND);
      JsonObject body = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("agentid").getAsLong(), app.longValue());
      assertEquals(body.get("touser").getAsString(), event.userId);
      assertFalse(body.has("toparty"));
      assertFalse(body.has("totag"));
      assertEquals(body.get("msgtype").getAsString(), "text");
      assertEquals(body.getAsJsonObject("text").get("content").getAsString(), event.text);
      if (failure != null) {
        throw failure;
      }
      return json;
    });
    if (failure == null) {
      assertEquals(WorkMessageAdapter.send(wx, store, "operator", "event"), expected == Outcome.ACCEPTED);
    } else {
      assertSame(expectThrows(Exception.class,
          () -> WorkMessageAdapter.send(wx, store, "operator", "event")), sdk.failure());
    }
    assertEquals(store.attempts(), 1);
    assertEquals(store.outcome(), expected);
    assertFalse(WorkMessageAdapter.send(wx, store, "operator", "event"));
    assertEquals(store.attempts(), 2);
    assertEquals(store.outcome(), expected);
    verify(wx).post(anyString(), anyString());
  }

  public static void main(String[] args) throws Exception {
    deliver(VALID, "{\"errcode\":0}", null, Outcome.ACCEPTED);
    deliver(new Notification("second", "已退款"), "{\"errcode\":0,\"invaliduser\":\"  \"}", null, Outcome.ACCEPTED);
    for (String field : new String[]{"invaliduser", "invalidparty", "invalidtag", "unlicenseduser"}) {
      deliver(VALID, "{\"errcode\":0,\"" + field + "\":\"member\"}", null, Outcome.REJECTED);
    }
    deliver(VALID, "{\"errcode\":1}", null, Outcome.REJECTED);
    deliver(VALID, "{}", null, Outcome.UNKNOWN);
    deliver(VALID, null, null, Outcome.UNKNOWN);
    deliver(VALID, null, new WxErrorException("mock"), Outcome.UNKNOWN);
    deliver(VALID, null, new IllegalStateException("mock"), Outcome.UNKNOWN);
    new WorkMessageAcceptance("corp", APP, VALID).reject("other", "event", 1, null);
    new WorkMessageAcceptance("corp", APP, VALID).reject("operator", "other", 1, null);
    new WorkMessageAcceptance("other", APP, VALID).reject("operator", "event", 1, null);
    new WorkMessageAcceptance("corp", 7L, VALID).reject("operator", "event", 1, null);
    for (Long app : new Long[]{null, 0L, -1L}) {
      new WorkMessageAcceptance("corp", app, VALID).reject("operator", "event", 0, null);
    }
    for (String blank : new String[]{null, "", "  "}) {
      new WorkMessageAcceptance(blank, APP, VALID).reject("operator", "event", 0, null);
      new WorkMessageAcceptance("corp", APP, VALID).reject(blank, "event", 0, null);
      new WorkMessageAcceptance("corp", APP, VALID).reject("operator", blank, 0, null);
      invalid(blank, "notice");
      invalid("member", blank);
    }
    for (String member : new String[]{"@all", "@ALL", "a|b", " member", "member "}) {
      invalid(member, "notice");
    }
  }
}
