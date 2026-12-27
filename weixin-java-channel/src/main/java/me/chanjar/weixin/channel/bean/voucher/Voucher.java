package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 用户的团购优惠，金额单位为分，时间均为秒级时间戳。 */
@Data
public class Voucher implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("code")
  private String code;

  /** 1待使用，2已使用，3已退券，4已过期，5已预约 */
  @JsonProperty("status")
  private Integer status;

  @JsonProperty("send_time")
  private Long sendTime;

  @JsonProperty("update_time")
  private Long updateTime;

  @JsonProperty("start_time")
  private Long startTime;

  @JsonProperty("end_time")
  private Long endTime;

  @JsonProperty("consume_time")
  private Long consumeTime;

  @JsonProperty("refund_time")
  private Long refundTime;

  @JsonProperty("product_id")
  private String productId;

  @JsonProperty("consume_store_name")
  private String consumeStoreName;

  @JsonProperty("voucher_type")
  private Integer voucherType;

  @JsonProperty("voucher_buy_amount")
  private Long voucherBuyAmount;

  @JsonProperty("voucher_actual_amount")
  private Long voucherActualAmount;

  @JsonProperty("telphone_no")
  private String telPhoneNo;

  @JsonProperty("openid")
  private String openId;

  @JsonProperty("code_type")
  private Integer codeType;

  @JsonProperty("order_id")
  private String orderId;

  @JsonProperty("sku_id")
  private String skuId;

  @JsonProperty("union_id")
  private String unionId;
}
