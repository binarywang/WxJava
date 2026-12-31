package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.WxPayApiData;
import com.github.binarywang.wxpay.bean.ecommerce.FundBillRequest;
import com.github.binarywang.wxpay.bean.ecommerce.FundBillResult;
import com.github.binarywang.wxpay.bean.request.WxPayApplyAbnormalRefundV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.AiPayService;
import com.github.binarywang.wxpay.service.BrandApplymentService;
import com.github.binarywang.wxpay.service.BrandCardService;
import com.github.binarywang.wxpay.service.BrandMemberCardService;
import com.github.binarywang.wxpay.service.BrandStoreService;
import com.github.binarywang.wxpay.service.BrandProfitSharingService;
import com.github.binarywang.wxpay.service.CustomDeclarationService;
import com.github.binarywang.wxpay.service.DeliveryPlanService;
import com.github.binarywang.wxpay.service.FundsToOverseaService;
import com.github.binarywang.wxpay.service.GlobalMerchantService;
import com.github.binarywang.wxpay.service.GlobalPapayService;
import com.github.binarywang.wxpay.service.GlobalProfitSharingService;
import com.github.binarywang.wxpay.service.GlobalRefundService;
import com.github.binarywang.wxpay.service.GlobalTransactionService;
import com.github.binarywang.wxpay.service.InactiveMerchantIdentityService;
import com.github.binarywang.wxpay.service.MarketingPartnershipService;
import com.github.binarywang.wxpay.service.MerchantSubjectAlterService;
import com.github.binarywang.wxpay.service.MerchantViolationService;
import com.github.binarywang.wxpay.service.MobilePlusService;
import com.github.binarywang.wxpay.service.ParkingReminderService;
import com.github.binarywang.wxpay.service.PayGiftActivityService;
import com.github.binarywang.wxpay.service.ProductCouponService;
import com.github.binarywang.wxpay.service.SecurityService;
import com.github.binarywang.wxpay.service.SmartGuideService;
import com.github.binarywang.wxpay.service.VehicleParkingService;
import jodd.http.HttpConnectionProvider;
import jodd.http.HttpRequest;
import jodd.http.HttpResponse;
import jodd.http.ProxyInfo;
import jodd.http.ProxyInfo.ProxyType;
import jodd.http.net.SSLSocketHttpConnectionProvider;
import jodd.http.net.SocketHttpConnectionProvider;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;

import javax.net.ssl.SSLContext;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 微信支付请求实现类，jodd-http实现.
 * Created by Binary Wang on 2016/7/28.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Slf4j
public class WxPayServiceJoddHttpImpl extends BaseWxPayServiceImpl {
  /** Jodd 尚不支持 APIv3，品牌服务不能通过该客户端执行。 */
  @Override
  public BrandApplymentService getBrandApplymentService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 品牌入驻，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public BrandStoreService getBrandStoreService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 品牌门店，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public ProductCouponService getProductCouponService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 商品券，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public BrandProfitSharingService getBrandProfitSharingService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 品牌分账，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public byte[] postForBytes(String url, String requestStr, boolean useKey) throws WxPayException {
    try {
      HttpRequest request = this.buildHttpRequest(url, requestStr, useKey);
      byte[] responseBytes = request.send().bodyBytes();
      final String responseString = Base64.getEncoder().encodeToString(responseBytes);
      log.info("\n【请求地址】：{}\n【请求数据】：{}\n【响应数据(Base64编码后)】：{}", url, requestStr, responseString);
      if (this.getConfig().isIfSaveApiData()) {
        wxApiData.set(new WxPayApiData(url, requestStr, responseString, null));
      }
      return responseBytes;
    } catch (Exception e) {
      log.error("\n【请求地址】：{}\n【请求数据】：{}\n【异常信息】：{}", url, requestStr, e.getMessage());
      wxApiData.set(new WxPayApiData(url, requestStr, null, e.getMessage()));
      throw new WxPayException(e.getMessage(), e);
    }
  }

