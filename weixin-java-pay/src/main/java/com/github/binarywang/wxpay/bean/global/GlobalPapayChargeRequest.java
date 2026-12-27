package com.github.binarywang.wxpay.bean.global;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 境外委托代扣扣款请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class GlobalPapayChargeRequest implements Serializable {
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

  /** 必填，商品描述。 */
  @SerializedName("description")
  private String description;

  @SerializedName("attach")
  private String attach;

  /** 通知地址，默认取配置，使用不含参数的HTTPS地址。 */
  @SerializedName("notify_url")
  private String notifyUrl;

  /** 必填，商户订单号。 */
  @SerializedName("out_trade_no")
  private String outTradeNo;

  @SerializedName("goods_tag")
  private String goodsTag;

  /** 必填，商户行业编码。 */
  @SerializedName("merchant_category_code")
  private String merchantCategoryCode;

  /** 必填，微信支付代扣协议ID。 */
  @SerializedName("contract_id")
  private String contractId;

  /** 必填，订单金额。 */
  @SerializedName("amount")
  private Amount amount;

  @SerializedName("scene_info")
  private SceneInfo sceneInfo;

  @SerializedName("detail")
  private Detail detail;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Amount implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填，标价币种最小货币单位的整数。 */
    @SerializedName("total")
    private Long total;

    /** 必填，ISO4217三位币种代码。 */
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
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 传入商品信息时必填。 */
    @SerializedName("goods_detail")
    private List<Goods> goodsDetail;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Goods implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("goods_name")
    private String goodsName;

    /** 商品数量，必填。 */
    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("category")
    private String category;
  }
}
