package me.chanjar.weixin.cp.bean.oa;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 企业假期管理配置信息.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93375
 *
 * @author Wang_Wong
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpCorpConfInfo extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 7387181805254287157L;

  @SerializedName("lists")
  private List<CorpConf> lists;

  /**
   * The type Corp conf.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class CorpConf implements Serializable {
    private static final long serialVersionUID = -5696099236344075582L;

    @SerializedName("id")
    private Integer id;

    @SerializedName("name")
    private String name;

    @SerializedName("time_attr")
    private Integer timeAttr;

    @SerializedName("duration_type")
    private Integer durationType;

    @SerializedName("quota_attr")
    private QuotaAttr quotaAttr;

    @SerializedName("perday_duration")
    private Integer perdayDuration;

    /**
     * 是否关联加班调休，0-不关联，1-关联.
     */
    @SerializedName("is_newovertime")
    private Integer isNewovertime;

    /**
     * 入职时间大于 n 个月可用该假期，单位为月.
     */
    @SerializedName("enter_comp_time_limit")
    private Integer enterCompTimeLimit;

    /**
     * 假期过期规则.
     */
    @SerializedName("expire_rule")
    private ExpireRule expireRule;

  }

  /**
   * The type Quota attr.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class QuotaAttr implements Serializable {
    private static final long serialVersionUID = -5696099236344075582L;

    @SerializedName("type")
    private Integer type;

    @SerializedName("autoreset_time")
    private Integer autoresetTime;

    @SerializedName("autoreset_duration")
    private Integer autoresetDuration;

    /**
     * 额度计算类型（自动按年发放时有效）：0-固定额度，1-按工龄计算，2-按司龄计算.
     */
    @SerializedName("quota_rule_type")
    private Integer quotaRuleType;

    /**
     * 额度计算规则.
     */
    @SerializedName("quota_rules")
    private QuotaRules quotaRules;

    /**
     * 是否按照入职日期发放假期.
     */
    @SerializedName("at_entry_date")
    private Boolean atEntryDate;

    /**
     * 自动按月发放的发放时间.
     */
    @SerializedName("auto_reset_month_day")
    private Integer autoResetMonthDay;

  }

  /**
   * 假期额度计算规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class QuotaRules implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 额度计算规则区间列表.
     */
    @SerializedName("list")
    private List<QuotaRuleItem> list;

    /**
     * 是否根据实际入职时间计算假期.
     */
    @SerializedName("based_on_actual_work_time")
    private Boolean basedOnActualWorkTime;
  }

  /**
   * 额度计算规则区间项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class QuotaRuleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("quota")
    private Long quota;

    @SerializedName("begin")
    private Integer begin;

    @SerializedName("end")
    private Integer end;
  }

  /**
   * 假期过期规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class ExpireRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 过期规则类型：1-按固定时间过期，2-从发放日按年过期，3-从发放日按月过期，4-不过期.
     */
    @SerializedName("type")
    private Integer type;

    /**
     * 有效期（按年/月）.
     */
    @SerializedName("duration")
    private Long duration;

    /**
     * 失效日期（按固定时间过期时有效）.
     */
    @SerializedName("date")
    private MonthDay date;

    /**
     * 是否允许延长有效期.
     */
    @SerializedName("extern_duration_enable")
    private Boolean externDurationEnable;

    /**
     * 延长有效期的具体时间.
     */
    @SerializedName("extern_duration")
    private MonthDay externDuration;
  }

  /**
   * 月日结构.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class MonthDay implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("month")
    private Integer month;

    @SerializedName("day")
    private Integer day;
  }

  /**
   * From json wx cp corp conf info.
   *
   * @param json the json
   * @return the wx cp corp conf info
   */
  public static WxCpCorpConfInfo fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCorpConfInfo.class);
  }

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
