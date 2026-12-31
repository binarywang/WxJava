package com.binarywang.wxjava.store.bean.after;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;

/**
 * 保障单详情响应。
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GuaranteeOrderInfoResponse extends WxStoreBaseResponse {

  private static final long serialVersionUID = 7354122991247317485L;

  /** 保障单详情。 */
  @JsonProperty("guarantee_order")
  private GuaranteeOrder guaranteeOrder;

  /**
   * 保障单详情。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"orderId", "openid", "unionid"})
  @NoArgsConstructor
  public static class GuaranteeOrder implements Serializable {

    private static final long serialVersionUID = -2398976447575813507L;

    /** 保障单号。 */
    @JsonProperty("guarantee_order_id")
    private String guaranteeOrderId;

    /** 保障单类型。1：假一赔三；2：坏损包退。 */
    @JsonProperty("type")
    private Integer type;

    /** 订单号。 */
    @JsonProperty("order_id")
    private String orderId;

    /** 保障单创建时间戳。 */
    @JsonProperty("create_time")
    private Long createTime;

    /** 保障单更新时间戳。 */
    @JsonProperty("update_time")
    private Long updateTime;

    /** 申请原因。 */
    @JsonProperty("apply_reason")
    private String applyReason;

    /** 保障单过期时间。 */
    @JsonProperty("expire_time")
    private Long expireTime;

    /** 买家身份标识。 */
    @JsonProperty("openid")
    private String openid;

    /** 买家在开放平台的唯一标识符。 */
    @JsonProperty("unionid")
    private String unionid;

    /** 退款金额（分）。 */
    @JsonProperty("pay_amount")
    private Long payAmount;

    /** 商家拒绝原因。 */
    @JsonProperty("merchant_refuse_reason")
    private String merchantRefuseReason;

    /** 保障单完成时间。 */
    @JsonProperty("complete_time")
    private Long completeTime;

    /** 申请原因类型。 */
    @JsonProperty("apply_reason_type")
    private Integer applyReasonType;

    /** 发起保障的订单类型；0-普通订单，10-礼物订单。 */
    @JsonProperty("order_type")
    private Integer orderType;

    /** 小程序会员已优惠金额，单位分。 */
    @JsonProperty("wxa_vip_discounted_price")
    private Long wxaVipDiscountedPrice;

    /** 保障单状态。 */
    @JsonProperty("status")
    private String status;

    /** 商品信息。 */
    @JsonProperty("product_info")
    private ProductInfo productInfo;
  }

  /**
   * 详情商品信息。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @NoArgsConstructor
  public static class ProductInfo implements Serializable {

    private static final long serialVersionUID = -2455740986246085934L;

    /** 商品 SPU ID。 */
    @JsonProperty("product_id")
    private String productId;
  }
}
