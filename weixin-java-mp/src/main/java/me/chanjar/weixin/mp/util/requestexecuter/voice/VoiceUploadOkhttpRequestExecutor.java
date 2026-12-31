package me.chanjar.weixin.mp.util.requestexecuter.voice;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.File;
import java.io.IOException;

/**
 * 语音识别文件上传 OkHttp 执行器.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class VoiceUploadOkhttpRequestExecutor extends VoiceUploadRequestExecutor<OkHttpClient, OkHttpProxyInfo> {
  public VoiceUploadOkhttpRequestExecutor(RequestHttp<OkHttpClient, OkHttpProxyInfo> requestHttp) {
    super(requestHttp);
  }

  @Override
  public Boolean execute(String uri, File data, WxType wxType) throws WxErrorException, IOException {
    if (data == null) {
      throw new WxErrorException("文件对象为空");
    }

    RequestBody body = new MultipartBody.Builder()
      .setType(MultipartBody.FORM)
      .addFormDataPart("media", data.getName(),
        RequestBody.create(MediaType.parse("application/octet-stream"), data))
      .build();

    Request request = new Request.Builder().url(uri).post(body).build();
    try (Response response = requestHttp.getRequestHttpClient().newCall(request).execute()) {
      if (response.body() == null) {
        throw new IOException("语音上传响应体为空");
      }
      String responseContent = response.body().string();
      WxError error = WxError.fromJson(responseContent, WxType.MP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return true;
    }
  }
}
