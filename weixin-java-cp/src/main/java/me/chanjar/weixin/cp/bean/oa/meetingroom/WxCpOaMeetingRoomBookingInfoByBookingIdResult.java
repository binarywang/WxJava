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

/**
 * 根据会议室预定ID查询预定详情返回结果类
 *
 * @author <a href="https://github.com/llw5181">小梁</a>
 * @version 1.0  Create by 2024/10/28
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "schedule")
public class WxCpOaMeetingRoomBookingInfoByBookingIdResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = -4993287594652231097L;

  public static WxCpOaMeetingRoomBookingInfoByBookingIdResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpOaMeetingRoomBookingInfoByBookingIdResult.class);
  }

  /**
   * 会议室ID
   */
  @SerializedName("meetingroom_id")
  private Integer meetingroomId;
  /**
   * 该会议室查询时间段内的预定情况
   */
  @SerializedName("schedule")
  private Schedule schedule;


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
     * 如果该预定是某个周期性预定的一部分，则返回对应周期性预定的 booking_id
     */
    @SerializedName("master_booking_id")
    private String masterBookingId;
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
     * 会议室的预定状态，0：已预定 、1：已取消、2：申请中、3：审批中
     */
    @SerializedName("status")
    private Integer status;
  }

}
