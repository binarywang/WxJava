package me.chanjar.weixin.cp.audit;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.BaseWxCpServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpOaCalendarServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpOaOaScheduleServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpOaWeDriveServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpTodoServiceImpl;
import me.chanjar.weixin.cp.bean.oa.WxCpOaSchedule;
import me.chanjar.weixin.cp.bean.oa.calendar.WxCpOaCalendar;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpFileDownload;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpFileUploadRequest;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpSpaceCreateRequest;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpSpaceInfo;
import me.chanjar.weixin.cp.bean.oa.wedrive.WxCpSpaceSettingRequest;
import me.chanjar.weixin.cp.bean.todo.WxCpTodo;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.CALENDAR_ADD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.CALENDAR_GET;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.CALENDAR_UPDATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.FILE_DOWNLOAD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.FILE_UPLOAD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.SCHEDULE_GET;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Todo.TODO_GET;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Todo.TODO_UPDATE;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 企业微信日程、日历、待办与微盘契约加固及脱敏单测（P4-CP-AUDIT3 子域2）.
 */
public class WxCpAuditBatch3Subdomain2Test {

  @Test
  public void testCalendarExtendedFieldsOverloadsAndDesensitization() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(inv -> "https://api.test" + inv.getArgument(0));
    when(cpService.post(eq("https://api.test" + CALENDAR_ADD), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"cal_id\":\"cal-1\"}");
    when(cpService.post(eq("https://api.test" + CALENDAR_UPDATE), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(cpService.post(eq("https://api.test" + CALENDAR_GET), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"calendar_list\":null}");

    WxCpOaCalendar.PublicRange range = new WxCpOaCalendar.PublicRange(
      Collections.singletonList("secret-pub-user"), Collections.singletonList(10L));
    WxCpOaCalendar.ShareInfo shareOld = new WxCpOaCalendar.ShareInfo("secret-share-uid", 1);
    shareOld.setPermission(3);
    WxCpOaCalendar calendar = new WxCpOaCalendar(
      "cal-1", "secret-org", 0, 1, "secret-summary", "#FF0000", "secret-desc",
      Collections.singletonList(shareOld));
    calendar.setAdmins(Collections.singletonList("secret-admin"));
    calendar.setIsPublic(1);
    calendar.setPublicRange(range);
    calendar.setIsCorpCalendar(1);

    assertFalse(calendar.toString().contains("secret-"));
    assertFalse(shareOld.toString().contains("secret-"));
    assertFalse(range.toString().contains("secret-"));

    WxCpOaCalendarServiceImpl service = new WxCpOaCalendarServiceImpl(cpService);
    service.add(calendar, 1000014);
    ArgumentCaptor<String> addBody = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test" + CALENDAR_ADD), addBody.capture());
    JsonObject addObj = GsonParser.parse(addBody.getValue());
    assertEquals(addObj.get("agentid").getAsInt(), 1000014);
    assertEquals(addObj.getAsJsonObject("calendar").get("is_public").getAsInt(), 1);
    assertEquals(addObj.getAsJsonObject("calendar").get("is_corp_calendar").getAsInt(), 1);

    service.update(calendar, 1);
    ArgumentCaptor<String> updBody = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test" + CALENDAR_UPDATE), updBody.capture());
    assertEquals(GsonParser.parse(updBody.getValue()).get("skip_public_range").getAsInt(), 1);

    List<WxCpOaCalendar> list = service.get(Collections.singletonList("cal-1"));
    assertTrue(list.isEmpty());
  }

  @Test
  public void testScheduleEventTimeValidationAndDesensitization() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(SCHEDULE_GET)).thenReturn("https://api.test/cgi-bin/oa/schedule/get?access_token=tok-sch-1");
    when(cpService.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"schedule_list\":[{\"schedule_id\":\"s1\","
        + "\"summary\":\"secret-sch-sum\",\"organizer\":\"secret-sch-org\","
        + "\"attendees\":[{\"userid\":\"secret-att-uid\",\"response_status\":3,\"event_time\":1700000000}]}]}");

    WxCpOaOaScheduleServiceImpl service = new WxCpOaOaScheduleServiceImpl(cpService);
    List<WxCpOaSchedule> list = service.getDetails(Collections.singletonList("s1"));
    assertEquals(list.size(), 1);
    assertEquals(list.get(0).getAttendees().get(0).getEventTime(), Long.valueOf(1700000000L));
    assertFalse(list.get(0).toString().contains("secret-"));
    assertFalse(list.get(0).getAttendees().get(0).toString().contains("secret-"));

    try {
      service.listByCalendar("cal-1", 0, 1001);
      fail("limit超过1000应报错");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("err access_token=tok-sch-1").build()));
    try {
      service.getDetails(Collections.singletonList("s1"));
      fail("应抛出脱敏后的异常");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("tok-sch-1"));
    }
  }

  @Test
  public void testTodoValidationAndDesensitization() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(TODO_GET)).thenReturn("https://api.test/cgi-bin/todo/get");
    when(config.getApiUrl(TODO_UPDATE)).thenReturn("https://api.test/cgi-bin/todo/update");
    when(cpService.post(eq("https://api.test/cgi-bin/todo/get"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"todo_id\":\"t1\",\"content\":\"secret-todo-content\","
        + "\"creator\":\"secret-todo-creator\",\"attendees\":[{\"userid\":\"secret-todo-att\",\"status\":1}]}");

    WxCpTodoServiceImpl service = new WxCpTodoServiceImpl(cpService);
    WxCpTodo todo = service.get("t1");
    assertNotNull(todo);
    assertFalse(todo.toString().contains("secret-"));
    assertFalse(todo.getAttendees().get(0).toString().contains("secret-"));

    try {
      service.get(" ");
      fail("空todoId应报错");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      service.update("t1", 2, null);
      fail("非法status应报错");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      service.update("t1", 1, Collections.nCopies(21, new WxCpTodo.Attendee().setUserid("u1")));
      fail("超过20个参与人应报错");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  public void testWeDriveFileDownloadAndUploadAndSpaceSettingContract() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(inv -> "https://api.test" + inv.getArgument(0));
    when(cpService.post(eq("https://api.test" + FILE_DOWNLOAD), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"download_url\":\"https://dl.test/secret-url\","
        + "\"cookie_name\":\"secret_cname\",\"cookie_value\":\"secret_cval\"}");
    when(cpService.post(eq("https://api.test" + FILE_UPLOAD), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"fileid\":\"f1\"}");

    WxCpOaWeDriveServiceImpl service = new WxCpOaWeDriveServiceImpl(cpService);
    WxCpFileDownload dlByFile = service.fileDownload("FILE_1", null);
    ArgumentCaptor<String> dlCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test" + FILE_DOWNLOAD), dlCaptor.capture());
    JsonObject dlSent = GsonParser.parse(dlCaptor.getValue());
    assertEquals(dlSent.get("fileid").getAsString(), "FILE_1");
    assertFalse(dlSent.has("userid"));
    assertFalse(dlSent.has("selected_ticket"));
    assertFalse(dlByFile.toString().contains("secret"));

    service.fileDownload(null, "TICKET_1");
    try {
      service.fileDownload("FILE_1", "TICKET_1");
      fail("fileId和selectedTicket同时传入应报错");
    } catch (IllegalArgumentException ignored) {
    }

    WxCpFileUploadRequest uploadReq = new WxCpFileUploadRequest("sp1", "fa1", "a.txt", "AQID");
    assertFalse(uploadReq.toString().contains("AQID"));
    service.fileUpload(uploadReq);

    WxCpFileUploadRequest ticketUpload = WxCpFileUploadRequest.builder()
      .selectedTicket("secret-ticket")
      .fileName("b.txt")
      .fileBase64Content("AQID")
      .build();
    assertFalse(ticketUpload.toString().contains("secret-ticket"));
    assertFalse(ticketUpload.toString().contains("AQID"));
    service.fileUpload(ticketUpload);

    try {
      service.fileUpload(WxCpFileUploadRequest.builder().spaceId("sp1").fatherId("fa1")
        .selectedTicket("t1").fileName("a.txt").fileBase64Content("AQID").build());
      fail("spaceId/fatherId与selectedTicket同时传入应报错");
    } catch (IllegalArgumentException ignored) {
    }

    WxCpSpaceSettingRequest settingReq = new WxCpSpaceSettingRequest(
      "secret-uid", "sp1", true, true, false, false, 1);
    settingReq.setEnableConfidentialMode(true).setDefaultFileScope(2).setBanShareExternal(true);
    String settingJson = settingReq.toJson();
    assertTrue(settingJson.contains("\"enable_confidential_mode\":true"));
    assertTrue(settingJson.contains("\"default_file_scope\":2"));
    assertTrue(settingJson.contains("\"ban_share_external\":true"));
    assertFalse(settingReq.toString().contains("secret-uid"));

    WxCpSpaceCreateRequest createReq = new WxCpSpaceCreateRequest("secret-uid", "secret-spname", null);
    createReq.setSpaceSubType(0);
    assertTrue(createReq.toJson().contains("\"space_sub_type\":0"));
    assertFalse(createReq.toString().contains("secret-"));

    WxCpSpaceInfo spaceInfo = WxCpSpaceInfo.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"space_info\":{\"spaceid\":\"s1\",\"space_name\":\"secret-sname\",\"space_sub_type\":0}}");
    assertEquals(spaceInfo.getSpaceInfo().getSpaceSubType(), Integer.valueOf(0));
    assertFalse(spaceInfo.toString().contains("secret-sname"));
  }

  @Test
  public void testSensitiveLogsForWeDriveCalendarAndTodo() throws Exception {
    WxCpServiceImpl cpService = new WxCpServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "tok-sub2-secret";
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
      cpService.execute(executor, "https://api.test/cgi-bin/wedrive/file_download", "{\"fileid\":\"secret-fid\"}");
      cpService.execute(executor, "https://api.test/cgi-bin/oa/calendar/add", "{\"summary\":\"secret-cal\"}");
      cpService.execute(executor, "https://api.test/cgi-bin/todo/get", "{\"todo_id\":\"secret-tid\"}");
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
