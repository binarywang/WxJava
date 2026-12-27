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

public class WxMaNovelPreviewTest {

  @Test
  public void setPreviewSettingUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/business/novelreader/setpreviewsetting";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.setPreviewSetting(WxMaNovelPreviewSetting.builder().bookId("FAKE_BOOK").defaultWords(240)
      .chapterSetting(Collections.singletonList(WxMaNovelPreviewChapterSetting.builder().chapterIndex(1).words(123).build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"setting\":{\"book_id\":\"FAKE_BOOK\",\"default_words\":240,\"chapter_setting\":[{\"chapter_index\":1,"
        + "\"words\":123}]}}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void getPreviewSettingUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/business/novelreader/getpreviewsetting";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"setting\":{\"book_id\":\"FAKE_BOOK\",\"default_words\":240,"
        + "\"chapter_setting\":[{\"chapter_index\":1,\"words\":123}]}}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaNovelPreviewSettingResponse result = novel.getPreviewSetting("FAKE_BOOK");
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"book_id\":\"FAKE_BOOK\"}"));
    assertEquals(result.getSetting().getDefaultWords(), Integer.valueOf(240));
    assertEquals(result.getSetting().getChapterSetting().get(0).getChapterIndex(), Integer.valueOf(1));
    assertEquals(result.getSetting().getChapterSetting().get(0).getWords(), Integer.valueOf(123));
  }

  @Test
  public void setRecommendedNovelUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/business/novelreader/setrecmdnovel";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.setRecommendedNovel(WxMaNovelRecommendedNovelRequest.builder().recmdType(1).bookIdList(Collections.singletonList("FAKE_BOOK")).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"recmd_type\":1,\"book_id_list\":[\"FAKE_BOOK\"]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void clearsRecommendedNovelUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/business/novelreader/setrecmdnovel";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaNovelService novel = new WxMaNovelServiceImpl(service);
    WxMaBaseResponse result = novel.setRecommendedNovel(WxMaNovelRecommendedNovelRequest.builder().recmdType(2).bookIdList(Collections.emptyList()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"recmd_type\":2,\"book_id_list\":[]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
