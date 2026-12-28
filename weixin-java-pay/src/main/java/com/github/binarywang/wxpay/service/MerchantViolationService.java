package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.merchantviolation.MerchantViolationNotifyUrl;
import com.github.binarywang.wxpay.bean.notify.MerchantViolationNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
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

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012079216">商户平台处置记录回调通知</a>。
   * 验签并解密处罚、拦截或申诉通知。请核对子商户号并按处置记录及事件类型幂等处理。
   *
   * @param notifyData 原始通知正文
   * @param header 微信支付通知签名头
   * @return 原始通知和解密后的商户处置记录
   * @throws WxPayException 验签、解密失败或通知内容不符合预期
   */
  MerchantViolationNotifyResult parseNotification(
    String notifyData, SignatureHeader header) throws WxPayException;
}
