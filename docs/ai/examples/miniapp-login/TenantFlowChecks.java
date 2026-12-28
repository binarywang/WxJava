import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.function.BiConsumer;
import java.util.function.Function;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/** Offline contract shared by the native registry, Solon plugin and Spring Boot Starter. */
final class TenantFlowChecks {
  interface Login {
    MultiTenant.Identity login(String tenant, String code) throws WxErrorException;
  }

  private static WxMaUserService register(BiConsumer<String, WxMaService> register, String tenant)
      throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("app-" + tenant);
    when(service.getWxMaConfig()).thenReturn(config);
    WxMaUserService users = mock(WxMaUserService.class);
    when(service.getUserService()).thenReturn(users);
    WxMaJscode2SessionResult session = new WxMaJscode2SessionResult();
    session.setOpenid("same-openid");
    when(users.getSessionInfo("login-" + tenant)).thenReturn(session);
    register.accept(tenant, service);
    return users;
  }

  static void verifyFlow(BiConsumer<String, WxMaService> register, Function<String, WxMaService> select,
                         Login login) throws WxErrorException {
    WxMaUserService north = register(register, "north");
    WxMaUserService south = register(register, "south");
    MultiTenantPhone.Bindings bindings = mock(MultiTenantPhone.Bindings.class);
    MultiTenantPhone flow = new MultiTenantPhone(select, bindings);
    WxMaConfigHolder.set("previous");
    expectThrows(IllegalArgumentException.class, () -> login.login("missing", "unknown"));
    assertEquals(WxMaConfigHolder.get(), "default");
    verifyNoInteractions(north, south);

    when(north.getSessionInfo("bad")).thenThrow(new WxErrorException("offline"));
    WxMaConfigHolder.set("north");
    expectThrows(WxErrorException.class, () -> login.login("north", "bad"));
    assertEquals(WxMaConfigHolder.get(), "default");
    MultiTenant.Identity first = login.login("north", "login-north");
    MultiTenant.Identity second = login.login("south", "login-south");
    assertEquals(first.appId, "app-north");
    assertEquals(second.appId, "app-south");
    assertEquals(first.openId, second.openId);

    WxMaConfigHolder.set("north");
    assertFalse(flow.bind("user", "south", first, "wrong"));
    assertEquals(WxMaConfigHolder.get(), "default");
    verifyNoInteractions(bindings);
    when(bindings.openId("user", "south", "app-south")).thenReturn("same-openid");
    when(south.getPhoneNumber("failed", "same-openid")).thenThrow(new WxErrorException("offline"));
    WxMaConfigHolder.set("south");
    expectThrows(WxErrorException.class, () -> flow.bind("user", "south", second, "failed"));
    assertEquals(WxMaConfigHolder.get(), "default");
    verify(bindings, never()).bindIfCurrent(any(), any(), any(), any());

    WxMaPhoneNumberInfo info = new WxMaPhoneNumberInfo();
    info.setCountryCode("86");
    info.setPurePhoneNumber("00123");
    when(south.getPhoneNumber("grant", "same-openid")).thenReturn(info);
    when(bindings.bindIfCurrent("user", second, "86", "00123")).thenReturn(true);
    assertTrue(flow.bind("user", "south", second, "grant"));
    verify(north).getSessionInfo("bad");
    verify(north).getSessionInfo("login-north");
    verify(south).getSessionInfo("login-south");
    verify(south).getPhoneNumber("failed", "same-openid");
    verify(south).getPhoneNumber("grant", "same-openid");
    verifyNoMoreInteractions(north, south);
    verify(bindings).bindIfCurrent("user", second, "86", "00123");
    assertEquals(WxMaConfigHolder.get(), "default");
  }
}
