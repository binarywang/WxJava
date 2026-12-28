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
}
