package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询用户商品券详情请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class GetUserCouponRequest implements Serializable {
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

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
