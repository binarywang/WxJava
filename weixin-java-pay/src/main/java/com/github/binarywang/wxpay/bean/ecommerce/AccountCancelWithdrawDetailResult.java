package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 平台收付通二级商户注销提现 - 注销提现申请单详情应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4013892759">商户申请单号查询申请状态</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"confirmCancel"})
public class AccountCancelWithdrawDetailResult implements Serializable {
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

  /**
   * 注销提现申请单状态（ACCEPTED / REVIEWING / REJECTED / WAITING_MERCHANT_CONFIRM / REVOKED / SYSTEM_PROCESSING / CANCELED / FUND_PROCESSING / FINISH）
   */
  @SerializedName("cancel_state")
  private String cancelState;

  /**
   * 注销提现申请单状态描述
   */
  @SerializedName("cancel_state_description")
  private String cancelStateDescription;

  /**
   * 是否提取资金（NOT_APPLY_WITHDRAW / APPLY_WITHDRAW）
   */
  @SerializedName("withdraw")
  private String withdraw;

  /**
   * 提现状态（WITHDRAW_PROCESSING / WITHDRAW_EXCEPTION / WITHDRAW_SUCCEED）
   */
  @SerializedName("withdraw_state")
  private String withdrawState;

  /**
   * 提现状态描述
   */
  @SerializedName("withdraw_state_description")
  private String withdrawStateDescription;

  /**
   * 账户提现结果列表
   */
  @SerializedName("account_withdraw_result")
  private List<AccountWithdrawResult> accountWithdrawResult;

  /**
   * 最后更新时间（RFC 3339）
   */
  @SerializedName("modify_time")
  private String modifyTime;

  /**
   * 申请注销的二级商户号
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 账户余额信息列表
   */
  @SerializedName("account_info")
  private List<AccountCancelWithdrawValidateResult.AccountInfo> accountInfo;

  /**
   * 用于引导商户超级管理员确认注销的信息
   */
  @SerializedName("confirm_cancel")
  private ConfirmCancel confirmCancel;

  /**
   * 账户提现结果.
   */
  @Data
  @NoArgsConstructor
  public static class AccountWithdrawResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 出款子账户类型（BASIC_ACCOUNT / OPERATE_ACCOUNT / MARGIN_ACCOUNT / TRADE_FEE_ACCOUNT）
     */
    @SerializedName("out_account_type")
    private String outAccountType;

    /**
     * 付款状态（PAY_PROCESSING / PAY_SUCCEED / PAY_FAIL / BANK_REFUNDED）
     */
    @SerializedName("pay_state")
    private String payState;

    /**
     * 付款状态描述
     */
    @SerializedName("state_description")
    private String stateDescription;
  }

  /**
   * 确认商户注销引导信息.
   */
  @Data
  @NoArgsConstructor
  @ToString(exclude = {"confirmCancelUrl"})
  public static class ConfirmCancel implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 确认商户注销的页面 URL（含授权参数，避免明文输出）
     */
    @SerializedName("confirm_cancel_url")
    private String confirmCancelUrl;
  }
}
