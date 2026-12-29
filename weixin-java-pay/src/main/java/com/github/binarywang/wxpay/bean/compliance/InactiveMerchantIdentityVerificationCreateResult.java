package com.github.binarywang.wxpay.bean.compliance;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 发起不活跃商户身份核实应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012471357">发起不活跃商户身份核实</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class InactiveMerchantIdentityVerificationCreateResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 核实单号（必填）
   */
  @SerializedName("verification_id")
  private String verificationId;
}
