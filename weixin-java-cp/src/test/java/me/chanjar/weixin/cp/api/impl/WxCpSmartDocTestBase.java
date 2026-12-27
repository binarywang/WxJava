package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpSmartDocService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

abstract class WxCpSmartDocTestBase {
  private static final String ROOT = "https://api.test/cgi-bin/wedoc/smartdoc/";
  private WxCpService cp;
  protected WxCpSmartDocService docs;

  @BeforeMethod
  public void init() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    docs = new WxCpSmartDocServiceImpl(cp);
  }

  protected void expect(String path, String body, String result) throws WxErrorException {
    when(cp.post(eq(ROOT + path), anyString())).thenAnswer(call -> {
      assertThat(GsonParser.parse(call.<String>getArgument(1))).isEqualTo(GsonParser.parse(body));
      return result;
    });
  }
}
