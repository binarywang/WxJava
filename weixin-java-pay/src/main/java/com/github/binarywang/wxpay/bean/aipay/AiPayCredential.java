package com.github.binarywang.wxpay.bean.aipay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.http.impl.client.CloseableHttpClient;

import java.io.Serializable;
import java.security.PrivateKey;

/**
 * AI 支付（x402 预下单）- SKILLHUB 服务开发者鉴权配置.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4035576740">AI支付预下单</a>
 * </p>
 */
@Data
@Builder(builderMethodName = "newBuilder")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(exclude = {"privateKey", "privateKeyPem", "httpClient"})
public class AiPayCredential implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 默认 AI 支付主域名
   */
  public static final String DEFAULT_BASE_URL = "https://aipay.wxpapp.weixin.qq.com";

  /**
   * 默认密钥提供方平台标识
   */
  public static final String DEFAULT_DEVELOPER_PLATFORM = "SKILLHUB";

  /**
   * 密钥提供方平台标识，必填，默认 SKILLHUB
   */
  @Builder.Default
  private String developerPlatform = DEFAULT_DEVELOPER_PLATFORM;

  /**
   * 平台颁发的开发者ID，必填
   */
  private String developerId;

  /**
   * 平台分配的公钥ID，必填
   */
  private String pubKeyId;

  /**
   * 开发者签名私钥对象（与 privateKeyPem 二选一必填）
   */
  private transient PrivateKey privateKey;

  /**
   * 开发者 PKCS#8 格式 PEM 私钥文本（与 privateKey 二选一必填）
   */
  private String privateKeyPem;

  /**
   * 请求基础域名，选填，默认 {@value #DEFAULT_BASE_URL}
   */
  @Builder.Default
  private String baseUrl = DEFAULT_BASE_URL;

  /**
   * 可选自定义 HTTP 客户端（传入时调用方自行管理其生命周期）
   */
  private transient CloseableHttpClient httpClient;
}
