package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.TemplateOutbox.Event;
import example.TemplateOutbox.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
import me.chanjar.weixin.mp.api.impl.WxMpTemplateMsgServiceImpl;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.TemplateMsg.MESSAGE_TEMPLATE_SEND;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MpTemplateAcceptance {
  private static final Event VALID = new Event("app", "recipient", "approved", "已备货 A");
  private final WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
  private final WxMpTemplateMsgService api = wx.getTemplateMsgService();
  private final TemplateOutbox store;

  private MpTemplateAcceptance(String appId, Event event, RuntimeException writeFailure) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn(appId);
    store = new TemplateOutbox("operator", "app", "event", event, writeFailure);
  }

  private void reject(String operator, String id, int attempts, Outcome outcome) throws WxErrorException {
    assertFalse(MpTemplateAdapter.send(wx, store, operator, id));
    assertEquals(store.attempts(), attempts);
    assertEquals(store.claimed(), outcome != null);
    assertEquals(store.writes(), outcome == null ? 0 : 1);
    assertEquals(store.outcome(), outcome);
    assertNull(store.messageId());
    verifyNoInteractions(api);
  }

  private static void invalid(Event event) throws WxErrorException {
    new MpTemplateAcceptance("app", event, null).reject("operator", "event", 1, Outcome.INVALID_EVENT);
  }

  private void exercise(Outcome expected, String id, Exception failure) throws Exception {
    if (failure == null) {
      assertEquals(MpTemplateAdapter.send(wx, store, "operator", "event"), expected == Outcome.ACCEPTED);
    } else {
      assertSame(expectThrows(Exception.class,
          () -> MpTemplateAdapter.send(wx, store, "operator", "event")), failure);
    }
    assertEquals(store.attempts(), 1);
    assertEquals(store.writes(), 1);
    assertEquals(store.outcome(), expected);
    assertEquals(store.messageId(), id);
    assertFalse(MpTemplateAdapter.send(wx, store, "operator", "event"));
    assertEquals(store.attempts(), 2);
    assertEquals(store.writes(), 1);
    verify(api).sendTemplateMsg(any());
    verifyNoMoreInteractions(api);
  }

  private static void accepted(Event event, String jsonId, String id, RuntimeException writeFailure) throws Exception {
    MpTemplateAcceptance trial = new MpTemplateAcceptance(event.appId, event, writeFailure);
    // Exercise the SDK's request serializer and response parser without network access.
    WxMpService transport = mock(WxMpService.class);
    WxMpTemplateMsgService sender = new WxMpTemplateMsgServiceImpl(transport);
    when(trial.api.sendTemplateMsg(any())).thenAnswer(call -> sender.sendTemplateMsg(call.getArgument(0)));
    when(transport.post(eq(MESSAGE_TEMPLATE_SEND), anyString())).thenAnswer(call -> {
      assertTrue(trial.store.claimed());
      assertEquals(trial.store.writes(), 0);
      String payload = call.getArgument(1);
      JsonObject body = new Gson().fromJson(payload, JsonObject.class);
      assertEquals(body.get("touser").getAsString(), event.openId);
      assertEquals(body.get("template_id").getAsString(), event.templateId);
      assertFalse(body.has("url"));
      assertFalse(body.has("miniprogram"));
      JsonObject data = body.getAsJsonObject("data");
      assertEquals(data.size(), 1);
      assertEquals(data.getAsJsonObject("thing1").get("value").getAsString(), event.title);
      return "{\"errcode\":0,\"msgid\":" + jsonId + "}";
    });
    trial.exercise(writeFailure == null ? Outcome.ACCEPTED : null, writeFailure == null ? id : null, writeFailure);
    verify(transport).post(eq(MESSAGE_TEMPLATE_SEND), anyString());
  }

  public static void main(String[] args) throws Exception {
    accepted(VALID, "9007199254740993", "9007199254740993", null);
    accepted(new Event("app", "second", "other", "12345678901234567890"), "\"00042\"", "00042", null);
    accepted(VALID, "42", "42", new IllegalStateException("write"));
    for (Exception failure : new Exception[]{new WxErrorException("mock"), new IllegalStateException("mock")}) {
      MpTemplateAcceptance trial = new MpTemplateAcceptance("app", VALID, null);
      when(trial.api.sendTemplateMsg(any())).thenThrow(failure);
      trial.exercise(Outcome.UNKNOWN, null, failure);
    }
    new MpTemplateAcceptance("app", VALID, null).reject("other", "event", 1, null);
    new MpTemplateAcceptance("app", VALID, null).reject("operator", "missing", 1, null);
    new MpTemplateAcceptance("other", VALID, null).reject("operator", "event", 1, null);
    for (String blank : new String[]{null, "  "}) {
      MpTemplateAcceptance trial = new MpTemplateAcceptance("app", VALID, null);
      when(trial.api.sendTemplateMsg(any())).thenReturn(blank);
      trial.exercise(Outcome.UNKNOWN, null, null);
      new MpTemplateAcceptance(blank, VALID, null).reject("operator", "event", 0, null);
      new MpTemplateAcceptance("app", VALID, null).reject(blank, "event", 0, null);
      new MpTemplateAcceptance("app", VALID, null).reject("operator", blank, 0, null);
      invalid(new Event(blank, "recipient", "approved", "title"));
      invalid(new Event("app", blank, "approved", "title"));
      invalid(new Event("app", "recipient", blank, "title"));
      invalid(new Event("app", "recipient", "approved", blank));
    }
    invalid(new Event("other", "recipient", "approved", "title"));
    invalid(new Event("app", "recipient", "approved", "123456789012345678901"));
  }
}
