package me.chanjar.weixin.cp.bean.oa.journal;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取汇报统计数据响应（/cgi-bin/oa/journal/get_stat_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/93395">获取汇报统计数据</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "statList")
@EqualsAndHashCode(callSuper = true)
public class WxCpJournalStatListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 统计数据列表.
   */
  @SerializedName("stat_list")
  private List<StatItem> statList;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpJournalStatListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpJournalStatListResult.class);
  }

  /**
   * 单周期统计项.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString(exclude = {"reportList", "unreportList"})
  @EqualsAndHashCode
  public static class StatItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("template_id")
    private String templateId;

    @SerializedName("template_name")
    private String templateName;

    @SerializedName("report_range")
    private RangeInfo reportRange;

    @SerializedName("white_range")
    private RangeInfo whiteRange;

    @SerializedName("receivers")
    private ReceiverRangeInfo receivers;

    @SerializedName("cycle_begin_time")
    private Long cycleBeginTime;

    @SerializedName("cycle_end_time")
    private Long cycleEndTime;

    @SerializedName("stat_begin_time")
    private Long statBeginTime;

    @SerializedName("stat_end_time")
    private Long statEndTime;

    @SerializedName("report_list")
    private List<UserReportItem> reportList;

    @SerializedName("unreport_list")
    private List<UserReportItem> unreportList;

    /**
     * 汇报方式：2-按日汇报；3-按周汇报；4-按月汇报.
     */
    @SerializedName("report_type")
    private Integer reportType;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class RangeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("user_list")
    private List<WxCpJournalRecordDetailResult.UserRef> userList;

    @SerializedName("party_list")
    private List<PartyRef> partyList;

    @SerializedName("tag_list")
    private List<TagRef> tagList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class ReceiverRangeInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("user_list")
    private List<WxCpJournalRecordDetailResult.UserRef> userList;

    @SerializedName("tag_list")
    private List<TagRef> tagList;

    @SerializedName("leader_list")
    private List<LeaderRef> leaderList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class PartyRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_partyid")
    private String openPartyId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class TagRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_tagid")
    private String openTagId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class LeaderRef implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("level")
    private Integer level;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class UserReportItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("user")
    private WxCpJournalRecordDetailResult.UserRef user;

    @SerializedName("itemlist")
    private List<ReportRecordBrief> itemList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class ReportRecordBrief implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("journaluuid")
    private String journalUuid;

    @SerializedName("reporttime")
    private Long reportTime;

    /**
     * 是否迟交：1-迟交，0-非迟交.
     */
    @SerializedName("flag")
    private Integer flag;
  }
}
