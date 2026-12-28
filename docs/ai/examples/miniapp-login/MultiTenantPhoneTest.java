import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.api.impl.WxMaUserServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServicesImpl;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServicesSharedImpl;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.User.GET_PHONE_NUMBER_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class MultiTenantPhoneTest {
  private static final String PHONE = "{\"phone_info\":{\"countryCode\":\"86\",\"purePhoneNumber\":\"00123\"}}";

  @Test
  public void independentServicesKeepTenantIdentity() throws Exception {
    WxMaMultiServicesImpl tenants = new WxMaMultiServicesImpl();
    TenantFlowChecks.verifyFlow(tenants::addWxMaService, tenants::getWxMaService,
        (tenant, code) -> MultiTenant.login(tenants, tenant, code));
  }

  private static final class Fixture {
    final WxMaService transport = mock(WxMaService.class);
    final WxMaService shared = spy(new WxMaServiceImpl());
    final WxMaMultiServices tenants = new WxMaMultiServicesSharedImpl(shared);
    final MultiTenantPhone.Bindings bindings = mock(MultiTenantPhone.Bindings.class);
    final MultiTenantPhone flow = new MultiTenantPhone(tenants::getWxMaService, bindings);

    Fixture() throws WxErrorException {
      doNothing().when(shared).initHttp();
      Map<String, WxMaConfig> configs = new HashMap<>();
      for (String tenant : new String[]{"north", "south"}) {
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
        config.setAppid("app-" + tenant);
        configs.put(tenant, config);
        when(bindings.openId("user", tenant, config.getAppid())).thenReturn("same");
      }
      shared.setMultiConfigs(configs, "north");
      doReturn(new WxMaUserServiceImpl(transport)).when(shared).getUserService();
      WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
      identity.setOpenid("same");
      when(transport.jsCode2SessionInfo(anyString())).thenReturn(identity);
    }
  }

  @Test
  public void rejectWrongTenantBeforeRedeemingThenSelectSouth() throws Exception {
    Fixture f = new Fixture();
    MultiTenant.Identity north = MultiTenant.login(f.tenants, "north", "login-a");
    MultiTenant.Identity south = MultiTenant.login(f.tenants, "south", "login-b");
    assertEquals(north.openId, south.openId);
    WxMaConfigHolder.set("north");
    assertFalse(f.flow.bind("user", "south", north, "grant"));
    assertEquals(WxMaConfigHolder.get(), "default");
    verify(f.transport, never()).post(anyString(), anyString());
    verifyNoInteractions(f.bindings);

    when(f.transport.post(eq(GET_PHONE_NUMBER_URL), anyString())).thenAnswer(call -> {
      assertEquals(f.shared.getWxMaConfig().getAppid(), "app-south");
      JsonObject body = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("code").getAsString(), "grant");
      assertEquals(body.get("openid").getAsString(), south.openId);
      return PHONE;
    });
    when(f.bindings.bindIfCurrent("user", south, "86", "00123")).thenReturn(true);
    assertTrue(f.flow.bind("user", "south", south, "grant"));
    verify(f.transport).post(eq(GET_PHONE_NUMBER_URL), anyString());
    verify(f.bindings).bindIfCurrent("user", south, "86", "00123");
    assertEquals(WxMaConfigHolder.get(), "default");
  }

  @Test
  public void rejectStaleSessionAndChangedBindingsBeforeExchange() throws Exception {
    Fixture f = new Fixture();
    MultiTenant.Identity session = MultiTenant.login(f.tenants, "north", "login");
    assertFalse(f.flow.bind("user", "north", null, "grant"));
    assertFalse(f.flow.bind("user", "north", session, "\u3000"));
    when(f.bindings.openId("user", "north", "old-app")).thenReturn("same");
    assertFalse(f.flow.bind("user", "north", new MultiTenant.Identity("north", "old-app", "same"), "grant"));
    assertEquals(WxMaConfigHolder.get(), "default");
    when(f.bindings.openId("user", "missing", "app-north")).thenReturn("same");
    assertFalse(f.flow.bind("user", "missing", new MultiTenant.Identity("missing", "app-north", "same"), "grant"));
    when(f.bindings.openId("user", "north", session.appId)).thenReturn("changed");
    assertFalse(f.flow.bind("user", "north", session, "grant"));
    verify(f.transport, never()).post(anyString(), anyString());
    verify(f.bindings, never()).bindIfCurrent(any(), any(), any(), any());
    assertEquals(WxMaConfigHolder.get(), "default");
  }

  @Test
  public void handleExpiredGrantsMalformedNumbersAndConflicts() throws Exception {
    Fixture f = new Fixture();
    MultiTenant.Identity session = MultiTenant.login(f.tenants, "south", "login");
    when(f.transport.post(eq(GET_PHONE_NUMBER_URL), anyString()))
      .thenThrow(new WxErrorException("expired")).thenReturn("{}", PHONE.replace("00123", "0 123"), PHONE);
    expectThrows(WxErrorException.class, () -> f.flow.bind("user", "south", session, "expired"));
    assertEquals(WxMaConfigHolder.get(), "default");
    assertFalse(f.flow.bind("user", "south", session, "empty"));
    assertFalse(f.flow.bind("user", "south", session, "malformed"));
    verify(f.bindings, never()).bindIfCurrent(any(), any(), any(), any());
    when(f.bindings.bindIfCurrent("user", session, "86", "00123")).thenReturn(false);
    assertFalse(f.flow.bind("user", "south", session, "conflict"));
    verify(f.bindings).bindIfCurrent("user", session, "86", "00123");
    assertEquals(WxMaConfigHolder.get(), "default");
  }
}
