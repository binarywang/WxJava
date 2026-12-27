package com.github.binarywang.wxpay.bean.global;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import java.lang.reflect.Type;
import java.util.Collections;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外委托代扣交易结果，金额均以相应币种的最小单位表示。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapayTransaction implements Serializable {
  private static final long serialVersionUID = 1L;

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

  @SerializedName("transaction_id")
  private String transactionId;

  @SerializedName("attach")
  private String attach;

  @SerializedName("trade_type")
  private String tradeType;

  @SerializedName("bank_type")
  private String bankType;

  @SerializedName("success_time")
  private String successTime;

  /** 以SUCCESS判断支付成功。 */
  @SerializedName("trade_state")
  private String tradeState;

  @SerializedName("trade_state_desc")
  private String tradeStateDesc;

  @SerializedName("merchant_category_code")
  private String merchantCategoryCode;

  @SerializedName("contract_id")
  private String contractId;

  @SerializedName("payer")
  private Payer payer;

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

    @SerializedName("payer_total")
    private Long payerTotal;

    @SerializedName("currency")
    private String currency;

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
  public static class SceneInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("device_id")
    private String deviceId;

    @SerializedName("device_ip")
    private String deviceIp;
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

    @SerializedName(value = "wxpay_contribute_amount", alternate = "wechatpay_contribute_amount")
    private Long wxpayContributeAmount;

    @SerializedName("merchant_contribute_amount")
    private Long merchantContributeAmount;

    @SerializedName("other_contribute_amount")
    private Long otherContributeAmount;

    @JsonAdapter(GoodsListAdapter.class)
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

  // 参数表为数组，扣款成功示例中只有一项时也可能直接返回对象。
  private static class GoodsListAdapter implements JsonDeserializer<List<Goods>> {
    @Override
    public List<Goods> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
      if (json.isJsonObject()) {
        return Collections.singletonList(context.deserialize(json, Goods.class));
      }
      return context.deserialize(json, type);
    }
  }
}
