package com.github.binarywang.wxpay.bean.security;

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
 * 商户签名验签/加解密测试请求参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4014551946">商户签名验签／加解密测试</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"encryptedEchoMessage"})
public class SecurityEchoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 商户回调地址（选填）
   * <p>
   * 开发者接收请求成功的回调通知的地址，不传入该参数则不会发起回调通知。
   * </p>
   */
  @SerializedName("notify_url")
  private String notifyUrl;

  /**
   * 回显信息（必填）
   * <p>
   * 无需加密。
   * </p>
   */
  @SerializedName("echo_message")
  private String echoMessage;

  /**
   * 平台证书或微信支付公钥加密测试字段（选填）
   * <p>
   * 调用方传入明文，SDK 会自动使用当前配置的微信支付公钥或平台证书公钥进行 RSA-OAEP 加密。
   * </p>
   */
  @SpecEncrypt
  @SerializedName("encrypted_echo_message")
  private String encryptedEchoMessage;
}
