package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.merchantviolation.MerchantViolationNotifyUrl;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 商户平台处置通知。仅供存量接入使用，创建和修改回调地址已下线。 */
public interface MerchantViolationService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012471327">查询商户违规通知回调地址</a>。
   * 仅查询当前服务商、从业机构或渠道商的现有配置。
   *
   * @return 存量回调配置，notifyUrl 允许为空
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MerchantViolationNotifyUrl getNotifyUrl() throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012471334">删除商户违规通知回调地址</a>。
   * 删除后将不再接收处置通知，且无法通过已下线的创建接口恢复配置。成功时微信支付返回 204，无应答包体。
   *
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  void deleteNotifyUrl() throws WxPayException;
}
