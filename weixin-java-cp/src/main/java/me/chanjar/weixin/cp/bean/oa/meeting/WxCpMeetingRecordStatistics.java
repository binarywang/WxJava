package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议录制按日访问统计。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRecordStatistics extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("summaries")
  @JsonAdapter(WxCpMeetingListAdapter.class)
  private List<Summary> summaries;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Summary implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 统计日期，yyyy-MM-dd。 */
    @SerializedName("date")
    private String date;

    @SerializedName("view_count")
    private Integer viewCount;

    @SerializedName("download_count")
    private Integer downloadCount;
  }
}
