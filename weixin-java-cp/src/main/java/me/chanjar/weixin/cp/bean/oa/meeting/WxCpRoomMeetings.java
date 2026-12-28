package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** Rooms 会议室下的会议列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpRoomMeetings extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("meeting_info_list")
  private List<MeetingInfo> meetingInfoList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MeetingInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("meetingid")
    private String meetingId;

    @SerializedName("meeting_code")
    private String meetingCode;

    @SerializedName("subject")
    private String subject;

    @SerializedName("status")
    private String status;

    @SerializedName("meeting_type")
    private Integer meetingType;

    /** 预订开始时间，Unix秒。 */
    @SerializedName("start_time")
    private Long startTime;

    /** 预订结束时间，Unix秒。 */
    @SerializedName("end_time")
    private Long endTime;
  }
}
