package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 云录制转写段落索引。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingTranscriptParagraphs extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 声纹识别状态，0未完成，1已完成。 */
  @SerializedName("audio_detect")
  private Integer audioDetect;

  @SerializedName("paragraphs")
  private List<Paragraph> paragraphs;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Paragraph implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 段落ID。 */
    @SerializedName("pid")
    private String pid;

    /** 起始毫秒。 */
    @SerializedName("start_time")
    private Long startTime;

    /** 结束毫秒。 */
    @SerializedName("end_time")
    private Long endTime;
  }
}
