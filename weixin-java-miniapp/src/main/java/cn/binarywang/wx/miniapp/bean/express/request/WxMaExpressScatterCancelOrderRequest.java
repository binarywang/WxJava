package cn.binarywang.wx.miniapp.bean.express.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 运力公司取消散单的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressScatterCancelOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件推送的 Token。 */
  private String token;
  /** 取消原因。 */
  private String reason;
}
