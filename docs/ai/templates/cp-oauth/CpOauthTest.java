package example.wxjava;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.net.URI;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class CpOauthTest {
  private static final String CALLBACK = "/wechat/cp/callback";
  private static final String TARGET = "https://example.org" + CALLBACK;

  private static void select(WxCpService wx, int agentId) {
    WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    config.setCorpId("corp");
    config.setAgentId(agentId);
    when(wx.getWxCpConfigStorage()).thenReturn(config);
  }

  private static MockMvc endpoint(WxCpService wx, CpOauthService.Sessions sessions) {
    select(wx, 7);
    return MockMvcBuilders.standaloneSetup(new CpOauthController(new CpOauthService(wx, sessions))).build();
  }

  @Test
  public void bindStateToTheOriginalBrowserAndApplication() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    CpOauthService.Sessions sessions = mock(CpOauthService.Sessions.class);
    MockMvc mvc = endpoint(wx, sessions);
    MockHttpSession browser = new MockHttpSession();
    when(sessions.callback("corp", 7L)).thenReturn(URI.create(TARGET));
    when(wx.getOauth2Service().buildAuthorizationUrl(eq(TARGET), anyString())).thenReturn("https://example.org/auth");
    mvc.perform(get("/wechat/cp/login").session(browser).param("callback", "https://example.net/ignored"))
        .andExpect(status().isFound()).andExpect(redirectedUrl("https://example.org/auth"));
    ArgumentCaptor<String> captured = ArgumentCaptor.forClass(String.class);
    verify(sessions).save(eq("corp"), eq(7L), eq(browser.getId()), captured.capture(), eq(300));
    String state = captured.getValue();
    assertTrue(state.matches("[a-f0-9]{32}"));
    verify(wx.getOauth2Service()).buildAuthorizationUrl(TARGET, state);
    when(sessions.consumeState("corp", 7L, browser.getId(), state)).thenReturn(true, false);
    mvc.perform(get(CALLBACK).session(new MockHttpSession()).param("state", state).param("code", "ticket"))
        .andExpect(status().isBadRequest());
    select(wx, 8);
    mvc.perform(get(CALLBACK).session(browser).param("state", state).param("code", "ticket"))
        .andExpect(status().isBadRequest());
    verify(wx.getOauth2Service(), never()).getUserInfo(anyString());

    select(wx, 7);
    when(wx.getOauth2Service().getUserInfo("ticket")).thenReturn(new WxCpOauth2UserInfo().setUserId("member"));
    when(sessions.signIn(browser.getId(), "corp", 7L, "member")).thenReturn(true);
    mvc.perform(get(CALLBACK).session(browser).param("state", state).param("code", "ticket").param("userId", "ignored"))
        .andExpect(status().isFound()).andExpect(redirectedUrl("/account")).andExpect(content().string(""))
        .andExpect(header().string("Cache-Control", "no-store")).andExpect(header().string("Referrer-Policy", "no-referrer"));
    mvc.perform(get(CALLBACK).session(browser).param("state", state).param("code", "ticket"))
        .andExpect(status().isBadRequest());
    verify(wx.getOauth2Service()).getUserInfo("ticket");
    verify(sessions).signIn(browser.getId(), "corp", 7L, "member");
  }

  @Test
  public void rejectVisitorsAndMembersWithoutAccess() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    CpOauthService.Sessions sessions = mock(CpOauthService.Sessions.class);
    MockMvc mvc = endpoint(wx, sessions);
    MockHttpSession browser = new MockHttpSession();
    when(sessions.consumeState(eq("corp"), eq(7L), eq(browser.getId()), anyString())).thenReturn(true);
    when(wx.getOauth2Service().getUserInfo("visitor")).thenReturn(new WxCpOauth2UserInfo().setOpenId("external"));
    when(wx.getOauth2Service().getUserInfo("empty")).thenReturn(new WxCpOauth2UserInfo().setUserId(" "));
    when(wx.getOauth2Service().getUserInfo("missing")).thenReturn(null);
    for (String code : new String[]{"visitor", "empty", "missing"}) {
      mvc.perform(get(CALLBACK).session(browser).param("state", "state-" + code).param("code", code))
          .andExpect(status().isBadRequest()).andExpect(content().string(""));
    }
    verify(sessions, never()).signIn(any(), any(), any(), any());
    when(wx.getOauth2Service().getUserInfo("denied")).thenReturn(new WxCpOauth2UserInfo().setUserId("member"));
    mvc.perform(get(CALLBACK).session(browser).param("state", "fresh").param("code", "denied"))
        .andExpect(status().isBadRequest()).andExpect(header().doesNotExist("Location"));
    verify(sessions).signIn(browser.getId(), "corp", 7L, "member");
  }

  @Test
  public void rejectExpiredStateAndConsumeBeforeExchange() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    CpOauthService.Sessions sessions = mock(CpOauthService.Sessions.class);
    MockMvc mvc = endpoint(wx, sessions);
    MockHttpSession browser = new MockHttpSession();
    mvc.perform(get(CALLBACK).session(browser).param("state", "valid")).andExpect(status().isBadRequest());
    mvc.perform(get(CALLBACK).session(browser).param("code", "ticket")).andExpect(status().isBadRequest());
    WxCpDefaultConfigImpl incomplete = new WxCpDefaultConfigImpl();
    incomplete.setCorpId("corp");
    when(wx.getWxCpConfigStorage()).thenReturn(incomplete);
    mvc.perform(get(CALLBACK).session(browser).param("state", "valid").param("code", "ticket"))
        .andExpect(status().isBadRequest());
    verify(sessions, never()).consumeState(any(), any(), any(), any());
    select(wx, 7);
    mvc.perform(get(CALLBACK).session(browser).param("state", "expired").param("code", "ticket"))
        .andExpect(status().isBadRequest());
    verify(wx, never()).getOauth2Service();
    when(sessions.consumeState("corp", 7L, browser.getId(), "valid")).thenReturn(true, false);
    when(wx.getOauth2Service().getUserInfo("ticket")).thenThrow(new WxErrorException("mock"));
    mvc.perform(get(CALLBACK).session(browser).param("state", "valid").param("code", "ticket"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    mvc.perform(get(CALLBACK).session(browser).param("state", "valid").param("code", "ticket"))
        .andExpect(status().isBadRequest());
    verify(wx.getOauth2Service()).getUserInfo("ticket");
    verify(sessions, never()).signIn(any(), any(), any(), any());
  }
}
