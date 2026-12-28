package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 创建或更新投放计划的应答。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeliveryPlanResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("plan")
  private DeliveryPlan plan;
}
