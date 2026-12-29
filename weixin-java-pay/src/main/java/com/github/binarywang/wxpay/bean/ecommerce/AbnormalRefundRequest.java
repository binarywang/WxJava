package com.github.binarywang.wxpay.bean.ecommerce;

import com.github.binarywang.wxpay.v3.SpecEncrypt;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 平台收付通 - 发起异常退款请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4015181616">发起异常退款</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"bankAccount", "realName"})
public class AbnormalRefundRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 二级商户号（必填）
   */
  @SerializedName("sub_mchid")
  private String subMchid;

  /**
   * 商户退款单号（必填）
   */
  @SerializedName("out_refund_no")
  private String outRefundNo;

  /**
   * 异常退款处理方式（必填）
   * <p>
   * USER_BANK_CARD：退款到用户银行卡；MERCHANT_BANK_CARD：退款至交易商户银行账户。
   * </p>
   */
  @SerializedName("type")
  private String type;

  /**
   * 开户银行（type 为 USER_BANK_CARD 时必填）
   */
  @SerializedName("bank_type")
  private String bankType;

  /**
   * 收款银行卡号（type 为 USER_BANK_CARD 时必填）
   * <p>
   * 敏感字段，调用方传入明文，SDK 自动使用微信支付公钥或平台证书公钥进行 RSA-OAEP 加密。
   * </p>
   */
  @SpecEncrypt
  @SerializedName("bank_account")
  private String bankAccount;

  /**
   * 收款用户姓名（type 为 USER_BANK_CARD 时必填）
   * <p>
   * 敏感字段，调用方传入明文，SDK 自动使用微信支付公钥或平台证书公钥进行 RSA-OAEP 加密。
   * </p>
   */
  @SpecEncrypt
  @SerializedName("real_name")
  private String realName;
}
