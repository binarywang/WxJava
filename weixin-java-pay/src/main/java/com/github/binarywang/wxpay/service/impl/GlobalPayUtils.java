package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.google.common.net.UrlEscapers;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;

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

  static String encode(String value) {
    return UrlEscapers.urlFormParameterEscaper().escape(value).replace("+", "%20");
  }

  static String query(JsonObject params) {
    StringBuilder result = new StringBuilder();
    for (Map.Entry<String, JsonElement> param : params.entrySet()) {
      result.append(result.length() == 0 ? '?' : '&').append(param.getKey())
        .append('=').append(encode(param.getValue().getAsString()));
    }
    return result.toString();
  }
}
