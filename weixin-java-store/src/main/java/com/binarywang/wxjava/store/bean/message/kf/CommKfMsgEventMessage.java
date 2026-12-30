package com.binarywang.wxjava.store.bean.message.kf;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 商家自研客服消息事件（commkf_send_msg_to_kf）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/kf_callback/kf_msg_event.html">客服消息事件</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class CommKfMsgEventMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 用户发送该条消息绑定的单调自增 msg_id（为避免与父类 {@link WxStoreMessage#getMsgId()} 返回类型冲突命名为 kfMsgId）
   */
  @JsonProperty("msg_id")
  @JacksonXmlProperty(localName = "msg_id")
  private String kfMsgId;

  /**
   * 消息类型结构
   */
  @JsonProperty("msg_type")
  @JacksonXmlProperty(localName = "msg_type")
  private MsgTypeInfo msgTypeInfo;

  /**
   * 事件类型结构
   */
  @JsonProperty("msg_event")
  @JacksonXmlProperty(localName = "msg_event")
  private MsgEventInfo msgEventInfo;

  /**
   * 文本消息结构（msg_type 为 text 时返回）
   */
  @JsonProperty("text")
  @JacksonXmlProperty(localName = "text")
  private TextInfo text;

  /**
   * 视频消息结构（msg_type 为 video 时返回）
   */
  @JsonProperty("video")
  @JacksonXmlProperty(localName = "video")
  private VideoInfo video;

  /**
   * 图片消息结构（msg_type 为 image 时返回）
   */
  @JsonProperty("image")
  @JacksonXmlProperty(localName = "image")
  private ImageInfo image;

  /**
   * 文件消息结构（msg_type 为 file 时返回）
   */
  @JsonProperty("file")
  @JacksonXmlProperty(localName = "file")
  private FileInfo file;

  /**
   * 商品卡片分享结构（msg_type 为 product_share 时返回）
   */
  @JsonProperty("product_share")
  @JacksonXmlProperty(localName = "product_share")
  private ProductShareInfo productShare;

  /**
   * 订单卡片分享结构（msg_type 为 order_share 时返回）
   */
  @JsonProperty("order_share")
  @JacksonXmlProperty(localName = "order_share")
  private OrderShareInfo orderShare;

  /**
   * 语音消息结构（msg_type 为 voice 时返回）
   */
  @JsonProperty("voice")
  @JacksonXmlProperty(localName = "voice")
  private VoiceInfo voice;

  /**
   * 用户的 UnionID
   */
  @JsonProperty("union_id")
  @JacksonXmlProperty(localName = "union_id")
  private String unionId;

  /**
   * 引用消息结构（msg_type 为 reference 时返回）
   */
  @JsonProperty("reference")
  @JacksonXmlProperty(localName = "reference")
  private ReferenceInfo reference;

  /**
   * 满意度评价结果结构（msg_event 为 EVENT_TYPE_EVALUATE_RESULT 时返回）
   */
  @JsonProperty("evaluate_result")
  @JacksonXmlProperty(localName = "evaluate_result")
  private EvaluateResultInfo evaluateResult;

  @Override
  public String toString() {
    return "CommKfMsgEventMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ", kfMsgId=" + kfMsgId + ")";
  }

  /**
   * 消息类型标记对象
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class MsgTypeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("text")
    @JacksonXmlProperty(localName = "text")
    private Object text;

    @JsonProperty("video")
    @JacksonXmlProperty(localName = "video")
    private Object video;

    @JsonProperty("image")
    @JacksonXmlProperty(localName = "image")
    private Object image;

    @JsonProperty("file")
    @JacksonXmlProperty(localName = "file")
    private Object file;

    @JsonProperty("product_share")
    @JacksonXmlProperty(localName = "product_share")
    private Object productShare;

    @JsonProperty("order_share")
    @JacksonXmlProperty(localName = "order_share")
    private Object orderShare;

    @JsonProperty("voice")
    @JacksonXmlProperty(localName = "voice")
    private Object voice;

    @JsonProperty("reference")
    @JacksonXmlProperty(localName = "reference")
    private Object reference;
  }

  /**
   * 事件类型标记对象
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class MsgEventInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("EVENT_TYPE_SEND_MSG")
    @JacksonXmlProperty(localName = "EVENT_TYPE_SEND_MSG")
    private Object eventTypeSendMsg;

    @JsonProperty("EVENT_TYPE_EVALUATE_RESULT")
    @JacksonXmlProperty(localName = "EVENT_TYPE_EVALUATE_RESULT")
    private Object eventTypeEvaluateResult;
  }

  /**
   * 文本消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class TextInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("content")
    @JacksonXmlProperty(localName = "content")
    private String content;
  }

  /**
   * 视频消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class VideoInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("play_length")
    @JacksonXmlProperty(localName = "play_length")
    private Long playLength;

    @JsonProperty("cos_url")
    @JacksonXmlProperty(localName = "cos_url")
    private String cosUrl;

    @JsonProperty("ld_img_url")
    @JacksonXmlProperty(localName = "ld_img_url")
    private String ldImgUrl;
  }

  /**
   * 图片消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ImageInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("cos_url")
    @JacksonXmlProperty(localName = "cos_url")
    private String cosUrl;
  }

  /**
   * 文件消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class FileInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("cos_url")
    @JacksonXmlProperty(localName = "cos_url")
    private String cosUrl;
  }

  /**
   * 商品卡片分享消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ProductShareInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    @JacksonXmlProperty(localName = "product_id")
    private String productId;
  }

  /**
   * 订单卡片分享消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class OrderShareInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_id")
    @JacksonXmlProperty(localName = "order_id")
    private String orderId;
  }

  /**
   * 语音消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class VoiceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("translated_msg")
    @JacksonXmlProperty(localName = "translated_msg")
    private String translatedMsg;

    @JsonProperty("play_length")
    @JacksonXmlProperty(localName = "play_length")
    private Long playLength;

    @JsonProperty("translation_succ")
    @JacksonXmlProperty(localName = "translation_succ")
    private Boolean translationSucc;
  }

  /**
   * 引用消息体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ReferenceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("content")
    @JacksonXmlProperty(localName = "content")
    private String content;

    @JsonProperty("ref_msg")
    @JacksonXmlProperty(localName = "ref_msg")
    private RefMsgInfo refMsg;
  }

  /**
   * 被引用消息摘要
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class RefMsgInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("msg_id")
    @JacksonXmlProperty(localName = "msg_id")
    private String msgId;

    @JsonProperty("msg_type")
    @JacksonXmlProperty(localName = "msg_type")
    private Integer msgType;

    @JsonProperty("content")
    @JacksonXmlProperty(localName = "content")
    private String content;

    @JsonProperty("from_name")
    @JacksonXmlProperty(localName = "from_name")
    private String fromName;
  }

  /**
   * 满意度评价结果
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class EvaluateResultInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 评价值：1=不够好，2=一般般，3=挺好的
     */
    @JsonProperty("value")
    @JacksonXmlProperty(localName = "value")
    private Integer value;

    /**
     * 评价原因列表
     */
    @JsonProperty("reason_list")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "reason_list")
    private List<String> reasonList;

    /**
     * 会话 ID
     */
    @JsonProperty("room_id")
    @JacksonXmlProperty(localName = "room_id")
    private Long roomId;

    /**
     * 满意度消息 ID
     */
    @JsonProperty("msg_id")
    @JacksonXmlProperty(localName = "msg_id")
    private Long msgId;

    /**
     * 评价时间戳
     */
    @JsonProperty("evaluate_time")
    @JacksonXmlProperty(localName = "evaluate_time")
    private Long evaluateTime;
  }
}
