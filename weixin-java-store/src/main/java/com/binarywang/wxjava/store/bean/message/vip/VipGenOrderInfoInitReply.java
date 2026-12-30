package com.binarywang.wxjava.store.bean.message.vip;

import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.XmlUtils;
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
 * 用户进入下单页获取初始会员权益同步响应（channels_ec_gen_order_info_init）.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/notify/wxa_callback/channels_ec_gen_order_info_init.html">用户进入下单页获取初始会员权益</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@JacksonXmlRootElement(localName = "xml")
public class VipGenOrderInfoInitReply implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 错误码（0 表示成功）
   */
  @JsonProperty("errcode")
  @JacksonXmlProperty(localName = "errcode")
  private Integer errcode;

  /**
   * 错误信息
   */
  @JsonProperty("errmsg")
  @JacksonXmlProperty(localName = "errmsg")
  private String errmsg;

  /**
   * 初始会员权益详情
   */
  @JsonProperty("info")
  @JacksonXmlProperty(localName = "info")
  private ReplyInfo info;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return JsonUtils.encode(this);
  }

  /**
   * 序列化为 XML 字符串.
   *
   * @return XML 字符串
   */
  public String toXml() {
    return XmlUtils.encode(this);
  }

  @Override
  public String toString() {
    return "VipGenOrderInfoInitReply(errcode=" + errcode + ", errmsg=" + errmsg + ")";
  }

  /**
   * 初始会员权益回复体
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ReplyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 会员优惠总金额（单位：分）
     */
    @JsonProperty("vip_discounted_price")
    @JacksonXmlProperty(localName = "vip_discounted_price")
    private Long vipDiscountedPrice;

    /**
     * 商品级会员优惠列表
     */
    @JsonProperty("product_infos")
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "product_infos")
    private List<ReplyProductInfo> productInfos;

    /**
     * 是否叠加使用优惠（0：叠加，1：不叠加、仅用小程序优惠）
     */
    @JsonProperty("unuse_shop_discount")
    @JacksonXmlProperty(localName = "unuse_shop_discount")
    private Integer unuseShopDiscount;
  }

  /**
   * 商品级会员优惠明细
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class ReplyProductInfo implements Serializable {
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
     * 该商品的会员优惠金额（单位：分）
     */
    @JsonProperty("vip_discounted_price")
    @JacksonXmlProperty(localName = "vip_discounted_price")
    private Long vipDiscountedPrice;
  }
}
