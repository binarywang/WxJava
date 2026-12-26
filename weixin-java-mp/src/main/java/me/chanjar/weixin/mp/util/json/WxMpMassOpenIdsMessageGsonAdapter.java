package me.chanjar.weixin.mp.util.json;

import com.google.gson.*;

import me.chanjar.weixin.mp.bean.WxMpMassOpenIdsMessage;

import java.lang.reflect.Type;

/**
 * @author someone
 */
public class WxMpMassOpenIdsMessageGsonAdapter implements JsonSerializer<WxMpMassOpenIdsMessage> {

  @Override
  public JsonElement serialize(WxMpMassOpenIdsMessage message, Type typeOfSrc, JsonSerializationContext context) {
    JsonObject messageJson = new JsonObject();

    JsonArray toUsers = new JsonArray();
    for (String openId : message.getToUsers()) {
      toUsers.add(new JsonPrimitive(openId));
    }
    messageJson.add("touser", toUsers);

    MassMessageJson.addContent(messageJson, message.getMsgType(), message.getContent(), message.getMediaId(),
      message.getMediaIds(), message.isSendIgnoreReprint(), message.getClientMsgId());
    return messageJson;
  }

  public static void main(String[] args) {

  }
}
