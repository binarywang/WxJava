package me.chanjar.weixin.aispeech.api;

import me.chanjar.weixin.aispeech.bean.kefu.KefuReceiveMessage;
import me.chanjar.weixin.aispeech.bean.kefu.KefuResult;
import me.chanjar.weixin.aispeech.bean.kefu.KefuSendMessageRequest;
import me.chanjar.weixin.aispeech.bean.kefu.KefuSendMessageResult;
import me.chanjar.weixin.aispeech.bean.kefu.KefuStateResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信智能对话第三方客服服务。
 * 调用前须配置平台分配的 AppID、Token 和 EncodingAESKey。
 */
public interface WxAispeechKefuService {
  /**
   * <a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdkefu/sendmsg.html">发送客服消息</a>。
   *
   * @param request 消息、接收用户、渠道及可选客服信息
   * @return 发送结果
   * @throws WxErrorException 请求参数、配置、加密或微信接口调用失败
   */
  KefuSendMessageResult sendMessage(KefuSendMessageRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdkefu/getstate.html">查询客服接入状态</a>。
   *
   * @param appid 公众号或小程序的 AppID
   * @param openid 用户的微信 OpenID
   * @param type 查询范围，simple 仅查询接入状态，all 额外查询人工客服状态，null 使用平台默认值 simple
   * @return 用户的客服接入状态
   * @throws WxErrorException 请求参数、配置、加密或微信接口调用失败
   */
  KefuStateResult getState(String appid, String openid, String type) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdkefu/changestate.html">修改客服接入状态</a>。
   *
   * @param appid 公众号或小程序的 AppID
   * @param openid 用户的微信 OpenID
   * @param kefuState 人工客服状态，asking、personserving、complete 或 needperson。旧值 on 和 off
   *                  分别对应 personserving 和 complete
   * @return 状态修改结果
   * @throws WxErrorException 请求参数、配置、加密或微信接口调用失败
   */
  KefuResult changeState(String appid, String openid, String kefuState) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/aispeech/confapi/thirdkefu/recivemsg.html">解密并解析接收客服消息回调报文</a>。
   * 支持平台推送的 {@code {"encrypted": "..."}} JSON 包装体或裸密文字符串，解密后自动兼容 XML 与 JSON 格式。
   *
   * @param encryptedPayload 平台推送的回调请求体或加密密文
   * @return 解析后的客服回调消息
   * @throws WxErrorException 配置缺失、密文格式错误或解密/解析失败
   */
  default KefuReceiveMessage parseReceiveMessage(String encryptedPayload) throws WxErrorException {
    throw new UnsupportedOperationException();
  }
}
