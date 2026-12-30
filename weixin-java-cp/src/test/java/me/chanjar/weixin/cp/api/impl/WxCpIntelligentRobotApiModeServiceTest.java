package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.intelligentrobot.WxCpIntelligentRobotMessage;
import me.chanjar.weixin.cp.bean.intelligentrobot.WxCpIntelligentRobotResponseRequest;
import me.chanjar.weixin.cp.bean.message.TemplateCardMessage;
import me.chanjar.weixin.cp.util.crypto.WxCpIntelligentRobotCryptUtil;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpIntelligentRobotApiModeServiceTest {
  private static final String TOKEN = "test-token";
  private static final String AES_KEY = "abcdefghijklmnopqrstuvwxyz0123456789ABCDEFA";
  private static final String AI_BOT_ID = "bot_1";
  private static final String TIMESTAMP = "1710000000";
  private static final String NONCE = "test-nonce";

  @Test
  public void shouldParseEncryptedCallbackMessage() {
    String callbackJson = "{\"msgid\":\"msg_1\",\"aibotid\":\"bot_1\",\"msgtype\":\"text\","
      + "\"from\":{\"userid\":\"user_1\"},\"text\":{\"content\":\"hello\"}}";
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY, AI_BOT_ID);
    JsonObject encrypted = GsonParser.parse(cryptUtil.encrypt(callbackJson, TIMESTAMP, NONCE));
    WxCpIntelligentRobotServiceImpl service = new WxCpIntelligentRobotServiceImpl(mock(WxCpService.class));

    WxCpIntelligentRobotMessage message = service.parseEncryptedCallbackMessage(
      encrypted.get("msg_signature").getAsString(), TIMESTAMP, NONCE, encrypted.get("encrypt").getAsString(),
      TOKEN, AES_KEY, AI_BOT_ID);

    assertEquals(message.getMsgId(), "msg_1");
    assertEquals(message.getText().getContent(), "hello");
  }

  @Test
  public void shouldReplyThroughResponseUrlWithoutAccessToken() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    when(cpService.postWithoutToken(anyString(), anyString())).thenReturn("ok");
    WxCpIntelligentRobotServiceImpl service = new WxCpIntelligentRobotServiceImpl(cpService);
    String responseUrl = "https://example.com/response";
    String plainJson = "{\"msgtype\":\"text\"}";

    assertEquals(service.replyMessage(responseUrl, plainJson, TOKEN, AES_KEY, AI_BOT_ID, TIMESTAMP, NONCE), "ok");

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).postWithoutToken(org.mockito.ArgumentMatchers.eq(responseUrl), bodyCaptor.capture());
    JsonObject encrypted = GsonParser.parse(bodyCaptor.getValue());
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY, AI_BOT_ID);
    assertEquals(cryptUtil.decrypt(encrypted.get("msg_signature").getAsString(), TIMESTAMP, NONCE,
      encrypted.get("encrypt").getAsString()), plainJson);
  }

  @Test
  public void shouldRespondMarkdownThroughResponseUrl() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    when(cpService.postWithoutToken(anyString(), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpIntelligentRobotServiceImpl service = new WxCpIntelligentRobotServiceImpl(cpService);
    String responseUrl = "https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=CODE_123";
    JsonObject toAiAssistant = new JsonObject();
    toAiAssistant.addProperty("session_id", "sess_1");
    WxCpIntelligentRobotResponseRequest request = WxCpIntelligentRobotResponseRequest
      .markdown("# hello", "FEEDBACK_1")
      .setToAiAssistant(toAiAssistant);

    String result = service.respond(responseUrl, request);
    assertEquals(result, "{\"errcode\":0,\"errmsg\":\"ok\"}");

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).postWithoutToken(org.mockito.ArgumentMatchers.eq(responseUrl), bodyCaptor.capture());
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("msgtype").getAsString(), "markdown");
    assertEquals(body.getAsJsonObject("markdown").get("content").getAsString(), "# hello");
    assertEquals(body.getAsJsonObject("markdown").getAsJsonObject("feedback").get("id").getAsString(), "FEEDBACK_1");
    assertEquals(body.getAsJsonObject("to_ai_assistant").get("session_id").getAsString(), "sess_1");
  }

  @Test
  public void shouldRespondTemplateCardThroughResponseUrl() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    when(cpService.postWithoutToken(anyString(), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpIntelligentRobotServiceImpl service = new WxCpIntelligentRobotServiceImpl(cpService);
    String responseUrl = "https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=CODE_456";

    TemplateCardMessage.TemplateCardDTO card = new TemplateCardMessage.TemplateCardDTO();
    card.setCardType("text_notice");
    WxCpIntelligentRobotResponseRequest request = WxCpIntelligentRobotResponseRequest
      .templateCard(card, "CARD_FB_1");

    service.respond(responseUrl, request);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).postWithoutToken(org.mockito.ArgumentMatchers.eq(responseUrl), bodyCaptor.capture());
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("msgtype").getAsString(), "template_card");
    assertEquals(body.getAsJsonObject("template_card").get("card_type").getAsString(), "text_notice");
    assertEquals(body.getAsJsonObject("template_card").getAsJsonObject("feedback").get("id").getAsString(),
      "CARD_FB_1");
  }

  @Test
  public void shouldRejectInvalidRespondRequestAndSanitizeErrors() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpIntelligentRobotServiceImpl service = new WxCpIntelligentRobotServiceImpl(cpService);
    String secretUrl = "ftp://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=SECRET_CODE_999";

    try {
      service.respond(secretUrl, WxCpIntelligentRobotResponseRequest.markdown("ok"));
      fail("Expected invalid responseUrl failure");
    } catch (IllegalArgumentException e) {
      assertFalse(e.getMessage().contains("SECRET_CODE_999"));
    }

    byte[] overMarkdown = new byte[20481];
    Arrays.fill(overMarkdown, (byte) 'a');
    try {
      service.respond("https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=C1",
        WxCpIntelligentRobotResponseRequest.markdown(new String(overMarkdown, StandardCharsets.UTF_8)));
      fail("Expected markdown byte limit failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("20480"));
    }

    byte[] overFeedback = new byte[257];
    Arrays.fill(overFeedback, (byte) 'b');
    try {
      service.respond("https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=C1",
        WxCpIntelligentRobotResponseRequest.markdown("ok", new String(overFeedback, StandardCharsets.UTF_8)));
      fail("Expected feedback byte limit failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("256"));
    }

    String validUrl = "https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=SECRET_CODE_888";
    when(cpService.postWithoutToken(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "invalid " + validUrl)));
    try {
      service.respond(validUrl, WxCpIntelligentRobotResponseRequest.markdown("ok"));
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_CODE_888"));
    }
  }

  @Test
  public void shouldVerifyUrlParseJsonEnvelopeAndEncryptPassiveReply() {
    WxCpIntelligentRobotServiceImpl service = new WxCpIntelligentRobotServiceImpl(mock(WxCpService.class));
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(TOKEN, AES_KEY);

    // 1. 验证 GET echostr URL 校验（ReceiveId 为空字符串）
    String echoPlain = "echo_123456";
    JsonObject echoEncrypted = GsonParser.parse(cryptUtil.encryptPassiveReply(echoPlain, TIMESTAMP, NONCE));
    assertEquals(service.verifyUrl(echoEncrypted.get("msgsignature").getAsString(), TIMESTAMP, NONCE,
      echoEncrypted.get("encrypt").getAsString(), TOKEN, AES_KEY), echoPlain);

    // 2. 验证解析 {"encrypt": "..."} JSON 信封（事件回调）
    String eventJson = "{\"msgid\":\"evt_1\",\"create_time\":1700000000,\"aibotid\":\"bot_1\","
      + "\"from\":{\"corpid\":\"wpxxxx\",\"userid\":\"user_1\"},\"msgtype\":\"event\","
      + "\"event\":{\"eventtype\":\"enter_chat\"}}";
    JsonObject eventEncrypted = GsonParser.parse(cryptUtil.encryptPassiveReply(eventJson, TIMESTAMP, NONCE));
    String postEnvelope = "{\"encrypt\":\"" + eventEncrypted.get("encrypt").getAsString() + "\"}";
    WxCpIntelligentRobotMessage parsed = service.parseEncryptedCallbackMessage(
      eventEncrypted.get("msgsignature").getAsString(), TIMESTAMP, NONCE, postEnvelope, TOKEN, AES_KEY);
    assertEquals(parsed.getMsgType(), WxCpIntelligentRobotMessage.MSG_TYPE_EVENT);
    assertEquals(parsed.getEvent().getEventType(), WxCpIntelligentRobotMessage.EVENT_TYPE_ENTER_CHAT);
    assertEquals(parsed.getFrom().getCorpId(), "wpxxxx");

    // 3. 验证符合 101033 规范的被动回复加密 JSON（msgsignature + 秒级数字 timestamp）
    String passiveReplyPlain = "{\"msgtype\":\"text\",\"text\":{\"content\":\"hello\"}}";
    JsonObject passiveReply = GsonParser.parse(
      service.encryptPassiveReply(passiveReplyPlain, TOKEN, AES_KEY, TIMESTAMP, NONCE));
    assertTrue(passiveReply.has("msgsignature"));
    assertEquals(passiveReply.get("timestamp").getAsLong(), 1710000000L);
    assertEquals(cryptUtil.decrypt(passiveReply.get("msgsignature").getAsString(), TIMESTAMP, NONCE,
      passiveReply.get("encrypt").getAsString()), passiveReplyPlain);
  }
}
