package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外交易退款申请，金额均为标价币种最小单位的整数。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalRefundRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 直连商户应用ID，默认取配置。 */
  @SerializedName("appid")
  private String appId;

  /** 机构应用ID，机构模式默认取配置。 */
  @SerializedName("sp_appid")
  private String spAppId;

  /** 机构模式必填，指定后采用机构模式。 */
  @SerializedName("sub_mchid")
  private String subMchId;

  /** 机构模式可选，子商户应用ID。 */
  @SerializedName("sub_appid")
  private String subAppId;

  /** 直连商户号，默认取配置。 */
  @SerializedName("mchid")
  private String mchId;

  /** 机构商户号，默认取配置。 */
  @SerializedName("sp_mchid")
  private String spMchId;

  /** 微信支付订单号，与商户订单号二选一。 */
  @SerializedName("transaction_id")
  private String transactionId;

  /** 商户订单号，与微信支付订单号二选一。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  /** 必填，重复申请同一笔退款须使用原单号。 */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  @SerializedName("reason")
  private String reason;

  /** 普通订单退款资金来源，不适用于分账订单。 */
  @SerializedName("source")
  private String source;

  /** 必填，订单与退款金额。 */
  @SerializedName("amount")
  private Amount amount;

  /** 可选的HTTPS退款通知地址，不带参数。 */
  @SerializedName("notify_url")
  private String notifyUrl;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填，不得超过订单总额。 */
    @SerializedName("refund")
    private Long refund;

    /** 原订单金额，必填。 */
    @SerializedName("total")
    private Long total;

    /** 原订单标价币种，必填。 */
    @SerializedName("currency")
    private String currency;

    /** 分账订单出资来源不可重复，金额之和应等于退款金额。 */
    @SerializedName("from")
    private List<GlobalRefundFunding> from;
  }
}
