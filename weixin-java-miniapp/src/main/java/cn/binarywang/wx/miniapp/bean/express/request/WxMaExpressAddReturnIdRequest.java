package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 创建无忧退货 ID 的请求，支持填写投保时的微信支付单号。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaExpressAddReturnIdRequest extends WxMaExpressDeliveryReturnAddRequest {
  private static final long serialVersionUID = 1L;

  /** 已投保的微信支付单号。 */
  @SerializedName("wx_pay_id")
  private String wxPayId;
}
