package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 单个云录制文件、纪要与智能转写文档。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRecordFile extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("meetingid")
  private String meetingId;

  @SerializedName("meeting_code")
  private String meetingCode;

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

  @SerializedName("record_name")
  private String recordName;

  @SerializedName("start_time")
  private Long startTime;

  @SerializedName("end_time")
  private Long endTime;

  @SerializedName("meeting_record_name")
  private String meetingRecordName;

  @SerializedName("meeting_summary")
  @JsonAdapter(WxCpMeetingListAdapter.class)
  private List<Document> meetingSummary;

  @SerializedName("ai_meeting_transcripts")
  private List<Document> aiMeetingTranscripts;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Document implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 下载地址，默认1小时有效。 */
    @SerializedName("download_address")
    private String downloadAddress;

    @SerializedName("file_type")
    private String fileType;
  }
}
