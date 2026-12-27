package me.chanjar.weixin.channel.bean.live;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 视频号当前直播预约记录列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FinderLiveNoticeRecordListResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 当前直播预约记录。 */
  @ToString.Exclude
  @JsonProperty("live_notice_list")
  private List<LiveNoticeRecord> liveNoticeList;

  /** 单场直播的预约记录。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class LiveNoticeRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 预约 ID。 */
    @JsonProperty("notice_id")
    private String noticeId;
    /** 预约状态。 */
    @ToString.Include
    private Integer status;
    /** 预约状态说明。 */
    @JsonProperty("status_wording")
    private String statusWording;
    /** 预约直播的开始时间，使用微信返回的字符串格式。 */
    @JsonProperty("start_time")
    private String startTime;
    /** 预约描述。 */
    private String description;
    /** 开播视频号昵称。 */
    private String nickname;
    /** 开播视频号头像链接。 */
    @JsonProperty("head_url")
    private String headUrl;
  }
}
