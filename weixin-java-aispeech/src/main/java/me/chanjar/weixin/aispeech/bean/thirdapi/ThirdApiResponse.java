package me.chanjar.weixin.aispeech.bean.thirdapi;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.aispeech.util.WxAispeechSignUtil;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

/**
 * 微信智能对话第三方服务接口回调响应体（支持 text 与 complex）.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdapi/thirdapi.html">第三方服务接口</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(onlyExplicitlyIncluded = true)
public class ThirdApiResponse implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 回答类型：text 或 complex. */
  @ToString.Include
  @SerializedName("answer_type")
  private String answerType;

  /** 纯文本回答内容（answer_type 为 text 时必填）. */
  @SerializedName("text_info")
  private TextInfo textInfo;

  /** 复合消息内容（answer_type 为 complex 时必填，最多 3 条）. */
  @SerializedName("complex_info")
  private ComplexInfo complexInfo;

  /** 序列化为 JSON 字符串. */
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }

  /**
   * 序列化为 JSON 并执行 AES-CBC Base64 加密.
   *
   * @param aesKey 平台分配的 EncodingAESKey（43 位，无需末尾 '='）
   * @return Base64 密文响应体
   */
  public String toEncryptedBody(String aesKey) {
    return WxAispeechSignUtil.encryptAesCbcToBase64(this.toJson(), aesKey);
  }

  /**
   * 快捷构建纯文本响应.
   *
   * @param shortAnswer 文本回复内容
   * @return 第三方服务响应对象
   */
  public static ThirdApiResponse text(String shortAnswer) {
    ThirdApiResponse response = new ThirdApiResponse();
    response.setAnswerType("text");
    TextInfo info = new TextInfo();
    info.setShortAnswer(shortAnswer);
    response.setTextInfo(info);
    return response;
  }

  /** 文本消息内容. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(onlyExplicitlyIncluded = true)
  public static class TextInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("short_answer")
    private String shortAnswer;
  }

  /** 复合消息内容. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(onlyExplicitlyIncluded = true)
  public static class ComplexInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ToString.Include
    @SerializedName("view_type")
    private String viewType = "multi";

    private List<MultiItem> multi;
  }

  /** 复合消息子项. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(onlyExplicitlyIncluded = true)
  public static class MultiItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @ToString.Include
    @SerializedName("view_type")
    private String viewType = "text";

    @SerializedName("text_info")
    private TextInfo textInfo;
  }
}
