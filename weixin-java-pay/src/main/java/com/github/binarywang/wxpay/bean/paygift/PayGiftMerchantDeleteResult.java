package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 删除发券商户结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftMerchantDeleteResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_id")
  private String activityId;

  @SerializedName("delete_time")
  private String deleteTime;
}
