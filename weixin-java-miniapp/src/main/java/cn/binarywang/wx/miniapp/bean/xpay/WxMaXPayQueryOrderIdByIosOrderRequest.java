package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 通过 Apple 支付凭证号查询虚拟支付订单的请求参数。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayQueryOrderIdByIosOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，用户侧 Apple 支付凭证号。 */
  @SerializedName("ios_order_id")
  private String iosOrderId;

  /**
   * 序列化为用于签名和发送的 JSON 请求体。
   *
   * @return JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
