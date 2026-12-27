package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 关联或取消关联门店请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class AssociateStoresRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("store_list")
  private List<CouponStore> storeList;

  /** 必填，品牌 ID。 */
  @SerializedName("brand_id")
  private String brandId;
}