  @Override
  public String post(String url, String requestStr, boolean useKey) throws WxPayException {
    try {
      HttpRequest request = this.buildHttpRequest(url, requestStr, useKey);
      String responseString = this.getResponseString(request.send());
      if (isSensitiveV2Url(url)) {
        wxApiData.remove();
        return responseString;
      }

      log.info("\n【请求地址】：{}\n【请求数据】：{}\n【响应数据】：{}", url, requestStr, responseString);
      if (this.getConfig().isIfSaveApiData()) {
        wxApiData.set(new WxPayApiData(url, requestStr, responseString, null));
      }
      return responseString;
    } catch (Exception e) {
      if (isSensitiveV2Url(url)) {
        wxApiData.remove();
        throw new WxPayException("微信支付 V2 请求失败", e);
      }
      log.error("\n【请求地址】：{}\n【请求数据】：{}\n【异常信息】：{}", url, requestStr, e.getMessage());
      wxApiData.set(new WxPayApiData(url, requestStr, null, e.getMessage()));
      throw new WxPayException(e.getMessage(), e);
    }
  }

  @Override
  public String post(String url, String requestStr, boolean useKey, String mimeType) throws WxPayException {
    try {
      HttpRequest request = this.buildHttpRequest(url, requestStr, useKey, mimeType);
      String responseString = this.getResponseString(request.send());
      if (isSensitiveV2Url(url)) {
        wxApiData.remove();
        return responseString;
      }

      log.info("\n【请求地址】：{}\n【请求数据】：{}\n【响应数据】：{}", url, requestStr, responseString);
      if (this.getConfig().isIfSaveApiData()) {
        wxApiData.set(new WxPayApiData(url, requestStr, responseString, null));
      }
      return responseString;
    } catch (Exception e) {
      if (isSensitiveV2Url(url)) {
        wxApiData.remove();
        throw new WxPayException("微信支付 V2 请求失败", e);
      }
      log.error("\n【请求地址】：{}\n【请求数据】：{}\n【异常信息】：{}", url, requestStr, e.getMessage());
      wxApiData.set(new WxPayApiData(url, requestStr, null, e.getMessage()));
      throw new WxPayException(e.getMessage(), e);
    }
  }

  @Override
  public String postV3(String url, String requestStr) throws WxPayException {
    return null;
  }

  @Override
  public String patchV3(String url, String requestStr) throws WxPayException {
    return null;
  }

  @Override
  public String postV3WithWechatpaySerial(String url, String requestStr) throws WxPayException {
    return null;
  }

  @Override
  public String postV3(String url, HttpPost httpPost) throws WxPayException {
    return null;
  }

  @Override
  public String requestV3(String url, HttpRequestBase httpRequest) throws WxPayException {
    return null;
  }

  @Override
  public String getV3(String url) throws WxPayException {
    return null;
  }

  @Override
  public String getV3WithWechatPaySerial(String url) throws WxPayException {
    return null;
  }

  @Override
  public InputStream downloadV3(String url) throws WxPayException {
    return null;
  }

  @Override
  public String putV3(String url, String requestStr) throws WxPayException {
    return null;
  }

  @Override
  public String deleteV3(String url) throws WxPayException {
    return null;
  }

  private HttpRequest buildHttpRequest(String url, String requestStr, boolean useKey) throws WxPayException {
    HttpRequest request = HttpRequest
      .post(url)
      .timeout(this.getConfig().getHttpTimeout())
      .connectionTimeout(this.getConfig().getHttpConnectionTimeout())
      .bodyText(requestStr);

    if (useKey) {
      SSLContext sslContext = this.getConfig().getSslContext();
      if (null == sslContext) {
        sslContext = this.getConfig().initSSLContext();
      }
      final SSLSocketHttpConnectionProvider provider = new SSLSocketHttpConnectionProvider(sslContext);
      request.withConnectionProvider(provider);
    }

    configureProxy(request);
    return request;
  }

  private HttpRequest buildHttpRequest(String url, String requestStr, boolean useKey, String mimeType) throws WxPayException {
    HttpRequest request = HttpRequest
      .post(url)
      .contentType(mimeType)
      .timeout(this.getConfig().getHttpTimeout())
      .connectionTimeout(this.getConfig().getHttpConnectionTimeout())
      .bodyText(requestStr);

    if (useKey) {
      SSLContext sslContext = this.getConfig().getSslContext();
      if (null == sslContext) {
        sslContext = this.getConfig().initSSLContext();
      }
      final SSLSocketHttpConnectionProvider provider = new SSLSocketHttpConnectionProvider(sslContext);
      request.withConnectionProvider(provider);
    }

    configureProxy(request);
    return request;
  }

