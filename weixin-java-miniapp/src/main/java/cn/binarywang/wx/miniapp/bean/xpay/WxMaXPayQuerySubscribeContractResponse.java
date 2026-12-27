package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 查询虚拟支付订阅签约关系结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaXPayQuerySubscribeContractResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** SIGNED生效中、TERMINATED已解约、UNBINDUSER从未签约。 */
  @SerializedName("authorization_state")
  private String authorizationState;
}
