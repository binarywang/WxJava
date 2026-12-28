package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** Rooms 会议室详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomInfo extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("basic_info")
  private BasicInfo basicInfo;

  @SerializedName("account_info")
  private AccountInfo accountInfo;

  @SerializedName("hardware_info")
  private HardwareInfo hardwareInfo;

  @SerializedName("pmi_info")
  private PmiInfo pmiInfo;

  /** 告警通知状态，0未开启，1已开启。 */
  @SerializedName("monitor_status")
  private Integer monitorStatus;

  @SerializedName("is_allow_call")
  private Boolean isAllowCall;

  /** 0未开放预订，1开放预订。 */
  @SerializedName("scheduled_status")
  private Integer scheduledStatus;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class BasicInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("rooms_id_list")
    private List<String> roomsIdList;

    @SerializedName("meeting_room_name")
    private String meetingRoomName;

    @SerializedName("city")
    private String city;

    @SerializedName("building")
    private String building;

    @SerializedName("floor")
    private String floor;

    @SerializedName("participant_number")
    private Long participantNumber;

    @SerializedName("device")
    private String device;

    /** Base64编码的描述。 */
    @SerializedName("desc")
    private String desc;

    /** Base64编码的管理员密码。 */
    @SerializedName("password")
    private String password;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AccountInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("account_type")
    private Integer accountType;

    @SerializedName("valid_period")
    private String validPeriod;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class HardwareInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("factory")
    private String factory;

    @SerializedName("device_model")
    private String deviceModel;

    @SerializedName("sn")
    private String sn;

    @SerializedName("ip")
    private String ip;

    @SerializedName("mac")
    private String mac;

    @SerializedName("rooms_version")
    private String roomsVersion;

    @SerializedName("firmware_version")
    private String firmwareVersion;

    @SerializedName("health_status")
    private String healthStatus;

    @SerializedName("system_type")
    private String systemType;

    @SerializedName("meeting_room_status")
    private Integer meetingRoomStatus;

    @SerializedName("active_time")
    private String activeTime;

    @SerializedName("cpu_info")
    private String cpuInfo;

    @SerializedName("cpu_usage")
    private String cpuUsage;

    @SerializedName("gpu_info")
    private String gpuInfo;

    @SerializedName("net_type")
    private String netType;

    @SerializedName("memory_info")
    private String memoryInfo;

    @SerializedName("monitor_frequency")
    private String monitorFrequency;

    @SerializedName("camera_model")
    private String cameraModel;

    @SerializedName("enable_video_mirror")
    private Boolean enableVideoMirror;

    @SerializedName("microphone_info")
    private String microphoneInfo;

    @SerializedName("speaker_info")
    private String speakerInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class PmiInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 专属会议号。 */
    @SerializedName("pmi_code")
    private String pmiCode;

    /** Base64编码的入会密码。 */
    @SerializedName("pmi_pwd")
    private String pmiPwd;
  }
}
