package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingControlSettings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingParticipant;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingControlTest extends WxCpMeetingTestBase {

  @Test
  public void updateInMeetingSettings() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/set", "{\"errcode\":0}");
    WxCpMeetingControlSettings settings = new WxCpMeetingControlSettings()
      .setMuteAll(true).setAllowUnmuteSelf(false).setEnableEnterMute(0)
      .setAllowChat(2).setMeetingLocked(false).setEnableWaitingRoom(true);
    service.updateInMeetingSettings("01", settings);
    assertBody("{\"meetingid\":\"01\",\"mute_all\":true,\"allow_unmute_self\":false,"
      + "\"enable_enter_mute\":0,\"allow_chat\":2,\"meeting_locked\":false,\"enable_waiting_room\":true}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateInMeetingSettingsRejectsInvalidInput() throws Exception {
    service.updateInMeetingSettings("01", new WxCpMeetingControlSettings().setAllowUnmuteSelf(true));
  }

  @Test
  public void updateInMeetingSettingsWithoutMute() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/set", "{\"errcode\":0}");
    WxCpMeetingControlSettings settings = new WxCpMeetingControlSettings()
      .setHideMeetingCodePassword(true).setAllowShareScreen(false).setAllowExternalUser(false).setPlayIvrOnJoin(false);
    service.updateInMeetingSettings("02", settings);
    assertBody("{\"meetingid\":\"02\",\"hide_meeting_code_password\":true,"
      + "\"allow_share_screen\":false,\"allow_external_user\":false,\"play_ivr_on_join\":false}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateInMeetingSettingsRejectsEmptySettings() throws Exception {
    service.updateInMeetingSettings("02", new WxCpMeetingControlSettings());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void validatesChatOption() throws Exception {
    service.updateInMeetingSettings("01", new WxCpMeetingControlSettings().setAllowChat(3));
  }

  @Test
  public void setCoHost() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/set_cohost", "{\"errcode\":0}");
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t1").setInstanceId(1);
    service.setCoHost("01", user, false);
    assertBody("{\"meetingid\":\"01\",\"action\":false,\"operated_user\":{\"tmp_openid\":\"t1\","
      + "\"instance_id\":1}}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setCoHostRejectsInvalidInput() throws Exception {
    service.setCoHost("01", new WxCpMeetingParticipant().setTmpOpenId("t"), true);
  }

  @Test
  public void muteUser() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/mute_user", "{\"errcode\":0}");
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t1").setInstanceId(1);
    service.muteUser("01", user, false);
    assertBody("{\"meetingid\":\"01\",\"option\":false,\"operated_user\":{\"tmp_openid\":\"t1\","
      + "\"instance_id\":1}}");
    assertTrue(body.get("option").getAsJsonPrimitive().isBoolean());
    service.muteUser("01", user, true);
    assertTrue(body.get("option").getAsBoolean());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void muteUserRejectsInvalidInput() throws Exception {
    service.muteUser("01", null, true);
  }

  @Test
  public void switchUserVideo() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/switch_user_video", "{\"errcode\":0}");
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t1").setInstanceId(1);
    service.switchUserVideo("01", user, false);
    assertBody("{\"meetingid\":\"01\",\"video\":false,\"operated_user\":{\"tmp_openid\":\"t1\","
      + "\"instance_id\":1}}");
    service.switchUserVideo("01", user, null);
    assertFalse(body.has("video"));
    service.switchUserVideo("01", user.setInstanceId(9), true);
    assertTrue(body.get("video").getAsBoolean());
    assertEquals(body.getAsJsonObject("operated_user").get("instance_id").getAsInt(), 9);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void switchUserVideoRejectsInvalidInput() throws Exception {
    service.switchUserVideo("01", new WxCpMeetingParticipant().setInstanceId(9), true);
  }

  @Test
  public void closeScreenShare() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/close_screen_share", "{\"errcode\":0}");
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t1").setInstanceId(1);
    service.closeScreenShare("01", user);
    assertBody("{\"meetingid\":\"01\",\"operated_user\":{\"tmp_openid\":\"t1\",\"instance_id\":1}}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void closeScreenShareRejectsInvalidInput() throws Exception {
    service.closeScreenShare(" ", new WxCpMeetingParticipant().setTmpOpenId("t").setInstanceId(1));
  }

  @Test
  public void manageWaitingRoomUsers() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/manage_waiting_room_users", "{\"errcode\":0}");
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t1").setInstanceId(1);
    service.manageWaitingRoomUsers("01", Collections.singletonList(user), 3, false);
    assertBody("{\"meetingid\":\"01\",\"operated_users\":[{\"tmp_openid\":\"t1\",\"instance_id\":1}],"
      + "\"operate_type\":3,\"allow_rejoin\":false}");
    service.manageWaitingRoomUsers("01", Collections.singletonList(user), 1, null);
    assertFalse(body.has("allow_rejoin"));
    assertEquals(body.get("operate_type").getAsInt(), 1);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void disallowsRejoinSettingWhenMovingToWaitingRoom() throws Exception {
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t").setInstanceId(1);
    service.manageWaitingRoomUsers("01", Collections.singletonList(user), 2, false);
  }

  @Test
  public void kickOutUsers() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/kickout_users", "{\"errcode\":0}");
    WxCpMeetingParticipant user = new WxCpMeetingParticipant().setTmpOpenId("t1").setInstanceId(1);
    WxCpMeetingParticipant second = new WxCpMeetingParticipant().setTmpOpenId("t2").setInstanceId(0);
    service.kickOutUsers("01", Arrays.asList(user, second), false);
    assertBody("{\"meetingid\":\"01\",\"operated_users\":[{\"tmp_openid\":\"t1\",\"instance_id\":1},"
      + "{\"tmp_openid\":\"t2\",\"instance_id\":0}],\"allow_rejoin\":false}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void kickOutUsersRejectsInvalidInput() throws Exception {
    service.kickOutUsers("01", Collections.emptyList(), true);
  }

  @Test
  public void dismiss() throws Exception {
    expect("/cgi-bin/meeting/realcontrol/dismiss", "{\"errcode\":0}");
    service.dismiss("01", false, true);
    assertBody("{\"meetingid\":\"01\",\"force_dismiss\":0,\"retrieve_code\":1}");
    assertTrue(body.get("force_dismiss").getAsJsonPrimitive().isNumber());
    service.dismiss("01", null, null);
    assertBody("{\"meetingid\":\"01\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void dismissRejectsInvalidInput() throws Exception {
    service.dismiss("", true, false);
  }
}
