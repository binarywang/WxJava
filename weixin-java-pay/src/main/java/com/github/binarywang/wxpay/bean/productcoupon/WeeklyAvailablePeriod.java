package com.github.binarywang.wxpay.bean.productcoupon;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class WeeklyAvailablePeriod implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("day_list")
  private List<String> dayList;

  @SerializedName("day_period_list")
  private List<DayPeriod> dayPeriodList;
}
