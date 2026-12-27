package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaVodService;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaVodCopyrightAuthorizationTest {

  @Test
  public void authorizeCopyrightMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/authorizecopyright";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"result\":[{\"drama_id\":10001,\"errcode\":0,\"errmsg\":\"ok\"},{\"drama_id\":10002,"
        + "\"errcode\":1001,\"errmsg\":\"partial error\"}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodDramaAuthorizationResultResponse result = vod.authorizeCopyright(WxMaVodAuthorizeCopyrightRequest.builder()
        .authorizationType(1).authorizedSubjectCertNo("FAKE_CERT").dramaIds(Arrays.asList(10001L, 10002L))
        .expireTime(2200005000L).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorization_type\":1,\"authorized_subject_cert_no\":\"FAKE_CERT\",\"drama_ids\":[10001,10002],"
        + "\"expire_time\":2200005000}"));
    assertEquals(result.getResult().size(), 2);
    assertEquals(result.getResult().get(0).getDramaId(), Long.valueOf(10001L));
    assertEquals(result.getResult().get(1).getErrcode(), Integer.valueOf(1001));
    assertEquals(result.getResult().get(1).getErrmsg(), "partial error");
  }

  @Test
  public void deauthorizeCopyrightMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/deauthorizecopyright";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"result\":[{\"drama_id\":10001,\"errcode\":0,\"errmsg\":\"ok\"}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodDramaAuthorizationResultResponse result = vod.deauthorizeCopyright(WxMaVodDeauthorizeCopyrightRequest.builder()
        .authorizationType(2).authorizedAppid("FAKE_TO").dramaIds(Collections.singletonList(10001L)).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorization_type\":2,\"authorized_appid\":\"FAKE_TO\",\"drama_ids\":[10001]}"));
    assertEquals(result.getResult().get(0).getDramaId(), Long.valueOf(10001L));
  }

  @Test
  public void getCopyrightAuthorizationListMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/getcopyrightauthorizationlist";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":1,\"list\":[{\"authorizer_appid\":\"FAKE_FROM\","
        + "\"authorization_type\":1,\"authorized_subject_cert_no\":\"FAKE_CERT\",\"drama_id\":10001,"
        + "\"authorized_time\":2200000000,\"expire_time\":2200005000}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodCopyrightAuthorizationListResponse result = vod.getCopyrightAuthorizationList(WxMaVodGetCopyrightAuthorizationListRequest.builder()
        .authorizationType(1).authorizedSubjectCertNo("FAKE_CERT").dramaId(10001L).offset(0).limit(2).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorization_type\":1,\"authorized_subject_cert_no\":\"FAKE_CERT\",\"drama_id\":10001,\"offset\":0,\"limit\":2}"));
    assertEquals(result.getTotalCount(), Long.valueOf(1));
    WxMaVodCopyrightAuthorizationListResponse.Authorization item = result.getList().get(0);
    assertEquals(item.getAuthorizerAppid(), "FAKE_FROM");
    assertEquals(item.getAuthorizationType(), Integer.valueOf(1));
    assertEquals(item.getAuthorizedSubjectCertNo(), "FAKE_CERT");
    assertEquals(item.getDramaId(), Long.valueOf(10001L));
    assertEquals(item.getAuthorizedTime(), Long.valueOf(2200000000L));
    assertEquals(item.getExpireTime(), Long.valueOf(2200005000L));
  }

  @Test
  public void getCopyrightAuthorizedListMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/getcopyrightauthorizedlist";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total_count\":1,\"list\":[{\"authorizer_appid\":\"FAKE_FROM\","
        + "\"authorization_type\":2,\"authorized_appid\":\"FAKE_TO\",\"drama_id\":10001,\"expire_time\":0}]}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodCopyrightAuthorizationListResponse result = vod.getCopyrightAuthorizedList(WxMaVodGetCopyrightAuthorizedListRequest.builder()
        .authorizerAppid("FAKE_FROM").offset(0).limit(2).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"authorizer_appid\":\"FAKE_FROM\",\"offset\":0,\"limit\":2}"));
    assertEquals(result.getTotalCount(), Long.valueOf(1));
    assertEquals(result.getList().get(0).getAuthorizedAppid(), "FAKE_TO");
    assertEquals(result.getList().get(0).getExpireTime(), Long.valueOf(0L));
  }
}
