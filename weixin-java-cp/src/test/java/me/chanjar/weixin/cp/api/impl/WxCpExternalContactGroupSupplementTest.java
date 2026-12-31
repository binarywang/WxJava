package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Arrays;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.external.WxCpGroupJoinWayInfo;
import me.chanjar.weixin.cp.bean.external.WxCpGroupJoinWayResult;
import me.chanjar.weixin.cp.bean.external.WxCpGroupRoomTemplateListResult;
import me.chanjar.weixin.cp.bean.external.WxCpNewExternalUserIdList;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpExternalContactGroupSupplementTest {
  private WxCpService cp;
  private WxCpExternalContactServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpExternalContactServiceImpl(cp);
  }

  @Test
  public void shouldSupportMarkSourceAndRoomTemplateIdInJoinWay() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/add_join_way"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"config_id\":\"CFG_1\"}");
    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_join_way"), any(JsonObject.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"join_way\":{\"config_id\":\"CFG_1\",\"scene\":2,"
        + "\"mark_source\":false,\"room_template_id\":101,\"chat_id_list\":[\"c1\"]}}");
    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/update_join_way"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpGroupJoinWayInfo info = new WxCpGroupJoinWayInfo();
    WxCpGroupJoinWayInfo.JoinWay joinWay = new WxCpGroupJoinWayInfo.JoinWay();
    joinWay.setScene(2);
    joinWay.setChatIdList(Arrays.asList("c1"));
    joinWay.setMarkSource(false);
    joinWay.setRoomTemplateId(101L);
    info.setJoinWay(joinWay);

    WxCpGroupJoinWayResult addRes = service.addJoinWay(info);
    assertEquals(addRes.getConfigId(), "CFG_1");

    ArgumentCaptor<String> addCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/externalcontact/groupchat/add_join_way"), addCaptor.capture());
    JsonObject sent = GsonParser.parse(addCaptor.getValue());
    assertFalse(sent.get("mark_source").getAsBoolean());
    assertEquals(sent.get("room_template_id").getAsLong(), 101L);

    WxCpGroupJoinWayInfo got = service.getJoinWay("CFG_1");
    assertFalse(got.getJoinWay().getMarkSource());
    assertEquals(got.getJoinWay().getRoomTemplateId(), Long.valueOf(101L));

    joinWay.setConfigId("CFG_1");
    WxCpBaseResp updateRes = service.updateJoinWay(info);
    assertTrue(updateRes.success());
  }

  @Test
  public void shouldGetRoomTemplateList() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_room_template_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"NEXT_1\",\"room_template_list\":["
        + "{\"room_template_id\":1,\"name\":\"销售客服群模板\",\"create_time\":1772505490},"
        + "{\"room_template_id\":2,\"name\":\"售后服务群模板\",\"create_time\":1772605490}]}");

    WxCpGroupRoomTemplateListResult result = service.getRoomTemplateList("", 100);
    assertTrue(result.success());
    assertEquals(result.getNextCursor(), "NEXT_1");
    assertEquals(result.getRoomTemplateList().size(), 2);
    assertEquals(result.getRoomTemplateList().get(0).getRoomTemplateId(), Long.valueOf(1L));
    assertEquals(result.getRoomTemplateList().get(0).getName(), "销售客服群模板");
    assertEquals(result.getRoomTemplateList().get(0).getCreateTime(), Long.valueOf(1772505490L));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_room_template_list"),
      captor.capture());
    JsonObject req = GsonParser.parse(captor.getValue());
    assertEquals(req.get("cursor").getAsString(), "");
    assertEquals(req.get("limit").getAsInt(), 100);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidLimitOnGetRoomTemplateList() throws Exception {
    service.getRoomTemplateList("", 101);
  }

  @Test
  public void shouldSanitizeRoomTemplateException() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_room_template_list"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("secret-cursor").build()));
    try {
      service.getRoomTemplateList("c", 10);
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-cursor"));
    }
  }

  @Test
  public void shouldGetGroupChatNewExternalUserIdAndSanitize() throws Exception {
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/get_new_external_userid"));
    assertTrue(BaseWxCpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/groupchat/get_new_external_userid"));

    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_new_external_userid"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"items\":["
        + "{\"external_userid\":\"OLD_EXT_1\",\"new_external_userid\":\"NEW_EXT_1\"}]}");

    WxCpNewExternalUserIdList res = service.getGroupChatNewExternalUserId(
      "wr_chat_1", new String[]{"OLD_EXT_1"});
    assertTrue(res.success());
    assertEquals(res.getItems().size(), 1);
    assertEquals(res.getItems().get(0).getExternalUserId(), "OLD_EXT_1");
    assertEquals(res.getItems().get(0).getNewExternalUserId(), "NEW_EXT_1");
    assertFalse(res.toString().contains("OLD_EXT_1"));
    assertFalse(res.getItems().get(0).toString().contains("NEW_EXT_1"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_new_external_userid"),
      captor.capture());
    JsonObject req = GsonParser.parse(captor.getValue());
    assertEquals(req.get("chat_id").getAsString(), "wr_chat_1");
    assertEquals(req.getAsJsonArray("external_userid_list").get(0).getAsString(), "OLD_EXT_1");

    when(cp.post(eq("https://api.test/cgi-bin/externalcontact/groupchat/get_new_external_userid"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("SECRET_EXT_ID").build()));
    try {
      service.getGroupChatNewExternalUserId("wr_chat_1", new String[]{"OLD_EXT_2"});
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("SECRET_EXT_ID"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankChatIdInGroupChatNewExternalUserId() throws Exception {
    service.getGroupChatNewExternalUserId(" ", new String[]{"OLD_EXT_1"});
  }
}
