package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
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
}
