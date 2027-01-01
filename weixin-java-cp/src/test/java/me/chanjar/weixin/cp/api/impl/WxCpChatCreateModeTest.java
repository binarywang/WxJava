package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpChatCreateModeTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void readsAutomaticAndManualModes() throws Exception {
    when(cp.get("https://api.test/cgi-bin/school/get_chat_create_mode", null))
      .thenReturn("{\"errcode\":0,\"create_mode\":0}", "{\"errcode\":0,\"create_mode\":1}");
    WxCpSchoolUserServiceImpl school = new WxCpSchoolUserServiceImpl(cp);
    assertEquals(school.getChatCreateMode().intValue(), 0);
    assertEquals(school.getChatCreateMode().intValue(), 1);
  }

  @Test
  public void sendsNumericModeAndSanitizesWechatErrors() throws Exception {
    String url = "https://api.test/cgi-bin/school/set_chat_create_mode";
    when(cp.post(url, "{\"create_mode\":1}")).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxErrorException failure = new WxErrorException("permission denied");
    when(cp.post(url, "{\"create_mode\":0}")).thenThrow(failure);
    WxCpSchoolUserServiceImpl school = new WxCpSchoolUserServiceImpl(cp);
    assertTrue(school.setChatCreateMode(1).success());
    try {
      school.setChatCreateMode(0);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), failure.getError().getErrorCode());
      assertEquals(e.getError().getErrorMsg(), "Sensitive request failed");
      assertNull(e.getCause());
    }
  }
}
