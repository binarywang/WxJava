package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** Rooms 会议室资源。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingRoomInventory extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 普通设备数。 */
  @SerializedName("normal_count")
  private Long normalCount;

  /** 专款设备数。 */
  @SerializedName("special_count")
  private Long specialCount;

  /** 使用中的普通设备数。 */
  @SerializedName("normal_used_count")
  private Long normalUsedCount;

  /** 使用中的专款设备数。 */
  @SerializedName("special_used_count")
  private Long specialUsedCount;

  /** 已过期的普通设备数。 */
  @SerializedName("normal_expired_count")
  private Long normalExpiredCount;

  /** 已过期的专款设备数。 */
  @SerializedName("special_expired_count")
  private Long specialExpiredCount;
}
