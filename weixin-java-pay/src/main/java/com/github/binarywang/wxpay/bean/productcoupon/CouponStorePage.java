package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询批次关联门店列表响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class CouponStorePage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("store_list")
  private List<CouponStore> storeList;

  @SerializedName("next_page_token")
  private String nextPageToken;
}
