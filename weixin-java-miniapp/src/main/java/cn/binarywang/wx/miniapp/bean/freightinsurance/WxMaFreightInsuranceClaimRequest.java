package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 无忧退理赔请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceClaimRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("openid")
  private String openid;

  /** 必填，微信支付单号。 */
  @SerializedName("order_no")
  private String orderNo;

  /** 必填，退货运单号。 */
  @SerializedName("refund_delivery_no")
  private String refundDeliveryNo;

  /** 必填。 */
  @SerializedName("refund_company")
  private String refundCompany;
}
