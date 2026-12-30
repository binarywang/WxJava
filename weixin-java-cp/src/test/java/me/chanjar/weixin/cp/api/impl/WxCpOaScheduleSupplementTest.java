package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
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

public class WxCpOaScheduleSupplementTest {
  private WxCpService cp;
  private WxCpOaOaScheduleServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpOaOaScheduleServiceImpl(cp);
  }

  @Test
  public void shouldAddAndDeleteScheduleAttendees() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/oa/schedule/add_attendees"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(cp.post(eq("https://api.test/cgi-bin/oa/schedule/del_attendees"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpBaseResp addResp = service.addAttendees("SCH_1", Arrays.asList("u1", "u2"));
    assertTrue(addResp.success());

    ArgumentCaptor<String> addCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/oa/schedule/add_attendees"), addCaptor.capture());
    JsonObject addBody = GsonParser.parse(addCaptor.getValue());
    assertEquals(addBody.get("schedule_id").getAsString(), "SCH_1");
    JsonArray addArr = addBody.getAsJsonArray("attendees");
    assertEquals(addArr.size(), 2);
    assertEquals(addArr.get(0).getAsJsonObject().get("userid").getAsString(), "u1");
    assertEquals(addArr.get(1).getAsJsonObject().get("userid").getAsString(), "u2");

    WxCpBaseResp delResp = service.delAttendees("SCH_1", Collections.singletonList("u2"));
    assertTrue(delResp.success());

    ArgumentCaptor<String> delCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/oa/schedule/del_attendees"), delCaptor.capture());
    JsonObject delBody = GsonParser.parse(delCaptor.getValue());
    assertEquals(delBody.get("schedule_id").getAsString(), "SCH_1");
    assertEquals(delBody.getAsJsonArray("attendees").get(0).getAsJsonObject().get("userid").getAsString(), "u2");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankScheduleId() throws Exception {
    service.addAttendees(" ", Collections.singletonList("u1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankAttendeeUserId() throws Exception {
    service.delAttendees("SCH_1", Collections.singletonList(" "));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectEmptyAttendees() throws Exception {
    service.addAttendees("SCH_1", Collections.emptyList());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectNullAttendees() throws Exception {
    service.delAttendees("SCH_1", null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectTooManyAttendees() throws Exception {
    service.addAttendees("SCH_1", Collections.nCopies(1001, "u1"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectTooLongUserId() throws Exception {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 65; i++) {
      sb.append('a');
    }
    service.addAttendees("SCH_1", Collections.singletonList(sb.toString()));
  }

  @Test
  public void shouldSanitizeScheduleException() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/oa/schedule/add_attendees"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("secret-attendee").build()));
    try {
      service.addAttendees("SCH_1", Collections.singletonList("u1"));
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-attendee"));
    }
  }
}
