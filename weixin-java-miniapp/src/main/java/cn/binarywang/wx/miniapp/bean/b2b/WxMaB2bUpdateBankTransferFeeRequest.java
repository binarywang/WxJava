package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 银行转账技术服务费率请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bUpdateBankTransferFeeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("sub_mchid")
  private String subMchid;

  /** 必填。 */
  @SerializedName("certified_charge_fee_numerator")
  private Integer certifiedChargeFeeNumerator;
}
