package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalPapaySignRequest;
import com.github.binarywang.wxpay.bean.global.GlobalPapaySignResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 境外委托代扣。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalPapayService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015440">小程序预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 预签约参数，必须提供 openid，可指定客户端 IP
   * @return 签约会话 ID，交给小程序通过 wx.navigateToMiniProgram 调起签约
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignMiniProgram(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015443">H5 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request H5 预签约参数，客户端 IP 必填，可指定返回应用和跳转地址
   * @return 有效期 10 分钟的签约跳转地址 signUrl
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignH5(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015447">JSAPI 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 公众号预签约参数，必须提供 openid，可指定跳转地址
   * @return 有效期 10 分钟的签约跳转地址 signUrl
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignJsapi(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015464">WEB 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 网页预签约参数，可指定 returnUrl，不发送 openid 和客户端 IP
   * @return 二维码展示页面地址 showCodeUrl
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignWeb(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015467">APP 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 移动应用预签约参数，openid 和客户端 IP 均可选
   * @return 签约会话 ID，交给 APP 使用 wxpayOverseaEntrustAuthorization 调起签约
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignApp(GlobalPapaySignRequest request) throws WxPayException;
}
