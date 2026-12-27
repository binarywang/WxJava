package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.expectThrows;

import com.binarywang.wxjava.store.bean.compass.shop.v2.CompassShopDateRangeParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.CompassShopDimensionsParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopLiveAnalysisResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopLiveDetailResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopLiveInsightResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopMediaInsightParam;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopVideoAnalysisResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopVideoDetailResponse;
import com.binarywang.wxjava.store.bean.compass.shop.v2.ShopVideoInsightResponse;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreCompassMediaV2Test extends WxStoreJsonRequestTestSupport {
  private static final String BASE = "/channels/ec/compass/shop/";
  private static final String DATES = "\"begin_date\":\"20261124\",\"end_date\":\"20261129\"";

  @Test
  public void shouldGetLiveAnalysisWithTypedAccountAndMetrics() throws WxErrorException {
    response = "{\"errcode\":0,\"dimension_list\":[{\"axis\":[{\"dim\":\"DIM_SELF_LIVE_ACCOUNT\",\"dim_value\":\"account\"}],"
      + "\"metric\":{\"live_cnt\":\"2\",\"average_online_uv\":\"15.5\",\"refund_ratio\":\"0.12\"},"
      + "\"account_info\":{\"account_id\":\"offline-finder\",\"nickname\":\"昵称\","
      + "\"head_img_url\":\"https://example.org/live.png\",\"account_type\":1,\"industry\":\"美妆\"}}]}";

    ShopLiveAnalysisResponse.Row result = service.getCompassShopService()
      .getLiveAnalysis(dimensions("DIM_SELF_LIVE_ACCOUNT")).getDimensionList().get(0);

    verifyPost(BASE + "live/analysis/get_v2", "{" + DATES + ",\"dimensions\":[\"DIM_SELF_LIVE_ACCOUNT\"]}");
    assertEquals(result.getAxis().get(0).getDimValue(), "account");
    assertEquals(result.getMetric().getLiveCnt(), "2");
    assertEquals(result.getMetric().getAverageOnlineUv(), "15.5");
    assertEquals(result.getMetric().getRefundRatio(), "0.12");
    assertEquals(result.getAccountInfo().getAccountId(), "offline-finder");
    assertEquals(result.getAccountInfo().getIndustry(), "美妆");
    assertEquals(result.getAccountInfo().getAccountType(), Integer.valueOf(1));
  }

  @Test
  public void shouldGetLiveRoomDetailAndWatchMetrics() throws WxErrorException {
    response = "{\"errcode\":0,\"dimension_list\":[{\"axis\":[],"
      + "\"metric\":{\"avg_watch_seconds\":\"12.50\",\"gmv_per_thousand_watch\":\"5800\",\"refund_gmv\":\"-10\"},"
      + "\"live_info\":{\"live_title\":\"标题\",\"start_time\":1716537600,\"end_time\":1716537900,"
      + "\"live_id\":\"offline-live\",\"head_url\":\"https://example.org/head.png\",\"live_status\":2}}]}";

    ShopLiveDetailResponse.Row result = service.getCompassShopService()
      .getLiveDetail(dimensions("DIM_TALENT_LIVE_ROOM")).getDimensionList().get(0);

    verifyPost(BASE + "live/detail", "{" + DATES + ",\"dimensions\":[\"DIM_TALENT_LIVE_ROOM\"]}");
    assertEquals(result.getLiveInfo().getLiveId(), "offline-live");
    assertEquals(result.getLiveInfo().getStartTime(), Long.valueOf(1716537600L));
    assertEquals(result.getLiveInfo().getEndTime(), Long.valueOf(1716537900L));
    assertEquals(result.getLiveInfo().getLiveStatus(), Integer.valueOf(2));
    assertEquals(result.getMetric().getAvgWatchSeconds(), "12.50");
    assertEquals(result.getMetric().getGmvPerThousandWatch(), "5800");
    assertEquals(result.getMetric().getRefundGmv(), "-10");
  }

  @Test
  public void shouldReadLiveInsightAndUseStringCategoryExample() throws WxErrorException {
    response = "{\"errcode\":0,\"list\":[{\"rank_no\":1,\"metric\":{\"watch_heat_index\":\"51-55\","
      + "\"pay_heat_index\":\"81-85\"},\"live_info\":{\"object_id\":\"offline-object\","
      + "\"start_time\":1716537600,\"finder_username\":\"offline-finder\"}}]}";
    ShopMediaInsightParam param = dates(new ShopMediaInsightParam());
    param.setCategoryId("1511623042521344001");
    param.setSaleType(2);

    ShopLiveInsightResponse.Entry result = service.getCompassShopService().getLiveInsight(param).getList().get(0);

    verifyPost(BASE + "live/insight", "{" + DATES + ",\"cat_id\":\"1511623042521344001\",\"sale_type\":2}");
    assertEquals(result.getRankNo(), Integer.valueOf(1));
    assertEquals(result.getLiveInfo().getObjectId(), "offline-object");
    assertEquals(result.getLiveInfo().getFinderUsername(), "offline-finder");
    assertEquals(result.getMetric().getPayHeatIndex(), "81-85");
  }

  @Test
  public void shouldGetVideoAnalysisAndAccount() throws WxErrorException {
    response = "{\"errcode\":0,\"dimension_list\":[{\"axis\":[],"
      + "\"metric\":{\"feed_publish_cnt\":\"2\",\"feed_comment_cnt\":\"22\","
      + "\"product_expose_cnt\":\"120\",\"refund_rate\":\"3.2\"},"
      + "\"account_info\":{\"account_id\":\"offline-finder\",\"account_type\":2,\"industry\":\"服装\"}}]}";

    ShopVideoAnalysisResponse.Row result = service.getCompassShopService()
      .getVideoAnalysis(dimensions("DIM_TALENT_VIDEO_ACCOUNT")).getDimensionList().get(0);

    verifyPost(BASE + "video/analysis", "{" + DATES + ",\"dimensions\":[\"DIM_TALENT_VIDEO_ACCOUNT\"]}");
    assertEquals(result.getAccountInfo().getAccountType(), Integer.valueOf(2));
    assertEquals(result.getMetric().getFeedPublishCnt(), "2");
    assertEquals(result.getMetric().getFeedCommentCnt(), "22");
    assertEquals(result.getMetric().getProductExposeCnt(), "120");
    assertEquals(result.getMetric().getRefundRate(), "3.2");
  }

  @Test
  public void shouldGetVideoDetailAndPreserveExactStringRatios() throws WxErrorException {
    response = "{\"errcode\":0,\"dimension_list\":[{\"axis\":[],"
      + "\"metric\":{\"expose_click_rate\":\"0.1250\",\"click_pay_rate\":\"0.04\",\"gpm\":\"9800\"},"
      + "\"video_info\":{\"video_id\":\"offline-video\",\"video_title\":\"标题\",\"video_status\":1}}]}";

    ShopVideoDetailResponse.Row result = service.getCompassShopService()
      .getVideoDetail(dimensions("DIM_SELF_VIDEO")).getDimensionList().get(0);

    verifyPost(BASE + "video/detail", "{" + DATES + ",\"dimensions\":[\"DIM_SELF_VIDEO\"]}");
    assertEquals(result.getVideoInfo().getVideoId(), "offline-video");
    assertEquals(result.getVideoInfo().getVideoStatus(), Integer.valueOf(1));
    assertEquals(result.getMetric().getExposeClickRate(), "0.1250");
    assertEquals(result.getMetric().getClickPayRate(), "0.04");
    assertEquals(result.getMetric().getGpm(), "9800");
  }

  @Test
  public void shouldReadVideoInsightAndAcceptDocumentedCategoryPath() throws WxErrorException {
    response = "{\"errcode\":0,\"list\":[{\"rank_no\":1,\"metric\":{\"watch_heat_index\":\"61-65\"},"
      + "\"video_info\":{\"feed_id\":\"offline-video\",\"feed_title\":\"标题\",\"publish_time\":1716537600}}]}";
    ShopMediaInsightParam param = dates(new ShopMediaInsightParam());
    param.setCategoryIdPath(Arrays.asList(10000183L, 10000184L, 6935L));
    param.setSaleType(1);
    param.setLimit(5);
    param.setOffset(0L);

    ShopVideoInsightResponse.Entry result = service.getCompassShopService().getVideoInsight(param).getList().get(0);

    verifyPost(BASE + "video/insight",
      "{" + DATES + ",\"cat_id\":[10000183,10000184,6935],\"sale_type\":1,\"limit\":5,\"offset\":0}");
    assertEquals(result.getVideoInfo().getFeedId(), "offline-video");
    assertEquals(result.getVideoInfo().getPublishTime(), Long.valueOf(1716537600L));
    assertEquals(result.getMetric().getWatchHeatIndex(), "61-65");

    param.setCategoryId("offline-category");
    expectThrows(IllegalArgumentException.class, () -> service.getCompassShopService().getVideoInsight(param));
  }

  private static CompassShopDimensionsParam dimensions(String name) {
    CompassShopDimensionsParam param = dates(new CompassShopDimensionsParam());
    param.setDimensions(Collections.singletonList(name));
    return param;
  }

  private static <T extends CompassShopDateRangeParam> T dates(T param) {
    param.setBeginDate("20261124");
    param.setEndDate("20261129");
    return param;
  }
}
