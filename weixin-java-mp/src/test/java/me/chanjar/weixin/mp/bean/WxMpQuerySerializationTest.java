package me.chanjar.weixin.mp.bean;

import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxMpQuerySerializationTest {
  @Test
  public void testUserListChanges() {
    WxMpUserQuery query = new WxMpUserQuery();
    assertEquals(query.toJsonString(), "{\"user_list\":[]}");
    query.add("first").add("second", "en");
    assertEquals(query.toJsonString(), "{\"user_list\":[{\"openid\":\"first\",\"lang\":\"zh_CN\"},"
      + "{\"openid\":\"second\",\"lang\":\"en\"}]}");
    query.setQueryParamList(null);
    assertEquals(query.toJsonString(), "{}");
  }

  @Test
  public void testShakeDefaultsAndEscaping() {
    WxMpShakeQuery query = new WxMpShakeQuery();
    assertEquals(query.toJsonString(), "{\"need_poi\":0}");
    query.setTicket("a\"<&");
    query.setNeedPoi(1);
    String json = query.toJsonString();
    assertTrue(json.contains("\"ticket\":\"a\\\"\\u003c\\u0026\""));
    assertTrue(json.contains("\"need_poi\":1"));
  }
}
