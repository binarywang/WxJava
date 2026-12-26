package me.chanjar.weixin.mp.util.json;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.bean.WxMpMassOpenIdsMessage;
import me.chanjar.weixin.mp.bean.WxMpMassTagMessage;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Arrays;

import static org.testng.Assert.*;

public class WxMpMassMessageJsonTest {
  @DataProvider
  public Object[][] payloads() {
    return new Object[][]{
      {"text", "text", "{\"content\":\"测试\"}"},
      {"image", "image", "{\"media_id\":\"m1\"}"},
      {"image", "images", "{\"media_ids\":[\"m1\",\"m2\"]}"},
      {"mpnews", "mpnews", "{\"media_id\":\"m1\"}"},
      {"mpvideo", "mpvideo", "{\"media_id\":\"m1\"}"},
      {"voice", "voice", "{\"media_id\":\"m1\"}"}
    };
  }

  @Test(dataProvider = "payloads")
  public void testRecipientAndContent(String type, String key, String body) {
    WxMpMassOpenIdsMessage users = new WxMpMassOpenIdsMessage();
    WxMpMassTagMessage tag = new WxMpMassTagMessage();
    users.addUser("user");
    tag.setTagId(7L);
    users.setMsgType(type);
    tag.setMsgType(type);
    users.setMediaId("m1");
    tag.setMediaId("m1");
    users.setContent("测试");
    tag.setContent("测试");
    if ("images".equals(key)) {
      users.setMediaIds(Arrays.asList("m1", "m2"));
      tag.setMediaIds(users.getMediaIds());
    }
    JsonObject byUser = GsonParser.parse(users.toJson());
    JsonObject byTag = GsonParser.parse(tag.toJson());
    assertEquals(byUser.remove("touser").toString(), "[\"user\"]");
    assertEquals(byTag.remove("filter"), GsonParser.parse("{\"is_to_all\":false,\"tag_id\":7}"));
    assertEquals(byUser, byTag);
    assertEquals(byUser.get(key), GsonParser.parse(body));
    assertEquals(byUser.get("msgtype").getAsString(), type);
    assertEquals(byUser.get("send_ignore_reprint").getAsInt(), 0);
    assertFalse(byUser.has("clientmsgid"));
  }

  @Test
  public void testSendAllAndClientId() {
    WxMpMassTagMessage tag = new WxMpMassTagMessage();
    tag.setSendAll(true);
    tag.setMsgType("text");
    tag.setSendIgnoreReprint(true);
    tag.setClientMsgId("id");
    JsonObject json = GsonParser.parse(tag.toJson());
    assertEquals(json.get("filter"), GsonParser.parse("{\"is_to_all\":true}"));
    assertEquals(json.get("send_ignore_reprint").getAsInt(), 1);
    assertEquals(json.get("clientmsgid").getAsString(), "id");
  }
}
