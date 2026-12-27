package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外付款码交易通用参数，交易类型固定为MICROPAY。 */
@Getter
@Setter
@Accessors(chain = true)
public abstract class GlobalMicropayBase implements Serializable {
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

  /** 商品描述，必填。 */
  @SerializedName("description")
  private String description;

  @SerializedName("attach")
  private String attach;

  /** 商户订单号，必填。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("goods_tag")
  private String goodsTag;

  /** 商户行业编码，必填。 */
  @SerializedName("merchant_category_code")
  private String merchantCategoryCode;

  /** 支付者授权码，必填。 */
  @SerializedName("payer")
  private Payer payer;

  /** 订单金额，必填。 */
  @SerializedName("amount")
  private Amount amount;

  @SerializedName("scene_info")
  private SceneInfo sceneInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Payer implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 付款码授权码，必填，不应记录到日志。 */
    @SerializedName("auth_code")
    private String authCode;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 订单金额，按币种最小单位，必填。 */
    @SerializedName("total")
    private Long total;

    /** 标价币种，必填。 */
    @SerializedName("currency")
    private String currency;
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

    @SerializedName("payer_client_ip")
    private String payerClientIp;

    @SerializedName("operator_id")
    private String operatorId;

    @SerializedName("store_info")
    private Store storeInfo;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Store implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("id")
    private String id;

    /** 传入门店信息时必填。 */
    @SerializedName("name")
    private String name;

    /** 传入门店信息时必填。 */
    @SerializedName("address")
    private String address;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("cost_price")
    private Long costPrice;

    @SerializedName("receipt_id")
    private String receiptId;

    /** 提供商品详情时必填。 */
    @SerializedName("goods_detail")
    private List<Goods> goodsDetail;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商品编码，必填。 */
    @SerializedName("goods_id")
    private String goodsId;

    @SerializedName("wxpay_goods_id")
    private String wxpayGoodsId;

    @SerializedName("goods_name")
    private String goodsName;

    /** 数量，必填。 */
    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("category")
    private String category;

    /** 单价，必填。 */
    @SerializedName("price")
    private Long price;
  }
}
