package me.chanjar.weixin.cp.bean.message;

import com.google.gson.JsonObject;

/** 普通消息和互联企业消息中结构相同的内容。 */
final class MessageContentJson {
  private MessageContentJson() {
  }

  static JsonObject text(String content) {
    JsonObject json = new JsonObject();
    json.addProperty("content", content);
    return json;
  }

  static JsonObject textCard(String title, String description, String url, String buttonText) {
    JsonObject json = new JsonObject();
    json.addProperty("title", title);
    json.addProperty("description", description);
    json.addProperty("url", url);
    json.addProperty("btntxt", buttonText);
    return json;
  }

  static JsonObject media(String mediaId) {
    JsonObject json = new JsonObject();
    json.addProperty("media_id", mediaId);
    return json;
  }
}
