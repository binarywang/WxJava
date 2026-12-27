package me.chanjar.weixin.aispeech.api;

import me.chanjar.weixin.aispeech.config.WxAispeechConfigStorage;

public interface WxAispeechService {
  WxAispeechDialogService getDialogService();

  WxAispeechKnowledgeService getKnowledgeService();

  /**
   * 获取微信智能对话第三方客服服务。
   *
   * @return 第三方客服服务
   */
  default WxAispeechKefuService getKefuService() {
    throw new UnsupportedOperationException();
  }

  WxAispeechConfigStorage getConfigStorage();

  void setConfigStorage(WxAispeechConfigStorage configStorage);
}
