package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCallout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhone;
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
}
