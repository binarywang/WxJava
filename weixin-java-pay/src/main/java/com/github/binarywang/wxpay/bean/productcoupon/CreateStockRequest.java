package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 添加商品券批次请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class CreateStockRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /** 必填，单券批次。 */
  @SerializedName("stock")
  private StockSettings stock;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
