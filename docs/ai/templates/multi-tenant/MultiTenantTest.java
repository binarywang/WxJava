package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.assertEquals;

public class MultiTenantTest {
  @Test
  public void isolateTheSameOpenIdAcrossTenants() throws Exception {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    WxMaService ma = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    when(tenants.getWxMaService(anyString())).thenAnswer(call -> {
      WxMaConfigHolder.set(call.getArgument(0));
      return ma;
    });
    when(ma.getWxMaConfig().getAppid()).thenAnswer(call -> "app-" + WxMaConfigHolder.get());
    WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
    identity.setOpenid("same-openid");
    identity.setSessionKey("mock-only");
    when(ma.getUserService().getSessionInfo(anyString())).thenReturn(identity);
    MultiTenantService.Sessions sessions = mock(MultiTenantService.Sessions.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(
        new MultiTenantController(new MultiTenantService(tenants, sessions))).build();
    for (String tenant : new String[]{"north", "south"}) {
      String appId = "app-" + tenant;
      String openId = "same-openid";
      when(sessions.issue(tenant, appId, openId)).thenReturn("session-" + tenant);
      mvc.perform(post("/wechat/miniapp/login").requestAttr("verifiedTenant", tenant)
          .header("verifiedTenant", "untrusted").param("tenant", "untrusted")
          .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"once-" + tenant + "\"}"))
          .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
          .andExpect(content().string("{\"token\":\"session-" + tenant + "\"}"));
      verify(tenants).getWxMaService(tenant);
      verify(ma.getUserService()).getSessionInfo("once-" + tenant);
      verify(sessions).issue(tenant, appId, openId);
      assertEquals(WxMaConfigHolder.get(), "default");
    }
    verifyNoMoreInteractions(sessions);
  }

  @Test
  public void rejectUnverifiedOrUnknownTenantBeforeExchange() throws Exception {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    when(tenants.getWxMaService("unknown")).thenReturn(null);
    MultiTenantService.Sessions sessions = mock(MultiTenantService.Sessions.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(
        new MultiTenantController(new MultiTenantService(tenants, sessions))).build();
    mvc.perform(post("/wechat/miniapp/login").header("verifiedTenant", "north").param("tenant", "north")
        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"once\"}"))
        .andExpect(status().isForbidden());
    mvc.perform(post("/wechat/miniapp/login").requestAttr("verifiedTenant", "north")
        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\" \"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(tenants);
    WxMaConfigHolder.set("previous");
    mvc.perform(post("/wechat/miniapp/login").requestAttr("verifiedTenant", "unknown")
        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"once\"}"))
        .andExpect(status().isForbidden());
    verify(tenants).getWxMaService("unknown");
    assertEquals(WxMaConfigHolder.get(), "default");
    verifyNoInteractions(sessions);
  }

  @Test
  public void clearSelectionOnFailedExchange() throws Exception {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    WxMaService ma = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    when(tenants.getWxMaService("north")).thenAnswer(call -> {
      WxMaConfigHolder.set("north");
      return ma;
    });
    when(ma.getWxMaConfig().getAppid()).thenReturn("app-north");
    WxMaJscode2SessionResult empty = new WxMaJscode2SessionResult();
    empty.setOpenid(" ");
    when(ma.getUserService().getSessionInfo("empty")).thenReturn(empty);
    when(ma.getUserService().getSessionInfo("missing")).thenReturn(null);
    when(ma.getUserService().getSessionInfo("used")).thenThrow(new WxErrorException("offline"));
    MultiTenantService.Sessions sessions = mock(MultiTenantService.Sessions.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(
        new MultiTenantController(new MultiTenantService(tenants, sessions))).build();
    for (String code : new String[]{"empty", "missing", "used"}) {
      mvc.perform(post("/wechat/miniapp/login").requestAttr("verifiedTenant", "north")
          .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"" + code + "\"}"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
      assertEquals(WxMaConfigHolder.get(), "default");
    }
    verifyNoInteractions(sessions);
  }
}
