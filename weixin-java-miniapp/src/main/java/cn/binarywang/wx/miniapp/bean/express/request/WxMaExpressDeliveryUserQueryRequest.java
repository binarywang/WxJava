package cn.binarywang.wx.miniapp.bean.express.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询已绑定物流用户的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressDeliveryUserQueryRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户手机号码。 */
  private String phone;
}
