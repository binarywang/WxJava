package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingControlSettings;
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
}
