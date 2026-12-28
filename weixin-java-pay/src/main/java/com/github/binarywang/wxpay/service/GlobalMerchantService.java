package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalMerchantRequest;
import com.github.binarywang.wxpay.bean.global.GlobalMerchantResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 微信支付境外机构子商户管理。 */
public interface GlobalMerchantService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025088">进件子商户</a>。
   * 联系人姓名、电话和邮箱由 SDK 加密。申请 H5 支付时需提供经营网址。
   *
   * @param idempotencyKey 机构生成的 64 位字母数字串，同一笔申请重试时复用
   * @param request 进件资料，含经营信息及对应的董事或负责人资料
   * @return 子商户号、审核结果及可选 H5 权限状态
   * @throws WxPayException 参数校验或微信支付请求失败
   */
  GlobalMerchantResult create(String idempotencyKey, GlobalMerchantRequest request) throws WxPayException;
}
