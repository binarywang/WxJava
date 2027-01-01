package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinOptionRequest;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * 打卡规则管理接口（98041）离线单元测试。
 */
public class WxCpOaCheckinOptionTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cpService;
  private WxCpOaService oaService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    oaService = new WxCpOaServiceImpl(cpService);
  }

  private WxCpCheckinOptionRequest sampleRequest() {
    WxCpCheckinOptionRequest.CheckinTime time = new WxCpCheckinOptionRequest.CheckinTime()
      .setTimeId(1)
      .setWorkSec(36000)
      .setOffWorkSec(43200)
      .setRemindWorkSec(35400)
      .setRemindOffWorkSec(43200)
      .setEarliestWorkSec(35040)
      .setLatestWorkSec(37020)
      .setEarliestOffWorkSec(43140)
      .setLatestOffWorkSec(43800)
      .setAllowRest(true)
      .setRestTimes(Collections.singletonList(new WxCpCheckinOptionRequest.RestTime()
        .setRestBeginTime(43200).setRestEndTime(46800)));
    WxCpCheckinOptionRequest.CheckinDate date = new WxCpCheckinOptionRequest.CheckinDate()
      .setWorkdays(Arrays.asList(1, 2, 3, 4, 5))
      .setCheckinTime(Collections.singletonList(time))
      .setFlexOnDutyTime(0)
      .setFlexOffDutyTime(0);
    WxCpCheckinOptionRequest.CheckinGroup group = new WxCpCheckinOptionRequest.CheckinGroup()
      .setGroupType(1)
      .setGroupName("打卡规则1")
      .setCheckinDate(Collections.singletonList(date))
      .setSyncHolidays(true)
      .setNeedPhoto(true)
      .setNoteCanUseLocalPic(false)
      .setWifiMacInfos(Collections.singletonList(new WxCpCheckinOptionRequest.WifiMacInfo()
        .setWifiName("Tencent-WiFi-1").setWifiMac("c0:7b:bc:37:f8:d3")))
      .setAllowCheckinOffWorkday(true)
      .setAllowApplyOffWorkday(true)
      .setLocInfos(Collections.singletonList(new WxCpCheckinOptionRequest.LocInfo()
        .setLat(30547030L).setLng(104062890L).setLocTitle("腾讯成都大厦")
        .setLocDetail("四川省成都市武侯区高新南区天府三街").setDistance(300)))
      .setRange(new WxCpCheckinOptionRequest.Range()
        .setPartyId(Collections.<Long>emptyList())
        .setUserId(Collections.singletonList("xiaoxioa"))
        .setTagId(Collections.<Long>emptyList()))
      .setWhiteUsers(Collections.singletonList("xiaoxioa"))
      .setType(0)
      .setReporterInfo(new WxCpCheckinOptionRequest.ReporterInfo()
        .setReporters(Collections.singletonList(new WxCpCheckinOptionRequest.Reporter().setUserId("xiaoxioa"))))
      .setOtInfoV2(new WxCpCheckinOptionRequest.OtInfoV2()
        .setWorkdayConf(new WxCpCheckinOptionRequest.OtDayConf().setAllowOt(true).setType(0)))
      .setAllowApplyBkCnt(-1)
      .setOptionOutRange(0)
      .setUseFaceDetect(true)
      .setAllowApplyBkDayLimit(-1)
      .setOpenFaceLiveDetect(true)
      .setBukaLimitNextMonth(-1)
      .setSyncOutCheckin(true)
      .setBukaRemind(new WxCpCheckinOptionRequest.BukaRemind()
        .setOpenRemind(true).setBukaRemindDay(28).setBukaRemindMonth(0))
      .setBukaRestriction(0)
      .setCheckinMethodType(0);
    return new WxCpCheckinOptionRequest().setEffectiveNow(true).setGroup(group);
  }

  @Test
  public void addCheckinOption() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/checkin/add_checkin_option"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertTrue(body.get("effective_now").getAsBoolean());
      JsonObject group = body.getAsJsonObject("group");
      assertEquals(group.get("grouptype").getAsInt(), 1);
      assertEquals(group.get("groupname").getAsString(), "打卡规则1");
      assertTrue(group.get("open_face_live_detect").getAsBoolean());
      assertEquals(group.getAsJsonObject("buka_remind").get("buka_remind_day").getAsInt(), 28);
      assertEquals(group.get("buka_restriction").getAsInt(), 0);
      assertEquals(group.get("checkin_method_type").getAsInt(), 0);
      return "{\"errcode\":0,\"errmsg\":\"ok\"}";
    });
    oaService.addCheckinOption(sampleRequest());
    verify(cpService).post(eq(HOST + "/cgi-bin/checkin/add_checkin_option"), anyString());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void addCheckinOptionRejectsEmptyRange() throws Exception {
    WxCpCheckinOptionRequest request = sampleRequest();
    request.getGroup().setRange(new WxCpCheckinOptionRequest.Range());
    try {
      oaService.addCheckinOption(request);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void updateCheckinOption() throws Exception {
    WxCpCheckinOptionRequest request = sampleRequest();
    request.getGroup().setGroupId(100L);
    when(cpService.post(eq(HOST + "/cgi-bin/checkin/update_checkin_option"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertTrue(body.get("effective_now").getAsBoolean());
      JsonObject group = body.getAsJsonObject("group");
      assertEquals(group.get("groupid").getAsLong(), 100L);
      assertEquals(group.get("groupname").getAsString(), "打卡规则1");
      return "{\"errcode\":0,\"errmsg\":\"ok\"}";
    });
    oaService.updateCheckinOption(request);
    verify(cpService).post(eq(HOST + "/cgi-bin/checkin/update_checkin_option"), anyString());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateCheckinOptionRequiresGroupId() throws Exception {
    try {
      oaService.updateCheckinOption(sampleRequest());
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void clearCheckinOptionArrayField() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/checkin/clear_checkin_option_array_field"), anyString()))
      .thenAnswer(call -> {
        JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
        assertEquals(body.get("groupid").getAsLong(), 1L);
        assertEquals(body.getAsJsonArray("clear_field").size(), 3);
        assertEquals(body.getAsJsonArray("clear_field").get(0).getAsInt(), 1);
        assertEquals(body.getAsJsonArray("clear_field").get(1).getAsInt(), 2);
        assertEquals(body.getAsJsonArray("clear_field").get(2).getAsInt(), 3);
        assertTrue(body.get("effective_now").getAsBoolean());
        return "{\"errcode\":0,\"errmsg\":\"ok\"}";
      });
    oaService.clearCheckinOptionArrayField(1L, Arrays.asList(1, 2, 3), true);
    verify(cpService).post(eq(HOST + "/cgi-bin/checkin/clear_checkin_option_array_field"), anyString());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void clearCheckinOptionRejectsBothWifiAndLoc() throws Exception {
    try {
      oaService.clearCheckinOptionArrayField(1L, Arrays.asList(3, 4), null);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void delCheckinOption() throws Exception {
    when(cpService.post(eq(HOST + "/cgi-bin/checkin/del_checkin_option"), anyString())).thenAnswer(call -> {
      JsonObject body = GsonParser.parse(call.getArgument(1, String.class));
      assertEquals(body.get("groupid").getAsLong(), 1L);
      assertTrue(body.get("effective_now").getAsBoolean());
      return "{\"errcode\":0,\"errmsg\":\"ok\"}";
    });
    oaService.delCheckinOption(1L, true);
    verify(cpService).post(eq(HOST + "/cgi-bin/checkin/del_checkin_option"), anyString());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void delCheckinOptionRejectsNonPositiveId() throws Exception {
    try {
      oaService.delCheckinOption(0L, false);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test
  public void reporterToStringRedactsUseridAndCheckinOptionSanitizesErrors() throws Exception {
    me.chanjar.weixin.cp.bean.oa.WxCpCropCheckinOption.Reporter reporter =
      new me.chanjar.weixin.cp.bean.oa.WxCpCropCheckinOption.Reporter();
    reporter.setUserid("SECRET_REPORTER_USERID");
    org.testng.Assert.assertFalse(reporter.toString().contains("SECRET_REPORTER_USERID"));

    when(cpService.post(eq(HOST + "/cgi-bin/checkin/del_checkin_option"), anyString()))
      .thenThrow(new me.chanjar.weixin.common.error.WxErrorException(
        me.chanjar.weixin.common.error.WxError.builder().errorCode(48002).errorMsg("SECRET_CHECKIN_ERR").build()));
    try {
      oaService.delCheckinOption(1L, true);
      org.testng.Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (me.chanjar.weixin.common.error.WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 48002);
      org.testng.Assert.assertFalse(e.getMessage().contains("SECRET_CHECKIN_ERR"));
    }
  }
}
