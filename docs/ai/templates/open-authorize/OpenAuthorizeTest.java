package example.wxjava;

import example.wxjava.OpenAuthorizeService.Approvals;
import example.wxjava.OpenAuthorizeService.Claim;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class OpenAuthorizeTest {
  private static final String START = "/wechat/open/authorize";
  private static final String CALLBACK = "/wechat/open/callback";
  private static final String STATE = "mock_state_for_test_only";
  private static final String TARGET = "https://example.org" + CALLBACK;
  private static final Claim CLAIM = () -> 7;

  private static MockMvc mvc(WxOpenService open, Approvals approvals) {
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn("platform");
    when(approvals.callback()).thenReturn(URI.create(TARGET));
    return MockMvcBuilders.standaloneSetup(new OpenAuthorizeController(new OpenAuthorizeService(open, approvals))).build();
  }

  private static WxOpenQueryAuthResult result(String app, Integer... scopes) {
    WxOpenAuthorizationInfo info = new WxOpenAuthorizationInfo();
    info.setAuthorizerAppid(app);
    info.setFuncInfo(Arrays.asList(scopes));
    WxOpenQueryAuthResult result = new WxOpenQueryAuthResult();
    result.setAuthorizationInfo(info);
    return result;
  }

  @Test
  public void bindsOnceWithActualScopesAndOriginalSession() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Approvals approvals = mock(Approvals.class);
    MockMvc mvc = mvc(open, approvals);
    MockHttpSession session = new MockHttpSession();
    when(open.getWxOpenConfigStorage().getComponentVerifyTicket()).thenReturn("ticket");
    when(approvals.begin("platform", session.getId())).thenReturn(STATE);
    String page = "https://mp.weixin.qq.com/cgi-bin/componentloginpage";
    when(open.getWxOpenComponentService().getPreAuthUrl(TARGET + "?state=" + STATE)).thenReturn(page);
    mvc.perform(post(START).session(session).param("redirect_uri", "https://example.invalid"))
        .andExpect(status().isSeeOther()).andExpect(redirectedUrl(page));
    when(approvals.consume("platform", session.getId(), STATE)).thenReturn(CLAIM).thenReturn(null);
    when(open.getWxOpenComponentService().getQueryAuth("one")).thenReturn(result("app", 7, 8, 7));
    when(approvals.bind(CLAIM, "app", new HashSet<>(Arrays.asList(7, 8)))).thenReturn(true);
    mvc.perform(get(CALLBACK).session(session).param("state", STATE).param("auth_code", "one"))
        .andExpect(status().isSeeOther()).andExpect(redirectedUrl("/account"))
        .andExpect(header().string("Cache-Control", "no-store")).andExpect(header().string("Referrer-Policy", "no-referrer"));
    mvc.perform(get(CALLBACK).session(session).param("state", STATE).param("auth_code", "one"))
        .andExpect(status().isBadRequest());
    verify(open.getWxOpenComponentService()).getQueryAuth("one");
    verify(approvals).bind(CLAIM, "app", new HashSet<>(Arrays.asList(7, 8)));
  }

  @Test
  public void rejectsMissingTicketWrongSessionAndWrongCodeParameter() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Approvals approvals = mock(Approvals.class);
    MockMvc mvc = mvc(open, approvals);
    mvc.perform(post(START)).andExpect(status().isForbidden());
    verify(approvals, never()).begin(any(), any());
    when(open.getWxOpenConfigStorage().getComponentVerifyTicket()).thenReturn("ticket");
    mvc.perform(post(START)).andExpect(status().isForbidden());
    when(approvals.begin(eq("platform"), anyString())).thenReturn(STATE + "&redirect=other");
    mvc.perform(post(START)).andExpect(status().isForbidden());
    when(approvals.begin(eq("platform"), anyString())).thenReturn(STATE);
    when(approvals.callback()).thenReturn(URI.create(TARGET + "?state=other"));
    mvc.perform(post(START)).andExpect(status().isForbidden());
    when(approvals.consume("platform", "original", STATE)).thenReturn(CLAIM);
    mvc.perform(get(CALLBACK).param("state", STATE).param("auth_code", "one")).andExpect(status().isBadRequest());
    mvc.perform(get(CALLBACK).param("state", STATE).param("code", "one")).andExpect(status().isBadRequest());
    verify(open.getWxOpenComponentService(), never()).getPreAuthUrl(any());
    verify(open.getWxOpenComponentService(), never()).getQueryAuth(any());
    verify(approvals, never()).bind(any(), any(), any());
  }

  @Test
  public void rejectsInvalidResponsesMissingScopeAndBindingConflict() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Approvals approvals = mock(Approvals.class);
    MockMvc mvc = mvc(open, approvals);
    when(approvals.consume(eq("platform"), anyString(), anyString())).thenReturn(CLAIM);
    when(open.getWxOpenComponentService().getQueryAuth(anyString())).thenReturn(null)
        .thenReturn(new WxOpenQueryAuthResult(), result(" ", 7), result("app", 7, null),
            result("app", 7, 0), result("app", 8), result("app", 7));
    for (int i = 0; i < 7; i++) {
      mvc.perform(get(CALLBACK).param("state", STATE + i).param("auth_code", "code" + i))
          .andExpect(status().isBadRequest()).andExpect(content().string(""));
    }
    verify(approvals).bind(any(), any(), any());
    verify(approvals).bind(CLAIM, "app", new HashSet<>(Arrays.asList(7)));
  }

  @Test
  public void consumesBeforeFailedExchangeAndPreventsReplay() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    Approvals approvals = mock(Approvals.class);
    MockMvc mvc = mvc(open, approvals);
    MockHttpSession session = new MockHttpSession();
    when(approvals.consume("platform", session.getId(), STATE)).thenReturn(CLAIM).thenReturn(null);
    when(open.getWxOpenComponentService().getQueryAuth("one")).thenThrow(new WxErrorException("failed"));
    mvc.perform(get(CALLBACK).session(session).param("state", STATE).param("auth_code", "one"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    mvc.perform(get(CALLBACK).session(session).param("state", STATE).param("auth_code", "one"))
        .andExpect(status().isBadRequest());
    verify(open.getWxOpenComponentService()).getQueryAuth("one");
    verify(approvals, never()).bind(any(), any(), any());
  }
}
