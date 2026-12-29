package me.chanjar.weixin.mp.util.requestexecuter.nontax;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpProxyInfo;
import me.chanjar.weixin.common.util.http.okhttp.OkHttpSimplePostRequestExecutor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * OkHttp 非税对账单下载请求执行器.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class NontaxDownloadBillOkHttpRequestExecutor extends OkHttpSimplePostRequestExecutor {
  public NontaxDownloadBillOkHttpRequestExecutor(RequestHttp<OkHttpClient, OkHttpProxyInfo> requestHttp) {
    super(requestHttp);
  }

  @Override
  public String execute(String uri, String postEntity, WxType wxType) throws WxErrorException, IOException {
    String bodyText = postEntity == null ? "" : postEntity;
    RequestBody body = RequestBody.Companion.create(bodyText, MediaType.parse("application/json; charset=utf-8"));
    Request request = new Request.Builder().url(uri).post(body).build();
    try (Response response = requestHttp.getRequestHttpClient().newCall(request).execute()) {
      ResponseBody responseBody = response.body();
      if (responseBody == null) {
        if (!response.isSuccessful()) {
          throw new WxErrorException(new WxError(response.code(), "对账单接口HTTP请求失败"));
        }
        throw new WxErrorException("无响应内容");
      }
      String responseContent = new String(responseBody.bytes(), StandardCharsets.UTF_8);
      return NontaxDownloadBillRequestExecutor.parseBillOrThrowError(response.code(), wxType, responseContent);
    }
  }

  @Override
  @NotNull
  public String handleResponse(WxType wxType, String responseContent) throws WxErrorException {
    return NontaxDownloadBillRequestExecutor.parseBillOrThrowError(wxType, responseContent);
  }
}
