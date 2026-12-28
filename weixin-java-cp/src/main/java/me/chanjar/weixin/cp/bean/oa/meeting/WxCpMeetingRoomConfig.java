package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;

/** Rooms 会议室的会议和云录制配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomConfig extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("meeting_settings")
  private MeetingSettings meetingSettings;

  @SerializedName("record_settings")
  private RecordSettings recordSettings;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MeetingSettings implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 0关闭，1单排，2多排。 */
    @SerializedName("water_mark")
    private Integer waterMark;

    /** 1开启，2关闭。 */
    @SerializedName("auto_response")
    private Integer autoResponse;

    @SerializedName("caption")
    private Boolean caption;

    @SerializedName("room_pmi")
    private Boolean roomPmi;

    @SerializedName("room_notification")
    private Boolean roomNotification;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RecordSettings implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 0关闭，1全部，2登录，3同企业，4参会成员。 */
    @SerializedName("share_record")
    private Integer shareRecord;

    @SerializedName("download_record")
    private Boolean downloadRecord;
  }
}
