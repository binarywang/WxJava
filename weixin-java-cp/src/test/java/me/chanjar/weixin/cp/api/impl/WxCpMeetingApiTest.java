package me.chanjar.weixin.cp.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.cp.api.WxCpMeetingService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCustomerLinks;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpMeetingApiTest {
  private static final Gson GSON = new Gson();
  private WxCpMeetingService service;
  private WxCpService cp;
  private JsonObject body;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test/custom" + call.getArgument(0));
    service = new WxCpMeetingServiceImpl(cp);
    body = null;
  }

  private void expect(String path, String result) throws Exception {
    when(cp.post(anyString(), anyString())).thenAnswer(call -> {
      assertEquals(call.getArgument(0, String.class), "https://api.test/custom" + path);
      body = GSON.fromJson(call.getArgument(1, String.class), JsonObject.class);
      return result;
    });
  }

  @Test
  public void exposesMeetingService() {
    assertNotNull(new WxCpServiceImpl().getMeetingService());
  }

  @Test
  public void readsCustomerMeetingLinks() throws Exception {
    expect("/cgi-bin/meeting/get_customer_short_url", "{\"errcode\":0,\"meeting_short_url_customer_data_list\":["
      + "{\"customer_data\":\"0003\",\"meeting_short_url\":\"https://example.test/join\"}]}");
    WxCpMeetingCustomerLinks result = service.getCustomerShortUrls("001");
    assertEquals(body.toString(), "{\"meetingid\":\"001\"}");
    WxCpMeetingCustomerLinks.Link link = result.getMeetingShortUrlCustomerDataList().get(0);
    assertEquals(link.getCustomerData(), "0003");
    assertEquals(link.getMeetingShortUrl(), "https://example.test/join");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresMeetingId() throws Exception {
    service.getCustomerShortUrls(" ");
  }
}
