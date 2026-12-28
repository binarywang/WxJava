package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** SIP 或 H.323 会议室连接器状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingMraStatus extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("tmp_openid")
  private String tmpOpenId;

  /** 设备类型，MRA为9。 */
  @SerializedName("instance_id")
  private Integer instanceId;

  @SerializedName("user_role")
  private Integer userRole;

  @SerializedName("webinar_member_role")
  private Integer webinarMemberRole;

  /** 仅在会中返回。 */
  @SerializedName("ip")
  private String ip;

  @SerializedName("name")
  private String name;

  @SerializedName("audio_state")
  private Boolean audioState;

  @SerializedName("video_state")
  private Boolean videoState;

  @SerializedName("screen_shared_state")
  private Boolean screenSharedState;

  /** 1等分，2全屏，3一加多。 */
  @SerializedName("default_layout")
  private Integer defaultLayout;

  @SerializedName("raise_hands_state")
  private Boolean raiseHandsState;
}
