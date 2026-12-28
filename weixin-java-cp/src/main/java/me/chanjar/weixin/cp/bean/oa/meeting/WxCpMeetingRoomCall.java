package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** Rooms 会议室呼叫结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomCall extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 呼叫ID，取消呼叫时传入。 */
  @SerializedName("invite_id")
  private String inviteId;
}
