package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 创建或修改网络研讨会的公共参数。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWebinarRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，主题，最多255个字符。 */
  @SerializedName("title")
  private String title;

  /** 主办方，最多40个字符。 */
  @SerializedName("sponsor")
  private String sponsor;

  /** 必填，Unix秒字符串。 */
  @SerializedName("start_time")
  private String startTime;

  /** 必填，Unix秒字符串。 */
  @SerializedName("end_time")
  private String endTime;

  /** 必填，0公开，1报名，2密码。 */
  @SerializedName("admission_type")
  private Integer admissionType;

  /** 修改时会覆盖原主持人。 */
  @SerializedName("hosts")
  private List<Host> hosts;

  /** 密码模式必填，4至6位数字。 */
  @SerializedName("password")
  private String password;

  /** 活动页封面地址。 */
  @SerializedName("cover_url")
  private String coverUrl;

  /** 活动页描述，最多5000个字符。 */
  @SerializedName("description")
  private String description;

  @SerializedName("enable_guest_invite_link")
  private Boolean enableGuestInviteLink;

  @SerializedName("media_setting")
  private MediaSetting mediaSetting;

  @SerializedName("enable_qa")
  private Boolean enableQa;

  /** 最多50项，每项不超过10个中文字符。 */
  @SerializedName("sensitive_words")
  private List<String> sensitiveWords;

  @SerializedName("enable_manual_check")
  private Boolean enableManualCheck;

  @SerializedName("activity_page")
  private Boolean activityPage;

  /** 活动页是否展示人数，0否，1是。 */
  @SerializedName("display_number_of_attendees")
  private Integer displayNumberOfAttendees;

  /** 必填，允许观众回放时须开启云录制。 */
  @SerializedName("playback_for_audience")
  private Boolean playbackForAudience;

  @SerializedName("preparation_mode")
  private Boolean preparationMode;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Host implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主持人ID。 */
    @SerializedName("userid")
    private String userId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MediaSetting implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName(value = "enable_enter_mute", alternate = "mute_enable_join")
    private Boolean enableEnterMute;

    @SerializedName("allow_unmute_self")
    private Boolean allowUnmuteSelf;

    @SerializedName("allow_enter_before_host")
    private Boolean allowEnterBeforeHost;

    @SerializedName("enable_screen_watermark")
    private Boolean enableScreenWatermark;

    /** 0单排，1多排。 */
    @SerializedName("watermark_type")
    private Integer watermarkType;

    @SerializedName("allow_external_user")
    private Boolean allowExternalUser;

    /** 自动录制类型，none禁用，local本地，cloud云端。 */
    @SerializedName("auto_record_type")
    private String autoRecordType;

    @SerializedName("attendee_join_auto_record")
    private Boolean attendeeJoinAutoRecord;

    @SerializedName("enable_host_pause_auto_record")
    private Boolean enableHostPauseAutoRecord;
  }
}
