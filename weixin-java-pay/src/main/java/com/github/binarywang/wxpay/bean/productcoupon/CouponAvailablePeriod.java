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
public class CouponAvailablePeriod implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("available_begin_time")
  private String availableBeginTime;

  @SerializedName("available_end_time")
  private String availableEndTime;

  @SerializedName("available_days")
  private Long availableDays;

  @SerializedName("wait_days_after_receive")
  private Long waitDaysAfterReceive;

  @SerializedName("weekly_available_period")
  private WeeklyAvailablePeriod weeklyAvailablePeriod;

  @SerializedName("irregular_available_period_list")
  private List<IrregularAvailablePeriod> irregularAvailablePeriodList;

  @SerializedName("available_seconds")
  private Long availableSeconds;
}
