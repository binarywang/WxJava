package me.chanjar.weixin.cp.bean.intelligentrobot;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 企业微信智能机器人回调消息与事件.
 *
 * <p>官方文档:
 * <a href="https://developer.work.weixin.qq.com/document/path/100719">接收消息</a>、
 * <a href="https://developer.work.weixin.qq.com/document/path/101027">接收事件</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"responseUrl", "text", "voice", "mixed", "quote", "event"})
public class WxCpIntelligentRobotMessage implements Serializable {
  private static final long serialVersionUID = -1L;

  /**
   * 事件消息类型常量.
   */
  public static final String MSG_TYPE_EVENT = "event";

  /**
   * 进入会话事件类型常量.
   */
  public static final String EVENT_TYPE_ENTER_CHAT = "enter_chat";

  /**
   * 模板卡片事件类型常量.
   */
  public static final String EVENT_TYPE_TEMPLATE_CARD_EVENT = "template_card_event";

  /**
   * 用户反馈事件类型常量.
   */
  public static final String EVENT_TYPE_FEEDBACK_EVENT = "feedback_event";

  /**
   * 本次回调的唯一性标志.
   */
  @SerializedName("msgid")
  private String msgId;

  /**
   * 本次回调事件产生的时间（秒级时间戳）.
   */
  @SerializedName("create_time")
  private Long createTime;

  /**
   * 智能机器人id.
   */
  @SerializedName("aibotid")
  private String aiBotId;

  /**
   * 会话id，仅群聊类型时返回.
   */
  @SerializedName("chatid")
  private String chatId;

  /**
   * 会话类型，single/group.
   */
  @SerializedName("chattype")
  private String chatType;

  /**
   * 消息发送者.
   */
  @SerializedName("from")
  private From from;

  /**
   * 支持主动回复消息的临时url.
   */
  @SerializedName("response_url")
  private String responseUrl;

  /**
   * 消息类型.
   */
  @SerializedName("msgtype")
  private String msgType;

  @SerializedName("text")
  private Text text;

  @SerializedName("image")
  private Image image;

  @SerializedName("mixed")
  private Mixed mixed;

  @SerializedName("voice")
  private Voice voice;

  @SerializedName("file")
  private FileInfo file;

  @SerializedName("video")
  private Video video;

  @SerializedName("quote")
  private Quote quote;

  @SerializedName("stream")
  private Stream stream;

  /**
   * 事件结构体，当 msgtype 为 event 时返回.
   */
  @SerializedName("event")
  private Event event;

  public static WxCpIntelligentRobotMessage fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpIntelligentRobotMessage.class);
  }

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class From implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 操作者的 corpid，若为企业内部智能机器人不返回.
     */
    @SerializedName("corpid")
    private String corpId;

    @SerializedName("userid")
    private String userid;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"content"})
  public static class Text implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("content")
    private String content;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"url"})
  public static class Image implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("url")
    private String url;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"content"})
  public static class Voice implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("content")
    private String content;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"url"})
  public static class FileInfo implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("url")
    private String url;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"url"})
  public static class Video implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("url")
    private String url;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class Stream implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("id")
    private String id;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"msgItem"})
  public static class Mixed implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("msg_item")
    private List<MixedItem> msgItem;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"text", "image"})
  public static class MixedItem implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("msgtype")
    private String msgType;

    @SerializedName("text")
    private Text text;

    @SerializedName("image")
    private Image image;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"text", "image", "mixed", "voice", "file", "video"})
  public static class Quote implements Serializable {
    private static final long serialVersionUID = -1L;

    @SerializedName("msgtype")
    private String msgType;

    @SerializedName("text")
    private Text text;

    @SerializedName("image")
    private Image image;

    @SerializedName("mixed")
    private Mixed mixed;

    @SerializedName("voice")
    private Voice voice;

    @SerializedName("file")
    private FileInfo file;

    @SerializedName("video")
    private Video video;
  }

  /**
   * 智能机器人回调事件结构体.
   * 官方文档: https://developer.work.weixin.qq.com/document/path/101027
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"feedbackEvent"})
  public static class Event implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 事件类型，例如 enter_chat、template_card_event、feedback_event.
     */
    @SerializedName("eventtype")
    private String eventType;

    /**
     * 进入会话事件结构体（enter_chat 时保留扩展占位）.
     */
    @SerializedName("enter_chat")
    private EnterChat enterChat;

    /**
     * 模板卡片交互事件结构体（eventtype 为 template_card_event 时返回）.
     */
    @SerializedName("template_card_event")
    private TemplateCardEvent templateCardEvent;

    /**
     * 用户反馈事件结构体（eventtype 为 feedback_event 时返回）.
     */
    @SerializedName("feedback_event")
    private FeedbackEvent feedbackEvent;
  }

  /**
   * 进入会话事件结构体（enter_chat）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class EnterChat implements Serializable {
    private static final long serialVersionUID = -1L;
  }

  /**
   * 模板卡片事件结构体（template_card_event）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class TemplateCardEvent implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 模板卡片的模板类型（如 button_interaction、vote_interaction、multiple_interaction、text_notice、news_notice）.
     */
    @SerializedName("card_type")
    private String cardType;

    /**
     * 用户点击的按钮或菜单事件 key.
     */
    @SerializedName("event_key")
    private String eventKey;

    /**
     * 用户点击的交互模板卡片的 task_id.
     */
    @SerializedName("task_id")
    private String taskId;

    /**
     * 用户点击提交的选择框数据.
     */
    @SerializedName("selected_items")
    private SelectedItems selectedItems;
  }

  /**
   * 模板卡片选择框集合结构体.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class SelectedItems implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 选择框选项列表.
     */
    @SerializedName("selected_item")
    private List<SelectedItem> selectedItem;
  }

  /**
   * 模板卡片单个选择框结构体.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class SelectedItem implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 用户点击提交的选择框的 key 值.
     */
    @SerializedName("question_key")
    private String questionKey;

    /**
     * 用户在选择框选择的数据.
     */
    @SerializedName("option_ids")
    private OptionIds optionIds;
  }

  /**
   * 模板卡片选择项 ID 集合.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class OptionIds implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 选中的选项 key 列表.
     */
    @SerializedName("option_id")
    private List<String> optionId;
  }

  /**
   * 用户反馈事件结构体（feedback_event）.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"content"})
  public static class FeedbackEvent implements Serializable {
    private static final long serialVersionUID = -1L;

    /**
     * 回复消息设置的反馈 id.
     */
    @SerializedName("id")
    private String id;

    /**
     * 反馈的类型：1-准确，2-不准确，3-取消准确/不准确.
     */
    @SerializedName("type")
    private Integer type;

    /**
     * 用户输入的反馈内容，仅不准确反馈类型支持返回.
     */
    @SerializedName("content")
    private String content;

    /**
     * 用户选择的负反馈原因列表：1-与问题无关，2-内容不完整，3-内容有错误，4-数据分析错误.
     */
    @SerializedName("inaccurate_reason_list")
    private List<Integer> inaccurateReasonList;
  }
}
