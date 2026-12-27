package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaVodService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaDramaOperationsTest {
  private static final String DRAMA_ID = "32000000001234567890";
  private static final WxMaDramaIdentity DRAMA = WxMaDramaIdentity.builder().srcAppid("FAKE_APP").dramaId(DRAMA_ID).build();

  @Test
  public void playOriginalVideoUsesOpenApiString() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/setplayerdramarecmdswitch";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.setPlayerDramaRecommendationSwitch(2002, false);
    assertPosted(service, url,
      "{\"entry_type\":2002,\"switch_status\":\"false\"}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void placementSwitchUsesBoolean() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/setplayerdramarecmdswitch";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.setPlayerDramaRecommendationSwitch(1, true);
    assertPosted(service, url,
      "{\"entry_type\":1,\"switch_status\":true}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void setsAllFlushDrama() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developersetflushdrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.setFlushDrama(Collections.singletonList(
          WxMaDramaNamedItem.builder().srcAppid("FAKE_APP").dramaId(DRAMA_ID).dramaName("示例剧目").build()));
    assertPosted(service, url,
      "{\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\",\"drama_name\":\"示例剧目\"}]}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void emptyFlushDramaListClearsConfiguration() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developersetflushdrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.setFlushDrama(Collections.emptyList());
    assertPosted(service, url,
      "{\"list\":[]}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void setsRecommendedDramaForAPlacement() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developersetrecmddrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.setRecommendedDrama(WxMaDramaRecommendRequest.builder()
          .entryType(2).srcAppid("FAKE_APP").dramaId(DRAMA_ID).list(Collections.singletonList(DRAMA)).build());
    assertPosted(service, url,
      "{\"entry_type\":2,\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\","
        + "\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\"}]}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void publishesUsingSecondPrecision() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developerpublishdrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.publishDrama(Collections.singletonList(
          WxMaDramaPublishItem.builder().srcAppid("FAKE_APP").dramaId(DRAMA_ID)
            .dramaName("示例剧目").publishTime(2200000000L).build()));
    assertPosted(service, url,
      "{\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\",\"drama_name\":\"示例剧目\","
        + "\"publish_time\":2200000000}]}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void listsPublishedDrama() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developergetpublisheddrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\","
        + "\"publish_time\":2200000000}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaDramaPublishedListResponse result = vod.getPublishedDrama();
    assertPosted(service, url,
      "{}");
    assertEquals(result.getList().get(0).getDramaId(), DRAMA_ID);
    assertEquals(result.getList().get(0).getPublishTime(), Long.valueOf(2200000000L));
  }

  @Test
  public void setsMonetizationAndMembership() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developersetiaadrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.setDramaMonetization(Collections.singletonList(
          WxMaDramaMonetizationItem.builder().srcAppid("FAKE_APP").dramaId(DRAMA_ID).iaaType(3).vipFlag(2).build()));
    assertPosted(service, url,
      "{\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\",\"iaa_type\":3,\"vip_flag\":2}]}");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void queriesMonetizationAndMembership() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/developergetiaadrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\","
        + "\"iaa_type\":3,\"vip_flag\":2}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaDramaMonetizationListResponse result = vod.getDramaMonetization(Collections.singletonList(DRAMA));
    assertPosted(service, url,
      "{\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\"}]}");
    assertEquals(result.getList().get(0).getIaaType(), Integer.valueOf(3));
    assertEquals(result.getList().get(0).getVipFlag(), Integer.valueOf(2));
  }

  @Test
  public void queriesPromotionPlanStatus() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/batchprocessdramapromotion";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\",\"status\":1}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaDramaPromotionResponse result = vod.batchProcessDramaPromotion(2, Collections.singletonList(DRAMA));
    assertPosted(service, url,
      "{\"action_type\":2,\"list\":[{\"src_appid\":\"FAKE_APP\",\"drama_id\":\"32000000001234567890\"}]}");
    assertEquals(result.getList().get(0).getDramaId(), DRAMA_ID);
    assertEquals(result.getList().get(0).getStatus(), Integer.valueOf(1));
  }

  @Test
  public void filtersFinderEvents() throws Exception {
    String url = "https://api.weixin.qq.com/wxadrama/getfinderevent";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"finder_event_list\":[{\"src_appid\":\"FAKE_APP\","
        + "\"drama_id\":\"32000000001234567890\",\"encrypted_event_id\":\"FAKE_EVENT\",\"event_name\":\"推广活动\","
        + "\"event_url\":\"https://example.test/event\"}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaDramaFinderEventResponse result = vod.getFinderEvent(Collections.singletonList("FAKE_EVENT"));
    assertPosted(service, url,
      "{\"event_id_list\":[\"FAKE_EVENT\"]}");
    WxMaDramaFinderEvent event = result.getFinderEventList().get(0);
    assertEquals(event.getEncryptedEventId(), "FAKE_EVENT");
    assertEquals(event.getEventName(), "推广活动");
    assertEquals(event.getEventUrl(), "https://example.test/event");
    assertEquals(event.getSrcAppid(), "FAKE_APP");
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void legacyVodImplementationUsesCompatibilityDefault() throws Exception {
    WxMaVodService legacyService = mock(WxMaVodService.class, CALLS_REAL_METHODS);
    legacyService.getPublishedDrama();
  }

  private void assertPosted(WxMaService service, String url, String expectedBody) throws WxErrorException {
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(expectedBody));
  }
}
