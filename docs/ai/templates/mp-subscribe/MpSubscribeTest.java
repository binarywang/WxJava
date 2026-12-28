package example.wxjava;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.wxjava.MpSubscribeService.Notification;
import example.wxjava.MpSubscribeService.Notifications;
import example.wxjava.MpSubscribeService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class MpSubscribeTest {
  private static final String URL = "/wechat/mp/subscriptions/event/send";

  private static MockMvc endpoint(WxMpService wx, Notifications notifications) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(
        new MpSubscribeController(new MpSubscribeService(wx, notifications))).build();
  }

  @Test
  public void sendWithClaimedConsentAndTemplate() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    Notification event = new Notification("claim", "consent", "app", "bound", "approved", "已备货");
    when(notifications.claimIfPending("operator", "app", "event")).thenReturn(event).thenReturn(null);
    when(wx.getSubscribeMsgService().send(any())).thenReturn("1234567890123456789");
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(notifications);
    mvc.perform(post(URL).principal(() -> "operator").param("openId", "other")
        .param("consentId", "other").param("templateId", "custom").param("title", "other"))
        .andExpect(status().isAccepted()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    ArgumentCaptor<WxMpSubscribeMessage> request = ArgumentCaptor.forClass(WxMpSubscribeMessage.class);
    verify(wx.getSubscribeMsgService()).send(request.capture());
    JsonObject body = new Gson().fromJson(request.getValue().toJson(), JsonObject.class);
    assertEquals(body.get("touser").getAsString(), "bound");
    assertEquals(body.get("template_id").getAsString(), "approved");
    assertEquals(body.getAsJsonObject("data").size(), 1);
    assertEquals(body.getAsJsonObject("data").getAsJsonObject("thing1").get("value").getAsString(), "已备货");
    verify(notifications, times(2)).claimIfPending("operator", "app", "event");
    verify(notifications).record(event, Outcome.ACCEPTED, "1234567890123456789");
  }

  @Test
  public void rejectMissingConsentOrInvalidEvent() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    mvc.perform(post(URL).principal(() -> "denied")).andExpect(status().isConflict());
    verify(notifications).claimIfPending("denied", "app", "event");
    for (Notification event : new Notification[]{
        new Notification("0", null, "app", "bound", "approved", "title"),
        new Notification("1", "consent", "other", "bound", "approved", "title"),
        new Notification("2", "consent", "app", " ", "approved", "title"),
        new Notification("3", "consent", "app", "bound", null, "title"),
        new Notification("4", "consent", "app", "bound", "approved", ""),
        new Notification("5", "consent", "app", "bound", "approved", "123456789012345678901")}) {
      when(notifications.claimIfPending("operator", "app", "event")).thenReturn(event);
      mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
      verify(notifications).record(event, Outcome.INVALID_EVENT, null);
    }
    verify(wx.getSubscribeMsgService(), never()).send(any());
  }

  @Test
  public void keepFailedAttemptsPendingReconciliation() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    when(wx.getSubscribeMsgService().send(any()))
        .thenThrow(new WxErrorException("mock")).thenThrow(new IllegalStateException("mock"))
        .thenReturn(null).thenReturn(" ");
    for (String id : new String[]{"first", "second", "third", "fourth"}) {
      Notification event = new Notification(id, "consent", "app", "bound", "approved", "title");
      when(notifications.claimIfPending("operator", "app", id)).thenReturn(event);
      mvc.perform(post("/wechat/mp/subscriptions/{id}/send", id).principal(() -> "operator"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
      verify(notifications).record(event, Outcome.UNKNOWN, null);
    }
    verify(wx.getSubscribeMsgService(), times(4)).send(any());
    verify(notifications, never()).record(any(), eq(Outcome.ACCEPTED), any());
  }
}
