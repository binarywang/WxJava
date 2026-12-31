package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcAiCropResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcQrCodeResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcSuperResolutionResult;
import me.chanjar.weixin.common.bean.ocr.WxOcrIdCardResult;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.WxMpMassOpenIdsMessage;
import me.chanjar.weixin.mp.bean.WxMpMassPreviewMessage;
import me.chanjar.weixin.mp.bean.WxMpMassTagMessage;
import me.chanjar.weixin.mp.bean.WxMpMassVideo;
import me.chanjar.weixin.mp.bean.comment.WxMpCommentListVo;
import me.chanjar.weixin.mp.bean.draft.WxMpAddDraft;
import me.chanjar.weixin.mp.bean.material.WxMediaImgUploadResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterial;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNews;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialVideoInfoResult;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;
import me.chanjar.weixin.mp.bean.subscribe.WxMpSubscribeMessage;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.enums.AiLangType;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialDeleteOkhttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialNewsInfoOkhttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialUploadOkhttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialVideoInfoOkhttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.media.MediaImgUploadOkhttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.qrcode.QrCodeOkhttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.voice.VoiceUploadJoddHttpRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.voice.VoiceUploadOkhttpRequestExecutor;
import okhttp3.OkHttpClient;
import org.apache.commons.io.IOUtils;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import jodd.http.HttpConnectionProvider;
import jodd.http.ProxyInfo;
import jodd.http.net.SocketHttpConnectionProvider;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 公众号 88 项清零审计（P4-MP-AUDIT2）离线回归测试.
 */
public class WxMpCoreAudit2Test {
  private HttpServer server;
  private volatile String lastMethod;
  private volatile String lastQuery;
  private volatile String responseContentType = "application/json; charset=UTF-8";
  private volatile byte[] responseBytes = "{\"errcode\":0,\"errmsg\":\"ok\"}".getBytes(StandardCharsets.UTF_8);

  @AfterMethod(alwaysRun = true)
  public void stopServer() {
    if (this.server != null) {
      this.server.stop(0);
      this.server = null;
    }
  }

  private String startMockServer() throws IOException {
    this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    this.server.createContext("/", exchange -> {
      this.lastMethod = exchange.getRequestMethod();
      this.lastQuery = exchange.getRequestURI().getRawQuery();
      IOUtils.toByteArray(exchange.getRequestBody());
      exchange.getResponseHeaders().add("Content-Type", this.responseContentType);
      exchange.sendResponseHeaders(200, this.responseBytes.length);
      exchange.getResponseBody().write(this.responseBytes);
      exchange.close();
    });
    this.server.start();
    return "http://127.0.0.1:" + this.server.getAddress().getPort();
  }

