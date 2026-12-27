package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 门店关联或取消关联结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class StoreAssociationResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("success_store_list")
  private List<CouponStore> successStoreList;

  @SerializedName("failed_store_list")
  private List<FailedStore> failedStoreList;
}
