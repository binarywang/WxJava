package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 平台收付通二级商户注销提现 - 提交注销申请应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4013892756">提交注销申请</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class AccountCancelWithdrawApplyResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 微信支付注销提现申请单号
   */
  @SerializedName("applyment_id")
  private String applymentId;

  /**
   * 商户注销申请单号
   */
  @SerializedName("out_request_no")
  private String outRequestNo;
}
