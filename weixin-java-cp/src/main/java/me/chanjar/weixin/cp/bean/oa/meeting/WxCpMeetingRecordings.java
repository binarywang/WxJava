package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议云录制列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRecordings extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName(value = "record_list", alternate = "record_meetings")
  private List<Recording> recordList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Recording implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("meeting_record_id")
    private String meetingRecordId;

    @SerializedName("meetingid")
    private String meetingId;

    @SerializedName("meeting_code")
    private String meetingCode;

    @SerializedName("host_user_id")
    private String hostUserId;

    /** 会议开始时间，Unix毫秒。 */
    @SerializedName("meeting_start_time")
    private Long meetingStartTime;

    @SerializedName("title")
    private String title;

    /** 1录制中，3转码完成。 */
    @SerializedName("state")
    private Integer state;

    /** 转码完成后才返回文件列表。 */
    @SerializedName(value = "record_file_list", alternate = "record_files")
    private List<FileInfo> recordFileList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FileInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("record_file_id")
    private String recordFileId;

    /** 开始录制时间，Unix毫秒。 */
    @SerializedName("record_start_time")
    private Long recordStartTime;

    /** 结束录制时间，Unix毫秒。 */
    @SerializedName("record_end_time")
    private Long recordEndTime;

    /** 字节数。 */
    @SerializedName("record_size")
    private Long recordSize;

    /** 0未开启共享，1开启共享。 */
    @SerializedName("sharing_state")
    private Integer sharingState;

    @SerializedName("sharing_url")
    private String sharingUrl;

    @SerializedName("required_same_corp")
    private Boolean requiredSameCorp;

    @SerializedName("required_attendee")
    private Boolean requiredAttendee;

    @SerializedName("password")
    private String password;

    /** 共享链接到期时间，Unix毫秒。 */
    @SerializedName("sharing_expire")
    private Long sharingExpire;

    @SerializedName("allow_download")
    private Boolean allowDownload;
  }
}
