package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 云录制转写详情，段落、句子及词的起止时间均为文件内的毫秒位置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingTranscript extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("transcripts")
  private Detail transcripts;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("paragraphs")
    private List<Paragraph> paragraphs;

    @SerializedName("keywords")
    private List<String> keywords;

    /** 声纹识别状态，0未完成，1已完成。 */
    @SerializedName("audio_detect")
    private Integer audioDetect;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Paragraph implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("pid")
    private String pid;

    @SerializedName("start_time")
    private Long startTime;

    @SerializedName("end_time")
    private Long endTime;

    @SerializedName("speaker_info")
    private Speaker speakerInfo;

    @SerializedName("sentences")
    private List<Sentence> sentences;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Speaker implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 同企业成员才返回。 */
    @SerializedName("userid")
    private String userId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Sentence implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("sid")
    private String sid;

    @SerializedName("start_time")
    private Long startTime;

    @SerializedName("end_time")
    private Long endTime;

    @SerializedName("words")
    private List<Word> words;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Word implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("wid")
    private String wid;

    @SerializedName("start_time")
    private Long startTime;

    @SerializedName("end_time")
    private Long endTime;

    @SerializedName("text")
    private String text;
  }
}
