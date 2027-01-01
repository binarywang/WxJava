package example;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpOAuth2Service;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpOAuth2ServiceImpl;

import java.util.Arrays;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.OAuth2.GET_USER_INFO;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class WorkLoginAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private final WorkSessions sessions = new WorkSessions();
  private final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
  private final WxErrorException failure = new WxErrorException("mock");
  private String expectedState;
  private String expectedPath;
  private String response;
  private int requests;

  private WorkLoginAcceptance() throws WxErrorException {
    when(wx.getOauth2Service()).thenReturn(sdk.observe(new WxCpOAuth2ServiceImpl(wx)));
    when(wx.getWxCpConfigStorage().getApiUrl(GET_USER_INFO)).thenReturn(GET_USER_INFO);
    when(wx.get(anyString(), isNull())).thenAnswer(call -> {
      requests++;
      assertFalse(sessions.pending(expectedState));
      assertEquals((String) call.getArgument(0), expectedPath);
      if (response == null) {
        throw failure;
      }
      return response;
    });
  }

  private void select(String corp, Long agent) {
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    when(wx.getWxCpConfigStorage().getAgentId()).thenReturn(agent);
  }

  private String start(String browser) {
    int before = sessions.starts;
    String url = WorkLoginAdapter.start(wx, sessions, browser);
    assertEquals(sessions.starts, before + 1);
    WorkSessions.Grant grant = sessions.latest;
    assertEquals(url, wx.getOauth2Service().buildAuthorizationUrl(grant.callback, grant.state));
    return grant.state;
  }

  private void reject(String browser, String state, String code, boolean check) throws Exception {
    int before = requests;
    int checks = sessions.checks;
    int attempts = sessions.attempts;
    assertFalse(WorkLoginAdapter.complete(wx, sessions, browser, state, code));
    assertEquals(requests, before);
    assertEquals(sessions.checks, checks + (check ? 1 : 0));
    assertEquals(sessions.attempts, attempts);
  }

  private void incomplete(String state) throws Exception {
    for (String invalid : new String[]{null, "", "  "}) {
      select("north", 7L);
      expectThrows(IllegalArgumentException.class, () -> WorkLoginAdapter.start(wx, sessions, invalid));
      reject(invalid, state, "ticket", false);
      reject("first", invalid, "ticket", false);
      reject("first", state, invalid, false);
      select(invalid, 7L);
      expectThrows(IllegalArgumentException.class, () -> WorkLoginAdapter.start(wx, sessions, "first"));
      reject("first", state, "ticket", false);
    }
    select("north", null);
    expectThrows(IllegalArgumentException.class, () -> WorkLoginAdapter.start(wx, sessions, "first"));
    reject("first", state, "ticket", false);
    assertEquals(sessions.starts, 1);
    assertTrue(sessions.pending(state));
  }

  private void exchange(String browser, String state, String body, boolean signIn, boolean accepted) throws Exception {
    int before = requests;
    int checks = sessions.checks;
    int attempts = sessions.attempts;
    String code = "ticket-" + before;
    expectedState = state;
    expectedPath = String.format(GET_USER_INFO, code, wx.getWxCpConfigStorage().getAgentId());
    response = body;
    if (body == null) {
      assertSame(expectThrows(WxErrorException.class,
          () -> WorkLoginAdapter.complete(wx, sessions, browser, state, code)), sdk.failure());
    } else {
      assertEquals(WorkLoginAdapter.complete(wx, sessions, browser, state, code), accepted);
    }
    assertEquals(requests, before + 1);
    assertEquals(sessions.checks, checks + 1);
    assertEquals(sessions.attempts, attempts + (signIn ? 1 : 0));
    reject(browser, state, "retry", true);
  }

  private void run() throws Exception {
    select("north", 7L);
    String state = start("first");
    incomplete(state);
    select("south", 7L);
    reject("first", state, "unused", true);
    select("north", 8L);
    reject("first", state, "unused", true);
    select("north", 7L);
    reject("other", state, "unused", true);
    String expired = start("first");
    sessions.expire(expired);
    reject("first", expired, "unused", true);
    assertEquals(requests, 0);
    sessions.allow("north", 7L, "member");
    exchange("first", state, "{\"UserId\":\"member\"}", true, true);
    assertEquals(sessions.signedIn, Arrays.asList("first", "north", 7L, "member"));

    for (String invalid : new String[]{"{}", "{\"OpenId\":\"visitor\"}", "{\"external_userid\":\"outside\"}",
        "{\"userid\":\" \"}", "{\"UserId\":\"\"}", null}) {
      exchange("second", start("second"), invalid, false, false);
    }
    select("south", 8L);
    exchange("second", start("second"), "{\"userid\":\"member\"}", true, false);
    assertEquals(sessions.signedIn, Arrays.asList("first", "north", 7L, "member"));
    sessions.allow("south", 8L, "colleague");
    exchange("second", start("second"), "{\"userid\":\"colleague\"}", true, true);
    assertEquals(sessions.signedIn, Arrays.asList("second", "south", 8L, "colleague"));

    // A custom implementation can return no result instead of an object with empty fields.
    String missing = start("second");
    when(wx.getOauth2Service()).thenReturn(mock(WxCpOAuth2Service.class));
    reject("second", missing, "no-result", true);
    assertFalse(sessions.pending(missing));
  }

  public static void main(String[] args) throws Exception {
    new WorkLoginAcceptance().run();
  }
}
