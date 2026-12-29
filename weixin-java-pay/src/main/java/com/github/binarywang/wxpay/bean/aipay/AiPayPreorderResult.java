package com.github.binarywang.wxpay.bean.aipay;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * AI 支付（x402 预下单）- 预下单应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4035576740">AI支付预下单</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"paymentCode"})
public class AiPayPreorderResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 用于触发支付的一次性支付凭证（有效期对应请求传入的 expires_at，最长15分钟）
   */
  @SerializedName("payment_code")
  private String paymentCode;
}
