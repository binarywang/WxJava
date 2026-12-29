package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.aipay.AiPayCredential;
import com.github.binarywang.wxpay.bean.aipay.AiPayPreorderRequest;
import com.github.binarywang.wxpay.bean.aipay.AiPayPreorderResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付 AI 支付（x402）API.
 * <p>
 * 本接口面向 SKILLHUB 服务开发者，采用独立域名（{@code https://aipay.wxpapp.weixin.qq.com}）及
 * {@code SKILLHUB-SHA256-RSA2048} 认证协议，不复用微信支付商户 APIv3 网关与商户证书体系。
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4035576740">AI支付预下单</a>
 * </p>
 */
public interface AiPayService {

  /**
   * <pre>
   * AI 支付预下单 API
   * Agent 触发 x402 支付场景下，完成预下单并获取用于触发支付的一次性支付凭证（payment_code）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4035576740">AI支付预下单</a>
   * 接口链接：https://aipay.wxpapp.weixin.qq.com/aipay/preorder
   * </pre>
   *
   * @param credential SKILLHUB 开发者鉴权配置（包含 developerPlatform、developerId、pubKeyId 与开发者私钥）
   * @param request    预下单请求参数
   * @return 预下单应答结果（含一次性支付凭证 payment_code）
   * @throws WxPayException 参数校验失败、签名失败或接口调用失败
   */
  AiPayPreorderResult preorder(AiPayCredential credential, AiPayPreorderRequest request) throws WxPayException;
}
