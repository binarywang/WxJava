package com.github.binarywang.wxpay.bean.parkingreminder;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 停车缴费提醒服务 - 停车场计费规则.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4019557780">提交停车场进件申请</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ParkingChargingRule implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 收费规则类型（传入计费规则时必填：CHARGING_RULE_FIXED_INTERVAL / CHARGING_RULE_SEGMENT / CHARGING_RULE_PER_ENTRY 等）
   */
  @SerializedName("rule_type")
  private String ruleType;

  /**
   * 收费金额限制类型（FEE_LIMIT_UNKNOWN / FEE_LIMIT_AGGREGATE / FEE_LIMIT_SINGLE）
   */
  @SerializedName("fee_limit_type")
  private String feeLimitType;

  /**
   * 计费周期类型（DAILY_LIMIT_UNKNOWN / DAILY_LIMIT_ROLLING_24H / DAILY_LIMIT_CALENDAR_DAY）
   */
  @SerializedName("daily_limit_type")
  private String dailyLimitType;

  /**
   * 不满一小时取整方式（TIME_ROUND_UNKNOWN / TIME_ROUND_DOWN / TIME_ROUND_UP）
   */
  @SerializedName("time_rounding_type")
  private String timeRoundingType;

  /**
   * 入场免费时间，单位：分钟
   */
  @SerializedName("free_entry_duration")
  private Long freeEntryDuration;

  /**
   * 出场免费时间，单位：分钟
   */
  @SerializedName("free_exit_duration")
  private Long freeExitDuration;

  /**
   * 固定间隔模式规则列表（rule_type 为 CHARGING_RULE_FIXED_INTERVAL 时必填）
   */
  @SerializedName("fixed_interval_rule")
  private List<FixedIntervalRule> fixedIntervalRule;

  /**
   * 按时长分段统计模式规则列表（rule_type 为 CHARGING_RULE_SEGMENT 时必填）
   */
  @SerializedName("duration_segment_rule")
  private List<DurationSegmentRule> durationSegmentRule;

  /**
   * 按次模式规则列表（rule_type 为 CHARGING_RULE_PER_ENTRY 时必填）
   */
  @SerializedName("pre_entry_rule")
  private List<PreEntryRule> preEntryRule;

  /**
   * 节假日模式（HOLIDAY_MODE_UNKNOWN / HOLIDAY_MODE_LEGAL_MODY / HOLIDAY_MODE_CALENDAR_MODY / HOLIDAY_MODE_FINANCIAL_MODY）
   */
  @SerializedName("holiday_mode")
  private String holidayMode;

  /**
   * 累计限额模式（AGGREGATE_LIMIT_MODE_UNKNOWN / AGGREGATE_LIMIT_MODE_NORMAL / AGGREGATE_LIMIT_MODE_MIN）
   */
  @SerializedName("aggregate_limit_mode")
  private String aggregateLimitMode;

  /**
   * 首次计费时间模式（FIRST_CHARGE_TIME_MODE_UNKNOWN / FIRST_CHARGE_TIME_MODE_ENTER / FIRST_CHARGE_TIME_MODE_AFTER_FREE）
   */
  @SerializedName("first_charge_time_mode")
  private String firstChargeTimeMode;

  /**
   * 固定间隔模式规则.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class FixedIntervalRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 日期类型（DAY_TYPE_UNKNOWN / DAY_TYPE_WEEKDAY / DAY_TYPE_HOLIDAY / DAY_TYPE_ALL_DAY）
     */
    @SerializedName("day_type")
    private String dayType;

    /**
     * 时段开始时间，格式 HH:MM
     */
    @SerializedName("start_time")
    private String startTime;

    /**
     * 时段结束时间，格式 HH:MM
     */
    @SerializedName("end_time")
    private String endTime;

    /**
     * 车辆类型（VEHICLE_TYPE_UNKNOWN / VEHICLE_TYPE_SMALL / VEHICLE_TYPE_LARGE / VEHICLE_TYPE_EXTRA_LARGE / VEHICLE_TYPE_ALL_TYPE）
     */
    @SerializedName("vehicle_type")
    private String vehicleType;

    /**
     * 车牌类型（PLATE_TYPE_UNKNOWN / PLATE_TYPE_TEMPORARY / PLATE_TYPE_MONTHLY / PLATE_TYPE_FREE / PLATE_TYPE_PREPAID / PLATE_TYPE_OTHERS）
     */
    @SerializedName("plate_type")
    private String plateType;

    /**
     * 首段收费时长，单位：分钟
     */
    @SerializedName("first_duration")
    private Long firstDuration;

    /**
     * 首段收费金额，单位：分
     */
    @SerializedName("first_amount")
    private Long firstAmount;

    /**
     * 间隔收费时长，单位：分钟
     */
    @SerializedName("interval_duration")
    private Long intervalDuration;

    /**
     * 间隔收费金额，单位：分
     */
    @SerializedName("interval_amount")
    private Long intervalAmount;

    /**
     * 间隔时段收费封顶，单位：分
     */
    @SerializedName("interval_max_amount")
    private Long intervalMaxAmount;

    /**
     * 单日最大收款金额，单位：分
     */
    @SerializedName("max_fee_per_day")
    private Long maxFeePerDay;

    /**
     * 免费时段收取模式
     */
    @SerializedName("free_period_charging_mode")
    private String freePeriodChargingMode;

    /**
     * 免费时段计算方式
     */
    @SerializedName("free_period_calculation_mode")
    private String freePeriodCalculationMode;

    /**
     * 新能源是否免停
     */
    @SerializedName("is_green_vehicle_free_parking")
    private Boolean isGreenVehicleFreeParking;

    /**
     * 首段收费模式
     */
    @SerializedName("first_duration_mode")
    private String firstDurationMode;
  }

  /**
   * 按时长分段统计模式规则.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class DurationSegmentRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("day_type")
    private String dayType;

    @SerializedName("start_time")
    private String startTime;

    @SerializedName("end_time")
    private String endTime;

    @SerializedName("vehicle_type")
    private String vehicleType;

    @SerializedName("plate_type")
    private String plateType;

    /**
     * 收费模式（UNKNOWN / INTERVAL / ONE_TIME）
     */
    @SerializedName("charge_mode")
    private String chargeMode;

    /**
     * 停车时长起始，单位：分钟
     */
    @SerializedName("duration_from")
    private Long durationFrom;

    /**
     * 停车时长结束，单位：分钟，0表示无上限
     */
    @SerializedName("duration_to")
    private Long durationTo;

    /**
     * 固定收费金额（ONE_TIME 时使用），单位：分
     */
    @SerializedName("fixed_amount")
    private Long fixedAmount;

    /**
     * 间隔时段，单位：分钟
     */
    @SerializedName("interval_min")
    private Long intervalMin;

    /**
     * 间隔收费金额（INTERVAL 时使用），单位：分
     */
    @SerializedName("interval_amount")
    private Long intervalAmount;

    /**
     * 间隔时段收费封顶，单位：分
     */
    @SerializedName("interval_max_amount")
    private Long intervalMaxAmount;

    /**
     * 单日最大收款金额，单位：分
     */
    @SerializedName("max_fee_per_day")
    private Long maxFeePerDay;
  }

  /**
   * 按次模式规则.
   */
  @Data
  @Builder(builderMethodName = "newBuilder")
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class PreEntryRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("day_type")
    private String dayType;

    @SerializedName("start_time")
    private String startTime;

    @SerializedName("end_time")
    private String endTime;

    @SerializedName("vehicle_type")
    private String vehicleType;

    @SerializedName("plate_type")
    private String plateType;

    /**
     * 收费金额，单位：分
     */
    @SerializedName("amount")
    private Long amount;

    /**
     * 单日最大收款金额，单位：分
     */
    @SerializedName("max_fee_per_day")
    private Long maxFeePerDay;
  }
}
