package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 已结束会议及参会终端的健康度，分项质量为0无数据、1好、2较好、3中、4差。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingQuality extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 0无数据，1健康，2告警。 */
  @SerializedName("quality")
  private Integer quality;

  @SerializedName("audio_quality")
  private Integer audioQuality;

  @SerializedName("video_quality")
  private Integer videoQuality;

  @SerializedName("screen_share_quality")
  private Integer screenShareQuality;

  @SerializedName("network_quality")
  private Integer networkQuality;

  /** 告警问题。 */
  @SerializedName("problems")
  private List<String> problems;

  @SerializedName("attendees")
  private List<Attendee> attendees;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Attendee implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid")
    private String userId;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    @SerializedName("instance_id")
    private Integer instanceId;

    /** 0无数据，1健康，2告警。 */
    @SerializedName("quality")
    private Integer quality;

    @SerializedName("audio_quality")
    private Integer audioQuality;

    @SerializedName("video_quality")
    private Integer videoQuality;

    @SerializedName("screen_share_quality")
    private Integer screenShareQuality;

    @SerializedName("network_quality")
    private Integer networkQuality;

    /** 告警问题。 */
    @SerializedName("problems")
    private List<String> problems;
  }
}
