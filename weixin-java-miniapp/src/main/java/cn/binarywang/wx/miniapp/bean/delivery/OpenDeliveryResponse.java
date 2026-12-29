package cn.binarywang.wx.miniapp.bean.delivery;

import cn.binarywang.wx.miniapp.bean.delivery.base.WxMaDeliveryBaseResponse;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 微信小程序即时配送 申请开通即时配送响应参数.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_opendelivery.html">申请开通即时配送</a>
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class OpenDeliveryResponse extends WxMaDeliveryBaseResponse implements Serializable {
  private static final long serialVersionUID = 1L;
}
