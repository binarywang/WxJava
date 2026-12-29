package com.github.binarywang.wxpay.bean.ecommerce;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 平台收付通 - 二级商户按日终余额预约提现请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4013328143">二级商户按日终余额预约提现</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PlatDayEndBalanceWithdrawRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 二级商户号（必填）
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 商户提现单号（必填，字母数字）
   */
  @SerializedName("out_request_no")
  private String outRequestNo;

  /**
   * 计算提现金额方式（必填）
   * <p>
   * ONLY_DAY_END_BALANCE：仅使用日终余额计算提现金额；
   * ALLOW_CURRENT_BALANCE：优先使用日终余额，当前余额少于日终余额时使用当前余额。
   * </p>
   */
  @SerializedName("calculate_amount_type")
  private String calculateAmountType;

  /**
   * 提现备注（选填）
   */
  @SerializedName("remark")
  private String remark;

  /**
   * 银行附言（选填）
   */
  @SerializedName("bank_memo")
  private String bankMemo;

  /**
   * 提现结果通知地址（选填，须为 HTTPS 且不能携带 URL 参数）
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 留存额（选填，单位：分）
   */
  @SerializedName("reserve_amount")
  private Long reserveAmount;
}
