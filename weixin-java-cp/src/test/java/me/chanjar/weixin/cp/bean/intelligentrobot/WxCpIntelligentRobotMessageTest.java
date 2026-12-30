package me.chanjar.weixin.cp.bean.intelligentrobot;

import org.testng.annotations.Test;

import java.util.Arrays;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;

/**
 * 智能机器人回调消息与事件测试.
 */
public class WxCpIntelligentRobotMessageTest {

  @Test
  public void testFromJsonWithEnterChatEvent() {
    String json = "{"
      + "\"msgid\":\"CAIQ16HMjQYY\\/NGagIOAgAMgq4KM0AI=\","
      + "\"create_time\":1700000000,"
      + "\"aibotid\":\"AIBOTID\","
      + "\"from\":{\"corpid\":\"wpxxxx\",\"userid\":\"USERID\"},"
      + "\"msgtype\":\"event\","
      + "\"event\":{\"eventtype\":\"enter_chat\"}"
      + "}";

    WxCpIntelligentRobotMessage message = WxCpIntelligentRobotMessage.fromJson(json);
    assertEquals(message.getCreateTime(), Long.valueOf(1700000000L));
    assertEquals(message.getMsgType(), WxCpIntelligentRobotMessage.MSG_TYPE_EVENT);
    assertNotNull(message.getFrom());
    assertEquals(message.getFrom().getCorpId(), "wpxxxx");
    assertEquals(message.getFrom().getUserid(), "USERID");
    assertNotNull(message.getEvent());
    assertEquals(message.getEvent().getEventType(), WxCpIntelligentRobotMessage.EVENT_TYPE_ENTER_CHAT);
    assertNull(message.getEvent().getTemplateCardEvent());
    assertNull(message.getEvent().getFeedbackEvent());
  }

  @Test
  public void testFromJsonWithTemplateCardEvent() {
    String json = "{"
      + "\"msgid\":\"msg_card_1\","
      + "\"create_time\":1700000001,"
      + "\"aibotid\":\"bot_1\","
      + "\"from\":{\"corpid\":\"CORPID\",\"userid\":\"USERID\"},"
      + "\"chatid\":\"CHATID\","
      + "\"chattype\":\"group\","
      + "\"response_url\":\"https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=SECRET_RESP\","
      + "\"msgtype\":\"event\","
      + "\"event\":{"
      + "\"eventtype\":\"template_card_event\","
      + "\"template_card_event\":{"
      + "\"card_type\":\"multiple_interaction\","
      + "\"event_key\":\"button_replace_text\","
      + "\"task_id\":\"fBmjTL7ErRCQSNA6GZKMlcFiWX1shOvg\","
      + "\"selected_items\":{\"selected_item\":["
      + "{\"question_key\":\"q1\",\"option_ids\":{\"option_id\":[\"opt1\",\"opt2\"]}},"
      + "{\"question_key\":\"q2\",\"option_ids\":{\"option_id\":[\"opt3\"]}}"
      + "]}"
      + "}"
      + "}"
      + "}";

    WxCpIntelligentRobotMessage message = WxCpIntelligentRobotMessage.fromJson(json);
    assertEquals(message.getMsgType(), WxCpIntelligentRobotMessage.MSG_TYPE_EVENT);
    assertNotNull(message.getEvent());
    assertEquals(message.getEvent().getEventType(), WxCpIntelligentRobotMessage.EVENT_TYPE_TEMPLATE_CARD_EVENT);
    WxCpIntelligentRobotMessage.TemplateCardEvent cardEvent = message.getEvent().getTemplateCardEvent();
    assertNotNull(cardEvent);
    assertEquals(cardEvent.getCardType(), "multiple_interaction");
    assertEquals(cardEvent.getEventKey(), "button_replace_text");
    assertEquals(cardEvent.getTaskId(), "fBmjTL7ErRCQSNA6GZKMlcFiWX1shOvg");
    assertNotNull(cardEvent.getSelectedItems());
    assertEquals(cardEvent.getSelectedItems().getSelectedItem().size(), 2);
    assertEquals(cardEvent.getSelectedItems().getSelectedItem().get(0).getQuestionKey(), "q1");
    assertEquals(cardEvent.getSelectedItems().getSelectedItem().get(0).getOptionIds().getOptionId(),
      Arrays.asList("opt1", "opt2"));
    assertEquals(cardEvent.getSelectedItems().getSelectedItem().get(1).getOptionIds().getOptionId(),
      Arrays.asList("opt3"));
    assertFalse(message.toString().contains("SECRET_RESP"));
  }

