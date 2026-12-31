package com.binarywang.wxjava.store.bean.fund;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 流水关联信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @see <a href="https://developers.weixin.qq.com/doc/store/shop/API/funds/funds/api_getfundsflowdetail.html">获取资金流水详情</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"orderId", "afterSaleId", "withdrawId", "insuranceId", "transactionId", "groupPresentSubOrderIdList"})
@NoArgsConstructor
public class FlowRelatedInfo implements Serializable {

  private static final long serialVersionUID = 3757839018198212504L;
  /** 关联类型, 1 订单， 2售后，3 提现，4 运费险， 5 服务保障， 6 送礼物, 7 群送礼关联订单号列表, 8 同城配送门店 id，12 平台补贴 */
  @JsonProperty("related_type")
  private Integer relatedType;

  /** 关联订单号 */
  @JsonProperty("order_id")
  private String orderId;

  /** 关联售后单号 */
  @JsonProperty("aftersale_id")
  private String afterSaleId;

  /** 关联提现单号 */
  @JsonProperty("withdraw_id")
  private String withdrawId;

  /** 记账时间 */
  @JsonProperty("bookkeeping_time")
  private String bookkeepingTime;

  /** 关联运费险单号 */
  @JsonProperty("insurance_id")
  private String insuranceId;

  /** 关联支付单号 */
  @JsonProperty("transaction_id")
  private String transactionId;

  /** 关联保障单号 */
  @JsonProperty("guarantee_id")
  private Long guaranteeId;

  /** 关联礼物单号 */
  @JsonProperty("present_id")
  private Long presentId;

  /** 群送礼关联订单号列表（逗号分隔） */
  @JsonProperty("group_present_sub_order_id_list")
  private String groupPresentSubOrderIdList;

  /** 同城配送门店 id */
  @JsonProperty("intra_city_shop_id")
  private Long intraCityShopId;
}
