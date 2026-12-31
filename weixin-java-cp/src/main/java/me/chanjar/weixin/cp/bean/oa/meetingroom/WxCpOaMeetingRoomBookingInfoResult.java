package me.chanjar.weixin.cp.bean.oa.meetingroom;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 查询会议室的预定信息的返回结果类
 *
 * @author  <a href="https://github.com/llw5181">小梁</a>
 * @version 1.0  Create by 2024/10/28
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "bookingList")
public class WxCpOaMeetingRoomBookingInfoResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = -4993287594652231095L;

  public static WxCpOaMeetingRoomBookingInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpOaMeetingRoomBookingInfoResult.class);
  }

  /**
   * 会议室预订信息列表
   */
  @SerializedName("booking_list")
  private List<Booking> bookingList;

  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = "schedule")
  public static class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 会议室ID
     */
    @SerializedName("meetingroom_id")
    private Integer meetingroomId;
    /**
     * 该会议室查询时间段内的预定情况
     */
    @SerializedName("schedule")
    private List<Schedule> schedule;

  }

  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = "booker")
  public static class Schedule implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 会议室的预定id
     */
    @SerializedName("booking_id")
    private String bookingId;
    /**
     * 会议关联日程的id，若会议室已取消预定（未保留日历），则schedule_id将无法再获取到日程详情
     */
    @SerializedName("schedule_id")
    private String scheduleId;
    /**
     * 开始时间的时间戳
     */
    @SerializedName("start_time")
    private Integer startTime;
    /**
     * 结束时间的时间戳
     */
    @SerializedName("end_time")
    private Integer endTime;
    /**
     * 预定人的userid
     */
    @SerializedName("booker")
    private String booker;
    /**
     * 会议室的预定状态，0：已预定 、2：申请中、3：审批中
     */
    @SerializedName("status")
    private Integer status;
  }

}
