package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpUserService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.fail;

/**
 * 登录二次验证（tfa_succ）离线单元测试。
 */
public class WxCpUserTfaSuccTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cpService;
  private WxCpUserService userService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    userService = new WxCpUserServiceImpl(cpService);
  }

  @Test
  public void tfaSucc() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/user/tfa_succ"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("userid").getAsString(), "zhangsan");
      assertEquals(body.get("tfa_code").getAsString(), "tfa-code-123");
      return "{\"errcode\":0,\"errmsg\":\"ok\"}";
    });
    userService.tfaSucc("zhangsan", "tfa-code-123");
    verify(cpService).post(eq(HOST + "/cgi-bin/user/tfa_succ"), anyString());
  }

  @DataProvider
  public Object[][] invalidArgs() {
    return new Object[][] {
      {null, "code"},
      {"  ", "code"},
      {"zhangsan", null},
      {"zhangsan", ""}
    };
  }

  @Test(dataProvider = "invalidArgs", expectedExceptions = IllegalArgumentException.class)
  public void rejectsBlankArguments(String userId, String tfaCode) throws Exception {
    try {
      userService.tfaSucc(userId, tfaCode);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void propagatesApiErrorWithoutExposingTfaCode() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/user/tfa_succ"), anyString()))
      .thenThrow(new WxErrorException("invalid tfa_code"));
    try {
      userService.tfaSucc("zhangsan", "secret-tfa-code-xyz");
      fail("Expected WxErrorException");
    } catch (WxErrorException ex) {
      assertFalse(ex.getMessage().contains("secret-tfa-code-xyz"));
    }
  }
}