  @Test
  public void testFromJsonWithFeedbackEvent() {
    String json = "{"
      + "\"msgid\":\"msg_fb_1\","
      + "\"create_time\":1700000002,"
      + "\"aibotid\":\"AIBOTID\","
      + "\"chatid\":\"CHATID\","
      + "\"chattype\":\"group\","
      + "\"from\":{\"userid\":\"USERID\"},"
      + "\"msgtype\":\"event\","
      + "\"event\":{"
      + "\"eventtype\":\"feedback_event\","
      + "\"feedback_event\":{"
      + "\"id\":\"FEEDBACKID\","
      + "\"type\":2,"
      + "\"content\":\"敏感反馈内容不应打印\","
      + "\"inaccurate_reason_list\":[2,4]"
      + "}"
      + "}"
      + "}";

    WxCpIntelligentRobotMessage message = WxCpIntelligentRobotMessage.fromJson(json);
    assertEquals(message.getMsgType(), WxCpIntelligentRobotMessage.MSG_TYPE_EVENT);
    assertNotNull(message.getEvent());
    assertEquals(message.getEvent().getEventType(), WxCpIntelligentRobotMessage.EVENT_TYPE_FEEDBACK_EVENT);
    WxCpIntelligentRobotMessage.FeedbackEvent feedback = message.getEvent().getFeedbackEvent();
    assertNotNull(feedback);
    assertEquals(feedback.getId(), "FEEDBACKID");
    assertEquals(feedback.getType(), Integer.valueOf(2));
    assertEquals(feedback.getContent(), "敏感反馈内容不应打印");
    assertEquals(feedback.getInaccurateReasonList(), Arrays.asList(Integer.valueOf(2), Integer.valueOf(4)));
    assertFalse(message.toString().contains("敏感反馈内容不应打印"));
    assertFalse(feedback.toString().contains("敏感反馈内容不应打印"));
  }

  @Test
  public void testFromJsonWithTextMessage() {
    String json = "{"
      + "\"msgid\":\"msg_1\","
      + "\"aibotid\":\"bot_1\","
      + "\"chatid\":\"chat_1\","
      + "\"chattype\":\"group\","
      + "\"from\":{\"userid\":\"zhangsan\"},"
      + "\"response_url\":\"https://example.com/reply\","
      + "\"msgtype\":\"text\","
      + "\"text\":{\"content\":\"@robot hello\"}"
      + "}";

    WxCpIntelligentRobotMessage message = WxCpIntelligentRobotMessage.fromJson(json);
    assertEquals(message.getMsgId(), "msg_1");
    assertEquals(message.getAiBotId(), "bot_1");
    assertEquals(message.getChatId(), "chat_1");
    assertEquals(message.getChatType(), "group");
    assertNotNull(message.getFrom());
    assertEquals(message.getFrom().getUserid(), "zhangsan");
    assertEquals(message.getResponseUrl(), "https://example.com/reply");
    assertEquals(message.getMsgType(), "text");
    assertNotNull(message.getText());
    assertEquals(message.getText().getContent(), "@robot hello");
    assertFalse(message.toString().contains("@robot hello"));
    assertFalse(message.toString().contains("https://example.com/reply"));
    assertNull(message.getMixed());
    assertNull(message.getStream());
  }

  @Test
  public void testFromJsonWithMixedAndQuote() {
    String json = "{"
      + "\"msgid\":\"msg_2\","
      + "\"aibotid\":\"bot_2\","
      + "\"chattype\":\"single\","
      + "\"from\":{\"userid\":\"lisi\"},"
      + "\"msgtype\":\"mixed\","
      + "\"mixed\":{\"msg_item\":["
      + "{\"msgtype\":\"text\",\"text\":{\"content\":\"hello\"}},"
      + "{\"msgtype\":\"image\",\"image\":{\"url\":\"https://example.com/1.png\"}}"
      + "]},"
      + "\"quote\":{\"msgtype\":\"text\",\"text\":{\"content\":\"quoted\"}}"
      + "}";

    WxCpIntelligentRobotMessage message = WxCpIntelligentRobotMessage.fromJson(json);
    assertEquals(message.getMsgType(), "mixed");
    assertNotNull(message.getMixed());
    assertNotNull(message.getMixed().getMsgItem());
    assertEquals(message.getMixed().getMsgItem().size(), 2);
    assertEquals(message.getMixed().getMsgItem().get(0).getMsgType(), "text");
    assertEquals(message.getMixed().getMsgItem().get(0).getText().getContent(), "hello");
    assertEquals(message.getMixed().getMsgItem().get(1).getMsgType(), "image");
    assertEquals(message.getMixed().getMsgItem().get(1).getImage().getUrl(), "https://example.com/1.png");
    assertNotNull(message.getQuote());
    assertEquals(message.getQuote().getMsgType(), "text");
    assertEquals(message.getQuote().getText().getContent(), "quoted");

    String serialized = message.toJson();
    WxCpIntelligentRobotMessage deserialized = WxCpIntelligentRobotMessage.fromJson(serialized);
    assertEquals(deserialized.getAiBotId(), "bot_2");
    assertEquals(deserialized.getFrom().getUserid(), "lisi");
    assertEquals(deserialized.getMixed().getMsgItem().size(), 2);
    assertFalse(message.toString().contains("https://example.com/1.png"));
    assertFalse(message.toString().contains("quoted"));
  }
}
