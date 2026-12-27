package me.chanjar.weixin.channel.bean.live;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 视频号当前直播记录列表。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FinderLiveRecordListResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 当前直播记录。 */
  @ToString.Exclude
  @JsonProperty("live_list")
  private List<LiveRecord> liveList;

  /** 单场直播记录。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class LiveRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 直播 ID。 */
    @JsonProperty("export_id")
    private String exportId;
    /** 直播描述。 */
    private String description;
    /** 直播封面链接。 */
    @JsonProperty("cover_url")
    private String coverUrl;
    /** 开播视频号昵称。 */
    private String nickname;
    /** 开播视频号头像链接。 */
    @JsonProperty("head_url")
    private String headUrl;
  }
}
