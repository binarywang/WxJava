package me.chanjar.weixin.cp.audit;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.BaseWxCpServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpLivingServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpOaServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.bean.living.WxCpLivingInfo;
import me.chanjar.weixin.cp.bean.living.WxCpLivingShareInfo;
import me.chanjar.weixin.cp.bean.living.WxCpWatchStat;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinData;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinDayData;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinMonthData;
import me.chanjar.weixin.cp.bean.oa.WxCpCheckinOption;
import me.chanjar.weixin.cp.bean.oa.WxCpCropCheckinOption;
import me.chanjar.weixin.cp.bean.oa.WxCpSetCheckinSchedule;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Living.GET_LIVING_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Living.GET_WATCH_STAT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.ADD_CHECK_IN_USER_FACE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.GET_CHECKIN_DATA;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.GET_CHECKIN_DAY_DATA;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.GET_CORP_CHECKIN_OPTION;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 企业微信直播与打卡契约补全、参数编码与脱敏单测（P4-CP-AUDIT3 子域3）.
 */
public class WxCpAuditBatch3Subdomain3Test {

  @Test
  public void testLivingInfoEncodingWatchStatInvitorAndSanitize() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(GET_LIVING_INFO))
      .thenReturn("https://api.test/cgi-bin/living/get_living_info?livingid=");
    when(config.getApiUrl(GET_WATCH_STAT))
      .thenReturn("https://api.test/cgi-bin/living/get_watch_stat?access_token=tok-live-1");

    when(cpService.get(eq("https://api.test/cgi-bin/living/get_living_info?livingid=lv+a%2Fb"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"living_info\":{\"theme\":\"直播主题\","
        + "\"anchor_userid\":\"secret-anchor\",\"push_stream_url\":\"https://push.test/secret-stream\"}}");
    when(cpService.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"ending\":1,\"next_key\":\"0\","
        + "\"stat_info\":{\"users\":[{\"userid\":\"secret-u1\",\"watch_time\":30,\"invitor_userid\":\"secret-inv-u\","
        + "\"invitor_external_userid\":\"secret-inv-eu\"}],\"external_users\":[{\"external_userid\":\"secret-eu1\","
        + "\"name\":\"secret-ename\",\"type\":1,\"invitor_userid\":\"secret-inv-u2\",\"invitor_external_userid\":\"secret-inv-eu2\"}]}}");

    WxCpLivingServiceImpl service = new WxCpLivingServiceImpl(cpService);
    WxCpLivingInfo info = service.getLivingInfo("lv a/b");
    assertNotNull(info);
    assertEquals(info.getTheme(), "直播主题");
    assertFalse(info.toString().contains("secret-anchor"));
    assertFalse(info.toString().contains("secret-stream"));

    WxCpWatchStat stat = service.getWatchStat("lv1", "0");
    assertEquals(stat.getStatInfo().getUsers().get(0).getInvitorUserid(), "secret-inv-u");
    assertEquals(stat.getStatInfo().getUsers().get(0).getInvitorExternalUserid(), "secret-inv-eu");
    assertEquals(stat.getStatInfo().getExternalUsers().get(0).getInvitorUserid(), "secret-inv-u2");
    assertEquals(stat.getStatInfo().getExternalUsers().get(0).getInvitorExternalUserid(), "secret-inv-eu2");
    assertFalse(stat.toString().contains("secret-"));
    assertFalse(stat.getStatInfo().getUsers().get(0).toString().contains("secret-"));
    assertFalse(stat.getStatInfo().getExternalUsers().get(0).toString().contains("secret-"));

    WxCpLivingShareInfo shareInfo = WxCpLivingShareInfo.fromJson(
      "{\"livingid\":\"lv1\",\"viewer_userid\":\"secret-vu\",\"invitor_external_userid\":\"secret-ieu\"}");
    assertFalse(shareInfo.toString().contains("secret-"));

    try {
      service.getLivingInfo(" ");
      fail("空livingId应报错");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("err access_token=tok-live-1").build()));
    try {
      service.getWatchStat("lv1", null);
      fail("应抛出脱敏后的异常");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("tok-live-1"));
    }

    when(cpService.get(eq("https://api.test/cgi-bin/living/get_living_info?livingid=lv_null"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"living_info\":null}");
    assertNull(service.getLivingInfo("lv_null"));
  }

  @Test
  public void testCheckinExtendedFieldsNullProtectionValidationAndSanitize() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(inv -> "https://api.test" + inv.getArgument(0));

    when(cpService.post(eq("https://api.test" + GET_CORP_CHECKIN_OPTION), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"group\":[{\"grouptype\":1,\"groupid\":69,"
        + "\"groupname\":\"规则1\",\"open_sp_checkin\":true,\"buka_restriction\":3,"
        + "\"span_day_time\":14400,\"standard_work_duration\":28800,\"checkin_method_type\":1,"
        + "\"create_userid\":\"secret-creator\",\"white_users\":[\"secret-white\"],"
        + "\"wifimac_infos\":[{\"wifiname\":\"secret-wifi\",\"wifimac\":\"aa:bb:cc:dd:ee:ff\"}],"
        + "\"loc_infos\":[{\"lat\":30547030,\"lng\":104062890,\"loc_title\":\"secret-loc\",\"loc_detail\":\"secret-addr\"}],"
        + "\"checkindate\":[{\"biweekly\":{\"enable_weekday_recurrence\":true,\"odd_workdays\":[1,3,5],\"even_workdays\":[2,4]}}],"
        + "\"schedulelist\":[{\"time_section\":[{\"time_id\":1,\"rest_times\":[{\"rest_begin_time\":43200,\"rest_end_time\":46800}]}]}]}]}");
    when(cpService.post(eq("https://api.test" + GET_CHECKIN_DATA), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"checkindata\":null}");
    when(cpService.post(eq("https://api.test" + GET_CHECKIN_DAY_DATA), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"datas\":[{\"base_info\":{\"name\":\"secret-dname\","
        + "\"acctid\":\"secret-duid\",\"departs_name\":\"secret-dept\"}}]}");
    when(cpService.post(eq("https://api.test" + ADD_CHECK_IN_USER_FACE), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(301021).errorMsg("bad face access_token=tok-chk-1").build()));

    WxCpOaServiceImpl oaService = new WxCpOaServiceImpl(cpService);
    List<WxCpCropCheckinOption> groups = oaService.getCropCheckinOption();
    assertEquals(groups.size(), 1);
    WxCpCropCheckinOption g = groups.get(0);
    assertTrue(g.getOpenSpCheckin());
    assertEquals(g.getBukaRestriction(), Long.valueOf(3L));
    assertEquals(g.getSpanDayTime(), Integer.valueOf(14400));
    assertEquals(g.getStandardWorkDuration(), Integer.valueOf(28800));
    assertEquals(g.getCheckinMethodType(), Integer.valueOf(1));
    assertTrue(g.getCheckinDate().get(0).getBiweekly().getEnableWeekdayRecurrence());
    assertEquals(g.getSchedulelist().get(0).getTimeSection().get(0).getRestTimes().get(0).getRestBeginTime(),
      Integer.valueOf(43200));
    assertFalse(g.toString().contains("secret-"));
    assertFalse(g.getWifiMacInfos().get(0).toString().contains("aa:bb:cc:dd:ee:ff"));
    assertFalse(g.getLocInfos().get(0).toString().contains("secret-"));

    List<WxCpCheckinData> emptyList = oaService.getCheckinData(
      3, new Date(1000000L), new Date(2000000L), Collections.singletonList("u1"));
    assertTrue(emptyList.isEmpty());

    try {
      oaService.getCheckinData(3, new Date(1000000L), new Date(2000000L), Collections.<String>emptyList());
      fail("空用户列表应报错");
    } catch (WxRuntimeException ignored) {
    }

    List<WxCpCheckinDayData> dayList = oaService.getCheckinDayData(
      new Date(1000000L), new Date(2000000L), Collections.singletonList("u1"));
    assertEquals(dayList.size(), 1);
    assertFalse(dayList.get(0).toString().contains("secret-"));
    assertFalse(dayList.get(0).getBaseInfo().toString().contains("secret-"));

    WxCpCheckinMonthData monthData = new WxCpCheckinMonthData();
    WxCpCheckinMonthData.BaseInfo mBase = new WxCpCheckinMonthData.BaseInfo();
    mBase.setName("secret-mname");
    mBase.setAcctId("secret-muid");
    monthData.setBaseInfo(mBase);
    assertFalse(monthData.toString().contains("secret-"));
    assertFalse(mBase.toString().contains("secret-"));

    WxCpCheckinOption opt = new WxCpCheckinOption();
    opt.setUserId("secret-ouid");
    assertFalse(opt.toString().contains("secret-"));

    try {
      oaService.setCheckinScheduleList(new WxCpSetCheckinSchedule());
      fail("空排班参数应报错");
    } catch (IllegalArgumentException ignored) {
    }

    try {
      oaService.addCheckInUserFace("u1", " ");
      fail("空人脸base64应报错");
    } catch (IllegalArgumentException ignored) {
    }

    try {
      oaService.addCheckInUserFace("u1", "BASE64FACE");
      fail("应抛出脱敏后异常");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("tok-chk-1"));
    }

    ArgumentCaptor<String> faceBody = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test" + ADD_CHECK_IN_USER_FACE), faceBody.capture());
    assertTrue(faceBody.getValue().contains("BASE64FACE"));
  }

  @Test
  public void testSensitiveLogsForCheckinAndLiving() throws Exception {
    WxCpServiceImpl cpService = new WxCpServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "tok-sub3-secret";
      }
    };
    @SuppressWarnings("unchecked")
    RequestExecutor<String, String> executor = mock(RequestExecutor.class);
    when(executor.execute(anyString(), anyString(), eq(WxType.CP))).thenReturn("{\"errcode\":0,\"secret\":\"resp\"}");
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      cpService.execute(executor, "https://api.test/cgi-bin/checkin/addcheckinuserface", "{\"userface\":\"secret-face\"}");
      cpService.execute(executor, "https://api.test/cgi-bin/checkin/getcheckindata", "{\"useridlist\":[\"secret-u\"]}");
      cpService.execute(executor, "https://api.test/cgi-bin/living/get_watch_stat", "{\"livingid\":\"secret-lv\"}");
      for (ILoggingEvent event : appender.list) {
        assertFalse(event.getFormattedMessage().contains("secret"));
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }
}
