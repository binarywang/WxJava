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
}
