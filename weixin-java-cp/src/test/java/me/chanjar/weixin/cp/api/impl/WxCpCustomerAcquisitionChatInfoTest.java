package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpCustomerAcquisitionChatInfo;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpCustomerAcquisitionChatInfoTest {
  private final String url = "https://api.test/custom/cgi-bin/externalcontact/customer_acquisition/get_chat_info";
  private WxCpService cp;
  private WxCpExternalContactServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl("/cgi-bin/externalcontact/customer_acquisition/get_chat_info")).thenReturn(url);
    service = new WxCpExternalContactServiceImpl(cp);
  }

  @Test
  public void looksUpMessageCountUsingCallbackKey() throws Exception {
    WxCpXmlMessage event = WxCpXmlMessage.fromXml("<xml><Event>customer_acquisition</Event>"
      + "<ChangeType>message_from_customer</ChangeType><ChatKey>test-key</ChatKey></xml>", "1");
    when(cp.post(url, "{\"chat_key\":\"test-key\"}")).thenReturn(
      "{\"errcode\":0,\"userid\":\"member\",\"external_userid\":\"customer\","
      + "\"chat_info\":{\"recv_msg_cnt\":3,\"link_id\":\"link\",\"state\":\"channel\"}}");
    WxCpCustomerAcquisitionChatInfo result = service.customerAcquisitionGetChatInfo(event.getChatKey());
    assertEquals(result.getUserId(), "member");
    assertEquals(result.getExternalUserId(), "customer");
    assertEquals(result.getChatInfo().getRecvMsgCnt().longValue(), 3L);
    assertEquals(result.getChatInfo().getLinkId(), "link");
    assertEquals(result.getChatInfo().getState(), "channel");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingKey() throws Exception {
    service.customerAcquisitionGetChatInfo(" ");
  }
}
