package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.WxCpOaSchedule;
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

/**
 * 重复日程更新与删除操作模式单元测试.
 */
public class WxCpOaRepeatScheduleTest {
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
  public void testUpdateAndDeleteRepeatSchedule() throws Exception {
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/update"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/oa/schedule/del"));
    when(cp.post(eq("https://api.test/cgi-bin/oa/schedule/update"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"schedule_id\":\"SCH_SPLIT_NEW\"}");

    WxCpOaSchedule schedule = new WxCpOaSchedule()
      .setScheduleId("SCH_1")
      .setSummary("体育课")
      .setStartTime(1663142400L)
      .setEndTime(1663146000L);

    String newId = service.update(schedule, 1, 1663135200L);
    assertEquals(newId, "SCH_SPLIT_NEW");

    ArgumentCaptor<String> updateCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/oa/schedule/update"), updateCaptor.capture());
    JsonObject reqJson = GsonParser.parse(updateCaptor.getValue());
    assertEquals(reqJson.get("op_mode").getAsInt(), 1);
    assertEquals(reqJson.get("op_start_time").getAsLong(), 1663135200L);
    assertEquals(reqJson.getAsJsonObject("schedule").get("schedule_id").getAsString(), "SCH_1");

    when(cp.post(eq("https://api.test/cgi-bin/oa/schedule/del"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    service.delete("SCH_1", 2, 1663135200L);

    ArgumentCaptor<String> delCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/oa/schedule/del"), delCaptor.capture());
    JsonObject delJson = GsonParser.parse(delCaptor.getValue());
    assertEquals(delJson.get("schedule_id").getAsString(), "SCH_1");
    assertEquals(delJson.get("op_mode").getAsInt(), 2);
    assertEquals(delJson.get("op_start_time").getAsLong(), 1663135200L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidOpMode() throws WxErrorException {
    service.update(new WxCpOaSchedule().setScheduleId("SCH_1"), 3, null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectMissingOpStartTimeForSingleSplit() throws WxErrorException {
    service.delete("SCH_1", 1, null);
  }

  @Test
  public void testSanitizeExceptionOnUpdate() throws WxErrorException {
    when(cp.post(eq("https://api.test/cgi-bin/oa/schedule/update"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(90482).errorMsg("SECRET_SCHEDULE_DETAIL").build()));
    try {
      service.update(new WxCpOaSchedule().setScheduleId("SCH_1"), 1, 1663135200L);
      fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 90482);
      assertFalse(e.getMessage().contains("SECRET_SCHEDULE_DETAIL"));
    }
  }
}
