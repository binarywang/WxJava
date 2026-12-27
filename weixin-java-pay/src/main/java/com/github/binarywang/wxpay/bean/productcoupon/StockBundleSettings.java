package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class StockBundleSettings implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("remark")
  private String remark;

  @SerializedName("coupon_code_mode")
  private String couponCodeMode;

  @SerializedName("stock_send_rule")
  private StockSendRule stockSendRule;

  @SerializedName("progressive_bundle_usage_rule")
  private ProgressiveBundleRuleSettings progressiveBundleUsageRule;

  @SerializedName("usage_rule_display_info")
  private UsageRuleDisplayInfo usageRuleDisplayInfo;

  @SerializedName("coupon_display_info")
  private CouponDisplayInfo couponDisplayInfo;

  @SerializedName("notify_config")
  private NotifyConfig notifyConfig;

  @SerializedName("store_scope")
  private String storeScope;
}
