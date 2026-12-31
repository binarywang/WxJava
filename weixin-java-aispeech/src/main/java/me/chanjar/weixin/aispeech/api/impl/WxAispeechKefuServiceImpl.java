package me.chanjar.weixin.aispeech.api.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.aispeech.api.WxAispeechKefuService;
import me.chanjar.weixin.aispeech.bean.kefu.KefuReceiveMessage;
import me.chanjar.weixin.aispeech.bean.kefu.KefuResult;
import me.chanjar.weixin.aispeech.bean.kefu.KefuSendMessageRequest;
import me.chanjar.weixin.aispeech.bean.kefu.KefuSendMessageResult;
import me.chanjar.weixin.aispeech.bean.kefu.KefuStateResult;
import me.chanjar.weixin.aispeech.config.WxAispeechConfigStorage;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.crypto.WxCryptUtil;
import org.apache.commons.lang3.StringUtils;

/** 微信智能对话第三方客服服务实现。 */
@RequiredArgsConstructor
public class WxAispeechKefuServiceImpl implements WxAispeechKefuService {
  private final WxAispeechServiceImpl service;

  @Override
  public KefuSendMessageResult sendMessage(KefuSendMessageRequest request) throws WxErrorException {
    if (request == null || request.getChannel() == null || StringUtils.isEmpty(request.getMsg())) {
      throw new WxErrorException("发送客服消息需要提供渠道及消息内容");
    }
    requireValue("openid", request.getOpenid());
    int channel = request.getChannel();
    if (channel == 0 || channel == 5 || channel == 6) {
      requireValue("appid", request.getAppid());
    }
    return execute("/openapi/sendmsg", request, KefuSendMessageResult.class);
  }

  @Override
  public KefuStateResult getState(String appid, String openid, String type) throws WxErrorException {
    JsonObject payload = statePayload(appid, openid);
    if (type != null) {
      payload.addProperty("type", type);
    }
    return execute("/openapi/kefustate/get", payload, KefuStateResult.class);
  }

  @Override
  public KefuResult changeState(String appid, String openid, String kefuState) throws WxErrorException {
    JsonObject payload = statePayload(appid, openid);
    requireValue("kefustate", kefuState);
    payload.addProperty("kefustate", kefuState);
    return execute("/openapi/kefustate/change", payload, KefuResult.class);
  }

  @Override
  public KefuReceiveMessage parseReceiveMessage(String encryptedPayload) throws WxErrorException {
    if (StringUtils.isBlank(encryptedPayload)) {
      throw new WxErrorException("接收客服消息推送报文不能为空");
    }
    WxAispeechConfigStorage config = service.getConfigStorage();
    if (config == null || StringUtils.isAnyBlank(config.getAppid(), config.getToken(), config.getAesKey())) {
      throw new WxErrorException("第三方客服接口需要配置 AppID、Token 和 EncodingAESKey");
    }
    try {
      if (Base64.getDecoder().decode(config.getAesKey()).length != 32) {
        throw new WxErrorException("第三方客服接口的 EncodingAESKey 格式错误");
      }
    } catch (IllegalArgumentException e) {
      throw new WxErrorException("第三方客服接口的 EncodingAESKey 格式错误");
    }

    String cipherText = encryptedPayload.trim();
    if (cipherText.startsWith("{")) {
      try {
        JsonObject envelope = service.fromJson(cipherText, JsonObject.class);
        if (envelope == null) {
          throw new WxErrorException("接收客服消息 JSON 报文格式错误");
        }
        JsonElement encryptedEl = envelope.has("encrypted") ? envelope.get("encrypted") : envelope.get("encrypt");
        if (encryptedEl == null || encryptedEl.isJsonNull()) {
          throw new WxErrorException("接收客服消息缺少 encrypted 字段");
        }
        cipherText = encryptedEl.getAsString();
      } catch (JsonParseException | IllegalStateException e) {
        throw new WxErrorException("接收客服消息 JSON 报文格式错误");
      }
    }

    String plainText;
    try {
      plainText = new WxCryptUtil(config.getToken(), config.getAesKey(), config.getAppid()).decrypt(cipherText);
    } catch (WxRuntimeException e) {
      throw new WxErrorException("接收客服消息解密失败");
    }

    String trimmed = StringUtils.trimToEmpty(plainText);
    if (trimmed.startsWith("{")) {
      return KefuReceiveMessage.fromJson(trimmed);
    }
    return KefuReceiveMessage.fromXml(trimmed);
  }

  private static JsonObject statePayload(String appid, String openid) throws WxErrorException {
    requireValue("appid", appid);
    requireValue("openid", openid);
    JsonObject payload = new JsonObject();
    payload.addProperty("appid", appid);
    payload.addProperty("openid", openid);
    return payload;
  }

  private static void requireValue(String field, String value) throws WxErrorException {
    if (StringUtils.isBlank(value)) {
      throw new WxErrorException("第三方客服接口需要提供 " + field);
    }
  }

  private <T extends KefuResult> T execute(String path, Object payload, Class<T> resultType)
    throws WxErrorException {
    String body = service.executeKefuPost(path, payload);
    T result;
    try {
      result = service.fromJson(body, resultType);
    } catch (JsonParseException e) {
      throw new WxErrorException("第三方客服接口响应格式错误");
    }
    if (result == null || result.getErrCode() == null) {
      throw new WxErrorException("第三方客服接口响应缺少错误码");
    }
    if (result.getErrCode() != 0) {
      throw new WxErrorException(WxError.builder().errorCode(result.getErrCode())
        .errorMsg("第三方客服接口调用失败").build());
    }
    return result;
  }
}
