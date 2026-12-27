package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 创建商品券请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class CreateCouponRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填。 */
  @SerializedName("scope")
  private String scope;

  /** 必填。 */
  @SerializedName("type")
  private String type;

  /** 必填。 */
  @SerializedName("usage_mode")
  private String usageMode;

  /** 单券使用规则。 */
  @SerializedName("single_usage_info")
  private SingleUsageInfo singleUsageInfo;

  /** 必填。 */
  @SerializedName("display_info")
  private DisplayInfo displayInfo;

  @SerializedName("out_product_no")
  private String outProductNo;

  /** 单券批次，根据使用模式填写。 */
  @SerializedName("stock")
  private StockSettings stock;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("available_product_no_list")
  private List<String> availableProductNoList;

  @SerializedName("business_mode")
  private String businessMode;

  /** 递进式券组使用规则，根据使用模式填写。 */
  @SerializedName("progressive_bundle_usage_info")
  private ProgressiveBundleUsageInfo progressiveBundleUsageInfo;

  /** 批次组，根据使用模式填写。 */
  @SerializedName("stock_bundle")
  private StockBundleSettings stockBundle;
}
