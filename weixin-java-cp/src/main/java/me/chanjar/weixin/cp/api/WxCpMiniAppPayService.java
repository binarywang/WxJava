package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayOrderRequest;
import me.chanjar.weixin.cp.bean.miniapppay.WxCpMiniAppPayPrepay;

/** 企业微信小程序收款。自建应用须配置为对外收款可调用接口的应用。 */
public interface WxCpMiniAppPayService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/97322">小程序下单</a>。
   * 仅限已绑定收款账户和小程序、配置可信IP且获授权的自建应用。
   *
   * @param order 下单参数，商户订单号须在商户内唯一，金额为人民币分
   * @return 两小时内有效的预支付会话标识，供获取支付签名时使用
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpMiniAppPayPrepay createOrder(WxCpMiniAppPayOrderRequest order) throws WxErrorException;
}
