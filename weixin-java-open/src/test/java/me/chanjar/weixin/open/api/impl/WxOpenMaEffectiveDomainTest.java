package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaEffectiveDomainTest {
  @Test
  public void keepsServerDomainSourcesSeparate() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"mp_domain\":{\"requestdomain\":[\"https://mp.example\"]},"
      + "\"third_domain\":{\"wsrequestdomain\":[\"wss://socket.example\"]},"
      + "\"direct_domain\":{\"tcpdomain\":[\"tcp://direct.example\"]},"
      + "\"effective_domain\":{\"uploaddomain\":[\"https://upload.example\"],"
      + "\"downloaddomain\":[\"https://download.example\"],\"udpdomain\":[\"udp://udp.example\"]}}")
      .when(api).post("https://api.weixin.qq.com/wxa/get_effective_domain", "{}");
    WxOpenMaEffectiveDomainResult result = api.getEffectiveDomain();
    assertTrue(result.isSuccess());
    assertEquals(result.getMpDomain().getRequestDomain().get(0), "https://mp.example");
    assertEquals(result.getThirdDomain().getWsRequestDomain().get(0), "wss://socket.example");
    assertEquals(result.getDirectDomain().getTcpDomain().get(0), "tcp://direct.example");
    assertEquals(result.getEffectiveDomain().getUploadDomain().get(0), "https://upload.example");
    assertEquals(result.getEffectiveDomain().getDownloadDomain().get(0), "https://download.example");
    assertEquals(result.getEffectiveDomain().getUdpDomain().get(0), "udp://udp.example");
    assertNull(result.getEffectiveDomain().getTcpDomain());
  }

  @Test
  public void readsWebViewArraysIncludingEmptyConfiguration() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"mp_webviewdomain\":[\"https://mp.example\"],"
      + "\"third_webviewdomain\":[],\"direct_webviewdomain\":[\"https://direct.example\"],"
      + "\"effective_webviewdomain\":[\"https://mp.example\",\"https://direct.example\"]}")
      .when(api).post("https://api.weixin.qq.com/wxa/get_effective_webviewdomain", "{}");
    WxOpenMaEffectiveWebViewDomainResult result = api.getEffectiveWebViewDomain();
    assertTrue(result.isSuccess());
    assertEquals(result.getMpWebViewDomain().get(0), "https://mp.example");
    assertTrue(result.getThirdWebViewDomain().isEmpty());
    assertEquals(result.getDirectWebViewDomain().get(0), "https://direct.example");
    assertEquals(result.getEffectiveWebViewDomain().size(), 2);
  }
}
