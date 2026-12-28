package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

public class WxCpMeetingEnrollTest {
  private static final String EVENT = "<Event><![CDATA[meeting_change]]></Event>"
    + "<ChangeType><![CDATA[enroll]]></ChangeType><MeetingId><![CDATA[0009]]></MeetingId>"
    + "<EnrollId><![CDATA[000000000000000000003]]></EnrollId>";

  @Test
  public void parsesMemberEnrollment() {
    String xml = "<xml><ToUserName>corp</ToUserName><FromUserName>member</FromUserName>"
      + "<FromUserTmpOpenId><![CDATA[tmp-id]]></FromUserTmpOpenId>"
      + "<CreateTime>1668831860</CreateTime><MsgType>event</MsgType>" + EVENT + "</xml>";
    WxCpXmlMessage notice = WxCpXmlMessage.fromXml(xml, "app");
    assertEquals(notice.getEvent(), WxCpConsts.EventType.MEETING_CHANGE);
    assertEquals(notice.getChangeType(), WxCpConsts.MeetingChangeType.ENROLL);
    assertEquals(notice.getFromUserName(), "member");
    assertEquals(notice.getFromUserTmpOpenId(), "tmp-id");
    assertEquals(notice.getMeetingId(), "0009");
    assertEquals(notice.getEnrollId(), "000000000000000000003");
    assertEquals(notice.getAllFieldsMap().get("MeetingId"), "0009");
  }

  @Test
  public void systemEnrollmentMayOmitTemporaryId() {
    WxCpXmlMessage notice = WxCpXmlMessage.fromXml("<xml><FromUserName>sys</FromUserName>" + EVENT + "</xml>", "app");
    assertEquals(notice.getFromUserName(), "sys");
    assertNull(notice.getFromUserTmpOpenId());
    assertEquals(notice.getMeetingId(), "0009");
  }

  @Test
  public void leavesUnrelatedNotificationsUnchanged() {
    WxCpXmlMessage notice = WxCpXmlMessage.fromXml("<xml><Event>change_contact</Event></xml>", "app");
    assertNull(notice.getFromUserTmpOpenId());
    assertNull(notice.getMeetingId());
    assertNull(notice.getEnrollId());
  }
}
