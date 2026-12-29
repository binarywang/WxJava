package com.github.binarywang.wxpay.bean.fundstooversea;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 平台收付通跨境付款 - 查询订单剩余可出境余额应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012476109">查询订单剩余可出境余额</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class AvailableAbroadAmountResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 微信支付订单号
   */
  @SerializedName("transaction_id")
  private String transactionId;

  /**
   * 订单剩余可出境金额，单位：分
   */
  @SerializedName("available_abroad_amount")
  private Long availableAbroadAmount;
}
