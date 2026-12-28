package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingMraStatus;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingMraTest extends WxCpMeetingTestBase {

  @Test
  public void getMraStatus() throws Exception {
    expect("/cgi-bin/meeting/mra/query_status",
      "{\"tmp_openid\":\"002\",\"instance_id\":9,\"user_role\":2,\"webinar_member_role\":1,"
      + "\"audio_state\":true,\"video_state\":false,\"screen_shared_state\":false,"
      + "\"default_layout\":3,\"raise_hands_state\":true}");
    WxCpMeetingMraStatus result = service.getMraStatus("01", "002");
    assertBody("{\"meetingid\":\"01\",\"tmp_openid\":\"002\"}");
    assertEquals(result.getTmpOpenId(), "002");
    assertEquals(result.getInstanceId().intValue(), 9);
    assertEquals(result.getWebinarMemberRole().intValue(), 1);
    assertTrue(result.getAudioState());
    assertFalse(result.getVideoState());
    assertEquals(result.getDefaultLayout().intValue(), 3);
    assertTrue(result.getRaiseHandsState());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getMraStatusRejectsInvalidInput() throws Exception {
    service.getMraStatus("01", "");
  }

  @Test
  public void setMraDefaultLayout() throws Exception {
    expect("/cgi-bin/meeting/mra/set_default_layout", "{\"errcode\":0}");
    service.setMraDefaultLayout("01", "002", 3, 2);
    assertBody("{\"meetingid\":\"01\",\"mra\":{\"tmp_openid\":\"002\"},\"default_layout\":3,"
      + "\"default_novideo_user\":2}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setMraDefaultLayoutRejectsInvalidInput() throws Exception {
    service.setMraDefaultLayout("01", "002", 4, 1);
  }

  @Test
  public void setMraRaiseHand() throws Exception {
    expect("/cgi-bin/meeting/mra/set_raise_hand", "{\"errcode\":0}");
    service.setMraRaiseHand("01", "002", false);
    assertBody("{\"meetingid\":\"01\",\"mra\":{\"tmp_openid\":\"002\"},\"raise_hand\":false}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setMraRaiseHandRejectsInvalidInput() throws Exception {
    service.setMraRaiseHand("01", " ", true);
  }

  @Test
  public void hangUpMra() throws Exception {
    expect("/cgi-bin/meeting/mra/hangup", "{\"errcode\":0}");
    service.hangUpMra("01", "002");
    assertBody("{\"meetingid\":\"01\",\"mra\":{\"tmp_openid\":\"002\"}}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void hangUpMraRejectsInvalidInput() throws Exception {
    service.hangUpMra("01", null);
  }
}
