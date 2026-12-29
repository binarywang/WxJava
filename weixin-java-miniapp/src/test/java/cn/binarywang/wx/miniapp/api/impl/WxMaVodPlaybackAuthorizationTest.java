package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaVodService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class WxMaVodPlaybackAuthorizationTest {

  @Test
  public void getAuthorizedObjectsMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/getauthorizedobjects";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":1,\"objects\":[{\"drama_id\":10001,"
        + "\"authorizer_appid\":\"FAKE_FROM\",\"authorized_time\":2200000000,\"authz_expire_time\":0}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodAuthorizationObjectsResponse result = vod.getAuthorizedObjects(WxMaVodGetAuthorizedObjectsRequest.builder()
        .authorizerAppid("FAKE_FROM").offset(0).limit(100).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorizer_appid\":\"FAKE_FROM\",\"offset\":0,\"limit\":100}"));
    assertEquals(result.getTotalCount(), Long.valueOf(1));
    WxMaVodAuthorizationObjectsResponse.AuthorizationInfo item = result.getObjects().get(0);
    assertEquals(item.getDramaId(), Long.valueOf(10001L));
    assertEquals(item.getAuthorizerAppid(), "FAKE_FROM");
    assertEquals(item.getAuthorizedTime(), Long.valueOf(2200000000L));
    assertEquals(item.getAuthzExpireTime(), Long.valueOf(0L));
  }

  @Test
  public void authorizeDramaMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/authorizedrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"result\":[{\"drama_id\":100200,\"errcode\":0},"
        + "{\"drama_id\":100205,\"errcode\":1,\"errmsg\":\"获取剧目100205失败！\"}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodAuthorizeDramaRequest request = WxMaVodAuthorizeDramaRequest.builder()
      .dramaIds(Arrays.asList(100200L, 100205L))
      .authorizedAppid("FAKE_TO")
      .authzExpireTime(0L)
      .build();
    WxMaVodDramaAuthorizationResultResponse result = vod.authorizeDrama(request);
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":[100200,100205],\"authorized_appid\":\"FAKE_TO\",\"authz_expire_time\":0}"));
    assertEquals(result.getResult().size(), 2);
    assertEquals(result.getResult().get(0).getDramaId(), Long.valueOf(100200L));
    assertEquals(result.getResult().get(1).getErrcode(), Integer.valueOf(1));
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
    assertFalse(request.toString().contains("FAKE_TO"));
  }

  @Test
  public void deauthorizeDramaMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/deauthorizedrama";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"result\":[{\"drama_id\":10001,\"errcode\":0,\"errmsg\":\"ok\"},{\"drama_id\":10002,"
        + "\"errcode\":1001,\"errmsg\":\"not authorized\"}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodDramaAuthorizationResultResponse result = vod.deauthorizeDrama(WxMaVodDeauthorizeDramaRequest.builder()
        .dramaIds(Arrays.asList(10001L, 10002L)).authorizedAppid("FAKE_TO").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":[10001,10002],\"authorized_appid\":\"FAKE_TO\"}"));
    assertEquals(result.getResult().size(), 2);
    assertEquals(result.getResult().get(0).getDramaId(), Long.valueOf(10001L));
    assertEquals(result.getResult().get(1).getErrcode(), Integer.valueOf(1001));
    assertEquals(result.getResult().get(1).getErrmsg(), "not authorized");
  }

  @Test
  public void getAuthorizeObjectsMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/getauthorizeobjects";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":3,\"objects\":[{\"drama_id\":10001,"
        + "\"authorized_appid\":\"FAKE_TO\",\"authorized_time\":2200000000,\"authz_expire_time\":2200005000}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodAuthorizationObjectsResponse result = vod.getAuthorizeObjects(WxMaVodGetAuthorizeObjectsRequest.builder()
        .dramaId(10001L).authorizedAppid("FAKE_TO").offset(2).limit(2).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":10001,\"authorized_appid\":\"FAKE_TO\",\"offset\":2,\"limit\":2}"));
    assertEquals(result.getTotalCount(), Long.valueOf(3L));
    assertEquals(result.getObjects().get(0).getAuthorizedAppid(), "FAKE_TO");
    assertEquals(result.getObjects().get(0).getAuthzExpireTime(), Long.valueOf(2200005000L));
  }

  @Test
  public void authorizeAppMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/authorizeapp";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.authorizeApp(WxMaVodAuthorizeAppRequest.builder()
        .authorizedAppid("FAKE_TO").authzExpireTime(2200005000L).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorized_appid\":\"FAKE_TO\",\"authz_expire_time\":2200005000}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void deauthorizeAppMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/deauthorizeapp";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.deauthorizeApp(WxMaVodDeauthorizeAppRequest.builder().authorizedAppid("FAKE_TO").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorized_appid\":\"FAKE_TO\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void getAuthorizeAppsMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/getauthorizeapps";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"objects\":[{\"authorized_appid\":\"FAKE_TO\",\"authorized_time\":2200000000,"
        + "\"authz_expire_time\":0}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodAuthorizationObjectsResponse result = vod.getAuthorizeApps();
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{}"));
    assertEquals(result.getObjects().size(), 1);
    assertEquals(result.getObjects().get(0).getAuthorizedAppid(), "FAKE_TO");
    assertEquals(result.getObjects().get(0).getAuthzExpireTime(), Long.valueOf(0L));
  }
}
