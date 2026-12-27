package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;

/** 境外接口与境内接口共用网关配置，仅替换默认主机。 */
final class GlobalPayUtils {
  private GlobalPayUtils() {
  }

  static String baseUrl(WxPayConfig config) {
    String host = config.getApiHostUrl();
    if ("https://api.mch.weixin.qq.com".equals(host)) {
      host = "https://apihk.mch.weixin.qq.com";
    }
    return host + config.getApiHostUrlPath();
  }
}
