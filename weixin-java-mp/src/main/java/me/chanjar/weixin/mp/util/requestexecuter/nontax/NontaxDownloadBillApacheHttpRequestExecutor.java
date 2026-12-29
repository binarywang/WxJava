package me.chanjar.weixin.mp.util.requestexecuter.nontax;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.apache.ApacheSimplePostRequestExecutor;
import org.apache.http.HttpHost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.jetbrains.annotations.NotNull;

/**
 * Apache HttpClient 4.x 非税对账单下载请求执行器.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class NontaxDownloadBillApacheHttpRequestExecutor extends ApacheSimplePostRequestExecutor {
  public NontaxDownloadBillApacheHttpRequestExecutor(RequestHttp<CloseableHttpClient, HttpHost> requestHttp) {
    super(requestHttp);
  }

  @Override
  @NotNull
  public String handleResponse(WxType wxType, String responseContent) throws WxErrorException {
    return NontaxDownloadBillRequestExecutor.parseBillOrThrowError(wxType, responseContent);
  }
}
