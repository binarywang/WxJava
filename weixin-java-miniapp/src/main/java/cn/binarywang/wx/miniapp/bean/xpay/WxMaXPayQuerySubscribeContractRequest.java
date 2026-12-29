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

/** 查询虚拟支付订阅签约关系请求。 */
@Getter
@Setter
@Accessors(chain = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaXPayQuerySubscribeContractRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 查询模式：android（默认）/ apple，参见 {@link cn.binarywang.wx.miniapp.constant.WxMaConstants.XPaySubscribeMode}。 */
  @SerializedName("mode")
  private String mode;

  @SerializedName("openid")
  private String openId;

  @SerializedName("product_id")
  private String productId;

  /** 签约协议号，mode=android（或默认）时必传；mode=apple 时可省略。 */
  @SerializedName("out_contract_code")
  private String outContractCode;

  /**
   * 保留原有三参构造器以保持源码与二进制向后兼容。
   */
  public WxMaXPayQuerySubscribeContractRequest(String openId, String productId, String outContractCode) {
    this(null, openId, productId, outContractCode);
  }

  /**
   * @return 用于支付签名和发送的同一份 JSON 请求体
   */
  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
