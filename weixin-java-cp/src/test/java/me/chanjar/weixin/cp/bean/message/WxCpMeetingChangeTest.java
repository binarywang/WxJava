package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

public class WxCpMeetingChangeTest {
  private WxCpXmlMessage parse(String changeType, String fields) {
    String xml = "<xml><ToUserName>corp</ToUserName><FromUserName>member</FromUserName>"
      + "<CreateTime>1668831860</CreateTime><MsgType>event</MsgType><Event><![CDATA[meeting_change]]></Event>"
      + "<ChangeType><![CDATA[" + changeType + "]]></ChangeType>"
      + "<MeetingId><![CDATA[0007]]></MeetingId>" + fields + "</xml>";
    return WxCpXmlMessage.fromXml(xml, "app");
  }

  @DataProvider
  public Object[][] meetingChanges() {
    return new Object[][]{
      {"stop_recording", WxCpConsts.MeetingChangeType.STOP_RECORDING},
      {"recording_complete", WxCpConsts.MeetingChangeType.RECORDING_COMPLETE},
      {"meeting_room_response", WxCpConsts.MeetingChangeType.MEETING_ROOM_RESPONSE},
      {"modify_meeting", WxCpConsts.MeetingChangeType.MODIFY_MEETING},
      {"cancel_meeting", WxCpConsts.MeetingChangeType.CANCEL_MEETING},
      {"meeting_start", WxCpConsts.MeetingChangeType.MEETING_START},
      {"meeting_end", WxCpConsts.MeetingChangeType.MEETING_END},
      {"meeting_mute_all", WxCpConsts.MeetingChangeType.MEETING_MUTE_ALL},
      {"meeting_unmute_all", WxCpConsts.MeetingChangeType.MEETING_UNMUTE_ALL},
      {"join_meeting", WxCpConsts.MeetingChangeType.JOIN_MEETING},
      {"quit_meeting", WxCpConsts.MeetingChangeType.QUIT_MEETING},
      {"join_meeting_before_host", WxCpConsts.MeetingChangeType.JOIN_MEETING_BEFORE_HOST},
      {"join_waiting_room", WxCpConsts.MeetingChangeType.JOIN_WAITING_ROOM},
      {"quit_waiting_room", WxCpConsts.MeetingChangeType.QUIT_WAITING_ROOM},
      {"join_from_meeting_room", WxCpConsts.MeetingChangeType.JOIN_FROM_MEETING_ROOM},
      {"move_to_waiting_room", WxCpConsts.MeetingChangeType.MOVE_TO_WAITING_ROOM},
      {"open_screen_share", WxCpConsts.MeetingChangeType.OPEN_SCREEN_SHARE},
      {"close_screen_share", WxCpConsts.MeetingChangeType.CLOSE_SCREEN_SHARE},
      {"role_change", WxCpConsts.MeetingChangeType.ROLE_CHANGE},
      {"webinar_role_change", WxCpConsts.MeetingChangeType.WEBINAR_ROLE_CHANGE},
      {"webinar_warm_up_upload", WxCpConsts.MeetingChangeType.WEBINAR_WARM_UP_UPLOAD},
      {"pstn_status_update", WxCpConsts.MeetingChangeType.PSTN_STATUS_UPDATE},
      {"medium_upload", WxCpConsts.MeetingChangeType.MEDIUM_UPLOAD},
      {"start_recording", WxCpConsts.MeetingChangeType.START_RECORDING},
      {"pause_recording", WxCpConsts.MeetingChangeType.PAUSE_RECORDING},
      {"resume_recording", WxCpConsts.MeetingChangeType.RESUME_RECORDING},
      {"delete_recording", WxCpConsts.MeetingChangeType.DELETE_RECORDING},
      {"cancel_enroll", WxCpConsts.MeetingChangeType.CANCEL_ENROLL},
    };
  }

  @Test(dataProvider = "meetingChanges")
  public void parsesMeetingChangeType(String changeType, String expectedType) {
    WxCpXmlMessage event = parse(changeType, "<FromUserTmpOpenId>tmp</FromUserTmpOpenId>");
    assertEquals(event.getEvent(), WxCpConsts.EventType.MEETING_CHANGE);
    assertEquals(event.getChangeType(), expectedType);
    assertEquals(event.getMeetingId(), "0007");
    assertEquals(event.getFromUserTmpOpenId(), "tmp");
  }

  @Test
  public void readsRoomAndMraResponses() {
    WxCpXmlMessage room = parse("meeting_room_response",
      "<MeetingRoomId>room</MeetingRoomId><RoomResponseStatus>0</RoomResponseStatus>");
    assertEquals(room.getMeetingRoomId(), "room");
    assertEquals(room.getRoomResponseStatus().intValue(), 0);
    assertNull(room.getMraAddress());

    WxCpXmlMessage mra = parse("meeting_room_response", "<MraAddress><Protocol>2</Protocol>"
      + "<DialString><![CDATA[00123]]></DialString></MraAddress><RoomResponseStatus>3</RoomResponseStatus>");
    assertNull(mra.getMeetingRoomId());
    assertEquals(mra.getRoomResponseStatus().intValue(), 3);
    assertEquals(mra.getMraAddress().getProtocol().intValue(), 2);
    assertEquals(mra.getMraAddress().getDialString(), "00123");
  }

