package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 商品券详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class ProductCoupon implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商品券 ID。 */
  @SerializedName("product_coupon_id")
  private String productCouponId;

  @SerializedName("scope")
  private String scope;

  @SerializedName("type")
  private String type;

  @SerializedName("usage_mode")
  private String usageMode;

  /** 单券使用规则。 */
  @SerializedName("single_usage_info")
  private SingleUsageInfo singleUsageInfo;

  @SerializedName("display_info")
  private DisplayInfo displayInfo;

  @SerializedName("out_product_no")
  private String outProductNo;

  @SerializedName("state")
  private String state;

  /** 单券批次。 */
  @SerializedName("stock")
  private CouponStock stock;

  /** 品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("available_product_no_list")
  private List<String> availableProductNoList;

  @SerializedName("business_mode")
  private String businessMode;

  /** 递进式券组使用规则。 */
  @SerializedName("progressive_bundle_usage_info")
  private ProgressiveBundleUsageInfo progressiveBundleUsageInfo;

  @SerializedName("deactivate_request_no")
  private String deactivateRequestNo;

  @SerializedName("deactivate_time")
  private String deactivateTime;

  @SerializedName("deactivate_reason")
  private String deactivateReason;

  /** 批次组。 */
  @SerializedName("stock_bundle")
  private StockBundleResult stockBundle;
}
