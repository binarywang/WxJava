package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 核销用户商品券请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class UseCouponRequest implements Serializable {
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

  /** 必填。 */
  @SerializedName("use_time")
  private String useTime;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("store_id")
  private String storeId;

  @SerializedName("associated_order_info")
  private AssociatedOrderInfo associatedOrderInfo;

  @SerializedName("associated_pay_score_order_info")
  private AssociatedPayScoreOrderInfo associatedPayScoreOrderInfo;

  /** 优惠金额，单位为分。 */
  @SerializedName("saved_amount")
  private Long savedAmount;

  @SerializedName("use_product_no_list")
  private List<String> useProductNoList;
}
