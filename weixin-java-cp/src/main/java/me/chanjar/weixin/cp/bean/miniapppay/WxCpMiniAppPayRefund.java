package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 小程序退款受理信息，金额单位为分。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayRefund extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("promotion_detail")
  private List<Promotion> promotionDetail;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("refund")
    private Integer refund;

    @SerializedName("payer_refund")
    private Integer payerRefund;

    @SerializedName("discount_refund")
    private Integer discountRefund;

    @SerializedName("currency")
    private String currency;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Promotion implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("promotion_id")
    private String promotionId;

    @SerializedName("scope")
    private String scope;

    @SerializedName("type")
    private String type;

    @SerializedName("amount")
    private Integer amount;

    @SerializedName("refund_amount")
    private Integer refundAmount;
  }
}
