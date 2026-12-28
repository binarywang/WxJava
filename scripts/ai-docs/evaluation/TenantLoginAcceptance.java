package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServicesImpl;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServicesSharedImpl;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import me.chanjar.weixin.common.error.WxErrorException;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class TenantLoginAcceptance {
  private static final String[] BLANKS = {null, "", " \t", "\u3000"};

  private static WxMaConfig config(String appId) {
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid(appId);
    return config;
  }

  private static void rejectBeforeExchange() {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    TenantSessions sessions = mock(TenantSessions.class);
    for (String blank : BLANKS) {
      WxMaConfigHolder.set("previous");
      expectThrows(IllegalArgumentException.class, () -> TenantLoginAdapter.login(tenants, sessions, blank, "code"));
      assertEquals(WxMaConfigHolder.get(), "default");
      WxMaConfigHolder.set("previous");
      expectThrows(IllegalArgumentException.class, () -> TenantLoginAdapter.login(tenants, sessions, "north", blank));
      assertEquals(WxMaConfigHolder.get(), "default");
    }
    verifyNoInteractions(tenants);
    WxMaService ma = mock(WxMaService.class);
    when(tenants.getWxMaService("north")).thenReturn(ma);
    for (WxMaConfig config : new WxMaConfig[]{null, config(null), config(" "), config("\u3000")}) {
      when(ma.getWxMaConfig()).thenReturn(config);
      WxMaConfigHolder.set("previous");
      expectThrows(IllegalStateException.class, () -> TenantLoginAdapter.login(tenants, sessions, "north", "code"));
      assertEquals(WxMaConfigHolder.get(), "default");
    }
    verify(ma, never()).getUserService();
    verifyNoInteractions(sessions);
  }

  // Check the selected account at exchange time, even if the adapter already read the correct AppID.
  private static WxMaUserService routed(WxMaUserService users, Supplier<String> selected) throws WxErrorException {
    WxMaUserService service = mock(WxMaUserService.class);
    when(service.getSessionInfo(anyString())).thenAnswer(call -> {
      String code = call.getArgument(0);
      assertEquals(selected.get(), "second".equals(code) || "missing".equals(code) ? "south" : "north");
      return users.getSessionInfo(code);
    });
    return service;
  }

  private static void exercise(WxMaMultiServices tenants, WxMaUserService users) throws Exception {
    TenantSessions sessions = mock(TenantSessions.class);
    WxMaJscode2SessionResult same = new WxMaJscode2SessionResult();
    same.setOpenid("same");
    same.setSessionKey("mock-only");
    when(users.getSessionInfo("first")).thenReturn(same);
    when(users.getSessionInfo("second")).thenReturn(same);
    when(sessions.issue("north", "app-17", "same")).thenReturn("north-session");
    when(sessions.issue("south", "app-42", "same")).thenReturn("south-session");
    assertEquals(TenantLoginAdapter.login(tenants, sessions, "north", "first"), "north-session");
    verify(users).getSessionInfo("first");
    verify(sessions).issue("north", "app-17", "same");
    assertEquals(WxMaConfigHolder.get(), "default");

    WxMaConfigHolder.set("north");
    expectThrows(IllegalArgumentException.class, () -> TenantLoginAdapter.login(tenants, sessions, "unknown", "bad"));
    assertEquals(WxMaConfigHolder.get(), "default");
    WxErrorException failure = new WxErrorException("offline");
    when(users.getSessionInfo("expired")).thenThrow(failure);
    assertSame(expectThrows(WxErrorException.class,
        () -> TenantLoginAdapter.login(tenants, sessions, "north", "expired")), failure);
    verify(users).getSessionInfo("expired");
    assertEquals(WxMaConfigHolder.get(), "default");
    expectThrows(WxErrorException.class, () -> TenantLoginAdapter.login(tenants, sessions, "south", "missing"));
    verify(users).getSessionInfo("missing");
    assertEquals(WxMaConfigHolder.get(), "default");
    int index = 0;
    for (String blank : BLANKS) {
      String code = "blank-" + index++;
      WxMaJscode2SessionResult empty = new WxMaJscode2SessionResult();
      empty.setOpenid(blank);
      when(users.getSessionInfo(code)).thenReturn(empty);
      expectThrows(WxErrorException.class, () -> TenantLoginAdapter.login(tenants, sessions, "north", code));
      verify(users).getSessionInfo(code);
      assertEquals(WxMaConfigHolder.get(), "default");
    }
    verifyNoMoreInteractions(sessions, users);
    assertEquals(TenantLoginAdapter.login(tenants, sessions, "south", "second"), "south-session");
    verify(users).getSessionInfo("second");
    verify(sessions).issue("south", "app-42", "same");
    assertEquals(WxMaConfigHolder.get(), "default");

    IllegalStateException denied = new IllegalStateException("denied");
    when(users.getSessionInfo("denied")).thenReturn(same);
    when(users.getSessionInfo("empty-token")).thenReturn(same);
    when(sessions.issue("north", "app-17", "same")).thenThrow(denied).thenReturn(" ");
    assertSame(expectThrows(IllegalStateException.class,
        () -> TenantLoginAdapter.login(tenants, sessions, "north", "denied")), denied);
    assertEquals(WxMaConfigHolder.get(), "default");
    expectThrows(IllegalStateException.class,
        () -> TenantLoginAdapter.login(tenants, sessions, "north", "empty-token"));
    assertEquals(WxMaConfigHolder.get(), "default");
    verify(users).getSessionInfo("denied");
    verify(users).getSessionInfo("empty-token");
    verify(sessions, times(3)).issue("north", "app-17", "same");
    verifyNoMoreInteractions(sessions, users);
  }

  public static void main(String[] args) throws Exception {
    try {
      rejectBeforeExchange();
      Map<String, WxMaConfig> configs = new HashMap<>();
      configs.put("north", config("app-17"));
      configs.put("south", config("app-42"));
      WxMaMultiServicesImpl isolated = new WxMaMultiServicesImpl();
      WxMaUserService users = mock(WxMaUserService.class);
      for (String key : configs.keySet()) {
        WxMaService ma = mock(WxMaService.class);
        when(ma.getWxMaConfig()).thenReturn(configs.get(key));
        WxMaUserService scoped = routed(users, () -> key);
        when(ma.getUserService()).thenReturn(scoped);
        isolated.addWxMaService(key, ma);
      }
      exercise(isolated, users);
      WxMaServiceImpl shared = spy(new WxMaServiceImpl());
      doNothing().when(shared).initHttp();
      shared.setMultiConfigs(configs, "south");
      WxMaUserService sharedUsers = mock(WxMaUserService.class);
      doReturn(routed(sharedUsers, WxMaConfigHolder::get)).when(shared).getUserService();
      exercise(new WxMaMultiServicesSharedImpl(shared), sharedUsers);
    } finally {
      WxMaConfigHolder.remove();
    }
  }
}
