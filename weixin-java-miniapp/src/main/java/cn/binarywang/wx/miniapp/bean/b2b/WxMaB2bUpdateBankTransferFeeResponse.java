package cn.binarywang.wx.miniapp.bean.b2b;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 银行转账技术服务费率响应。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bUpdateBankTransferFeeResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  @SerializedName("merchant_name")
  private String merchantName;

  @SerializedName("certified_charge_fee_numerator")
  private Integer certifiedChargeFeeNumerator;

  @SerializedName("uncertified_charge_fee_numerator")
  private Integer uncertifiedChargeFeeNumerator;

  /** 费率生效时间。 */
  @SerializedName("effect_time")
  private String effectTime;

  /** 费率到期时间。 */
  @SerializedName("expire_time")
  private String expireTime;
}
