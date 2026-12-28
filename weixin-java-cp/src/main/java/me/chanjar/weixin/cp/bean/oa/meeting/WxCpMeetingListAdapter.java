package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;

import java.lang.reflect.Type;
import java.util.List;

/** 仅用于会议接口的单对象与数组两种响应格式。 */
class WxCpMeetingListAdapter implements JsonDeserializer<List<?>> {
  @Override
  public List<?> deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
    if (json.isJsonObject()) {
      JsonArray array = new JsonArray();
      array.add(json);
      return context.deserialize(array, type);
    }
    return context.deserialize(json, type);
  }
}
