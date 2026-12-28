package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 支付有礼活动分页查询条件。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftActivityQuery implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，分页页码。 */
  @SerializedName("offset")
  private Integer offset;

  /** 必填，分页大小。 */
  @SerializedName("limit")
  private Integer limit;

  /** 支持模糊匹配。 */
  @SerializedName("activity_name")
  private String activityName;

  @SerializedName("activity_status")
  private String activityStatus;

  /** 商家券为BUSIFAVOR。 */
  @SerializedName("award_type")
  private String awardType;
}
