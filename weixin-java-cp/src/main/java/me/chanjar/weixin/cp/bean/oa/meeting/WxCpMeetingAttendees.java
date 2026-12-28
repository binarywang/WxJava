package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 已参会成员列表，含已离会成员。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingAttendees extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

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

    @SerializedName("userid")
    private String userId;

    @SerializedName("tmp_openid")
    private String tmpOpenId;

    /** 入会时间戳，单位秒。 */
    @SerializedName("join_time")
    private String joinTime;

    /** 离会时间戳，单位秒。 */
    @SerializedName("quit_time")
    private String quitTime;

    /** 终端设备类型。 */
    @SerializedName("instance_id")
    private Integer instanceId;

    /** 成员角色。 */
    @SerializedName("role")
    private Integer role;

    /** 研讨会成员角色。 */
    @SerializedName("webinar_role")
    private Integer webinarRole;

    /** 入会方式。 */
    @SerializedName("join_type")
    private Integer joinType;

    /** 在会成员的网络类型。 */
    @SerializedName("net")
    private String net;

    @SerializedName("audio_state")
    private Boolean audioState;

    @SerializedName("video_state")
    private Boolean videoState;

    @SerializedName("screen_shared_state")
    private Boolean screenSharedState;

    /** 通过专属链接入会时的用户专属字段。 */
    @SerializedName("customer_data")
    private String customerData;
  }
}
