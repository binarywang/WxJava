package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 云录制查询条件，会议ID、会议号、创建者成员ID三选一。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRecordQuery implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("meetingid")
  private String meetingId;

  @SerializedName("meeting_code")
  private String meetingCode;

  /** 会议创建者的成员ID。 */
  @SerializedName("userid")
  private String userId;

  /** 必填，开始Unix秒。 */
  @SerializedName("start_time")
  private Long startTime;

  /** 必填，结束Unix秒，区间不超过31天。 */
  @SerializedName("end_time")
  private Long endTime;

  /** 上页的下一页游标。 */
  @SerializedName("cursor")
  private String cursor;

  /** 每页默认10条，最多20条。 */
  @SerializedName("limit")
  private Integer limit;
}
