package me.chanjar.weixin.cp.bean.kf;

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
 * 微信客服组件获取客服数据统计响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99367">获取客服数据统计</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpKfGetStatisticResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 统计数据列表.
   */
  @SerializedName("statistic_list")
  private List<StatisticItem> statisticList;

  public static WxCpKfGetStatisticResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpKfGetStatisticResp.class);
  }

  /**
   * 单日统计项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class StatisticItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("stat_time")
    private Long statTime;

    @SerializedName("statistic")
    private Statistic statistic;
  }

  /**
   * 统计数据详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class Statistic implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("session_cnt")
    private Long sessionCnt;

    @SerializedName("customer_cnt")
    private Long customerCnt;

    @SerializedName("customer_msg_cnt")
    private Long customerMsgCnt;

    @SerializedName("upgrade_service_customer_cnt")
    private Long upgradeServiceCustomerCnt;

    @SerializedName("ai_session_reply_cnt")
    private Long aiSessionReplyCnt;

    @SerializedName("servicer_session_cnt")
    private Long servicerSessionCnt;

    @SerializedName("reply_rate")
    private Float replyRate;

    @SerializedName("first_reply_average_sec")
    private Float firstReplyAverageSec;

    @SerializedName("satisfaction_investgate_cnt")
    private Long satisfactionInvestgateCnt;

    @SerializedName("satisfaction_participation_rate")
    private Float satisfactionParticipationRate;

    @SerializedName("satisfied_rate")
    private Float satisfiedRate;

    @SerializedName("middling_rate")
    private Float middlingRate;

    @SerializedName("dissatisfied_rate")
    private Float dissatisfiedRate;
  }
}
