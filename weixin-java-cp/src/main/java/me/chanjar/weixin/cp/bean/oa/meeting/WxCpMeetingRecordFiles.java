package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议云录制文件及访问地址。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRecordFiles extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("meeting_record_id")
  private String meetingRecordId;

  @SerializedName("meetingid")
  private String meetingId;

  @SerializedName("meeting_code")
  private String meetingCode;

  @SerializedName("title")
  private String title;

  @SerializedName("record_files")
  private List<FileInfo> recordFiles;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FileInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("record_file_id")
    private String recordFileId;

    /** 播放地址。 */
    @SerializedName("view_address")
    private String viewAddress;

    /** 视频下载地址，默认6小时有效。 */
    @SerializedName("download_address")
    private String downloadAddress;

    @SerializedName("download_address_file_type")
    private String downloadAddressFileType;

    /** 音频下载地址，默认6小时有效。 */
    @SerializedName("audio_address")
    private String audioAddress;

    @SerializedName("audio_address_file_type")
    private String audioAddressFileType;

    @SerializedName("meeting_summary")
    @JsonAdapter(WxCpMeetingListAdapter.class)
    private List<WxCpMeetingRecordFile.Document> meetingSummary;
  }
}
