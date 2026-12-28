package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.exception.WxPayException;

/** 境外分账。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalProfitSharingService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354804">分账标记</a>。
   * 必须在下单前使用相同的商户订单号和商户身份标记。目前只支持人民币标价。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void mark(String outTradeNo, String subMchId) throws WxPayException;
}
