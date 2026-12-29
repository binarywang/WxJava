package me.chanjar.weixin.cp.bean.oa;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 创建或修改企业微信打卡规则请求参数。
 * <p>
 * 对应官方文档：<a href="https://developer.work.weixin.qq.com/document/path/98041">管理打卡规则</a>。
 */
@Data
@Accessors(chain = true)
public class WxCpCheckinOptionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 是否立即生效，默认false。 */
  @SerializedName("effective_now")
  private Boolean effectiveNow;

  /** 打卡规则详细定义。 */
  @SerializedName("group")
  private CheckinGroup group;

  /**
   * 序列化为JSON字符串。
   *
   * @return JSON字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /** 打卡规则主体定义。 */
  @Data
  @Accessors(chain = true)
  public static class CheckinGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 打卡规则id（创建时无需传入，修改时必填）。 */
    @SerializedName("groupid")
    private Long groupId;

    /** 规则类型：1-固定时间上下班；2-按班次上下班；3-自由上下班。 */
    @SerializedName("grouptype")
    private Integer groupType;

    /** 规则名，最大40个字符。 */
    @SerializedName("groupname")
    private String groupName;

    /** 打卡时间（固定时间上下班或自由上下班）。 */
    @SerializedName("checkindate")
    private List<CheckinDate> checkinDate;

    /** 特殊工作日（固定时间上下班可用，最多366个）。 */
    @SerializedName("spe_workdays")
    private List<SpeDay> speWorkdays;

    /** 特殊非工作日（所有类型可用，最多366个）。 */
    @SerializedName("spe_offdays")
    private List<SpeDay> speOffdays;

    /** 是否同步法定节假日，默认true。 */
    @SerializedName("sync_holidays")
    private Boolean syncHolidays;

    /** 是否需要拍照，默认false。 */
    @SerializedName("need_photo")
    private Boolean needPhoto;

    /** 备注是否不允许上传本地图片（默认true表示允许使用本地图片，false表示不允许）。 */
    @SerializedName("note_can_use_local_pic")
    private Boolean noteCanUseLocalPic;

    /** 固定上下班是否允许非工作日打卡，默认false。 */
    @SerializedName("allow_checkin_offworkday")
    private Boolean allowCheckinOffWorkday;

    /** 是否允许补卡，默认false。 */
    @SerializedName("allow_apply_offworkday")
    private Boolean allowApplyOffWorkday;

    /** WiFi打卡信息（与loc_infos不可同时为空）。 */
    @SerializedName("wifimac_infos")
    private List<WifiMacInfo> wifiMacInfos;

    /** 地点打卡信息（与wifimac_infos不可同时为空）。 */
    @SerializedName("loc_infos")
    private List<LocInfo> locInfos;

    /** 打卡人员范围（party_id、userid、tagid至少填一项）。 */
    @SerializedName("range")
    private Range range;

    /** 白名单成员userid列表。 */
    @SerializedName("white_users")
    private List<String> whiteUsers;

    /** 打卡方式：0-手机，1/2-考勤机，3-手机/考勤机，默认0。 */
    @SerializedName("type")
    private Integer type;

    /** 汇报人配置。 */
    @SerializedName("reporterinfo")
    private ReporterInfo reporterInfo;

    /** 加班配置V2。 */
    @SerializedName("ot_info_v2")
    private OtInfoV2 otInfoV2;

    /** 每月最多补卡次数，默认-1表示不限制。 */
    @SerializedName("allow_apply_bk_cnt")
    private Integer allowApplyBkCnt;

    /** 范围外打卡处理：0-异常，1-外勤，2-禁止，默认0。 */
    @SerializedName("option_out_range")
    private Integer optionOutRange;

    /** 是否开启人脸检测，默认false。 */
    @SerializedName("use_face_detect")
    private Boolean useFaceDetect;

    /** 允许补卡时限（天），默认-1表示不限制，最大180。 */
    @SerializedName("allow_apply_bk_day_limit")
    private Integer allowApplyBkDayLimit;

    /** 是否开启活体检测（需先开启use_face_detect），默认false。 */
    @SerializedName("open_face_live_detect")
    private Boolean openFaceLiveDetect;

    /** 补卡截止日期：次月第n天不能补卡，-1表示不限制。 */
    @SerializedName("buka_limit_next_month")
    private Integer bukaLimitNextMonth;

    /** 外出打卡是否同步至上下班，默认false。 */
    @SerializedName("sync_out_checkin")
    private Boolean syncOutCheckin;

    /** 补卡提醒配置。 */
    @SerializedName("buka_remind")
    private BukaRemind bukaRemind;

    /** 补卡指定异常类型位掩码，默认0表示全部允许。 */
    @SerializedName("buka_restriction")
    private Integer bukaRestriction;

    /** 自定义排班列表（grouptype为2时必填）。 */
    @SerializedName("schedulelist")
    private List<Schedule> scheduleList;

    /** 自由签到上班打卡后多少秒可打下班卡。 */
    @SerializedName("offwork_interval_time")
    private Integer offworkIntervalTime;

    /** 自由上下班跨天时间（距0点整分钟秒数，小于86400）。 */
    @SerializedName("span_day_time")
    private Integer spanDayTime;

    /** 自由上下班工作时长（秒），-1表示不限制。 */
    @SerializedName("standard_work_duration")
    private Integer standardWorkDuration;

    /** 是否开启审批打卡。 */
    @SerializedName("open_sp_checkin")
    private Boolean openSpCheckin;

    /** 打卡交替方式：0-多组交替，1-单组交替，2-仅记录打卡时间。 */
    @SerializedName("checkin_method_type")
    private Integer checkinMethodType;
  }

  /** 打卡日期配置。 */
  @Data
  @Accessors(chain = true)
  public static class CheckinDate implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 工作日：0表示星期日，1~6表示星期一到星期六。 */
    @SerializedName("workdays")
    private List<Integer> workdays;

    /** 上下班打卡时段列表（1~4个）。 */
    @SerializedName("checkintime")
    private List<CheckinTime> checkinTime;

    /** 是否允许弹性时间，默认false。 */
    @SerializedName("allow_flex")
    private Boolean allowFlex;

    /** 允许迟到时间，单位秒。 */
    @SerializedName("flex_on_duty_time")
    private Integer flexOnDutyTime;

    /** 允许早退时间，单位秒。 */
    @SerializedName("flex_off_duty_time")
    private Integer flexOffDutyTime;

    /** 当日允许早到早走最大时间，单位秒。 */
    @SerializedName("max_allow_arrive_early")
    private Integer maxAllowArriveEarly;

    /** 当日允许晚到晚走最大时间，单位秒。 */
    @SerializedName("max_allow_arrive_late")
    private Integer maxAllowArriveLate;

    /** 晚走晚到时间规则。 */
    @SerializedName("late_rule")
    private LateRule lateRule;

    /** 大小周配置。 */
    @SerializedName("biweekly")
    private Biweekly biweekly;
  }

  /** 大小周配置。 */
  @Data
  @Accessors(chain = true)
  public static class Biweekly implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否开启大小周。 */
    @SerializedName("enable_weekday_recurrence")
    private Boolean enableWeekdayRecurrence;

    /** 奇数周次工作日。 */
    @SerializedName("odd_workdays")
    private List<Integer> oddWorkdays;

    /** 偶数周次工作日。 */
    @SerializedName("even_workdays")
    private List<Integer> evenWorkdays;
  }

  /** 上下班打卡时段配置。 */
  @Data
  @Accessors(chain = true)
  public static class CheckinTime implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 时段标识，规则内唯一，大于0且小于99999。 */
    @SerializedName("time_id")
    private Integer timeId;

    /** 上班时间（距0点整分钟秒数）。 */
    @SerializedName("work_sec")
    private Integer workSec;

    /** 下班时间（距0点整分钟秒数）。 */
    @SerializedName("off_work_sec")
    private Integer offWorkSec;

    /** 上班提醒时间（距0点整分钟秒数）。 */
    @SerializedName("remind_work_sec")
    private Integer remindWorkSec;

    /** 下班提醒时间（距0点整分钟秒数）。 */
    @SerializedName("remind_off_work_sec")
    private Integer remindOffWorkSec;

    /** 是否需要休息，默认false。 */
    @SerializedName("allow_rest")
    private Boolean allowRest;

    /** 休息开始时间（距0点秒数）。 */
    @SerializedName("rest_begin_time")
    private Integer restBeginTime;

    /** 休息截止时间（距0点秒数）。 */
    @SerializedName("rest_end_time")
    private Integer restEndTime;

    /** 上班最早可打卡时间（距0点整分钟秒数）。 */
    @SerializedName("earliest_work_sec")
    private Integer earliestWorkSec;

    /** 上班最晚可打卡时间（距0点整分钟秒数）。 */
    @SerializedName("latest_work_sec")
    private Integer latestWorkSec;

    /** 下班最早可打卡时间（距0点整分钟秒数）。 */
    @SerializedName("earliest_off_work_sec")
    private Integer earliestOffWorkSec;

    /** 下班最晚可打卡时间（距0点整分钟秒数）。 */
    @SerializedName("latest_off_work_sec")
    private Integer latestOffWorkSec;

    /** 是否不需要打上班卡，默认false。 */
    @SerializedName("no_need_checkon")
    private Boolean noNeedCheckon;

    /** 是否不需要打下班卡，默认false。 */
    @SerializedName("no_need_checkoff")
    private Boolean noNeedCheckoff;

    /** 多组休息时间列表（不超过5组）。 */
    @SerializedName("rest_times")
    private List<RestTime> restTimes;
  }

  /** 休息时段。 */
  @Data
  @Accessors(chain = true)
  public static class RestTime implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 休息开始时间（距0点秒数）。 */
    @SerializedName("rest_begin_time")
    private Integer restBeginTime;

    /** 休息结束时间（距0点秒数）。 */
    @SerializedName("rest_end_time")
    private Integer restEndTime;
  }

  /** 晚走晚到时间规则。 */
  @Data
  @Accessors(chain = true)
  public static class LateRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 晚走时间，单位秒（不超过600分钟）。 */
    @SerializedName("offwork_after_time")
    private Integer offworkAfterTime;

    /** 第二天第一个班次允许迟到的弹性时间，单位秒（不超过600分钟）。 */
    @SerializedName("onwork_flex_time")
    private Integer onworkFlexTime;

    /** 是否允许超时下班（下班晚走次日晚到），默认false。 */
    @SerializedName("allow_offwork_after_time")
    private Boolean allowOffworkAfterTime;

    /** 多组晚走晚到时间规则（非空时优先使用）。 */
    @SerializedName("timerules")
    private List<TimeRule> timeRules;
  }

  /** 晚走晚到子规则。 */
  @Data
  @Accessors(chain = true)
  public static class TimeRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 晚走时间，单位秒。 */
    @SerializedName("offwork_after_time")
    private Integer offworkAfterTime;

    /** 第二天允许迟到的弹性时间，单位秒。 */
    @SerializedName("onwork_flex_time")
    private Integer onworkFlexTime;
  }

  /** 特殊工作日或特殊非工作日配置。 */
  @Data
  @Accessors(chain = true)
  public static class SpeDay implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 特殊日期时间戳（type为0或2时使用）。 */
    @SerializedName("timestamp")
    private Long timestamp;

    /** 特殊日期备注（最多40字节）。 */
    @SerializedName("notes")
    private String notes;

    /** 特殊工作日打卡时间配置（仅spe_workdays使用）。 */
    @SerializedName("checkintime")
    private List<CheckinTime> checkinTime;

    /** 类型：0-时间点，1-时间段，2-两周重复。 */
    @SerializedName("type")
    private Integer type;

    /** 开始零点时间戳（type为1时使用）。 */
    @SerializedName("begtime")
    private Long begTime;

    /** 结束零点时间戳（type为1或2时使用）。 */
    @SerializedName("endtime")
    private Long endTime;
  }

  /** WiFi打卡信息。 */
  @Data
  @Accessors(chain = true)
  public static class WifiMacInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** WiFi打卡地点名称。 */
    @SerializedName("wifiname")
    private String wifiName;

    /** 无线路由器MAC地址/BSSID。 */
    @SerializedName("wifimac")
    private String wifiMac;
  }

  /** 位置打卡信息。 */
  @Data
  @Accessors(chain = true)
  public static class LocInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 纬度（实际纬度的1000000倍，GCJ-02）。 */
    @SerializedName("lat")
    private Long lat;

    /** 经度（实际经度的1000000倍，GCJ-02）。 */
    @SerializedName("lng")
    private Long lng;

    /** 位置打卡地点名称。 */
    @SerializedName("loc_title")
    private String locTitle;

    /** 位置打卡地点详情。 */
    @SerializedName("loc_detail")
    private String locDetail;

    /** 允许打卡范围（米）。 */
    @SerializedName("distance")
    private Integer distance;
  }

  /** 打卡人员范围。 */
  @Data
  @Accessors(chain = true)
  public static class Range implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 部门id列表。 */
    @SerializedName("party_id")
    private List<Long> partyId;

    /** 成员userid列表。 */
    @SerializedName("userid")
    private List<String> userId;

    /** 标签id列表。 */
    @SerializedName("tagid")
    private List<Long> tagId;
  }

  /** 汇报人信息。 */
  @Data
  @Accessors(chain = true)
  public static class ReporterInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 汇报对象列表。 */
    @SerializedName("reporters")
    private List<Reporter> reporters;
  }

  /** 汇报对象。 */
  @Data
  @Accessors(chain = true)
  public static class Reporter implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 成员userid（或vid）。 */
    @SerializedName("userid")
    private String userId;

    /** 标签id。 */
    @SerializedName("tagid")
    private Long tagId;
  }

  /** 自定义排班配置。 */
  @Data
  @Accessors(chain = true)
  public static class Schedule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 班次id（须存在schedule_id=0的“休息”排班）。 */
    @SerializedName("schedule_id")
    private Integer scheduleId;

    /** 班次名称。 */
    @SerializedName("schedule_name")
    private String scheduleName;

    /** 班次上下班时段信息。 */
    @SerializedName("time_section")
    private List<CheckinTime> timeSection;

    /** 是否允许弹性时间，默认true。 */
    @SerializedName("allow_flex")
    private Boolean allowFlex;

    /** 允许迟到时间，单位秒。 */
    @SerializedName("flex_on_duty_time")
    private Integer flexOnDutyTime;

    /** 允许早退时间，单位秒。 */
    @SerializedName("flex_off_duty_time")
    private Integer flexOffDutyTime;

    /** 晚走晚到时间规则。 */
    @SerializedName("late_rule")
    private LateRule lateRule;

    /** 当日允许早到早走最大时间，单位秒。 */
    @SerializedName("max_allow_arrive_early")
    private Integer maxAllowArriveEarly;

    /** 当日允许晚到晚走最大时间，单位秒。 */
    @SerializedName("max_allow_arrive_late")
    private Integer maxAllowArriveLate;
  }

  /** 加班配置V2。 */
  @Data
  @Accessors(chain = true)
  public static class OtInfoV2 implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 工作日加班配置。 */
    @SerializedName("workdayconf")
    private OtDayConf workdayConf;

    /** 休息日加班配置。 */
    @SerializedName("restdayconf")
    private OtDayConf restdayConf;

    /** 节假日加班配置。 */
    @SerializedName("holidayconf")
    private OtDayConf holidayConf;

    /** 加班时长单位及取整配置。 */
    @SerializedName("time_unit_config")
    private TimeUnitConfig timeUnitConfig;
  }

  /** 单日类型加班配置（工作日/休息日/节假日）。 */
  @Data
  @Accessors(chain = true)
  public static class OtDayConf implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否允许加班。 */
    @SerializedName("allow_ot")
    private Boolean allowOt;

    /** 计算方式：0-加班申请与打卡取交集，1-以打卡时间为准，2-只以审批单为准。 */
    @SerializedName("type")
    private Integer type;

    /** 只以审批为准时配置。 */
    @SerializedName("apply")
    private OtApplyConf apply;

    /** 只以打卡时间为准配置。 */
    @SerializedName("checkin")
    private OtCheckinConf checkin;

    /** 审批与打卡取交集配置。 */
    @SerializedName("applycheckin")
    private OtApplyConf applyCheckin;

    /** 是否允许加班时长记为调休或加班费。 */
    @SerializedName("ot_trans_enable")
    private Boolean otTransEnable;

    /** 加班转换类型：1-记为调休，2-记为加班费。 */
    @SerializedName("ot_trans_type")
    private Integer otTransType;

    /** 同步假期信息（记为调休）。 */
    @SerializedName("vacation")
    private OtVacation vacation;

    /** 加班时段：0-全天，1-仅允许上班前，2-仅允许下班后。 */
    @SerializedName("ot_time_range")
    private Integer otTimeRange;
  }

  /** 加班审批/交集休息配置容器。 */
  @Data
  @Accessors(chain = true)
  public static class OtApplyConf implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 休息时间配置。 */
    @SerializedName("restinfo")
    private OtRestInfo restInfo;
  }

  /** 以打卡为准的加班配置。 */
  @Data
  @Accessors(chain = true)
  public static class OtCheckinConf implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 下班后多久开始计算加班，单位秒。 */
    @SerializedName("ot_time_start")
    private Integer otTimeStart;

    /** 最小加班时长，单位秒。 */
    @SerializedName("ot_time_min")
    private Integer otTimeMin;

    /** 最大加班时长，单位秒。 */
    @SerializedName("ot_time_max")
    private Integer otTimeMax;

    /** 休息时间配置。 */
    @SerializedName("restinfo")
    private OtRestInfo restInfo;
  }

  /** 加班休息扣除配置。 */
  @Data
  @Accessors(chain = true)
  public static class OtRestInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 休息扣除方式：0-不扣除，1-指定休息时间，2-按加班时长扣除。 */
    @SerializedName("type")
    private Integer type;

    /** 指定休息时间扣除列表（最多10个）。 */
    @SerializedName("fix_time_rule_list")
    private List<FixTimeRule> fixTimeRuleList;

    /** 按加班时长扣除规则。 */
    @SerializedName("cal_ottime_rule")
    private CalOtTimeRule calOtTimeRule;
  }

  /** 指定加班休息扣除时段。 */
  @Data
  @Accessors(chain = true)
  public static class FixTimeRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 休息开始时间，单位秒。 */
    @SerializedName("fix_time_begin_sec")
    private Integer fixTimeBeginSec;

    /** 休息结束时间，单位秒。 */
    @SerializedName("fix_time_end_sec")
    private Integer fixTimeEndSec;
  }

  /** 按加班时长扣除休息规则。 */
  @Data
  @Accessors(chain = true)
  public static class CalOtTimeRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 扣除条件列表（最多5个）。 */
    @SerializedName("items")
    private List<CalOtTimeItem> items;
  }

  /** 按加班时长扣除明细。 */
  @Data
  @Accessors(chain = true)
  public static class CalOtTimeItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 加班满多少秒（递增）。 */
    @SerializedName("ot_time")
    private Integer otTime;

    /** 扣除休息时长，单位秒。 */
    @SerializedName("rest_time")
    private Integer restTime;
  }

  /** 加班调休假勤同步配置。 */
  @Data
  @Accessors(chain = true)
  public static class OtVacation implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 调休比例（百分比，默认100，最大3000）。 */
    @SerializedName("trans_ratio")
    private Integer transRatio;

    /** 是否自动关联假勤，默认true。 */
    @SerializedName("sync_vacation")
    private Boolean syncVacation;
  }

  /** 加班时长单位与取整配置。 */
  @Data
  @Accessors(chain = true)
  public static class TimeUnitConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 加班单位：2-小时，3-天。 */
    @SerializedName("ot_time_unit")
    private Integer otTimeUnit;

    /** 单位换算：1天等于多少秒（3600~86400）。 */
    @SerializedName("perday_duration_secs")
    private Integer perdayDurationSecs;

    /** 取整方式：1-四舍五入，2-向上取整，3-向下取整。 */
    @SerializedName("rounding_method")
    private Integer roundingMethod;

    /** 四舍五入保留小数位：0或1。 */
    @SerializedName("rounding_precision")
    private Integer roundingPrecision;

    /** 向上/向下取整步长，单位秒。 */
    @SerializedName("step_size")
    private Integer stepSize;
  }

  /** 补卡提醒配置。 */
  @Data
  @Accessors(chain = true)
  public static class BukaRemind implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否开启补卡提醒。 */
    @SerializedName("open_remind")
    private Boolean openRemind;

    /** 补卡提醒日期（当月15~30，次月1~26）。 */
    @SerializedName("buka_remind_day")
    private Integer bukaRemindDay;

    /** 补卡提醒月份：0-当月，1-次月。 */
    @SerializedName("buka_remind_month")
    private Integer bukaRemindMonth;
  }
}
