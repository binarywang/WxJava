package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 网络研讨会创建结果或会议详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWebinar extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("meetingid")
  private String meetingId;

  @SerializedName("meeting_code")
  private String meetingCode;

  @SerializedName(value = "title", alternate = "subject")
  private String title;

  @SerializedName("start_time")
  private String startTime;

  @SerializedName("end_time")
  private String endTime;

  @SerializedName("admission_type")
  private Integer admissionType;

  @SerializedName("password")
  private String password;

  @SerializedName("audience_join_link")
  private String audienceJoinLink;

  @SerializedName("guest_join_link")
  private String guestJoinLink;

  @SerializedName("manual_check_link")
  private String manualCheckLink;

  @SerializedName("manual_check_password")
  private String manualCheckPassword;
}
