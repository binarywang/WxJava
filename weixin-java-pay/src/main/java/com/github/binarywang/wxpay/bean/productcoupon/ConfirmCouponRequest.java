package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 确认发放或退券请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class ConfirmCouponRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，商品券 ID。 */
  @SerializedName("product_coupon_id")
  private String productCouponId;

  /** 必填，批次 ID。 */
  @SerializedName("stock_id")
  private String stockId;

  /** 必填。 */
  @SerializedName("appid")
  private String appid;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
