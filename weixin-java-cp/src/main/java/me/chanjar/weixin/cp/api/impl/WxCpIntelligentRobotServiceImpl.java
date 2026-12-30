package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpIntelligentRobotService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.intelligentrobot.*;
import me.chanjar.weixin.cp.util.crypto.WxCpIntelligentRobotCryptUtil;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.IntelligentRobot.*;

/**
 * 企业微信智能机器人接口实现
 *
 * @author Binary Wang
 */
@RequiredArgsConstructor
public class WxCpIntelligentRobotServiceImpl implements WxCpIntelligentRobotService {
  
  private final WxCpService cpService;

  @Override
  public WxCpIntelligentRobotCreateResponse createRobot(WxCpIntelligentRobotCreateRequest request) throws WxErrorException {
    String responseText = this.cpService.post(CREATE_ROBOT, request.toJson());
    return WxCpIntelligentRobotCreateResponse.fromJson(responseText);
  }

  @Override
  public void deleteRobot(String robotId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("robot_id", robotId);
    this.cpService.post(DELETE_ROBOT, jsonObject.toString());
  }

  @Override
  public void updateRobot(WxCpIntelligentRobotUpdateRequest request) throws WxErrorException {
    this.cpService.post(UPDATE_ROBOT, request.toJson());
  }

  @Override
  public WxCpIntelligentRobot getRobot(String robotId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("robot_id", robotId);
    String responseText = this.cpService.post(GET_ROBOT, jsonObject.toString());
    return WxCpIntelligentRobot.fromJson(responseText);
  }

  @Override
  public WxCpIntelligentRobotChatResponse chat(WxCpIntelligentRobotChatRequest request) throws WxErrorException {
    String responseText = this.cpService.post(CHAT, request.toJson());
    return WxCpIntelligentRobotChatResponse.fromJson(responseText);
  }

  @Override
  public void resetSession(String robotId, String userid, String sessionId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("robot_id", robotId);
    jsonObject.addProperty("userid", userid);
    jsonObject.addProperty("session_id", sessionId);
    this.cpService.post(RESET_SESSION, jsonObject.toString());
  }

  @Override
  public WxCpIntelligentRobotSendMessageResponse sendMessage(WxCpIntelligentRobotSendMessageRequest request) throws WxErrorException {
    String responseText = this.cpService.post(SEND_MESSAGE, request.toJson());
    return WxCpIntelligentRobotSendMessageResponse.fromJson(responseText);
  }

  @Override
  public String verifyUrl(String msgSignature, String timestamp, String nonce, String echoStr,
                          String token, String encodingAesKey, String aiBotId) {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(token, encodingAesKey, aiBotId);
    return cryptUtil.verifyUrl(msgSignature, timestamp, nonce, echoStr);
  }

  @Override
  public WxCpIntelligentRobotMessage parseCallbackMessage(String callbackMessageJson) {
    return WxCpIntelligentRobotMessage.fromJson(callbackMessageJson);
  }

  @Override
  public WxCpIntelligentRobotMessage parseEncryptedCallbackMessage(String msgSignature, String timestamp, String nonce,
                                                                   String encryptedJson, String token,
                                                                   String encodingAesKey, String aiBotId) {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(token, encodingAesKey, aiBotId);
    try {
      return parseCallbackMessage(cryptUtil.decryptJson(msgSignature, timestamp, nonce, encryptedJson));
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String encryptPassiveReply(String plainJson, String token, String encodingAesKey, String aiBotId,
                                    String timestamp, String nonce) {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(token, encodingAesKey, aiBotId);
    return cryptUtil.encryptPassiveReply(plainJson, timestamp, nonce);
  }

  @Override
  public String replyMessage(String responseUrl, String plainJson, String token, String encodingAesKey,
                             String aiBotId, String timestamp, String nonce) throws WxErrorException {
    WxCpIntelligentRobotCryptUtil cryptUtil = new WxCpIntelligentRobotCryptUtil(token, encodingAesKey, aiBotId);
    try {
      return this.cpService.postWithoutToken(responseUrl, cryptUtil.encrypt(plainJson, timestamp, nonce));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String respond(String responseUrl, WxCpIntelligentRobotResponseRequest request) throws WxErrorException {
    validateResponseRequest(responseUrl, request);
    try {
      return this.cpService.postWithoutToken(responseUrl, request.toJson());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private static void validateResponseRequest(String responseUrl, WxCpIntelligentRobotResponseRequest request) {
    if (StringUtils.isBlank(responseUrl)) {
      throw new IllegalArgumentException("responseUrl 不能为空");
    }
    String trimmedUrl = responseUrl.trim();
    if (!trimmedUrl.startsWith("https://") && !trimmedUrl.startsWith("http://")) {
      throw new IllegalArgumentException("responseUrl 格式不合法");
    }
    if (request == null) {
      throw new IllegalArgumentException("主动回复请求不能为空");
    }
    String msgType = request.getMsgType();
    if (WxCpIntelligentRobotResponseRequest.MSG_TYPE_MARKDOWN.equals(msgType)) {
      WxCpIntelligentRobotResponseRequest.Markdown markdown = request.getMarkdown();
      if (markdown == null || StringUtils.isEmpty(markdown.getContent())) {
        throw new IllegalArgumentException("markdown.content 不能为空");
      }
      if (markdown.getContent().getBytes(StandardCharsets.UTF_8).length > 20480) {
        throw new IllegalArgumentException("markdown.content UTF-8 长度不能超过 20480 字节");
      }
      if (markdown.getFeedback() != null && markdown.getFeedback().getId() != null) {
        validateFeedbackId(markdown.getFeedback().getId());
      }
      return;
    }
    if (WxCpIntelligentRobotResponseRequest.MSG_TYPE_TEMPLATE_CARD.equals(msgType)) {
      JsonObject card = request.getTemplateCard();
      if (card == null || card.size() == 0) {
        throw new IllegalArgumentException("template_card 不能为空");
      }
      JsonElement feedbackElem = card.get("feedback");
      if (feedbackElem != null && feedbackElem.isJsonObject()) {
        JsonElement idElem = feedbackElem.getAsJsonObject().get("id");
        if (idElem != null && idElem.isJsonPrimitive() && idElem.getAsJsonPrimitive().isString()) {
          validateFeedbackId(idElem.getAsString());
        }
      }
      return;
    }
    throw new IllegalArgumentException("不支持的 msgtype: " + msgType);
  }

  private static void validateFeedbackId(String feedbackId) {
    if (feedbackId.getBytes(StandardCharsets.UTF_8).length > 256) {
      throw new IllegalArgumentException("feedback.id UTF-8 长度不能超过 256 字节");
    }
  }

}
