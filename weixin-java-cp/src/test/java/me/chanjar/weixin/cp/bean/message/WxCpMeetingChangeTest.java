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
}
