package me.chanjar.weixin.cp.bean.intelligentrobot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.message.TemplateCardMessage;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 智能机器人主动回复消息请求（通过回调返回的 response_url 调用）.
 * 官方文档: https://developer.work.weixin.qq.com/document/path/101138
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpIntelligentRobotResponseRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  public static final String MSG_TYPE_MARKDOWN = "markdown";
  public static final String MSG_TYPE_TEMPLATE_CARD = "template_card";

  /**
   * 消息类型，支持 markdown / template_card，必填.
   */
  @SerializedName("msgtype")
  private String msgType;

  /**
   * markdown 消息体，当 msgtype 为 markdown 时必填.
   */
  @SerializedName("markdown")
  private Markdown markdown;

  /**
   * 模板卡片结构体，当 msgtype 为 template_card 时必填.
   */
  @SerializedName("template_card")
  private JsonObject templateCard;

  /**
   * 回复给智能助理的信息，仅智能助理场景需要设置，选填.
   */
  @SerializedName("to_ai_assistant")
  private JsonObject toAiAssistant;

  /**
   * 构造 markdown 主动回复请求.
   *
   * @param content markdown 内容（UTF-8 编码最长不超过 20480 字节）
   * @return 主动回复请求对象
   */
  public static WxCpIntelligentRobotResponseRequest markdown(String content) {
    return markdown(content, null);
  }

  /**
   * 构造带反馈 ID 的 markdown 主动回复请求.
   *
   * @param content    markdown 内容（UTF-8 编码最长不超过 20480 字节）
   * @param feedbackId 反馈 ID（UTF-8 编码有效长度 256 字节以内，可空）
   * @return 主动回复请求对象
   */
  public static WxCpIntelligentRobotResponseRequest markdown(String content, String feedbackId) {
    Markdown md = new Markdown().setContent(content);
    if (feedbackId != null) {
      md.setFeedback(new Feedback().setId(feedbackId));
    }
    return new WxCpIntelligentRobotResponseRequest()
      .setMsgType(MSG_TYPE_MARKDOWN)
      .setMarkdown(md);
  }

  /**
   * 构造模板卡片主动回复请求.
   *
   * @param templateCard 模板卡片 JSON 对象
   * @return 主动回复请求对象
   */
  public static WxCpIntelligentRobotResponseRequest templateCard(JsonObject templateCard) {
    return new WxCpIntelligentRobotResponseRequest()
      .setMsgType(MSG_TYPE_TEMPLATE_CARD)
      .setTemplateCard(templateCard);
  }

  /**
   * 构造模板卡片主动回复请求，并按需附加反馈 ID.
   *
   * @param templateCard 模板卡片 DTO
   * @param feedbackId   反馈 ID（UTF-8 编码有效长度 256 字节以内，可空）
   * @return 主动回复请求对象
   */
  public static WxCpIntelligentRobotResponseRequest templateCard(
      TemplateCardMessage.TemplateCardDTO templateCard, String feedbackId) {
    JsonObject cardJson = null;
    if (templateCard != null) {
      JsonElement element = WxCpGsonBuilder.create().toJsonTree(templateCard);
      cardJson = element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
      if (feedbackId != null) {
        JsonObject feedbackJson = new JsonObject();
        feedbackJson.addProperty("id", feedbackId);
        cardJson.add("feedback", feedbackJson);
      }
    }
    return templateCard(cardJson);
  }

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * markdown 消息内容.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Markdown implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息内容，最长不超过 20480 个字节，UTF-8 编码，必填.
     */
    @SerializedName("content")
    private String content;

    /**
     * 用户反馈配置，选填.
     */
    @SerializedName("feedback")
    private Feedback feedback;
  }

  /**
   * 消息反馈信息.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Feedback implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 反馈 ID，有效长度 256 字节以内，UTF-8 编码，选填.
     */
    @SerializedName("id")
    private String id;
  }
}
