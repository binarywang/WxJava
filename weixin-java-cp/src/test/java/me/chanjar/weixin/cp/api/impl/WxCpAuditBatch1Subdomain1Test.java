package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupAppShareInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupCorp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldData;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldDataResp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldInfoResp;
import me.chanjar.weixin.cp.bean.hr.WxCpHrEmployeeFieldValue;
import me.chanjar.weixin.cp.bean.hr.WxCpHrGetStaffInfoRequest;
import me.chanjar.weixin.cp.bean.hr.WxCpHrUpdateStaffInfoRequest;
import me.chanjar.weixin.cp.bean.hr.WxCpHrUpdateStaffInfoResp;
import me.chanjar.weixin.cp.bean.msgaudit.WxCpAgreeInfo;
import me.chanjar.weixin.cp.bean.msgaudit.WxCpCheckAgreeRequest;
import me.chanjar.weixin.cp.bean.msgaudit.WxCpGroupChat;
import me.chanjar.weixin.cp.bean.oa.meetingroom.WxCpOaMeetingRoom;
import me.chanjar.weixin.cp.bean.oa.meetingroom.WxCpOaMeetingRoomBookByMeetingRequest;
import me.chanjar.weixin.cp.bean.oa.meetingroom.WxCpOaMeetingRoomBookingInfoByBookingIdRequest;
import me.chanjar.weixin.cp.bean.oa.meetingroom.WxCpOaMeetingRoomBookingInfoByBookingIdResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 第一批企业微信路径审计子域1（人事花名册、企业互联、会议室、会话存档）离线单元测试.
 */
