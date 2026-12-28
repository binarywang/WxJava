package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 创建预约会议的返回结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingCreateResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 会议ID。 */
  @SerializedName("meetingid")
  private String meetingId;

  /** 无有效会议账号的受邀成员。 */
  @SerializedName("excess_users")
  private List<String> excessUsers;

  /** 会议号。 */
  @SerializedName("meeting_code")
  private String meetingCode;

  /** 入会链接。 */
  @SerializedName("meeting_link")
  private String meetingLink;
}
