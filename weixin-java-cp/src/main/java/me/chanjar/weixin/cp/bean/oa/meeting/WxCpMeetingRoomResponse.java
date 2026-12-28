package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** Rooms 会议室呼叫应答。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomResponse extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 应答状态，0无应答，1未呼叫，2入会中，3拒绝，4呼叫中，5取消呼叫（仅Rooms），6已离会。 */
  @SerializedName("status")
  private Integer status;

  /** 最近一次应答时间。 */
  @SerializedName("response_time")
  private String responseTime;
}
