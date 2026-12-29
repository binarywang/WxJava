package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.DataProvider;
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

  @Test
  public void parsesQuotaExpireSoon() {
    WxCpXmlMessage event = parse("quota_expire_soon",
      "<ExpireTime>3000000000</ExpireTime><ExpireQuotaNum>20</ExpireQuotaNum>");
    assertEquals(event.getChangeType(), WxCpConsts.CustomerAcquisitionChangeType.QUOTA_EXPIRE_SOON);
    assertEquals(event.getExpireTime().longValue(), 3000000000L);
    assertEquals(event.getExpireQuotaNum().longValue(), 20L);
  }

  @Test
  public void parsesOpenProfile() {
    WxCpXmlMessage event = parse("open_profile",
      "<LinkId>link</LinkId><State>source</State>");
    assertEquals(event.getChangeType(), WxCpConsts.CustomerAcquisitionChangeType.OPEN_PROFILE);
    assertEquals(event.getLinkId(), "link");
    assertEquals(event.getState(), "source");
  }

  @Test
  public void parsesDelFollowUser() {
    WxCpXmlMessage event = parse("del_follow_user",
      "<UserID>u</UserID><ExternalUserID>e</ExternalUserID><LinkId>link</LinkId><State>source</State>");
    assertEquals(event.getChangeType(), WxCpConsts.CustomerAcquisitionChangeType.DEL_FOLLOW_USER);
    assertEquals(event.getLinkId(), "link");
    assertEquals(event.getState(), "source");
    assertEquals(event.getUserId(), "u");
    assertEquals(event.getExternalUserId(), "e");
  }

  @DataProvider
  public Object[][] existingEvents() {
    return new Object[][] {
      {"balance_low", WxCpConsts.CustomerAcquisitionChangeType.BALANCE_LOW},
      {"balance_exhausted", WxCpConsts.CustomerAcquisitionChangeType.BALANCE_EXHAUSTED},
      {"link_unavailable", WxCpConsts.CustomerAcquisitionChangeType.LINK_UNAVAILABLE},
      {"delete_link", WxCpConsts.CustomerAcquisitionChangeType.DELETE_LINK},
      {"friend_request", WxCpConsts.CustomerAcquisitionChangeType.friend_request},
      {"customer_start_chat", WxCpConsts.CustomerAcquisitionChangeType.CUSTOMER_START_CHAT}
    };
  }

  @Test(dataProvider = "existingEvents")
  public void parsesExistingEvents(String change, String expected) {
    String fields = change.startsWith("balance_") ? "" : "<LinkId>link</LinkId>";
    if ("friend_request".equals(change)) {
      fields += "<State>source</State>";
    } else if ("customer_start_chat".equals(change)) {
      fields += "<UserID>u</UserID><ExternalUserID>e</ExternalUserID>";
    }
    WxCpXmlMessage event = parse(change, fields);
    assertEquals(event.getChangeType(), expected);
    assertEquals(event.getLinkId(), change.startsWith("balance_") ? null : "link");
    if ("friend_request".equals(change)) {
      assertEquals(event.getState(), "source");
    } else if ("customer_start_chat".equals(change)) {
      assertEquals(event.getUserId(), "u");
      assertEquals(event.getExternalUserId(), "e");
    }
  }
}
