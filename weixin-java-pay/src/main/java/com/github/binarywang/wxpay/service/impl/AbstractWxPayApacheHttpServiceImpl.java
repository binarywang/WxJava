package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.WxPayV3DownloadHttpGet;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpHost;
import org.apache.http.HttpStatus;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.conn.ssl.DefaultHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * 基于 apache httpclient 的微信支付请求实现的公共父类，
 * 收敛 v3 接口请求、请求构造、SSL 与代理配置等各实现类共用的逻辑。
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
abstract class AbstractWxPayApacheHttpServiceImpl extends BaseWxPayServiceImpl {

  protected static final String ACCEPT = "Accept";
  protected static final String CONTENT_TYPE = "Content-Type";
  protected static final String APPLICATION_JSON = "application/json";
  protected static final String WECHAT_PAY_SERIAL = "Wechatpay-Serial";

  /**
   * 使用实际实现类作为日志名称，保证各实现类的日志分类不变
   */
  protected final Logger log = LoggerFactory.getLogger(this.getClass());

  @Override
  public String postV3(String url, String requestStr) throws WxPayException {
    HttpPost httpPost = this.createHttpPost(url, requestStr);
    this.configureRequest(httpPost);
    return this.requestV3(url, requestStr, httpPost);
  }

  @Override
  public String patchV3(String url, String requestStr) throws WxPayException {
    HttpPatch httpPatch = new HttpPatch(url);
    httpPatch.setEntity(createEntry(requestStr));
    this.configureRequest(httpPatch);
    return this.requestV3(url, requestStr, httpPatch);
  }

