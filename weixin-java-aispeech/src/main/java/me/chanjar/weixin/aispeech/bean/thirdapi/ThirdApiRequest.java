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
 * 微信智能对话第三方服务接口回调请求体.
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdapi/thirdapi.html">第三方服务接口</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(onlyExplicitlyIncluded = true)
public class ThirdApiRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 请求唯一标识. */
  @ToString.Include
  @SerializedName("RequestId")
  private String requestId;

  /** 请求 Session ID. */
  @SerializedName("SessionId")
  private String sessionId;

  /** 用户提问. */
  @SerializedName("Query")
  private String query;

  /** 技能名. */
  @ToString.Include
  @SerializedName("SkillName")
  private String skillName;

  /** 意图名. */
  @ToString.Include
  @SerializedName("IntentName")
  private String intentName;

  /** 语义槽列表. */
  @SerializedName("Slots")
  private List<MatchSlotInfo> slots;

  /** Unix 时间戳. */
  @ToString.Include
  @SerializedName("Timestamp")
  private Long timestamp;

  /** 签名：md5(token + timestamp + skill_name + intent_name + query). */
  @SerializedName("Signature")
  private String signature;

  /** 第三方服务接口 ID. */
  @ToString.Include
  @SerializedName("ThirdApiId")
  private Long thirdApiId;

  /** 服务接口名称. */
  @ToString.Include
  @SerializedName("ThirdApiName")
  private String thirdApiName;

  /** 用户标识. */
  @SerializedName("UserId")
  private String userId;

  /**
   * 从解密后的 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 第三方服务请求对象
   */
  public static ThirdApiRequest fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, ThirdApiRequest.class);
  }

  /**
   * 从 AES-CBC Base64 密文请求体解密并反序列化.
   *
   * @param encryptedBase64 Base64 加密请求体
   * @param aesKey          平台分配的 EncodingAESKey（43 位，无需末尾 '='）
   * @return 第三方服务请求对象
   */
  public static ThirdApiRequest fromEncryptedBody(String encryptedBase64, String aesKey) {
    String json = WxAispeechSignUtil.decryptAesCbcFromBase64(encryptedBase64, aesKey);
    return fromJson(json);
  }

  /**
   * 校验当前请求的签名是否合法.
   *
   * @param token 平台分配的 Token
   * @return 是否验签通过
   */
  public boolean verifySignature(String token) {
    if (this.timestamp == null) {
      return false;
    }
    return WxAispeechSignUtil.verifyThirdApiSignature(
      token, this.timestamp, this.skillName, this.intentName, this.query, this.signature);
  }

  /** 匹配的语义槽信息. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(onlyExplicitlyIncluded = true)
  public static class MatchSlotInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 语义槽名. */
    @ToString.Include
    @SerializedName("SlotName")
    private String slotName;

    /** 语义槽值. */
    @SerializedName("SlotValue")
    private String slotValue;

    /** 归一化后的语义槽值. */
    @SerializedName("NormalizeValue")
    private String normalizeValue;
  }
}
