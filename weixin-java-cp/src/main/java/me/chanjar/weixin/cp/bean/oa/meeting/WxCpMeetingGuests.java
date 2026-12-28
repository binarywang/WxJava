package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 预约会议嘉宾列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingGuests extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("meetingid")
  private String meetingId;

  @SerializedName("meeting_code")
  private String meetingCode;

  @SerializedName("title")
  private String title;

  @SerializedName("guests")
  private List<WxCpMeeting.Guest> guests;
}
