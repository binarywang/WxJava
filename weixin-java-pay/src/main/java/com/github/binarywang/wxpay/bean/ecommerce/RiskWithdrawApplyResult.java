package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 平台收付通已注销商户可用余额提现 - 申请提现应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012488950">已注销商户可用余额提现</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class RiskWithdrawApplyResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 微信支付提现申请单号
   */
  @SerializedName("applyment_id")
  private String applymentId;

  /**
   * 商户提现申请单号
   */
  @SerializedName("out_request_no")
  private String outRequestNo;
}
