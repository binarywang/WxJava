package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 仍在会议中的参会成员。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRealtimeAttendees extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 示例中的会议状态。 */
  @SerializedName("status")
  private String status;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("attendees")
  private List<Attendee> attendees;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Attendee implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 企业内成员ID。 */
    @SerializedName("userid")
    private String userId;

    /** 成员在当场会议中的临时ID。 */
    @SerializedName("tmp_openid")
    private String tmpOpenId;

    /** 入会时间戳，单位秒。 */
    @SerializedName("join_time")
    private String joinTime;

    /** 设备类型。 */
    @SerializedName("instance_id")
    private Integer instanceId;

    /** 成员角色。 */
    @SerializedName("role")
    private Integer role;

    /** 入会方式。 */
    @SerializedName("join_type")
    private Integer joinType;

    @SerializedName("audio_state")
    private Boolean audioState;

    @SerializedName("video_state")
    private Boolean videoState;

    @SerializedName("screen_shared_state")
    private Boolean screenSharedState;
  }
}
