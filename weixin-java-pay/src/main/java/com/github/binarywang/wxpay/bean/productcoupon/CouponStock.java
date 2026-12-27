package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 批次详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class CouponStock implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商品券 ID。 */
  @SerializedName("product_coupon_id")
  private String productCouponId;

  /** 批次 ID。 */
  @SerializedName("stock_id")
  private String stockId;

  @SerializedName("remark")
  private String remark;

  @SerializedName("coupon_code_mode")
  private String couponCodeMode;

  @SerializedName("coupon_code_count_info")
  private CouponCodeCountInfo couponCodeCountInfo;

  @SerializedName("stock_send_rule")
  private StockSendRule stockSendRule;

  @SerializedName("single_usage_rule")
  private SingleUsageRule singleUsageRule;

  @SerializedName("usage_rule_display_info")
  private UsageRuleDisplayInfo usageRuleDisplayInfo;

  @SerializedName("coupon_display_info")
  private CouponDisplayInfo couponDisplayInfo;

  @SerializedName("notify_config")
  private NotifyConfig notifyConfig;

  @SerializedName("store_scope")
  private String storeScope;

  @SerializedName("sent_count_info")
  private SentCountInfo sentCountInfo;

  @SerializedName("state")
  private String state;

  @SerializedName("deactivate_request_no")
  private String deactivateRequestNo;

  @SerializedName("deactivate_time")
  private String deactivateTime;

  @SerializedName("deactivate_reason")
  private String deactivateReason;

  /** 品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("progressive_bundle_usage_rule")
  private ProgressiveBundleUsageRule progressiveBundleUsageRule;

  @SerializedName("stock_bundle_info")
  private StockBundleInfo stockBundleInfo;
}
