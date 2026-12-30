package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.intelligentrobot.*;

/**
 * 企业微信智能机器人接口
 * 官方文档: https://developer.work.weixin.qq.com/document/path/101039
 *
 * @author Binary Wang
 */
public interface WxCpIntelligentRobotService {

  /**
   * 创建智能机器人
   *
   * @param request 创建请求参数
   * @return 创建结果
   * @throws WxErrorException 微信接口异常
   */
  WxCpIntelligentRobotCreateResponse createRobot(WxCpIntelligentRobotCreateRequest request) throws WxErrorException;

  /**
   * 删除智能机器人
   *
   * @param robotId 机器人ID
   * @throws WxErrorException 微信接口异常
   */
  void deleteRobot(String robotId) throws WxErrorException;

  /**
   * 更新智能机器人
   *
   * @param request 更新请求参数
   * @throws WxErrorException 微信接口异常
   */
  void updateRobot(WxCpIntelligentRobotUpdateRequest request) throws WxErrorException;

  /**
   * 查询智能机器人
   *
   * @param robotId 机器人ID
   * @return 机器人信息
   * @throws WxErrorException 微信接口异常
   */
  WxCpIntelligentRobot getRobot(String robotId) throws WxErrorException;

  /**
   * 智能机器人会话
   *
   * @param request 聊天请求参数
   * @return 聊天响应
   * @throws WxErrorException 微信接口异常
   */
  WxCpIntelligentRobotChatResponse chat(WxCpIntelligentRobotChatRequest request) throws WxErrorException;

  /**
   * 重置智能机器人会话
   *
   * @param robotId   机器人ID
   * @param userid    用户ID
   * @param sessionId 会话ID
   * @throws WxErrorException 微信接口异常
   */
  void resetSession(String robotId, String userid, String sessionId) throws WxErrorException;

  /**
   * 智能机器人主动发送消息
   * 官方文档: https://developer.work.weixin.qq.com/document/path/100719
   *
   * @param request 发送消息请求参数
   * @return 发送消息响应
   * @throws WxErrorException 微信接口异常
   */
  WxCpIntelligentRobotSendMessageResponse sendMessage(WxCpIntelligentRobotSendMessageRequest request) throws WxErrorException;

  /**
   * 解密并校验智能机器人回调 URL 有效性（企业内部智能机器人场景 ReceiveId 默认为空字符串）.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">回调和回复的加解密方案</a></p>
   *
   * @param msgSignature   回调 URL 参数 msg_signature
   * @param timestamp      回调 URL 参数 timestamp
   * @param nonce          回调 URL 参数 nonce
   * @param echoStr        回调 URL 参数 echostr（已 URLDecode）
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @return 解密后的明文响应内容
   */
  default String verifyUrl(String msgSignature, String timestamp, String nonce, String echoStr,
                          String token, String encodingAesKey) {
    return verifyUrl(msgSignature, timestamp, nonce, echoStr, token, encodingAesKey, "");
  }

  /**
   * 解密并校验智能机器人回调 URL 有效性.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">回调和回复的加解密方案</a></p>
   *
   * @param msgSignature   回调 URL 参数 msg_signature
   * @param timestamp      回调 URL 参数 timestamp
   * @param nonce          回调 URL 参数 nonce
   * @param echoStr        回调 URL 参数 echostr（已 URLDecode）
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @param aiBotId        ReceiveId（企业内部智能机器人场景传空字符串 {@code ""}）
   * @return 解密后的明文响应内容
   */
  default String verifyUrl(String msgSignature, String timestamp, String nonce, String echoStr,
                          String token, String encodingAesKey, String aiBotId) {
    throw new UnsupportedOperationException("当前智能机器人服务不支持 API 模式 URL 校验");
  }

  /**
   * 解析智能机器人 API 模式回调消息.
   *
   * @param callbackMessageJson 回调消息JSON
   * @return 解析后的回调消息对象
   */
  WxCpIntelligentRobotMessage parseCallbackMessage(String callbackMessageJson);

  /**
   * 解密并解析智能机器人 API 模式回调消息或事件（企业内部智能机器人场景 ReceiveId 默认为空字符串）.
   * <p>支持传入 {@code {"encrypt": "..."}} JSON 请求体或裸 {@code encrypt} 密文字符串。</p>
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">回调和回复的加解密方案</a></p>
   *
   * @param msgSignature   回调 URL 参数中的签名
   * @param timestamp      回调 URL 参数中的时间戳
   * @param nonce          回调 URL 参数中的随机串
   * @param encryptedJson  回调 JSON 信封（{@code {"encrypt":"..."}}）或裸密文字符串
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @return 解密并解析后的回调消息或事件
   */
  default WxCpIntelligentRobotMessage parseEncryptedCallbackMessage(String msgSignature, String timestamp, String nonce,
                                                                     String encryptedJson, String token,
                                                                     String encodingAesKey) {
    return parseEncryptedCallbackMessage(msgSignature, timestamp, nonce, encryptedJson, token, encodingAesKey, "");
  }

