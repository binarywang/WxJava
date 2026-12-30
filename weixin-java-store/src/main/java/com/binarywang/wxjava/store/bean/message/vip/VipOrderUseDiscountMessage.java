package com.binarywang.wxjava.store.bean.message.vip;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 用户下单使用会员权益回调消息（channels_ec_order_use_vip_discount）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_order_use_vip_discount.html">用户下单使用会员权益</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class VipOrderUseDiscountMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 订单会员权益确认主体
   */
  @JsonProperty("order_info")
  @JacksonXmlProperty(localName = "order_info")
  private OrderDiscountInfo orderInfo;

  @Override
  public String toString() {
    return "VipOrderUseDiscountMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 订单会员权益详情
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class OrderDiscountInfo implements Serializable {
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
     * 用户某次下单行为的唯一 ID
     */
    @JsonProperty("unique_id")
    @JacksonXmlProperty(localName = "unique_id")
    private String uniqueId;

    /**
     * 价格核对信息
     */
    @JsonProperty("price_info")
    @JacksonXmlProperty(localName = "price_info")
    private DiscountPriceInfo priceInfo;
  }

  /**
   * 下单会员优惠价格信息
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class DiscountPriceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 会员优惠前商品价格（单位：分）
     */
    @JsonProperty("product_price_before_vip_discount")
    @JacksonXmlProperty(localName = "product_price_before_vip_discount")
    private Long productPriceBeforeVipDiscount;

    /**
     * 会员优惠总金额（单位：分）
     */
    @JsonProperty("vip_discounted_price")
    @JacksonXmlProperty(localName = "vip_discounted_price")
    private Long vipDiscountedPrice;

    /**
     * 会员优惠后商品价格（单位：分）
     */
    @JsonProperty("product_price_after_vip_discount")
    @JacksonXmlProperty(localName = "product_price_after_vip_discount")
    private Long productPriceAfterVipDiscount;
  }
}
