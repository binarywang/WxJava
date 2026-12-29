package example.wxjava;

import me.chanjar.weixin.common.util.XmlUtils;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.util.crypto.WxMpCryptUtil;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class MpMessageTest {
  private static final String URL = "/wechat/mp/message";
  private static final String XML = "<xml><ToUserName>account</ToUserName><FromUserName>sender</FromUserName>"
      + "<MsgType>text</MsgType><MsgId>123</MsgId><Content>你好</Content></xml>";
  private static final String FOLLOW = "<xml><ToUserName>account</ToUserName><FromUserName>sender</FromUserName>"
      + "<MsgType>event</MsgType><Event>subscribe</Event><CreateTime>1700000000</CreateTime></xml>";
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
    verify(inbox, never()).account();
    verify(inbox, never()).replyOnce(anyString(), anyLong(), anyString(), anyString());
  }

  private WxMpConfigStorage config() {
    WxMpConfigStorage config = mock(WxMpConfigStorage.class);
    byte[] key = new byte[32];
    new SecureRandom().nextBytes(key);
    when(config.getAesKey()).thenReturn(Base64.getEncoder().withoutPadding().encodeToString(key));
    when(config.getAppId()).thenReturn("test-app");
    when(config.getToken()).thenReturn("test-token");
    return config;
  }

  private MockHttpServletRequestBuilder encrypted(String xml) {
    Map<String, Object> fields = XmlUtils.xml2Map(xml);
    return post(URL).param("encrypt_type", "aes").param("timestamp", (String) fields.get("TimeStamp"))
        .param("nonce", (String) fields.get("Nonce")).param("msg_signature", (String) fields.get("MsgSignature"))
        .content(xml);
  }

  @Test
  public void encryptedReplyUsesVerifiedInnerMessage() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    WxMpConfigStorage config = config();
    when(mp.getWxMpConfigStorage()).thenReturn(config);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    when(inbox.account()).thenReturn("account");
    when(inbox.replyOnce("account", 123L, "sender", "你好")).thenReturn("已收到");
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    WxMpCryptUtil crypt = new WxMpCryptUtil(config);
    String body = mvc.perform(encrypted(crypt.encrypt(XML))).andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();
    assertFalse(body.contains("已收到"));
    Map<String, Object> fields = XmlUtils.xml2Map(body);
    WxMpXmlMessage reply = WxMpXmlMessage.fromEncryptedXml(body, config, (String) fields.get("TimeStamp"),
        (String) fields.get("Nonce"), (String) fields.get("MsgSignature"));
    assertEquals(reply.getContent(), "已收到");
    assertEquals(reply.getFromUser(), "account");
    assertEquals(reply.getToUser(), "sender");
    mvc.perform(encrypted(crypt.encrypt(XML.replace("account", "other")))).andExpect(status().isBadRequest());
    String padded = " " + config.getAesKey() + "=";
    when(config.getAesKey()).thenReturn(padded);
    mvc.perform(encrypted(crypt.encrypt(FOLLOW))).andExpect(content().string("success"));
    verify(inbox).replyOnce(anyString(), anyLong(), anyString(), anyString());
    verify(inbox).welcomeOnce("account", "sender", 1700000000L);
    verify(mp, never()).checkSignature(anyString(), anyString(), anyString());
  }

  @Test
  public void secureDeploymentRequiresKeyEvenForPlainRequests() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    WxMpConfigStorage config = mock(WxMpConfigStorage.class);
    when(mp.getWxMpConfigStorage()).thenReturn(config);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    when(inbox.requireEncryption()).thenReturn(true);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    mvc.perform(signed(post(URL)).content(XML)).andExpect(status().isServiceUnavailable());
    when(config.getAesKey()).thenReturn("  ");
    mvc.perform(signed(post(URL)).content(XML)).andExpect(status().isServiceUnavailable());
    verify(mp, never()).checkSignature(anyString(), anyString(), anyString());
    verify(inbox, never()).account();
  }

  @Test
  public void malformedKeyRejectsRequestsBeforeProcessing() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    WxMpConfigStorage config = config();
    when(mp.getWxMpConfigStorage()).thenReturn(config);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    String envelope = new WxMpCryptUtil(config).encrypt(XML);
    String key = config.getAesKey();
    for (String invalid : new String[]{key.substring(1), key + "A", key.substring(1) + "!"}) {
      when(config.getAesKey()).thenReturn(invalid);
      mvc.perform(encrypted(envelope)).andExpect(status().isServiceUnavailable());
      mvc.perform(signed(post(URL)).content(XML)).andExpect(status().isServiceUnavailable());
    }
    verify(mp, never()).checkSignature(anyString(), anyString(), anyString());
    verify(inbox, never()).account();
  }

  @Test
  public void encryptedModeRejectsPlaintextOrUnverifiedInput() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    when(mp.checkSignature(timestamp, "nonce", "mock")).thenReturn(true);
    WxMpConfigStorage config = config();
    when(mp.getWxMpConfigStorage()).thenReturn(config);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    mvc.perform(signed(post(URL)).content(XML)).andExpect(status().isForbidden());
    mvc.perform(signed(post(URL)).param("encrypt_type", "aes").content(XML)).andExpect(status().isForbidden());
    String envelope = new WxMpCryptUtil(config).encrypt(XML);
    mvc.perform(signed(post(URL)).param("encrypt_type", "aes").param("msg_signature", "invalid")
        .content(envelope)).andExpect(status().isForbidden());
    verifyNoInteractions(inbox);
  }

  @Test
  public void welcomeUsesEventTimeInsteadOfMessageId() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    when(mp.checkSignature(timestamp, "nonce", "mock")).thenReturn(true);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    when(inbox.account()).thenReturn("account");
    Map<String, String> replies = new HashMap<>();
    when(inbox.welcomeOnce(anyString(), anyString(), anyLong())).thenAnswer(call -> {
      String key = call.getArgument(0) + ":subscribe:" + call.getArgument(1) + ":" + call.getArgument(2);
      return replies.computeIfAbsent(key, ignored -> "欢迎关注" + (replies.size() + 1));
    });
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    for (String event : new String[]{FOLLOW, FOLLOW, FOLLOW.replace("1700000000", "1700000001")}) {
      String body = mvc.perform(signed(post(URL)).content(event)).andExpect(status().isOk())
          .andReturn().getResponse().getContentAsString();
      WxMpXmlMessage response = WxMpXmlMessage.fromXml(body);
      assertEquals(response.getFromUser(), "account");
      assertEquals(response.getToUser(), "sender");
      assertEquals(response.getContent(), event.equals(FOLLOW) ? "欢迎关注1" : "欢迎关注2");
    }
    assertEquals(replies.size(), 2);
    verify(inbox, times(2)).welcomeOnce("account", "sender", 1700000000L);
    verify(inbox).welcomeOnce("account", "sender", 1700000001L);
    verify(inbox, never()).replyOnce(anyString(), anyLong(), anyString(), anyString());
  }

  @Test
  public void welcomeRequiresVerifiedSubscriptionForThisAccount() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    MpMessageService.Inbox inbox = mock(MpMessageService.Inbox.class);
    when(inbox.account()).thenReturn("account");
    when(inbox.welcomeOnce(anyString(), anyString(), anyLong())).thenCallRealMethod();
    MockMvc mvc = MockMvcBuilders.standaloneSetup(new MpMessageController(new MpMessageService(mp, inbox))).build();
    mvc.perform(signed(post(URL)).content(FOLLOW)).andExpect(status().isForbidden());
    when(mp.checkSignature(timestamp, "nonce", "mock")).thenReturn(true);
    for (String invalid : new String[]{FOLLOW.replace("account", "other"), FOLLOW.replace("1700000000", "0"),
        FOLLOW.replace("<CreateTime>1700000000</CreateTime>", "")}) {
      mvc.perform(signed(post(URL)).content(invalid)).andExpect(status().isBadRequest());
    }
    for (String event : new String[]{"unsubscribe", "SCAN", "subscribe_msg_popup_event"}) {
      mvc.perform(signed(post(URL)).content(FOLLOW.replace("subscribe", event))).andExpect(content().string("success"));
    }
    verify(inbox, never()).welcomeOnce(anyString(), anyString(), anyLong());
    mvc.perform(signed(post(URL)).content(FOLLOW)).andExpect(content().string("success"));
    verify(inbox).welcomeOnce("account", "sender", 1700000000L);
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