  @Test
  public void distinguishesOperatorAndWaitingRoomMember() {
    WxCpXmlMessage event = parse("quit_waiting_room", "<FromUserTmpOpenId>operator</FromUserTmpOpenId>"
      + "<OperatedUser><UserId>target</UserId><TmpOpenId>guest</TmpOpenId></OperatedUser>");
    assertEquals(event.getFromUserTmpOpenId(), "operator");
    assertEquals(event.getOperatedUser().getUserId(), "target");
    assertEquals(event.getOperatedUser().getTmpOpenId(), "guest");
  }

  @Test
  public void admitsGuestWithoutEnterpriseUserId() {
    WxCpXmlMessage event = parse("join_from_meeting_room",
      "<OperatedUser><TmpOpenId>guest</TmpOpenId></OperatedUser>");
    assertEquals(event.getOperatedUser().getTmpOpenId(), "guest");
    assertNull(event.getOperatedUser().getUserId());
  }

  @Test
  public void movesGuestWithoutEnterpriseUserId() {
    WxCpXmlMessage event = parse("move_to_waiting_room",
      "<OperatedUser><TmpOpenId>guest</TmpOpenId></OperatedUser>");
    assertEquals(event.getOperatedUser().getTmpOpenId(), "guest");
    assertNull(event.getOperatedUser().getUserId());
  }

  @Test
  public void readsMeetingRole() {
    WxCpXmlMessage event = parse("role_change", "<OperatedUser><TmpOpenId>guest</TmpOpenId>"
      + "<UserRole>0</UserRole></OperatedUser>");
    assertEquals(event.getOperatedUser().getUserRole().intValue(), 0);
  }

  @Test
  public void readsWebinarRole() {
    WxCpXmlMessage event = parse("webinar_role_change", "<OperatedUser><TmpOpenId>guest</TmpOpenId>"
      + "<UserRole>6</UserRole></OperatedUser>");
    assertEquals(event.getOperatedUser().getUserRole().intValue(), 6);
  }

  @Test
  public void readsWebinarWarmUpFailure() {
    WxCpXmlMessage event = parse("webinar_warm_up_upload", "<WarmUpInfo><WarmUpPicture>picture</WarmUpPicture>"
      + "<WarmUpVideo>video</WarmUpVideo><UploadStatus>0</UploadStatus><ErrorMsg>失败</ErrorMsg></WarmUpInfo>");
    assertEquals(event.getWarmUpInfo().getWarmUpPicture(), "picture");
    assertEquals(event.getWarmUpInfo().getWarmUpVideo(), "video");
    assertEquals(event.getWarmUpInfo().getUploadStatus().intValue(), 0);
    assertEquals(event.getWarmUpInfo().getErrorMsg(), "失败");
  }

  @Test
  public void readsPstnStatus() {
    WxCpXmlMessage event = parse("pstn_status_update", "<PstnStatus><![CDATA[START_ACCEPT]]></PstnStatus>");
    assertEquals(event.getPstnStatus(), "START_ACCEPT");
  }

  @Test
  public void preservesRepeatedUploadResults() {
    WxCpXmlMessage event = parse("medium_upload", "<AllUploadStatus>false</AllUploadStatus>"
      + "<UploadInfo><MediumUrl>first</MediumUrl><MediumType>3</MediumType><UploadStatus>0</UploadStatus>"
      + "<ErrorMsg>失败</ErrorMsg></UploadInfo><UploadInfo><MediumUrl>second</MediumUrl>"
      + "<MediumType>1</MediumType><UploadStatus>1</UploadStatus></UploadInfo>");
    assertEquals(event.getAllUploadStatus(), Boolean.FALSE);
    assertEquals(event.getUploadInfo().size(), 2);
    assertEquals(event.getUploadInfo().get(0).getErrorMsg(), "失败");
    assertEquals(event.getUploadInfo().get(0).getMediumType().intValue(), 3);
    assertEquals(event.getUploadInfo().get(1).getMediumUrl(), "second");
    assertEquals(event.getUploadInfo().get(1).getUploadStatus().intValue(), 1);
    assertNull(event.getUploadInfo().get(1).getErrorMsg());
  }

  @Test
  public void readsCancelledEnrollment() {
    WxCpXmlMessage event = parse("cancel_enroll", "<EnrollId><![CDATA[0003]]></EnrollId>");
    assertEquals(event.getEnrollId(), "0003");
    assertNull(event.getFromUserTmpOpenId());
  }

  @Test
  public void distinguishesMeetingStatisticsFromStartOfBookedMeeting() {
    for (String status : new String[]{"1", "2"}) {
      String xml = "<xml><FromUserName>user</FromUserName><MsgType>event</MsgType>"
        + "<Event>meeting_statistics</Event><ChangeType>start_meeting</ChangeType>"
        + "<Status>" + status + "</Status></xml>";
      WxCpXmlMessage event = WxCpXmlMessage.fromXml(xml, "app");
      assertEquals(event.getEvent(), WxCpConsts.EventType.MEETING_STATISTICS);
      assertEquals(event.getChangeType(), WxCpConsts.MeetingStatisticsType.START_MEETING);
      assertEquals(event.getStatus(), status);
      assertNull(event.getMeetingId());
    }
  }
}
