package me.chanjar.weixin.cp.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.cp.api.WxCpMeetingService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;

import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;

public abstract class WxCpMeetingTestBase {
  protected static final Gson GSON = new Gson();
  protected WxCpMeetingService service;
  protected WxCpService cp;
  protected JsonObject body;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test/custom" + call.getArgument(0));
    service = new WxCpMeetingServiceImpl(cp);
    body = null;
  }

  protected void expect(String path, String result) throws Exception {
    doAnswer(call -> {
      assertEquals(call.getArgument(0, String.class), "https://api.test/custom" + path);
      body = GSON.fromJson(call.getArgument(1, String.class), JsonObject.class);
      return result;
    }).when(cp).post(anyString(), anyString());
  }

  protected void assertBody(String expected) {
    assertEquals(body, GSON.fromJson(expected, JsonObject.class));
  }
}
