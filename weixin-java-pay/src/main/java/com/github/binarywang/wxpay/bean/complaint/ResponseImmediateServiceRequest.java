package com.github.binarywang.wxpay.bean.complaint;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信消费者投诉2.0 - 回复需要即时服务的投诉单请求参数.
 *
 * <p>官方接口文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4017151596">回复需要即时服务的投诉单</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"message"})
public class ResponseImmediateServiceRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 投诉单号（路径参数，可选传入；也可通过重载方法参数传入，由请求拼装层排除，不发送至 JSON 请求体）.
   */
  @SerializedName("complaint_id")
  private String complaintId;

  /**
   * 被诉商户号（必填）.
   */
  @SerializedName("complainted_mchid")
  private String complaintedMchid;

  /**
   * 消息内容（必填）.
   */
  @SerializedName("message")
  private NormalMessage message;

  /**
   * 幂等 ID（必填，相同 idempotent_id 的请求只会被处理一次）.
   */
  @SerializedName("idempotent_id")
  private String idempotentId;

  /**
   * 新版消息内容.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @ToString(exclude = {"blocks", "customData"})
  public static class NormalMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息内容块列表.
     */
    @SerializedName("blocks")
    private List<Block> blocks;

    /**
     * 发送者身份类别：UNKNOWN、MANUAL（人工）、MACHINE（机器）.
     */
    @SerializedName("sender_identity")
    private String senderIdentity;

    /**
     * 自定义透传信息（最多 4096 字符）.
     */
    @SerializedName("custom_data")
    private String customData;
  }

  /**
   * 消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Block implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息块类型：TEXT、IMAGE、LINK、FAQ_LIST、BUTTON、BUTTON_GROUP.
     */
    @SerializedName("type")
    private String type;

    /**
     * 文本消息块（type 为 TEXT 时使用）.
     */
    @SerializedName("text")
    private Text text;

    /**
     * 图片消息块（type 为 IMAGE 时使用）.
     */
    @SerializedName("image")
    private Image image;

    /**
     * 链接消息块（type 为 LINK 时使用）.
     */
    @SerializedName("link")
    private Link link;

    /**
     * FAQ 列表消息块（type 为 FAQ_LIST 时使用）.
     */
    @SerializedName("faq_list")
    private FaqList faqList;

    /**
     * 按钮消息块（type 为 BUTTON 时使用）.
     */
    @SerializedName("button")
    private Button button;

    /**
     * 按钮组消息块（type 为 BUTTON_GROUP 时使用）.
     */
    @SerializedName("button_group")
    private ButtonGroup buttonGroup;
  }

  /**
   * 文本消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Text implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文字内容.
     */
    @SerializedName("text")
    private String text;

    /**
     * 文本颜色：DEFAULT、SECONDARY.
     */
    @SerializedName("color")
    private String color;

    /**
     * 是否粗体.
     */
    @SerializedName("is_bold")
    private Boolean isBold;
  }

  /**
   * 图片消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Image implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 媒体 ID.
     */
    @SerializedName("media_id")
    private String mediaId;

    /**
     * 图片样式类型：IMAGE_STYLE_TYPE_NARROW（窄图）、IMAGE_STYLE_TYPE_WIDE（宽图）.
     */
    @SerializedName("image_style_type")
    private String imageStyleType;
  }

  /**
   * 链接消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Link implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 链接文案.
     */
    @SerializedName("text")
    private String text;

    /**
     * 点击动作.
     */
    @SerializedName("action")
    private ClickAction action;

    /**
     * 失效配置.
     */
    @SerializedName("invalid_info")
    private InvalidInfo invalidInfo;
  }

  /**
   * FAQ 列表消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class FaqList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * FAQ 列表.
     */
    @SerializedName("faqs")
    private List<FaqListItem> faqs;
  }

  /**
   * FAQ 列表项.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class FaqListItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * FAQ ID.
     */
    @SerializedName("faq_id")
    private String faqId;

    /**
     * FAQ 内容标题.
     */
    @SerializedName("faq_title")
    private String faqTitle;

    /**
     * 点击动作.
     */
    @SerializedName("action")
    private ClickAction action;
  }

  /**
   * 按钮消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Button implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 按钮文本.
     */
    @SerializedName("text")
    private String text;

    /**
     * 点击动作.
     */
    @SerializedName("action")
    private ClickAction action;

    /**
     * 失效配置.
     */
    @SerializedName("invalid_info")
    private InvalidInfo invalidInfo;
  }

  /**
   * 按钮组消息块.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ButtonGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 按钮列表.
     */
    @SerializedName("buttons")
    private List<InnerButton> buttons;

    /**
     * 按钮布局方式：LAYOUT_UNKNOWN、LAYOUT_HORIZONTAL、LAYOUT_VERTICAL.
     */
    @SerializedName("button_layout")
    private String buttonLayout;

    /**
     * 失效配置.
     */
    @SerializedName("invalid_info")
    private InvalidInfo invalidInfo;
  }

  /**
   * 按钮组中的单个按钮.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InnerButton implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 按钮文本.
     */
    @SerializedName("text")
    private String text;

    /**
     * 点击动作.
     */
    @SerializedName("action")
    private ClickAction action;
  }

  /**
   * 动作配置.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ClickAction implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 动作类型：ACTION_TYPE_SEND_MESSAGE、ACTION_TYPE_JUMP_URL、ACTION_TYPE_JUMP_MINI_PROGRAM.
     */
    @SerializedName("action_type")
    private String actionType;

    /**
     * 跳转链接.
     */
    @SerializedName("jump_url")
    private String jumpUrl;

    /**
     * 跳转小程序信息.
     */
    @SerializedName("mini_program_jump_info")
    private MiniProgramJump miniProgramJumpInfo;

    /**
     * 回复消息内容.
     */
    @SerializedName("message_info")
    private MessageInfo messageInfo;

    /**
     * 动作 ID.
     */
    @SerializedName("action_id")
    private String actionId;
  }

  /**
   * 失效配置.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class InvalidInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 过期时间（RFC3339 格式）.
     */
    @SerializedName("expired_time")
    private String expiredTime;

    /**
     * 是否可以多次点击.
     */
    @SerializedName("multi_clickable")
    private Boolean multiClickable;
  }

  /**
   * 跳转小程序信息.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class MiniProgramJump implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 小程序 AppID.
     */
    @SerializedName("appid")
    private String appid;

    /**
     * 小程序路径.
     */
    @SerializedName("path")
    private String path;
  }

  /**
   * 回复消息内容.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @ToString(exclude = {"content", "customData"})
  public static class MessageInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 回复的消息内容（必填）.
     */
    @SerializedName("content")
    private String content;

    /**
     * 自定义透传字段.
     */
    @SerializedName("custom_data")
    private String customData;
  }
}
