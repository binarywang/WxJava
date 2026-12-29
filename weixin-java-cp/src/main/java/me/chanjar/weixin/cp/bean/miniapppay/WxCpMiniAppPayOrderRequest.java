package me.chanjar.weixin.cp.bean.miniapppay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 小程序收款下单，金额单位为分。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMiniAppPayOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("appid")
  private String appId;

  @SerializedName("mchid")
  private String mchId;

  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("description")
  private String description;

  /** 小程序URL中的业绩统计场景标识。 */
  @SerializedName("scenekey")
  private String sceneKey;

  @SerializedName("amount")
  private Amount amount;

  @SerializedName("payer")
  private Payer payer;

  /** RFC3339订单失效时间。 */
  @SerializedName("time_expire")
  private String timeExpire;

  @SerializedName("attach")
  private String attach;

  @SerializedName("goods_tag")
  private String goodsTag;

  @SerializedName("detail")
  private Detail detail;

  @SerializedName("scene_info")
  private SceneInfo sceneInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("total")
    private Integer total;

    /** 仅支持CNY。 */
    @SerializedName("currency")
    private String currency;
  }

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
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("cost_price")
    private Integer costPrice;

    @SerializedName("invoice_id")
    private String invoiceId;

    @SerializedName("goods_detail")
    private List<Goods> goodsDetail;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("merchant_goods_id")
    private String merchantGoodsId;

    @SerializedName("wechatpay_goods_id")
    private String wechatpayGoodsId;

    @SerializedName("goods_name")
    private String goodsName;

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("unit_price")
    private Integer unitPrice;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class SceneInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("payer_client_ip")
    private String payerClientIp;

    @SerializedName("device_id")
    private String deviceId;

    @SerializedName("store_info")
    private StoreInfo storeInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class StoreInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("area_code")
    private String areaCode;

    @SerializedName("address")
    private String address;
  }
}
