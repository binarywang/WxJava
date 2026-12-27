package me.chanjar.weixin.aispeech.bean.kefu;

import com.google.gson.JsonElement;
import lombok.Getter;

/** 第三方客服消息发送结果。 */
@Getter
public class KefuSendMessageResult extends KefuResult {
  /** 微信返回的调用信息，可能是字符串或数组。 */
  private JsonElement msg;
}
