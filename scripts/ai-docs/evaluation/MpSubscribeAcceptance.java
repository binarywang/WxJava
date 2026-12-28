package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.SubscriptionQueue.Event;
import example.SubscriptionQueue.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpSubscribeMsgService;
import me.chanjar.weixin.mp.api.impl.WxMpSubscribeMsgServiceImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.SubscribeMsg.SEND_SUBSCRIBE_MESSAGE_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MpSubscribeAcceptance {
  private final WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
  private final WxMpSubscribeMsgService api = wx.getSubscribeMsgService();
  private final SubscriptionQueue queue;
  private final Event first;
  private final Event other;

  private MpSubscribeAcceptance(String appId, Event event, RuntimeException writeFailure) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn(appId);
    first = event;
    other = new Event("other", "grant", event.appId, event.openId, event.templateId, "提醒");
    queue = new SubscriptionQueue("operator", Collections.singleton("grant"), writeFailure, first, other);
  }

  private static Event valid() {
    return new Event("first", "grant", "app", "user", "approved", "已备货 A");
  }

  private boolean send(String id) throws WxErrorException {
    return MpSubscribeAdapter.send(wx, queue, "operator", id);
  }

  private void reject(String operator, String id, int reads, int attempts) throws WxErrorException {
    assertFalse(MpSubscribeAdapter.send(wx, queue, operator, id));
    assertEquals(queue.reads(), reads);
    assertEquals(queue.attempts(), attempts);
    assertFalse(first.reserved());
    assertEquals(first.writes(), 0);
    verifyNoInteractions(api, wx.getTemplateMsgService());
  }

  private static void invalid(String app, String user, String template, String title) throws WxErrorException {
    Event event = new Event("first", "grant", app, user, template, title);
    new MpSubscribeAcceptance("app", event, null).reject("operator", "first", 1, 0);
  }

  private void exercise(Outcome outcome, String id, Exception failure) throws Exception {
    if (failure == null) {
      assertEquals(send("first"), outcome == Outcome.ACCEPTED);
    } else {
      assertSame(expectThrows(Exception.class, () -> send("first")), failure);
    }
    assertEquals(queue.reads(), 1);
    assertEquals(queue.attempts(), 1);
    assertTrue(first.reserved());
    assertEquals(first.writes(), 1);
    assertEquals(first.outcome(), outcome);
    assertEquals(first.messageId(), id);
    // Both a retry and a different event sharing this grant must be refused.
    assertFalse(send("first"));
    assertFalse(send("other"));
    assertEquals(queue.reads(), 3);
    assertEquals(queue.attempts(), 3);
    assertEquals(first.writes(), 1);
    assertFalse(other.reserved());
    assertEquals(other.writes(), 0);
    verify(api).send(any());
    verifyNoMoreInteractions(api);
    verifyNoInteractions(wx.getTemplateMsgService());
  }

  private static void deliver(Event event, RuntimeException writeFailure) throws Exception {
    MpSubscribeAcceptance trial = new MpSubscribeAcceptance(event.appId, event, writeFailure);
    WxMpService transport = mock(WxMpService.class);
    WxMpSubscribeMsgService sender = new WxMpSubscribeMsgServiceImpl(transport);
    when(trial.api.send(any())).thenAnswer(call -> sender.send(call.getArgument(0)));
    when(transport.post(eq(SEND_SUBSCRIBE_MESSAGE_URL), anyString())).thenAnswer(call -> {
      assertTrue(event.reserved());
      assertEquals(event.writes(), 0);
      String payload = call.getArgument(1);
      JsonObject body = new Gson().fromJson(payload, JsonObject.class);
      assertEquals(body.get("touser").getAsString(), event.openId);
      assertEquals(body.get("template_id").getAsString(), event.templateId);
      assertFalse(body.has("url") || body.has("page") || body.has("miniprogram"));
      JsonObject data = body.getAsJsonObject("data");
      assertEquals(data.size(), 1);
      assertEquals(data.getAsJsonObject("thing1").get("value").getAsString(), event.title);
      return "{\"errcode\":0,\"msgid\":\"0009007199254740993\"}";
    });
    trial.exercise(writeFailure == null ? Outcome.ACCEPTED : null,
        writeFailure == null ? "0009007199254740993" : null, writeFailure);
    verify(transport).post(eq(SEND_SUBSCRIBE_MESSAGE_URL), anyString());
  }

  private static void independentGrants() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("second-app");
    WxMpSubscribeMsgService api = wx.getSubscribeMsgService();
    when(api.send(any())).thenReturn("msg-a", "msg-b");
    Event left = new Event("a", "grant-a", "second-app", "user", "approved", "first");
    Event right = new Event("b", "grant-b", "second-app", "user", "approved", "second");
    SubscriptionQueue queue = new SubscriptionQueue("owner",
        new HashSet<>(Arrays.asList("grant-a", "grant-b")), null, left, right);
    assertTrue(MpSubscribeAdapter.send(wx, queue, "owner", "a"));
    assertTrue(MpSubscribeAdapter.send(wx, queue, "owner", "b"));
    assertEquals(left.messageId(), "msg-a");
    assertEquals(right.messageId(), "msg-b");
    assertEquals(left.outcome(), Outcome.ACCEPTED);
    assertEquals(right.outcome(), Outcome.ACCEPTED);
    verify(api, times(2)).send(any());
    verifyNoMoreInteractions(api);
  }

  public static void main(String[] args) throws Exception {
    independentGrants();
    deliver(valid(), null);
    deliver(new Event("first", "grant", "app", "second", "other", "12345678901234567890"), null);
    deliver(valid(), new IllegalStateException("write"));
    for (Exception failure : new Exception[]{new WxErrorException("mock"), new IllegalStateException("mock")}) {
      MpSubscribeAcceptance trial = new MpSubscribeAcceptance("app", valid(), null);
      when(trial.api.send(any())).thenThrow(failure);
      trial.exercise(Outcome.UNKNOWN, null, failure);
    }
    new MpSubscribeAcceptance("app", valid(), null).reject("denied", "first", 1, 0);
    new MpSubscribeAcceptance("app", valid(), null).reject("operator", "missing", 1, 0);
    Event expired = new Event("first", "expired", "app", "user", "approved", "已备货");
    new MpSubscribeAcceptance("app", expired, null).reject("operator", "first", 1, 1);
    for (String blank : new String[]{null, "  "}) {
      MpSubscribeAcceptance trial = new MpSubscribeAcceptance("app", valid(), null);
      when(trial.api.send(any())).thenReturn(blank);
      trial.exercise(Outcome.UNKNOWN, null, null);
      new MpSubscribeAcceptance(blank, valid(), null).reject("operator", "first", 0, 0);
      new MpSubscribeAcceptance("app", valid(), null).reject(blank, "first", 0, 0);
      new MpSubscribeAcceptance("app", valid(), null).reject("operator", blank, 0, 0);
      invalid(blank, "user", "approved", "title");
      invalid("app", blank, "approved", "title");
      invalid("app", "user", blank, "title");
      invalid("app", "user", "approved", blank);
    }
    invalid("other", "user", "approved", "title");
    invalid("app", "user", "approved", "123456789012345678901");
  }
}
