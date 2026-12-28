package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会中成员的终端与昵称。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingNickname implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 当场会议的成员临时ID。 */
  @SerializedName("tmp_openid")
  private String tmpOpenId;

  /** 成员终端类型。 */
  @SerializedName("instance_id")
  private Integer instanceId;

  /** 可不填，最多20个字符。 */
  @SerializedName("nickname")
  private String nickname;
}
