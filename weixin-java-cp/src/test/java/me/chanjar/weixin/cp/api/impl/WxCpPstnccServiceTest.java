package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.pstncc.WxCpPstnccCallResult;
import me.chanjar.weixin.cp.bean.pstncc.WxCpPstnccStatesResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpPstnccServiceTest {
  private WxCpService cp;
  private WxCpPstnccServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpPstnccServiceImpl(cp);
  }

  @Test
  public void shouldCallVoiceNotification() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/pstncc/call"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"states\":[{\"code\":0,\"callid\":\"call_1\",\"userid\":\"james\"},"
        + "{\"code\":0,\"callid\":\"call_2\",\"userid\":\"paul\"}]}");

    WxCpPstnccCallResult result = service.call(Arrays.asList("james", "paul"));
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/pstncc/call"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.getAsJsonArray("callee_userid").size(), 2);
    assertEquals(sent.getAsJsonArray("callee_userid").get(0).getAsString(), "james");
    assertTrue(result.success());
    assertEquals(result.getStates().size(), 2);
    assertEquals(result.getStates().get(0).getCallId(), "call_1");
    assertEquals(result.getStates().get(1).getUserId(), "paul");
  }

  @Test
  public void shouldGetCallStates() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/pstncc/getstates"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"istalked\":1,\"calltime\":1557306531,\"talktime\":2,\"reason\":0}");

    WxCpPstnccStatesResult result = service.getStates("james", "call_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/pstncc/getstates"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("callee_userid").getAsString(), "james");
    assertEquals(sent.get("callid").getAsString(), "call_1");
    assertTrue(result.success());
    assertEquals(result.getIsTalked(), Integer.valueOf(1));
    assertEquals(result.getCallTime(), Long.valueOf(1557306531L));
    assertEquals(result.getTalkTime(), Integer.valueOf(2));
    assertEquals(result.getReason(), Integer.valueOf(0));
  }

  @Test
  public void shouldRejectInvalidParamsAndSanitizeError() throws Exception {
    try {
      service.call(Collections.emptyList());
      fail("Expected empty list failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("calleeUserIds"));
    }
    try {
      service.getStates("james", " ");
      fail("Expected blank callId failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("callId"));
    }

    when(cp.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(301049, "fail access_token=SECRET_PSTNCC")));
    try {
      service.call(Collections.singletonList("james"));
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_PSTNCC"));
    }
  }
}
