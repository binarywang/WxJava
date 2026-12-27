package example.wxjava;

import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.time.Instant;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class MpMessageTest {
  private static final String URL = "/wechat/mp/message";
  private static final String XML = "<xml><ToUserName>account</ToUserName><FromUserName>sender</FromUserName>"
      + "<MsgType>text</MsgType><MsgId>123</MsgId><Content>你好</Content></xml>";
  private final String timestamp = String.valueOf(Instant.now().getEpochSecond());

  private MockHttpServletRequestBuilder signed(MockHttpServletRequestBuilder request) {
    return request.param("timestamp", timestamp).param("nonce", "nonce").param("signature", "mock");
  }

  @Test
  public void verifyBeforeProcessing() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    mvc.perform(signed(get(URL)).param("echostr", "challenge")).andExpect(status().isForbidden());
    mvc.perform(signed(post(URL)).content("not XML")).andExpect(status().isForbidden());
    when(mp.checkSignature(timestamp, "nonce", "mock")).thenReturn(true);
    mvc.perform(signed(get(URL)).param("echostr", "challenge")).andExpect(status().isOk())
        .andExpect(content().string("challenge"));
    mvc.perform(signed(post(URL)).param("encrypt_type", "aes").content(XML)).andExpect(status().isBadRequest());
    verifyNoInteractions(inbox);
  }

  @Test
  public void routeOnlyMatchingText() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    when(mp.checkSignature(timestamp, "nonce", "mock")).thenReturn(true);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    when(inbox.account()).thenReturn("account");
    when(inbox.replyOnce("account", 123L, "sender", "你好")).thenReturn("收到");
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    mvc.perform(signed(post(URL)).content(XML.replace("account", "other"))).andExpect(status().isBadRequest());
    mvc.perform(signed(post(URL)).content(XML.replace("text", "event"))).andExpect(content().string("success"));
    verify(inbox, never()).replyOnce(anyString(), anyLong(), anyString(), anyString());
    String body = mvc.perform(signed(post(URL)).content(XML)).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    WxMpXmlMessage response = WxMpXmlMessage.fromXml(body);
    assertEquals(response.getContent(), "收到");
    assertEquals(response.getFromUser(), "account");
    assertEquals(response.getToUser(), "sender");
    verify(inbox).replyOnce("account", 123L, "sender", "你好");
  }
}
