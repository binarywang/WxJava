package example.wxjava;

import example.wxjava.CpRobotService.Notice;
import example.wxjava.CpRobotService.Outbox;
import example.wxjava.CpRobotService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGroupRobotService;
import me.chanjar.weixin.cp.api.WxCpService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class CpRobotTest {
  private static final String URL = "/wechat/cp/groups/ops/events/order/notify";
  private static final String WEBHOOK = "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=fixture-key";

  private static MockMvc endpoint(WxCpService wx, Outbox outbox) {
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn("corp");
    return MockMvcBuilders.standaloneSetup(new CpRobotController(new CpRobotService(wx, outbox))).build();
  }

  @Test
  public void sendOnlyApprovedTextOnceWithoutMentions() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Outbox outbox = mock(Outbox.class);
    MockMvc mvc = endpoint(wx, outbox);
    when(outbox.claimIfPending("admin", "corp", "ops", "order"))
        .thenReturn(new Notice("claim", "fixture-key", " 已发货 ", 11)).thenReturn(null);
    mvc.perform(post(URL).principal(() -> "admin").param("webhook", "https://example.invalid")
        .param("text", "other").param("mentioned_list", "@all"))
        .andExpect(status().isAccepted()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    verify(wx.getGroupRobotService()).sendText(WEBHOOK, " 已发货 ", null, null);
    verifyNoMoreInteractions(wx.getGroupRobotService());
    verify(outbox).record("claim", Outcome.ACCEPTED);
  }

  @Test
  public void rejectDeniedOrInvalidNoticeBeforeSending() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Outbox outbox = mock(Outbox.class);
    MockMvc mvc = endpoint(wx, outbox);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(outbox);
    mvc.perform(post(URL).principal(() -> "denied")).andExpect(status().isConflict());
    for (Notice invalid : new Notice[]{new Notice("size", "fixture-key", "已发货", 8),
        new Notice("empty", "fixture-key", " ", 10), new Notice("missing", null, "text", 10),
        new Notice("url", "https://example.invalid", "text", 10), new Notice("query", "key&x=1", "text", 10)}) {
      when(outbox.claimIfPending("admin", "corp", "ops", "order")).thenReturn(invalid);
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(outbox, times(5)).record(anyString(), eq(Outcome.INVALID));
    verify(wx.getGroupRobotService(), never()).sendText(any(), any(), any(), any());
    verifyNoInteractions(wx.getGroupRobotService());
  }

  @Test
  public void retainUnknownAttemptsWithoutLeakingTransportErrors() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Outbox outbox = mock(Outbox.class);
    MockMvc mvc = endpoint(wx, outbox);
    when(outbox.claimIfPending("admin", "corp", "ops", "order"))
        .thenReturn(new Notice("one", "fixture-key", "text", 4)).thenReturn(null);
    when(outbox.claimIfPending("admin", "corp", "ops", "second"))
        .thenReturn(new Notice("two", "fixture-key", "text", 4));
    WxCpGroupRobotService robot = wx.getGroupRobotService();
    doThrow(new WxErrorException(WEBHOOK)).doThrow(new IllegalStateException(WEBHOOK))
        .when(robot).sendText(WEBHOOK, "text", null, null);
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(URL.replace("order", "second")).principal(() -> "admin"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(wx.getGroupRobotService(), times(2)).sendText(WEBHOOK, "text", null, null);
    verify(outbox).record("one", Outcome.UNKNOWN);
    verify(outbox).record("two", Outcome.UNKNOWN);
    verify(outbox, never()).record(anyString(), eq(Outcome.ACCEPTED));
  }
}
