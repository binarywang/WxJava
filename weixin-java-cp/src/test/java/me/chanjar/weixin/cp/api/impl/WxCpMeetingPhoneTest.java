package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCallout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCalloutStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhone;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhoneMembers;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingPhoneTest extends WxCpMeetingTestBase {

  @Test
  public void callOut() throws Exception {
    expect("/cgi-bin/meeting/phone/callout",
      "{\"phone_numbers\":[{\"area\":86,\"phone\":\"000000\",\"extension_number\":\"001\","
      + "\"status\":\"calling\"}],\"invalid_phone_numbers\":[{\"area\":86,\"phone\":\"000\"}]}");
    WxCpMeetingPhone number = new WxCpMeetingPhone().setArea(86).setPhone("000000").setExtensionNumber("001");
    WxCpMeetingCallout result = service.callOut("01", Collections.singletonList(number));
    assertBody("{\"meetingid\":\"01\",\"phone_numbers\":[{\"area\":86,\"phone\":\"000000\","
      + "\"extension_number\":\"001\"}]}");
    assertEquals(result.getPhoneNumbers().get(0).getExtensionNumber(), "001");
    assertEquals(result.getPhoneNumbers().get(0).getStatus(), "calling");
    assertEquals(result.getInvalidPhoneNumbers().get(0).getPhone(), "000");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void callOutRejectsInvalidInput() throws Exception {
    service.callOut("01", Collections.nCopies(51, new WxCpMeetingPhone().setPhone("000").setArea(86)));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresAreaForCalls() throws Exception {
    service.callOut("01", Collections.singletonList(new WxCpMeetingPhone().setPhone("000")));
  }

  @Test
  public void getCalloutStatus() throws Exception {
    expect("/cgi-bin/meeting/phone/get_callout_status",
      "{\"phone_numbers\":[{\"area\":86,\"phone\":\"000000\",\"extension_number\":\"001\","
      + "\"status\":\"connected\",\"tmp_openid\":\"t\"}],\"next_cursor\":\"next\",\"has_more\":true}");
    WxCpMeetingCalloutStatus result = service.getCalloutStatus("01", "page", 100);
    assertBody("{\"meetingid\":\"01\",\"cursor\":\"page\",\"limit\":100}");
    assertEquals(result.getPhoneNumbers().get(0).getTmpOpenId(), "t");
    assertEquals(result.getPhoneNumbers().get(0).getPhone(), "000000");
    assertEquals(result.getNextCursor(), "next");
    assertTrue(result.getHasMore());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getCalloutStatusRejectsInvalidInput() throws Exception {
    service.getCalloutStatus("01", null, 101);
  }

  @Test
  public void getPhoneMemberIds() throws Exception {
    expect("/cgi-bin/meeting/phone/get_tmp_openid",
      "{\"tmp_openid_list\":[{\"area\":86,\"phone\":\"000000\",\"extension_number\":\"001\","
      + "\"tmp_openid\":\"a\"},{\"area\":86,\"phone\":\"000000\",\"extension_number\":\"001\","
      + "\"tmp_openid\":\"b\"}]}");
    WxCpMeetingPhone number = new WxCpMeetingPhone().setArea(86).setPhone("000000").setExtensionNumber("001");
    WxCpMeetingPhoneMembers result = service.getPhoneMemberIds("01", Collections.singletonList(number));
    assertBody("{\"meetingid\":\"01\",\"phone_numbers\":[{\"area\":86,\"phone\":\"000000\","
      + "\"extension_number\":\"001\"}]}");
    assertEquals(result.getTmpOpenIdList().size(), 2);
    assertEquals(result.getTmpOpenIdList().get(0).getTmpOpenId(), "a");
    assertEquals(result.getTmpOpenIdList().get(1).getTmpOpenId(), "b");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getPhoneMemberIdsRejectsInvalidInput() throws Exception {
    service.getPhoneMemberIds("01", Collections.nCopies(21, new WxCpMeetingPhone().setArea(86).setPhone("000")));
  }
}
