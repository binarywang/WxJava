package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 运力公司更新散单状态的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressScatterUpdateStatusRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件推送的 Token。 */
  private String token;
  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 轨迹变化 Unix 秒级时间戳。 */
  @SerializedName("action_time")
  private Long actionTime;
  /** 物流轨迹类型。 */
  @SerializedName("action_type")
  private Integer actionType;
  /** 轨迹说明，使用 UTF-8。 */
  @SerializedName("action_msg")
  private String actionMsg;
  /** 取件员姓名。 */
  @SerializedName("pickup_courier_name")
  private String pickupCourierName;
  /** 取件员电话。 */
  @SerializedName("pickup_courier_phone")
  private String pickupCourierPhone;
  /** 派件员姓名。 */
  @SerializedName("delivery_courier_name")
  private String deliveryCourierName;
  /** 派件员电话。 */
  @SerializedName("delivery_courier_phone")
  private String deliveryCourierPhone;
}
