package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** Rooms 可用设备及健康状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomDevices extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("device_info_list")
  private List<Device> deviceInfoList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Device implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("meeting_room_id")
    private String meetingRoomId;

    @SerializedName("meeting_room_name")
    private String meetingRoomName;

    @SerializedName("meeting_room_location")
    private String meetingRoomLocation;

    /** 设备ID。 */
    @SerializedName("rooms_id")
    private String roomsId;

    @SerializedName("device_model")
    private String deviceModel;

    @SerializedName("app_version")
    private String appVersion;

    @SerializedName("meeting_room_status")
    private Integer meetingRoomStatus;

    @SerializedName("device_monitor_info")
    private Monitor deviceMonitorInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Monitor implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("camera_status")
    private Boolean cameraStatus;

    @SerializedName("microphone_status")
    private Boolean microphoneStatus;

    @SerializedName("speaker_status")
    private Boolean speakerStatus;
  }
}
