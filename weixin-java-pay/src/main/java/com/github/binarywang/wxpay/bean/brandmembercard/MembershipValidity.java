package com.github.binarywang.wxpay.bean.brandmembercard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会员卡激活后的有效期。 */
@Getter
@Setter
@Accessors(chain = true)
public class MembershipValidity implements Serializable {
  private static final long serialVersionUID = 1L;

  /** FIX_TIME_RANGE为左闭右开时间段，FIX_TERM为领取后天数，PERMANENT为永久。 */
  @SerializedName("type")
  private String type;

  /** RFC3339格式。 */
  @SerializedName("available_begin_time")
  private String availableBeginTime;

  /** RFC3339格式。 */
  @SerializedName("available_end_time")
  private String availableEndTime;

  @SerializedName("available_day_after_receive")
  private Integer availableDayAfterReceive;
}
