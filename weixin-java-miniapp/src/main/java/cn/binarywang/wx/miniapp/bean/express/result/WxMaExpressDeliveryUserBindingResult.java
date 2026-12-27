package cn.binarywang.wx.miniapp.bean.express.result;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物流用户绑定状态。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaExpressDeliveryUserBindingResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 用户是否绑定，0 为未绑定，1 为已绑定。 */
  private Integer exist;
}
