package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询商品券批次列表响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class CouponStockPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("stock_list")
  private List<CouponStock> stockList;

  @SerializedName("next_page_token")
  private String nextPageToken;
}
