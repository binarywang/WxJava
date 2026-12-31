package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.message.WxMaChatToolMessageRequest;
import cn.binarywang.wx.miniapp.api.WxMaMsgService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaKefuMessage;
import cn.binarywang.wx.miniapp.bean.WxMaSubscribeMessage;
import cn.binarywang.wx.miniapp.bean.WxMaUniformMessage;
import cn.binarywang.wx.miniapp.bean.WxMaUpdatableMsg;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Msg.*;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMaMsgServiceImpl implements WxMaMsgService {
  private final WxMaService service;

  @Override
  public boolean sendKefuMsg(WxMaKefuMessage message) throws WxErrorException {
    if (message == null) {
      throw new WxErrorException("message cannot be null");
    }
    try {
      String responseContent = this.service.post(KEFU_MESSAGE_SEND_URL, message.toJson());
      return responseContent != null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void sendSubscribeMsg(WxMaSubscribeMessage subscribeMessage) throws WxErrorException {
    if (subscribeMessage == null) {
      throw new WxErrorException("subscribeMessage cannot be null");
    }
    try {
      String responseContent = this.service.post(SUBSCRIBE_MSG_SEND_URL, subscribeMessage.toJson());
      JsonObject jsonObject = GsonParser.parse(responseContent);
      if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void sendUniformMsg(WxMaUniformMessage uniformMessage) throws WxErrorException {
    if (uniformMessage == null) {
      throw new WxErrorException("uniformMessage cannot be null");
    }
    try {
      String responseContent = this.service.post(UNIFORM_MSG_SEND_URL, uniformMessage.toJson());
      JsonObject jsonObject = GsonParser.parse(responseContent);
      if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public JsonObject createUpdatableMessageActivityId() throws WxErrorException {
    try {
      final String responseContent = this.service.get(ACTIVITY_ID_CREATE_URL, null);
      return GsonParser.parse(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void setUpdatableMsg(WxMaUpdatableMsg msg) throws WxErrorException {
    if (msg == null) {
      throw new WxErrorException("msg cannot be null");
    }
    try {
      this.service.post(UPDATABLE_MSG_SEND_URL, WxMaGsonBuilder.create().toJson(msg));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaBaseResponse setChatToolMessage(WxMaChatToolMessageRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(this.service, SET_CHAT_TOOL_MESSAGE_URL, request, WxMaBaseResponse.class);
  }
}
