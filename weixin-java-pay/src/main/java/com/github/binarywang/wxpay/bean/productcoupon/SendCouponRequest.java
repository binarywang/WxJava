package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 向用户发放商品券请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class SendCouponRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，商品券 ID。 */
  @SerializedName("product_coupon_id")
  private String productCouponId;

  /** 必填，批次 ID。 */
  @SerializedName("stock_id")
  private String stockId;

  /** 券码。 */
  @SerializedName("coupon_code")
  private String couponCode;

  /** 必填。 */
  @SerializedName("appid")
  private String appid;

  /** 必填，发券请求单号。 */
  @SerializedName("send_request_no")
  private String sendRequestNo;

  @SerializedName("attach")
  private String attach;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("coupon_tag_info")
  private CouponTagInfo couponTagInfo;
}
