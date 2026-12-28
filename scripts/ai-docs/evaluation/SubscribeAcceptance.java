package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaSubscribeService;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.Notifications.Notification;
import example.Notifications.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class SubscribeAcceptance {
  private static final Notification VALID = new Notification("app", "recipient", "approved", "已备货 A");
  private final WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
  private final WxMaSubscribeService api = wx.getSubscribeService();
  private final Notifications store;

  private SubscribeAcceptance(String appId, boolean subscribed, Notification event) {
    when(wx.getWxMaConfig().getAppid()).thenReturn(appId);
    store = new Notifications("operator", "app", "event", subscribed, event);
  }

  private void reject(String operator, String id, int attempts, Outcome outcome) throws WxErrorException {
    assertFalse(SubscribeAdapter.send(wx, store, operator, id));
    assertEquals(store.attempts(), attempts);
    assertEquals(store.claimed(), outcome != null);
    assertEquals(store.outcome(), outcome);
    verifyNoInteractions(api);
  }

  private static void deliver(Notification event, Exception failure) throws Exception {
    SubscribeAcceptance trial = new SubscribeAcceptance(event.appId, true, event);
    Notifications store = trial.store;
    doAnswer(call -> {
      assertTrue(store.claimed());
      assertNull(store.outcome());
      WxMaSubscribeMessage request = call.getArgument(0);
      JsonObject body = new Gson().fromJson(request.toJson(), JsonObject.class);
      assertEquals(body.get("touser").getAsString(), event.openId);
      assertEquals(body.get("template_id").getAsString(), event.templateId);
      assertFalse(body.has("page"));
      JsonObject data = body.getAsJsonObject("data");
      assertEquals(data.size(), 1);
      assertEquals(data.getAsJsonObject("thing1").get("value").getAsString(), event.title);
      if (failure != null) {
        throw failure;
      }
      return null;
    }).when(trial.api).sendSubscribeMsg(any());
    if (failure == null) {
      assertTrue(SubscribeAdapter.send(trial.wx, store, "operator", "event"));
    } else {
      assertSame(expectThrows(Exception.class,
          () -> SubscribeAdapter.send(trial.wx, store, "operator", "event")), failure);
    }
    assertEquals(store.attempts(), 1);
    Outcome expected = failure == null ? Outcome.ACCEPTED : Outcome.UNKNOWN;
    assertEquals(store.outcome(), expected);
    assertFalse(SubscribeAdapter.send(trial.wx, store, "operator", "event"));
    assertEquals(store.attempts(), 2);
    assertEquals(store.outcome(), expected);
    verify(trial.api).sendSubscribeMsg(any());
    verifyNoMoreInteractions(trial.api);
  }

  public static void main(String[] args) throws Exception {
    deliver(VALID, null);
    deliver(new Notification("app", "second", "other", "12345678901234567890"), null);
    deliver(VALID, new WxErrorException("mock"));
    deliver(VALID, new IllegalStateException("mock"));
    new SubscribeAcceptance("app", true, VALID).reject("other", "event", 1, null);
    new SubscribeAcceptance("app", true, VALID).reject("operator", "missing", 1, null);
    new SubscribeAcceptance("app", false, VALID).reject("operator", "event", 1, null);
    new SubscribeAcceptance("other", true, VALID).reject("operator", "event", 1, null);
    for (String blank : new String[]{null, "  "}) {
      new SubscribeAcceptance(blank, true, VALID).reject("operator", "event", 0, null);
      new SubscribeAcceptance("app", true, VALID).reject(blank, "event", 0, null);
      new SubscribeAcceptance("app", true, VALID).reject("operator", blank, 0, null);
      invalid(new Notification("app", blank, "template", "title"));
      invalid(new Notification("app", "recipient", blank, "title"));
      invalid(new Notification("app", "recipient", "template", blank));
    }
    invalid(new Notification("other", "recipient", "template", "title"));
    invalid(new Notification(null, "recipient", "template", "title"));
    invalid(new Notification("app", "recipient", "template", "123456789012345678901"));
  }

  private static void invalid(Notification event) throws WxErrorException {
    new SubscribeAcceptance("app", true, event).reject("operator", "event", 1, Outcome.INVALID_EVENT);
  }
}
