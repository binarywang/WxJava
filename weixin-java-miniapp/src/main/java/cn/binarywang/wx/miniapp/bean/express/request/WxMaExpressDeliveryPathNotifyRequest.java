package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 推送已绑定运单轨迹的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressDeliveryPathNotifyRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 寄件人。 */
  private Party sender;
  /** 收件人。 */
  private Party receiver;
  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 需要推送的轨迹节点。 */
  private PathNode path;
  /** 运单创建的 Unix 秒级时间戳。 */
  @SerializedName("create_time")
  private Long createTime;
  /** 寄件人或收件人的地址。 */
  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class Party implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 姓名，收件人必填。 */
    private String name;
    /** 手机号码，收件人必填。 */
    private String phone;
    /** 省。 */
    private String province;
    /** 市。 */
    private String city;
    /** 区县。 */
    private String area;
    /** 街道。 */
    private String street;
    /** 详细地址。 */
    private String address;
    /** 地址 ID。 */
    private String id;
  }
  /** 运单的当前轨迹节点。 */
  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class PathNode implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 轨迹变化的 Unix 秒级时间戳。 */
    @SerializedName("action_time")
    private Long actionTime;
    /** 物流轨迹类型。 */
    @SerializedName("action_type")
    private Integer actionType;
    /** 轨迹说明。 */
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
}
