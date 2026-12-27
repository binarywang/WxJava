package me.chanjar.weixin.aispeech.config;

import me.chanjar.weixin.common.util.http.hc.HttpComponentsClientBuilder;

public interface WxAispeechConfigStorage {
  String getAppid();

  String getToken();

  String getAesKey();

  String getOpenAiToken();

  void setOpenAiToken(String openAiToken);

  String getSecretKey();

  String getDialogApiBaseUrl();

  String getKnowledgeApiBaseUrl();

  /**
   * 获取第三方客服接口的基础地址。
   *
   * @return 第三方客服 API 基础地址
   */
  default String getKefuApiBaseUrl() {
    return "https://chatbot.weixin.qq.com";
  }

  String getHttpProxyHost();

  int getHttpProxyPort();

  String getHttpProxyUsername();

  String getHttpProxyPassword();

  HttpComponentsClientBuilder getHttpComponentsClientBuilder();
}
