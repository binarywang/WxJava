package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.wxjava.MultiTenantPhoneService.Identity;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

/** One local user per tenant. Both applications intentionally return the same OpenID. */
public class MultiTenantLoginPhoneTest {
  private static final class Host implements MultiTenantService.Sessions, MultiTenantPhoneService.Bindings {
    final WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    final Map<String, Identity> sessions = new HashMap<>();
    final Map<String, String> bindings = new HashMap<>();
    final Map<String, String> saved = new HashMap<>();
    final MockMvc mvc;
    final WxMaService north;
    final WxMaService south;

    Host() throws Exception {
      north = register("north");
      south = register("south");
      mvc = MockMvcBuilders.standaloneSetup(
          new MultiTenantController(new MultiTenantService(tenants, this)),
          new MultiTenantPhoneController(new MultiTenantPhoneService(tenants, this))).build();
    }

    WxMaService register(String tenant) throws Exception {
      WxMaService ma = mock(WxMaService.class, RETURNS_DEEP_STUBS);
      when(tenants.getWxMaService(tenant)).thenAnswer(call -> {
        WxMaConfigHolder.set(tenant);
        return ma;
      });
      when(ma.getWxMaConfig().getAppid()).thenReturn("app-" + tenant);
      WxMaJscode2SessionResult login = new WxMaJscode2SessionResult();
      login.setOpenid("shared-id");
      when(ma.getUserService().getSessionInfo("login-" + tenant)).thenReturn(login);
      bindings.put(tenant, "shared-id");
      return ma;
    }

    @Override
    public String issue(String tenant, String appId, String openId) {
      String token = "local-" + sessions.size();
      sessions.put(token, new Identity("user-" + tenant, tenant, appId, openId));
      return token;
    }

    @Override
    public String openId(String user, String tenant, String appId) {
      return user.equals("user-" + tenant) && appId.equals("app-" + tenant) ? bindings.get(tenant) : null;
    }

    @Override
    public boolean bindIfCurrent(Identity identity, String country, String number) {
      assertEquals(WxMaConfigHolder.get(), "default");
      if (!identity.openId.equals(openId(identity.user, identity.tenant, identity.appId))) {
        return false;
      }
      return saved.putIfAbsent(identity.user, country + "-" + number) == null;
    }

    String login(String tenant) throws Exception {
      String json = mvc.perform(post("/wechat/miniapp/login").requestAttr("verifiedTenant", tenant)
          .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"login-" + tenant + "\"}"))
          .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
      assertEquals(WxMaConfigHolder.get(), "default");
      return new Gson().fromJson(json, JsonObject.class).get("token").getAsString();
    }

    void submit(String tenant, String token, int expected) throws Exception {
      mvc.perform(post("/wechat/miniapp/phone").requestAttr("verifiedTenant", tenant)
          .requestAttr("verifiedIdentity", sessions.get(token)).contentType(MediaType.APPLICATION_JSON)
          .content("{\"phoneCode\":\"ticket-" + tenant + "\",\"tenant\":\"north\",\"openId\":\"fake\"}"))
          .andExpect(status().is(expected)).andExpect(content().string(""));
      assertEquals(WxMaConfigHolder.get(), "default");
    }
  }

  private static WxMaPhoneNumberInfo phone() {
    WxMaPhoneNumberInfo result = new WxMaPhoneNumberInfo();
    result.setCountryCode("86");
    result.setPurePhoneNumber("00000000000");
    return result;
  }

  @Test
  public void rejectCrossTenantThenBindOnlySouth() throws Exception {
    Host host = new Host();
    String north = host.login("north");
    String south = host.login("south");
    host.submit("south", north, 403);
    verify(host.north.getUserService(), never()).getPhoneNumber(any(), any());
    verify(host.south.getUserService(), never()).getPhoneNumber(any(), any());
    assertTrue(host.saved.isEmpty());
    when(host.south.getUserService().getPhoneNumber("ticket-south", "shared-id")).thenReturn(phone());
    host.submit("south", south, 204);
    verify(host.south.getUserService()).getPhoneNumber("ticket-south", "shared-id");
    assertEquals(host.saved.size(), 1);
    assertEquals(host.saved.get("user-south"), "86-00000000000");
  }

  @Test
  public void rejectRemappedApplicationBeforeExchange() throws Exception {
    Host host = new Host();
    String token = host.login("north");
    when(host.north.getWxMaConfig().getAppid()).thenReturn("another-app");
    host.submit("north", token, 409);
    verify(host.north.getUserService(), never()).getPhoneNumber(any(), any());
    assertTrue(host.saved.isEmpty());
  }

  @Test
  public void rejectRebindingDuringExchange() throws Exception {
    Host host = new Host();
    String token = host.login("north");
    when(host.north.getUserService().getPhoneNumber("ticket-north", "shared-id")).thenAnswer(call -> {
      host.bindings.put("north", "replacement");
      return phone();
    });
    host.submit("north", token, 409);
    assertEquals(host.bindings.get("north"), "replacement");
    assertTrue(host.saved.isEmpty());
  }

  @Test
  public void clearSelectionAfterFailureBeforeNextTenant() throws Exception {
    Host host = new Host();
    when(host.north.getUserService().getPhoneNumber("ticket-north", "shared-id"))
        .thenThrow(new WxErrorException("expired"));
    host.submit("north", host.login("north"), 502);
    assertTrue(host.saved.isEmpty());
    when(host.south.getUserService().getPhoneNumber("ticket-south", "shared-id")).thenReturn(phone());
    host.submit("south", host.login("south"), 204);
    assertEquals(host.saved.get("user-south"), "86-00000000000");
  }
}
