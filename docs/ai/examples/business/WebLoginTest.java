import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.mp.api.WxMpService;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WebLoginTest {
  private static final String CALLBACK = "https://example.org/callback";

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
