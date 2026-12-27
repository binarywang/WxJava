package me.chanjar.weixin.mp.util.requestexecuter.material;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import org.testng.annotations.Test;

import java.io.InputStream;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class MaterialVoiceAndImageDownloadOkhttpRequestExecutorTest {
  @SuppressWarnings("unchecked")
  private MaterialVoiceAndImageDownloadOkhttpRequestExecutor executor(ResponseBody body, boolean fileName) {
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
    return new MaterialVoiceAndImageDownloadOkhttpRequestExecutor(http, null);
  }

  @Test
  public void testDownloadClosesResponse() throws Exception {
    ResponseBody body = mock(ResponseBody.class);
    when(body.source()).thenReturn(new Buffer().writeUtf8("abc"));
    try (InputStream data = executor(body, false).execute("https://example.invalid/", "id", WxType.MP)) {
      verify(body).close();
      assertEquals(data.read(), (int) 'a');
    }
  }
}
