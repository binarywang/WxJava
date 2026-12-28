package me.chanjar.weixin.cp.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpMeetingService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeeting;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingAttendees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCreateResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCustomerLinks;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollee;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentApproval;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentConfig;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentConfigResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentDeletion;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentIds;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentImport;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollments;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingInvitees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingNickname;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRealtimeAttendees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingStartRecords;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingUpdateResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipJob;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipJobResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipUsers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpRoomMeetings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpUserMeetingIdResult;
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
    doAnswer(call -> {
      assertEquals(call.getArgument(0, String.class), "https://api.test/custom" + path);
      body = GSON.fromJson(call.getArgument(1, String.class), JsonObject.class);
      return result;
    }).when(cp).post(anyString(), anyString());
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

  @Test
  public void readsRealtimeAttendees() throws Exception {
    expect("/cgi-bin/meeting/get_realtime_attendee_list", "{\"status\":\"1\",\"has_more\":true,\"next_cursor\":\"next\","
      + "\"attendees\":[{\"userid\":\"u\",\"tmp_openid\":\"tmp\",\"join_time\":\"4000000000\","
      + "\"instance_id\":20,\"role\":0,\"join_type\":1,\"audio_state\":false,"
      + "\"video_state\":true,\"screen_shared_state\":false}]}");
    WxCpMeetingRealtimeAttendees result = service.getRealtimeAttendees("01", "02", "page", 50);
    assertEquals(body.entrySet().size(), 4);
    assertEquals(body.get("sub_meetingid").getAsString(), "02");
    assertEquals(body.get("cursor").getAsString(), "page");
    assertEquals(body.get("limit").getAsInt(), 50);
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next");
    WxCpMeetingRealtimeAttendees.Attendee member = result.getAttendees().get(0);
    assertEquals(member.getUserId(), "u");
    assertEquals(member.getTmpOpenId(), "tmp");
    assertEquals(member.getJoinTime(), "4000000000");
    assertEquals(member.getInstanceId().intValue(), 20);
    assertFalse(member.getAudioState());
    assertTrue(member.getVideoState());
    assertFalse(member.getScreenSharedState());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksRealtimePageSize() throws Exception {
    service.getRealtimeAttendees("01", null, null, 51);
  }

  @Test
  public void updatesNicknamesForIndividualTerminals() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/set_nicknames", "{\"errcode\":0}");
    service.setNicknames("01", Arrays.asList(
      new WxCpMeetingNickname().setTmpOpenId("guest").setInstanceId(0).setNickname("嘉宾"),
      new WxCpMeetingNickname().setTmpOpenId("member").setInstanceId(2)));
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.getAsJsonArray("operated_users").size(), 2);
    JsonObject guest = body.getAsJsonArray("operated_users").get(0).getAsJsonObject();
    assertEquals(guest.get("tmp_openid").getAsString(), "guest");
    assertEquals(guest.get("instance_id").getAsInt(), 0);
    assertEquals(guest.get("nickname").getAsString(), "嘉宾");
    assertFalse(body.getAsJsonArray("operated_users").get(1).getAsJsonObject().has("nickname"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsLongNickname() throws Exception {
    service.setNicknames("01", Collections.singletonList(new WxCpMeetingNickname()
      .setTmpOpenId("guest").setInstanceId(1).setNickname("123456789012345678901")));
  }

  @Test
  public void readsWebinarAnswers() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/list", "{\"has_more\":true,\"next_cursor\":\"next\",\"enroll_list\":["
      + "{\"enroll_id\":\"0002\",\"tmp_openid\":\"tmp\",\"userid\":\"user\",\"nick_name\":\"guest\","
      + "\"enroll_time\":\"2026-01-01 10:00:00\",\"status\":3,\"enroll_source_type\":2,"
      + "\"enroll_code\":\"001\",\"answer_list\":[{\"answer_content\":[\"A\",\"B\"],\"is_required\":2,"
      + "\"question_num\":3,\"question_title\":\"title\",\"question_type\":2,\"special_type\":1}]}]}");
    WxCpMeetingEnrollments result = service.getWebinarEnrollments("01", 0, "page", 50);
    assertEquals(body.get("status").getAsInt(), 0);
    assertEquals(body.get("cursor").getAsString(), "page");
    assertEquals(body.get("limit").getAsInt(), 50);
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next");
    WxCpMeetingEnrollments.Enrollment member = result.getEnrollList().get(0);
    assertEquals(member.getEnrollId(), "0002");
    assertEquals(member.getTmpOpenId(), "tmp");
    assertEquals(member.getEnrollTime(), "2026-01-01 10:00:00");
    assertEquals(member.getEnrollCode(), "001");
    WxCpMeetingEnrollments.Answer answer = member.getAnswerList().get(0);
    assertEquals(answer.getAnswerContent(), Arrays.asList("A", "B"));
    assertEquals(answer.getIsRequired().intValue(), 2);
    assertEquals(answer.getQuestionNum().intValue(), 3);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksWebinarEnrollmentStatus() throws Exception {
    service.getWebinarEnrollments("01", 4, null, null);
  }

  @Test
  public void readsMeetingEnrollmentsWithoutFilters() throws Exception {
    expect("/cgi-bin/meeting/enroll/list", "{\"has_more\":false,\"enroll_list\":[{\"userid\":\"u\",\"nick_name\":\"name\",\"status\":2}]}");
    WxCpMeetingEnrollments result = service.getEnrollments("01", null, null, null);
    assertEquals(body.toString(), "{\"meetingid\":\"01\"}");
    assertFalse(result.getHasMore());
    assertEquals(result.getEnrollList().get(0).getUserId(), "u");
    assertEquals(result.getEnrollList().get(0).getNickName(), "name");
    assertEquals(result.getEnrollList().get(0).getStatus().intValue(), 2);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksEnrollmentPageSize() throws Exception {
    service.getEnrollments("01", 1, null, 51);
  }

  @Test
  public void readsRoomMeetingsByRoomOrDevice() throws Exception {
    expect("/cgi-bin/meeting/rooms/list_meetings", "{\"has_more\":false,\"meeting_info_list\":[{\"meetingid\":\"01\","
      + "\"meeting_code\":\"002\",\"status\":\"MEETING_STATE_INIT\",\"meeting_type\":6,"
      + "\"subject\":\"test\",\"start_time\":4000000000,\"end_time\":4000000001}]}");
    WxCpRoomMeetings result = service.getRoomMeetings("room", null, 4000000000L, 4000000001L, "cursor", 20);
    assertEquals(body.get("meeting_room_id").getAsString(), "room");
    assertFalse(body.has("rooms_id"));
    assertEquals(body.get("start_time").getAsLong(), 4000000000L);
    assertEquals(body.get("end_time").getAsLong(), 4000000001L);
    assertEquals(body.get("limit").getAsInt(), 20);
    WxCpRoomMeetings.MeetingInfo info = result.getMeetingInfoList().get(0);
    assertEquals(info.getMeetingId(), "01");
    assertEquals(info.getMeetingCode(), "002");
    assertEquals(info.getStatus(), "MEETING_STATE_INIT");
    assertEquals(info.getStartTime().longValue(), 4000000000L);
    service.getRoomMeetings(null, "device", null, null, null, null);
    assertEquals(body.toString(), "{\"rooms_id\":\"device\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresOneRoomIdentifier() throws Exception {
    service.getRoomMeetings("room", "device", null, null, null, null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsRoomMeetingRangeOverNinetyDays() throws Exception {
    service.getRoomMeetings("room", null, 0L, 90 * 86400L + 1, null, 20);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksRoomMeetingLimit() throws Exception {
    service.getRoomMeetings(null, "device", null, null, null, 21);
  }

  @Test
  public void readsAttendeeHistory() throws Exception {
    expect("/cgi-bin/meeting/get_attendee_list", "{\"next_cursor\":\"next\",\"has_more\":true,\"attendees\":["
      + "{\"tmp_openid\":\"tmp\",\"quit_time\":\"4000000001\",\"webinar_role\":4,"
      + "\"net\":\"WIFI\",\"video_state\":false,\"customer_data\":\"data\"}]}");
    WxCpMeetingAttendees result = service.getAttendees("01", "sub", 1L, 31 * 86400L + 1, "page", 100);
    assertEquals(body.get("sub_meetingid").getAsString(), "sub");
    assertEquals(body.get("start_time").getAsLong(), 1L);
    assertEquals(body.get("end_time").getAsLong(), 31 * 86400L + 1);
    assertEquals(body.get("limit").getAsInt(), 100);
    assertEquals(result.getNextCursor(), "next");
    WxCpMeetingAttendees.Attendee member = result.getAttendees().get(0);
    assertEquals(member.getTmpOpenId(), "tmp");
    assertEquals(member.getQuitTime(), "4000000001");
    assertEquals(member.getWebinarRole().intValue(), 4);
    assertEquals(member.getNet(), "WIFI");
    assertFalse(member.getVideoState());
    assertEquals(member.getCustomerData(), "data");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksAttendeeTimeRange() throws Exception {
    service.getAttendees("01", null, 0L, 31 * 86400L + 1, null, 100);
  }

  @Test
  public void getEnrollmentIdsByTemporaryId() throws Exception {
    expect("/cgi-bin/meeting/enroll/query_by_tmp_openid", "{\"enroll_id_list\":[{\"tmp_openid\":\"t1\",\"enroll_id\":\"0002\"}]}");
    WxCpMeetingEnrollmentIds result = service.getEnrollmentIds("01", Arrays.asList("t1", "t2"), 2);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("sorting_rules").getAsInt(), 2);
    assertEquals(body.get("tmp_openid_list").toString(), "[\"t1\",\"t2\"]");
    assertEquals(result.getEnrollIdList().get(0).getTmpOpenId(), "t1");
    assertEquals(result.getEnrollIdList().get(0).getEnrollId(), "0002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsLargeMeetingEnrollmentQuery() throws Exception {
    service.getEnrollmentIds("01", Collections.nCopies(501, "t1"), null);
  }

  @Test
  public void getWebinarEnrollmentIdsByTemporaryId() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/query_by_tmp_openid", "{\"enroll_id_list\":[{\"tmp_openid\":\"t1\",\"enroll_id\":\"0002\"}]}");
    WxCpMeetingEnrollmentIds result = service.getWebinarEnrollmentIds("01", Arrays.asList("t1", "t2"), 2);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("sorting_rules").getAsInt(), 2);
    assertEquals(body.get("tmp_openid_list").toString(), "[\"t1\",\"t2\"]");
    assertEquals(result.getEnrollIdList().get(0).getTmpOpenId(), "t1");
    assertEquals(result.getEnrollIdList().get(0).getEnrollId(), "0002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsLargeWebinarEnrollmentQuery() throws Exception {
    service.getWebinarEnrollmentIds("01", Collections.nCopies(501, "t1"), null);
  }

  @Test
  public void approveEnrollmentsById() throws Exception {
    expect("/cgi-bin/meeting/enroll/approve", "{\"handled_count\":1}");
    WxCpMeetingEnrollmentApproval result = service.approveEnrollments("01", Arrays.asList("01", "02"), 1);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("action").getAsInt(), 1);
    assertEquals(body.get("enroll_id_list").toString(), "[\"01\",\"02\"]");
    assertEquals(result.getHandledCount().longValue(), 1L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnknownMeetingApproval() throws Exception {
    service.approveEnrollments("01", Collections.singletonList("01"), 0);
  }

  @Test
  public void approveWebinarEnrollmentsById() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/approve", "{\"handled_count\":1}");
    WxCpMeetingEnrollmentApproval result = service.approveWebinarEnrollments("01", Arrays.asList("01", "02"), 1);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("action").getAsInt(), 1);
    assertEquals(body.get("enroll_id_list").toString(), "[\"01\",\"02\"]");
    assertEquals(result.getHandledCount().longValue(), 1L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnknownWebinarApproval() throws Exception {
    service.approveWebinarEnrollments("01", Collections.singletonList("01"), 0);
  }

  @Test
  public void deleteEnrollmentsUsesObjects() throws Exception {
    expect("/cgi-bin/meeting/enroll/delete", "{\"total_count\":2}");
    WxCpMeetingEnrollmentDeletion result = service.deleteEnrollments("01", Arrays.asList("001", "002"));
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("enroll_id_list").toString(), "[{\"enroll_id\":\"001\"},{\"enroll_id\":\"002\"}]");
    assertEquals(result.getTotalCount().longValue(), 2L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsBlankMeetingEnrollmentId() throws Exception {
    service.deleteEnrollments("01", Arrays.asList("01", " "));
  }

  @Test
  public void deleteWebinarEnrollmentsUsesObjects() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/delete", "{\"total_count\":2}");
    WxCpMeetingEnrollmentDeletion result = service.deleteWebinarEnrollments("01", Arrays.asList("001", "002"));
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("enroll_id_list").toString(), "[{\"enroll_id\":\"001\"},{\"enroll_id\":\"002\"}]");
    assertEquals(result.getTotalCount().longValue(), 2L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsBlankWebinarEnrollmentId() throws Exception {
    service.deleteWebinarEnrollments("01", Arrays.asList("01", " "));
  }

  @Test
  public void importEnrollmentsByUserOrPhone() throws Exception {
    expect("/cgi-bin/meeting/enroll/import", "{\"total_count\":2,\"enroll_list\":[{\"enroll_id\":\"03\",\"enroll_code\":\"0001\","
      + "\"userid\":\"u\"},{\"enroll_id\":\"04\",\"phone_number\":\"000000\",\"area\":\"86\",\"nick_name\":\"guest\"}]}");
    WxCpMeetingEnrollmentImport result = service.importEnrollments("01", Arrays.asList(
      new WxCpMeetingEnrollee().setUserId("u"),
      new WxCpMeetingEnrollee().setPhoneNumber("000000").setArea("86").setNickName("guest")));
    assertEquals(body.getAsJsonArray("enroll_list").get(0).toString(), "{\"userid\":\"u\"}");
    JsonObject guest = body.getAsJsonArray("enroll_list").get(1).getAsJsonObject();
    assertEquals(guest.get("phone_number").getAsString(), "000000");
    assertEquals(guest.get("area").getAsString(), "86");
    assertEquals(guest.get("nick_name").getAsString(), "guest");
    assertEquals(result.getTotalCount().longValue(), 2L);
    assertEquals(result.getEnrollList().get(0).getEnrollCode(), "0001");
    assertEquals(result.getEnrollList().get(1).getEnrollId(), "04");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresAreaForMeetingPhone() throws Exception {
    service.importEnrollments("01", Collections.singletonList(new WxCpMeetingEnrollee().setPhoneNumber("000000")));
  }

  @Test
  public void importWebinarEnrollmentsByUserOrPhone() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/import", "{\"total_count\":2,\"enroll_list\":[{\"enroll_id\":\"03\",\"enroll_code\":\"0001\","
      + "\"userid\":\"u\"},{\"enroll_id\":\"04\",\"phone_number\":\"000000\",\"area\":\"86\",\"nick_name\":\"guest\"}]}");
    WxCpMeetingEnrollmentImport result = service.importWebinarEnrollments("01", Arrays.asList(
      new WxCpMeetingEnrollee().setUserId("u"),
      new WxCpMeetingEnrollee().setPhoneNumber("000000").setArea("86").setNickName("guest")));
    assertEquals(body.getAsJsonArray("enroll_list").get(0).toString(), "{\"userid\":\"u\"}");
    JsonObject guest = body.getAsJsonArray("enroll_list").get(1).getAsJsonObject();
    assertEquals(guest.get("phone_number").getAsString(), "000000");
    assertEquals(guest.get("area").getAsString(), "86");
    assertEquals(guest.get("nick_name").getAsString(), "guest");
    assertEquals(result.getTotalCount().longValue(), 2L);
    assertEquals(result.getEnrollList().get(0).getEnrollCode(), "0001");
    assertEquals(result.getEnrollList().get(1).getEnrollId(), "04");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresAreaForWebinarPhone() throws Exception {
    service.importWebinarEnrollments("01", Collections.singletonList(new WxCpMeetingEnrollee().setPhoneNumber("000000")));
  }

  @Test
  public void getEnrollmentConfigWithOptions() throws Exception {
    expect("/cgi-bin/meeting/enroll/get_config", "{\"approve_type\":2,\"is_collect_question\":2,\"no_registration_needed_for_staff\":false,"
      + "\"question_list\":[{\"is_required\":1,\"question_type\":2,\"question_title\":\"title\","
      + "\"special_type\":1,\"option_list\":[{\"content\":\"选项\"}]}]}");
    WxCpMeetingEnrollmentConfig config = service.getEnrollmentConfig("01");
    assertEquals(body.toString(), "{\"meetingid\":\"01\"}");
    assertEquals(config.getApproveType().intValue(), 2);
    assertEquals(config.getIsCollectQuestion().intValue(), 2);
    assertFalse(config.getNoRegistrationNeededForStaff());
    WxCpMeetingEnrollmentConfig.Question question = config.getQuestionList().get(0);
    assertEquals(question.getQuestionTitle(), "title");
    assertEquals(question.getOptionList().get(0).getContent(), "选项");
  }

  @Test
  public void getWebinarEnrollmentConfigWithOptions() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/get_config", "{\"approve_type\":2,\"is_collect_question\":2,\"no_registration_needed_for_staff\":false,"
      + "\"question_list\":[{\"is_required\":1,\"question_type\":2,\"question_title\":\"title\","
      + "\"special_type\":1,\"option_list\":[{\"content\":\"选项\"}]}]}");
    WxCpMeetingEnrollmentConfig config = service.getWebinarEnrollmentConfig("01");
    assertEquals(body.toString(), "{\"meetingid\":\"01\"}");
    assertEquals(config.getApproveType().intValue(), 2);
    assertEquals(config.getIsCollectQuestion().intValue(), 2);
    assertFalse(config.getNoRegistrationNeededForStaff());
    WxCpMeetingEnrollmentConfig.Question question = config.getQuestionList().get(0);
    assertEquals(question.getQuestionTitle(), "title");
    assertEquals(question.getOptionList().get(0).getContent(), "选项");
  }

  @Test
  public void setEnrollmentConfigOmitsResponseFields() throws Exception {
    expect("/cgi-bin/meeting/enroll/set_config", "{\"errcode\":0,\"question_count\":1}");
    WxCpMeetingEnrollmentConfig config = new WxCpMeetingEnrollmentConfig().setNoRegistrationNeededForStaff(false)
      .setIsCollectQuestion(2).setQuestionList(Collections.singletonList(new WxCpMeetingEnrollmentConfig.Question()
        .setIsRequired(2).setQuestionType(1).setQuestionTitle("title")
        .setOptionList(Collections.singletonList(new WxCpMeetingEnrollmentConfig.Option().setContent("A")))));
    config.setErrcode(0L);
    config.setErrmsg("ok");
    WxCpMeetingEnrollmentConfigResult result = service.setEnrollmentConfig("01", config);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertFalse(body.has("errcode"));
    assertFalse(body.has("errmsg"));
    assertFalse(body.has("approve_type"));
    assertFalse(body.get("no_registration_needed_for_staff").getAsBoolean());
    JsonObject question = body.getAsJsonArray("question_list").get(0).getAsJsonObject();
    assertEquals(question.get("is_required").getAsInt(), 2);
    assertEquals(question.get("option_list").toString(), "[{\"content\":\"A\"}]");
    assertEquals(result.getQuestionCount().longValue(), 1L);
    assertEquals(config.getErrmsg(), "ok");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooManyMeetingOptions() throws Exception {
    service.setEnrollmentConfig("01", new WxCpMeetingEnrollmentConfig().setIsCollectQuestion(2)
      .setQuestionList(Collections.singletonList(new WxCpMeetingEnrollmentConfig.Question().setIsRequired(2)
        .setQuestionType(2).setOptionList(Collections.nCopies(9, new WxCpMeetingEnrollmentConfig.Option())))));
  }

  @Test
  public void setWebinarEnrollmentConfigOmitsResponseFields() throws Exception {
    expect("/cgi-bin/meeting/webinar/enroll/set_config", "{\"errcode\":0,\"question_count\":1}");
    WxCpMeetingEnrollmentConfig config = new WxCpMeetingEnrollmentConfig().setNoRegistrationNeededForStaff(false)
      .setIsCollectQuestion(2).setQuestionList(Collections.singletonList(new WxCpMeetingEnrollmentConfig.Question()
        .setIsRequired(2).setQuestionType(1).setQuestionTitle("title")
        .setOptionList(Collections.singletonList(new WxCpMeetingEnrollmentConfig.Option().setContent("A")))));
    config.setErrcode(0L);
    config.setErrmsg("ok");
    WxCpMeetingEnrollmentConfigResult result = service.setWebinarEnrollmentConfig("01", config);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertFalse(body.has("errcode"));
    assertFalse(body.has("errmsg"));
    assertFalse(body.has("approve_type"));
    assertFalse(body.get("no_registration_needed_for_staff").getAsBoolean());
    JsonObject question = body.getAsJsonArray("question_list").get(0).getAsJsonObject();
    assertEquals(question.get("is_required").getAsInt(), 2);
    assertEquals(question.get("option_list").toString(), "[{\"content\":\"A\"}]");
    assertEquals(result.getQuestionCount().longValue(), 1L);
    assertEquals(config.getErrmsg(), "ok");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooManyWebinarOptions() throws Exception {
    service.setWebinarEnrollmentConfig("01", new WxCpMeetingEnrollmentConfig().setIsCollectQuestion(2)
      .setQuestionList(Collections.singletonList(new WxCpMeetingEnrollmentConfig.Question().setIsRequired(2)
        .setQuestionType(2).setOptionList(Collections.nCopies(9, new WxCpMeetingEnrollmentConfig.Option())))));
  }

  @Test
  public void encodesCustomerDataAndAcceptsOneLink() throws Exception {
    expect("/cgi-bin/meeting/create_customer_short_url", "{\"errcode\":0,\"meeting_short_url_customer_data\":"
      + "{\"customer_data\":\"data\",\"meeting_short_url\":\"https://example.test/1\"}}");
    WxCpMeetingCustomerLinks result = service.createCustomerShortUrl("01", "嘉宾\"A\"");
    byte[] bytes = Base64.getDecoder().decode(body.get("customer_data").getAsString());
    JsonObject payload = GSON.fromJson(new String(bytes, StandardCharsets.UTF_8), JsonObject.class);
    assertEquals(payload.get("userData").getAsString(), "嘉宾\"A\"");
    assertEquals(payload.get("ver").getAsString(), "1.0");
    assertEquals(result.getMeetingShortUrlCustomerDataList().get(0).getMeetingShortUrl(), "https://example.test/1");
    assertTrue(result.success());
  }

  @Test
  public void acceptsCreatedLinksAsArray() throws Exception {
    expect("/cgi-bin/meeting/create_customer_short_url", "{\"meeting_short_url_customer_data\":[{\"customer_data\":\"data\"}]}");
    assertEquals(service.createCustomerShortUrl("01", "user").getMeetingShortUrlCustomerDataList().get(0).getCustomerData(), "data");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksEncodedCustomerDataLength() throws Exception {
    service.createCustomerShortUrl("01", String.join("", Collections.nCopies(64, "汉")));
  }

  @Test
  public void readsInvitees() throws Exception {
    expect("/cgi-bin/meeting/get_invitees", "{\"has_more\":true,\"next_cursor\":\"next\",\"invitees\":[{\"userid\":\"u\"}]}");
    WxCpMeetingInvitees result = service.getInvitees("01", "page");
    assertEquals(body.get("cursor").getAsString(), "page");
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next");
    assertEquals(result.getInvitees().get(0).getUserId(), "u");
    service.getInvitees("01", null);
    assertEquals(body.toString(), "{\"meetingid\":\"01\"}");
  }

  @Test
  public void sendsInvitedMembers() throws Exception {
    expect("/cgi-bin/meeting/set_invitees", "{\"errcode\":0}");
    service.setInvitees("01", Arrays.asList("u1", "u2"));
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("invitees").toString(), "[{\"userid\":\"u1\"},{\"userid\":\"u2\"}]");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksInviteeCount() throws Exception {
    service.setInvitees("01", Collections.nCopies(2001, "u"));
  }

  @Test
  public void createsRecurringMeetingWithoutChangingOriginalAttendees() throws Exception {
    String response = "{\"errcode\":0,\"meetingid\":\"001\",\"meeting_code\":\"002\","
      + "\"meeting_link\":\"https://example.test/join\",\"excess_users\":[\"u2\"]}";
    expect("/cgi-bin/meeting/create", response);
    WxCpMeeting.Attendees attendees = new WxCpMeeting.Attendees().setUserId(Arrays.asList("u1", "u2"));
    WxCpMeeting meeting = new WxCpMeeting().setAdminUserId("u1").setTitle("周会").setAttendees(attendees)
      .setGuests(Collections.singletonList(new WxCpMeeting.Guest().setArea("86").setPhoneNumber("000000")))
      .setSettings(new WxCpMeeting.Setting().setAllowUnmuteSelf(false).setMuteAll(true).setAutoRecordType("cloud")
        .setAttendeeJoinAutoRecord(true).setEnableInterpreter(false).setEnableEnroll(true).setEnableHostKey(true))
      .setReminders(new WxCpMeeting.Reminder().setIsRepeat(1).setRepeatType(1).setIsCustomRepeat(1)
        .setRepeatDayOfWeek(Arrays.asList(1, 2)).setRepeatInterval(1).setRepeatUntilType(1).setRepeatUntilCount(10));
    WxCpMeetingCreateResult result = service.createWithResult(meeting);
    assertEquals(body.get("admin_userid").getAsString(), "u1");
    assertEquals(body.get("invitees").toString(), "{\"userid\":[\"u1\",\"u2\"]}");
    assertFalse(body.has("attendees"));
    assertSame(meeting.getAttendees(), attendees);
    assertNull(meeting.getInvitees());
    assertEquals(body.getAsJsonArray("guests").get(0).getAsJsonObject().get("phone_number").getAsString(), "000000");
    JsonObject settings = body.getAsJsonObject("settings");
    assertFalse(settings.get("allow_unmute_self").getAsBoolean());
    assertTrue(settings.get("mute_all").getAsBoolean());
    assertTrue(settings.get("enable_enroll").getAsBoolean());
    assertEquals(settings.get("auto_record_type").getAsString(), "cloud");
    JsonObject reminders = body.getAsJsonObject("reminders");
    assertEquals(reminders.get("repeat_day_of_week").toString(), "[1,2]");
    assertEquals(reminders.get("repeat_until_type").getAsInt(), 1);
    assertEquals(reminders.get("repeat_until_count").getAsInt(), 10);
    assertEquals(result.getMeetingId(), "001");
    assertEquals(result.getMeetingCode(), "002");
    assertEquals(result.getMeetingLink(), "https://example.test/join");
    assertEquals(result.getExcessUsers(), Collections.singletonList("u2"));
    assertEquals(service.create(meeting), response);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresMeetingOrganizer() throws Exception {
    service.createWithResult(new WxCpMeeting().setTitle("test"));
  }

  @Test
  public void updatesOnlyRequestedMeetingInvitees() throws Exception {
    expect("/cgi-bin/meeting/update", "{\"errcode\":0,\"excess_users\":[\"u3\"]}");
    WxCpMeeting meeting = new WxCpMeeting().setMeetingId("01").setRemindTime(0).setAdminUserId("owner")
      .setAttendees(new WxCpMeeting.Attendees().setUserId(Collections.singletonList("u1")))
      .setInvitees(new WxCpMeeting.Attendees().setUserId(Arrays.asList("u2", "u3")));
    WxCpMeetingUpdateResult result = service.update(meeting);
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("remind_time").getAsInt(), 0);
    assertEquals(body.get("invitees").toString(), "{\"userid\":[\"u2\",\"u3\"]}");
    assertFalse(body.has("attendees"));
    assertFalse(body.has("admin_userid"));
    assertEquals(result.getExcessUsers()[0], "u3");
    service.update(meeting.setInvitees(null));
    assertEquals(body.get("invitees").toString(), "{\"userid\":[\"u1\"]}");
  }

  @Test
  public void cancelsSingleOccurrenceOrSeries() throws Exception {
    expect("/cgi-bin/meeting/cancel", "{\"errcode\":0}");
    service.cancel("01", "02");
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertEquals(body.get("sub_meetingid").getAsString(), "02");
    service.cancel("01");
    assertEquals(body.toString(), "{\"meetingid\":\"01\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void neverCancelsWholeSeriesForBlankOccurrence() throws Exception {
    service.cancel("01", " ");
  }

  @Test
  public void readsSeriesByCodeAndDoesNotResendAttendance() throws Exception {
    expect("/cgi-bin/meeting/get_info", "{\"meeting_code\":\"002\",\"meeting_type\":1,\"has_vote\":false,"
      + "\"current_sub_meetingid\":\"03\",\"has_more_sub_meeting\":1,\"remain_sub_meetings\":2,"
      + "\"attendees\":{\"member\":[{\"userid\":\"u\",\"total_join_count\":2}],"
      + "\"tmp_external_user\":[{\"tmp_external_userid\":\"tmp\",\"status\":1}]},"
      + "\"settings\":{\"need_password\":true,\"enable_doc_upload_permission\":false,"
      + "\"current_hosts\":{\"userid\":[\"u\"]},\"co_hosts\":{\"userid\":[\"v\"]}},"
      + "\"sub_meetings\":[{\"sub_meetingid\":\"03\",\"start_time\":4000000000,\"repeat_id\":\"004\"}],"
      + "\"sub_repeat_list\":[{\"repeat_id\":\"004\",\"repeat_day_of_month\":[1,3],\"repeat_until_type\":1}]}");
    WxCpMeeting result = service.getDetail(null, "002", "03");
    assertEquals(body.get("meeting_code").getAsString(), "002");
    assertEquals(body.get("sub_meetingid").getAsString(), "03");
    assertFalse(body.has("meetingid"));
    assertEquals(result.getAttendees().getMember().get(0).getTotalJoinCount().longValue(), 2L);
    assertEquals(result.getAttendees().getTmpExternalUser().get(0).getStatus().intValue(), 1);
    assertFalse(result.getHasVote());
    assertEquals(result.getCurrentSubMeetingId(), "03");
    assertEquals(result.getSubMeetings().get(0).getSubMeetingId(), "03");
    assertEquals(result.getSubMeetings().get(0).getStartTime().longValue(), 4000000000L);
    assertEquals(result.getSubMeetings().get(0).getRepeatId(), result.getSubRepeatList().get(0).getRepeatId());
    assertEquals(result.getSubRepeatList().get(0).getRepeatDayOfMonth(), Arrays.asList(1, 3));
    assertTrue(result.getSettings().getNeedPassword());
    assertEquals(result.getSettings().getCurrentHosts().getUserId().get(0), "u");
    assertEquals(result.getSettings().getCoHosts().getUserId().get(0), "v");
    service.getDetail("01");
    assertEquals(body.toString(), "{\"meetingid\":\"01\"}");
    service.getDetail("01", null, "03");
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertFalse(body.has("meeting_code"));
    expect("/cgi-bin/meeting/update", "{\"errcode\":0}");
    service.update(result.setMeetingId("01"));
    assertFalse(body.has("sub_meetings"));
    assertFalse(body.has("meeting_code"));
    assertFalse(body.has("invitees"));
    assertFalse(body.has("attendees"));
    assertFalse(body.getAsJsonObject("settings").has("current_hosts"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsAmbiguousMeetingQuery() throws Exception {
    service.getDetail("01", "002", null);
  }

  @Test
  public void pagesUserMeetingsUntilCursorIsAbsent() throws Exception {
    expect("/cgi-bin/meeting/get_user_meetingid", "{\"meetingid_list\":[\"001\",\"002\"],\"next_cursor\":\"next\"}");
    WxCpUserMeetingIdResult page = service.getUserMeetingIds("u", null, null, null, null);
    assertEquals(body.toString(), "{\"userid\":\"u\"}");
    assertEquals(page.getMeetingIdList(), new String[]{"001", "002"});
    expect("/cgi-bin/meeting/get_user_meetingid", "{\"meetingid_list\":[]}");
    WxCpUserMeetingIdResult last = service.getUserMeetingIds("u", page.getNextCursor(), 100, 4000000000L, 4000000001L);
    assertEquals(body.get("cursor").getAsString(), "next");
    assertEquals(body.get("limit").getAsInt(), 100);
    assertEquals(body.get("begin_time").getAsLong(), 4000000000L);
    assertEquals(body.get("end_time").getAsLong(), 4000000001L);
    assertNull(last.getNextCursor());
    assertEquals(last.getMeetingIdList().length, 0);
  }

  @Test
  public void submitVipAssignmentWithInvalidUser() throws Exception {
    expect("/cgi-bin/meeting/vip/submit_batch_add_job", "{\"jobid\":\"0001\",\"invalid_userid_list\":[\"u2\"]}");
    WxCpMeetingVipJob job = service.submitVipAssignment(Arrays.asList("u1", "u2"));
    assertEquals(body.get("userid_list").toString(), "[\"u1\",\"u2\"]");
    assertEquals(job.getJobId(), "0001");
    assertEquals(job.getInvalidUserIdList(), Collections.singletonList("u2"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void submitVipAssignmentChecksBatchSize() throws Exception {
    service.submitVipAssignment(Collections.nCopies(101, "u"));
  }

  @Test
  public void getVipAssignmentResultBySubmittedJobId() throws Exception {
    expect("/cgi-bin/meeting/vip/submit_batch_add_job", "{\"jobid\":\"0001\"}");
    WxCpMeetingVipJob job = service.submitVipAssignment(Arrays.asList("u1", "u2"));
    expect("/cgi-bin/meeting/vip/batch_add_job_result", "{\"job_result\":{\"succ_userid_list\":[\"u1\"],\"fail_userid_list\":[\"u2\"]}}");
    WxCpMeetingVipJobResult result = service.getVipAssignmentResult(job.getJobId());
    assertEquals(body.toString(), "{\"jobid\":\"0001\"}");
    assertEquals(result.getJobResult().getSuccUserIdList(), Collections.singletonList("u1"));
    assertEquals(result.getJobResult().getFailUserIdList(), Collections.singletonList("u2"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getVipAssignmentResultRejectsBlankJobId() throws Exception {
    service.getVipAssignmentResult(" ");
  }

  @Test
  public void submitVipRevocationWithInvalidUser() throws Exception {
    expect("/cgi-bin/meeting/vip/submit_batch_del_job", "{\"jobid\":\"0001\",\"invalid_userid_list\":[\"u2\"]}");
    WxCpMeetingVipJob job = service.submitVipRevocation(Arrays.asList("u1", "u2"));
    assertEquals(body.get("userid_list").toString(), "[\"u1\",\"u2\"]");
    assertEquals(job.getJobId(), "0001");
    assertEquals(job.getInvalidUserIdList(), Collections.singletonList("u2"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void submitVipRevocationChecksBatchSize() throws Exception {
    service.submitVipRevocation(Collections.nCopies(101, "u"));
  }

  @Test
  public void getVipRevocationResultBySubmittedJobId() throws Exception {
    expect("/cgi-bin/meeting/vip/submit_batch_del_job", "{\"jobid\":\"0001\"}");
    WxCpMeetingVipJob job = service.submitVipRevocation(Arrays.asList("u1", "u2"));
    expect("/cgi-bin/meeting/vip/batch_del_job_result", "{\"job_result\":{\"succ_userid_list\":[\"u1\"],\"fail_userid_list\":[\"u2\"]}}");
    WxCpMeetingVipJobResult result = service.getVipRevocationResult(job.getJobId());
    assertEquals(body.toString(), "{\"jobid\":\"0001\"}");
    assertEquals(result.getJobResult().getSuccUserIdList(), Collections.singletonList("u1"));
    assertEquals(result.getJobResult().getFailUserIdList(), Collections.singletonList("u2"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getVipRevocationResultRejectsBlankJobId() throws Exception {
    service.getVipRevocationResult(" ");
  }

  @Test
  public void usesVipCursorEvenWhenFirstPageIsShort() throws Exception {
    expect("/cgi-bin/meeting/vip/list", "{\"has_more\":true,\"next_cursor\":\"next\",\"userid_list\":[\"u1\"]}");
    WxCpMeetingVipUsers first = service.listVipUsers(null, null);
    assertEquals(body.toString(), "{}");
    assertTrue(first.getHasMore());
    assertEquals(first.getUserIdList(), Collections.singletonList("u1"));
    expect("/cgi-bin/meeting/vip/list", "{\"has_more\":false,\"userid_list\":[]}");
    assertFalse(service.listVipUsers(first.getNextCursor(), 200).getHasMore());
    assertEquals(body.get("cursor").getAsString(), "next");
    assertEquals(body.get("limit").getAsInt(), 200);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksMeetingVipPageSize() throws Exception {
    service.listVipUsers(null, 201);
  }

  @Test
  public void readsMeetingStartFailures() throws Exception {
    expect("/cgi-bin/meeting/statistics/get_start_list", "{\"has_more\":true,\"next_cursor\":\"next\","
      + "\"meeting_list\":[{\"userid\":\"u1\",\"start_time\":4000000000}]}");
    WxCpMeetingStartRecords result = service.getStartRecords(2, 4000000000L, 4000000000L + 30 * 86400L, "page", 1000);
    assertEquals(body.get("type").getAsInt(), 2);
    assertEquals(body.get("begin_time").getAsLong(), 4000000000L);
    assertEquals(body.get("end_time").getAsLong(), 4000000000L + 30 * 86400L);
    assertEquals(body.get("cursor").getAsString(), "page");
    assertEquals(body.get("limit").getAsInt(), 1000);
    assertEquals(result.getNextCursor(), "next");
    assertTrue(result.getHasMore());
    assertEquals(result.getMeetingList().get(0).getUserId(), "u1");
    assertEquals(result.getMeetingList().get(0).getStartTime().longValue(), 4000000000L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksMeetingStartInterval() throws Exception {
    service.getStartRecords(1, 0, 30 * 86400L + 1, null, null);
  }
}
