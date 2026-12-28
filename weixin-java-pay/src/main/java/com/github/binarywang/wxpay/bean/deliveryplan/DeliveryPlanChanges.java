package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 投放计划变更项，仅发送非空字段。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeliveryPlanChanges implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 修改后需重新审核。 */
  @SerializedName("plan_name")
  private String planName;

  /** RFC3339格式。 */
  @SerializedName("delivery_end_time")
  private String deliveryEndTime;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("user_limit")
  private Long userLimit;

  @SerializedName("daily_limit")
  private Long dailyLimit;

  @SerializedName("recommend_word")
  private String recommendWord;
}
