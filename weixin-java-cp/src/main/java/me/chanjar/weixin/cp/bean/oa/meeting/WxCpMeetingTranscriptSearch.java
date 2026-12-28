package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 云录制转写搜索命中及时间线。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingTranscriptSearch extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("hits")
  private List<Hit> hits;

  @SerializedName("timelines")
  private List<Timeline> timelines;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Hit implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("pid")
    private String pid;

    @SerializedName("sid")
    private String sid;

    /** 匹配文本相对于词的偏移。 */
    @SerializedName("offset")
    private Integer offset;

    /** 匹配长度。 */
    @SerializedName("length")
    private Integer length;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Timeline implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("pid")
    private String pid;

    @SerializedName("sid")
    private String sid;

    /** 匹配词在文件中的起始毫秒。 */
    @SerializedName("start_time")
    private Long startTime;
  }
}
