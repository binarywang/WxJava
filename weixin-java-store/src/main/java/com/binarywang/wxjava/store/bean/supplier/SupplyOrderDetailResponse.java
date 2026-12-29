package com.binarywang.wxjava.store.bean.supplier;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 查询供货单详情响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/supply/api_supplyorder_get.html">查询供货单详情</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class SupplyOrderDetailResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 供货单结构
   */
  @JsonProperty("supply_order")
  private SupplyOrder supplyOrder;

  /**
   * 供货单主体结构
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SupplyOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 供货单号
     */
    @JsonProperty("supply_order_id")
    private String supplyOrderId;

    /**
     * 创建时间（秒级时间戳）
     */
    @JsonProperty("create_time")
    private Long createTime;

    /**
     * 更新时间（秒级时间戳）
     */
    @JsonProperty("update_time")
    private Long updateTime;

    /**
     * 供货单状态（100-待发货，199-部分发货，200-已发货，300-已取消，400-已完成）
     */
    @JsonProperty("status")
    private Integer status;

    /**
     * 供货商 appid
     */
    @JsonProperty("supplier_appid")
    private String supplierAppid;

    /**
     * 供货商名称
     */
    @JsonProperty("supplier_name")
    private String supplierName;

    /**
     * 店铺 appid
     */
    @JsonProperty("shop_appid")
    private String shopAppid;

    /**
     * 店铺名称
     */
    @JsonProperty("shop_name")
    private String shopName;

    /**
     * 订单号
     */
    @JsonProperty("order_id")
    private String orderId;

    /**
     * 供货单详情
     */
    @JsonProperty("supply_order_detail")
    private SupplyOrderDetail supplyOrderDetail;
  }

  /**
   * 供货单详情
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SupplyOrderDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商品信息列表
     */
    @JsonProperty("product_infos")
    private List<ProductInfo> productInfos;

    /**
     * 价格信息列表
     */
    @JsonProperty("price_info")
    private List<PriceInfo> priceInfo;

    /**
     * 发货信息
     */
    @JsonProperty("delivery_info")
    private DeliveryInfo deliveryInfo;

    /**
     * 扩展信息
     */
    @JsonProperty("ext_info")
    private ExtInfo extInfo;

    /**
     * 需代写的商品贺卡信息
     */
    @JsonProperty("greeting_card_info")
    private GreetingCardInfo greetingCardInfo;

    /**
     * 商品定制信息
     */
    @JsonProperty("custom_info")
    private CustomInfo customInfo;

    /**
     * 运费（单位：分）
     */
    @JsonProperty("freight")
    private Long freight;

    /**
     * 售后信息
     */
    @JsonProperty("after_sale_orders")
    private List<AfterSaleOrder> afterSaleOrders;
  }

  /**
   * 商品信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private String productId;

    @JsonProperty("sku_id")
    private String skuId;

    @JsonProperty("thumb_img")
    private String thumbImg;

    @JsonProperty("sale_price")
    private Long salePrice;

    @JsonProperty("sku_cnt")
    private Integer skuCnt;

    @JsonProperty("title")
    private String title;

    @JsonProperty("on_aftersale_sku_cnt")
    private Integer onAftersaleSkuCnt;

    @JsonProperty("finish_aftersale_sku_cnt")
    private Integer finishAftersaleSkuCnt;

    @JsonProperty("sku_code")
    private String skuCode;

    @JsonProperty("market_price")
    private Long marketPrice;

    @JsonProperty("sku_attrs")
    private List<SkuAttr> skuAttrs;

    @JsonProperty("real_price")
    private Long realPrice;

    @JsonProperty("out_product_id")
    private String outProductId;

    @JsonProperty("out_sku_id")
    private String outSkuId;

    @JsonProperty("is_discounted")
    private Boolean isDiscounted;

    @JsonProperty("estimate_price")
    private Long estimatePrice;

    @JsonProperty("is_change_price")
    private Boolean isChangePrice;

    @JsonProperty("change_price")
    private Long changePrice;

    @JsonProperty("out_warehouse_id")
    private String outWarehouseId;

    @JsonProperty("sku_deliver_info")
    private SkuDeliverInfo skuDeliverInfo;

    @JsonProperty("use_deduction")
    private Boolean useDeduction;

    @JsonProperty("deduction_price")
    private Long deductionPrice;

    @JsonProperty("delivery_deadline")
    private Long deliveryDeadline;

    @JsonProperty("merchant_discounted_price")
    private Long merchantDiscountedPrice;

    @JsonProperty("platform_discounted_price")
    private Long platformDiscountedPrice;

    @JsonProperty("finder_discounted_price")
    private Long finderDiscountedPrice;

    @JsonProperty("is_free_gift")
    private Integer isFreeGift;

    @JsonProperty("vip_discounted_price")
    private Long vipDiscountedPrice;

    @JsonProperty("product_unique_id")
    private String productUniqueId;

    @JsonProperty("bulkbuy_discounted_price")
    private Long bulkbuyDiscountedPrice;

    @JsonProperty("national_subsidy_discounted_price")
    private Long nationalSubsidyDiscountedPrice;

    @JsonProperty("supply_order_product_info")
    private SupplyOrderProductInfo supplyOrderProductInfo;

    @JsonProperty("logistics_service")
    private LogisticsService logisticsService;
  }

  /**
   * SKU 属性项
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SkuAttr implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("attr_key")
    private String attrKey;

    @JsonProperty("attr_value")
    private String attrValue;
  }

  /**
   * 商品发货信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SkuDeliverInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("stock_type")
    private Integer stockType;

    @JsonProperty("predict_delivery_time")
    private Long predictDeliveryTime;

    @JsonProperty("full_payment_presale_delivery_type")
    private Integer fullPaymentPresaleDeliveryType;
  }

  /**
   * 供货单商品供货信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SupplyOrderProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("supply_order_id")
    private String supplyOrderId;

    @JsonProperty("delivery_status")
    private Integer deliveryStatus;

    @JsonProperty("aftersale_status")
    private Integer aftersaleStatus;

    @JsonProperty("cancel_time")
    private Long cancelTime;

    @JsonProperty("cancel_scene")
    private Integer cancelScene;

    @JsonProperty("preshipment_change_sku_state")
    private Integer preshipmentChangeSkuState;

    @JsonProperty("supply_price")
    private Long supplyPrice;
  }

  /**
   * 物流服务信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class LogisticsService implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 优质快递发货（0-未开通 1-顺丰 2-京东 3-顺丰/京东）
     */
    @JsonProperty("quality_express")
    private Integer qualityExpress;
  }

  /**
   * 价格信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PriceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 供货单总价（单位：分）
     */
    @JsonProperty("total_price")
    private Long totalPrice;
  }

  /**
   * 发货信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DeliveryInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("address_info")
    private AddressInfo addressInfo;

    @JsonProperty("delivery_product_info")
    private List<DeliveryProductInfo> deliveryProductInfo;

    @JsonProperty("ship_done_time")
    private Long shipDoneTime;

    @JsonProperty("deliver_method")
    private Integer deliverMethod;

    @JsonProperty("address_apply_time")
    private Long addressApplyTime;

    @JsonProperty("ewaybill_order_code")
    private String ewaybillOrderCode;

    @JsonProperty("quality_inspect_type")
    private Integer qualityInspectType;

    @JsonProperty("dropship_flag")
    private Integer dropshipFlag;
  }

  /**
   * 收货地址信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class AddressInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("postal_code")
    private String postalCode;

    @JsonProperty("province_name")
    private String provinceName;

    @JsonProperty("city_name")
    private String cityName;

    @JsonProperty("county_name")
    private String countyName;

    @JsonProperty("detail_info")
    private String detailInfo;

    @JsonProperty("national_code")
    private String nationalCode;

    @JsonProperty("tel_number")
    private String telNumber;

    @JsonProperty("house_number")
    private String houseNumber;

    @JsonProperty("virtual_order_tel_number")
    private String virtualOrderTelNumber;

    @JsonProperty("tel_number_ext_info")
    private TelNumberExtInfo telNumberExtInfo;

    @JsonProperty("use_tel_number")
    private Integer useTelNumber;

    @JsonProperty("hash_code")
    private String hashCode;
  }

  /**
   * 虚拟号码扩展信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TelNumberExtInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("real_tel_number")
    private String realTelNumber;

    @JsonProperty("virtual_tel_number")
    private String virtualTelNumber;

    @JsonProperty("get_virtual_tel_cnt")
    private Integer getVirtualTelCnt;

    @JsonProperty("virtual_tel_expire_time")
    private Long virtualTelExpireTime;

    @JsonProperty("has_delay_times")
    private Integer hasDelayTimes;
  }

  /**
   * 发货物流信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DeliveryProductInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("waybill_id")
    private String waybillId;

    @JsonProperty("delivery_id")
    private String deliveryId;

    @JsonProperty("product_infos")
    private List<DeliveryProductItem> productInfos;

    @JsonProperty("delivery_name")
    private String deliveryName;

    @JsonProperty("delivery_time")
    private Long deliveryTime;

    @JsonProperty("deliver_type")
    private Integer deliverType;

    @JsonProperty("delivery_address")
    private AddressInfo deliveryAddress;
  }

  /**
   * 包裹中商品信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DeliveryProductItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private Long productId;

    @JsonProperty("sku_id")
    private Long skuId;

    @JsonProperty("product_cnt")
    private Integer productCnt;
  }

  /**
   * 扩展信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ExtInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("customer_notes")
    private String customerNotes;

    @JsonProperty("merchant_notes")
    private String merchantNotes;

    @JsonProperty("present_notes")
    private String presentNotes;

    @JsonProperty("confirm_receipt_time")
    private Long confirmReceiptTime;

    @JsonProperty("finder_id")
    private String finderId;

    @JsonProperty("live_id")
    private String liveId;

    @JsonProperty("order_scene")
    private Integer orderScene;

    @JsonProperty("vip_order_session_id")
    private String vipOrderSessionId;

    @JsonProperty("commission_handling_progress")
    private Integer commissionHandlingProgress;
  }

  /**
   * 贺卡信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class GreetingCardInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("giver_name")
    private String giverName;

    @JsonProperty("receiver_name")
    private String receiverName;

    @JsonProperty("greeting_message")
    private String greetingMessage;
  }

  /**
   * 定制信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class CustomInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("custom_img_url")
    private String customImgUrl;

    @JsonProperty("custom_word")
    private String customWord;

    @JsonProperty("custom_type")
    private Integer customType;

    @JsonProperty("custom_preview_img_url")
    private String customPreviewImgUrl;
  }

  /**
   * 售后单信息
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class AfterSaleOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("aftersale_order_id")
    private String aftersaleOrderId;

    @JsonProperty("status")
    private Integer status;
  }
}
