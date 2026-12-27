package com.binarywang.wxjava.store.bean.present;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 礼物订单详情。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PresentOrderResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  private PresentOrder present;

  /** 礼物订单及子单。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class PresentOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("present_order_id")
    private String presentOrderId;
    /** 创建时间，秒级时间戳。 */
    @JsonProperty("create_time")
    private Long createTime;
    @JsonProperty("present_detail")
    private Detail presentDetail;
    @JsonProperty("sub_order_list")
    private List<SubOrder> subOrderList;
    /** true 表示无需付款。 */
    @JsonProperty("is_b2c_free_present")
    private Boolean b2cFreePresent;
    @JsonProperty("activity_id")
    private String activityId;
  }

  /** 礼物详情。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Detail implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("price_info")
    private PriceInfo priceInfo;
    @JsonProperty("pay_info")
    private PayInfo payInfo;
    @JsonProperty("wishmessage")
    private String wishMessage;
  }

  /** 礼物订单价格。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class PriceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_price")
    private Long orderPrice;
  }

  /** 礼物支付信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class PayInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 支付时间，秒级时间戳。 */
    @JsonProperty("pay_time")
    private Long payTime;
  }

  /** 礼物子单。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class SubOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_id")
    private String orderId;
    @JsonProperty("openid")
    private String openId;
    /** 12 待收下，20 待发货，21 部分发货，30 待收货，100 完成，180 已过期，200 已取消。 */
    private Integer status;
  }
}
