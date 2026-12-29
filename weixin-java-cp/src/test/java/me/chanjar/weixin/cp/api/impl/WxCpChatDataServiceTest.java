package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpChatDataService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramTaskRequest;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAsyncProgramTaskResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataAuthUserListResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataCheckDebugModeResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataHideSensitiveInfoConfig;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataHideSensitiveInfoResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataLogLevelResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataSyncCallProgramRequest;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataSyncCallProgramResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpChatDataUploadMediaResult;
import me.chanjar.weixin.cp.bean.chatdata.WxCpDocDataAuthUserListResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpChatDataServiceTest {
  private WxCpService cp;
  private WxCpChatDataServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpChatDataServiceImpl(cp);
  }

  @Test
  public void shouldSetPublicKey() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/set_public_key"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    String pem = "-----BEGIN PUBLIC KEY-----\nMIIBIjANBg...\n-----END PUBLIC KEY-----\n";
    WxCpBaseResp resp = service.setPublicKey(pem, 1);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/set_public_key"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("public_key").getAsString(), pem);
    assertEquals(sent.get("public_key_ver").getAsInt(), 1);
    assertTrue(resp.success());
  }

  @Test
  public void shouldRejectInvalidSetPublicKeyParamsAndSanitizeError() throws Exception {
    try {
      service.setPublicKey("  ", 1);
      fail("Expected blank publicKey failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("publicKey"));
    }
    try {
      service.setPublicKey("pem", 0);
      fail("Expected non-positive version failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("publicKeyVer"));
    }

    when(cp.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "invalid key https://api.test/cgi-bin/chatdata/set_public_key?access_token=SECRET_TOK")));
    try {
      service.setPublicKey("pem", 2);
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_TOK"));
    }
  }

  @Test
  public void shouldGetAuthUserListAndHandleBooleanOrNumericHasMore() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/get_auth_user_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"auth_user_list\":[{\"userid\":\"u1\",\"edition_list\":[1]},{\"userid\":\"u2\",\"edition_list\":[1,2,3]}],"
        + "\"next_cursor\":\"c2\",\"has_more\":true}")
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"auth_user_list\":[],\"has_more\":0}");

    WxCpChatDataAuthUserListResult page1 = service.getAuthUserList("c1", 2);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/get_auth_user_list"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("cursor").getAsString(), "c1");
    assertEquals(sent.get("limit").getAsInt(), 2);

    assertTrue(page1.success());
    assertTrue(page1.hasMore());
    assertEquals(page1.getNextCursor(), "c2");
    assertEquals(page1.getAuthUserList().size(), 2);
    assertEquals(page1.getAuthUserList().get(1).getEditionList(), Arrays.asList(1, 2, 3));

    WxCpChatDataAuthUserListResult page2 = service.getAuthUserList(null, null);
    assertFalse(page2.hasMore());
    assertEquals(page2.getHasMoreFlag(), Boolean.FALSE);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectOutOfRangeAuthUserLimit() throws Exception {
    service.getAuthUserList(null, 1001);
  }

  @Test
  public void shouldSetReceiveCallback() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/set_receive_callback"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpBaseResp resp = service.setReceiveCallback("PROG_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/set_receive_callback"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("program_id").getAsString(), "PROG_1");
    assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankProgramIdOnSetReceiveCallback() throws Exception {
    service.setReceiveCallback(" ");
  }

  @Test
  public void shouldSetHideSensitiveInfoConfig() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/set_hide_sensitiveinfo_config"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpChatDataHideSensitiveInfoConfig cfg = new WxCpChatDataHideSensitiveInfoConfig()
      .setHideMobile(false)
      .setHideIdcard(true)
      .setHideBankno(true);
    WxCpBaseResp resp = service.setHideSensitiveInfoConfig("user_1", cfg);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/set_hide_sensitiveinfo_config"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("userid").getAsString(), "user_1");
    JsonObject sentCfg = sent.getAsJsonObject("config");
    assertFalse(sentCfg.get("hide_mobile").getAsBoolean());
    assertTrue(sentCfg.get("hide_idcard").getAsBoolean());
    assertTrue(sentCfg.get("hide_bankno").getAsBoolean());
    assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectNullConfigOnSetHideSensitiveInfoConfig() throws Exception {
    service.setHideSensitiveInfoConfig("user_1", null);
  }

  @Test
  public void shouldGetHideSensitiveInfoConfig() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/get_hide_sensitiveinfo_config"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"config\":{\"hide_mobile\":false,\"hide_idcard\":true,\"hide_bankno\":true}}");

    WxCpChatDataHideSensitiveInfoResult result = service.getHideSensitiveInfoConfig("user_cipher_1");

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/get_hide_sensitiveinfo_config"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("userid").getAsString(), "user_cipher_1");
    assertTrue(result.success());
    assertFalse(result.getConfig().getHideMobile());
    assertTrue(result.getConfig().getHideIdcard());
    assertTrue(result.getConfig().getHideBankno());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankUserIdOnGetHideSensitiveInfoConfig() throws Exception {
    service.getHideSensitiveInfoConfig(" ");
  }

  @Test
  public void shouldSetLogLevel() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/set_log_level"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpBaseResp resp = service.setLogLevel("PROG_1", 2);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/set_log_level"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("program_id").getAsString(), "PROG_1");
    assertEquals(sent.get("log_level").getAsInt(), 2);
    assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidLogLevel() throws Exception {
    service.setLogLevel("PROG_1", 4);
  }

  @Test
  public void shouldGetLogLevel() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/get_log_level"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"log_level\":3}");

    WxCpChatDataLogLevelResult result = service.getLogLevel("PROG_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/get_log_level"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("program_id").getAsString(), "PROG_1");
    assertTrue(result.success());
    assertEquals(result.getLogLevel(), Integer.valueOf(WxCpChatDataLogLevelResult.LOG_LEVEL_DBG));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankProgramIdOnGetLogLevel() throws Exception {
    service.getLogLevel("");
  }

  @Test
  public void shouldUploadMediaViaFileBytesAndStreamWithSafeRetry() throws Exception {
    when(cp.upload(eq("https://api.test/cgi-bin/chatdata/upload_media?type=file"), any(CommonUploadParam.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"\",\"type\":\"file\","
        + "\"media_id\":\"MEDIA_123\",\"created_at\":\"1700000000\"}");

    File tempFile = File.createTempFile("chatdata-upload-", ".txt");
    tempFile.deleteOnExit();
    Files.write(tempFile.toPath(), "mytext".getBytes(StandardCharsets.UTF_8));
    WxCpChatDataUploadMediaResult fileResult = service.uploadMedia(tempFile);
    assertTrue(fileResult.success());
    assertEquals(fileResult.getMediaId(), "MEDIA_123");
    assertEquals(fileResult.getType(), "file");
    assertEquals(fileResult.getCreatedAt(), "1700000000");

    final AtomicBoolean streamClosed = new AtomicBoolean(false);
    ByteArrayInputStream trackedStream = new ByteArrayInputStream("123456".getBytes(StandardCharsets.UTF_8)) {
      @Override
      public void close() throws IOException {
        streamClosed.set(true);
        super.close();
      }
    };
    WxCpChatDataUploadMediaResult streamResult = service.uploadMedia(
      WxCpChatDataService.MEDIA_TYPE_FILE, "stream.txt", trackedStream);
    assertTrue(streamClosed.get());
    assertEquals(streamResult.getMediaId(), "MEDIA_123");

    ArgumentCaptor<CommonUploadParam> paramCaptor = ArgumentCaptor.forClass(CommonUploadParam.class);
    verify(cp, org.mockito.Mockito.times(2))
      .upload(eq("https://api.test/cgi-bin/chatdata/upload_media?type=file"), paramCaptor.capture());
    CommonUploadParam captured = paramCaptor.getAllValues().get(1);
    assertEquals(captured.getName(), "media");
    assertEquals(captured.getData().getFileName(), "stream.txt");
    assertEquals(captured.getData().getLength(), 6L);
    // 验证字节流可被重试重新获取
    assertEquals(captured.getData().readAllBytes().length, 6);
    assertEquals(captured.getData().getInputStream().read(), '1');
  }

  @Test
  public void shouldRejectInvalidUploadMediaParamsAndSanitizeError() throws Exception {
    try {
      service.uploadMedia("image", "a.png", "123456".getBytes(StandardCharsets.UTF_8));
      fail("Expected unsupported type failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("type=file"));
    }
    try {
      service.uploadMedia(WxCpChatDataService.MEDIA_TYPE_FILE, "small.txt", "12345".getBytes(StandardCharsets.UTF_8));
      fail("Expected min size failure");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("6B"));
    }

    when(cp.upload(anyString(), any(CommonUploadParam.class)))
      .thenThrow(new WxErrorException(new WxError(40001, "upload fail access_token=SECRET_UPLOAD_TOK")));
    try {
      service.uploadMedia(WxCpChatDataService.MEDIA_TYPE_FILE, "ok.txt", "123456".getBytes(StandardCharsets.UTF_8));
      fail("Expected sanitized WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("SECRET_UPLOAD_TOK"));
    }
  }

  @Test
  public void shouldGetDocDataAuthUserList() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/docdata/get_auth_user_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"auth_user_list\":[{\"userid\":\"doc_u1\"},{\"userid\":\"doc_u2\"}],"
        + "\"next_cursor\":\"next_1\",\"has_more\":1}");

    WxCpDocDataAuthUserListResult result = service.getDocDataAuthUserList("cur_0", 20);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/docdata/get_auth_user_list"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("cursor").getAsString(), "cur_0");
    assertEquals(sent.get("limit").getAsInt(), 20);
    assertTrue(result.success());
    assertTrue(result.hasMore());
    assertEquals(result.getNextCursor(), "next_1");
    assertEquals(result.getAuthUserList().size(), 2);
    assertEquals(result.getAuthUserList().get(0).getUserid(), "doc_u1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectOutOfRangeDocDataAuthUserLimit() throws Exception {
    service.getDocDataAuthUserList(null, 0);
  }

  @Test
  public void shouldSyncCallProgram() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/sync_call_program"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"response_data\":\"{\\\"output\\\":\\\"ok\\\"}\"}");

    WxCpChatDataSyncCallProgramRequest request = new WxCpChatDataSyncCallProgramRequest()
      .setProgramId("PROG_1")
      .setAbilityId("ABL_1")
      .setNotifyId("NOTIFY_1")
      .setRequestData("{\"input\":\"hi\"}");
    WxCpChatDataSyncCallProgramResult result = service.syncCallProgram(request);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/sync_call_program"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("program_id").getAsString(), "PROG_1");
    assertEquals(sent.get("ability_id").getAsString(), "ABL_1");
    assertEquals(sent.get("notify_id").getAsString(), "NOTIFY_1");
    assertEquals(sent.get("request_data").getAsString(), "{\"input\":\"hi\"}");
    assertTrue(result.success());
    assertEquals(result.getResponseData(), "{\"output\":\"ok\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectMissingAbilityIdOnSyncCallProgram() throws Exception {
    service.syncCallProgram(new WxCpChatDataSyncCallProgramRequest()
      .setProgramId("PROG_1")
      .setRequestData("{}"));
  }

  @Test
  public void shouldCreateAsyncProgramTask() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/async_program_task"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"jobid\":\"JOB_123\"}");

    WxCpChatDataAsyncProgramTaskRequest request = new WxCpChatDataAsyncProgramTaskRequest()
      .setProgramId("PROG_1")
      .setAbilityId("ABL_1")
      .setRequestData("{\"input\":\"async\"}");
    WxCpChatDataAsyncProgramTaskResult result = service.asyncProgramTask(request);

    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/async_program_task"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("program_id").getAsString(), "PROG_1");
    assertEquals(sent.get("ability_id").getAsString(), "ABL_1");
    assertEquals(sent.get("request_data").getAsString(), "{\"input\":\"async\"}");
    assertTrue(result.success());
    assertEquals(result.getJobId(), "JOB_123");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankRequestDataOnAsyncProgramTask() throws Exception {
    service.asyncProgramTask(new WxCpChatDataAsyncProgramTaskRequest()
      .setProgramId("PROG_1")
      .setAbilityId("ABL_1")
      .setRequestData(" "));
  }

  @Test
  public void shouldGetAsyncProgramResult() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/async_program_result"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"response_errcode\":0,\"response_data\":\"{\\\"output\\\":\\\"done\\\"}\"}");

    WxCpChatDataAsyncProgramResult result = service.getAsyncProgramResult("JOB_123");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/async_program_result"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("jobid").getAsString(), "JOB_123");
    assertTrue(result.success());
    assertEquals(result.getResponseErrcode(), Integer.valueOf(0));
    assertEquals(result.getResponseData(), "{\"output\":\"done\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankJobIdOnGetAsyncProgramResult() throws Exception {
    service.getAsyncProgramResult("");
  }

  @Test
  public void shouldOpenDebugMode() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/open_debug_mode"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpBaseResp resp = service.openDebugMode("PROG_1", "DBG_TOKEN_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/open_debug_mode"), bodyCaptor.capture());
    JsonObject sent = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(sent.get("program_id").getAsString(), "PROG_1");
    assertEquals(sent.get("debug_token").getAsString(), "DBG_TOKEN_1");
    assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankDebugTokenOnOpenDebugMode() throws Exception {
    service.openDebugMode("PROG_1", "  ");
  }

  @Test
  public void shouldCloseDebugMode() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/close_debug_mode"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpBaseResp resp = service.closeDebugMode("PROG_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/close_debug_mode"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("program_id").getAsString(), "PROG_1");
    assertTrue(resp.success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankProgramIdOnCloseDebugMode() throws Exception {
    service.closeDebugMode("");
  }

  @Test
  public void shouldCheckDebugMode() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/chatdata/check_debug_mode"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"debug_mode_status\":1}")
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"debug_mode_status\":2}");

    WxCpChatDataCheckDebugModeResult closed = service.checkDebugMode("PROG_1");
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/chatdata/check_debug_mode"), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("program_id").getAsString(), "PROG_1");
    assertTrue(closed.success());
    assertEquals(closed.getDebugModeStatus(), Integer.valueOf(WxCpChatDataCheckDebugModeResult.STATUS_CLOSED));
    assertFalse(closed.isDebugModeOpen());

    WxCpChatDataCheckDebugModeResult opened = service.checkDebugMode("PROG_1");
    assertEquals(opened.getDebugModeStatus(), Integer.valueOf(WxCpChatDataCheckDebugModeResult.STATUS_OPEN));
    assertTrue(opened.isDebugModeOpen());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankProgramIdOnCheckDebugMode() throws Exception {
    service.checkDebugMode("  ");
  }
}
