package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 上报统计，未返回的统计项为空。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridReportStatus extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 办理中。 */
  @SerializedName("processing")
  private Long processing;

  /** 今日上报。 */
  @SerializedName("added_today")
  private Long addedToday;

  /** 今日办结。 */
  @SerializedName("solved_today")
  private Long solvedToday;

  /** 单位累计上报。 */
  @SerializedName("total_case")
  private Long totalCase;

  /** 巡查上报待分配。 */
  @SerializedName("to_be_assigned")
  private Long toBeAssigned;

  /** 单位累计办结。 */
  @SerializedName("total_solved")
  private Long totalSolved;

  /** 居民上报待受理。 */
  @SerializedName("pending")
  private Long pending;

  /** 居民上报单位累计受理。 */
  @SerializedName("total_accepted")
  private Long totalAccepted;
}
