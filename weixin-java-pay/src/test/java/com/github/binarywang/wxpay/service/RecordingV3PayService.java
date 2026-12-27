package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.impl.WxPayServiceImpl;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

/** 记录 APIv3 请求，用临时密钥在本地核对敏感字段。 */
class RecordingV3PayService extends WxPayServiceImpl {
  String method;
  String url;
  String body;
  String response;
  WxPayException failure;

  RecordingV3PayService() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    KeyPair pair = generator.generateKeyPair();
    WxPayConfig config = new WxPayConfig();
    config.setVerifier(new PublicCertificateVerifier(pair.getPublic(), "PUB_KEY_ID_TEST"));
    config.setPrivateKey(pair.getPrivate());
    setConfig(config);
  }

  String decrypt(String value) throws Exception {
    return RsaCryptoUtil.decryptOAEP(value, getConfig().getPrivateKey());
  }

  String encrypt(String value) throws Exception {
    return RsaCryptoUtil.encryptOAEP(value, getConfig().getVerifier().getValidCertificate());
  }

  JsonObject json() {
    return new Gson().fromJson(body, JsonObject.class);
  }

  private String record(String method, String url, String body) throws WxPayException {
    this.method = method;
    this.url = url;
    this.body = body;
    if (failure != null) {
      throw failure;
    }
    return response;
  }

  @Override
  public String postV3WithWechatpaySerial(String url, String body) throws WxPayException {
    return record("POST_SERIAL", url, body);
  }

  @Override
  public String postV3(String url, String body) throws WxPayException {
    return record("POST", url, body);
  }

  @Override
  public String patchV3(String url, String body) throws WxPayException {
    return record("PATCH", url, body);
  }

  @Override
  public String getV3WithWechatPaySerial(String url) throws WxPayException {
    return record("GET_SERIAL", url, null);
  }

  @Override
  public String getV3(String url) throws WxPayException {
    return record("GET", url, null);
  }
}
