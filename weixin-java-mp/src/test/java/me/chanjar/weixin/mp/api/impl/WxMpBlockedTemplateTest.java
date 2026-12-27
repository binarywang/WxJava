package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
import me.chanjar.weixin.mp.bean.template.WxMpBlockedTemplateResult;
import org.testng.annotations.Test;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.TemplateMsg.QUERY_BLOCKED_TEMPLATE_MESSAGES;
import static org.mockito.Mockito.*;
import static org.testng.Assert.assertEquals;

public class WxMpBlockedTemplateTest {
  @Test
  public void queryBlockedTemplateMessages() throws WxErrorException {
    assertEquals(QUERY_BLOCKED_TEMPLATE_MESSAGES.getPath(), "/wxa/sec/queryblocktmplmsg");
    WxMpService mp = mock(WxMpService.class);
    when(mp.post(QUERY_BLOCKED_TEMPLATE_MESSAGES, "{\"tmpl_msg_id\":\"t\",\"largest_id\":5000000000,\"limit\":100}"))
      .thenReturn("{\"errcode\":0,\"msginfo\":{\"id\":5000000001,\"openid\":\"user\",\"send_timestamp\":1800000000}}");
    WxMpBlockedTemplateResult.Message message = new WxMpTemplateMsgServiceImpl(mp)
      .queryBlockedTemplateMessages("t", 5000000000L, 100).getMsginfo();
    assertEquals(message.getId(), "5000000001");
    assertEquals(message.getOpenId(), "user");
    assertEquals(message.getSendTimestamp().longValue(), 1800000000L);
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void legacyImplementationsRemainCompatible() throws WxErrorException {
    mock(WxMpTemplateMsgService.class, CALLS_REAL_METHODS).queryBlockedTemplateMessages("t", 0, 100);
  }
}
