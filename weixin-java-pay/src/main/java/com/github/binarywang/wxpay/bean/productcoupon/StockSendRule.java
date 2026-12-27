package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class StockSendRule implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("max_count")
  private Long maxCount;

  @SerializedName("max_count_per_day")
  private Long maxCountPerDay;

  @SerializedName("max_count_per_user")
  private Long maxCountPerUser;
}
