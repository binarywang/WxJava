package me.chanjar.weixin.cp.tp.service.impl;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.tp.service.WxCpTpMediaService;
import me.chanjar.weixin.cp.tp.service.WxCpTpMessageService;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Message.MESSAGE_SEND;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.SERVICE_MEDIA_UPLOAD;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 第三方应用模板消息与服务商上传临时素材单元测试.
 */
public class WxCpTpTemplateMsgAndMediaTest {

  private WxCpTpServiceApacheHttpClientImpl tpService;
  private WxCpTpDefaultConfigImpl configStorage;
  private WxCpTpMessageService messageService;
  private WxCpTpMediaService mediaService;

  @BeforeMethod
  public void setUp() throws WxErrorException {
    tpService = Mockito.mock(WxCpTpServiceApacheHttpClientImpl.class);
    configStorage = new WxCpTpDefaultConfigImpl();
    configStorage.updateAccessToken("ww1", "corp_tok", 7200);
    Mockito.when(tpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn("provider_tok");
    RequestHttp<?, ?> requestHttp = Mockito.mock(RequestHttp.class);
    Mockito.when(requestHttp.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    Mockito.doReturn(requestHttp).when(tpService).getRequestHttp();
    messageService = new WxCpTpMessageServiceImpl(tpService);
    mediaService = new WxCpTpMediaServiceImpl(tpService);
  }

  @Test
  public void testSendTemplateMsgAndRedaction() throws WxErrorException {
    WxCpMessage.TemplateMsg tpl = new WxCpMessage.TemplateMsg()
      .setTemplateId("ttxxlGlgIAwJrCTFjtndfgHPoIySyk6w")
      .setUrl("http://www.qq.com/SECRET_URL")
      .setMiniProgram(new WxCpMessage.TemplateMsgMiniProgram()
        .setAppId("wxAPPID")
        .setPagePath("/pages/SECRET_PAGE"))
      .setContentItem(Collections.singletonList(new WxCpMessage.TemplateMsgContentItem()
        .setKey("会议室")
        .setValue("SECRET_ROOM_402")));

    WxCpMessage message = new WxCpMessage();
    message.setAgentId(10086L);
    message.setToUser("zhangsan|lisi");
    message.setMsgType(WxCpMessage.TEMPLATE_MSG);
    message.setSelectedTicketList(Arrays.asList("SECRET_TICKET_1", "SECRET_TICKET_2"));
    message.setOnlyUnauth(true);
    message.setEnableIdTrans(true);
    message.setTemplateMsg(tpl);

    Assert.assertFalse(message.toString().contains("SECRET_TICKET_1"));
    Assert.assertFalse(message.toString().contains("SECRET_ROOM_402"));
    Assert.assertFalse(tpl.toString().contains("SECRET_URL"));
    Assert.assertFalse(tpl.getMiniProgram().toString().contains("SECRET_PAGE"));

    Mockito.when(tpService.post(eq(configStorage.getApiUrl(MESSAGE_SEND) + "?access_token=corp_tok"),
      anyString(), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"msgid\":\"msg_1\"}");

    WxCpMessageSendResult result = messageService.send(message, "ww1");
    Assert.assertEquals(result.getMsgId(), "msg_1");

    ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
    Mockito.verify(tpService).post(anyString(), jsonCaptor.capture(), eq(true));
    JsonObject obj = JsonParser.parseString(jsonCaptor.getValue()).getAsJsonObject();
    Assert.assertEquals(obj.get("msgtype").getAsString(), "template_msg");
    Assert.assertEquals(obj.getAsJsonArray("selected_ticket_list").get(0).getAsString(), "SECRET_TICKET_1");
    Assert.assertTrue(obj.get("only_unauth").getAsBoolean());
    Assert.assertEquals(obj.get("enable_id_trans").getAsInt(), 1);
    Assert.assertEquals(obj.getAsJsonObject("template_msg").get("template_id").getAsString(),
      "ttxxlGlgIAwJrCTFjtndfgHPoIySyk6w");
    Assert.assertEquals(obj.getAsJsonObject("template_msg").getAsJsonObject("miniprogram").get("appid").getAsString(),
      "wxAPPID");
    Assert.assertEquals(obj.getAsJsonObject("template_msg").getAsJsonArray("content_item").get(0)
      .getAsJsonObject().get("value").getAsString(), "SECRET_ROOM_402");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testUploadByProviderFileAndStream() throws Exception {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/service/media/upload?provider_access_token=secret&type=file"));

    File tmp = Files.createTempFile("wxcp_tp_media_", ".csv").toFile();
    try {
      Files.write(tmp.toPath(), "hello-world-csv".getBytes(StandardCharsets.UTF_8));
      WxMediaUploadResult mockRes = new WxMediaUploadResult();
      mockRes.setType("file");
      mockRes.setMediaId("media_123");
      mockRes.setCreatedAt(1380000000L);

      String expectedUrl = configStorage.getApiUrl(SERVICE_MEDIA_UPLOAD)
        + "?provider_access_token=provider_tok&type=file&attachment_type=3";
      Mockito.when(tpService.execute(any(RequestExecutor.class), eq(expectedUrl), any(File.class), eq(true)))
        .thenReturn(mockRes);

      WxMediaUploadResult res = mediaService.uploadByProvider("file", 3, tmp);
      Assert.assertEquals(res.getMediaId(), "media_123");

      WxMediaUploadResult streamRes = mediaService.uploadByProvider("file", 3, "csv",
        new ByteArrayInputStream("stream-content-123".getBytes(StandardCharsets.UTF_8)));
      Assert.assertEquals(streamRes.getMediaId(), "media_123");
    } finally {
      tmp.delete();
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectSmallFileInUploadByProvider() throws Exception {
    File tiny = Files.createTempFile("wxcp_tiny_", ".txt").toFile();
    try {
      Files.write(tiny.toPath(), "12345".getBytes(StandardCharsets.UTF_8));
      mediaService.uploadByProvider("file", null, tiny);
    } finally {
      tiny.delete();
    }
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testRejectBlankProviderTokenInUploadByProvider() throws Exception {
    Mockito.when(tpService.getWxCpProviderToken()).thenReturn(" ");
    File tmp = Files.createTempFile("wxcp_tp_media_", ".txt").toFile();
    try {
      Files.write(tmp.toPath(), "abcdef".getBytes(StandardCharsets.UTF_8));
      mediaService.uploadByProvider("file", null, tmp);
    } finally {
      tmp.delete();
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testSanitizeExceptionInUploadByProvider() throws Exception {
    File tmp = Files.createTempFile("wxcp_tp_media_", ".txt").toFile();
    try {
      Files.write(tmp.toPath(), "abcdef".getBytes(StandardCharsets.UTF_8));
      Mockito.when(tpService.execute(any(RequestExecutor.class), anyString(), any(File.class), eq(true)))
        .thenThrow(new WxErrorException(WxError.builder().errorCode(40004).errorMsg("SECRET_UPLOAD_ERR").build()));
      try {
        mediaService.uploadByProvider("file", null, tmp);
        Assert.fail("预期应抛出脱敏后的 WxErrorException");
      } catch (WxErrorException e) {
        Assert.assertEquals(e.getError().getErrorCode(), 40004);
        Assert.assertFalse(e.getMessage().contains("SECRET_UPLOAD_ERR"));
      }

      Mockito.when(tpService.getWxCpProviderToken())
        .thenThrow(new WxErrorException(WxError.builder().errorCode(40013).errorMsg("SECRET_PROVIDER_ERR").build()));
      try {
        mediaService.uploadByProvider("file", null, tmp);
        Assert.fail("预期应抛出脱敏后的 WxErrorException");
      } catch (WxErrorException e) {
        Assert.assertEquals(e.getError().getErrorCode(), 40013);
        Assert.assertFalse(e.getMessage().contains("SECRET_PROVIDER_ERR"));
      }
    } finally {
      tmp.delete();
    }
  }

  @Test
  public void testTemplateMsgSkipsNullContentItem() {
    WxCpMessage message = new WxCpMessage();
    message.setAgentId(10086L);
    message.setMsgType(WxCpMessage.TEMPLATE_MSG);
    message.setTemplateMsg(new WxCpMessage.TemplateMsg()
      .setTemplateId("tpl_1")
      .setContentItem(Arrays.asList(null, new WxCpMessage.TemplateMsgContentItem().setKey("k1").setValue("v1"))));

    JsonObject obj = JsonParser.parseString(message.toJson()).getAsJsonObject();
    Assert.assertEquals(obj.getAsJsonObject("template_msg").getAsJsonArray("content_item").size(), 1);
    Assert.assertEquals(obj.getAsJsonObject("template_msg").getAsJsonArray("content_item")
      .get(0).getAsJsonObject().get("key").getAsString(), "k1");
  }
}
