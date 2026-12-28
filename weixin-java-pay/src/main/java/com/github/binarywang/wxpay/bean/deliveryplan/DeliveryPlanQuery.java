package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 投放计划查询条件。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeliveryPlanQuery implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 默认10，最大50。 */
  @SerializedName("page_size")
  private Integer pageSize;

  /** 首条记录的偏移量，从0开始。 */
  @SerializedName("offset")
  private Integer offset;

  @SerializedName("plan_state")
  private String planState;

  /** 审核状态，如AUDIT_PASSED。 */
  @SerializedName("audit_state")
  private String auditState;

  /** 指定后仅返回该计划。 */
  @SerializedName("plan_id")
  private String planId;
}
