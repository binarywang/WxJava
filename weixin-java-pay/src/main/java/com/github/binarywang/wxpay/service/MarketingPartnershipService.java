package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.partnership.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 代金券和商家券的委托营销授权。 */
public interface MarketingPartnershipService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012381469">建立委托营销合作关系</a>（另见<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012380498">普通商户文档</a>）。
   * 小程序须与券批次的归属商户号绑定。
   *
   * @param idempotencyKey 商户侧唯一请求标识，重试时复用原值
   * @param partner 被授权的商户或小程序
   * @param stock 代金券或商家券批次
   * @return 合作关系和建立时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  MarketingPartnership build(
    String idempotencyKey, MarketingPartner partner, AuthorizedStock stock) throws WxPayException;
}
