package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 支付有礼活动列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftActivityPage implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("data")
  private List<PayGiftActivity> data;

  @SerializedName("total_count")
  private Long totalCount;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;
}
