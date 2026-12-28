package example.wxjava;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.wxjava.MpTemplateService.Notification;
import example.wxjava.MpTemplateService.Notifications;
import example.wxjava.MpTemplateService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class MpTemplateTest {
  private static final String URL = "/wechat/mp/events/event/send";

  private static MockMvc endpoint(WxMpService wx, Notifications notifications) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(
        new MpTemplateController(new MpTemplateService(wx, notifications))).build();
  }

  @Test
  public void sendOnceWithAuthorizedRecipientAndTemplate() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    Notification event = new Notification("claim", "app", "bound", "approved", "已备货");
    when(notifications.claimIfPending("operator", "app", "event")).thenReturn(event).thenReturn(null);
    when(wx.getTemplateMsgService().sendTemplateMsg(any())).thenReturn("1234567890123456789");
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(notifications);
    mvc.perform(post(URL).principal(() -> "operator").param("openId", "other")
        .param("templateId", "custom").param("title", "other"))
        .andExpect(status().isAccepted()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    ArgumentCaptor<WxMpTemplateMessage> request = ArgumentCaptor.forClass(WxMpTemplateMessage.class);
    verify(wx.getTemplateMsgService()).sendTemplateMsg(request.capture());
    JsonObject body = new Gson().fromJson(request.getValue().toJson(), JsonObject.class);
    assertEquals(body.get("touser").getAsString(), "bound");
    assertEquals(body.get("template_id").getAsString(), "approved");
    assertEquals(body.getAsJsonObject("data").getAsJsonObject("thing1").get("value").getAsString(), "已备货");
    verify(notifications, times(2)).claimIfPending("operator", "app", "event");
    verify(notifications).record(event, Outcome.ACCEPTED, "1234567890123456789");
  }

  @Test
  public void rejectUnauthorizedOperatorOrInvalidEvent() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    mvc.perform(post(URL).principal(() -> "denied")).andExpect(status().isConflict());
    verify(notifications).claimIfPending("denied", "app", "event");
    for (Notification event : new Notification[]{
        new Notification("1", "other", "bound", "approved", "title"),
        new Notification("2", "app", " ", "approved", "title"),
        new Notification("3", "app", "bound", null, "title"),
        new Notification("4", "app", "bound", "approved", ""),
        new Notification("5", "app", "bound", "approved", "123456789012345678901")}) {
      when(notifications.claimIfPending("operator", "app", "event")).thenReturn(event);
      mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
      verify(notifications).record(event, Outcome.INVALID_EVENT, null);
    }
    verify(wx.getTemplateMsgService(), never()).sendTemplateMsg(any());
  }

  @Test
  public void keepFailedAttemptsPendingReconciliation() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    when(wx.getTemplateMsgService().sendTemplateMsg(any()))
        .thenThrow(new WxErrorException("mock")).thenThrow(new IllegalStateException("mock"))
        .thenReturn(null).thenReturn(" ");
    for (String id : new String[]{"first", "second", "third", "fourth"}) {
      Notification event = new Notification(id, "app", "bound", "approved", "title");
      when(notifications.claimIfPending("operator", "app", id)).thenReturn(event);
      mvc.perform(post("/wechat/mp/events/{id}/send", id).principal(() -> "operator"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
      verify(notifications).record(event, Outcome.UNKNOWN, null);
    }
    verify(wx.getTemplateMsgService(), times(4)).sendTemplateMsg(any());
    verify(notifications, never()).record(any(), eq(Outcome.ACCEPTED), any());
  }
}
