package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaDomainInfoResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxMaDomainInfoTest {

  @Test
  public void listsAllDomainsWithoutSendingAnAction() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/getwxadevinfo";
    when(service.post(url, "{}")).thenReturn("{\"errcode\":0,\"requestdomain\":[\"https://api.example.org\"],"
      + "\"wsrequestdomain\":[\"wss://ws.example.org\"],\"uploaddomain\":[],\"downloaddomain\":[],"
      + "\"udpdomain\":[\"udp://udp.example.org\"],\"bizdomain\":[\"https://biz.example.org\"]}");
    WxMaDomainInfoResult result = new WxMaSettingServiceImpl(service).getDomainInfo(null);
    assertEquals(result.getRequestDomain().get(0), "https://api.example.org");
    assertEquals(result.getWsRequestDomain().get(0), "wss://ws.example.org");
    assertTrue(result.getUploadDomain().isEmpty());
    assertTrue(result.getDownloadDomain().isEmpty());
    assertEquals(result.getUdpDomain().get(0), "udp://udp.example.org");
    assertEquals(result.getBizDomain().get(0), "https://biz.example.org");
  }

  @Test
  public void filtersBusinessAndServerDomains() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/getwxadevinfo";
    when(service.post(url, "{\"action\":\"getbizdomain\"}")).thenReturn("{\"errcode\":0,\"bizdomain\":[]}");
    when(service.post(url, "{\"action\":\"getserverdomain\"}")).thenReturn("{\"errcode\":0,\"requestdomain\":[]}");
    WxMaSettingServiceImpl settings = new WxMaSettingServiceImpl(service);
    assertTrue(settings.getDomainInfo("getbizdomain").getBizDomain().isEmpty());
    assertTrue(settings.getDomainInfo("getserverdomain").getRequestDomain().isEmpty());
  }
}
