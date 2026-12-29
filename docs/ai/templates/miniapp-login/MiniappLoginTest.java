package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MiniappLoginTest {
  @Test
  public void onlyReturnApplicationSession() throws Exception {
    String appId = "app";
    String openId = "openid";
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    when(wx.getWxMaConfig().getAppid()).thenReturn(appId);
    WxMaJscode2SessionResult identity = new WxMaJscode2SessionResult();
    identity.setOpenid(openId);
    identity.setSessionKey("mock-only");
    when(wx.getUserService().getSessionInfo("once")).thenReturn(identity);
    MiniappLoginService.Sessions sessions = mock(MiniappLoginService.Sessions.class);
    when(sessions.issue(appId, openId)).thenReturn("business-token");
    MockMvc mvc = MockMvcBuilders.standaloneSetup(
        new MiniappLoginController(new MiniappLoginService(wx, sessions))).build();
    mvc.perform(post("/wechat/miniapp/login").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"once\"}"))
        .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(content().string("{\"token\":\"business-token\"}"));
    verify(wx.getUserService()).getSessionInfo("once");
    verify(sessions).issue(appId, openId);

    WxMaService other = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    when(other.getWxMaConfig().getAppid()).thenReturn("other-app");
    when(other.getUserService().getSessionInfo("other-code")).thenReturn(identity);
    when(sessions.issue("other-app", openId)).thenReturn("other-token");
    MockMvc second = MockMvcBuilders.standaloneSetup(
        new MiniappLoginController(new MiniappLoginService(other, sessions))).build();
    second.perform(post("/wechat/miniapp/login").contentType(MediaType.APPLICATION_JSON)
        .content("{\"code\":\"other-code\"}")).andExpect(status().isOk())
        .andExpect(content().string("{\"token\":\"other-token\"}"));
    verify(sessions).issue("other-app", openId);
  }

  @Test
  public void rejectWithoutIssuing() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    when(wx.getUserService().getSessionInfo("empty")).thenReturn(new WxMaJscode2SessionResult());
    when(wx.getUserService().getSessionInfo("used")).thenThrow(new WxErrorException("mock-only"));
    MiniappLoginService.Sessions sessions = mock(MiniappLoginService.Sessions.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(
        new MiniappLoginController(new MiniappLoginService(wx, sessions))).build();
    mvc.perform(post("/wechat/miniapp/login").accept(MediaType.APPLICATION_XML)
        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"once\"}"))
        .andExpect(status().isNotAcceptable());
    mvc.perform(post("/wechat/miniapp/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest());
    for (String code : new String[]{"empty", "used"}) {
      mvc.perform(post("/wechat/miniapp/login").contentType(MediaType.APPLICATION_JSON)
          .content("{\"code\":\"" + code + "\"}"))
          .andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verifyNoInteractions(sessions);
  }
}
