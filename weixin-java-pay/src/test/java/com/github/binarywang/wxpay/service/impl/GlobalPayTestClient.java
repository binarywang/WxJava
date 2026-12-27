package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;
import me.chanjar.weixin.common.util.json.GsonParser;

import static org.testng.Assert.*;

class GlobalPayTestClient extends WxPayServiceImpl {
  private final String response;
  private String method;
  private String url;
  private String body;

  GlobalPayTestClient(String response) {
    this.response = response;
    WxPayConfig config = new WxPayConfig();
    config.setAppId("configured");
    config.setMchId("merchant");
    setConfig(config);
  }

  @Override
  public String postV3WithWechatpaySerial(String url, String body) {
    this.method = "POST";
    this.url = url;
    this.body = body;
    return response;
  }

  @Override
  public String getV3WithWechatPaySerial(String url) {
    this.method = "GET";
    this.url = url;
    this.body = null;
    return response;
  }

  void check(String verb, String path, String expectedBody) {
    assertEquals(method, verb);
    assertEquals(url, path.startsWith("https://") ? path : "https://apihk.mch.weixin.qq.com" + path);
    if (expectedBody == null) {
      assertNull(body);
    } else {
      assertEquals(GsonParser.parse(body), GsonParser.parse(expectedBody));
    }
  }
}
