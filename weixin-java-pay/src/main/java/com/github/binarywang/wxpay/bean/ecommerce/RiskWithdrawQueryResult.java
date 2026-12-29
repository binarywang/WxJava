package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 平台收付通已注销商户可用余额提现 - 查询提现申请单状态应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012476164">商户提现申请单号查询提现状态</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class RiskWithdrawQueryResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 提现申请单信息
   */
  @SerializedName("withdrawl_apply")
  private WithdrawlApplyData withdrawlApply;

  /**
   * 提现申请单详情.
   */
  @Data
  @NoArgsConstructor
  public static class WithdrawlApplyData implements Serializable {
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

    /**
     * 申请单状态（SUBMITTED / PASSED / PAY_SUCCEED / REJECTED / PAY_FAILED / BANK_REFUNDED）
     */
    @SerializedName("state")
    private String state;

    /**
     * 失败原因
     */
    @SerializedName("fail_reason")
    private String failReason;

    /**
     * 最后更新时间（RFC 3339）
     */
    @SerializedName("modify_time")
    private String modifyTime;
  }
}
