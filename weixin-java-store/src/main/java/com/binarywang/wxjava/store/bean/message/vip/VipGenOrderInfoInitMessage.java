package com.binarywang.wxjava.store.bean.message.vip;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 用户进入下单页获取初始会员权益回调消息（channels_ec_gen_order_info_init）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_gen_order_info_init.html">用户进入下单页获取初始会员权益</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class VipGenOrderInfoInitMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 订单信息主体结构体
   */
  @JsonProperty("gen_order_info")
  @JacksonXmlProperty(localName = "gen_order_info")
  private GenOrderInfo genOrderInfo;

  @Override
  public String toString() {
    return "VipGenOrderInfoInitMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 下单页初始订单信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class GenOrderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺 AppID
     */
    @JsonProperty("shop_appid")
    @JacksonXmlProperty(localName = "shop_appid")
    private String shopAppid;

    /**
     * 下单页面的会话 ID
     */
    @JsonProperty("order_session_id")
    @JacksonXmlProperty(localName = "order_session_id")
    private String orderSessionId;

    /**
     * 场景（1：自购，2：群送礼，3：单聊送礼）
     */
    @JsonProperty("scene")
    @JacksonXmlProperty(localName = "scene")
    private Integer scene;

    /**
     * 商品信息列表
     */
    @JsonProperty("product_infos")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "product_infos")
    private List<InitProductInfo> productInfos;

    /**
     * 价格信息
     */
    @JsonProperty("price_info")
    @JacksonXmlProperty(localName = "price_info")
    private InitPriceInfo priceInfo;
  }

  /**
   * 初始订单商品信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class InitProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品 SPU ID
     */
    @JsonProperty("product_id")
    @JacksonXmlProperty(localName = "product_id")
    private String productId;

    /**
     * 商品 SKU ID
     */
    @JsonProperty("sku_id")
    @JacksonXmlProperty(localName = "sku_id")
    private String skuId;

    /**
     * SKU 数量
     */
    @JsonProperty("sku_cnt")
    @JacksonXmlProperty(localName = "sku_cnt")
    private Long skuCnt;

    /**
     * 售卖单价（单位：分）
     */
    @JsonProperty("sale_price")
    @JacksonXmlProperty(localName = "sale_price")
    private Long salePrice;

    /**
     * 商家优惠金额（单位：分）
     */
    @JsonProperty("shop_discounted_price")
    @JacksonXmlProperty(localName = "shop_discounted_price")
    private Long shopDiscountedPrice;

    /**
     * 商品优惠券信息列表
     */
    @JsonProperty("order_product_coupon_info_list")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "order_product_coupon_info_list")
    private List<ProductCouponInfo> orderProductCouponInfoList;
  }

  /**
   * 商品优惠券信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ProductCouponInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户优惠券 ID
     */
    @JsonProperty("user_coupon_id")
    @JacksonXmlProperty(localName = "user_coupon_id")
    private String userCouponId;

    /**
     * 优惠券类型（1：商家优惠）
     */
    @JsonProperty("coupon_type")
    @JacksonXmlProperty(localName = "coupon_type")
    private Integer couponType;

    /**
     * 优惠金额（单位：分）
     */
    @JsonProperty("discounted_price")
    @JacksonXmlProperty(localName = "discounted_price")
    private Long discountedPrice;
  }

  /**
   * 初始价格信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class InitPriceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 会员优惠前商品价格（单位：分）
     */
    @JsonProperty("product_price_before_vip_discount")
    @JacksonXmlProperty(localName = "product_price_before_vip_discount")
    private Long productPriceBeforeVipDiscount;

    /**
     * 商品总价（单位：分）
     */
    @JsonProperty("product_price")
    @JacksonXmlProperty(localName = "product_price")
    private Long productPrice;

    /**
     * 商家优惠金额（单位：分）
     */
    @JsonProperty("shop_discounted_price")
    @JacksonXmlProperty(localName = "shop_discounted_price")
    private Long shopDiscountedPrice;
  }
}
