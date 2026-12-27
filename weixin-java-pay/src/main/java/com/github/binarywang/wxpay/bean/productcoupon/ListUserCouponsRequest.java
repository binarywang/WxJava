package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 指定券状态查询用户商品券列表请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class ListUserCouponsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商品券 ID。 */
  @SerializedName("product_coupon_id")
  private String productCouponId;

  /** 批次 ID。 */
  @SerializedName("stock_id")
  private String stockId;

  /** 必填。 */
  @SerializedName("appid")
  private String appid;

  @SerializedName("coupon_state")
  private String couponState;

  @SerializedName("user_coupon_bundle_id")
  private String userCouponBundleId;

  @SerializedName("page_size")
  private Integer pageSize;

  /** 上次查询返回的翻页凭证。 */
  @SerializedName("page_token")
  private String pageToken;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
