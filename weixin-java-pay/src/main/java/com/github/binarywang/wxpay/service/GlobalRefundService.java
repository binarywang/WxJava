package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalRefundRequest;
import com.github.binarywang.wxpay.bean.global.GlobalRefundResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 境外交易退款。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalRefundService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354681">申请退款</a>。
   * 同一笔退款重试应使用原商户退款单号。普通订单的 source 与分账订单的 amount.from 不能同时指定。
   *
   * @param request 原订单、唯一商户退款单号、金额及可选出资信息
   * @return 退款受理信息，退款最终状态以退款查询或通知为准
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundResult refund(GlobalRefundRequest request) throws WxPayException;
}
