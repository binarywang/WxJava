package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 申请小程序订单退款。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayRefundRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("appid")
  private String appId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("out_refund_no")
  private String outRefundNo;

  /** 可选退款原因，最多80字符。 */
  @SerializedName("reason")
  private String reason;

  /** 待分账订单指定AVAILABLE时从可用余额退款。 */
  @SerializedName("funds_account")
  private String fundsAccount;

  @SerializedName("amount")
  private Amount amount;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 本次退款金额，单位分。 */
    @SerializedName("refund")
    private Integer refund;

    /** 原订单总金额，单位分。 */
    @SerializedName("total")
    private Integer total;

    /** 仅支持CNY。 */
    @SerializedName("currency")
    private String currency;
  }
}
