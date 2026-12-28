package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import java.util.List;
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

  @SerializedName("status")
  private String status;

  @SerializedName("sponsor")
  private String sponsor;

  @SerializedName("hosts")
  private List<WxCpWebinarRequest.Host> hosts;

  @SerializedName("cover_url")
  private String coverUrl;

  @SerializedName("description")
  private String description;

  @SerializedName("enable_guest_invite_link")
  private Boolean enableGuestInviteLink;

  @SerializedName("media_setting")
  private WxCpWebinarRequest.MediaSetting mediaSetting;

  @SerializedName("enable_qa")
  private Boolean enableQa;

  @SerializedName("activity_page")
  private Boolean activityPage;

  @SerializedName("display_number_of_attendees")
  private Integer displayNumberOfAttendees;

  @SerializedName("playback_for_audience")
  private Boolean playbackForAudience;

  @SerializedName("playback_url")
  private String playbackUrl;

  @SerializedName("preparation_mode")
  private Boolean preparationMode;

  @SerializedName("warm_up_picture")
  private String warmUpPicture;

  @SerializedName("warm_up_video")
  private String warmUpVideo;

  @SerializedName("allow_attendees_invite_others")
  private Boolean allowAttendeesInviteOthers;
}
