package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 小程序支付交易详情，金额单位为分。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayOrder extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("appid")
  private String appId;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("trade_type")
  private String tradeType;

  @SerializedName("trade_state")
  private String tradeState;

  @SerializedName("trade_state_desc")
  private String tradeStateDesc;

  @SerializedName("payer")
  private Payer payer;

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("bank_type")
  private String bankType;

  @SerializedName("attach")
  private String attach;

  /** RFC3339支付完成时间。 */
  @SerializedName("success_time")
  private String successTime;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("scene_info")
  private SceneInfo sceneInfo;

  @SerializedName("promotion_detail")
  private List<Promotion> promotionDetail;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Payer implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("openid")
    private String openId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("total")
    private Integer total;

    @SerializedName("payer_total")
    private Integer payerTotal;

    @SerializedName("currency")
    private String currency;

    @SerializedName("payer_currency")
    private String payerCurrency;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SceneInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName(value = "device_id", alternate = "total")
    private String deviceId;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Promotion implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("coupon_id")
    private String couponId;

    @SerializedName("name")
    private String name;

    @SerializedName("scope")
    private String scope;

    @SerializedName("type")
    private String type;

    @SerializedName("amount")
    private Integer amount;

    @SerializedName("stock_id")
    private String stockId;

    @SerializedName("wechatpay_contribute")
    private Integer wechatpayContribute;

    @SerializedName("merchant_contribute")
    private Integer merchantContribute;

    @SerializedName("other_contribute")
    private Integer otherContribute;

    @SerializedName("currency")
    private String currency;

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

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("unit_price")
    private Integer unitPrice;

    @SerializedName("discount_amount")
    private Integer discountAmount;

    @SerializedName("goods_remark")
    private String goodsRemark;
  }
}
