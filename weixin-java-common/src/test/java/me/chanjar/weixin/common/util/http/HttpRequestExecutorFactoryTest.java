package me.chanjar.weixin.common.util.http;

import me.chanjar.weixin.common.executor.CommonUploadRequestExecutor;
import me.chanjar.weixin.common.requestexecuter.ocr.OcrDiscernRequestExecutor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.net.URL;
import java.net.URLClassLoader;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class HttpRequestExecutorFactoryTest {
  @Test
  public void detectsMissingOptionalClients() throws Exception {
    URL classes = HttpClientAvailability.class.getProtectionDomain().getCodeSource().getLocation();
    try (URLClassLoader loader = new URLClassLoader(new URL[]{classes}, null)) {
      Class<?> availability = loader.loadClass(HttpClientAvailability.class.getName());
      assertFalse(availability.getField("JODD").getBoolean(null));
      assertFalse(availability.getField("OKHTTP").getBoolean(null));
      assertFalse(availability.getField("HTTP_COMPONENTS").getBoolean(null));
    }
  }

  @DataProvider
  public Object[][] implementations() {
    return new Object[][]{
      {HttpClientType.APACHE_HTTP, "ApacheSimpleGetRequestExecutor", "ApacheSimplePostRequestExecutor",
        "CommonUploadRequestExecutorApacheImpl"},
      {HttpClientType.JODD_HTTP, "JoddHttpSimpleGetRequestExecutor", "JoddHttpSimplePostRequestExecutor",
        "CommonUploadRequestExecutorJoddHttpImpl"},
      {HttpClientType.OK_HTTP, "OkHttpSimpleGetRequestExecutor", "OkHttpSimplePostRequestExecutor",
        "CommonUploadRequestExecutorOkHttpImpl"},
      {HttpClientType.HTTP_COMPONENTS, "HttpComponentsSimpleGetRequestExecutor", "HttpComponentsSimplePostRequestExecutor",
        "CommonUploadRequestExecutorHttpComponentsImpl"}
    };
  }

  @Test(dataProvider = "implementations")
  public void selectsExecutor(HttpClientType type, String get, String post, String upload) {
    RequestHttp<?, ?> requestHttp = mock(RequestHttp.class);
    when(requestHttp.getRequestType()).thenReturn(type);
    assertEquals(SimpleGetRequestExecutor.create(requestHttp).getClass().getSimpleName(), get);
    assertEquals(SimplePostRequestExecutor.create(requestHttp).getClass().getSimpleName(), post);
    assertEquals(CommonUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(), upload);
    String prefix;
    switch (type) {
      case APACHE_HTTP:
        prefix = "Apache";
        break;
      case JODD_HTTP:
        prefix = "JoddHttp";
        break;
      case OK_HTTP:
        prefix = "OkHttp";
        break;
      case HTTP_COMPONENTS:
        prefix = "HttpComponents";
        break;
      default:
        throw new AssertionError(type);
    }
    assertEquals(BaseMediaDownloadRequestExecutor.create(requestHttp, null).getClass().getSimpleName(),
      prefix + "MediaDownloadRequestExecutor");
    assertEquals(MediaUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      prefix + "MediaUploadRequestExecutor");
    assertEquals(MediaInputStreamUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      prefix + "MediaInputStreamUploadRequestExecutor");
    assertEquals(MinishopUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      prefix + "MinishopMediaUploadRequestExecutor");
    assertEquals(MinishopUploadRequestCustomizeExecutor.create(requestHttp, null, null).getClass().getSimpleName(),
      prefix + "MinishopMediaUploadRequestCustomizeExecutor");
    if (type == HttpClientType.APACHE_HTTP || type == HttpClientType.HTTP_COMPONENTS) {
      String ocrPrefix = type == HttpClientType.APACHE_HTTP ? "ApacheHttp" : "HttpComponents";
      assertEquals(OcrDiscernRequestExecutor.create(requestHttp).getClass().getSimpleName(),
        "OcrDiscern" + ocrPrefix + "RequestExecutor");
    }
  }
}
