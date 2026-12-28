package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaSubscribeService;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.wxjava.MiniappSubscribeService.Notification;
import example.wxjava.MiniappSubscribeService.Notifications;
import example.wxjava.MiniappSubscribeService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class MiniappSubscribeTest {
  private static final String URL = "/wechat/miniapp/events/event/send";

  private static MockMvc endpoint(WxMaService wx, Notifications notifications) {
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(
        new MiniappSubscribeController(new MiniappSubscribeService(wx, notifications))).build();
  }

  @Test
  public void sendOnceWithAuthorizedRecipientAndTemplate() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    Notification event = new Notification("claim", "app", "bound", "approved", "已备货");
    when(notifications.claimIfPending("operator", "app", "event")).thenReturn(event).thenReturn(null);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(notifications);
    mvc.perform(post(URL).principal(() -> "operator").param("openId", "other")
        .param("templateId", "custom").param("title", "other"))
        .andExpect(status().isAccepted()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    ArgumentCaptor<WxMaSubscribeMessage> request = ArgumentCaptor.forClass(WxMaSubscribeMessage.class);
    verify(wx.getSubscribeService()).sendSubscribeMsg(request.capture());
    JsonObject body = new Gson().fromJson(request.getValue().toJson(), JsonObject.class);
    assertEquals(body.get("touser").getAsString(), "bound");
    assertEquals(body.get("template_id").getAsString(), "approved");
    assertEquals(body.getAsJsonObject("data").getAsJsonObject("thing1").get("value").getAsString(), "已备货");
    verify(notifications, times(2)).claimIfPending("operator", "app", "event");
    verify(notifications).record(event, Outcome.ACCEPTED);
  }

  @Test
  public void rejectMissingConsentOrInvalidEvent() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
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
      verify(notifications).record(event, Outcome.INVALID_EVENT);
    }
    verify(wx.getSubscribeService(), never()).sendSubscribeMsg(any());
  }

  @Test
  public void keepFailedAttemptsPendingReconciliation() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Notifications notifications = mock(Notifications.class);
    MockMvc mvc = endpoint(wx, notifications);
    WxMaSubscribeService api = wx.getSubscribeService();
    doThrow(new WxErrorException("mock"), new IllegalStateException("mock")).when(api).sendSubscribeMsg(any());
    for (String id : new String[]{"first", "second"}) {
      Notification event = new Notification(id, "app", "bound", "approved", "title");
      when(notifications.claimIfPending("operator", "app", id)).thenReturn(event);
      mvc.perform(post("/wechat/miniapp/events/{id}/send", id).principal(() -> "operator"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
      verify(notifications).record(event, Outcome.UNKNOWN);
    }
    verify(wx.getSubscribeService(), times(2)).sendSubscribeMsg(any());
    verify(notifications, never()).record(any(), eq(Outcome.ACCEPTED));
  }
}
