package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 更新运单轨迹的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressUpdatePathRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件推送的 Token。 */
  private String token;
  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 轨迹变化的 Unix 秒级时间戳。 */
  @SerializedName("action_time")
  private Long actionTime;
  /** 轨迹类型。 */
  @SerializedName("action_type")
  private Integer actionType;
  /** 轨迹说明，包含手机号时按微信要求填写 11 位原始号码。 */
  @SerializedName("action_msg")
  private String actionMsg;
}
