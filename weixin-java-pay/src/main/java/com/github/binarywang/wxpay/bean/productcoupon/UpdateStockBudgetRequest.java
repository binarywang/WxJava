package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 调整批次或批次组预算请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class UpdateStockBudgetRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填。 */
  @SerializedName("update_mode")
  private String updateMode;

  @SerializedName("current_max_count")
  private Long currentMaxCount;

  @SerializedName("target_max_count")
  private Long targetMaxCount;

  @SerializedName("current_max_count_per_day")
  private Long currentMaxCountPerDay;

  @SerializedName("target_max_count_per_day")
  private Long targetMaxCountPerDay;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
