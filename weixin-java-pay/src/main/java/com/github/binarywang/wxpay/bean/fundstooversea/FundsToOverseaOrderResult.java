package com.github.binarywang.wxpay.bean.fundstooversea;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 平台收付通跨境付款 - 申请资金出境及查询出境结果应答对象.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012476113">申请资金出境</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476127">查询出境结果</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class FundsToOverseaOrderResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户出境单号
   */
  @SerializedName("out_order_id")
  private String outOrderId;

  /**
   * 二级商户号
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 微信出境单号
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 出境结果（ACCEPT：已受理；SUCCESS：出境成功；FAIL：出境失败）
   */
  @SerializedName("result")
  private String result;

  /**
   * 出境失败原因
   */
  @SerializedName("fail_reason")
  private String failReason;

  /**
   * 请求出境人民币金额，单位：分
   */
  @SerializedName("amount")
  private Long amount;

  /**
   * 真实出境外币金额，单位：外币最小计价单位
   */
  @SerializedName("foreign_amount")
  private Long foreignAmount;

  /**
   * 外币币种
   */
  @SerializedName("foreign_currency")
  private String foreignCurrency;

  /**
   * 汇率（兑换比例乘以 10 的 8 次方）
   */
  @SerializedName("rate")
  private Long rate;

  /**
   * 购汇时间（RFC3339 格式）
   */
  @SerializedName("exchange_rate_time")
  private String exchangeRateTime;

  /**
   * 预计购汇时间（RFC3339 格式）
   */
  @SerializedName("estimate_exchange_rate_time")
  private String estimateExchangeRateTime;

  /**
   * 真实出境人民币金额，单位：分
   */
  @SerializedName("departure_amount")
  private Long departureAmount;

  /**
   * 手续费人民币金额，单位：分
   */
  @SerializedName("fee")
  private Long fee;

  /**
   * 手续费承担商户号
   */
  @SerializedName("charge_mchid")
  private String chargeMchid;

  /**
   * 手续费承担账户（BASIC / FEES）
   */
  @SerializedName("charge_account_type")
  private String chargeAccountType;
}
