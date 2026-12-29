package me.chanjar.weixin.cp.api.impl;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGroupRobotService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.fail;

/**
 * 群机器人素材上传（upload_media）离线单元测试。
 */
public class WxCpGroupRobotUploadMediaTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cpService;
  private WxCpConfigStorage config;
  private WxCpGroupRobotService robotService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getWebhookKey()).thenReturn("robot-secret-key");
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    robotService = new WxCpGroupRobotServiceImpl(cpService);
  }

  @Test
  public void uploadFileWithConfiguredKey() throws Exception {
    byte[] content = "mytext".getBytes(StandardCharsets.UTF_8);
    when(cpService.uploadWithoutToken(
      eq(HOST + "/cgi-bin/webhook/upload_media?key=robot-secret-key&type=file"),
      any(CommonUploadParam.class)))
      .thenAnswer(call -> {
        CommonUploadParam param = call.getArgument(1, CommonUploadParam.class);
        assertEquals(param.getName(), "media");
        assertEquals(param.getData().getFileName(), "wework.txt");
        assertEquals(param.getData().getLength(), content.length);
        return "{\"errcode\":0,\"errmsg\":\"ok\",\"type\":\"file\","
          + "\"media_id\":\"1G6nrLmr5EC3MMb_-zK1dDdzmd0p7cNliYu9V5w7o8K0\",\"created_at\":\"1380000000\"}";
      });
    WxMediaUploadResult result = robotService.uploadMedia("file", "wework.txt", content);
    assertEquals(result.getType(), "file");
    assertEquals(result.getMediaId(), "1G6nrLmr5EC3MMb_-zK1dDdzmd0p7cNliYu9V5w7o8K0");
    assertEquals(result.getCreatedAt(), 1380000000L);
  }

  @Test
  public void uploadVoiceFileFromWebhookUrl() throws Exception {
    Path amr = Files.createTempFile("voice-", ".AMR");
    try {
      byte[] content = new byte[] {1, 2, 3, 4, 5, 6};
      Files.write(amr, content);
      when(cpService.uploadWithoutToken(
        eq("https://proxy.example/cgi-bin/webhook/upload_media?key=custom-key&type=voice"),
        any(CommonUploadParam.class)))
        .thenAnswer(call -> {
          CommonUploadParam param = call.getArgument(1, CommonUploadParam.class);
          assertEquals(param.getData().getFileName(), amr.getFileName().toString());
          return "{\"errcode\":0,\"errmsg\":\"ok\",\"type\":\"voice\",\"media_id\":\"v-123\",\"created_at\":1380000001}";
        });
      WxMediaUploadResult result = robotService.uploadMedia(
        "https://proxy.example/cgi-bin/webhook/send?key=custom-key", "voice", amr.toFile());
      assertEquals(result.getType(), "voice");
      assertEquals(result.getMediaId(), "v-123");
      assertEquals(result.getCreatedAt(), 1380000001L);
    } finally {
      Files.deleteIfExists(amr);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooSmallPayload() throws Exception {
    try {
      robotService.uploadMedia("file", "small.txt", new byte[] {1, 2, 3, 4, 5});
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsNonAmrVoice() throws Exception {
    robotService.uploadMedia("voice", "audio.mp3", new byte[] {1, 2, 3, 4, 5, 6});
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOversizedVoice() throws Exception {
    robotService.uploadMedia("voice", "big.amr", new byte[2 * 1024 * 1024 + 1]);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnsupportedType() throws Exception {
    robotService.uploadMedia("image", "pic.png", new byte[] {1, 2, 3, 4, 5, 6});
  }

  @Test
  public void hidesWebhookKeyInErrors() throws Exception {
    when(cpService.uploadWithoutToken(anyString(), any(CommonUploadParam.class)))
      .thenReturn("{\"errcode\":40001,\"errmsg\":\"bad key robot-secret-key\"}");
    try {
      robotService.uploadMedia("robot-secret-key", "file", "a.txt", new byte[] {1, 2, 3, 4, 5, 6});
      fail("Expected WxErrorException");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 40001);
      assertFalse(ex.getMessage().contains("robot-secret-key"));
    }
  }
}
