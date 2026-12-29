package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 平台收付通二级商户注销提现 - 商户注销预校验应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4016420099">商户注销预校验</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class AccountCancelWithdrawValidateResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 注销检查的二级商户号
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 商户号状态（NORMAL / HAS_BEEN_CANCELLED）
   */
  @SerializedName("merchant_state")
  private String merchantState;

  /**
   * 注销资格检查结果（ALLOW_CANCEL_WITHDRAW / NOT_ALLOW_CANCEL_WITHDRAW）
   */
  @SerializedName("validate_result")
  private String validateResult;

  /**
   * 商户资金账户余额列表
   */
  @SerializedName("account_info")
  private List<AccountInfo> accountInfo;

  /**
   * 不可发起注销原因列表
   */
  @SerializedName("block_reasons")
  private List<BlockReason> blockReasons;

  /**
   * 商户资金账户余额.
   */
  @Data
  @NoArgsConstructor
  public static class AccountInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 二级商户号的出款子账户类型（BASIC_ACCOUNT / OPERATE_ACCOUNT / MARGIN_ACCOUNT / TRADE_FEE_ACCOUNT）
     */
    @SerializedName("out_account_type")
    private String outAccountType;

    /**
     * 账户金额（单位：分）
     */
    @SerializedName("amount")
    private Long amount;
  }

  /**
   * 不可发起注销原因.
   */
  @Data
  @NoArgsConstructor
  public static class BlockReason implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 原因类型（CONSUMER_COMPLAINT_UNPROCESSED / HAS_BLOCKING_CONTROL / FUNDS_PENDING_PROCESSING / OTHER_REASON）
     */
    @SerializedName("type")
    private String type;

    /**
     * 原因描述
     */
    @SerializedName("description")
    private String description;
  }
}
