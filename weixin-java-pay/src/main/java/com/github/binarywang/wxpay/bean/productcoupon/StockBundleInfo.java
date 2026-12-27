package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class StockBundleInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 批次组 ID。 */
  @SerializedName("stock_bundle_id")
  private String stockBundleId;

  @SerializedName("stock_bundle_index")
  private Long stockBundleIndex;
}
