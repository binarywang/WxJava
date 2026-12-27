package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaWeDocService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.*;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class WxCpDocSmartSheetGroupChatTest {
  private static final String ROOT = "https://api.test/cgi-bin/wedoc/smartsheet/";
  private WxCpService cp;
  private WxCpOaWeDocServiceImpl docs;

  @BeforeMethod
  public void init() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    docs = new WxCpOaWeDocServiceImpl(cp);
  }

  private void expect(String path, String body, String result) throws WxErrorException {
    when(cp.post(eq(ROOT + path), anyString())).thenAnswer(call -> {
      assertThat(GsonParser.parse(call.<String>getArgument(1))).isEqualTo(GsonParser.parse(body));
      return result;
    });
  }

  @Test
  public void list() throws WxErrorException {
    expect("groupchat/list", "{\"docid\":\"d\",\"cursor\":\"c\",\"limit\":10}",
      "{\"errcode\":0,\"has_more\":true,\"next_cursor\":\"next\",\"chat_id_list\":[\"g\"]}");
    WxCpDocSmartSheetGroupChatResult result = docs.smartSheetListGroupChats(
      new WxCpDocSmartSheetGroupChatRequest().setDocId("d").setCursor("c").setLimit(10));
    assertThat(result.getHasMore()).isTrue();
    assertThat(result.getNextCursor()).isEqualTo("next");
    assertThat(result.getChatIdList()).containsExactly("g");
  }

  @Test
  public void get() throws WxErrorException {
    expect("groupchat/get", "{\"docid\":\"d\",\"chat_id\":\"g\"}",
      "{\"errcode\":0,\"name\":\"group\",\"owner\":\"u1\",\"user_list\":[\"u1\",\"u2\"]}");
    WxCpDocSmartSheetGroupChatResult result = docs.smartSheetGetGroupChat(
      new WxCpDocSmartSheetGroupChatRequest().setDocId("d").setChatId("g"));
    assertThat(result.getName()).isEqualTo("group");
    assertThat(result.getOwner()).isEqualTo("u1");
    assertThat(result.getUserList()).containsExactly("u1", "u2");
  }

  @Test
  public void update() throws WxErrorException {
    expect("groupchat/update", "{\"docid\":\"d\",\"chat_id\":\"g\",\"owner\":\"u2\","
      + "\"add_user_list\":[\"u3\"],\"del_user_list\":[\"u1\"]}", "{\"errcode\":0}");
    WxCpDocSmartSheetGroupChatRequest request = new WxCpDocSmartSheetGroupChatRequest()
      .setDocId("d").setChatId("g").setOwner("u2").setAddUserList(singletonList("u3"))
      .setDelUserList(singletonList("u1"));
    assertThat(docs.smartSheetUpdateGroupChat(request).success()).isTrue();
  }

  @Test
  public void keepsGroupChatsOptionalForCustomImplementations() throws Exception {
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetListGroupChats", WxCpDocSmartSheetGroupChatRequest.class).isDefault()).isTrue();
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetGetGroupChat", WxCpDocSmartSheetGroupChatRequest.class).isDefault()).isTrue();
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetUpdateGroupChat", WxCpDocSmartSheetGroupChatRequest.class).isDefault()).isTrue();
  }
}
