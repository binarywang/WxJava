package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaMsgService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.message.WxMaChatToolMessageRequest;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaChatToolMessageTest {

  @Test
  public void setChatToolMessageUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/message/wxopen/chattoolmsg/send";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaMsgService api = new WxMaMsgServiceImpl(service);
    WxMaBaseResponse result = api.setChatToolMessage(WxMaChatToolMessageRequest.builder().activityId("FAKE_ACTIVITY").targetState(1).templateId("FAKE_TEMPLATE")
      .versionType(0).participatorInfoList(Collections.singletonList(
        WxMaChatToolMessageRequest.Participant.builder().groupOpenid("FAKE_GROUP_OPENID").state(1).build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"activity_id\":\"FAKE_ACTIVITY\",\"target_state\":1,\"template_id\":\"FAKE_TEMPLATE\",\"version_type\":0,"
        + "\"participator_info_list\":[{\"group_openid\":\"FAKE_GROUP_OPENID\",\"state\":1}]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
