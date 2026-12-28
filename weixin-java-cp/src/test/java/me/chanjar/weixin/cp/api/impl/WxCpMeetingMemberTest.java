package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeeting;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingDeviceStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingGuests;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingWaitingRoomUsers;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingMemberTest extends WxCpMeetingTestBase {

  @Test
  public void getWaitingRoomUsers() throws Exception {
    expect("/cgi-bin/meeting/waitingroom/get_current_user_list",
      "{\"has_more\":true,\"next_cursor\":\"next\",\"user_list\":[{\"userid\":\"u1\","
      + "\"tmp_openid\":\"t\",\"instance_id\":2,\"customer_data\":\"001\"}]}");
    WxCpMeetingWaitingRoomUsers result = service.getWaitingRoomUsers("01", "page", 50);
    assertBody("{\"meetingid\":\"01\",\"cursor\":\"page\",\"limit\":50}");
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next");
    WxCpMeetingWaitingRoomUsers.User user = result.getUserList().get(0);
    assertEquals(user.getUserId(), "u1");
    assertEquals(user.getTmpOpenId(), "t");
    assertEquals(user.getInstanceId().intValue(), 2);
    assertEquals(user.getCustomerData(), "001");
    assertNull(user.getJoinTime());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getWaitingRoomUsersRejectsInvalidInput() throws Exception {
    service.getWaitingRoomUsers("01", null, 51);
  }

  @Test
  public void getWaitingRoomHistory() throws Exception {
    expect("/cgi-bin/meeting/waitingroom/get_user_list",
      "{\"has_more\":false,\"user_list\":[{\"tmp_openid\":\"t\",\"instance_id\":0,"
      + "\"join_time\":1700000000123,\"quit_time\":1700000000999}]}");
    WxCpMeetingWaitingRoomUsers result = service.getWaitingRoomHistory("02", null, null);
    assertBody("{\"meetingid\":\"02\"}");
    assertFalse(result.getHasMore());
    WxCpMeetingWaitingRoomUsers.User user = result.getUserList().get(0);
    assertEquals(user.getJoinTime().longValue(), 1700000000123L);
    assertEquals(user.getQuitTime().longValue(), 1700000000999L);
    assertNull(user.getCustomerData());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getWaitingRoomHistoryRejectsInvalidInput() throws Exception {
    service.getWaitingRoomHistory("02", null, 0);
  }

  @Test
  public void checkDevicesInMeeting() throws Exception {
    expect("/cgi-bin/meeting/check_device_in_meeting",
      "{\"result_list\":[{\"meetingid\":\"02\",\"instance_id\":0}]}");
    WxCpMeetingDeviceStatus result = service.checkDevicesInMeeting("u", Arrays.asList("01", "02"), Arrays.asList(0, 2));
    assertBody("{\"userid\":\"u\",\"meetingid_list\":[\"01\",\"02\"],\"instance_id_list\":[0,2]}");
    assertEquals(result.getResultList().get(0).getMeetingId(), "02");
    assertEquals(result.getResultList().get(0).getInstanceId().intValue(), 0);
    service.checkDevicesInMeeting("u", Collections.singletonList("02"), null);
    assertBody("{\"userid\":\"u\",\"meetingid_list\":[\"02\"]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checkDevicesInMeetingRejectsInvalidInput() throws Exception {
    service.checkDevicesInMeeting("u", Collections.singletonList(" "), null);
  }

  @Test
  public void getGuests() throws Exception {
    expect("/cgi-bin/meeting/get_guests",
      "{\"meetingid\":\"01\",\"meeting_code\":\"002\",\"title\":\"讨论\",\"guests\":[{\"area\":\"86\","
      + "\"phone_number\":\"00000\",\"guest_name\":\"嘉宾\"}]}");
    WxCpMeetingGuests result = service.getGuests("01");
    assertBody("{\"meetingid\":\"01\"}");
    assertEquals(result.getMeetingCode(), "002");
    assertEquals(result.getTitle(), "讨论");
    assertEquals(result.getGuests().get(0).getPhoneNumber(), "00000");
    assertEquals(result.getGuests().get(0).getGuestName(), "嘉宾");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getGuestsRejectsInvalidInput() throws Exception {
    service.getGuests(" ");
  }

  @Test
  public void setGuests() throws Exception {
    expect("/cgi-bin/meeting/set_guests", "{\"errcode\":0}");
    WxCpMeeting.Guest guest = new WxCpMeeting.Guest().setArea("86").setPhoneNumber("00000");
    service.setGuests("01", Collections.singletonList(guest));
    assertBody("{\"meetingid\":\"01\",\"guests\":[{\"area\":\"86\",\"phone_number\":\"00000\"}]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setGuestsRejectsInvalidInput() throws Exception {
    service.setGuests("01", Collections.singletonList(new WxCpMeeting.Guest().setPhoneNumber("00000")));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksGuestNameLength() throws Exception {
    service.setGuests("01", Collections.singletonList(new WxCpMeeting.Guest()
      .setArea("86").setPhoneNumber("00000").setGuestName("12345678901234567")));
  }
}
