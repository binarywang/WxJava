package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpCustomerAcquisitionEventTest {
  @Test
  public void readsKeyWithoutLegacyIdentityFields() {
    WxCpXmlMessage event = WxCpXmlMessage.fromXml("<xml><MsgType>event</MsgType><Event>customer_acquisition</Event>"
      + "<ChangeType>message_from_customer</ChangeType><LinkId>link</LinkId>"
      + "<ChatKey><![CDATA[temporary-key]]></ChatKey></xml>", "1");
    assertEquals(event.getChangeType(), WxCpConsts.CustomerAcquisitionChangeType.MESSAGE_FROM_CUSTOMER);
    assertEquals(event.getLinkId(), "link");
    assertNull(event.getUserId());
    assertNull(event.getExternalUserId());
    assertFalse(event.toString().contains("temporary-key"));
    assertEquals(event.getChatKey(), "temporary-key");
    assertEquals(event.getAllFieldsMap().get("ChatKey"), "temporary-key");
  }

  private WxCpXmlMessage parse(String change, String fields) {
    WxCpXmlMessage event = WxCpXmlMessage.fromXml("<xml><MsgType>event</MsgType>"
      + "<Event>customer_acquisition</Event><ChangeType>" + change + "</ChangeType>" + fields + "</xml>", "1");
    assertEquals(event.getEvent(), WxCpConsts.EventType.CUSTOMER_ACQUISITION);
    return event;
  }

  @Test
  public void parsesBalanceIncreased() {
    WxCpXmlMessage event = parse("balance_increased",
      "");
    assertEquals(event.getChangeType(), WxCpConsts.CustomerAcquisitionChangeType.BALANCE_INCREASED);
    assertNull(event.getLinkId());
  }
}
