package me.chanjar.weixin.aispeech.bean.kefu;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/** 第三方客服消息。 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(onlyExplicitlyIncluded = true)
public class KefuSendMessageRequest {
  /** 公众号或小程序的 AppID，渠道 0、5、6 时必填。渠道 7 可传 Token 或省略。 */
  private String appid;
  /** 用户的微信 OpenID，必填。 */
  private String openid;
  /** 消息内容，必填。富文本消息传入官方文档中消息对象的 JSON 字符串。 */
  private String msg;
  /** 渠道 ID，必填。 */
  @ToString.Include
  private Integer channel;
  /** 可选事件，waiterQualityEvaluate、waiterEnter、waiterSwitch 或 waiterQuit。 */
  private String event;
  /** 客服人员昵称。 */
  @SerializedName("kefuname")
  private String kefuName;
  /** 客服人员头像链接。 */
  @SerializedName("kefuavatar")
  private String kefuAvatar;
  /** 分类或技能名称。 */
  @SerializedName("ans_node_name")
  private String answerNodeName;
}
