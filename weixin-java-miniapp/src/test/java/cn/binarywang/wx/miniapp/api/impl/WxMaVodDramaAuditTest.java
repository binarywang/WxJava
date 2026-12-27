package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaVodService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaVodDramaAuditTest {

  @Test
  public void submitReplaceMediasMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/submitreplacedramamedias";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.submitReplaceMedias(WxMaVodSubmitReplaceMediasRequest.builder().dramaId(10001L)
        .replaceMediaList(Collections.singletonList(
          WxMaVodSubmitReplaceMediasRequest.MediaReplacement.builder().oldMedia(20001L).newMedia(20021L).build()))
        .build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":10001,\"replace_media_list\":[{\"old\":20001,\"new\":20021}]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void replaceDramaMediaMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/replacedramamedia";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.replaceDramaMedia(WxMaVodReplaceDramaMediaRequest.builder()
        .dramaId(10001L).oldMediaId(20001L).newMediaId(20021L).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":10001,\"old_media_id\":20001,\"new_media_id\":20021}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void submitModifyDramaBasicInfoMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/modifydramabasicinfo";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaBaseResponse result = vod.submitModifyDramaBasicInfo(WxMaVodSubmitModifyDramaBasicInfoRequest.builder()
        .dramaId(10001L).name("合成剧目").description("新简介").qualificationType(1).registrationNumber("V_FAKE")
        .actorList(WxMaVodSubmitModifyDramaBasicInfoRequest.ActorList.builder().actor(Collections.singletonList(
          WxMaVodSubmitModifyDramaBasicInfoRequest.Actor.builder().name("示例演员").role("角色")
            .photoMaterialId("FAKE_PORTRAIT").profile("简介").build())).build())
        .producer("示例制作方").copyright(WxMaVodSubmitModifyDramaBasicInfoRequest.Copyright.builder()
          .copyrightRole(1).applyForCopyrightProtection(1).copyrightVerification("1")
          .proofOfProduction(Collections.singletonList("FAKE_PROOF")).build()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":10001,\"name\":\"合成剧目\",\"description\":\"新简介\",\"qualification_type\":1,"
        + "\"registration_number\":\"V_FAKE\",\"actor_list\":{\"actor\":[{\"name\":\"示例演员\",\"role\":\"角色\","
        + "\"photo_material_id\":\"FAKE_PORTRAIT\",\"profile\":\"简介\"}]},\"producer\":\"示例制作方\","
        + "\"copyright\":{\"copyright_role\":1,\"apply_for_copyright_protection\":1,\"copyright_verification\":\"1\","
        + "\"proof_of_production\":[\"FAKE_PROOF\"]}}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void getDramaLatestAuditInfoMapsRequestAndResponse() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/vod/getdramalatestauditinfo";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"audit_detail\":{\"status\":3,\"create_time\":2200000000,\"audit_time\":2200000050}}");
    WxMaVodService vod = new WxMaVodServiceImpl(service);
    WxMaVodGetDramaLatestAuditInfoResponse result = vod.getDramaLatestAuditInfo(WxMaVodGetDramaLatestAuditInfoRequest.builder()
        .dramaId(10001L).auditType(2).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"drama_id\":10001,\"audit_type\":2}"));
    assertEquals(result.getAuditDetail().getStatus(), Integer.valueOf(3));
    assertEquals(result.getAuditDetail().getCreateTime(), Long.valueOf(2200000000L));
    assertEquals(result.getAuditDetail().getAuditTime(), Long.valueOf(2200000050L));
  }
}
