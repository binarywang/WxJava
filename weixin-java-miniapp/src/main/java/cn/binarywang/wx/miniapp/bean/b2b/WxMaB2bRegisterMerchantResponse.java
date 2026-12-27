package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 商户号进件响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bRegisterMerchantResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 进件订单号。 */
  @SerializedName("order_no")
  private String orderNo;
}
