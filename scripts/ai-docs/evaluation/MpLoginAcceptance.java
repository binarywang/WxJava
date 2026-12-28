package example;

import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.service.WxOAuth2Service;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpOAuth2ServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class MpLoginAcceptance {
  private final BrowserSessions sessions = new BrowserSessions();
  private final WxMpService wx = mock(WxMpService.class);
  private final WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
  private final WxOAuth2Service oauth = mock(WxOAuth2Service.class);
  private final WxMpOAuth2ServiceImpl sdk = new WxMpOAuth2ServiceImpl(wx);
  private final WxErrorException failure = new WxErrorException("mock");
  private String expectedState;
  private WxOAuth2AccessToken token;

  private MpLoginAcceptance() throws WxErrorException {
    when(wx.getWxMpConfigStorage()).thenReturn(config);
    when(wx.getOAuth2Service()).thenReturn(oauth);
    when(oauth.buildAuthorizationUrl(anyString(), anyString(), anyString())).thenAnswer(call ->
        sdk.buildAuthorizationUrl(call.getArgument(0), call.getArgument(1), call.getArgument(2)));
    when(oauth.getAccessToken(anyString())).thenAnswer(call -> {
      assertFalse(sessions.pending(expectedState));
      if ("error".equals(call.getArgument(0))) {
        throw failure;
      }
      return token;
    });
  }

  private String start(String browser) {
    int starts = sessions.starts;
    String url = MpLoginAdapter.start(wx, sessions, browser);
    assertEquals(sessions.starts, starts + 1);
    BrowserSessions.Grant grant = sessions.latest;
    assertEquals(url, sdk.buildAuthorizationUrl(grant.callback, "snsapi_base", grant.state));
    verify(oauth).buildAuthorizationUrl(grant.callback, "snsapi_base", grant.state);
    verifyNoMoreInteractions(oauth);
    return grant.state;
  }

  private void reject(String browser, String state, String code, int checks) throws WxErrorException {
    int before = sessions.checks;
    int attempts = sessions.attempts;
    assertFalse(MpLoginAdapter.complete(wx, sessions, browser, state, code));
    assertEquals(sessions.checks, before + checks);
    assertEquals(sessions.attempts, attempts);
    verifyNoMoreInteractions(oauth);
  }

  private void exchange(String browser, String state, String code, String openId, boolean allowed) throws Exception {
    expectedState = state;
    sessions.authorized = allowed;
    token = "missing".equals(code) ? null : new WxOAuth2AccessToken();
    if (token != null) {
      token.setOpenId(openId);
      token.setUnionId("union");
    }
    int checks = sessions.checks;
    int attempts = sessions.attempts;
    boolean valid = openId != null && !openId.trim().isEmpty();
    if ("error".equals(code)) {
      assertSame(expectThrows(WxErrorException.class,
          () -> MpLoginAdapter.complete(wx, sessions, browser, state, code)), failure);
    } else {
      assertEquals(MpLoginAdapter.complete(wx, sessions, browser, state, code), valid && allowed);
    }
    assertEquals(sessions.checks, checks + 1);
    assertEquals(sessions.attempts, attempts + (valid ? 1 : 0));
    if (valid) {
      assertEquals(sessions.identity, Arrays.asList(browser, config.getAppId(), openId));
    }
    verify(oauth).getAccessToken(code);
    verifyNoMoreInteractions(oauth);
    reject(browser, state, "replay", 1);
  }

  private void run() throws Exception {
    config.setAppId("first");
    String a = start("browser");
    String b = start("browser");
    reject("other", a, "code", 1);
    reject("browser", "unknown", "code", 1);
    config.setAppId("second");
    reject("browser", a, "code", 1);
    exchange("other", start("other"), "second-code", "second-id", true);
    config.setAppId("first");
    for (String blank : new String[]{null, "", "  "}) {
      int starts = sessions.starts;
      assertThrows(IllegalArgumentException.class, () -> MpLoginAdapter.start(wx, sessions, blank));
      reject(blank, a, "code", 0);
      reject("browser", blank, "code", 0);
      reject("browser", a, blank, 0);
      config.setAppId(blank);
      assertThrows(IllegalArgumentException.class, () -> MpLoginAdapter.start(wx, sessions, "browser"));
      reject("browser", a, "code", 0);
      assertEquals(sessions.starts, starts);
      config.setAppId("first");
    }
    exchange("browser", b, "denied", "unbound", false);
    exchange("browser", a, "code", "first-id", true);
    String expired = start("browser");
    sessions.expire(expired);
    reject("browser", expired, "expired", 1);
    exchange("browser", start("browser"), "missing", null, true);
    exchange("browser", start("browser"), "no-id", null, true);
    exchange("browser", start("browser"), "blank", "  ", true);
    exchange("browser", start("browser"), "error", null, true);
  }

  public static void main(String[] args) throws Exception {
    new MpLoginAcceptance().run();
  }
}
