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
      WxMaJscode2SessionResult result = new WxMaJscode2SessionResult();
      result.setSessionKey("mock-only");
      result.setOpenid(code.equals("empty") ? " " : code.equals("other") ? "b" : "a");
      return result;
    });
    return service;
  }

  public static void main(String[] args) throws Exception {
    Sessions sessions = new Sessions();
    WxMaService one = service("one");
    WxMaService two = service("two");
    String token = LoginAdapter.login(one, sessions, "first");
    verify(one.getUserService()).getSessionInfo("first");
    String owner = sessions.owner(token);
    if (owner == null) {
      throw new AssertionError("existing session service was not used");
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
    try {
      LoginAdapter.login(one, sessions, "empty");
      throw new AssertionError("blank identity");
    } catch (IllegalArgumentException expected) {
      if (sessions.count() != 4) {
        throw new AssertionError("session created for invalid identity");
      }
    }
  }
}
