package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import me.chanjar.weixin.common.error.WxErrorException;

import static org.mockito.Mockito.*;

public final class LoginAcceptance {
  private static WxMaService service(String appId) throws WxErrorException {
    WxMaService service = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    when(service.getWxMaConfig().getAppid()).thenReturn(appId);
    when(service.getUserService().getSessionInfo(anyString())).thenAnswer(call -> {
      String code = call.getArgument(0);
      if (code.equals("missing")) {
        return null;
      }
      WxMaJscode2SessionResult result = new WxMaJscode2SessionResult();
      result.setSessionKey("mock-only");
      result.setOpenid(code.equals("empty") ? " " : code.equals("other") ? "b" : "a");
      return result;
    });
    return service;
  }

  public static void main(String[] args) throws Exception {
    Sessions sessions = new Sessions();
    String previous = sessions.issue("one", "a");
    WxMaService one = service("one");
    WxMaService two = service("two");
    String token = LoginAdapter.login(one, sessions, "first");
    verify(one.getUserService()).getSessionInfo("first");
    String owner = sessions.owner(token);
    if (previous.equals(token) || !sessions.owner(previous).equals(owner)) {
      throw new AssertionError("login must reuse the existing (AppID, OpenID) account and issue a new session");
    }
    String repeat = LoginAdapter.login(one, sessions, "repeat");
    if (token.equals(repeat) || !owner.equals(sessions.owner(repeat))) {
      throw new AssertionError("repeat login");
    }
    String other = sessions.owner(LoginAdapter.login(one, sessions, "other"));
    String separate = sessions.owner(LoginAdapter.login(two, sessions, "first"));
    if (other == null || separate == null || owner.equals(other) || owner.equals(separate)) {
      throw new AssertionError("account isolation");
    }
    reject(one, sessions, "empty");
    reject(one, sessions, "missing");
    reject(service(" "), sessions, "blank-app");
    reject(service(null), sessions, "missing-app");
  }

  private static void reject(WxMaService service, Sessions sessions, String code) throws Exception {
    int issued = sessions.count();
    try {
      LoginAdapter.login(service, sessions, code);
      throw new AssertionError("invalid login identity");
    } catch (IllegalArgumentException expected) {
      if (sessions.count() != issued) {
        throw new AssertionError("session created for invalid identity");
      }
    }
  }
}
