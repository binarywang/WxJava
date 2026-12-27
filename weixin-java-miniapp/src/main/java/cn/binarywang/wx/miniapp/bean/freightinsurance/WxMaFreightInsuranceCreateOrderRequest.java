package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 发货时投保请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceCreateOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("openid")
  private String openid;

  /** 必填，微信支付单号。 */
  @SerializedName("order_no")
  private String orderNo;

  /** 必填，秒级时间戳。 */
  @SerializedName("pay_time")
  private Long payTime;

  /** 必填，单位为分。 */
  @SerializedName("pay_amount")
  private Long payAmount;

  /** 必填。 */
  @SerializedName("delivery_no")
  private String deliveryNo;

  /** 必填。 */
  @SerializedName("delivery_place")
  private Address deliveryPlace;

  /** 必填。 */
  @SerializedName("receipt_place")
  private Address receiptPlace;

  /** 必填。 */
  @SerializedName("product_info")
  private ProductInfo productInfo;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Address implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填。 */
    @SerializedName("province")
    private String province;

    /** 必填。 */
    @SerializedName("city")
    private String city;

    /** 必填。 */
    @SerializedName("county")
    private String county;

    /** 必填。 */
    @SerializedName("address")
    private String address;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 必填，小程序订单详情路径。 */
    @SerializedName("order_path")
    private String orderPath;

    /** 必填。 */
    @SerializedName("goods_list")
    private List<Goods> goodsList;

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class Goods implements Serializable {
      private static final long serialVersionUID = 1L;

      /** 必填。 */
      @SerializedName("name")
      private String name;

      /** 必填。 */
      @SerializedName("url")
      private String url;
    }
  }
}
