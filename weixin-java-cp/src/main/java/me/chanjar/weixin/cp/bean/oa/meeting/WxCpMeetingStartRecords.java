package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 会议发起记录，按发起时间倒序。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingStartRecords extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("meeting_list")
  private List<Entry> meetingList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Entry implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 发起人ID，外部成员首个入会时返回预约创建者ID。 */
    @SerializedName("userid")
    private String userId;

    /** 发起时间，Unix秒。 */
    @SerializedName("start_time")
    private Long startTime;
  }
}
