package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

/** Simulate the host's authentication and account store for one local user. */
public class MiniappLoginPhoneTest {
  private static final class Host implements MiniappLoginService.Sessions, MiniappPhoneService.Phones {
    final WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    final WxMaUserService users = wx.getUserService();
    final Map<String, Principal> sessions = new HashMap<>();
    final MockMvc mvc;
    String app;
    String identity;
    String saved;

    Host() throws Exception {
      when(wx.getWxMaConfig().getAppid()).thenReturn("app");
      WxMaJscode2SessionResult result = new WxMaJscode2SessionResult();
      result.setOpenid("bound");
      when(users.getSessionInfo("login-code")).thenReturn(result);
      WxMaPhoneNumberInfo phone = new WxMaPhoneNumberInfo();
      phone.setCountryCode("86");
      phone.setPurePhoneNumber("00000000000");
      when(users.getPhoneNumber("phone-code", "bound")).thenReturn(phone);
      mvc = MockMvcBuilders.standaloneSetup(
          new MiniappLoginController(new MiniappLoginService(wx, this)),
          new MiniappPhoneController(new MiniappPhoneService(wx, this))).build();
    }

    @Override
    public String issue(String appId, String openId) {
      app = appId;
      identity = openId;
      sessions.put("local-token", () -> "local-user");
      return "local-token";
    }

    @Override
    public String openId(String user, String appId) {
      return "local-user".equals(user) && appId.equals(app) ? identity : null;
    }

    @Override
    public boolean bind(String user, String appId, String openId, String country, String number) {
      if (!openId.equals(openId(user, appId)) || saved != null) {
        return false;
      }
      saved = country + "-" + number;
      return true;
    }

    String login() throws Exception {
      String json = mvc.perform(post("/wechat/miniapp/login").contentType(MediaType.APPLICATION_JSON)
          .content("{\"code\":\"login-code\"}")).andExpect(status().isOk())
          .andReturn().getResponse().getContentAsString();
      return new Gson().fromJson(json, JsonObject.class).get("token").getAsString();
    }

    void submit(String token, int expected) throws Exception {
      MockHttpServletRequestBuilder request = post("/wechat/miniapp/phone");
      Principal user = sessions.get(token);
      if (user != null) {
        request.principal(user);
      }
      mvc.perform(request
          .contentType(MediaType.APPLICATION_JSON)
          .content("{\"phoneCode\":\"phone-code\",\"openId\":\"forged\",\"user\":\"other\"}"))
          .andExpect(status().is(expected)).andExpect(content().string(""));
    }
  }

  @Test
  public void bindUsingIssuedSessionAndSeparateCodes() throws Exception {
    Host host = new Host();
    host.submit(host.login(), 204);
    verify(host.users).getSessionInfo("login-code");
    verify(host.users).getPhoneNumber("phone-code", "bound");
    verifyNoMoreInteractions(host.users);
    assertEquals(host.saved, "86-00000000000");
  }

  @Test
  public void rejectExpiredSessionBeforeExchange() throws Exception {
    Host host = new Host();
    String token = host.login();
    host.sessions.remove(token);
    host.submit(token, 401);
    verify(host.users).getSessionInfo("login-code");
    verifyNoMoreInteractions(host.users);
    assertNull(host.saved);
  }

  @Test
  public void rejectDifferentApplicationBeforeExchange() throws Exception {
    Host host = new Host();
    String token = host.login();
    when(host.wx.getWxMaConfig().getAppid()).thenReturn("other-app");
    host.submit(token, 409);
    verify(host.users).getSessionInfo("login-code");
    verifyNoMoreInteractions(host.users);
    assertNull(host.saved);
  }

  @Test
  public void keepSessionAndBindingWhenCodeExpires() throws Exception {
    Host host = new Host();
    String token = host.login();
    when(host.users.getPhoneNumber("phone-code", "bound")).thenThrow(new WxErrorException("expired"));
    host.submit(token, 400);
    verify(host.users).getPhoneNumber("phone-code", "bound");
    assertNotNull(host.sessions.get(token));
    assertEquals(host.identity, "bound");
    assertNull(host.saved);
  }
}