  /**
   * 解密并解析智能机器人 API 模式回调消息或事件.
   * <p>支持传入 {@code {"encrypt": "..."}} JSON 请求体或裸 {@code encrypt} 密文字符串。</p>
   *
   * @param msgSignature   回调 URL 参数中的签名
   * @param timestamp      回调 URL 参数中的时间戳
   * @param nonce          回调 URL 参数中的随机串
   * @param encryptedJson  回调 JSON 信封（{@code {"encrypt":"..."}}）或裸密文字符串
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @param aiBotId        ReceiveId（企业内部智能机器人场景传空字符串 {@code ""}）
   * @return 解密并解析后的回调消息或事件
   */
  default WxCpIntelligentRobotMessage parseEncryptedCallbackMessage(String msgSignature, String timestamp, String nonce,
                                                                     String encryptedJson, String token, String encodingAesKey,
                                                                     String aiBotId) {
    throw new UnsupportedOperationException("当前智能机器人服务不支持 API 模式回调解析");
  }

  /**
   * 生成符合官方文档格式的智能机器人被动回复密文 JSON（企业内部智能机器人场景 ReceiveId 默认为空字符串）.
   * <p>输出包含 {@code encrypt}、{@code msgsignature}、{@code timestamp}、{@code nonce}。</p>
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">加密与被动回复</a></p>
   *
   * @param plainJson      被动回复明文 JSON
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @param timestamp      秒级时间戳
   * @param nonce          随机串（需与回调 URL 中的 nonce 一致）
   * @return 加密后的被动回复 JSON 字符串
   */
  default String encryptPassiveReply(String plainJson, String token, String encodingAesKey,
                                     String timestamp, String nonce) {
    return encryptPassiveReply(plainJson, token, encodingAesKey, "", timestamp, nonce);
  }

  /**
   * 生成符合官方文档格式的智能机器人被动回复密文 JSON.
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101033">加密与被动回复</a></p>
   *
   * @param plainJson      被动回复明文 JSON
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @param aiBotId        ReceiveId（企业内部智能机器人场景传空字符串 {@code ""}）
   * @param timestamp      秒级时间戳
   * @param nonce          随机串（需与回调 URL 中的 nonce 一致）
   * @return 加密后的被动回复 JSON 字符串
   */
  default String encryptPassiveReply(String plainJson, String token, String encodingAesKey, String aiBotId,
                                     String timestamp, String nonce) {
    throw new UnsupportedOperationException("当前智能机器人服务不支持 API 模式被动回复加密");
  }

  /**
   * 加密并向智能机器人 API 模式的临时 response_url 回复消息.
   *
   * @param responseUrl    回调消息中的 response_url
   * @param plainJson      回复的明文 JSON
   * @param token          机器人后台配置的 Token
   * @param encodingAesKey 机器人后台配置的 EncodingAESKey
   * @param aiBotId        机器人 ID
   * @param timestamp      回复时间戳
   * @param nonce          回复随机串
   * @return 企业微信响应内容
   * @throws WxErrorException 微信接口异常
   */
  default String replyMessage(String responseUrl, String plainJson, String token, String encodingAesKey, String aiBotId,
                              String timestamp, String nonce) throws WxErrorException {
    throw new UnsupportedOperationException("当前智能机器人服务不支持 API 模式消息回复");
  }

  /**
   * 通过回调返回的临时 response_url 主动回复消息（明文 JSON POST，不带 access_token）.
   * <p>每个 response_url 有效期为 1 小时，且仅可调用一次。支持 markdown 与 template_card 类型。</p>
   * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101138">主动回复消息</a></p>
   *
   * @param responseUrl 回调事件中返回的临时回复地址（例如 https://qyapi.weixin.qq.com/cgi-bin/aibot/response?response_code=...）
   * @param request     主动回复请求参数
   * @return 接口响应字符串
   * @throws WxErrorException 微信接口异常或网络异常
   */
  default String respond(String responseUrl, WxCpIntelligentRobotResponseRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前智能机器人服务不支持通过 response_url 主动回复消息");
  }

}
