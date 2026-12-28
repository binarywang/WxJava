package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 支付有礼活动基础信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftBaseInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_name")
  private String activityName;

  @SerializedName("activity_second_title")
  private String activitySecondTitle;

  @SerializedName("merchant_logo_url")
  private String merchantLogoUrl;

  @SerializedName("background_color")
  private String backgroundColor;

  @SerializedName("begin_time")
  private String beginTime;

  @SerializedName("end_time")
  private String endTime;

  @SerializedName("available_periods")
  private AvailablePeriods availablePeriods;

  @SerializedName("out_request_no")
  private String outRequestNo;

  @SerializedName("delivery_purpose")
  private String deliveryPurpose;

  @SerializedName("mini_programs_appid")
  private String miniProgramsAppid;

  @SerializedName("mini_programs_path")
  private String miniProgramsPath;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AvailablePeriods implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("available_time")
    private List<TimeRange> availableTime;

    @SerializedName("available_day_time")
    private List<DayTimeRange> availableDayTime;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class TimeRange implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("begin_time")
    private String beginTime;

    @SerializedName("end_time")
    private String endTime;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DayTimeRange implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("begin_day_time")
    private String beginDayTime;

    @SerializedName("end_day_time")
    private String endDayTime;
  }
}
