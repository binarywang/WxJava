package me.chanjar.weixin.aispeech.bean.kefu;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;

/** 第三方客服接入状态。 */
@Getter
public class KefuStateResult extends KefuResult {
  /** on 表示已接入，off 表示未接入。 */
  @SerializedName("kefustate")
  private String kefuState;
  /** type 为 all 时返回的人工客服状态。 */
  private String status;
}
