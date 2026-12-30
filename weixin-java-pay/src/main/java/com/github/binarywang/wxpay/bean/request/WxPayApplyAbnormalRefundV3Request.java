package com.github.binarywang.wxpay.bean.request;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信支付 APIv3 - 国内退款发起异常退款请求参数.
 *
 * <p>官方接口文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012791864">发起异常退款</a></p>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"bankAccount", "realName"})
public class WxPayApplyAbnormalRefundV3Request implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 微信支付退款单号（路径参数，可选传入；也可通过重载方法参数传入，由请求拼装层排除，不发送至 JSON 请求体）.
   */
  @SerializedName("refund_id")
  private String refundId;

  /**
   * 商户退款单号（必填）.
   */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  /**
   * 异常退款处理方式（必填）.
   *
   * <p>USER_BANK_CARD：退款到用户银行卡；MERCHANT_BANK_CARD：退款至交易商户银行账户。</p>
   */
  @SerializedName("type")
  private String type;

  /**
   * 开户银行（type 为 USER_BANK_CARD 时必填）.
   */
  @SerializedName("bank_type")
  private String bankType;

  /**
   * 收款银行卡号（type 为 USER_BANK_CARD 时必填）.
   *
   * <p>敏感字段，调用方传入明文，SDK 自动使用微信支付公钥或平台证书公钥进行 RSA-OAEP 加密。</p>
   */
  @SpecEncrypt
  @SerializedName("bank_account")
  private String bankAccount;

  /**
   * 收款用户姓名（type 为 USER_BANK_CARD 时必填）.
   *
   * <p>敏感字段，调用方传入明文，SDK 自动使用微信支付公钥或平台证书公钥进行 RSA-OAEP 加密。</p>
   */
  @SpecEncrypt
  @SerializedName("real_name")
  private String realName;
}
