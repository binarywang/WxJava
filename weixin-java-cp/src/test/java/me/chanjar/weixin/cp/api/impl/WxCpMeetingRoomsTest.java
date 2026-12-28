package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingMraAddress;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomCall;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomConfig;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomControllers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomDevices;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomInfo;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomInventory;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomResponse;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRooms;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingRoomsTest extends WxCpMeetingTestBase {

  @Test
  public void bookRooms() throws Exception {
    expect("/cgi-bin/meeting/rooms/book",
      "{\"meeting_room_list\":[{\"meeting_room_id\":\"01\",\"meeting_room_name\":\"一厅\","
      + "\"meeting_room_location\":\"二层\"}]}");
    WxCpMeetingRooms result = service.bookRooms("m", Arrays.asList("01", "02"), false);
    assertBody("{\"meetingid\":\"m\",\"meeting_room_id_list\":[\"01\",\"02\"],\"subject_visible\":false}");
    WxCpMeetingRooms.Room room = result.getMeetingRoomList().get(0);
    assertEquals(room.getMeetingRoomId(), "01");
    assertEquals(room.getMeetingRoomName(), "一厅");
    assertEquals(room.getMeetingRoomLocation(), "二层");
    service.bookRooms("m", Collections.singletonList("01"), null);
    assertFalse(body.has("subject_visible"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void bookRoomsRejectsInvalidInput() throws Exception {
    service.bookRooms("m", Collections.emptyList(), null);
  }

  @Test
  public void releaseRooms() throws Exception {
    expect("/cgi-bin/meeting/rooms/release", "{\"errcode\":0}");
    service.releaseRooms("m", Arrays.asList("01", "02"));
    assertBody("{\"meetingid\":\"m\",\"meeting_room_id_list\":[\"01\",\"02\"]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void releaseRoomsRejectsInvalidInput() throws Exception {
    service.releaseRooms("m", Arrays.asList("01", " "));
  }

  @Test
  public void listRooms() throws Exception {
    expect("/cgi-bin/meeting/rooms/list", "{\"has_more\":true,\"next_cursor\":\"next\","
      + "\"meeting_room_list\":[{\"meeting_room_id\":\"01\",\"meeting_room_name\":\"一厅\","
      + "\"meeting_room_location\":\"二层\",\"account_type\":1,\"active_code\":\"sample\","
      + "\"participant_number\":50,\"meeting_room_status\":2,\"scheduled_status\":1,"
      + "\"is_allow_call\":false}]}");
    WxCpMeetingRooms result = service.listRooms("厅", "page", 50);
    assertBody("{\"meeting_room_name\":\"厅\",\"cursor\":\"page\",\"limit\":50}");
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next");
    WxCpMeetingRooms.Room room = result.getMeetingRoomList().get(0);
    assertEquals(room.getMeetingRoomStatus().intValue(), 2);
    assertEquals(room.getParticipantNumber().longValue(), 50L);
    assertFalse(room.getIsAllowCall());
    service.listRooms(null, null, null);
    assertBody("{}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listRoomsRejectsInvalidInput() throws Exception {
    service.listRooms(null, null, 51);
  }

  @Test
  public void getRoomInfo() throws Exception {
    expect("/cgi-bin/meeting/rooms/get_info",
      "{\"basic_info\":{\"rooms_id_list\":[\"02\",\"03\"],\"meeting_room_name\":\"厅\","
      + "\"desc\":\"dGVzdA==\",\"floor\":\"05\"},\"account_info\":{\"account_type\":2,"
      + "\"valid_period\":\"-\"},\"hardware_info\":{\"sn\":\"test\",\"cpu_usage\":\"5%\","
      + "\"enable_video_mirror\":false,\"meeting_room_status\":2},"
      + "\"pmi_info\":{\"pmi_code\":\"004\"},\"is_allow_call\":true,\"scheduled_status\":1,"
      + "\"monitor_status\":0}");
    WxCpMeetingRoomInfo result = service.getRoomInfo("01");
    assertBody("{\"meeting_room_id\":\"01\"}");
    assertEquals(result.getBasicInfo().getRoomsIdList(), Arrays.asList("02", "03"));
    assertEquals(result.getBasicInfo().getDesc(), "dGVzdA==");
    assertEquals(result.getAccountInfo().getValidPeriod(), "-");
    assertEquals(result.getHardwareInfo().getCpuUsage(), "5%");
    assertFalse(result.getHardwareInfo().getEnableVideoMirror());
    assertEquals(result.getPmiInfo().getPmiCode(), "004");
    assertTrue(result.getIsAllowCall());
    assertEquals(result.getMonitorStatus().intValue(), 0);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getRoomInfoRejectsInvalidInput() throws Exception {
    service.getRoomInfo(" ");
  }

  @Test
  public void getRoomConfig() throws Exception {
    expect("/cgi-bin/meeting/rooms/get_config",
      "{\"meeting_settings\":{\"water_mark\":0,\"auto_response\":2,\"caption\":true,"
      + "\"room_pmi\":false,\"room_notification\":false},"
      + "\"record_settings\":{\"share_record\":3,\"download_record\":false}}");
    WxCpMeetingRoomConfig result = service.getRoomConfig("01");
    assertBody("{\"meeting_room_id\":\"01\"}");
    assertEquals(result.getMeetingSettings().getWaterMark().intValue(), 0);
    assertFalse(result.getMeetingSettings().getRoomPmi());
    assertTrue(result.getMeetingSettings().getCaption());
    assertEquals(result.getRecordSettings().getShareRecord().intValue(), 3);
    assertFalse(result.getRecordSettings().getDownloadRecord());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getRoomConfigRejectsInvalidInput() throws Exception {
    service.getRoomConfig(null);
  }

  @Test
  public void listRoomDevices() throws Exception {
    expect("/cgi-bin/meeting/rooms/list_devices",
      "{\"has_more\":false,\"device_info_list\":[{\"meeting_room_id\":\"01\","
      + "\"meeting_room_name\":\"一厅\",\"meeting_room_location\":\"二层\",\"rooms_id\":\"02\","
      + "\"device_model\":\"screen\",\"device_monitor_info\":{\"camera_status\":false,"
      + "\"microphone_status\":true,\"speaker_status\":true}}]}");
    WxCpMeetingRoomDevices result = service.listRoomDevices("厅", null, 20);
    assertBody("{\"meeting_room_name\":\"厅\",\"limit\":20}");
    WxCpMeetingRoomDevices.Device device = result.getDeviceInfoList().get(0);
    assertEquals(device.getMeetingRoomId(), "01");
    assertEquals(device.getRoomsId(), "02");
    assertFalse(device.getDeviceMonitorInfo().getCameraStatus());
    assertTrue(device.getDeviceMonitorInfo().getMicrophoneStatus());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listRoomDevicesRejectsInvalidInput() throws Exception {
    service.listRoomDevices(null, null, 0);
  }

  @Test
  public void listRoomControllers() throws Exception {
    expect("/cgi-bin/meeting/rooms/list_controllers", "{\"has_more\":true,\"next_cursor\":\"next\","
      + "\"controller_info_list\":[{\"rooms_id\":\"02\",\"controller_name\":\"panel\","
      + "\"manufacture_name\":\"vendor\",\"framework_version\":\"1.0\",\"status\":\"0\","
      + "\"mem_usage\":\"12%\"}]}");
    WxCpMeetingRoomControllers result = service.listRoomControllers("pan", "page", 20);
    assertBody("{\"controller_name\":\"pan\",\"cursor\":\"page\",\"limit\":20}");
    WxCpMeetingRoomControllers.Controller item = result.getControllerInfoList().get(0);
    assertEquals(item.getRoomsId(), "02");
    assertEquals(item.getManufactureName(), "vendor");
    assertEquals(item.getStatus(), "0");
    assertEquals(item.getFrameworkVersion(), "1.0");
    assertEquals(item.getMemUsage(), "12%");
    assertEquals(result.getNextCursor(), "next");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listRoomControllersRejectsInvalidInput() throws Exception {
    service.listRoomControllers(null, "page", 51);
  }

  @Test
  public void getRoomInventory() throws Exception {
    expect("/cgi-bin/meeting/rooms/get_inventory",
      "{\"normal_count\":10,\"special_count\":20,\"normal_used_count\":3,"
      + "\"special_used_count\":4,\"normal_expired_count\":0,\"special_expired_count\":2}");
    WxCpMeetingRoomInventory result = service.getRoomInventory();
    assertBody("{}");
    assertEquals(result.getNormalCount().longValue(), 10L);
    assertEquals(result.getSpecialCount().longValue(), 20L);
    assertEquals(result.getNormalUsedCount().longValue(), 3L);
    assertEquals(result.getSpecialUsedCount().longValue(), 4L);
    assertEquals(result.getNormalExpiredCount().longValue(), 0L);
    assertEquals(result.getSpecialExpiredCount().longValue(), 2L);
  }

  @Test
  public void callRoom() throws Exception {
    expect("/cgi-bin/meeting/rooms/call", "{\"invite_id\":\"0002\"}");
    WxCpMeetingMraAddress address = new WxCpMeetingMraAddress().setProtocol(1).setDialString("room@example.test");
    WxCpMeetingRoomCall result = service.callRoom("m", null, address);
    assertBody("{\"meetingid\":\"m\",\"mra_address\":{\"protocol\":1,\"dial_string\":\"room@example.test\"}}");
    assertEquals(result.getInviteId(), "0002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void callRoomRejectsInvalidInput() throws Exception {
    service.callRoom("m", "01", new WxCpMeetingMraAddress());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsIncompleteMraAddress() throws Exception {
    service.callRoom("m", null, new WxCpMeetingMraAddress().setProtocol(2));
  }

  @Test
  public void cancelRoomCall() throws Exception {
    expect("/cgi-bin/meeting/rooms/call", "{\"invite_id\":\"invitation\"}");
    String inviteId = service.callRoom("m", "01", null).getInviteId();
    assertBody("{\"meetingid\":\"m\",\"meeting_room_id\":\"01\"}");
    expect("/cgi-bin/meeting/rooms/cancel_call", "{\"errcode\":0}");
    service.cancelRoomCall("m", inviteId, "01", null);
    assertBody("{\"meetingid\":\"m\",\"invite_id\":\"invitation\",\"meeting_room_id\":\"01\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void cancelRoomCallRejectsInvalidInput() throws Exception {
    service.cancelRoomCall("m", " ", "01", null);
  }

  @Test
  public void cancelRoomCallWithMra() throws Exception {
    expect("/cgi-bin/meeting/rooms/cancel_call", "{\"errcode\":0}");
    WxCpMeetingMraAddress address = new WxCpMeetingMraAddress().setProtocol(1).setDialString("room@example.test");
    service.cancelRoomCall("m", "i", null, address);
    assertBody("{\"meetingid\":\"m\",\"invite_id\":\"i\",\"mra_address\":{\"protocol\":1,"
      + "\"dial_string\":\"room@example.test\"}}");
  }

  @Test
  public void getRoomResponse() throws Exception {
    expect("/cgi-bin/meeting/rooms/get_response_status",
      "{\"status\":0,\"response_time\":\"2026-01-01 10:00:00\"}");
    WxCpMeetingMraAddress address = new WxCpMeetingMraAddress().setProtocol(1).setDialString("room@example.test");
    WxCpMeetingRoomResponse result = service.getRoomResponse("m", null, address);
    assertBody("{\"meetingid\":\"m\",\"mra_address\":{\"protocol\":1,\"dial_string\":\"room@example.test\"}}");
    assertEquals(result.getStatus().intValue(), 0);
    assertEquals(result.getResponseTime(), "2026-01-01 10:00:00");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getRoomResponseRejectsInvalidInput() throws Exception {
    service.getRoomResponse("m", null, null);
  }
}
