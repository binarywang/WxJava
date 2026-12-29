package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.search.WxMaSearchSubmitPagesRequest;
import com.google.gson.JsonObject;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** {@link WxMaSearchServiceImpl} 单元测试。 */
public class WxMaSearchServiceImplTest {

  private static final String SUBMIT_PAGES_URL =
      "https://api.weixin.qq.com/wxa/search/wxaapi_submitpages";

  @Test
  public void testSubmitPages() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(SUBMIT_PAGES_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"\"}");

    JsonObject extraInfo = new JsonObject();
    extraInfo.addProperty("department", "internal");

    WxMaSearchSubmitPagesRequest.PageData data =
        new WxMaSearchSubmitPagesRequest.PageData()
            .setType("wxsearch_cpdata")
            .setUpdate(1)
            .setContentId("c001")
            .setPageType(2)
            .setH5Url("https://example.com/item/1")
            .setTitle("示例页面标题")
            .setAbstractList(Collections.singletonList("示例摘要"))
            .setReferer("https://example.com")
            .setCoverImgUrl("https://example.com/cover.jpg")
            .setMainbody("页面正文内容")
            .setAuthor(
                new WxMaSearchSubmitPagesRequest.Author()
                    .setAuthorName("张医生")
                    .setAuthorTitle("主任医师")
                    .setAuthorPortrait("https://example.com/avatar.png"))
            .setVideo(
                Collections.singletonList(
                    new WxMaSearchSubmitPagesRequest.Video()
                        .setVideoTitle("科普视频")
                        .setVideoLength(120)
                        .setVideoImg("https://example.com/video.jpg")))
            .setTimePublish(1700000000L)
            .setTimeModify(1700000100L)
            .setExtraInfo(extraInfo);

    WxMaSearchSubmitPagesRequest request =
        new WxMaSearchSubmitPagesRequest()
            .setPages(
                Collections.singletonList(
                    new WxMaSearchSubmitPagesRequest.Page()
                        .setPath("pages/index/index")
                        .setQuery("id=1")
                        .setDataList(Collections.singletonList(data))));

    WxMaBaseResponse response = new WxMaSearchServiceImpl(service).submitPages(request);
    assertEquals(response.getErrcode().intValue(), 0);

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(SUBMIT_PAGES_URL), captor.capture());

    JsonObject sent = GsonParser.parse(captor.getValue());
    JsonObject page = sent.getAsJsonArray("pages").get(0).getAsJsonObject();
    assertEquals(page.get("path").getAsString(), "pages/index/index");
    assertEquals(page.get("query").getAsString(), "id=1");
    JsonObject sentData = page.getAsJsonArray("data_list").get(0).getAsJsonObject();
    assertEquals(sentData.get("@type").getAsString(), "wxsearch_cpdata");
    assertEquals(sentData.get("update").getAsInt(), 1);
    assertEquals(sentData.get("content_id").getAsString(), "c001");
    assertEquals(sentData.get("page_type").getAsInt(), 2);
    assertEquals(sentData.getAsJsonArray("abstract").get(0).getAsString(), "示例摘要");
    assertEquals(
        sentData.getAsJsonObject("author").get("author_name").getAsString(), "张医生");
    assertEquals(
        sentData.getAsJsonArray("video").get(0).getAsJsonObject().get("video_length").getAsInt(),
        120);
    assertEquals(
        sentData.getAsJsonObject("extra_info").get("department").getAsString(), "internal");
  }

  @Test
  public void testSubmitPagesError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(SUBMIT_PAGES_URL), anyString()))
        .thenReturn("{\"errcode\":47004,\"errmsg\":\"submit pages count more than each quota\"}");
    try {
      new WxMaSearchServiceImpl(service).submitPages(new WxMaSearchSubmitPagesRequest());
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 47004);
    }
  }

  @Test
  public void testServiceInstanceCached() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getSearchService(), service.getSearchService());
  }
}
