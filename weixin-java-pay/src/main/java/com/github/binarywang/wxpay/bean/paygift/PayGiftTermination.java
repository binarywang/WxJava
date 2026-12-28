package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 支付有礼活动终止结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftTermination implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_id")
  private String activityId;

  @SerializedName("terminate_time")
  private String terminateTime;
}
