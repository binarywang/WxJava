package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 用户商品券详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class UserCoupon implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 券码。 */
  @SerializedName("coupon_code")
  private String couponCode;

  @SerializedName("coupon_state")
  private String couponState;

  @SerializedName("valid_begin_time")
  private String validBeginTime;

  @SerializedName("valid_end_time")
  private String validEndTime;

  @SerializedName("receive_time")
  private String receiveTime;

  /** 发券请求单号。 */
  @SerializedName("send_request_no")
  private String sendRequestNo;

  @SerializedName("send_channel")
  private String sendChannel;

  @SerializedName("confirm_request_no")
  private String confirmRequestNo;

  @SerializedName("confirm_time")
  private String confirmTime;

  @SerializedName("deactivate_request_no")
  private String deactivateRequestNo;

  @SerializedName("deactivate_time")
  private String deactivateTime;

  @SerializedName("deactivate_reason")
  private String deactivateReason;

  @SerializedName("single_usage_detail")
  private SingleUsageDetail singleUsageDetail;

  @SerializedName("product_coupon")
  private ProductCoupon productCoupon;

  /** 单券批次。 */
  @SerializedName("stock")
  private CouponStock stock;

  @SerializedName("attach")
  private String attach;

  @SerializedName("channel_custom_info")
  private String channelCustomInfo;

  @SerializedName("coupon_tag_info")
  private CouponTagInfo couponTagInfo;

  /** 品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("progressive_bundle_usage_detail")
  private ProgressiveBundleUsageDetail progressiveBundleUsageDetail;

  @SerializedName("user_product_coupon_bundle_info")
  private UserProductCouponBundleInfo userProductCouponBundleInfo;
}
