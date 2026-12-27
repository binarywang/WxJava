package cn.binarywang.wx.miniapp.bean.express.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 运力公司发起退款的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressScatterRefundOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件推送的 Token。 */
  private String token;
  /** 退款金额，单位为分。 */
  private Long fee;
}
