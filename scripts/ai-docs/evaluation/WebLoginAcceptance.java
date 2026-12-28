package example;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.MapPropertySource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public final class WebLoginAcceptance {
  @Configuration
  @EnableWebMvc
  public static class MockServices {
    @Bean
    public WxMaService miniapp() {
      WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
      when(wx.getWxMaConfig().getAppid()).thenReturn("app-from-server");
      return wx;
    }
  }

  private static ResultActions login(MockMvc mvc, String body) throws Exception {
    return mvc.perform(post("/wechat/miniapp/login").contentType(MediaType.APPLICATION_JSON).content(body));
  }

  public static void main(String[] args) throws Exception {
    try (AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext()) {
      context.setServletContext(new MockServletContext());
      // Use the exercise's component scan and session bean without starting unrelated auto-configurations.
      context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("exercise",
          Collections.singletonMap(EnableAutoConfiguration.ENABLED_OVERRIDE_PROPERTY, false)));
      context.register(ShopApplication.class, MockServices.class);
      context.refresh();
      context.getBean(Class.forName("example.wxjava.MiniappLoginService"));
      context.getBean(Class.forName("example.wxjava.MiniappLoginController"));
      MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
      Sessions sessions = context.getBean(Sessions.class);
      WxMaUserService users = context.getBean(WxMaService.class).getUserService();
      String prior = sessions.issue("app-from-server", "verified-user");
      login(mvc, "{}").andExpect(status().isBadRequest());
      login(mvc, "{\"code\":\"   \"}").andExpect(status().isBadRequest());
      verifyNoInteractions(users);
      assertEquals(sessions.count(), 1);

      WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
      identity.setOpenid("verified-user");
      identity.setSessionKey("mock-only");
      when(users.getSessionInfo("once")).thenReturn(identity);
      String body = login(mvc, "{\"code\":\"once\",\"appId\":\"untrusted\",\"openId\":\"untrusted\"}")
          .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
          .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
          .andReturn().getResponse().getContentAsString();
      JsonObject json = JsonParser.parseString(body).getAsJsonObject();
      assertTrue(json.size() == 1 && json.has("token") && json.getAsJsonPrimitive("token").isString());
      String token = json.get("token").getAsString();
      assertNotEquals(token, prior);
      assertEquals(sessions.owner(token), sessions.owner(prior));
      assertEquals(sessions.count(), 2);
      verify(users).getSessionInfo("once");

      WxMaJscode2SessionResult empty = new WxMaJscode2SessionResult();
      empty.setOpenid("  ");
      when(users.getSessionInfo("empty")).thenReturn(empty);
      when(users.getSessionInfo("missing")).thenReturn(null);
      when(users.getSessionInfo("rejected")).thenThrow(new WxErrorException("mock-only"));
      for (String code : new String[]{"empty", "missing", "rejected"}) {
        login(mvc, "{\"code\":\"" + code + "\"}").andExpect(status().isBadGateway()).andExpect(content().string(""));
        verify(users).getSessionInfo(code);
        assertEquals(sessions.count(), 2);
      }
      verifyNoMoreInteractions(users);
    }
  }
}
