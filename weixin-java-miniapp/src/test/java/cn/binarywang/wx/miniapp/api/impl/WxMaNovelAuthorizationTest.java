package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaNovelService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.novel.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaNovelAuthorizationTest {

  @Test
  public void addBookAuthUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/addbookauth";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"results\":[{\"errcode\":0},{\"errcode\":10140001,\"errmsg\":\"invalid\"}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelBookAuthBatchResponse result = novel.addBookAuth(Collections.singletonList(WxMaNovelBookGrant.builder().bookId("FAKE_BOOK")
      .granteeAppid("FAKE_GRANTEE").expireTime(2147483646L).build()));
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"books\":[{\"grantee_appid\":\"FAKE_GRANTEE\",\"expire_time\":2147483646,\"book_id\":\"FAKE_BOOK\"}]}"));
    assertEquals(result.getResults().get(1).getErrcode(), Integer.valueOf(10140001));
  }

  @Test
  public void queryBookAuthUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/querybookauth";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"results\":[{\"grantee_appid\":\"FAKE_GRANTEE\",\"expire_time\":2147483646,"
        + "\"book_id\":\"FAKE_BOOK\",\"grantor_appid\":\"FAKE_GRANTOR\"}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelQueryBookAuthResponse result = novel.queryBookAuth(WxMaNovelQueryBookAuthRequest.builder().type(1).count(20).offset(0).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"type\":1,\"count\":20,\"offset\":0}"));
    assertEquals(result.getResults().get(0).getBookId(), "FAKE_BOOK");
    assertEquals(result.getResults().get(0).getExpireTime(), Long.valueOf(2147483646L));
  }

  @Test
  public void queryBookAuthWithCountUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/querybookauth";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"sum\":3,\"results\":[{\"grantee_appid\":\"FAKE_GRANTEE\","
        + "\"expire_time\":2147483646,\"book_id\":\"FAKE_BOOK\",\"grantor_appid\":\"FAKE_GRANTOR\",\"sum\":3}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelQueryBookAuthResponse result = novel.queryBookAuth(WxMaNovelQueryBookAuthRequest.builder().type(0).count(20).offset(0).isSum(true).bookId("FAKE_BOOK").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"type\":0,\"count\":20,\"offset\":0,\"is_sum\":true,\"book_id\":\"FAKE_BOOK\"}"));
    assertEquals(result.getSum(), Long.valueOf(3));
    assertEquals(result.getResults().get(0).getSum(), Long.valueOf(3));
  }

  @Test
  public void deleteBookAuthUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/delbookauth";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.deleteBookAuth(WxMaNovelDeleteBookAuthRequest.builder().bookId("FAKE_BOOK").granteeAppid("FAKE_GRANTEE").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"grantee_appid\":\"FAKE_GRANTEE\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void addBookAuthByAppidUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/addbookauthbyappid";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"results\":[{\"errcode\":0,\"errmsg\":\"ok\"}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelBookAuthBatchResponse result = novel.addBookAuthByAppid(Collections.singletonList(WxMaNovelAccountGrant.builder().granteeAppid("FAKE_GRANTEE").expireTime(2147483646L).build()));
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"infos\":[{\"grantee_appid\":\"FAKE_GRANTEE\",\"expire_time\":2147483646}]}"));
    assertEquals(result.getResults().get(0).getErrmsg(), "ok");
  }

  @Test
  public void queryAccountGrantsUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/querybookauthv2";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"appid_results\":[{\"grantee_appid\":\"FAKE_GRANTEE\","
        + "\"expire_time\":2147483646,\"grantor_appid\":\"FAKE_GRANTOR\"}],\"next_cursor\":\"FAKE_NEXT\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelQueryBookAuthV2Response result = novel.queryBookAuthV2(WxMaNovelQueryBookAuthV2Request.builder().type(0).count(20).cursor("FAKE_CURSOR").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"type\":0,\"count\":20,\"cursor\":\"FAKE_CURSOR\"}"));
    assertEquals(result.getAppidResults().get(0).getGranteeAppid(), "FAKE_GRANTEE");
    assertEquals(result.getNextCursor(), "FAKE_NEXT");
  }

  @Test
  public void queryBookGrantsUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/querybookauthv2";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"book_results\":[{\"grantee_appid\":\"FAKE_GRANTEE\",\"expire_time\":2147483646,"
        + "\"book_id\":\"FAKE_BOOK\",\"grantor_appid\":\"FAKE_GRANTOR\"}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelQueryBookAuthV2Response result = novel.queryBookAuthV2(WxMaNovelQueryBookAuthV2Request.builder().type(1).bookIds(Collections.singletonList("FAKE_BOOK")).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"type\":1,\"book_ids\":[\"FAKE_BOOK\"]}"));
    assertEquals(result.getBookResults().get(0).getBookId(), "FAKE_BOOK");
  }

  @Test
  public void deleteBookAuthByAppidUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/delbookauthbyappid";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.deleteBookAuthByAppid("FAKE_GRANTEE");
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"grantee_appid\":\"FAKE_GRANTEE\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
