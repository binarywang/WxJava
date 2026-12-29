package com.github.binarywang.wxpay.bean.notify;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信支付公钥/签名验签加解密自测回调通知结果.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4015164042">回调接口（SECURITY_ECHO.SUCCESS）</a>
 * </p>
 */
@Data
@NoArgsConstructor
public class SecurityEchoNotifyResult implements Serializable,
  WxPayBaseNotifyV3Result<SecurityEchoNotifyResult.DecryptNotifyResult> {
  private static final long serialVersionUID = 1L;

  /**
   * 源数据
   */
  private OriginNotifyResponse rawData;

  /**
   * 解密后的数据
   */
  private DecryptNotifyResult result;

  /**
   * 回调解密后的业务数据
   */
  @Data
  @NoArgsConstructor
  @ToString(exclude = {"encryptEchoMessage"})
  public static class DecryptNotifyResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 回显消息（必填）
     */
    @SerializedName("echo_message")
    private String echoMessage;

    /**
     * 加密回显消息（选填）
     * <p>
     * 仅在请求参数传入了 encrypted_echo_message 时返回，使用商户 API 证书私钥解密。
     * </p>
     */
    @SerializedName("encrypt_echo_message")
    private String encryptEchoMessage;
  }
}