  @Override
  public String postV3WithWechatpaySerial(String url, String requestStr) throws WxPayException {
    this.checkV3SandboxNotSupported();
    HttpPost httpPost = this.createHttpPost(url, requestStr);
    this.configureRequest(httpPost);
    CloseableHttpClient httpClient = this.createApiV3HttpClient();
    try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
      //v3已经改为通过状态码判断200 204 成功
      int statusCode = response.getStatusLine().getStatusCode();
      String responseString = "{}";
      HttpEntity entity = response.getEntity();
      if (entity != null) {
        responseString = EntityUtils.toString(entity, StandardCharsets.UTF_8);
      }

      if (HttpStatus.SC_OK == statusCode || HttpStatus.SC_NO_CONTENT == statusCode
        || (HttpStatus.SC_ACCEPTED == statusCode && url.endsWith("/codepay"))) {
        if (isSensitiveV3Url(url)) {
          log.info("\n【请求地址】：{}\n【响应状态码】：{}", logUrl(url), statusCode);
        } else {
          this.logRequestAndResponse(url, requestStr, responseString);
        }
        return responseString;
      }

      //有错误提示信息返回
      JsonObject jsonObject = GsonParser.parse(responseString);
      throw convertException(jsonObject);
    } catch (Exception e) {
      if (isSensitiveV3Url(url)) {
        log.error("\n【请求地址】：{}\n【异常类型】：{}", logUrl(url), e.getClass().getSimpleName());
      } else {
        this.logError(url, requestStr, e);
      }
      throw (e instanceof WxPayException) ? (WxPayException) e : new WxPayException(e.getMessage(), e);
    } finally {
      httpPost.releaseConnection();
    }
  }

  @Override
  public String postV3(String url, HttpPost httpPost) throws WxPayException {
    return this.requestV3(url, httpPost);
  }

  @Override
  public String requestV3(String url, HttpRequestBase httpRequest) throws WxPayException {
    this.configureRequest(httpRequest);
    CloseableHttpClient httpClient = this.createApiV3HttpClient();
    try (CloseableHttpResponse response = httpClient.execute(httpRequest)) {
      //v3已经改为通过状态码判断200 204 成功
      int statusCode = response.getStatusLine().getStatusCode();
      //post方法有可能会没有返回值的情况
      String responseString = null;
      if (response.getEntity() != null) {
        responseString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
      }

      if (HttpStatus.SC_OK == statusCode || HttpStatus.SC_NO_CONTENT == statusCode || HttpStatus.SC_ACCEPTED == statusCode) {
        log.info("\n【请求地址】：{}\n【响应状态码】：{}", logUrl(url), statusCode);
        return responseString;
      }

      //有错误提示信息返回
      JsonObject jsonObject = GsonParser.parse(responseString);
      throw convertException(jsonObject);
    } catch (Exception e) {
      log.error("\n【请求地址】：{}\n【异常类型】：{}", logUrl(url), e.getClass().getSimpleName());
      throw (e instanceof WxPayException) ? (WxPayException) e : new WxPayException(e.getMessage(), e);
    } finally {
      httpRequest.releaseConnection();
    }
  }

  @Override
  public String getV3(String url) throws WxPayException {
    if (this.getConfig().isStrictlyNeedWechatPaySerial()) {
      return getV3WithWechatPaySerial(url);
    }
    HttpGet httpGet = new HttpGet(url);
    return this.requestV3(url, httpGet);
  }

  @Override
  public String getV3WithWechatPaySerial(String url) throws WxPayException {
    HttpGet httpGet = new HttpGet(url);
    return this.requestV3(url, httpGet);
  }

  @Override
  public InputStream downloadV3(String url) throws WxPayException {
    this.checkV3SandboxNotSupported();
    HttpGet httpGet = new WxPayV3DownloadHttpGet(url);
    this.configureRequest(httpGet);
    if (isImageDownloadUrl(url)) {
      httpGet.setHeader(ACCEPT, "*/*");
    }
    CloseableHttpClient httpClient = this.createApiV3HttpClient();
    CloseableHttpResponse response = null;
    try {
      response = httpClient.execute(httpGet);
      int statusCode = response.getStatusLine().getStatusCode();
      Header contentType = response.getFirstHeader(HttpHeaders.CONTENT_TYPE);
      boolean isJsonContentType = contentType != null && ContentType.APPLICATION_JSON.getMimeType()
        .equals(ContentType.parse(contentType.getValue()).getMimeType());
      HttpEntity entity = response.getEntity();
      if (entity == null) {
        throw new WxPayException("微信支付下载响应为空");
      }
      if ((statusCode == HttpStatus.SC_OK || statusCode == HttpStatus.SC_NO_CONTENT) && !isJsonContentType) {
        log.info("微信支付文件下载，响应状态码：{}", statusCode);
        return downloadStream(httpGet, response, entity.getContent());
      }
      throw convertException(GsonParser.parse(EntityUtils.toString(entity, StandardCharsets.UTF_8)));
    } catch (Exception e) {
      try {
        if (response != null) {
          response.close();
        }
      } catch (IOException closeError) {
        e.addSuppressed(closeError);
      } finally {
        httpGet.releaseConnection();
      }
      log.error("微信支付文件下载失败，异常类型：{}", e.getClass().getSimpleName());
      throw (e instanceof WxPayException) ? (WxPayException) e : new WxPayException(e.getMessage(), e);
    }
  }

  private static InputStream downloadStream(HttpGet request, CloseableHttpResponse response, InputStream content) {
    return new FilterInputStream(content) {
      private boolean closed;

      @Override
      public synchronized void close() throws IOException {
        if (closed) {
          return;
        }
        closed = true;
        try (CloseableHttpResponse ignored = response) {
          super.close();
        } finally {
          request.releaseConnection();
        }
      }
    };
  }

  @Override
  public String putV3(String url, String requestStr) throws WxPayException {
    HttpPut httpPut = new HttpPut(url);
    StringEntity entity = createEntry(requestStr);
    httpPut.setEntity(entity);
    return requestV3(url, httpPut);
  }

  @Override
  public String deleteV3(String url) throws WxPayException {
    HttpDelete httpDelete = new HttpDelete(url);
    return requestV3(url, httpDelete);
  }

  /**
   * 执行 v3 请求并按照状态码解析响应，失败时抛出带错误码的异常
   *
   * @param url             请求地址
   * @param requestStr      请求数据，仅用于日志
   * @param httpRequestBase 已构造好的请求
   * @return 响应内容，可能为 null
   * @throws WxPayException 请求失败或微信返回错误信息
   */
  protected String requestV3(String url, String requestStr, HttpRequestBase httpRequestBase) throws WxPayException {
    this.checkV3SandboxNotSupported();
    CloseableHttpClient httpClient = this.createApiV3HttpClient();
    try (CloseableHttpResponse response = httpClient.execute(httpRequestBase)) {
      //v3已经改为通过状态码判断200 204 成功
      int statusCode = response.getStatusLine().getStatusCode();
      //post方法有可能会没有返回值的情况
      String responseString = null;
      if (response.getEntity() != null) {
        responseString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
      }

      if (HttpStatus.SC_OK == statusCode || HttpStatus.SC_NO_CONTENT == statusCode || HttpStatus.SC_ACCEPTED == statusCode) {
        if (isSensitiveV3Url(url)) {
          log.info("\n【请求地址】：{}\n【响应状态码】：{}", logUrl(url), statusCode);
        } else {
          this.logRequestAndResponse(url, requestStr, responseString);
        }
        return responseString;
      }

      //有错误提示信息返回
      JsonObject jsonObject = GsonParser.parse(responseString);
      throw convertException(jsonObject);
    } catch (Exception e) {
      if (isSensitiveV3Url(url)) {
        log.error("\n【请求地址】：{}\n【异常类型】：{}", logUrl(url), e.getClass().getSimpleName());
      } else {
        this.logError(url, requestStr, e);
      }
      throw (e instanceof WxPayException) ? (WxPayException) e : new WxPayException(e.getMessage(), e);
    } finally {
      httpRequestBase.releaseConnection();
    }
  }

  /**
   * 为 v3 请求设置公共请求头和超时配置
   *
   * @param request 待配置的请求
   */
  protected void configureRequest(HttpRequestBase request) {
    this.checkV3SandboxNotSupported();
    String serialNumber = getWechatPaySerial(getConfig());
    String method = request.getMethod();
    request.addHeader(ACCEPT, APPLICATION_JSON);
    if (!method.equals("POST")) {
      request.addHeader(CONTENT_TYPE, APPLICATION_JSON);
    }
    request.addHeader(WECHAT_PAY_SERIAL, serialNumber);

    request.setConfig(this.createRequestConfig());
  }

  /**
   * 获取 v3 接口使用的 http 客户端，未初始化时先初始化
   *
   * @return v3 接口的 http 客户端
   * @throws WxPayException 初始化失败
   */
  protected CloseableHttpClient createApiV3HttpClient() throws WxPayException {
    CloseableHttpClient apiV3HttpClient = this.getConfig().getApiV3HttpClient();
    if (null == apiV3HttpClient) {
      return this.getConfig().initApiV3HttpClient();
    }
    return apiV3HttpClient;
  }

  /**
   * 构造带有代理、SSL 和自定义配置的 http 客户端构造器
   *
   * @param useKey 是否需要使用证书
   * @return http 客户端构造器
   * @throws WxPayException 初始化 SSL 上下文失败
   */
  protected HttpClientBuilder createHttpClientBuilder(boolean useKey) throws WxPayException {
    HttpClientBuilder httpClientBuilder = HttpClients.custom();
    if (useKey) {
      this.initSSLContext(httpClientBuilder);
    }

    if (StringUtils.isNotBlank(this.getConfig().getHttpProxyHost()) && this.getConfig().getHttpProxyPort() > 0) {
      if (StringUtils.isEmpty(this.getConfig().getHttpProxyUsername())) {
        this.getConfig().setHttpProxyUsername("whatever");
      }

      // 使用代理服务器 需要用户认证的代理服务器
      CredentialsProvider provider = new BasicCredentialsProvider();
      provider.setCredentials(new AuthScope(this.getConfig().getHttpProxyHost(),
          this.getConfig().getHttpProxyPort()),
        new UsernamePasswordCredentials(this.getConfig().getHttpProxyUsername(),
          this.getConfig().getHttpProxyPassword()));
      httpClientBuilder.setDefaultCredentialsProvider(provider)
        .setProxy(new HttpHost(this.getConfig().getHttpProxyHost(), this.getConfig().getHttpProxyPort()));
    }

    // 提供自定义httpClientBuilder的能力
    Optional.ofNullable(getConfig().getHttpClientBuilderCustomizer()).ifPresent(e -> {
      e.customize(httpClientBuilder);
    });

    return httpClientBuilder;
  }

  /**
   * 构造 json 请求体的 post 请求
   *
   * @param url        请求地址
   * @param requestStr 请求数据
   * @return post 请求
   */
  protected HttpPost createHttpPost(String url, String requestStr) {
    HttpPost httpPost = new HttpPost(url);
    httpPost.setEntity(createEntry(requestStr));
    httpPost.setConfig(this.createRequestConfig());
    return httpPost;
  }

  /**
   * 构造指定 mimeType 请求体的 post 请求
   *
   * @param url        请求地址
   * @param requestStr 请求数据
   * @param mimeType   请求体类型
   * @return post 请求
   * @throws WxPayException 构造失败
   */
  protected HttpPost createHttpPost(String url, String requestStr, String mimeType) throws WxPayException {
    HttpPost httpPost = new HttpPost(url);
    httpPost.setEntity(createEntry(requestStr, mimeType));
    httpPost.setConfig(this.createRequestConfig());
    return httpPost;
  }

  /**
   * 按照配置构造请求的超时设置
   *
   * @return 请求配置
   */
  protected RequestConfig createRequestConfig() {
    return RequestConfig.custom()
      .setConnectionRequestTimeout(this.getConfig().getHttpConnectionTimeout())
      .setConnectTimeout(this.getConfig().getHttpConnectionTimeout())
      .setSocketTimeout(this.getConfig().getHttpTimeout())
      .build();
  }

  /**
   * 记录请求和响应数据
   *
   * @param url         请求地址
   * @param requestStr  请求数据
   * @param responseStr 响应数据
   */
  protected void logRequestAndResponse(String url, String requestStr, String responseStr) {
    log.info("\n【请求地址】：{}\n【请求数据】：{}\n【响应数据】：{}", url, requestStr, responseStr);
  }

  /**
   * 记录请求异常信息
   *
   * @param url        请求地址
   * @param requestStr 请求数据
   * @param e          异常
   */
  protected void logError(String url, String requestStr, Exception e) {
    log.error("\n【请求地址】：{}\n【请求数据】：{}\n【异常信息】：{}", url, requestStr, e.getMessage());
  }

  protected static StringEntity createEntry(String requestStr) {
    return new StringEntity(requestStr, ContentType.create(APPLICATION_JSON, StandardCharsets.UTF_8));
  }

  protected static StringEntity createEntry(String requestStr, String mimeType) {
    return new StringEntity(requestStr, ContentType.create(mimeType, StandardCharsets.UTF_8));
  }

  private void initSSLContext(HttpClientBuilder httpClientBuilder) throws WxPayException {
    SSLContext sslContext = this.getConfig().getSslContext();
    if (null == sslContext) {
      sslContext = this.getConfig().initSSLContext();
    }

    httpClientBuilder.setSSLSocketFactory(new SSLConnectionSocketFactory(sslContext,
      new DefaultHostnameVerifier()));
  }

  private WxPayException convertException(JsonObject jsonObject) {
    //TODO 这里考虑使用新的适用于V3的异常
    JsonElement codeElement = jsonObject.get("code");
    String code = codeElement == null ? null : codeElement.getAsString();
    String message = jsonObject.get("message").getAsString();
    WxPayException wxPayException = new WxPayException(message);
    wxPayException.setErrCode(code);
    wxPayException.setErrCodeDes(message);
    return wxPayException;
  }

  /**
   * 兼容微信支付公钥模式
   */
  private String getWechatPaySerial(WxPayConfig wxPayConfig) {
    if (StringUtils.isNotBlank(wxPayConfig.getPublicKeyId())) {
      return wxPayConfig.getPublicKeyId();
    }

    try {
      return wxPayConfig.getVerifier().getValidCertificate().getSerialNumber().toString(16).toUpperCase();
    } catch (Exception e) {
      log.warn("Failed to get certificate serial number: {}", e.getMessage());
      // 返回空字符串而不是抛出异常，让请求继续进行，由微信服务器判断是否需要Wechatpay-Serial
      return "";
    }
  }

  private static boolean isImageDownloadUrl(String url) {
    try {
      String path = URI.create(url).getPath();
      return path != null && path.contains("/v3/merchant-service/images/");
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  private static boolean isSensitiveV3Url(String url) {
    String path = java.net.URI.create(url).getPath();
    return path.contains("/v3/brand/") || path.contains("/v3/marketing/partner/product-coupon/")
      || path.contains("/v3/brand-basic/partner/brands/")
      || path.contains("/v3/merchant-risk-manage/violation-notifications")
      || path.contains("/v3/businesscircle/")
      || path.contains("/v3/marketing/paygiftactivity/")
      || path.contains("/v3/marketing/partner/delivery-plan/")
      || path.contains("/v3/marketing/partnerships")
      || path.contains("/v3/fund-app/mch-transfer/elecsign/")
      || path.contains("/v3/global/merchants")
      || path.contains("/v3/global/customs/")
      || path.contains("/v3/global/profit-sharing/")
      || path.contains("/v3/global/settle/deposit-orders/")
      || path.contains("/v3/global/refund/")
      || path.contains("/v3/global/micropay/")
      || path.contains("/v3/global/refunds")
      || path.contains("/v3/global/papay/")
      || path.contains("/v3/global/transactions/")
      || path.contains("/v3/mchalterapply/")
      || path.contains("/v3/smartguide/")
      || path.contains("/v3/security/")
      || path.contains("/v3/vehicle/")
      || path.contains("/apply-abnormal-refund")
      || path.contains("/v3/funds-to-oversea/")
      || path.contains("/v3/parking/reminders/")
      || path.contains("/v3/compliance/inactive-merchant-identity-verification/")
      || path.contains("/v3/mobileplus/")
      || path.contains("/v3/ecommerce/account/apply-cancel-withdraw")
      || path.contains("/v3/mch_operate/risk/withdrawl-apply")
      || path.contains("/v3/ecommerce/subject-sub-merchants")
      || path.contains("/response-immediate-service")
      || path.contains("/v3/ecommerce/applyments/")
      || path.contains("/v3/ecommerce/fund/withdraw")
      || path.contains("/v3/ecommerce/profitsharing/")
      || path.contains("/v3/payscore/")
      || path.contains("/v3/merchant-service/complaints-v2")
      || path.contains("/v3/new-tax-control-fapiao/")
      || path.contains("/v3/applyment4sub/")
      || path.contains("/v3/apply4sub/")
      || path.contains("/v3/apply4subject/")
      || path.contains("/v3/ecommerce/account/cancel-applications")
      || path.contains("/v3/ecommerce/fund/balance")
      || path.contains("/v3/ecommerce/fund/enddaybalance")
      || path.contains("/v3/mch-operation-manage/")
      || path.contains("/v3/marketing/favor/")
      || path.contains("/v3/goldplan/")
      || path.contains("/v3/med-ins/")
      || path.contains("/v3/papay/")
      || path.contains("/v3/ecommerce/bill/fundflowbill");
  }

  private static String logUrl(String url) {
    if (url.contains("/v3/fund-app/mch-transfer/elecsign/")) {
      return "[transfer-elecsign]";
    }
    if (url.contains("/v3/bill/sub-merchant-fundflowbill")) {
      return "[sub-merchant-fundflowbill]";
    }
    if (url.contains("/v3/smartguide/")) {
      return "[smartguide]";
    }
    if (url.contains("/v3/mchalterapply/")) {
      return "[mchalterapply]";
    }
    if (url.contains("/v3/global/transactions/")) {
      return "[global-transactions]";
    }
    if (url.contains("/v3/global/papay/")) {
      return "[global-papay]";
    }
    if (url.contains("/v3/global/refunds")) {
      return "[global-refunds]";
    }
    if (url.contains("/v3/global/micropay/")) {
      return "[global-micropay]";
    }
    if (url.contains("/v3/global/refund/")) {
      return "[global-refund-balance]";
    }
    if (url.contains("/v3/global/settle/settlements")) {
      return "[global-settlements]";
    }
    if (url.contains("/v3/global/settle/deposit-orders/")) {
      return "[global-deposit]";
    }
    if (url.contains("/v3/global/profit-sharing/")) {
      return "[global-profit-sharing]";
    }
    if (url.contains("/v3/global/customs/")) {
      return "[global-customs]";
    }
    if (url.contains("/v3/global/merchants")) {
      return "[global-merchants]";
    }
    if (url.contains("/v3/marketing/partnerships")) {
      return "[partnership]";
    }
    if (url.contains("/v3/marketing/partner/delivery-plan/")) {
      return "[deliveryplan]";
    }
    if (url.contains("/v3/marketing/paygiftactivity/")) {
      return "[paygift]";
    }
    if (url.contains("/v3/businesscircle/")) {
      return "[businesscircle]";
    }
    if (url.contains("/v3/brand/card/")) {
      return "[brand-card]";
    }
    if (url.contains("/v3/brand-basic/partner/brands/")) {
      return "[brand-authorities]";
    }
    if (url.contains("/v3/brand/partner/card-member/")) {
      return "[brand-member-card]";
    }
    if (url.contains("/v3/brand/partner/store/")) {
      return "[brand-store]";
    }
    if (url.contains("/v3/brand/applyments")) {
      return "[brand-applyments]";
    }
    if (url.contains("/v3/brand/profitsharing/")) {
      return "[brand-profitsharing]";
    }
    if (url.contains("/v3/mch-operation-manage/")) {
      return "[mch-operation-manage]";
    }
    if (url.contains("/v3/marketing/favor/")) {
      return "[marketing-favor]";
    }
    if (url.contains("/v3/goldplan/")) {
      return "[goldplan]";
    }
    if (url.contains("/v3/med-ins/")) {
      return "[med-ins]";
    }
    if (url.contains("/v3/papay/")) {
      return "[papay]";
    }
    if (url.contains("/v3/ecommerce/bill/fundflowbill")) {
      return "[ecommerce-fundflowbill]";
    }
    if (url.contains("/v3/security/")) {
      return "[security]";
    }
    if (url.contains("/v3/vehicle/")) {
      return "[vehicle-parking]";
    }
    if (url.contains("/v3/refund/domestic/refunds/") && url.contains("/apply-abnormal-refund")) {
      return "[domestic-abnormal-refund]";
    }
    if (url.contains("/apply-abnormal-refund")) {
      return "[ecommerce-abnormal-refund]";
    }
    if (url.contains("/v3/funds-to-oversea/")) {
      return "[funds-to-oversea]";
    }
    if (url.contains("/v3/parking/reminders/")) {
      return "[parking-reminders]";
    }
    if (url.contains("/v3/compliance/inactive-merchant-identity-verification/")) {
      return "[inactive-merchant-identity]";
    }
    if (url.contains("/v3/mobileplus/")) {
      return "[mobileplus]";
    }
    if (url.contains("/v3/ecommerce/account/apply-cancel-withdraw")) {
      return "[ecommerce-apply-cancel-withdraw]";
    }
    if (url.contains("/v3/mch_operate/risk/withdrawl-apply")) {
      return "[risk-withdrawl-apply]";
    }
    if (url.contains("/v3/ecommerce/subject-sub-merchants")) {
      return "[ecommerce-subject-sub-merchants]";
    }
    if (url.contains("/response-immediate-service")) {
      return "[complaint-response-immediate-service]";
    }
    if (url.contains("/v3/ecommerce/applyments/")) {
      return "[ecommerce-applyments]";
    }
    if (url.contains("/v3/ecommerce/fund/withdraw")) {
      return "[ecommerce-fund-withdraw]";
    }
    if (url.contains("/v3/ecommerce/profitsharing/")) {
      return "[ecommerce-profitsharing]";
    }
    if (url.contains("/v3/payscore/")) {
      return "[payscore]";
    }
    if (url.contains("/v3/merchant-service/complaints-v2")) {
      return "[complaints-v2]";
    }
    if (url.contains("/v3/new-tax-control-fapiao/")) {
      return "[new-tax-control-fapiao]";
    }
    if (url.contains("/v3/applyment4sub/") || url.contains("/v3/apply4sub/") || url.contains("/v3/apply4subject/")) {
      return "[applyment]";
    }
    if (url.contains("/v3/ecommerce/account/cancel-applications")) {
      return "[ecommerce-account-cancel]";
    }
    if (url.contains("/v3/ecommerce/fund/balance") || url.contains("/v3/ecommerce/fund/enddaybalance")) {
      return "[ecommerce-fund-balance]";
    }
    // 商品券路径和查询串中可能包含用户标识、券码和分页凭证。
    return url.contains("/v3/marketing/partner/product-coupon/") ? "[product-coupon]" : url;
  }

  @Override
  public void downloadGlobalStatement(String date, boolean institution, String subMchId, File target)
    throws WxPayException, IOException {
    String url = GlobalStatement.url(getConfig(), date, institution, subMchId);
    HttpGet request = new WxPayV3DownloadHttpGet(url);
    configureRequest(request);
    try (CloseableHttpResponse response = createApiV3HttpClient().execute(request)) {
      HttpEntity entity = response.getEntity();
      if (entity == null) {
        throw new WxPayException("境外对账单应答为空");
      }
      Header type = response.getFirstHeader(HttpHeaders.CONTENT_TYPE);
      if (type != null && APPLICATION_JSON.equalsIgnoreCase(ContentType.parse(type.getValue()).getMimeType())) {
        throw convertException(GsonParser.parse(EntityUtils.toString(entity, StandardCharsets.UTF_8)));
      }
      if (response.getStatusLine().getStatusCode() != HttpStatus.SC_OK) {
        throw new WxPayException("境外对账单下载失败");
      }
      GlobalStatement.save(response, getConfig(), target);
    } finally {
      request.releaseConnection();
    }
  }

  protected String executeV2Get(String url, CloseableHttpClient client) throws WxPayException {
    HttpGet request = new HttpGet(url);
    request.setConfig(RequestConfig.copy(createRequestConfig()).setRedirectsEnabled(false).build());
    try (CloseableHttpResponse response = client.execute(request)) {
      if (response.getStatusLine().getStatusCode() != HttpStatus.SC_OK || response.getEntity() == null) {
        throw new WxPayException("微信支付 V2 GET 请求失败或应答为空");
      }
      String result = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
      if (StringUtils.isBlank(result)) {
        throw new WxPayException("微信支付 V2 GET 应答为空");
      }
      return result;
    } catch (IOException e) {
      throw new WxPayException("微信支付 V2 GET 请求失败", e);
    } finally {
      request.releaseConnection();
    }
  }
}
