package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpDataCubeService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.datacube.WxDataCubePublishedContent;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxMpPublishedContentTest {
  private WxMpService mp;
  private WxMpDataCubeService cube;
  private Date date;

  @BeforeMethod
  public void init() throws Exception {
    mp = mock(WxMpService.class);
    cube = new WxMpDataCubeServiceImpl(mp);
    date = new SimpleDateFormat("yyyy-MM-dd").parse("2026-01-01");
  }

  private void respond(String resource, String endDate, String response) throws WxErrorException {
    when(mp.post(any(WxMpApiUrl.class), anyString())).thenAnswer(call -> {
      WxMpApiUrl url = call.getArgument(0);
      assertEquals(url.getUrl(null), "https://api.weixin.qq.com/datacube/" + resource);
      assertEquals(GsonParser.parse(call.<String>getArgument(1)),
        GsonParser.parse("{\"begin_date\":\"2026-01-01\",\"end_date\":\"" + endDate + "\"}"));
      return response;
    });
  }

  @Test
  public void dailyReadRetainsSourceBreakdown() throws Exception {
    respond("getarticleread", "2026-01-01", "{\"list\":[{\"ref_date\":\"2026-01-01\",\"msgid\":\"100_2\","
      + "\"detail\":{\"read_user\":5000000000,\"read_user_source\":[{\"user_count\":7,\"scene_desc\":\"搜索\"}]}}],"
      + "\"is_delay\":true}");
    WxDataCubePublishedContent result = cube.getArticleRead(date);
    assertTrue(result.getIsDelay());
    WxDataCubePublishedContent.Item article = result.getList().get(0);
    assertEquals(article.getMsgId(), "100_2");
    assertEquals(article.getDetail().getReadUser(), Long.valueOf(5000000000L));
    assertEquals(article.getDetail().getReadUserSource().get(0).getSceneDesc(), "搜索");
    assertEquals(article.getDetail().getReadUserSource().get(0).getUserCount(), Long.valueOf(7));
  }

  @Test
  public void dailyShareAcceptsStringDelayFlag() throws Exception {
    respond("getarticleshare", "2026-01-01",
      "{\"list\":[{\"msgid\":\"100_2\",\"detail\":{\"share_user\":19}}],\"is_delay\":\"false\"}");
    WxDataCubePublishedContent result = cube.getArticleShare(date);
    assertFalse(result.getIsDelay());
    assertEquals(result.getList().get(0).getDetail().getShareUser(), Long.valueOf(19));
  }

  @Test
  public void summaryUsesDateRangeAndSupportsEmptyDays() throws Exception {
    respond("getbizsummary", "2026-01-30", "{\"list\":[{\"ref_date\":\"2026-01-02\","
      + "\"detail\":{\"send_page_count\":4,\"redirect_ori_page_user\":8}}],\"is_delay\":false}");
    Date end = new SimpleDateFormat("yyyy-MM-dd").parse("2026-01-30");
    WxDataCubePublishedContent.Metrics metrics = cube.getBizSummary(date, end).getList().get(0).getDetail();
    assertEquals(metrics.getSendPageCount(), Long.valueOf(4));
    assertEquals(metrics.getRedirectOriPageUser(), Long.valueOf(8));
    reset(mp);
    respond("getbizsummary", "2026-01-01", "{\"list\":[],\"is_delay\":true}");
    assertTrue(cube.getBizSummary(date, date).getList().isEmpty());
  }

  @Test
  public void articleDetailsPreserveMultipleStatDatesMoneyAndRatios() throws Exception {
    respond("getarticletotaldetail", "2026-01-01", "{\"list\":[{\"msgid\":\"100_2\",\"publish_type\":0,"
      + "\"title\":\"标题\",\"content_url\":\"https://example.org/test\",\"detail_list\":["
      + "{\"stat_date\":\"2026-01-01\",\"praise_money\":123,\"read_delivery_rate\":0.125,"
      + "\"read_avg_activetime\":2.25,\"read_jump_position\":[{\"position\":2,\"rate\":0.25}]},"
      + "{\"stat_date\":\"2026-01-02\"}]}],\"is_delay\":false}");
    WxDataCubePublishedContent.Item article = cube.getArticleTotalDetail(date).getList().get(0);
    assertEquals(article.getTitle(), "标题");
    assertEquals(article.getDetailList().get(1).getStatDate(), "2026-01-02");
    WxDataCubePublishedContent.Metrics first = article.getDetailList().get(0);
    assertEquals(first.getPraiseMoney(), Long.valueOf(123));
    assertEquals(first.getReadDeliveryRate(), Double.valueOf(0.125));
    assertEquals(first.getReadAvgActiveTime(), Double.valueOf(2.25));
    assertEquals(first.getReadJumpPosition().get(0).getRate(), Double.valueOf(0.25));
    assertNull(article.getDetailList().get(1).getPraiseMoney());
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void propagatesWeChatErrors() throws Exception {
    when(mp.post(any(WxMpApiUrl.class), anyString())).thenThrow(new WxErrorException("test"));
    cube.getArticleRead(date);
  }
}