public class WxCpAuditBatch1Subdomain1Test {
  private WxCpService cpService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
  }

  @Test
  public void testHrGetFieldsUsesGetAndSupportsFieldIdAlternate() throws Exception {
    WxCpHrServiceImpl service = new WxCpHrServiceImpl(cpService);
    when(cpService.get(eq("https://api.test/cgi-bin/hr/get_fields"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"group_list\":[{\"group_id\":1001,\"group_name\":\"个人信息\","
        + "\"field_list\":[{\"field_id\":11001,\"field_name\":\"姓名\",\"field_type\":1,\"value_type\":1,\"is_must\":true}]}]}");

    WxCpHrEmployeeFieldInfoResp resp = service.getFieldInfo();
    assertNotNull(resp);
    assertEquals(resp.getGroupList().get(0).getFieldList().get(0).getFieldId(), Integer.valueOf(11001));
    verify(cpService).get("https://api.test/cgi-bin/hr/get_fields", null);
  }

  @Test
  public void testHrGetEmployeeFieldInfoAndFileValueAndRedaction() throws Exception {
    WxCpHrServiceImpl service = new WxCpHrServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/hr/get_staff_info"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"field_info\":["
        + "{\"fieldid\":11003,\"sub_idx\":0,\"result\":1,\"value_type\":5,\"value_mobile\":{\"value_country_code\":\"86\",\"value_mobile\":\"13800138000\"}},"
        + "{\"fieldid\":19001,\"sub_idx\":0,\"result\":1,\"value_type\":6,\"value_file\":{\"media_id\":[\"MEDIA_1\"]}}"
        + "]}");

    WxCpHrEmployeeFieldDataResp resp = service.getEmployeeFieldInfo("zhangsan", Collections.singletonList("11003"));
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/hr/get_staff_info"), bodyCaptor.capture());

    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("userid").getAsString(), "zhangsan");
    assertFalse(sent.get("get_all").getAsBoolean());
    assertEquals(sent.getAsJsonArray("fieldids").get(0).getAsJsonObject().get("fieldid").getAsInt(), 11003);

    assertEquals(resp.getFieldInfoList().get(1).getValueFile().getMediaIds().get(0), "MEDIA_1");
    assertFalse(resp.toString().contains("13800138000"));
    assertFalse(resp.getFieldInfoList().get(0).toString().contains("13800138000"));
    assertFalse(resp.getFieldInfoList().get(0).getValueMobile().toString().contains("13800138000"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testHrGetEmployeeFieldInfoRequiresFieldIdsWhenNotGetAll() throws Exception {
    new WxCpHrServiceImpl(cpService).getEmployeeFieldInfo("zhangsan", false, Collections.<String>emptyList());
  }

  @Test
  public void testHrGetAndUpdateWithTypedRequests() throws Exception {
    WxCpHrServiceImpl service = new WxCpHrServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/hr/get_staff_info"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"field_info\":[]}");
    when(cpService.post(eq("https://api.test/cgi-bin/hr/update_staff_info"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"update_results\":[{\"fieldid\":11020,\"sub_idx\":0,\"result\":1}],"
        + "\"insert_result\":[{\"group_type\":1,\"idx\":0,\"result\":1}]}");

    WxCpHrGetStaffInfoRequest getReq = WxCpHrGetStaffInfoRequest.builder()
      .userid("lisi")
      .getAll(false)
      .fieldIds(Collections.singletonList(WxCpHrGetStaffInfoRequest.FieldIdItem.builder().fieldId(14001).subIdx(1).build()))
      .build();
    assertFalse(getReq.toString().contains("lisi"));
    service.getEmployeeFieldInfo(getReq);

    WxCpHrEmployeeFieldData.FieldItem legacyItem = new WxCpHrEmployeeFieldData.FieldItem();
    legacyItem.setFieldId(11020);
    WxCpHrEmployeeFieldValue legacyVal = new WxCpHrEmployeeFieldValue();
    legacyVal.setTextValue("secret-val");
    legacyItem.setFieldValue(legacyVal);
    assertFalse(legacyItem.toString().contains("secret-val"));
    service.updateEmployeeFieldInfo("lisi", Collections.singletonList(legacyItem));

    ArgumentCaptor<String> legacyBody = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/hr/update_staff_info"), legacyBody.capture());
    assertTrue(GsonParser.parse(legacyBody.getValue()).has("update_items"));

    WxCpHrUpdateStaffInfoRequest updateReq = WxCpHrUpdateStaffInfoRequest.builder()
      .userid("lisi")
      .updateItems(Collections.singletonList(WxCpHrUpdateStaffInfoRequest.FieldUpdateItem.builder()
        .fieldId(11020).subIdx(0).valueString("new-val").build()))
      .build();
    assertFalse(updateReq.toString().contains("lisi"));
    WxCpHrUpdateStaffInfoResp updateResp = service.updateEmployeeFieldInfo(updateReq);
    assertEquals(updateResp.getUpdateResults().get(0).getResult(), Integer.valueOf(1));
    assertEquals(updateResp.getInsertResults().get(0).getGroupType(), Integer.valueOf(1));
  }

  @Test
  public void testHrSanitizesException() throws Exception {
    WxCpHrServiceImpl service = new WxCpHrServiceImpl(cpService);
    when(cpService.get(eq("https://api.test/cgi-bin/hr/get_fields"), isNull()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40013).errorMsg("secret-hr-err").build()));
    try {
      service.getFieldInfo();
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40013);
      assertFalse(e.getMessage().contains("secret-hr-err"));
    }
  }

  @Test
  public void testCorpGroupListAppShareInfoPaginationAndNullFilter() throws Exception {
    WxCpCorpGroupServiceImpl service = new WxCpCorpGroupServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/corpgroup/corp/list_app_share_info"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"ending\":0,\"next_cursor\":\"c2\","
        + "\"corp_list\":[{\"corpid\":\"ww123\",\"corp_name\":\"测试下级\",\"agentid\":1001}]}");

    WxCpCorpGroupAppShareInfoResult result = service.listAppShareInfoResult(100001L, null, null, 20, null);
    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/corpgroup/corp/list_app_share_info"), captor.capture());

    JsonObject body = GsonParser.parse(captor.getValue());
    assertFalse(body.has("corpid"));
    assertFalse(body.has("business_type"));
    assertFalse(body.has("cursor"));
    assertEquals(body.get("agentid").getAsLong(), 100001L);
    assertEquals(result.getEnding(), Integer.valueOf(0));
    assertEquals(result.getNextCursor(), "c2");
    assertFalse(result.toString().contains("ww123"));

    List<WxCpCorpGroupCorp> list = service.listAppShareInfo(100001L, 0, null, null, null);
    assertEquals(list.size(), 1);
    assertFalse(list.get(0).toString().contains("ww123"));
  }

  @Test
  public void testMeetingRoomRangePathFixMasterBookingIdAndSerializable() throws Exception {
    assertEquals(WxCpApiPathConsts.Oa.MEETINGROOM_BOOK_BY_MEETING, "/cgi-bin/oa/meetingroom/book_by_meeting");

    WxCpOaMeetingRoom compatRoom = new WxCpOaMeetingRoom(1, "RoomA", 10, "深圳", "腾讯大厦", "18F",
      Arrays.asList(1, 2), new WxCpOaMeetingRoom.Coordinate("22.5", "113.9"), 0);
    compatRoom.setRange(WxCpOaMeetingRoom.Range.builder()
      .userList(Collections.singletonList("zhangsan"))
      .departmentList(Collections.singletonList(1))
      .build());
    assertTrue(compatRoom.toJson().contains("\"range\""));
    assertFalse(compatRoom.toString().contains("zhangsan"));

    WxCpOaMeetingRoomServiceImpl service = new WxCpOaMeetingRoomServiceImpl(cpService);
    when(cpService.post(eq("https://api.test/cgi-bin/oa/meetingroom/list"), any(JsonObject.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    assertTrue(service.listMeetingRoom(null).isEmpty());

    when(cpService.post(eq("https://api.test/cgi-bin/oa/meetingroom/book_by_meeting"), any(ToJson.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"booking_id\":\"bk1\",\"conflict_date\":[1672502400]}");
    assertEquals(service.bookingMeetingRoomByMeeting(new WxCpOaMeetingRoomBookByMeetingRequest()).getConflict_date().get(0),
      Integer.valueOf(1672502400));

    when(cpService.post(eq("https://api.test/cgi-bin/oa/meetingroom/bookinfo/get"), any(ToJson.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"meetingroom_id\":1,\"schedule\":{\"booking_id\":\"bk1\","
        + "\"master_booking_id\":\"mbk1\",\"booker\":\"secret_user\",\"status\":0}}");
    WxCpOaMeetingRoomBookingInfoByBookingIdResult info = service.getBookingInfoByBookingId(
      new WxCpOaMeetingRoomBookingInfoByBookingIdRequest());
    assertEquals(info.getSchedule().getMasterBookingId(), "mbk1");
    assertTrue(info.getSchedule() instanceof Serializable);
    assertFalse(info.toString().contains("secret_user"));
    assertFalse(info.getSchedule().toString().contains("secret_user"));
  }

  @Test
  public void testMsgAuditCheckRoomAgreeValidationAndRedaction() throws Exception {
    WxCpMsgAuditServiceImpl service = new WxCpMsgAuditServiceImpl(cpService);
    when(cpService.postForMsgAudit(eq("https://api.test/cgi-bin/msgaudit/check_room_agree"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"agreeinfo\":[{\"status_change_time\":1562766651,"
        + "\"exteranalopenid\":\"ext_secret\",\"agree_status\":\"Agree\"}]}");

    WxCpAgreeInfo agreeInfo = service.checkRoomAgree("wr_room_1");
    assertEquals(agreeInfo.getAgreeInfo().get(0).getAgreeStatus(), "Agree");
    assertFalse(agreeInfo.toString().contains("ext_secret"));
    assertFalse(agreeInfo.getAgreeInfo().get(0).toString().contains("ext_secret"));

    WxCpGroupChat chat = WxCpGroupChat.fromJson("{\"roomname\":\"群1\",\"creator\":\"user_secret\","
      + "\"members\":[{\"memberid\":\"mem_secret\",\"jointime\":1592361605}]}");
    assertFalse(chat.toString().contains("user_secret"));
    assertFalse(chat.getMembers().get(0).toString().contains("mem_secret"));

    List<WxCpCheckAgreeRequest.Info> tooMany = new ArrayList<>();
    for (int i = 0; i < 101; i++) {
      WxCpCheckAgreeRequest.Info item = new WxCpCheckAgreeRequest.Info();
      item.setUserid("u" + i);
      item.setExteranalOpenId("e" + i);
      tooMany.add(item);
    }
    try {
      service.checkSingleAgree(WxCpCheckAgreeRequest.builder().info(tooMany).build());
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
      // expected
    }
  }
}
