package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外微信支付订单详情，金额均按所属币种的最小单位表示。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalTransactionResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 微信支付订单号。 */
  @SerializedName("id")
  private String id;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("appid")
  private String appId;

  @SerializedName("sp_mchid")
  private String spMchId;

  @SerializedName("sp_appid")
  private String spAppId;

  @SerializedName("sub_mchid")
  private String subMchId;

  @SerializedName("sub_appid")
  private String subAppId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("attach")
  private String attach;

  @SerializedName("trade_type")
  private String tradeType;

  @SerializedName("bank_type")
  private String bankType;

  @SerializedName("success_time")
  private String successTime;

  /** 交易状态，SUCCESS表示成功。 */
  @SerializedName("trade_state")
  private String tradeState;

  @SerializedName("trade_state_desc")
  private String tradeStateDesc;

  @SerializedName("payer")
  private Payer payer;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("promotion_detail")
  private List<Promotion> promotionDetail;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Payer implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("openid")
    private String openId;

    @SerializedName("sp_openid")
    private String spOpenId;

    @SerializedName("sub_openid")
    private String subOpenId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("total")
    private Long total;

    @SerializedName("currency")
    private String currency;

    @SerializedName("payer_total")
    private Long payerTotal;

    @SerializedName("payer_currency")
    private String payerCurrency;

    @SerializedName("exchange_rate")
    private ExchangeRate exchangeRate;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ExchangeRate implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("type")
    private String type;

    /** 实际汇率乘以一亿。 */
    @SerializedName("rate")
    private Long rate;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Promotion implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("promotion_id")
    private String promotionId;

    @SerializedName("name")
    private String name;

    @SerializedName("scope")
    private String scope;

    @SerializedName("type")
    private String type;

    @SerializedName("amount")
    private Long amount;

    @SerializedName("currency")
    private String currency;

    @SerializedName("activity_id")
    private String activityId;

    @SerializedName("wechatpay_contribute_amount")
    private Long wechatpayContributeAmount;

    @SerializedName("merchant_contribute_amount")
    private Long merchantContributeAmount;

    @SerializedName("other_contribute_amount")
    private Long otherContributeAmount;

    @SerializedName("goods_detail")
    private List<Goods> goodsDetail;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("goods_id")
    private String goodsId;

    @SerializedName("goods_remark")
    private String goodsRemark;

    @SerializedName("discount_amount")
    private Long discountAmount;

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("price")
    private Long price;
  }
}
