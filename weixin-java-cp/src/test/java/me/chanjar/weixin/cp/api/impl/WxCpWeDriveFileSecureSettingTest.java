package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpWeDriveFileSecureSettingTest {
  private final String url = "https://api.test/custom/cgi-bin/wedrive/file_secure_setting";
  private WxCpService cp;
  private WxCpOaWeDriveServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl("/cgi-bin/wedrive/file_secure_setting")).thenReturn(url);
    service = new WxCpOaWeDriveServiceImpl(cp);
  }

  @Test
  public void preservesFalseAndOmitsUnchangedOptions() throws Exception {
    when(cp.post(eq(url), anyString())).thenReturn("{\"errcode\":0}");
    WxCpBaseResp result = service.fileSecureSetting("f", null, null, false, null);
    assertEquals(result.getErrcode().longValue(), 0L);
    verify(cp).post(url, "{\"fileid\":\"f\",\"watermark\":{\"show_visitor_name\":false}}");
    service.fileSecureSetting("f", "内部", 2, true, false);
    verify(cp).post(url,
      "{\"fileid\":\"f\",\"watermark\":{\"text\":\"内部\",\"margin_type\":2,"
      + "\"show_visitor_name\":true,\"show_text\":false}}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidDensity() throws Exception {
    service.fileSecureSetting("f", null, 3, null, null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsEmptyUpdate() throws Exception {
    service.fileSecureSetting("f", null, null, null, null);
  }
}
