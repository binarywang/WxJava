package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 批次组及批次列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class StockBundleResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 批次组 ID。 */
  @SerializedName("stock_bundle_id")
  private String stockBundleId;

  @SerializedName("stock_list")
  private List<CouponStock> stockList;
}
