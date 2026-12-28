package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会控操作的成员和终端。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingParticipant implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 成员在当场会议中的临时ID。 */
  @SerializedName("tmp_openid")
  private String tmpOpenId;

  /** 与实时成员列表对应的终端类型。 */
  @SerializedName("instance_id")
  private Integer instanceId;
}
