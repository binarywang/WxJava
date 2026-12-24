package me.chanjar.weixin.mp.util.requestexecuter;

import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialDeleteRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialNewsInfoRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialUploadRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialVideoInfoRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.material.MaterialVoiceAndImageDownloadRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.media.MediaImgUploadRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.qrcode.QrCodeRequestExecutor;
import me.chanjar.weixin.mp.util.requestexecuter.voice.VoiceUploadRequestExecutor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class MpHttpRequestExecutorFactoryTest {
  @DataProvider
  public Object[][] implementations() {
    return new Object[][]{
      {HttpClientType.APACHE_HTTP, "ApacheHttp", "ApacheHttp"},
      {HttpClientType.JODD_HTTP, "JoddHttp", "Http"},
      {HttpClientType.OK_HTTP, "Okhttp", "Okhttp"},
      {HttpClientType.HTTP_COMPONENTS, "HttpComponents", "HttpComponents"}
    };
  }

  @Test(dataProvider = "implementations")
  public void selectsExecutor(HttpClientType type, String suffix, String imageSuffix) {
    RequestHttp<?, ?> requestHttp = mock(RequestHttp.class);
    when(requestHttp.getRequestType()).thenReturn(type);
    assertEquals(MaterialDeleteRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      "MaterialDelete" + suffix + "RequestExecutor");
    assertEquals(MaterialNewsInfoRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      "MaterialNewsInfo" + suffix + "RequestExecutor");
    assertEquals(MaterialUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      "MaterialUpload" + suffix + "RequestExecutor");
    assertEquals(MaterialVideoInfoRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      "MaterialVideoInfo" + suffix + "RequestExecutor");
    assertEquals(MaterialVoiceAndImageDownloadRequestExecutor.create(requestHttp, null).getClass().getSimpleName(),
      "MaterialVoiceAndImageDownload" + suffix + "RequestExecutor");
    assertEquals(MediaImgUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      "MediaImgUpload" + imageSuffix + "RequestExecutor");
    assertEquals(QrCodeRequestExecutor.create(requestHttp).getClass().getSimpleName(),
      "QrCode" + suffix + "RequestExecutor");
    if (type == HttpClientType.APACHE_HTTP || type == HttpClientType.HTTP_COMPONENTS) {
      assertEquals(VoiceUploadRequestExecutor.create(requestHttp).getClass().getSimpleName(),
        "VoiceUpload" + suffix + "RequestExecutor");
    }
  }
}
