package com.binarywang.wxjava.store.bean.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 订单详细数据
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"payInfo", "deliveryInfo", "extInfo", "greetingCardInfo", "customInfo"})
@NoArgsConstructor
public class OrderDetailInfo implements Serializable {

  private static final long serialVersionUID = 3916307299998005676L;
  /** 商品列表 */
  @JsonProperty("product_infos")
  private List<OrderProductInfo> productInfos;

  /** 支付信息 */
  @JsonProperty("pay_info")
  private OrderPayInfo payInfo;

  /** 价格信息 */
  @JsonProperty("price_info")
  private OrderPriceInfo priceInfo;

  /** 配送信息 */
  @JsonProperty("delivery_info")
  private OrderDeliveryInfo deliveryInfo;

  /** 优惠券信息 */
  @JsonProperty("coupon_info")
  private OrderCouponInfo couponInfo;

  /** 额外信息 */
  @JsonProperty("ext_info")
  private OrderExtInfo extInfo;

  /** 分佣信息 */
  @JsonProperty("commission_infos")
  private List<OrderCommissionInfo> commissionInfos;

  /** 分享信息 */
  @JsonProperty("sharer_info")
  private OrderSharerInfo sharerInfo;

  /** 结算信息 */
  @JsonProperty("settle_info")
  private OrderSettleInfo settleInfo;

  /** 分享员信息 */
  @JsonProperty("sku_sharer_infos")
  private List<OrderSkuShareInfo> skuSharerInfos;

  /** 授权账号信息 */
  @JsonProperty("agent_info")
  private OrderAgentInfo agentInfo;

  /** 订单来源信息 */
  @JsonProperty("source_infos")
  private List<OrderSourceInfo> sourceInfos;

  /** 订单退款信息 */
  @JsonProperty("refund_info")
  private OrderSourceInfo refundInfo;

  /** 订单代写商品信息 */
  @JsonProperty("greeting_card_info")
  private OrderGreetingCardInfo greetingCardInfo;

  /** 商品定制信息 */
  @JsonProperty("custom_info")
  private OrderCustomInfo customInfo;

  /** 订单导购信息 */
  @JsonProperty("guide_info")
  private OrderGuideInfo guideInfo;

  /**
   * 订单导购信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class OrderGuideInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 企微导购信息列表 */
    @JsonProperty("wecom_guide_infos")
    private List<WecomGuideInfo> wecomGuideInfos;
  }

  /**
   * 企微导购信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class WecomGuideInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 企微导购机构id */
    @JsonProperty("agency_id")
    private String agencyId;

    /** 企微导购账号id */
    @JsonProperty("original_id")
    private String originalId;

    /** 企微员工id */
    @JsonProperty("staff_id")
    private String staffId;

    /** 分享时间戳 */
    @JsonProperty("share_time")
    private Long shareTime;
  }
}
