package me.chanjar.weixin.cp.bean.oa;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 为打卡人员补卡请求（/cgi-bin/checkin/punch_correction）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/95803">为打卡人员补卡</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString(exclude = "remark")
@EqualsAndHashCode
public class WxCpCheckinPunchCorrectionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 需要补卡的成员 userid（必填）.
   */
  @SerializedName("userid")
  private String userId;

  /**
   * 应打卡日期，为当天 0 点的 Unix 时间戳（必填）.
   */
  @SerializedName("schedule_date_time")
  private Long scheduleDateTime;

  /**
   * 应打卡时间点，相对打卡日期 0 点的偏移秒数（选填，自由/无规则打卡无需填写）.
   */
  @SerializedName("schedule_checkin_time")
  private Long scheduleCheckinTime;

  /**
   * 实际打卡时间，Unix 时间戳（必填）.
   */
  @SerializedName("checkin_time")
  private Long checkinTime;

  /**
   * 备注信息，不超过 512 字节（选填）.
   */
  @SerializedName("remark")
  private String remark;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
