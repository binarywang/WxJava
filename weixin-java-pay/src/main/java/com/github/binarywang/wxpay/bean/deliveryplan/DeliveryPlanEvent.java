package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 投放计划状态变更通知的解密内容。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeliveryPlanEvent implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("plan_id")
  private String planId;

  @SerializedName("plan_state")
  private String planState;

  /** 通知中的审核状态，如PASSED。 */
  @SerializedName("audit_state")
  private String auditState;

  @SerializedName("change_reason")
  private String changeReason;

  /** RFC3339格式，可含毫秒。 */
  @SerializedName("modify_time")
  private String modifyTime;
}
