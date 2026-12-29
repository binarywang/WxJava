package me.chanjar.weixin.mp.util.requestexecuter.nontax;

import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.hc.HttpComponentsSimplePostRequestExecutor;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.core5.http.HttpHost;
import org.jetbrains.annotations.NotNull;

/**
 * Apache HttpComponents 5.x 非税对账单下载请求执行器.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class NontaxDownloadBillHttpComponentsRequestExecutor extends HttpComponentsSimplePostRequestExecutor {
  public NontaxDownloadBillHttpComponentsRequestExecutor(RequestHttp<CloseableHttpClient, HttpHost> requestHttp) {
    super(requestHttp);
  }

  @Override
  @NotNull
  public String handleResponse(WxType wxType, String responseContent) throws WxErrorException {
    return NontaxDownloadBillRequestExecutor.parseBillOrThrowError(wxType, responseContent);
  }
}
