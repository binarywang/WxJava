package com.github.binarywang.wxpay.bean.security;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 商户签名验签/加解密测试应答参数.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4014551946">商户签名验签／加解密测试</a>
 * </p>
 */
@Data
@NoArgsConstructor
@ToString(exclude = {"encryptedEchoMessage"})
public class SecurityEchoResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 回显信息（必填）
   * <p>
   * 内容与请求消息的 echo_message 保持一致。
   * </p>
   */
  @SerializedName("echo_message")
  private String echoMessage;

  /**
   * 商户证书加密回显信息（选填）
   * <p>
   * 仅在请求参数传入了 encrypted_echo_message 时返回。SDK 会使用商户 API 证书私钥自动解密为明文。
   * </p>
   */
  @SerializedName("encrypted_echo_message")
  private String encryptedEchoMessage;
}
