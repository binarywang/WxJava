package cn.binarywang.wx.miniapp.bean.cloud;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 获取云开发统计数据请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_getcloudbasestatistics.html">获取云开发数据</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxCloudGetStatisticsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 获取动作（必填）：smsMarketingOverviewData（短信营销概览数据）、
   * smsMarketingConversionData（短信营销转化数据）、
   * smsMarketingRealTimeData（短信营销实时数据）。
   */
  @SerializedName("action")
  private String action;

  /** 开始时间戳（秒，必填）。 */
  @SerializedName("begin_date")
  private Long beginDate;

  /** 结束时间戳（秒，必填）。 */
  @SerializedName("end_date")
  private Long endDate;

  /** 分页 limit（overview/conversion 时必填）。 */
  @SerializedName("page_limit")
  private Integer pageLimit;

  /** 分页 offset（overview/conversion 时必填）。 */
  @SerializedName("page_offset")
  private Integer pageOffset;

  /** 筛选条件（可选，官方请求示例包含 env_id、activity_id、by_channel_id）。 */
  @SerializedName("condition")
  private Condition condition;

  /** 查询筛选条件。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class Condition implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 环境 ID。 */
    @SerializedName("env_id")
    private String envId;

    /** 活动 ID。 */
    @SerializedName("activity_id")
    private String activityId;

    /** 渠道分组标识（如 "0"）。 */
    @SerializedName("by_channel_id")
    private String byChannelId;
  }
}
