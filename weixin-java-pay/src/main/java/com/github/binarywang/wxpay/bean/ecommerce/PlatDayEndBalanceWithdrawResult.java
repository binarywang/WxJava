package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 平台收付通 - 二级商户按日终余额预约提现及状态查询应答结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4013328143">二级商户按日终余额预约提现</a>、
 * <a href="https://pay.weixin.qq.com/doc/v3/partner/4013328163">查询二级商户按日终余额预约提现状态</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class PlatDayEndBalanceWithdrawResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 收付通平台商户号
   */
  @SerializedName("sp_mchid")
  private String spMchid;

  /**
   * 二级商户号
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 单据状态
   * <p>
   * CREATED：已创建；PROCESSING：处理中；FINISHED：已完成；ABNORMAL：提现异常。
   * </p>
   */
  @SerializedName("status")
  private String status;

  /**
   * 微信支付提现单号
   */
  @SerializedName("withdraw_id")
  private String withdrawId;

  /**
   * 商户提现单号
   */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /**
   * 提现金额，单位：分
   */
  @SerializedName("total_amount")
  private Long totalAmount;

  /**
   * 提现成功金额，单位：分
   */
  @SerializedName("success_amount")
  private Long successAmount;

  /**
   * 提现失败金额，单位：分
   */
  @SerializedName("fail_amount")
  private Long failAmount;

  /**
   * 提现退票金额，单位：分
   */
  @SerializedName("refund_amount")
  private Long refundAmount;

  /**
   * 提交预约时间（RFC3339 格式）
   */
  @SerializedName("create_time")
  private String createTime;

  /**
   * 状态更新时间（RFC3339 格式）
   */
  @SerializedName("update_time")
  private String updateTime;

  /**
   * 失败原因
   */
  @SerializedName("reason")
  private String reason;

  /**
   * 提现备注
   */
  @SerializedName("remark")
  private String remark;

  /**
   * 银行附言
   */
  @SerializedName("bank_memo")
  private String bankMemo;

  /**
   * 出款账户类型（BASIC / FEES / OPERATION）
   */
  @SerializedName("account_type")
  private String accountType;

  /**
   * 入账银行账号后四位
   */
  @SerializedName("account_number")
  private String accountNumber;

  /**
   * 入账银行
   */
  @SerializedName("account_bank")
  private String accountBank;

  /**
   * 入账银行全称（含支行）
   */
  @SerializedName("bank_name")
  private String bankName;
}
