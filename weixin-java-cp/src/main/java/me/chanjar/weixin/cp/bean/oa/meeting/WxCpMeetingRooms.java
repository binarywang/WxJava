package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 预订结果或分页查询的 Rooms 会议室列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRooms extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 分页查询时返回。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("meeting_room_list")
  private List<Room> meetingRoomList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("meeting_room_id")
    private String meetingRoomId;

    @SerializedName("meeting_room_name")
    private String meetingRoomName;

    @SerializedName("meeting_room_location")
    private String meetingRoomLocation;

    /** 0普通，1专款，2试用。 */
    @SerializedName("account_type")
    private Integer accountType;

    /** 激活码。 */
    @SerializedName("active_code")
    private String activeCode;

    /** 容纳人数。 */
    @SerializedName("participant_number")
    private Long participantNumber;

    /** 0未激活，1未绑定，2空闲，3使用中，4离线。 */
    @SerializedName("meeting_room_status")
    private Integer meetingRoomStatus;

    /** 0未开放预订，1开放预订。 */
    @SerializedName("scheduled_status")
    private Integer scheduledStatus;

    /** 是否允许呼叫。 */
    @SerializedName("is_allow_call")
    private Boolean isAllowCall;
  }
}
