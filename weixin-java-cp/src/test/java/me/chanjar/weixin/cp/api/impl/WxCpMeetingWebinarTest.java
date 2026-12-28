package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinar;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinarGuests;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinarRequest;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingWebinarTest extends WxCpMeetingTestBase {

  private WxCpWebinarRequest webinar() {
    return new WxCpWebinarRequest().setTitle("主题").setStartTime("1800000000").setEndTime("1800003600")
      .setAdmissionType(0).setPlaybackForAudience(false);
  }

  @Test
  public void createWebinar() throws Exception {
    expect("/cgi-bin/meeting/webinar/create", "{\"meetingid\":\"01\",\"meeting_code\":\"002\",\"title\":\"主题\","
      + "\"audience_join_link\":\"https://example.test/view\","
      + "\"guest_join_link\":\"https://example.test/guest\","
      + "\"manual_check_link\":\"https://example.test/review\"}");
    WxCpWebinarRequest request = webinar().setEnableQa(false).setEnableManualCheck(true)
      .setHosts(Collections.singletonList(new WxCpWebinarRequest.Host().setUserId("host")))
      .setSensitiveWords(Collections.singletonList("词")).setPlaybackForAudience(true)
      .setMediaSetting(new WxCpWebinarRequest.MediaSetting().setAutoRecordType("cloud").setEnableEnterMute(false));
    WxCpWebinar result = service.createWebinar("u", request);
    assertBody("{\"title\":\"主题\",\"start_time\":\"1800000000\",\"end_time\":\"1800003600\","
      + "\"admission_type\":0,\"playback_for_audience\":true,\"admin_userid\":\"u\","
      + "\"enable_qa\":false,\"hosts\":[{\"userid\":\"host\"}],\"sensitive_words\":[\"词\"],"
      + "\"enable_manual_check\":true,\"media_setting\":{\"auto_record_type\":\"cloud\","
      + "\"enable_enter_mute\":false}}");
    assertTrue(body.get("start_time").getAsJsonPrimitive().isString());
    assertEquals(result.getMeetingId(), "01");
    assertEquals(result.getMeetingCode(), "002");
    assertEquals(result.getAudienceJoinLink(), "https://example.test/view");
    assertEquals(result.getGuestJoinLink(), "https://example.test/guest");
    assertEquals(result.getManualCheckLink(), "https://example.test/review");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void createWebinarRejectsInvalidInput() throws Exception {
    service.createWebinar("u", webinar().setPlaybackForAudience(true));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresPasswordForRestrictedAdmission() throws Exception {
    service.createWebinar("u", webinar().setAdmissionType(2));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOversizedSensitiveWordList() throws Exception {
    service.createWebinar("u", webinar().setSensitiveWords(Collections.nCopies(51, "词")));
  }

  @Test
  public void updateWebinar() throws Exception {
    expect("/cgi-bin/meeting/webinar/update", "{\"errcode\":0}");
    WxCpWebinarRequest request = webinar().setAdmissionType(2).setPassword("0012").setPreparationMode(false)
      .setMediaSetting(new WxCpWebinarRequest.MediaSetting().setAllowExternalUser(false));
    service.updateWebinar("01", request);
    assertBody("{\"title\":\"主题\",\"start_time\":\"1800000000\",\"end_time\":\"1800003600\","
      + "\"admission_type\":2,\"playback_for_audience\":false,\"meetingid\":\"01\","
      + "\"password\":\"0012\",\"media_setting\":{\"allow_external_user\":false},"
      + "\"preparation_mode\":false}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateWebinarRejectsInvalidInput() throws Exception {
    service.updateWebinar("01", webinar().setEndTime("1700000000"));
  }

  @Test
  public void cancelWebinar() throws Exception {
    expect("/cgi-bin/meeting/webinar/cancel", "{\"errcode\":0}");
    service.cancelWebinar("01");
    assertBody("{\"meetingid\":\"01\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void cancelWebinarRejectsInvalidInput() throws Exception {
    service.cancelWebinar(" ");
  }

  @Test
  public void getWebinar() throws Exception {
    expect("/cgi-bin/meeting/webinar/get",
      "{\"meetingid\":\"01\",\"subject\":\"题目\",\"status\":\"MEETING_STATE_STARTED\","
      + "\"hosts\":[{\"userid\":\"u\"}],\"media_setting\":{\"enable_enter_mute\":true},"
      + "\"playback_url\":\"https://example.test/replay\","
      + "\"display_number_of_attendees\":\"1\",\"allow_attendees_invite_others\":false}");
    WxCpWebinar result = service.getWebinar(null, "002");
    assertBody("{\"meeting_code\":\"002\"}");
    assertEquals(result.getTitle(), "题目");
    assertEquals(result.getStatus(), "MEETING_STATE_STARTED");
    assertEquals(result.getHosts().get(0).getUserId(), "u");
    assertTrue(result.getMediaSetting().getEnableEnterMute());
    assertEquals(result.getPlaybackUrl(), "https://example.test/replay");
    assertEquals(result.getDisplayNumberOfAttendees().intValue(), 1);
    assertFalse(result.getAllowAttendeesInviteOthers());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getWebinarRejectsInvalidInput() throws Exception {
    service.getWebinar(null, " ");
  }

  @Test
  public void getWebinarPrefersMeetingId() throws Exception {
    expect("/cgi-bin/meeting/webinar/get", "{\"meetingid\":\"01\"}");
    WxCpWebinar result = service.getWebinar("01", "002");
    assertBody("{\"meetingid\":\"01\"}");
    assertEquals(result.getMeetingId(), "01");
  }

  @Test
  public void getWebinarUsingExampleFieldNames() throws Exception {
    expect("/cgi-bin/meeting/webinar/get", "{\"title\":\"题目\",\"media_setting\":{\"mute_enable_join\":false},"
      + "\"display_number_of_attendees\":0}");
    WxCpWebinar result = service.getWebinar("01", null);
    assertBody("{\"meetingid\":\"01\"}");
    assertEquals(result.getTitle(), "题目");
    assertFalse(result.getMediaSetting().getEnableEnterMute());
    assertEquals(result.getDisplayNumberOfAttendees().intValue(), 0);
  }

  @Test
  public void getWebinarGuests() throws Exception {
    expect("/cgi-bin/meeting/webinar/list_guest",
      "{\"guests\":[{\"guest_type\":1,\"userid\":\"u\"},{\"guest_type\":3}]}");
    WxCpWebinarGuests result = service.getWebinarGuests("01", null);
    assertBody("{\"meetingid\":\"01\"}");
    assertEquals(result.getGuests().get(0).getUserId(), "u");
    assertEquals(result.getGuests().get(1).getGuestType().intValue(), 3);
    assertNull(result.getGuests().get(1).getPhoneNumber());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getWebinarGuestsRejectsInvalidInput() throws Exception {
    service.getWebinarGuests(null, null);
  }

  @Test
  public void getWebinarGuestsPrefersMeetingId() throws Exception {
    expect("/cgi-bin/meeting/webinar/list_guest", "{\"guests\":[]}");
    WxCpWebinarGuests result = service.getWebinarGuests("01", "002");
    assertBody("{\"meetingid\":\"01\"}");
    assertTrue(result.getGuests().isEmpty());
  }

  @Test
  public void getWebinarGuestsWithObject() throws Exception {
    expect("/cgi-bin/meeting/webinar/list_guest", "{\"guests\":{\"guest_type\":2,\"guest_name\":\"来宾\"}}");
    WxCpWebinarGuests result = service.getWebinarGuests(null, "02");
    assertBody("{\"meeting_code\":\"02\"}");
    assertEquals(result.getGuests().get(0).getGuestName(), "来宾");
  }

  @Test
  public void setWebinarGuests() throws Exception {
    expect("/cgi-bin/meeting/webinar/update_guest_list", "{\"errcode\":0}");
    WxCpWebinarGuests.Guest internal = new WxCpWebinarGuests.Guest().setGuestType(1).setUserId("u");
    WxCpWebinarGuests.Guest external = new WxCpWebinarGuests.Guest().setGuestType(2).setGuestName("来宾")
      .setArea("86").setPhoneNumber("00000").setEmail("guest@example.test");
    service.setWebinarGuests("01", Arrays.asList(internal, external));
    assertBody("{\"meetingid\":\"01\",\"guests\":[{\"guest_type\":1,\"userid\":\"u\"},{\"guest_type\":2,"
      + "\"guest_name\":\"来宾\",\"phone_number\":\"00000\",\"area\":\"86\","
      + "\"email\":\"guest@example.test\"}]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setWebinarGuestsRejectsInvalidInput() throws Exception {
    service.setWebinarGuests("01", Collections.singletonList(new WxCpWebinarGuests.Guest().setGuestType(3)));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresExternalGuestPhone() throws Exception {
    WxCpWebinarGuests.Guest guest = new WxCpWebinarGuests.Guest().setGuestType(2).setGuestName("来宾");
    service.setWebinarGuests("01", Collections.singletonList(guest));
  }

  @Test
  public void updateWebinarWarmUp() throws Exception {
    expect("/cgi-bin/meeting/webinar/update_warm_up", "{\"errcode\":0}");
    service.updateWebinarWarmUp("01", null, "https://example.test/warm.mp4", false);
    assertBody("{\"meetingid\":\"01\",\"warm_up_video\":\"https://example.test/warm.mp4\","
      + "\"allow_attendees_invite_others\":false}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateWebinarWarmUpRejectsInvalidInput() throws Exception {
    service.updateWebinarWarmUp(" ", "a.png", null, true);
  }

  @Test
  public void updateWebinarWarmUpPrefersPicture() throws Exception {
    expect("/cgi-bin/meeting/webinar/update_warm_up", "{\"errcode\":0}");
    service.updateWebinarWarmUp("01", "a.png", "b.mp4", true);
    assertBody("{\"meetingid\":\"01\",\"warm_up_picture\":\"a.png\",\"allow_attendees_invite_others\":true}");
  }

  @Test
  public void updateWebinarWarmUpOnlyChangesInvitations() throws Exception {
    expect("/cgi-bin/meeting/webinar/update_warm_up", "{\"errcode\":0}");
    service.updateWebinarWarmUp("01", null, null, false);
    assertBody("{\"meetingid\":\"01\",\"allow_attendees_invite_others\":false}");
  }

  @Test
  public void updateWebinarWarmUpWithImage() throws Exception {
    expect("/cgi-bin/meeting/webinar/update_warm_up", "{\"errcode\":0}");
    service.updateWebinarWarmUp("01", "https://example.test/warm.png", null, null);
    assertBody("{\"meetingid\":\"01\",\"warm_up_picture\":\"https://example.test/warm.png\"}");
  }
}
