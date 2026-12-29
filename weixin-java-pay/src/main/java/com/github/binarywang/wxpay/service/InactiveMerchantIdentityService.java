package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.compliance.InactiveMerchantIdentityVerificationCreateResult;
import com.github.binarywang.wxpay.bean.compliance.InactiveMerchantIdentityVerificationResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付不活跃商户身份核实 API.
 * <p>
 * 官方文档：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012471357">发起不活跃商户身份核实</a>
 * </p>
 */
public interface InactiveMerchantIdentityService {

  /**
   * <pre>
   * 发起不活跃商户身份核实 API
   * 服务商通过该接口代特约商户发起不活跃商户身份核实，异步处理后可通过查询接口获取最终结果。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012471357">发起不活跃商户身份核实</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/compliance/inactive-merchant-identity-verification/merchants
   * </pre>
   *
   * @param subMchid 特约商户号，必填，长度不超过32
   * @return 核实受理结果（包含核实单号 verificationId）
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  InactiveMerchantIdentityVerificationCreateResult createVerification(String subMchid) throws WxPayException;

  /**
   * <pre>
   * 查询不活跃商户身份核实结果 API
   * 查询特定特约商户下单笔核实单的核实结果。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012471359">查询不活跃商户身份核实结果</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/compliance/inactive-merchant-identity-verification/merchants/{sub_mchid}/verifications/{verification_id}
   * </pre>
   *
   * @param subMchid       特约商户号，必填，长度不超过32
   * @param verificationId 核实单号，必填，长度不超过32
   * @return 核实结果详情
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  InactiveMerchantIdentityVerificationResult queryVerification(String subMchid, String verificationId)
    throws WxPayException;
}
