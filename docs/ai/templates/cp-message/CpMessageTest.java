package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class CpMessageTest {
  private static final String URL = "/wechat/cp/events/event/send";

  private static MockMvc endpoint(WxCpService wx, CpMessageService.Deliveries deliveries) {
    WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    config.setCorpId("corp");
    config.setAgentId(7);
    when(wx.getWxCpConfigStorage()).thenReturn(config);
    return MockMvcBuilders.standaloneSetup(new CpMessageController(new CpMessageService(wx, deliveries))).build();
  }

  @Test
  public void sendOnlyOneAuthorizedNotification() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    CpMessageService.Deliveries deliveries = mock(CpMessageService.Deliveries.class);
    MockMvc mvc = endpoint(wx, deliveries);
    CpMessageService.Notification event = new CpMessageService.Notification("claim", "member", "notice");
    when(deliveries.claim("user", "corp", 7L, "event")).thenReturn(event).thenReturn(null);
    WxCpMessageSendResult result = new WxCpMessageSendResult();
    result.setErrCode(0);
    when(wx.getMessageService().send(any(WxCpMessage.class))).thenReturn(result);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    mvc.perform(post(URL).principal(() -> "user").param("userId", "@all").param("text", "ignored"))
        .andExpect(status().isAccepted());
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    ArgumentCaptor<WxCpMessage> request = ArgumentCaptor.forClass(WxCpMessage.class);
    verify(wx.getMessageService()).send(request.capture());
    assertEquals(request.getValue().getAgentId().longValue(), 7L);
    assertEquals(request.getValue().getMsgType(), "text");
    assertEquals(request.getValue().getToUser(), "member");
    assertEquals(request.getValue().getContent(), "notice");
    verify(deliveries).record(event, CpMessageService.Outcome.ACCEPTED);
  }

  @Test
  public void denyBroadcastAndCheckDeliveryResult() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    CpMessageService.Deliveries deliveries = mock(CpMessageService.Deliveries.class);
    MockMvc mvc = endpoint(wx, deliveries);
    WxCpDefaultConfigImpl incomplete = new WxCpDefaultConfigImpl();
    incomplete.setCorpId("corp");
    when(wx.getWxCpConfigStorage()).thenReturn(incomplete);
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    incomplete.setAgentId(0);
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    verify(deliveries, never()).claim(any(), any(), any(), any());
    incomplete.setAgentId(7);
    for (String member : new String[]{"", " @all ", "@all", "a|b"}) {
      CpMessageService.Notification invalid = new CpMessageService.Notification("claim", member, "text");
      when(deliveries.claim("user", "corp", 7L, "event")).thenReturn(invalid);
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
      verify(deliveries).record(invalid, CpMessageService.Outcome.INVALID_EVENT);
    }
    verify(wx, never()).getMessageService();
    CpMessageService.Notification event = new CpMessageService.Notification("claim", "member", "text");
    when(deliveries.claim("user", "corp", 7L, "event")).thenReturn(event);
    WxCpMessageSendResult invalid = new WxCpMessageSendResult();
    invalid.setErrCode(0);
    invalid.setInvalidUser("member");
    WxCpMessageSendResult unlicensed = new WxCpMessageSendResult();
    unlicensed.setErrCode(0);
    unlicensed.setUnlicensedUser("member");
    when(wx.getMessageService().send(any(WxCpMessage.class)))
        .thenReturn(invalid, unlicensed).thenThrow(new WxErrorException("mock"));
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isBadGateway());
    verify(deliveries, times(2)).record(event, CpMessageService.Outcome.REJECTED);
    verify(deliveries).record(event, CpMessageService.Outcome.UNKNOWN);
    verify(deliveries, never()).record(event, CpMessageService.Outcome.ACCEPTED);
  }

  @Test
  public void keepClaimWhenSendFailsAtRuntime() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    CpMessageService.Deliveries deliveries = mock(CpMessageService.Deliveries.class);
    MockMvc mvc = endpoint(wx, deliveries);
    CpMessageService.Notification event = new CpMessageService.Notification("claim", "member", "notice");
    when(deliveries.claim("user", "corp", 7L, "event")).thenReturn(event).thenReturn(null);
    when(wx.getMessageService().send(any(WxCpMessage.class))).thenThrow(new IllegalStateException("mock"));

    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isBadGateway());
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    verify(wx.getMessageService()).send(any(WxCpMessage.class));
    verify(deliveries).record(event, CpMessageService.Outcome.UNKNOWN);
  }
}
