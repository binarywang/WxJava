package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 投放计划查询结果，空页可不返回列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeliveryPlanPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("plan_list")
  private List<DeliveryPlan> planList;
}
