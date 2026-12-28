package com.github.binarywang.wxpay.bean.deliveryplan;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 创建投放计划。自定义配置时建议传全名称、库存、两项限领和起止时间。 */
@Getter
@Setter
@Accessors(chain = true)
public class CreateDeliveryPlanRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 品牌侧唯一，重试时复用原单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("product_coupon_id")
  private String productCouponId;

  /** 默认SINGLE，可选PROGRESSIVE_BUNDLE。 */
  @SerializedName("usage_mode")
  private String usageMode;

  /** 仅单券模式必填。 */
  @SerializedName("stock_id")
  private String stockId;

  /** 仅多次优惠模式必填。 */
  @SerializedName("stock_bundle_id")
  private String stockBundleId;

  /** 是否复用商品券和批次配置。 */
  @SerializedName("reuse_coupon_config")
  private Boolean reuseCouponConfig;

  /** 过期未核销的券是否退还用户领取次数。 */
  @SerializedName("exclude_expired_coupon_from_limit")
  private Boolean excludeExpiredCouponFromLimit;

  @SerializedName("plan_name")
  private String planName;

  @SerializedName("total_count")
  private Long totalCount;

  /** 单用户限领量。 */
  @SerializedName("user_limit")
  private Long userLimit;

  /** 单日限领量。 */
  @SerializedName("daily_limit")
  private Long dailyLimit;

  /** RFC3339格式。 */
  @SerializedName("delivery_start_time")
  private String deliveryStartTime;

  /** RFC3339格式。 */
  @SerializedName("delivery_end_time")
  private String deliveryEndTime;

  @SerializedName("recommend_word")
  private String recommendWord;
}
