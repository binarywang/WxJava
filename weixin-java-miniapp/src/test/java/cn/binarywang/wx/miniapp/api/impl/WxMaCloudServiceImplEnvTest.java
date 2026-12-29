package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaCloudServiceImplEnvTest {

  @Test
  public void invokeCloudFunctionUsesExplicitEnv() throws WxErrorException {
    WxMaService service = configuredService();

    String result = new WxMaCloudServiceImpl(service).invokeCloudFunction("staging", "login", "{}");

    verify(service).post("https://api.weixin.qq.com/tcb/invokecloudfunction?env=staging&name=login", "{}");
    assertEquals(result, "ok");
  }

  @Test
  public void invokeCloudFunctionUsesConfiguredEnv() throws WxErrorException {
    WxMaService service = configuredService();

    String result = new WxMaCloudServiceImpl(service).invokeCloudFunction("login", "{}");

    verify(service).post("https://api.weixin.qq.com/tcb/invokecloudfunction?env=prod&name=login", "{}");
    assertEquals(result, "ok");
  }

  private WxMaService configuredService() throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    WxMaConfig config = mock(WxMaConfig.class);
    when(service.getWxMaConfig()).thenReturn(config);
    when(config.getCloudEnv()).thenReturn("prod");
    when(service.post(anyString(), anyString())).thenReturn("{\"resp_data\":\"ok\"}");
    return service;
  }
}
