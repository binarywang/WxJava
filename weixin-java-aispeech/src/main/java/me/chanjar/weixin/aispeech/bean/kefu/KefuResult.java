package me.chanjar.weixin.aispeech.bean.kefu;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.ToString;

/** 第三方客服接口调用结果。 */
@Getter
@ToString(onlyExplicitlyIncluded = true)
public class KefuResult {
  /** 微信返回的错误码，0 表示调用成功。 */
  @ToString.Include
  @SerializedName(value = "errcode", alternate = "code")
  private Integer errCode;
  /** 微信返回的错误信息。 */
  @SerializedName("errmsg")
  private String errMsg;
}
