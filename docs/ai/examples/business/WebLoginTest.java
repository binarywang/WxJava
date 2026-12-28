import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.URLDecoder;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WebLoginTest {
  private static final String CALLBACK = "https://example.org/callback";

  @Test
  public void buildQrConnectForTheWebsiteApplication() throws Exception {
    WxMpService website;
    WxMpConfigStorageHolder.set("existing-account");
    try {
      website = WebsiteLogin.create("website", "mock-only");
      assertEquals(WxMpConfigStorageHolder.get(), "existing-account");
    } finally {
      WxMpConfigStorageHolder.remove();
    }
    WebsiteLogin.States states = mock(WebsiteLogin.States.class);
    URI callback = URI.create(CALLBACK + "?next=account&source=qr");
    expectThrows(IllegalArgumentException.class,
        () -> WebsiteLogin.start(website, states, "browser", URI.create("https://example.org/#fragment")));
    URI url = URI.create(WebsiteLogin.start(website, states, "browser", callback));
    ArgumentCaptor<String> state = ArgumentCaptor.forClass(String.class);
    verify(states).save(eq("website"), eq("browser"), state.capture(), eq(300));
    assertTrue(state.getValue().matches("[0-9a-f]{32}"));
    assertEquals(url.getHost(), "open.weixin.qq.com");
    assertEquals(url.getPath(), "/connect/qrconnect");
    assertEquals(URLDecoder.decode(url.getRawQuery(), "UTF-8"),
        "appid=website&redirect_uri=" + callback + "&response_type=code&scope=snsapi_login&state=" + state.getValue());
    assertFalse(url.getRawQuery().contains("&source="));
  }

  @Test
  public void consumeWebsiteStateBeforeExchangingTheCode() throws Exception {
    WxMpService website = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    WebsiteLogin.States states = mock(WebsiteLogin.States.class);
    when(states.consume("website", "browser", "once")).thenReturn(true, false);
    when(website.getWxMpConfigStorage().getAppId()).thenReturn("public-account");
    expectThrows(IllegalArgumentException.class, () -> WebsiteLogin.exchange(website, states, "browser", "once", "code"));
    when(website.getWxMpConfigStorage().getAppId()).thenReturn("website");
    expectThrows(IllegalArgumentException.class, () -> WebsiteLogin.exchange(website, states, "other", "once", "code"));
    expectThrows(IllegalArgumentException.class, () -> WebsiteLogin.exchange(website, states, "browser", "expired", "code"));
    verify(website, never()).getOAuth2Service();
    WxOAuth2AccessToken token = new WxOAuth2AccessToken();
    token.setOpenId("member");
    when(website.getOAuth2Service().getAccessToken("code")).thenReturn(token);
    assertEquals(WebsiteLogin.exchange(website, states, "browser", "once", "code"), "member");
    expectThrows(IllegalArgumentException.class, () -> WebsiteLogin.exchange(website, states, "browser", "once", "code"));
    verify(website.getOAuth2Service()).getAccessToken("code");
    when(states.consume("website", "browser", "fresh")).thenReturn(true);
    when(website.getOAuth2Service().getAccessToken("empty")).thenReturn(new WxOAuth2AccessToken());
    expectThrows(IllegalArgumentException.class, () -> WebsiteLogin.exchange(website, states, "browser", "fresh", "empty"));
    when(states.consume("website", "browser", "new")).thenReturn(true, false);
    when(website.getOAuth2Service().getAccessToken("bad")).thenThrow(new WxErrorException("mock"));
    expectThrows(WxErrorException.class, () -> WebsiteLogin.exchange(website, states, "browser", "new", "bad"));
    expectThrows(IllegalArgumentException.class, () -> WebsiteLogin.exchange(website, states, "browser", "new", "bad"));
    verify(website.getOAuth2Service()).getAccessToken("bad");
  }

  @Test
  public void requireTheOriginalMpSessionAndAnOpenId() throws Exception {
    WxMpService mp = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    when(mp.getWxMpConfigStorage().getAppId()).thenReturn("app");
    MpOauth.States states = mock(MpOauth.States.class);
    expectThrows(IllegalArgumentException.class, () -> MpOauth.authorize(mp, CALLBACK, " "));
    MpOauth.authorize(mp, CALLBACK, "once");
    verify(mp.getOAuth2Service()).buildAuthorizationUrl(CALLBACK, "snsapi_base", "once");
    when(states.consume("app", "browser", "once")).thenReturn(true, false);
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "browser", "once", " "));
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "browser", null, "ticket"));
    verify(states, never()).consume(any(), any(), any());
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "other", "once", "ticket"));
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "browser", "expired", "ticket"));
    verify(mp.getOAuth2Service(), never()).getAccessToken(anyString());

    WxOAuth2AccessToken token = new WxOAuth2AccessToken();
    token.setOpenId("bound");
    when(mp.getOAuth2Service().getAccessToken("ticket")).thenReturn(token);
    assertEquals(MpOauth.exchange(mp, states, "browser", "once", "ticket"), "bound");
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "browser", "once", "ticket"));
    verify(mp.getOAuth2Service()).getAccessToken("ticket");
    when(states.consume("app", "browser", "fresh")).thenReturn(true);
    when(mp.getOAuth2Service().getAccessToken("no-id")).thenReturn(new WxOAuth2AccessToken());
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "browser", "fresh", "no-id"));
    when(states.consume("app", "browser", "new")).thenReturn(true);
    when(mp.getOAuth2Service().getAccessToken("missing")).thenReturn(null);
    expectThrows(IllegalArgumentException.class, () -> MpOauth.exchange(mp, states, "browser", "new", "missing"));
  }

  @Test
  public void requireTheOriginalCpApplicationAndAnInternalMember() throws Exception {
    WxCpService cp = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    when(cp.getWxCpConfigStorage().getCorpId()).thenReturn("corp");
    when(cp.getWxCpConfigStorage().getAgentId()).thenReturn(7L);
    CpOauth.States states = mock(CpOauth.States.class);
    expectThrows(IllegalArgumentException.class, () -> CpOauth.authorize(cp, CALLBACK, null));
    CpOauth.authorize(cp, CALLBACK, "once");
    verify(cp.getOauth2Service()).buildAuthorizationUrl(CALLBACK, "once");
    when(states.consume("corp", 7L, "browser", "once")).thenReturn(true, false);
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", "once", null));
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", " ", "ticket"));
    verify(states, never()).consume(any(), any(), any(), any());
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "other", "once", "ticket"));
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", "expired", "ticket"));
    when(cp.getWxCpConfigStorage().getAgentId()).thenReturn(8L);
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", "once", "ticket"));
    verify(cp.getOauth2Service(), never()).getUserInfo(anyString());

    when(cp.getWxCpConfigStorage().getAgentId()).thenReturn(7L);
    when(cp.getOauth2Service().getUserInfo("ticket")).thenReturn(new WxCpOauth2UserInfo().setUserId("employee"));
    assertEquals(CpOauth.exchange(cp, states, "browser", "once", "ticket"), "employee");
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", "once", "ticket"));
    verify(cp.getOauth2Service()).getUserInfo("ticket");
    when(states.consume("corp", 7L, "browser", "visitor")).thenReturn(true);
    when(cp.getOauth2Service().getUserInfo("outside")).thenReturn(new WxCpOauth2UserInfo().setOpenId("visitor"));
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", "visitor", "outside"));
    when(states.consume("corp", 7L, "browser", "fresh")).thenReturn(true, false);
    when(cp.getOauth2Service().getUserInfo("invalid")).thenThrow(new WxErrorException("mock"));
    expectThrows(WxErrorException.class, () -> CpOauth.exchange(cp, states, "browser", "fresh", "invalid"));
    expectThrows(IllegalArgumentException.class, () -> CpOauth.exchange(cp, states, "browser", "fresh", "invalid"));
    verify(cp.getOauth2Service()).getUserInfo("invalid");
  }
}
