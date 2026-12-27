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

public class WxMaNovelChapterTest {

  @Test
  public void createChapterUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/createchapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"chapter_id\":\"FAKE_CHAPTER\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelCreateChapterResponse result = novel.createChapter(WxMaNovelCreateChapterRequest.builder().bookId("FAKE_BOOK")
      .chapter(WxMaNovelChapterContent.builder().chapterTitle("示例章节").content("示例正文")
        .seq(2200000000L).originalId("FAKE_ORIGINAL").build()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter\":{\"chapter_title\":\"示例章节\",\"content\":\"示例正文\",\"seq\":2200000000,"
        + "\"original_id\":\"FAKE_ORIGINAL\"}}"));
    assertEquals(result.getChapterId(), "FAKE_CHAPTER");
  }

  @Test
  public void batchCreateChapterReadsExampleKeyUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/batchcreatechapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"chapter_id_list\":[\"FAKE_CHAPTER\"]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelBatchCreateChapterResponse result = novel.batchCreateChapter(WxMaNovelBatchCreateChapterRequest.builder().bookId("FAKE_BOOK").chapterList(
      Collections.singletonList(WxMaNovelChapterContent.builder().chapterTitle("示例章节").content("示例正文").build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_list\":[{\"chapter_title\":\"示例章节\",\"content\":\"示例正文\"}]}"));
    assertEquals(result.getChapterIdList(), Collections.singletonList("FAKE_CHAPTER"));
  }

  @Test
  public void batchCreateChapterReadsSchemaKeyUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/batchcreatechapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"chapter_id\":[\"FAKE_CHAPTER\"],\"conflict_original_id_list\":[\"FAKE_CONFLICT\"]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelBatchCreateChapterResponse result = novel.batchCreateChapter(WxMaNovelBatchCreateChapterRequest.builder().bookId("FAKE_BOOK").chapterList(
      Collections.singletonList(WxMaNovelChapterContent.builder().chapterTitle("示例章节").content("示例正文").build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_list\":[{\"chapter_title\":\"示例章节\",\"content\":\"示例正文\"}]}"));
    assertEquals(result.getChapterIdList(), Collections.singletonList("FAKE_CHAPTER"));
    assertEquals(result.getConflictOriginalIdList(), Collections.singletonList("FAKE_CONFLICT"));
  }

  @Test
  public void deleteChapterUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/deletechapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.deleteChapter(WxMaNovelDeleteChapterRequest.builder().bookId("FAKE_BOOK").chapterId("FAKE_CHAPTER").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_id\":\"FAKE_CHAPTER\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void replaceChapterUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/replacechapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"new_chapter_id\":\"FAKE_NEW\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelReplaceChapterResponse result = novel.replaceChapter(WxMaNovelReplaceChapterRequest.builder().bookId("FAKE_BOOK").chapterId("FAKE_CHAPTER")
      .newChapterTitle("新标题").newContent("新正文").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_id\":\"FAKE_CHAPTER\",\"new_chapter_title\":\"新标题\",\"new_content\":\"新正文\"}"));
    assertEquals(result.getNewChapterId(), "FAKE_NEW");
  }

  @Test
  public void listChapterUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/listchapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total_cnt\":1,\"chapter_list\":[{\"chapter_id\":\"FAKE_CHAPTER\","
        + "\"chapter_title\":\"示例章节\",\"create_time\":2200000000,\"volume_index\":-1,\"seq\":2200000001}]}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelListChapterResponse result = novel.listChapter(WxMaNovelListChapterRequest.builder().bookId("FAKE_BOOK").needEditedData(true)
      .limit(10).offset(0).volumeIndex(1).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"need_edited_data\":true,\"limit\":10,\"offset\":0,\"volume_index\":1}"));
    assertEquals(result.getTotalCnt(), Long.valueOf(1));
    assertEquals(result.getChapterList().get(0).getCreateTime(), Long.valueOf(2200000000L));
    assertEquals(result.getChapterList().get(0).getVolumeIndex(), Integer.valueOf(-1));
    assertEquals(result.getChapterList().get(0).getSeq(), Long.valueOf(2200000001L));
  }

  @Test
  public void getChapterUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/getchapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"chapter\":{\"book_id\":\"FAKE_BOOK\",\"chapter_id\":\"FAKE_CHAPTER\","
        + "\"content\":\"示例正文\",\"audit_info\":{\"audit_status\":3}}}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelGetChapterResponse result = novel.getChapter(WxMaNovelGetChapterRequest.builder().bookId("FAKE_BOOK").chapterId("FAKE_CHAPTER").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_id\":\"FAKE_CHAPTER\"}"));
    assertEquals(result.getChapter().getContent(), "示例正文");
    assertEquals(result.getChapter().getBookId(), "FAKE_BOOK");
    assertEquals(result.getChapter().getAuditInfo().getAuditStatus(), Integer.valueOf(3));
  }

  @Test
  public void reorderChapterUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/reorderchapter";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.reorderChapter(WxMaNovelReorderChapterRequest.builder().bookId("FAKE_BOOK").chapterId("FAKE_CHAPTER")
      .targetChapterId("FAKE_TARGET").operation(3).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_id\":\"FAKE_CHAPTER\",\"target_chapter_id\":\"FAKE_TARGET\",\"operation\":3}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void updateChapterSeqUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/book/updatechapterseq";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.updateChapterSeq(WxMaNovelUpdateChapterSeqRequest.builder().bookId("FAKE_BOOK").chapterSeqList(
      Collections.singletonList(WxMaNovelChapterSeq.builder().chapterId("FAKE_CHAPTER").seq(2200000010L).build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\",\"chapter_seq_list\":[{\"chapter_id\":\"FAKE_CHAPTER\",\"seq\":2200000010}]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
