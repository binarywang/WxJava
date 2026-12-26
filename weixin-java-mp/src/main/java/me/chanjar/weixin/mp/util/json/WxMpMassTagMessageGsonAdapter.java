package me.chanjar.weixin.mp.util.json;

import com.google.gson.*;

import me.chanjar.weixin.mp.bean.WxMpMassTagMessage;

import java.lang.reflect.Type;

/**
 * 群发消息json转换适配器.
 *
 * @author chanjarster
 */
public class WxMpMassTagMessageGsonAdapter implements JsonSerializer<WxMpMassTagMessage> {

  @Override
  public JsonElement serialize(WxMpMassTagMessage message, Type typeOfSrc, JsonSerializationContext context) {
    JsonObject messageJson = new JsonObject();

    JsonObject filter = new JsonObject();
    if (message.isSendAll() || null == message.getTagId()) {
      filter.addProperty("is_to_all", true);
    } else {
      filter.addProperty("is_to_all", false);
      filter.addProperty("tag_id", message.getTagId());
    }
    messageJson.add("filter", filter);

    MassMessageJson.addContent(messageJson, message.getMsgType(), message.getContent(), message.getMediaId(),
      message.getMediaIds(), message.isSendIgnoreReprint(), message.getClientMsgId());
    return messageJson;
  }

}
