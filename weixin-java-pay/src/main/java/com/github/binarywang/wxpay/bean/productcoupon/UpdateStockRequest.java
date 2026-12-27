package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 修改批次或批次组请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class UpdateStockRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("remark")
  private String remark;

  @SerializedName("usage_rule_display_info")
  private UsageRuleDisplayInfo usageRuleDisplayInfo;

  @SerializedName("coupon_display_info")
  private CouponDisplayInfo couponDisplayInfo;

  @SerializedName("notify_config")
  private NotifyConfig notifyConfig;

  @SerializedName("store_scope")
  private String storeScope;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
