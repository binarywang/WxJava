package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 微信支付境内商户 V2 报关。请求使用 XML 和 MD5 签名，无需商户证书。 */
public interface CustomDeclarationV2Service {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011985151">订单附加信息提交接口</a>。
   * 新增时可省略 action_type，修改传 MODIFY。拆单时按子订单填报人民币金额。
   *
   * @param request 订单、海关、可选费用及身份核验信息，请勿记录原文
   * @return 申报状态、实名核对结果以及验核机构流水号
   * @throws WxPayException 参数校验、请求、验签或业务处理失败
   */
  CustomsV2DeclarationResult declare(CustomsV2DeclarationRequest request) throws WxPayException;
}
