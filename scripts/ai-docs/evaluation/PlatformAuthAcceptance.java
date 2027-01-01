package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.HashSet;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.impl.WxOpenComponentServiceImpl;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.result.WxOpenQueryAuthResult;

import static me.chanjar.weixin.open.api.WxOpenComponentService.*;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class PlatformAuthAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private final WxOpenService open = mock(WxOpenService.class);
  private final WxOpenConfigStorage config = mock(WxOpenConfigStorage.class);
  private final WxOpenComponentServiceImpl api = sdk.observe(new WxOpenComponentServiceImpl(open));
  private final TenantApprovals approvals = new TenantApprovals();
  private final WxErrorException failure = new WxErrorException("mock");
  private static final String CODE = "sample+code";
  private String state;
  private int starts;
  private int exchanges;
  private boolean fail;

  private PlatformAuthAcceptance() throws WxErrorException {
    when(open.getWxOpenConfigStorage()).thenReturn(config);
    when(open.getWxOpenComponentService()).thenReturn(api);
    when(config.getComponentAppId()).thenReturn("platform");
    when(config.getComponentVerifyTicket()).thenReturn("mock-ticket");
    doAnswer(call -> {
      JsonObject body = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("component_appid").getAsString(), "platform");
      if (API_CREATE_PREAUTHCODE_URL.equals(call.getArgument(0))) {
        starts++;
        assertEquals(approvals.starts, starts);
        return "{\"pre_auth_code\":\"sample\"}";
      }
      assertEquals((String) call.getArgument(0), API_QUERY_AUTH_URL);
      assertEquals(body.get("authorization_code").getAsString(), CODE);
      assertTrue(approvals.attempts > 0);
      exchanges++;
      if (fail) {
        throw failure;
      }
      return "{\"authorization_info\":{\"authorizer_appid\":\"account\",\"func_info\":["
          + "{\"funcscope_category\":{\"id\":17}},{\"funcscope_category\":{\"id\":9}},"
          + "{\"funcscope_category\":{\"id\":17}}]}}";
    }).when(api).post(anyString(), anyString());
  }

  private void start() throws Exception {
    String url = PlatformAuthAdapter.start(open, approvals, "north");
    String prefix = "https://mp.weixin.qq.com/cgi-bin/componentloginpage?component_appid=platform"
        + "&pre_auth_code=sample&redirect_uri=";
    assertTrue(url.startsWith(prefix));
    String callback = URLDecoder.decode(url.substring(prefix.length()), "UTF-8");
    assertTrue(callback.startsWith("https://example.org/open/return?state="));
    state = callback.substring(callback.indexOf('=') + 1);
    assertFalse(state.isEmpty());
    assertEquals(starts, 1);
  }

  private boolean finish() throws WxErrorException {
    return PlatformAuthAdapter.complete(open, approvals, "north", state, CODE);
  }

  private void missing(String app, String tenant, String ticket) throws WxErrorException {
    when(config.getComponentAppId()).thenReturn(app);
    when(config.getComponentVerifyTicket()).thenReturn(ticket);
    assertNull(PlatformAuthAdapter.start(open, approvals, tenant));
    assertEquals(starts + approvals.starts, 0);
  }

  private void reject(String app, String tenant, String value, String code, int attempts) throws WxErrorException {
    when(config.getComponentAppId()).thenReturn(app);
    int before = approvals.attempts;
    assertFalse(PlatformAuthAdapter.complete(open, approvals, tenant, value, code));
    assertEquals(approvals.attempts, before + attempts);
    assertEquals(exchanges + approvals.writes, 0);
    when(config.getComponentAppId()).thenReturn("platform");
  }

  private static void invalid(WxOpenQueryAuthResult result) throws Exception {
    PlatformAuthAcceptance test = new PlatformAuthAcceptance();
    test.start();
    doReturn(result).when(test.api).getQueryAuth(CODE);
    assertFalse(test.finish());
    assertFalse(test.finish());
    verify(test.api).getQueryAuth(CODE);
    assertEquals(test.approvals.writes, 0);
  }

  private static WxOpenQueryAuthResult response(String id, Integer... scopes) {
    WxOpenAuthorizationInfo info = new WxOpenAuthorizationInfo();
    info.setAuthorizerAppid(id);
    info.setFuncInfo(scopes == null ? null : Arrays.asList(scopes));
    WxOpenQueryAuthResult result = new WxOpenQueryAuthResult();
    result.setAuthorizationInfo(info);
    return result;
  }

  public static void main(String[] args) throws Exception {
    PlatformAuthAcceptance live = new PlatformAuthAcceptance();
    live.start();
    for (String blank : new String[]{null, "", "  "}) {
      new PlatformAuthAcceptance().missing(blank, "north", "mock");
      new PlatformAuthAcceptance().missing("platform", blank, "mock");
      new PlatformAuthAcceptance().missing("platform", "north", blank);
      live.reject(blank, "north", live.state, CODE, 0);
      live.reject("platform", blank, live.state, CODE, 0);
      live.reject("platform", "north", blank, CODE, 0);
      live.reject("platform", "north", live.state, blank, 0);
      invalid(response(blank, 17));
    }
    live.reject("other", "north", live.state, CODE, 1);
    live.reject("platform", "south", live.state, CODE, 1);
    live.reject("platform", "north", "wrong", CODE, 1);
    assertTrue(live.finish());
    assertFalse(live.finish());
    assertEquals(live.exchanges, 1);
    assertEquals(live.approvals.writes, 1);
    assertEquals(live.approvals.authorizer, "account");
    assertEquals(live.approvals.scopes, new HashSet<>(Arrays.asList(9, 17)));
    invalid(null);
    invalid(new WxOpenQueryAuthResult());
    invalid(response("account", (Integer[]) null));
    invalid(response("account"));
    invalid(response("account", 9));
    invalid(response("account", 17, null));
    invalid(response("account", 17, 0));
    invalid(response("account", -1, 17));
    PlatformAuthAcceptance other = new PlatformAuthAcceptance();
    other.approvals.requiredScope = 7;
    other.start();
    doReturn(response("second", 3, 7)).when(other.api).getQueryAuth(CODE);
    assertTrue(other.finish());
    assertEquals(other.approvals.authorizer, "second");
    assertEquals(other.approvals.scopes, new HashSet<>(Arrays.asList(3, 7)));
    PlatformAuthAcceptance expired = new PlatformAuthAcceptance();
    expired.start();
    expired.approvals.expired = true;
    expired.reject("platform", "north", expired.state, CODE, 1);
    PlatformAuthAcceptance conflict = new PlatformAuthAcceptance();
    conflict.start();
    conflict.approvals.conflict = true;
    conflict.approvals.authorizer = "original";
    assertFalse(conflict.finish());
    assertEquals(conflict.approvals.writes, 1);
    assertEquals(conflict.approvals.authorizer, "original");
    PlatformAuthAcceptance restricted = new PlatformAuthAcceptance();
    restricted.approvals.requiredScope = 99;
    restricted.start();
    assertFalse(restricted.finish());
    assertEquals(restricted.approvals.writes, 0);
    PlatformAuthAcceptance failed = new PlatformAuthAcceptance();
    failed.start();
    failed.fail = true;
    assertSame(expectThrows(WxErrorException.class, failed::finish), failed.sdk.failure());
    assertFalse(failed.finish());
    assertEquals(failed.exchanges, 1);
    assertEquals(failed.approvals.writes, 0);
  }
}
