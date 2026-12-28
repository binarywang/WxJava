package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaUserServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.User.GET_PHONE_NUMBER_URL;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.assertEquals;

public class MultiTenantPhoneTest {
  private static final String URL = "/wechat/miniapp/phone";

  private static final MultiTenantPhoneService.Identity IDENTITY =
      new MultiTenantPhoneService.Identity("user", "south", "app-south", "bound");

  private static MockMvc endpoint(WxMaMultiServices tenants, WxMaService ma,
                                  MultiTenantPhoneService.Bindings bindings) {
    when(tenants.getWxMaService("south")).thenAnswer(call -> {
      WxMaConfigHolder.set("south");
      return ma;
    });
    when(ma.getWxMaConfig().getAppid()).thenReturn("app-south");
    when(bindings.openId("user", "south", "app-south")).thenReturn("bound");
    return MockMvcBuilders.standaloneSetup(
        new MultiTenantPhoneController(new MultiTenantPhoneService(tenants, bindings))).build();
  }

  private static MockHttpServletRequestBuilder request(String code) {
    return post(URL).requestAttr("verifiedTenant", "south").requestAttr("verifiedIdentity", IDENTITY)
        .contentType(MediaType.APPLICATION_JSON).content("{\"phoneCode\":\"" + code + "\"}");
  }

  @Test
  public void useSelectedAccountAndReturnNoPhone() throws Exception {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    WxMaService ma = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    MultiTenantPhoneService.Bindings bindings = mock(MultiTenantPhoneService.Bindings.class);
    MockMvc mvc = endpoint(tenants, ma, bindings);
    WxMaService transport = mock(WxMaService.class);
    doReturn(spy(new WxMaUserServiceImpl(transport))).when(ma).getUserService();
    when(transport.post(eq(GET_PHONE_NUMBER_URL), anyString())).thenAnswer(call -> {
      assertEquals(WxMaConfigHolder.get(), "south");
      JsonObject body = new Gson().fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("code"), new JsonPrimitive("grant"));
      assertEquals(body.get("openid"), new JsonPrimitive(IDENTITY.openId));
      return "{\"phone_info\":{\"countryCode\":\"86\",\"purePhoneNumber\":\"00123\"}}";
    });
    when(bindings.bindIfCurrent(IDENTITY, "86", "00123")).thenReturn(true);
    mvc.perform(request("grant").header("verifiedTenant", "north").param("openId", "other"))
        .andExpect(status().isNoContent()).andExpect(content().string(""));
    verify(tenants).getWxMaService("south");
    verify(ma.getUserService()).getPhoneNumber("grant", IDENTITY.openId);
    verify(transport).post(eq(GET_PHONE_NUMBER_URL), anyString());
    verifyNoMoreInteractions(transport);
    verify(bindings).bindIfCurrent(IDENTITY, "86", "00123");
    assertEquals(WxMaConfigHolder.get(), "default");
  }

  @Test
  public void rejectUntrustedIdentityBeforeExchange() throws Exception {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    WxMaService ma = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    MultiTenantPhoneService.Bindings bindings = mock(MultiTenantPhoneService.Bindings.class);
    MockMvc mvc = endpoint(tenants, ma, bindings);
    mvc.perform(post(URL).header("verifiedIdentity", "other").requestAttr("verifiedTenant", "south")
        .contentType(MediaType.APPLICATION_JSON).content("{\"phoneCode\":\"unused\"}"))
        .andExpect(status().isUnauthorized());
    mvc.perform(request("unused").requestAttr("verifiedTenant", "north"))
        .andExpect(status().isForbidden());
    mvc.perform(request(" ")).andExpect(status().isBadRequest());
    verifyNoInteractions(bindings, tenants);
    when(bindings.openId("user", "south", "app-south")).thenReturn("changed");
    mvc.perform(request("stale")).andExpect(status().isConflict());
    verifyNoInteractions(tenants);
    verify(ma, never()).getUserService();
  }

  @Test
  public void rejectChangedAppAndCleanUpOnFailure() throws Exception {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    WxMaService ma = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    MultiTenantPhoneService.Bindings bindings = mock(MultiTenantPhoneService.Bindings.class);
    MockMvc mvc = endpoint(tenants, ma, bindings);
    when(ma.getWxMaConfig().getAppid()).thenReturn("new-app", "app-south");
    mvc.perform(request("stale")).andExpect(status().isConflict());
    verify(ma, never()).getUserService();
    assertEquals(WxMaConfigHolder.get(), "default");
    when(ma.getUserService().getPhoneNumber("expired", "bound")).thenThrow(new WxErrorException("offline"));
    mvc.perform(request("expired")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    assertEquals(WxMaConfigHolder.get(), "default");
    WxMaPhoneNumberInfo phone = new WxMaPhoneNumberInfo();
    phone.setCountryCode("86");
    phone.setPurePhoneNumber("0 123");
    when(ma.getUserService().getPhoneNumber("malformed", "bound")).thenReturn(phone);
    mvc.perform(request("malformed")).andExpect(status().isConflict());
    verify(bindings, never()).bindIfCurrent(any(), any(), any());
    phone.setPurePhoneNumber("00123");
    when(ma.getUserService().getPhoneNumber("taken", "bound")).thenReturn(phone);
    when(bindings.bindIfCurrent(IDENTITY, "86", "00123")).thenReturn(false);
    mvc.perform(request("taken")).andExpect(status().isConflict());
    verify(bindings).bindIfCurrent(IDENTITY, "86", "00123");
    assertEquals(WxMaConfigHolder.get(), "default");
  }
}
