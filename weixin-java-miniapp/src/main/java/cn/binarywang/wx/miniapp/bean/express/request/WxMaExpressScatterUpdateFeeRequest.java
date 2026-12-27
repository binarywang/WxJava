package cn.binarywang.wx.miniapp.bean.express.request;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 运力公司更新运费的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressScatterUpdateFeeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商户下单事件推送的 Token。 */
  private String token;
  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 支付方式。0 为无需支付，1 为在线支付，2 为支付分。 */
  @SerializedName("need_pay")
  private Integer needPay;
  /** 实际应付金额，单位为分。 */
  private Long fee;
  /** 原价，单位为分。 */
  @SerializedName("original_fee")
  private Long originalFee;
  /** 运费，单位为分。 */
  @SerializedName("base_fee")
  private Long baseFee;
  /** 保价费，单位为分。 */
  @SerializedName("insured_fee")
  private Long insuredFee;
  /** 其他费用，单位为分。 */
  @SerializedName("other_fee")
  private Long otherFee;
  /** 其他费用备注，按官方字段定义为数字。 */
  private Integer remark;
  /** 微信支付商品详情中的商品名称。 */
  @SerializedName("pay_goods_name")
  private String payGoodsName;
}
