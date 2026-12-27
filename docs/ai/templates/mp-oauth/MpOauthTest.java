package example.wxjava;

import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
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

public class MpOauthTest {
  private static final String CALLBACK = "/wechat/mp/callback";
  private static final String TARGET = "https://example.org" + CALLBACK;

  private static MockMvc endpoint(WxMpService wx, MpOauthService.Sessions sessions) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new MpOauthController(new MpOauthService(wx, sessions))).build();
  }

  @Test
  public void requireTheOriginalBrowserAndConsumeOnlyOnce() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    MpOauthService.Sessions sessions = mock(MpOauthService.Sessions.class);
    MockMvc mvc = endpoint(wx, sessions);
    MockHttpSession browser = new MockHttpSession();
    when(sessions.callback("app")).thenReturn(URI.create(TARGET));
    when(wx.getOAuth2Service().buildAuthorizationUrl(eq(TARGET), eq("snsapi_base"), anyString()))
        .thenReturn("https://example.org/authorize");
    mvc.perform(get("/wechat/mp/login").session(browser).param("callback", "https://example.net/ignored"))
        .andExpect(status().isFound()).andExpect(redirectedUrl("https://example.org/authorize"));
    ArgumentCaptor<String> captured = ArgumentCaptor.forClass(String.class);
    verify(sessions).save(eq("app"), eq(browser.getId()), captured.capture(), eq(300));
    String state = captured.getValue();
    assertTrue(state.matches("[a-f0-9]{32}"));
    verify(wx.getOAuth2Service()).buildAuthorizationUrl(TARGET, "snsapi_base", state);
    when(sessions.consumeState("app", browser.getId(), state)).thenReturn(true, false);
    WxOAuth2AccessToken token = new WxOAuth2AccessToken();
    String openId = "bound";
    token.setOpenId(openId);
    token.setAccessToken("mock-only");
    when(wx.getOAuth2Service().getAccessToken("ticket")).thenReturn(token);
    when(sessions.signIn(browser.getId(), "app", openId)).thenReturn(true);
    mvc.perform(get(CALLBACK).session(new MockHttpSession()).param("code", "ticket").param("state", state))
        .andExpect(status().isBadRequest());
    verify(wx.getOAuth2Service(), never()).getAccessToken(anyString());
    mvc.perform(get(CALLBACK).session(browser).param("code", "ticket").param("state", state))
        .andExpect(status().isFound()).andExpect(redirectedUrl("/account")).andExpect(content().string(""))
        .andExpect(header().string("Cache-Control", "no-store"));
    mvc.perform(get(CALLBACK).session(browser).param("code", "ticket").param("state", state))
        .andExpect(status().isBadRequest());
    verify(wx.getOAuth2Service()).getAccessToken("ticket");
    verify(sessions).signIn(browser.getId(), "app", openId);
  }

  @Test
  public void stopOnInvalidStateOrExchangeFailure() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    MpOauthService.Sessions sessions = mock(MpOauthService.Sessions.class);
    MockMvc mvc = endpoint(wx, sessions);
    MockHttpSession browser = new MockHttpSession();
    mvc.perform(get(CALLBACK).session(browser).param("code", "ticket")).andExpect(status().isBadRequest());
    mvc.perform(get(CALLBACK).session(browser).param("code", "ticket").param("state", "expired"))
        .andExpect(status().isBadRequest());
    verify(wx, never()).getOAuth2Service();
    when(sessions.consumeState("app", browser.getId(), "valid")).thenReturn(true);
    when(wx.getOAuth2Service().getAccessToken("ticket")).thenThrow(new WxErrorException("mock"));
    mvc.perform(get(CALLBACK).session(browser).param("code", "ticket").param("state", "valid"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(sessions, never()).signIn(anyString(), anyString(), anyString());
  }
}
