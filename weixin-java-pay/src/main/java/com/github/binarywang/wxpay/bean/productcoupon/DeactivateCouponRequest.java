package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商品券或批次失效请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class DeactivateCouponRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填。 */
  @SerializedName("deactivate_reason")
  private String deactivateReason;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
