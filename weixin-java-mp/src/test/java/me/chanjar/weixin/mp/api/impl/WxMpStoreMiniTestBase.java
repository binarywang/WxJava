package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpStoreMiniProgramService;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.testng.annotations.BeforeMethod;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;

abstract class WxMpStoreMiniTestBase {
  private WxMpService mp;
  protected WxMpStoreMiniProgramService stores;

  @BeforeMethod
  public void init() {
    mp = mock(WxMpService.class);
    stores = new WxMpStoreMiniProgramServiceImpl(mp);
  }

  protected void get(String path, String query, String response) throws WxErrorException {
    when(mp.get(any(WxMpApiUrl.class), eq(query))).thenAnswer(call -> {
      WxMpApiUrl url = call.getArgument(0);
      assertEquals(url.getUrl(null), "https://api.weixin.qq.com/wxa/" + path);
      return response;
    });
  }

  protected void post(String path, String request, String response) throws WxErrorException {
    when(mp.post(any(WxMpApiUrl.class), anyString())).thenAnswer(call -> {
      WxMpApiUrl url = call.getArgument(0);
      assertEquals(url.getUrl(null), "https://api.weixin.qq.com/wxa/" + path);
      assertEquals(GsonParser.parse(call.<String>getArgument(1)), GsonParser.parse(request));
      return response;
    });
  }
}
