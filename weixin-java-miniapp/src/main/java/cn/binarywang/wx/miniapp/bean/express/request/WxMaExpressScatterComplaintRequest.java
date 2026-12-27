package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/** 运力公司上报用户投诉处理结果，四项均为必填。 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressScatterComplaintRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件中的 Token，区别于接口调用凭证。 */
  private String token;
  /** 运单 ID。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 处理结果。 */
  private String result;
  /** 处理结果说明。 */
  private String desc;
}
