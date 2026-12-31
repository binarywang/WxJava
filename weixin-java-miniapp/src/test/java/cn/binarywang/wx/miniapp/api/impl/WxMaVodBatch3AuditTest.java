package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaVodService;
import cn.binarywang.wx.miniapp.bean.vod.*;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序微短剧（#38~#52）离线审计单测.
 */
public class WxMaVodBatch3AuditTest {

  @Test
  @SuppressWarnings("unchecked")
  public void shouldHandleAll15VodApisWithValidationMaskingAndSerialization() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    RequestHttp requestHttp = mock(RequestHttp.class);
    when(requestHttp.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(maService.getRequestHttp()).thenReturn(requestHttp);

    when(maService.post(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String body = inv.getArgument(1);
      uriRef.set(url);
      bodyRef.set(body);
      if (body != null && body.contains("trigger_sanitize")) {
        throw new WxErrorException("VOD异常 access_token=tok_vod_secret");
      }
      return respRef.get();
    });
    when(maService.execute(any(RequestExecutor.class), anyString(), any(File.class))).thenAnswer(inv -> {
      String url = inv.getArgument(1);
      File file = inv.getArgument(2);
      uriRef.set(url);
      if (file.getName().contains("trigger_sanitize")) {
        throw new WxErrorException("上传异常 access_token=tok_vod_upload_secret");
      }
      if (url.endsWith("/wxa/sec/vod/singlefileupload")) {
        return WxMaVodSingleFileUploadResult.fromJson("{\"errcode\":0,\"media_id\":555}");
      }
      return WxMaVodUploadPartResult.fromJson("{\"errcode\":0,\"etag\":\"etag_01\"}");
    });

    WxMaVodService vod = new WxMaVodServiceImpl(maService);

    // #38~#40 剧目提审、查询、列表（含缺 errcode 防 NPE 与嵌套 Serializable）
    respRef.set("{\"drama_id\":11}");
    assertEquals(vod.auditDrama(WxMaVodAuditDramaRequest.builder().name("短剧1").build()), Integer.valueOf(11));
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/auditdrama"));

    respRef.set("{\"drama_info\":{\"drama_id\":11,\"name\":\"短剧1\",\"audit_detail\":{\"status\":1},\"media_list\":[{\"media_id\":22}]}}");
    WxMaVodDramaInfo drama = vod.getDrama(WxMaVodGetDramaRequest.builder().dramaId(11).build());
    assertEquals(drama.getDramaId(), Integer.valueOf(11));
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/getdrama"));
    assertTrue(drama.getAuditDetail() instanceof Serializable);
    assertTrue(drama.getMediaList().get(0) instanceof Serializable);

    respRef.set("{\"drama_info_list\":[{\"drama_id\":11}]}");
    assertEquals(vod.listDrama(WxMaVodListDramaRequest.builder().offset(0).limit(10).build()).size(), 1);
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/listdramas"));

    // #41~#42 CDN 日志与用量（含 url 脱敏与 CdnLogInfo/DataItem Serializable）
    respRef.set("{\"errcode\":0,\"total_count\":1,\"domestic_cdn_logs\":[{\"name\":\"log1\",\"url\":\"https://cdn.example/secret_log_sig\"}]}");
    WxMaVodGetCdnLogResponse cdnLogs = vod.getCdnLogs(WxMaVodGetCdnLogRequest.builder().startTime(1L).endTime(2L).build());
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/getcdnlogs"));
    assertFalse(cdnLogs.toString().contains("secret_log_sig"));
    assertTrue(cdnLogs.getDomesticCdnLogs().get(0) instanceof Serializable);

    respRef.set("{\"errcode\":0,\"data_interval\":3600,\"item_list\":[{\"value\":100,\"time\":1700000000}]}");
    WxMaVodGetCdnUsageResponse cdnUsage = vod.getCdnUsageData(WxMaVodGetCdnUsageRequest.builder().startTime(1L).endTime(2L).build());
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/getcdnusagedata"));
    assertTrue(cdnUsage.getItemList().get(0) instanceof Serializable);

    // #43~#48 上传全链路（applyUpload, uploadPart, commitUpload, getTask, pullUpload, uploadSingleFile）
    respRef.set("{\"errcode\":0,\"upload_id\":\"up_secret_id_99\"}");
    WxMaVodApplyUploadResponse applyRes = vod.applyUpload(WxMaVodApplyUploadRequest.builder().mediaName("ep1").mediaType("MP4").build());
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/applyupload"));
    assertEquals(applyRes.getUploadId(), "up_secret_id_99");
    assertFalse(applyRes.toString().contains("up_secret_id_99"));

    WxMaVodUploadPartResult partRes = vod.uploadPart(new File("ep1.mp4"), "up_secret_id_99", 1, 1);
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/uploadpart"));
    assertEquals(partRes.getEtag(), "etag_01");

    respRef.set("{\"errcode\":0,\"media_id\":555}");
    assertEquals(vod.commitUpload(WxMaVodCommitUploadRequest.builder().uploadId("up_secret_id_99").build()).getMediaId(), Integer.valueOf(555));
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/commitupload"));

    respRef.set("{\"errcode\":0,\"task_info\":{\"task_type\":1,\"status\":2,\"media_id\":555}}");
    WxMaVodGetTaskResponse taskRes = vod.getTask(WxMaVodGetTaskRequest.builder().taskId(100).build());
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/gettask"));
    assertTrue(taskRes.getTaskInfo() instanceof Serializable);

    WxMaVodPullUploadRequest pullReq = WxMaVodPullUploadRequest.builder()
      .mediaName("ep1").mediaUrl("https://src.example/secret_src.mp4").coverUrl("https://src.example/secret_cov.jpg").build();
    assertFalse(pullReq.toString().contains("secret_src.mp4"));
    assertFalse(pullReq.toString().contains("secret_cov.jpg"));
    respRef.set("{\"errcode\":0,\"task_id\":101}");
    assertNotNull(vod.pullUpload(pullReq));
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/pullupload"));

    assertEquals(vod.uploadSingleFile(new File("ep1.mp4"), "ep1", "MP4").getMediaId(), Integer.valueOf(555));
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/singlefileupload"));

    // #49~#52 媒资删除、详情、播放链接、列表 + 临时播放链接脱敏 & Serializable 往返
    respRef.set("{\"errcode\":0}");
    assertTrue(vod.deleteMedia(WxMaVodDeleteMediaRequest.builder().mediaId(555).build()));
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/deletemedia"));

    respRef.set("{\"errcode\":0,\"media_info\":{\"media_id\":555,\"original_url\":\"https://vod/secret_orig\","
      + "\"mp4_url\":\"https://vod/secret_mp4\",\"hls_url\":\"https://vod/secret_hls\",\"audit_detail\":{\"status\":3}}}");
    WxMaVodMediaInfo mediaInfo = vod.getMedia(WxMaVodGetMediaRequest.builder().mediaId(555).build());
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/getmedia"));
    assertFalse(mediaInfo.toString().contains("secret_orig"));
    assertFalse(mediaInfo.toString().contains("secret_mp4"));
    assertFalse(mediaInfo.toString().contains("secret_hls"));
    assertTrue(mediaInfo.getAuditDetail() instanceof Serializable);

    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(mediaInfo);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      WxMaVodMediaInfo decoded = (WxMaVodMediaInfo) ois.readObject();
      assertEquals(decoded.getAuditDetail().getStatus(), Integer.valueOf(3));
    }

