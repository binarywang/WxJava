package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商家解除虚拟支付订阅请求。 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayCancelSubscribeContractRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("openid")
  private String openId;

  /** 解约原因。 */
  @SerializedName("termination_reason")
  private String terminationReason;

  @SerializedName("product_id")
  private String productId;

  @SerializedName("out_contract_code")
  private String outContractCode;

  /**
   * @return 用于支付签名和发送的同一份 JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
