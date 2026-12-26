package me.chanjar.weixin.mp.util.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.api.WxConsts.MassMsgType;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/** 按标签和按 OpenID 群发共用的消息内容，接收范围由各自适配器写入。 */
final class MassMessageJson {
  private MassMessageJson() {
  }

  static void addContent(JsonObject json, String type, String content, String mediaId, List<String> mediaIds,
                         boolean ignoreReprint, String clientMsgId) {
    if (MassMsgType.TEXT.equals(type)) {
      JsonObject text = new JsonObject();
      text.addProperty("content", content);
      json.add(type, text);
    } else if (MassMsgType.IMAGE.equals(type) && mediaIds != null && !mediaIds.isEmpty()) {
      JsonObject images = new JsonObject();
      JsonArray ids = new JsonArray();
      mediaIds.forEach(ids::add);
      images.add("media_ids", ids);
      json.add(MassMsgType.IMAGES, images);
    } else if (MassMsgType.IMAGE.equals(type) || MassMsgType.MPNEWS.equals(type)
      || MassMsgType.VOICE.equals(type) || MassMsgType.MPVIDEO.equals(type)) {
      JsonObject media = new JsonObject();
      media.addProperty("media_id", mediaId);
      json.add(type, media);
    }
    json.addProperty("msgtype", type);
    json.addProperty("send_ignore_reprint", ignoreReprint ? 1 : 0);
    if (StringUtils.isNotEmpty(clientMsgId)) {
      json.addProperty("clientmsgid", clientMsgId);
    }
  }
}
