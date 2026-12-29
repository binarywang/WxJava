package example.wxjava;

import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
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

public class WebsiteLoginTest {
  private static final String CALLBACK = "/wechat/website/callback";
  private static final String TARGET = "https://example.org" + CALLBACK;

  private static MockMvc endpoint(WxMpService wx, WebsiteLoginService.Sessions sessions) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new WebsiteLoginController(new WebsiteLoginService(wx, sessions, URI.create(TARGET)))).build();
  }

  @Test
  public void requireTheOriginalBrowserAndConsumeOnlyOnce() throws Exception {
    isolateRealWebsiteClientFromExistingAccount();
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    WebsiteLoginService.Sessions sessions = mock(WebsiteLoginService.Sessions.class);
    MockMvc mvc = endpoint(wx, sessions);
    MockHttpSession browser = new MockHttpSession();
    when(wx.buildQrConnectUrl(eq(TARGET), eq("snsapi_login"), anyString()))
        .thenReturn("https://example.org/authorize");
    mvc.perform(get("/wechat/website/login").session(browser).param("callback", "https://example.net/ignored"))
        .andExpect(status().isFound()).andExpect(redirectedUrl("https://example.org/authorize"));
    ArgumentCaptor<String> captured = ArgumentCaptor.forClass(String.class);
    verify(sessions).save(eq("app"), eq(browser.getId()), captured.capture(), eq(300));
    String state = captured.getValue();
    assertTrue(state.matches("[a-f0-9]{32}"));
    verify(wx).buildQrConnectUrl(TARGET, "snsapi_login", state);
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
    WebsiteLoginService.Sessions sessions = mock(WebsiteLoginService.Sessions.class);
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

  private static void isolateRealWebsiteClientFromExistingAccount() {
    WebsiteLoginService.Sessions sessions = mock(WebsiteLoginService.Sessions.class);
    String previous = WxMpConfigStorageHolder.get();
    try {
      WxMpConfigStorageHolder.set("public-account");
      WebsiteLoginService login = new WebsiteLoginService("website", "mock-only", URI.create(TARGET), sessions);
      URI redirect = login.start("browser");
      assertEquals(WxMpConfigStorageHolder.get(), "public-account");
      assertEquals(redirect.getPath(), "/connect/qrconnect");
      assertTrue(redirect.getRawQuery().contains("appid=website"));
      assertTrue(redirect.getRawQuery().contains("scope=snsapi_login"));
      verify(sessions).save(eq("website"), eq("browser"), anyString(), eq(300));
    } finally {
      WxMpConfigStorageHolder.set(previous);
    }
  }
}
