package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterQueryResult;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRequest;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterResult;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRevokeResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 普通服务商和平台商户为商家变更主体资料。 */
public interface MerchantSubjectAlterService {

  /**
   * 提交申请单（<a href="https://pay.weixin.qq.com/doc/v3/partner/4014090649">官方文档</a>）。同一商户同时只能有一笔处理中的申请。
   *
   * @param request 变更资料，法人及受益人的证件姓名、号码和地址传明文
   * @return 微信支付申请单号
   * @throws WxPayException 调用微信支付失败
   */
  MerchantSubjectAlterResult submit(MerchantSubjectAlterRequest request) throws WxPayException;

  /**
   * 撤销申请单（<a href="https://pay.weixin.qq.com/doc/v3/partner/4014090672">官方文档</a>）。仅支持编辑中、审核中或已驳回的申请。
   *
   * @param applyId 微信支付申请单号
   * @return 撤销状态
   * @throws WxPayException 调用微信支付失败
   */
  MerchantSubjectAlterRevokeResult revoke(String applyId) throws WxPayException;

  /**
   * 查询申请单状态-使用业务单号（<a href="https://pay.weixin.qq.com/doc/v3/partner/4014090667">官方文档</a>）。
   *
   * @param merchantCode 特约商户号或二级商户号
   * @param outRequestNo 服务商业务申请编号
   * @return 申请状态及驳回明细
   * @throws WxPayException 调用微信支付失败
   */
  MerchantSubjectAlterQueryResult queryByOutRequestNo(String merchantCode, String outRequestNo) throws WxPayException;

  /**
   * 查询申请单状态-使用申请单号（<a href="https://pay.weixin.qq.com/doc/v3/partner/4014090655">官方文档</a>）。
   *
   * @param applyId 微信支付申请单号
   * @return 申请状态及驳回明细
   * @throws WxPayException 调用微信支付失败
   */
  MerchantSubjectAlterQueryResult queryByApplyId(String applyId) throws WxPayException;
}