  private String getResponseString(HttpResponse response) throws WxPayException {
    try {
      log.debug("【微信服务器响应头信息】：\n{}", response.toString(false));
    } catch (NullPointerException e) {
      log.warn("HttpResponse.toString() 居然抛出空指针异常了", e);
    }

    String responseString = response.bodyText();

    if (StringUtils.isBlank(responseString)) {
      throw new WxPayException("响应信息为空");
    }

    if (StringUtils.isBlank(response.charset())) {
      responseString = new String(responseString.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
    }

    return responseString;
  }

  @Override
  public SmartGuideService getSmartGuideService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 支付即服务人员管理，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public MerchantSubjectAlterService getMerchantSubjectAlterService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 商户主体资料变更，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public FundBillResult applySubMerchantFundFlowBill(String subMchid, FundBillRequest request) {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 子商户资金账单，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public GlobalPapayService getGlobalPapayService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 境外委托代扣，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public GlobalRefundService getGlobalRefundService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 境外交易退款，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public GlobalTransactionService getGlobalTransactionService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 境外订单及付款码支付，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public GlobalProfitSharingService getGlobalProfitSharingService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 境外分账，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public CustomDeclarationService getCustomDeclarationService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 境外报关，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public GlobalMerchantService getGlobalMerchantService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 境外子商户管理，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  private void configureProxy(HttpRequest request) {
    if (StringUtils.isNotBlank(this.getConfig().getHttpProxyHost()) && this.getConfig().getHttpProxyPort() > 0) {
      if (StringUtils.isEmpty(this.getConfig().getHttpProxyUsername())) {
        this.getConfig().setHttpProxyUsername("whatever");
      }

      ProxyInfo httpProxy = new ProxyInfo(ProxyType.HTTP, this.getConfig().getHttpProxyHost(), this.getConfig().getHttpProxyPort(),
        this.getConfig().getHttpProxyUsername(), this.getConfig().getHttpProxyPassword());
      HttpConnectionProvider provider = request.connectionProvider();
      if (null == provider) {
        provider = new SocketHttpConnectionProvider();
      }
      provider.useProxy(httpProxy);
      request.withConnectionProvider(provider);
    }
  }

  @Override
  public String getV2(String url) throws WxPayException {
    wxApiData.remove();
    HttpResponse response = null;
    try {
      HttpRequest request = HttpRequest.get(url).followRedirects(false)
        .timeout(getConfig().getHttpTimeout()).connectionTimeout(getConfig().getHttpConnectionTimeout());
      configureProxy(request);
      response = request.send();
      if (response.statusCode() != 200) {
        throw new WxPayException("微信支付 V2 GET 请求失败");
      }
      String result = new String(response.bodyBytes(), StandardCharsets.UTF_8);
      if (StringUtils.isBlank(result)) {
        throw new WxPayException("微信支付 V2 GET 应答为空");
      }
      return result;
    } catch (RuntimeException e) {
      throw new WxPayException("微信支付 V2 GET 请求失败", e);
    } finally {
      if (response != null) {
        response.close();
      }
    }
  }

  @Override
  public MarketingPartnershipService getMarketingPartnershipService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 代金券和商家券的委托营销授权，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public DeliveryPlanService getDeliveryPlanService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 服务商商品券投放计划，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public PayGiftActivityService getPayGiftActivityService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 支付有礼存量活动管理，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public BrandCardService getBrandCardService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 服务商商家名片配置和交易连接规则，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public BrandMemberCardService getBrandMemberCardService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 商家名片品牌会员卡，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public MerchantViolationService getMerchantViolationService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 存量商户平台处置通知，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public SecurityService getSecurityService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 安全工具，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public VehicleParkingService getVehicleParkingService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 微信支付分停车服务，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public InactiveMerchantIdentityService getInactiveMerchantIdentityService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 不活跃商户身份核实，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public FundsToOverseaService getFundsToOverseaService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 平台收付通跨境付款，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public ParkingReminderService getParkingReminderService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 停车缴费提醒服务，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public AiPayService getAiPayService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 AI 支付预下单协议，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public MobilePlusService getMobilePlusService() {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 高速手机+免密支付，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public WxPayRefundV3Result applyAbnormalRefundV3(WxPayApplyAbnormalRefundV3Request request) {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 发起异常退款，请使用 ApacheHttp 或 HttpComponents 客户端");
  }

  @Override
  public WxPayRefundV3Result applyAbnormalRefundV3(String refundId, WxPayApplyAbnormalRefundV3Request request) {
    throw new UnsupportedOperationException("Jodd 客户端不支持 APIv3 发起异常退款，请使用 ApacheHttp 或 HttpComponents 客户端");
  }
}