  @Test
  public void testBaseQrcodeDraftPublishAndCommentContracts() throws Exception {
    WxMpServiceHttpClientImpl baseSvc = new WxMpServiceHttpClientImpl();
    expectThrows(IllegalArgumentException.class, () -> baseSvc.genShorten(" ", 100));
    expectThrows(IllegalArgumentException.class, () -> baseSvc.fetchShorten(""));
    expectThrows(IllegalArgumentException.class, () -> baseSvc.shortUrl(" "));
    expectThrows(IllegalArgumentException.class, () -> baseSvc.netCheck("", "DEFAULT"));
    expectThrows(IllegalArgumentException.class, () -> baseSvc.clearQuota(" "));

    WxMpService mockMp = mock(WxMpService.class);
    WxMpQrcodeServiceImpl qrService = new WxMpQrcodeServiceImpl(mockMp);
    expectThrows(IllegalArgumentException.class, () -> qrService.qrCodeCreateLastTicket(" "));
    expectThrows(IllegalArgumentException.class, () -> qrService.qrCodePicture(null));
    expectThrows(IllegalArgumentException.class, () -> qrService.qrCodePictureUrl(" "));

    WxMpQrCodeTicket ticket = WxMpQrCodeTicket.fromJson("{\"ticket\":\"tk_secret_123\",\"url\":\"https://weixin.qq.com/q/secret\"}");
    assertFalse(ticket.toString().contains("tk_secret_123"));
    assertFalse(ticket.toString().contains("https://weixin.qq.com/q/secret"));

    // Draft / FreePublish / Comment
    WxMpDraftServiceImpl draftService = new WxMpDraftServiceImpl(mockMp);
    expectThrows(IllegalArgumentException.class, () -> draftService.addDraft("", "c", "m"));
    expectThrows(IllegalArgumentException.class, () -> draftService.addDraft(new WxMpAddDraft()));
    expectThrows(IllegalArgumentException.class, () -> draftService.getDraft(" "));
    expectThrows(IllegalArgumentException.class, () -> draftService.delDraft(""));
    expectThrows(IllegalArgumentException.class, () -> draftService.listDraft(-1, 10, 0));

    when(mockMp.post(eq(WxMpApiUrl.FreePublish.SUBMIT), any(JsonObject.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"publish_id\":\"pub_str_1001\"}");
    WxMpFreePublishServiceImpl pubService = new WxMpFreePublishServiceImpl(mockMp);
    // 修复之前 .toString() 带双引号的缺陷，必须返回无引号的纯字符串
    assertEquals(pubService.submit("media_1"), "pub_str_1001");
    expectThrows(IllegalArgumentException.class, () -> pubService.submit(" "));
    expectThrows(IllegalArgumentException.class, () -> pubService.getPushStatus(""));
    expectThrows(IllegalArgumentException.class, () -> pubService.deletePush(" ", 0));
    expectThrows(IllegalArgumentException.class, () -> pubService.getArticleFromId(null));
    expectThrows(IllegalArgumentException.class, () -> pubService.getPublicationRecords(0, 25, 0));

    WxMpCommentServiceImpl commentService = new WxMpCommentServiceImpl(mockMp);
    expectThrows(IllegalArgumentException.class, () -> commentService.open(" ", 0));
    expectThrows(IllegalArgumentException.class, () -> commentService.list("m1", 0, 0, 50, 0));
    expectThrows(IllegalArgumentException.class, () -> commentService.replyAdd("m1", 0, 1L, " "));
    expectThrows(IllegalArgumentException.class, () -> commentService.delete("m1", 0, null));

    WxMpCommentListVo commentVo = WxMpCommentListVo.fromJson(
      "{\"total\":1,\"comment\":[{\"user_comment_id\":1,\"openid\":\"open_cmt_secret\",\"content\":\"私密评论内容\",\"reply\":{\"content\":\"作者私密回复\"}}]}");
    assertFalse(commentVo.toString().contains("open_cmt_secret"));
    assertFalse(commentVo.toString().contains("私密评论内容"));
    assertFalse(commentVo.getComment().get(0).toString().contains("open_cmt_secret"));
    assertFalse(commentVo.getComment().get(0).getReply().toString().contains("作者私密回复"));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testMaterialOkHttpClosuresAndMassMessageRedaction() throws Exception {
    String baseUrl = startMockServer();
    OkHttpClient okHttpClient = new OkHttpClient();
    RequestHttp<OkHttpClient, OkHttpProxyInfo> okHttp = new RequestHttp<OkHttpClient, OkHttpProxyInfo>() {
      @Override
      public OkHttpClient getRequestHttpClient() {
        return okHttpClient;
      }

      @Override
      public OkHttpProxyInfo getRequestHttpProxy() {
        return null;
      }

      @Override
      public HttpClientType getRequestType() {
        return HttpClientType.OK_HTTP;
      }
    };

    // 1) QrCodeOkhttpRequestExecutor 正常与错误响应关闭
    this.responseContentType = "image/jpeg";
    this.responseBytes = new byte[]{1, 2, 3, 4};
    WxMpQrCodeTicket ticket = new WxMpQrCodeTicket();
    ticket.setTicket("tk_1");
    File qrFile = new QrCodeOkhttpRequestExecutor(okHttp).execute(baseUrl + "/showqrcode", ticket, WxType.MP);
    assertTrue(qrFile.isFile());
    qrFile.delete();

    this.responseContentType = "text/plain";
    this.responseBytes = "{\"errcode\":40001,\"errmsg\":\"invalid\"}".getBytes(StandardCharsets.UTF_8);
    expectThrows(WxErrorException.class,
      () -> new QrCodeOkhttpRequestExecutor(okHttp).execute(baseUrl + "/showqrcode", ticket, WxType.MP));

    // 2) Material OkHttp executors 全部 try-with-resources 验证
    this.responseContentType = "application/json; charset=UTF-8";
    this.responseBytes = "{\"errcode\":0,\"errmsg\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
    assertTrue(new MaterialDeleteOkhttpRequestExecutor(okHttp).execute(baseUrl + "/del", "m1", WxType.MP));

    this.responseBytes = "{\"news_item\":[{\"title\":\"T1\"}]}".getBytes(StandardCharsets.UTF_8);
    WxMpMaterialNews news = new MaterialNewsInfoOkhttpRequestExecutor(okHttp).execute(baseUrl + "/get", "m1", WxType.MP);
    assertEquals(news.getArticles().get(0).getTitle(), "T1");

    this.responseBytes = "{\"title\":\"V1\"}".getBytes(StandardCharsets.UTF_8);
    WxMpMaterialVideoInfoResult vid = new MaterialVideoInfoOkhttpRequestExecutor(okHttp).execute(baseUrl + "/get", "m1", WxType.MP);
    assertEquals(vid.getTitle(), "V1");

    File tmpImg = Files.createTempFile("wxmp-img-", ".jpg").toFile();
    tmpImg.deleteOnExit();
    Files.write(tmpImg.toPath(), "fakeimg".getBytes(StandardCharsets.UTF_8));
    this.responseBytes = "{\"url\":\"https://mmbiz/img1\"}".getBytes(StandardCharsets.UTF_8);
    WxMediaImgUploadResult imgRes = new MediaImgUploadOkhttpRequestExecutor(okHttp).execute(baseUrl + "/uploadimg", tmpImg, WxType.MP);
    assertEquals(imgRes.getUrl(), "https://mmbiz/img1");

    WxMpMaterial mat = new WxMpMaterial("mat", tmpImg, null, null);
    this.responseBytes = "{\"media_id\":\"mat_id_1\"}".getBytes(StandardCharsets.UTF_8);
    WxMpMaterialUploadResult matRes = new MaterialUploadOkhttpRequestExecutor(okHttp).execute(baseUrl + "/add", mat, WxType.MP);
    assertEquals(matRes.getMediaId(), "mat_id_1");

    // 3) WxMpMaterialServiceImpl 参数校验与编码
    WxMpService mockMp = mock(WxMpService.class);
    WxMpDefaultConfigImpl cfg = new WxMpDefaultConfigImpl();
    cfg.setAppId("wx1");
    when(mockMp.getWxMpConfigStorage()).thenReturn(cfg);
    doReturn(okHttp).when(mockMp).getRequestHttp();
    WxMpMaterialServiceImpl matSvc = new WxMpMaterialServiceImpl(mockMp);
    expectThrows(IllegalArgumentException.class, () -> matSvc.mediaUpload("", "jpg", new ByteArrayInputStream(new byte[1])));
    expectThrows(IllegalArgumentException.class, () -> matSvc.mediaDownload(" "));
    expectThrows(IllegalArgumentException.class, () -> matSvc.jssdkMediaDownload(null));
    expectThrows(IllegalArgumentException.class, () -> matSvc.materialNewsBatchGet(-1, 5));
    expectThrows(IllegalArgumentException.class, () -> matSvc.materialFileBatchGet(" ", 0, 5));

    matSvc.mediaDownload("id+1=2");
    verify(mockMp).execute(any(), eq(WxMpApiUrl.Material.MEDIA_GET_URL), eq("media_id=id%2B1%3D2"));

    // 4) MassMessage 校验与脱敏
    WxMpMassMessageServiceImpl massSvc = new WxMpMassMessageServiceImpl(mockMp);
    expectThrows(IllegalArgumentException.class, () -> massSvc.massVideoUpload(new WxMpMassVideo()));
    expectThrows(IllegalArgumentException.class, () -> massSvc.massGroupMessageSend(new WxMpMassTagMessage()));
    expectThrows(IllegalArgumentException.class, () -> massSvc.massOpenIdsMessageSend(new WxMpMassOpenIdsMessage()));
    expectThrows(IllegalArgumentException.class, () -> massSvc.massMessagePreview(new WxMpMassPreviewMessage()));
    expectThrows(IllegalArgumentException.class, () -> massSvc.messageMassSpeedSet(5));
    expectThrows(IllegalArgumentException.class, () -> massSvc.messageMassGet(null));

    WxMpMassOpenIdsMessage openIdsMsg = new WxMpMassOpenIdsMessage();
    openIdsMsg.addUser("open_mass_secret");
    openIdsMsg.setContent("群发私密正文");
    assertFalse(openIdsMsg.toString().contains("open_mass_secret"));
    assertFalse(openIdsMsg.toString().contains("群发私密正文"));

    WxMpMassPreviewMessage prevMsg = new WxMpMassPreviewMessage();
    prevMsg.setToWxUserOpenid("open_prev_secret");
    prevMsg.setToWxUserName("wx_prev_secret");
    prevMsg.setContent("预览私密正文");
    assertFalse(prevMsg.toString().contains("open_prev_secret"));
    assertFalse(prevMsg.toString().contains("wx_prev_secret"));
    assertFalse(prevMsg.toString().contains("预览私密正文"));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testSubscribeTemplateAiVoiceImgProcOcrAndDataCube() throws Exception {
    // 1) SubscribeMessage 新字段 + 10 参旧构造器兼容 + 脱敏
    WxMpSubscribeMessage compatSub = new WxMpSubscribeMessage(
      "open_sub_secret", "tpl_1", null, null, "100", "标题", "私密通知正文", null, "pages/index",
      Collections.singletonMap("thing1", "机密订单"));
    assertEquals(compatSub.getToUser(), "open_sub_secret");
    assertFalse(compatSub.toString().contains("open_sub_secret"));
    assertFalse(compatSub.toString().contains("私密通知正文"));
    assertFalse(compatSub.toString().contains("机密订单"));

    compatSub.setMiniprogramState("developer");
    compatSub.setLang("zh_CN");
    JsonObject subJson = GsonParser.parse(compatSub.toJson());
    assertEquals(subJson.get("miniprogram_state").getAsString(), "developer");
    assertEquals(subJson.get("lang").getAsString(), "zh_CN");

    WxMpService mockMp = mock(WxMpService.class);
    WxMpDefaultConfigImpl cfg = new WxMpDefaultConfigImpl();
    cfg.setAppId("wx+1");
    cfg.setTemplateId("tpl+1");
    when(mockMp.getWxMpConfigStorage()).thenReturn(cfg);
    when(mockMp.post(eq(WxMpApiUrl.SubscribeMsg.TEMPLATE_ADD_URL), any(Object.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"priTmplId\":\"pri_1\"}");
    when(mockMp.get(eq(WxMpApiUrl.SubscribeMsg.GET_PUB_TEMPLATE_TITLE_LIST_URL), anyString()))
      .thenReturn("{\"errcode\":0,\"count\":0,\"data\":[]}");

    WxMpSubscribeMsgServiceImpl subSvc = new WxMpSubscribeMsgServiceImpl(mockMp);
    // 之前传入 null sceneDesc 会在 ImmutableMap.of 抛 NPE，现必须正常成功
    assertEquals(subSvc.addTemplate("tid_1", Collections.singletonList(1), null), "pri_1");
    subSvc.getPubTemplateTitleList(new String[]{"2", "6"}, 0, 10);
    ArgumentCaptor<String> qCaptor = ArgumentCaptor.forClass(String.class);
    verify(mockMp).get(eq(WxMpApiUrl.SubscribeMsg.GET_PUB_TEMPLATE_TITLE_LIST_URL), qCaptor.capture());
    assertTrue(qCaptor.getValue().contains("ids=2%2C6"));

    String authUrl = subSvc.subscribeMsgAuthorizationUrl("https://ex.com/cb", 1, "r+s");
    assertTrue(authUrl.contains("appid=wx%2B1"));
    assertTrue(authUrl.contains("reserved=r%2Bs"));

    when(mockMp.post(eq(WxMpApiUrl.SubscribeMsg.SEND_SUBSCRIBE_MESSAGE_URL), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("err access_token=tok_sub_secret").build()));
    WxErrorException subErr = expectThrows(WxErrorException.class, () -> subSvc.send(compatSub));
    assertFalse(subErr.getMessage().contains("tok_sub_secret"));

    // TemplateMsg 校验与脱敏
    WxMpTemplateMsgServiceImpl tplSvc = new WxMpTemplateMsgServiceImpl(mockMp);
    expectThrows(IllegalArgumentException.class, () -> tplSvc.sendTemplateMsg(new WxMpTemplateMessage()));
    when(mockMp.post(eq(WxMpApiUrl.TemplateMsg.MESSAGE_TEMPLATE_SEND), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("err access_token=tok_tpl_secret").build()));
    WxMpTemplateMessage tm = WxMpTemplateMessage.builder().toUser("o1").templateId("t1").build();
    WxErrorException tplErr = expectThrows(WxErrorException.class, () -> tplSvc.sendTemplateMsg(tm));
    assertFalse(tplErr.getMessage().contains("tok_tpl_secret"));

    // 2) AI 语音 queryRecognitionResult 修复为 POST + 编码 + VoiceUpload OkHttp/JoddHttp 四端支持
    when(mockMp.post(anyString(), eq("")))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"result\":\"识别结果文本\"}");
    WxMpAiOpenServiceImpl aiSvc = new WxMpAiOpenServiceImpl(mockMp);
    String voiceRes = aiSvc.queryRecognitionResult("v+1=2", AiLangType.zh_CN);
    assertEquals(voiceRes, "识别结果文本");
    ArgumentCaptor<String> aiUrlCaptor = ArgumentCaptor.forClass(String.class);
    verify(mockMp).post(aiUrlCaptor.capture(), eq(""));
    assertTrue(aiUrlCaptor.getValue().contains("/cgi-bin/media/voice/queryrecoresultfortext"));
    assertTrue(aiUrlCaptor.getValue().contains("voice_id=v%2B1%3D2"));

    String baseUrl = startMockServer();
    this.responseContentType = "application/json; charset=UTF-8";
    this.responseBytes = "{\"errcode\":0,\"errmsg\":\"ok\"}".getBytes(StandardCharsets.UTF_8);
    File tmpVoice = Files.createTempFile("wxmp-voice-", ".mp3").toFile();
    tmpVoice.deleteOnExit();
    Files.write(tmpVoice.toPath(), "mp3data".getBytes(StandardCharsets.UTF_8));

    OkHttpClient okClient = new OkHttpClient();
    RequestHttp<OkHttpClient, OkHttpProxyInfo> okHttp = new RequestHttp<OkHttpClient, OkHttpProxyInfo>() {
      @Override
      public OkHttpClient getRequestHttpClient() {
        return okClient;
      }

      @Override
      public OkHttpProxyInfo getRequestHttpProxy() {
        return null;
      }

      @Override
      public HttpClientType getRequestType() {
        return HttpClientType.OK_HTTP;
      }
    };
    assertTrue(new VoiceUploadOkhttpRequestExecutor(okHttp).execute(baseUrl + "/voice", tmpVoice, WxType.MP));
    assertEquals(this.lastMethod, "POST");

    SocketHttpConnectionProvider joddProvider = new SocketHttpConnectionProvider();
    RequestHttp<HttpConnectionProvider, ProxyInfo> joddHttp = new RequestHttp<HttpConnectionProvider, ProxyInfo>() {
      @Override
      public HttpConnectionProvider getRequestHttpClient() {
        return joddProvider;
      }

      @Override
      public ProxyInfo getRequestHttpProxy() {
        return null;
      }

      @Override
      public HttpClientType getRequestType() {
        return HttpClientType.JODD_HTTP;
      }
    };
    assertTrue(new VoiceUploadJoddHttpRequestExecutor(joddHttp).execute(baseUrl + "/voice", tmpVoice, WxType.MP));

    // 3) ImgProc qrCode / superResolution POST 修复与编码
    WxMpService imgMp = mock(WxMpService.class);
    when(imgMp.getWxMpConfigStorage()).thenReturn(cfg);
    when(imgMp.post(anyString(), eq(""))).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"code_results\":[]}");
    WxMpImgProcServiceImpl imgSvc = new WxMpImgProcServiceImpl(imgMp);
    WxImgProcQrCodeResult qrResult = imgSvc.qrCode("https://ex.com/a.png");
    assertNotNull(qrResult);
    ArgumentCaptor<String> imgUrlCaptor = ArgumentCaptor.forClass(String.class);
    verify(imgMp).post(imgUrlCaptor.capture(), eq(""));
    assertTrue(imgUrlCaptor.getValue().contains("/cv/img/qrcode?img_url=https%3A%2F%2Fex.com%2Fa.png"));

    WxImgProcSuperResolutionResult srRes = imgSvc.superResolution("https://ex.com/b.png");
    assertNotNull(srRes);
    WxImgProcAiCropResult cropRes = imgSvc.aiCrop("https://ex.com/c.png", "1,2.35");
    assertNotNull(cropRes);
    expectThrows(IllegalArgumentException.class, () -> imgSvc.qrCode(" "));

    // 4) OCR 参数校验、编码与脱敏
    WxMpService ocrMp = mock(WxMpService.class);
    when(ocrMp.getWxMpConfigStorage()).thenReturn(cfg);
    when(ocrMp.post(anyString(), eq((String) null)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("err access_token=tok_ocr_secret").build()));
    WxMpOcrServiceImpl ocrSvc = new WxMpOcrServiceImpl(ocrMp);
    expectThrows(IllegalArgumentException.class, () -> ocrSvc.idCard(" "));
    expectThrows(IllegalArgumentException.class, () -> ocrSvc.idCard((File) null));
    WxErrorException ocrErr = expectThrows(WxErrorException.class, () -> ocrSvc.idCard("https://ex.com/id.jpg"));
    assertFalse(ocrErr.getMessage().contains("tok_ocr_secret"));

    // 5) DataCube 日期空值及区间倒挂校验
    WxMpDataCubeServiceImpl cubeSvc = new WxMpDataCubeServiceImpl(mockMp);
    Date d1 = new Date(1700000000000L);
    Date d2 = new Date(1700100000000L);
    expectThrows(IllegalArgumentException.class, () -> cubeSvc.getUserSummary(null, d2));
    expectThrows(IllegalArgumentException.class, () -> cubeSvc.getUserSummary(d2, d1));
  }
}
