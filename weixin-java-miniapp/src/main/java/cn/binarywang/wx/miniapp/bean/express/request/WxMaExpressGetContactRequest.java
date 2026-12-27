package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询面单联系人信息的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressGetContactRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件推送的 Token。 */
  private String token;
  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
}
