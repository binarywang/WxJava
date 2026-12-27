package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询商品券批次列表请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class ListStocksRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("state")
  private String state;

  @SerializedName("page_size")
  private Integer pageSize;

  /** 上次查询返回的翻页凭证。 */
  @SerializedName("page_token")
  private String pageToken;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  /** 批次组 ID。 */
  @SerializedName("stock_bundle_id")
  private String stockBundleId;
}
