package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 修改商品券请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class UpdateCouponRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，业务请求单号。 */
  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("display_info")
  private DisplayInfo displayInfo;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;

  @SerializedName("available_product_no_list")
  private List<String> availableProductNoList;
}
