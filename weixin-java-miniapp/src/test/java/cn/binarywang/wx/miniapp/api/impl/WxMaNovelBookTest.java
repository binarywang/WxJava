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

public class WxMaNovelBookTest {

  @Test
  public void createBookUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/createbook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"book_id\":\"FAKE_BOOK\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelCreateBookResponse result = novel.createBook(WxMaNovelCreateBookRequest.builder()
      .title("示例作品").author("示例作者").intro("简介").coverMediaId("FAKE_MEDIA")
      .firstCategoryId(10001).secondCategoryId(10002).thirdCategoryId(10003).completeStatus(1)
      .chapterOrderMethod(1).keywordList(Collections.singletonList("题材")).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"title\":\"示例作品\",\"author\":\"示例作者\",\"intro\":\"简介\",\"cover_media_id\":\"FAKE_MEDIA\","
        + "\"first_category_id\":10001,\"second_category_id\":10002,\"third_category_id\":10003,\"complete_status\":1,"
        + "\"chapter_order_method\":1,\"keyword_list\":[\"题材\"]}"));
    assertEquals(result.getBookId(), "FAKE_BOOK");
  }

  @Test
  public void updateBookUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/updatebook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.updateBook(WxMaNovelUpdateBookRequest.builder().bookId("FAKE_BOOK").needVolume(true)
      .volumeList(Collections.singletonList(WxMaNovelVolume.builder().volumeTitle("第一卷").startIndex(0).endIndex(5).build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"need_volume\":true,\"volume_list\":[{\"volume_title\":\"第一卷\",\"start_index\":0,"
        + "\"end_index\":5}]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void deleteBookUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/deletebook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.deleteBook("FAKE_BOOK");
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void listBookUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/listbook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"last_id\":2921020570379436048,\"total_cnt\":1,\"book_list\":[{\"title\":\"示例作品\","
        + "\"book_id\":\"FAKE_BOOK\",\"create_time\":2200000000,\"total_word_cnt\":1234}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelListBookResponse result = novel.listBook(WxMaNovelListBookRequest.builder().lastId(2921020570379436032L).limit(50).needEditedData(true).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"last_id\":2921020570379436032,\"limit\":50,\"need_edited_data\":true}"));
    assertEquals(result.getLastId(), Long.valueOf(2921020570379436048L));
    assertEquals(result.getTotalCnt(), Long.valueOf(1));
    assertEquals(result.getBookList().get(0).getTitle(), "示例作品");
    assertEquals(result.getBookList().get(0).getCreateTime(), Long.valueOf(2200000000L));
  }

  @Test
  public void getBookAcceptsObjectUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/getbook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"book\":{\"title\":\"示例作品\",\"book_id\":\"FAKE_BOOK\","
        + "\"audit_info\":{\"audit_status\":3,\"audit_time\":2200000000}}}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelGetBookResponse result = novel.getBook(WxMaNovelGetBookRequest.builder().bookId("FAKE_BOOK").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\"}"));
    assertEquals(result.getBook().get(0).getAuditInfo().getAuditTime(), Long.valueOf(2200000000L));
  }

  @Test
  public void getBookAcceptsArrayUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/getbook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"book\":[{\"book_id\":\"FAKE_BOOK\",\"volume_list\":[{\"volume_title\":\"第一卷\","
        + "\"start_index\":0,\"end_index\":4}]}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelGetBookResponse result = novel.getBook(WxMaNovelGetBookRequest.builder().originalId("FAKE_ORIGINAL").needEditedData(true).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"original_id\":\"FAKE_ORIGINAL\",\"need_edited_data\":true}"));
    assertEquals(result.getBook().get(0).getVolumeList().get(0).getEndIndex(), Integer.valueOf(4));
  }

  @Test
  public void auditBookUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/auditbook";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.auditBook("FAKE_BOOK");
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
