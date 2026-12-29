package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 调用 {@code wx.requestSubscribeSign} 或 {@code wx.requestAppleSubscribeSign} 所需的签约签名参数。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPaySubscribeSignData implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 签约参数 JSON 字符串，需与计算 paySig 和 signature 时使用的字符串完全一致。
   */
  @SerializedName("signData")
  private String signData;

  /**
   * 使用现网 AppKey 对 {@code uri&signData} 计算得到的支付签名。
   */
  @SerializedName("paySig")
  private String paySig;

  /**
   * 使用用户 {@code session_key} 对 {@code signData} 计算得到的用户态签名。
   */
  @SerializedName("signature")
  private String signature;

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
