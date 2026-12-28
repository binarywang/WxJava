package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** Rooms 控制器列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomControllers extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("controller_info_list")
  private List<Controller> controllerInfoList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Controller implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("rooms_id")
    private String roomsId;

    @SerializedName("meeting_room_name")
    private String meetingRoomName;

    @SerializedName("meeting_room_location")
    private String meetingRoomLocation;

    @SerializedName("controller_name")
    private String controllerName;

    @SerializedName("manufacture_name")
    private String manufactureName;

    @SerializedName("controller_model")
    private String controllerModel;

    @SerializedName("app_version")
    private String appVersion;

    /** 0离线，1在线。 */
    @SerializedName("status")
    private String status;

    @SerializedName("framework_version")
    private String frameworkVersion;

    @SerializedName("ip_address")
    private String ipAddress;

    @SerializedName("mac_address")
    private String macAddress;

    @SerializedName("cpu_type")
    private String cpuType;

    @SerializedName("cpu_usage")
    private String cpuUsage;

    @SerializedName("network_type")
    private String networkType;

    @SerializedName("mem_usage")
    private String memUsage;
  }
}
