package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.notify.SecurityEchoNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.security.SecurityEchoRequest;
import com.github.binarywang.wxpay.bean.security.SecurityEchoResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付安全工具 API（微信支付公钥/平台证书签名验签与加解密自测）.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4014551946">商户签名验签／加解密测试</a>
 * </p>
 */
public interface SecurityService {

  /**
   * <pre>
   * 商户签名验签/加解密测试 API
   * 为商户提供签名、验签、加密、解密的测试能力。商户可选择使用微信支付公钥或平台证书签名与加密（二者不可混用）。
   * 若传入 encryptedEchoMessage，SDK 会自动使用当前配置的微信支付公钥或平台证书公钥进行加密，
   * 并在收到应答后使用商户 API 证书私钥解密返回的 encryptedEchoMessage。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4014551946">商户签名验签／加解密测试</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/security/echo
   * </pre>
   *
   * @param request 测试请求参数
   * @return 回显测试应答结果
   * @throws WxPayException 参数校验失败、加解密失败或微信支付调用失败
   */
  SecurityEchoResult echo(SecurityEchoRequest request) throws WxPayException;

  /**
   * <pre>
   * 解析微信支付签名验签/加解密测试回调通知（SECURITY_ECHO.SUCCESS）
   * 验签并解密回调报文中的 resource.ciphertext；若包含 encrypt_echo_message，将自动使用商户 API 证书私钥解密。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4015164042">回调接口</a>
   * </pre>
   *
   * @param notifyData 回调通知原始报文
   * @param header     微信支付回调请求头，若为 null 则跳过签名校验（仅限已完成验签场景）
   * @return 解析后的回调通知结果
   * @throws WxPayException 验签、解密失败或通知事件类型不匹配
   */
  SecurityEchoNotifyResult parseEchoNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;
}