    respRef.set("{\"errcode\":0,\"media_info\":{\"media_id\":555,\"mp4_url\":\"https://vod/secret_play_mp4\",\"hls_url\":\"https://vod/secret_play_hls\"}}");
    WxMaVodMediaPlaybackInfo playback = vod.getMediaLink(WxMaVodGetMediaLinkRequest.builder().mediaId(555).t(1700000000L).build());
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/getmedialink"));
    assertFalse(playback.toString().contains("secret_play_mp4"));
    assertFalse(playback.toString().contains("secret_play_hls"));

    respRef.set("{\"media_info_list\":[{\"media_id\":555}]}");
    assertEquals(vod.listMedia(WxMaVodListMediaRequest.builder().offset(0).limit(10).build()).size(), 1);
    assertTrue(uriRef.get().endsWith("/wxa/sec/vod/listmedia"));

    // 空参拒斥与异常脱敏
    expectThrows(WxErrorException.class, () -> vod.auditDrama(null));
    expectThrows(WxErrorException.class, () -> vod.getDrama(null));
    expectThrows(WxErrorException.class, () -> vod.listDrama(null));
    expectThrows(WxErrorException.class, () -> vod.getCdnLogs(null));
    expectThrows(WxErrorException.class, () -> vod.getCdnUsageData(null));
    expectThrows(WxErrorException.class, () -> vod.applyUpload(null));
    expectThrows(WxErrorException.class, () -> vod.commitUpload(null));
    expectThrows(WxErrorException.class, () -> vod.getTask(null));
    expectThrows(WxErrorException.class, () -> vod.pullUpload(null));
    expectThrows(WxErrorException.class, () -> vod.deleteMedia(null));
    expectThrows(WxErrorException.class, () -> vod.getMedia(null));
    expectThrows(WxErrorException.class, () -> vod.getMediaLink(null));
    expectThrows(WxErrorException.class, () -> vod.listMedia(null));
    expectThrows(WxErrorException.class, () -> vod.uploadSingleFile(null, "n", "MP4"));
    expectThrows(WxErrorException.class, () -> vod.uploadSingleFile(new File("a.mp4"), " ", "MP4"));
    expectThrows(WxErrorException.class, () -> vod.uploadPart(new File("a.mp4"), " ", 1, 1));

    WxErrorException vodErr = expectThrows(WxErrorException.class,
      () -> vod.auditDrama(WxMaVodAuditDramaRequest.builder().name("trigger_sanitize").build()));
    assertFalse(vodErr.getMessage().contains("tok_vod_secret"));
    WxErrorException upErr = expectThrows(WxErrorException.class,
      () -> vod.uploadSingleFile(new File("trigger_sanitize.mp4"), "n", "MP4"));
    assertFalse(upErr.getMessage().contains("tok_vod_upload_secret"));

    WxMaServiceHttpClientImpl sensitiveCheck = new WxMaServiceHttpClientImpl();
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/sec/vod/getmedialink?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/sec/vod/getcdnlogs?access_token=t"));
  }
}
