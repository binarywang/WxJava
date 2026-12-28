package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;

public class WxCpMailChangeTest {

  @Test
  public void parsePublicEmailChange() {
    String xml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1668831860</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[public_email_change]]></Event><ChangeType><![CDATA[receive_email]]></ChangeType>"
      + "<Id>3000000000</Id><Amount>2</Amount></xml>";
    WxCpXmlMessage message = WxCpXmlMessage.fromXml(xml, "app");
    assertEquals(message.getEvent(), WxCpConsts.EventType.PUBLIC_EMAIL_CHANGE);
    assertEquals(message.getChangeType(), WxCpConsts.MailChangeType.RECEIVE_EMAIL);
    assertEquals(message.getId(), "3000000000");
    assertEquals(message.getAmount().longValue(), 2L);
  }

  @Test
  public void preserveMissingAmount() {
    WxCpXmlMessage message = WxCpXmlMessage.fromXml("<xml><Event>change_contact</Event><Id>001</Id></xml>", "app");
    assertEquals(message.getId(), "001");
    assertNull(message.getAmount());
  }

  @Test
  public void parseAppEmailChange() {
    String xml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1668831860</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[app_email_change]]></Event><ChangeType><![CDATA[receive_email]]></ChangeType>"
      + "<Amount><![CDATA[2]]></Amount></xml>";
    WxCpXmlMessage message = WxCpXmlMessage.fromXml(xml, "app");
    assertEquals(message.getEvent(), WxCpConsts.EventType.APP_EMAIL_CHANGE);
    assertEquals(message.getChangeType(), WxCpConsts.MailChangeType.RECEIVE_EMAIL);
    assertEquals(message.getAmount().longValue(), 2L);
    assertNull(message.getId());
  }
}
