package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 发起会议投票结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingPollResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 本次投票的实例ID。 */
  @SerializedName("poll_id")
  private String pollId;
}
