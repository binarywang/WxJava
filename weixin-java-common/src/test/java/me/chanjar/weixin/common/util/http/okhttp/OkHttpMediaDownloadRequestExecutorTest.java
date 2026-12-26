package me.chanjar.weixin.common.util.http.okhttp;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestHttp;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class OkHttpMediaDownloadRequestExecutorTest {
  @SuppressWarnings("unchecked")
  private OkHttpMediaDownloadRequestExecutor executor(ResponseBody body, boolean fileName, File directory) {
    RequestHttp<OkHttpClient, OkHttpProxyInfo> http = mock(RequestHttp.class);
    OkHttpClient client = new OkHttpClient.Builder().addInterceptor(chain -> {
      Response.Builder response = new Response.Builder().request(chain.request())
        .protocol(Protocol.HTTP_1_1).code(200).message("OK").body(body);
      if (fileName) {
        response.header("Content-Disposition", "attachment; filename=\"test.png\"");
      }
      return response.build();
    }).build();
    when(http.getRequestHttpClient()).thenReturn(client);
    return new OkHttpMediaDownloadRequestExecutor(http, directory);
  }

  @Test
  public void testDownloadClosesResponse() throws Exception {
    ResponseBody body = mock(ResponseBody.class);
    when(body.source()).thenReturn(new Buffer().writeUtf8("abc"));
    File file = executor(body, true, null).execute("https://example.invalid/", null, WxType.MP);
    try {
      verify(body).close();
      assertEquals(Files.readAllBytes(file.toPath()), new byte[]{97, 98, 99});
    } finally {
      Files.deleteIfExists(file.toPath());
    }
  }

  @Test
  public void testMissingFileNameStillClosesResponse() throws Exception {
    ResponseBody body = mock(ResponseBody.class);
    try {
      executor(body, false, null).execute("https://example.invalid/", null, WxType.MP);
      fail("缺少文件名时应抛出异常");
    } catch (WxErrorException expected) {
      verify(body).close();
    }
  }

  @Test
  public void testFailedReadDeletesPartialFile() throws Exception {
    File directory = Files.createTempDirectory("wx-media").toFile();
    ResponseBody body = mock(ResponseBody.class);
    BufferedSource source = mock(BufferedSource.class);
    when(body.source()).thenReturn(source);
    IOException failure = new IOException("模拟下载中断");
    when(source.read(any(Buffer.class), anyLong())).thenThrow(failure);
    try {
      executor(body, true, directory).execute("https://example.invalid/", null, WxType.MP);
      fail("下载失败时应抛出原始异常");
    } catch (IOException expected) {
      assertSame(expected, failure);
      verify(body).close();
      assertEquals(directory.list().length, 0);
    } finally {
      Files.deleteIfExists(directory.toPath());
    }
  }
}
