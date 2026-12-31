package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.*;
import cn.binarywang.wx.miniapp.bean.WxMaApiResponse;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.executor.ApiSignaturePostRequestExecutor;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.PSSParameterSpec;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.function.Function;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.bean.WxAccessToken;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxMaErrorMsgEnum;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.executor.CommonUploadRequestExecutor;
import me.chanjar.weixin.common.service.WxImgProcService;
import me.chanjar.weixin.common.service.WxOcrService;
import me.chanjar.weixin.common.util.DataUtils;
import me.chanjar.weixin.common.util.crypto.SHA1;
import me.chanjar.weixin.common.util.http.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import org.apache.commons.lang3.StringUtils;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * @see #doGetAccessTokenRequest
 */
@Slf4j
public abstract class BaseWxMaServiceImpl<H, P> implements WxMaService, RequestHttp<H, P> {
  /**
   * 开启API签名验证后需要API签名的接口，根据 https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/
   * 整理，uri包含下这些字符串且配置了api signature aes ras key 自动用签名接口
   */
  protected static final String[] urlPathSupportApiSignature =
      new String[] {
        "cgi-bin/clear_quota",
        "cgi-bin/openapi/quota/get",
        "cgi-bin/openapi/rid/get",
        "wxa/getpluginopenpid",
        "wxa/business/checkencryptedmsg",
        "wxa/business/getuserencryptkey",
        "wxa/business/getuserphonenumber",
        "wxa/getwxacode",
        "wxa/getwxacodeunlimit",
        "cgi-bin/wxaapp/createwxaqrcode",
        "cgi-bin/message/custom/send",
        "cgi-bin/message/wxopen/updatablemsg/send",
        "wxaapi/newtmpl/deltemplate",
        "cgi-bin/message/subscribe/send",
        "wxaapi/newtmpl/addtemplate",
        "wxa/msg_sec_check",
        "wxa/media_check_async",
        "wxa/getuserriskrank",
        "datacube/getweanalysisappidweeklyretaininfo",
        "datacube/getweanalysisappidmonthlyretaininfo",
        "datacube/getweanalysisappiddailyretaininfo",
        "datacube/getweanalysisappidmonthlyvisittrend",
        "datacube/getweanalysisappiddailyvisittrend",
        "datacube/getweanalysisappidweeklyvisittrend",
        "datacube/getweanalysisappiddailysummarytrend",
        "datacube/getweanalysisappidvisitpage",
        "datacube/getweanalysisappiduserportrait",
        "wxa/business/performance/boot",
        "datacube/getweanalysisappidvisitdistribution",
        "wxa/getwxadevinfo",
        "wxaapi/log/get_performance",
        "wxaapi/log/jserr_detail",
        "wxaapi/log/jserr_list",
        "wxa/devplugin",
        "wxa/plugin",
        "cgi-bin/express/business/account/getall",
        "cgi-bin/express/business/delivery/getall",
        "cgi-bin/express/business/printer/getall",
        "wxa/servicemarket",
        "cgi-bin/soter/verify_signature"
      };

  protected static final Gson GSON = new Gson();
  private final WxMaMsgService kefuService = new WxMaMsgServiceImpl(this);
  private final WxMaMediaService materialService = new WxMaMediaServiceImpl(this);
  private final WxMaUserService userService = new WxMaUserServiceImpl(this);
  private final WxMaQrcodeService qrCodeService = new WxMaQrcodeServiceImpl(this);
  private final WxMaSchemeService schemeService = new WxMaSchemeServiceImpl(this);
  private final WxMaAnalysisService analysisService = new WxMaAnalysisServiceImpl(this);
  private final WxMaCodeService codeService = new WxMaCodeServiceImpl(this);
  private final WxMaCustomserviceWorkService customserviceWorkService = new WxMaCustomserviceWorkServiceImpl(this);
  private final WxMaKefuService maKefuService = new WxMaKefuServiceImpl(this);
  private final WxMaInternetService internetService = new WxMaInternetServiceImpl(this);
  private final WxMaSettingService settingService = new WxMaSettingServiceImpl(this);
  private final WxMaJsapiService jsapiService = new WxMaJsapiServiceImpl(this);
  private final WxMaShareService shareService = new WxMaShareServiceImpl(this);
  private final WxMaRunService runService = new WxMaRunServiceImpl(this);
  private final WxMaSecurityService securityService = new WxMaSecurityServiceImpl(this);
  private final WxMaPluginService pluginService = new WxMaPluginServiceImpl(this);
  private final WxMaExpressService expressService = new WxMaExpressServiceImpl(this);
  private final WxMaSubscribeService subscribeService = new WxMaSubscribeServiceImpl(this);
  private final WxMaCloudService cloudService = new WxMaCloudServiceImpl(this);
  private final WxMaLiveService liveService = new WxMaLiveServiceImpl(this);
  private final WxMaLiveGoodsService liveGoodsService = new WxMaLiveGoodsServiceImpl(this);
  private final WxMaLiveMemberService liveMemberService = new WxMaLiveMemberServiceImpl(this);
  private final WxOcrService ocrService = new WxMaOcrServiceImpl(this);
  private final WxImgProcService imgProcService = new WxMaImgProcServiceImpl(this);
  private final WxMaShopSpuService shopSpuService = new WxMaShopSpuServiceImpl(this);
  private final WxMaShopOrderService shopOrderService = new WxMaShopOrderServiceImpl(this);
  private final WxMaShopRegisterService shopRegisterService = new WxMaShopRegisterServiceImpl(this);
  private final WxMaShopAccountService shopAccountService = new WxMaShopAccountServiceImpl(this);
  private final WxMaShopCatService shopCatService = new WxMaShopCatServiceImpl(this);
  private final WxMaShopImgService shopImgService = new WxMaShopImgServiceImpl(this);
  private final WxMaShopAuditService shopAuditService = new WxMaShopAuditServiceImpl(this);
  private final WxMaShopAfterSaleService shopAfterSaleService =
      new WxMaShopAfterSaleServiceImpl(this);
  private final WxMaShopDeliveryService shopDeliveryService = new WxMaShopDeliveryServiceImpl(this);
  private final WxMaLinkService linkService = new WxMaLinkServiceImpl(this);
  private final WxMaQrcodeJumpService qrcodeJumpService = new WxMaQrcodeJumpServiceImpl(this);
  private final WxMaReimburseInvoiceService reimburseInvoiceService =
      new WxMaReimburseInvoiceServiceImpl(this);
  private final WxMaDeviceSubscribeService deviceSubscribeService =
      new WxMaDeviceSubscribeServiceImpl(this);
  private final WxMaMarketingService marketingService = new WxMaMarketingServiceImpl(this);
  private final WxMaImmediateDeliveryService immediateDeliveryService =
      new WxMaImmediateDeliveryServiceImpl(this);
  private final WxMaShopSharerService shopSharerService = new WxMaShopSharerServiceImpl(this);
  private final WxMaProductService productService = new WxMaProductServiceImpl(this);
  private final WxMaProductOrderService productOrderService = new WxMaProductOrderServiceImpl(this);
  private final WxMaShopCouponService wxMaShopCouponService = new WxMaShopCouponServiceImpl(this);
  private final WxMaShopPayService wxMaShopPayService = new WxMaShopPayServiceImpl(this);

  private final WxMaOrderShippingService wxMaOrderShippingService =
      new WxMaOrderShippingServiceImpl(this);

  private final WxMaOrderManagementService wxMaOrderManagementService =
      new WxMaOrderManagementServiceImpl(this);

  private final WxMaOpenApiService wxMaOpenApiService = new WxMaOpenApiServiceImpl(this);
  private final WxMaVodService wxMaVodService = new WxMaVodServiceImpl(this);
  private final WxMaCommentService commentService = new WxMaCommentServiceImpl(this);
  private final WxMaNovelService novelService = new WxMaNovelServiceImpl(this);
  private final WxMaNearbyPoiService nearbyPoiService = new WxMaNearbyPoiServiceImpl(this);
  private final WxMaFeedbackService feedbackService = new WxMaFeedbackServiceImpl(this);
  private final WxMaChargeService chargeService = new WxMaChargeServiceImpl(this);
  private final WxMaSearchService searchService = new WxMaSearchServiceImpl(this);
  private final WxMaRedPacketCoverService redPacketCoverService = new WxMaRedPacketCoverServiceImpl(this);
  private final WxMaStudentService studentService = new WxMaStudentServiceImpl(this);
  private final WxMaB2bStoreAssistantService b2bStoreAssistantService = new WxMaB2bStoreAssistantServiceImpl(this);
  private final WxMaCityService cityService = new WxMaCityServiceImpl(this);
  private final WxMaElderMedicalService elderMedicalService = new WxMaElderMedicalServiceImpl(this);
  private final WxMaServiceMarketService serviceMarketService = new WxMaServiceMarketServiceImpl(this);
  private final WxMaTradeGuaranteeService tradeGuaranteeService = new WxMaTradeGuaranteeServiceImpl(this);
  private final WxMaXPayService wxMaXPayService = new WxMaXPayServiceImpl(this);
  private final WxMaB2bService wxMaB2bService = new WxMaB2bServiceImpl(this);
  private final WxMaFreightInsuranceService wxMaFreightInsuranceService = new WxMaFreightInsuranceServiceImpl(this);
  private final WxMaExpressDeliveryReturnService wxMaExpressDeliveryReturnService =
      new WxMaExpressDeliveryReturnServiceImpl(this);
  private final WxMaPromotionService wxMaPromotionService = new WxMaPromotionServiceImpl(this);
  private final WxMaIntracityService intracityService = new WxMaIntracityServiceImpl(this);
  private final WxMaComplaintService complaintService = new WxMaComplaintServiceImpl(this);
  private final WxMaEmployeeRelationService employeeRelationService =
      new WxMaEmployeeRelationServiceImpl(this);
  private final WxMaFaceService faceService = new WxMaFaceServiceImpl(this);

  private Map<String, WxMaConfig> configMap = new HashMap<>();
  private int retrySleepMillis = 1000;
  private int maxRetryTimes = 5;

  @Override
  public RequestHttp<H, P> getRequestHttp() {
    return this;
  }

  @Override
  public String getPaidUnionId(String openid, String transactionId, String mchId, String outTradeNo)
      throws WxErrorException {
    if (StringUtils.isBlank(openid)) {
      throw new WxErrorException("openid不能为空");
    }
    Map<String, String> params = new HashMap<>(8);
    params.put("openid", SensitiveRequestUtils.encodeQueryValue(openid));

    if (StringUtils.isNotEmpty(transactionId)) {
      params.put("transaction_id", SensitiveRequestUtils.encodeQueryValue(transactionId));
    }

    if (StringUtils.isNotEmpty(mchId)) {
      params.put("mch_id", SensitiveRequestUtils.encodeQueryValue(mchId));
    }

    if (StringUtils.isNotEmpty(outTradeNo)) {
      params.put("out_trade_no", SensitiveRequestUtils.encodeQueryValue(outTradeNo));
    }

    try {
      String responseContent =
          this.get(GET_PAID_UNION_ID_URL, Joiner.on("&").withKeyValueSeparator("=").join(params));
      WxError error = WxError.fromJson(responseContent, WxType.MiniApp);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }

      return GsonParser.parse(responseContent).get("unionid").getAsString();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaJscode2SessionResult jsCode2SessionInfo(String jsCode) throws WxErrorException {
    if (StringUtils.isBlank(jsCode)) {
      throw new WxErrorException("jsCode cannot be blank");
    }
    try {
      final WxMaConfig config = getWxMaConfig();
      Map<String, String> params = new HashMap<>(8);
      params.put("appid", SensitiveRequestUtils.encodeQueryValue(config.getAppid()));
      params.put("secret", SensitiveRequestUtils.encodeQueryValue(config.getSecret()));
      params.put("js_code", SensitiveRequestUtils.encodeQueryValue(jsCode));
      params.put("grant_type", "authorization_code");

      String result =
          getWithoutToken(JSCODE_TO_SESSION_URL, Joiner.on("&").withKeyValueSeparator("=").join(params));
      return WxMaJscode2SessionResult.fromJson(result);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void setDynamicData(int lifespan, String type, int scene, String data)
      throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("lifespan", lifespan);
    jsonObject.addProperty("query", WxGsonBuilder.create().toJson(ImmutableMap.of("type", type)));
    jsonObject.addProperty("data", data);
    jsonObject.addProperty("scene", scene);

    this.post(SET_DYNAMIC_DATA_URL, jsonObject.toString());
  }

  @Override
  public boolean checkSignature(String timestamp, String nonce, String signature) {
    try {
      return SHA1.gen(this.getWxMaConfig().getToken(), timestamp, nonce).equals(signature);
    } catch (Exception e) {
      log.error("Checking signature failed, and the reason is :{}", e.getMessage());
      return false;
    }
  }

  @Override
  public String getAccessToken() throws WxErrorException {
    return getAccessToken(false);
  }

  @Override
  public String getAccessToken(boolean forceRefresh) throws WxErrorException {
    if (!forceRefresh && !this.getWxMaConfig().isAccessTokenExpired()) {
      return this.getWxMaConfig().getAccessToken();
    }

    Lock lock = this.getWxMaConfig().getAccessTokenLock();
    boolean locked = false;
    try {
      do {
        locked = lock.tryLock(100, TimeUnit.MILLISECONDS);
        if (!forceRefresh && !this.getWxMaConfig().isAccessTokenExpired()) {
          return this.getWxMaConfig().getAccessToken();
        }
      } while (!locked);

      String response;
      if (getWxMaConfig().isStableAccessToken()) {
        response = doGetStableAccessTokenRequest(forceRefresh);
      } else {
        response = doGetAccessTokenRequest();
      }
      return extractAccessToken(response);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException(e));
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException(e));
    } finally {
      if (locked) {
        lock.unlock();
      }
    }
  }

  /**
   * 通过网络请求获取AccessToken
   *
   * @return .
   * @throws IOException .
   */
  protected abstract String doGetAccessTokenRequest() throws IOException;

  /**
   * 通过网络请求获取稳定版接口调用凭据
   *
   * @return .
   * @throws IOException .
   */
  protected abstract String doGetStableAccessTokenRequest(boolean forceRefresh) throws IOException;

  @Override
  public String get(String url, String queryParam) throws WxErrorException {
    return execute(SimpleGetRequestExecutor.create(this), url, queryParam);
  }

  private boolean isApiSignatureRequired(String url) {
    return this.getWxMaConfig().getApiSignatureAesKey() != null
        && Arrays.stream(urlPathSupportApiSignature).anyMatch(url::contains);
  }

  @Override
  public String post(String url, String postData) throws WxErrorException {
    if (isApiSignatureRequired(url)) {
      // 接口需要签名
      JsonObject jsonObject = GSON.fromJson(postData == null ? "{}" : postData, JsonObject.class);
      return postWithSignature(url, jsonObject);
    } else {
      return execute(SimplePostRequestExecutor.create(this), url, postData);
    }
  }

  @Override
  public String post(String url, Object obj) throws WxErrorException {
    if (isApiSignatureRequired(url)) {
      // 接口需要签名
      return postWithSignature(url, obj);
    } else {
      return this.execute(
          SimplePostRequestExecutor.create(this), url, WxGsonBuilder.create().toJson(obj));
    }
  }

  @Override
  public String post(String url, ToJson obj) throws WxErrorException {
    return this.post(url, obj == null ? "{}" : obj.toJson());
  }

  @Override
  public String post(String url, JsonObject jsonObject) throws WxErrorException {
    return this.post(url, jsonObject == null ? "{}" : jsonObject.toString());
  }

  @Override
  public String upload(String url, CommonUploadParam param) throws WxErrorException {
    RequestExecutor<String, CommonUploadParam> executor =
        CommonUploadRequestExecutor.create(getRequestHttp());
    return this.execute(executor, url, param);
  }

  /** 向微信端发送请求，在这里执行的策略是当发生access_token过期时才去刷新，然后重新执行请求，而不是全局定时请求 */
  @Override
  public <R, T> R execute(RequestExecutor<R, T> executor, String uri, T data)
      throws WxErrorException {
    String dataForLog;
    if (data == null) {
      dataForLog = null;
    } else if (data instanceof String) {
      dataForLog = DataUtils.handleDataWithSecret((String) data);
    } else {
      dataForLog = data.toString();
    }
    return executeWithRetry(
        (uriWithAccessToken) -> executor.execute(uriWithAccessToken, data, WxType.MiniApp),
        uri,
        dataForLog);
  }

  @Override
  public <R, T> R executeWithoutToken(RequestExecutor<R, T> executor, String uri, T data)
      throws WxErrorException {
    return executeWithRetry(url -> executor.execute(url, data, WxType.MiniApp), uri, null, false, true);
  }

  @Override
  public WxMaApiResponse execute(
      ApiSignaturePostRequestExecutor<?, ?> executor,
      String uri,
      Map<String, String> headers,
      String data)
      throws WxErrorException {
    // 签名请求的请求头、请求体和响应都可能包含敏感数据。
    return executeWithRetry(
        (uriWithAccessToken) -> executor.execute(uriWithAccessToken, headers, data, WxType.MiniApp),
        uri, null, true, true);
  }

  private static interface ExecutorAction<R> {
    R execute(String urlWithAccessToken) throws IOException, WxErrorException;
  }

  private <R, T> R executeWithRetry(ExecutorAction<R> executor, String uri, String dataForLog)
      throws WxErrorException {
    return executeWithRetry(executor, uri, dataForLog, true, isSensitiveRequest(uri));
  }

  private <R> R executeWithRetry(ExecutorAction<R> executor, String uri, String dataForLog,
      boolean withToken, boolean sensitiveRequest) throws WxErrorException {
    int retryTimes = 0;
    do {
      try {
        return this.executeInternal(executor, uri, dataForLog, false, sensitiveRequest, withToken);
      } catch (WxErrorException e) {
        if (retryTimes + 1 > this.maxRetryTimes) {
          log.warn("重试达到最大次数【{}】", maxRetryTimes);
          // 最后一次重试失败后，直接抛出异常，不再等待
          throw new WxErrorException(
              WxError.builder()
                  .errorCode(e.getError().getErrorCode())
                  .errorMsg("微信服务端异常，超出重试次数！")
                  .build());
        }

        WxError error = e.getError();
        // -1 系统繁忙, 1000ms后重试
        if (error.getErrorCode() == -1) {
          int sleepMillis = this.retrySleepMillis * (1 << retryTimes);
          try {
            log.warn("微信系统繁忙，{} ms 后重试(第{}次)", sleepMillis, retryTimes + 1);
            Thread.sleep(sleepMillis);
          } catch (InterruptedException e1) {
            Thread.currentThread().interrupt();
          }
        } else {
          throw e;
        }
      }
    } while (retryTimes++ < this.maxRetryTimes);

    log.warn("重试达到最大次数【{}】", this.maxRetryTimes);
    throw new WxRuntimeException("微信服务端异常，超出重试次数");
  }

  /** 判断请求是否包含不应写入日志的业务数据，子类可补充专属接口。 */
  protected boolean isSensitiveRequest(String uri) {
    if (uri == null) {
      return false;
    }
    String path = StringUtils.substringBefore(uri, "?");
    return JSCODE_TO_SESSION_URL.equals(path) || uri.contains("/wxa/resetusersessionkey?")
      || path.endsWith("/wxa/getpaidunionid")
      || uri.contains("/wxa/getpaidunionid?")
      || path.endsWith("/wxa/business/getuserencryptkey")
      || uri.contains("/wxa/business/getuserencryptkey?")
      || path.endsWith("/wxa/business/getuserphonenumber")
      || uri.contains("/wxa/business/getuserphonenumber?")
      || uri.contains("/cgi-bin/express/business/")
      || path.endsWith("/wxa/msg_sec_check")
      || uri.contains("/wxa/msg_sec_check?")
      || path.endsWith("/wxa/media_check_async")
      || uri.contains("/wxa/media_check_async?")
      || path.endsWith("/wxa/set_user_notify")
      || uri.contains("/wxa/set_user_notify?")
      || path.endsWith("/wxa/set_user_notifyext")
      || uri.contains("/wxa/set_user_notifyext?")
      || path.endsWith("/wxa/get_user_notify")
      || uri.contains("/wxa/get_user_notify?")
      || uri.contains("/retail/B2b/")
      || uri.contains("/wxa/business/insurance_freight/")
      || uri.contains("/wxa/sec/vod/")
      || uri.contains("/wxadrama/")
      || uri.contains("/wxaapi/comment/")
      || uri.contains("/wxaapi/minishop/")
      || uri.contains("/wxaapi/wxamptrade/")
      || uri.contains("/wxa/sec/famousbrand/")
      || uri.contains("/wxa/sec/order/")
      || uri.contains("/cgi-bin/express/intracity/")
      || uri.contains("/cgi-bin/message/wxopen/chattoolmsg/send")
      || uri.contains("/cgi-bin/message/custom/business/typing")
      || uri.contains("/customservice/kfaccount/setadmin")
      || uri.contains("/customservice/kfaccount/canceladmin")
      || uri.contains("/cgi-bin/business/")
      || path.endsWith("/cgi-bin/customservice/getonlinekflist")
      || uri.contains("/cgi-bin/customservice/getonlinekflist?")
      || uri.contains("/wxa/book/")
      || uri.contains("/wxa/business/novelreader/")
      || uri.contains("/cgi-bin/express/delivery/")
      || path.endsWith("/wxa/getpluginopenpid")
      || path.endsWith("/wxa/business/checkencryptedmsg")
      || path.endsWith("/cgi-bin/soter/verify_signature")
      || path.endsWith("/wxa/getwxadevinfo")
      || path.endsWith("/wxa/devplugin")
      || path.endsWith("/wxa/servicemarket")
      || path.endsWith("/wxa/servicemarketretrieve")
      || path.endsWith("/wxa/business/performance/boot")
      || path.endsWith("/wxaapi/log/get_scene")
      || path.endsWith("/wxaapi/log/get_client_version")
      || path.endsWith("/wxaapi/log/get_performance")
      || path.endsWith("/wxaapi/log/jserr_list")
      || path.endsWith("/wxaapi/log/jserr_detail")
      || path.endsWith("/wxaapi/feedback/list")
      || path.endsWith("/cgi-bin/media/getfeedbackmedia")
      || path.endsWith("/wxa/addnearbypoi")
      || path.endsWith("/wxa/delnearbypoi")
      || path.endsWith("/wxa/getnearbypoilist")
      || path.endsWith("/wxa/setnearbypoishowstatus")
      || path.endsWith("/wxa/queryscheme")
      || path.endsWith("/redpacketcover/wxapp/cover_url/get_by_token")
      || path.endsWith("/wxa/business/push_message")
      || path.endsWith("/wxa/business/get_wxa_followers")
      || path.endsWith("/intp/quickcheckstudentidentity")
      || path.endsWith("/cgi-bin/express/local/delivery/update_order")
      || path.endsWith("/wxa/getopendata")
      || uri.contains("/wxa/getopendata?")
      || path.endsWith("/wxa/getvoipsign")
      || uri.contains("/wxa/getvoipsign?")
      || path.endsWith("/tcb/createsendsmstask")
      || path.endsWith("/tcb/cloudbasereport")
      || path.endsWith("/tcb/describesmsrecords")
      || path.endsWith("/tcb/describeextensionuploadinfo")
      || path.endsWith("/tcb/getstatistics")
      || path.endsWith("/tcb/getqcloudtoken")
      || path.endsWith("/tcb/uploadfile")
      || path.endsWith("/tcb/batchdownloadfile")
      || path.endsWith("/tcb/databasequery")
      || path.endsWith("/tcb/databasemigratequeryinfo")
      || uri.contains("/tcb/invokecloudfunction")
      || path.endsWith("/wxa/business/retailbusinessapply")
      || path.endsWith("/wxa/business/batchcreateretail")
      || path.endsWith("/wxa/business/getretailinfo")
      || path.endsWith("/wxa/business/getretailopenidlist")
      || path.endsWith("/wxa/business/retailnotifybusiness")
      || path.endsWith("/wxa/business/getretailmessagelist")
      || path.endsWith("/cityservice/getservicepath")
      || path.endsWith("/cityservice/sendmsgdata")
      || path.endsWith("/intp/realname/checkrealnameinfo")
      || path.endsWith("/intp/transportcode/getbusinessview")
      || path.endsWith("/cityservice/sendchannelmsg")
      || path.endsWith("/cityservice/getmedrealname")
      || path.endsWith("/cityservice/getmsgrelation")
      || path.endsWith("/intp/eldermedical/gethospnoticelist")
      || path.endsWith("/intp/eldermedical/previewhopsnotice")
      || path.endsWith("/intp/eldermedical/publichopsnotice")
      || path.endsWith("/intp/eldermedical/sethopsnotice")
      || uri.contains("/xpay/")
      || uri.contains("/cityservice/face/identify/")
      || path.endsWith("/cgi-bin/message/device/subscribe/send")
      || path.endsWith("/wxa/getsnticket")
      || uri.contains("/wxa/business/group/")
      || uri.contains("/cv/ocr/")
      || uri.contains("/cv/img/")
      || uri.contains("/cgi-bin/express/local/business/")
      || path.endsWith("/cgi-bin/customservice/getkflist")
      || uri.contains("/cgi-bin/customservice/getkflist?")
      || uri.contains("/cgi-bin/message/custom/send")
      || uri.contains("/customservice/kfaccount/add")
      || uri.contains("/customservice/kfaccount/update")
      || uri.contains("/customservice/kfaccount/del")
      || uri.contains("/customservice/kfsession/")
      || uri.contains("/customservice/work/")
      || uri.contains("/cgi-bin/message/wxopen/employeerelationmsg/send")
      || uri.contains("/wxaapi/broadcast/")
      || path.endsWith("/wxa/business/getliveinfo")
      || path.endsWith("/wxa/business/getgoodswarehouse")
      || path.endsWith("/wxa/business/unbinduserb2cauthinfo")
      || path.endsWith("/cgi-bin/token")
      || path.endsWith("/cgi-bin/stable_token")
      || uri.contains("/cgi-bin/clear_quota")
      || path.endsWith("/cgi-bin/openapi/rid/get")
      || path.endsWith("/wxa/plugin")
      || path.endsWith("/wxa/getuserriskrank")
      || path.endsWith("/sns/jscode2session")
      || path.endsWith("/wxa/checksession")
      || uri.contains("/marketing/user_action_sets/")
      || uri.contains("/marketing/user_actions/");
  }

  private <R, T> R executeInternal(
      ExecutorAction<R> executor, String uri, String dataForLog, boolean doNotAutoRefreshToken,
      boolean sensitiveRequest, boolean withToken)
      throws WxErrorException {

    if (withToken && uri.contains("access_token=")) {
      throw new IllegalArgumentException("uri参数中不允许有access_token: " + uri);
    }
    String accessToken = withToken ? getAccessToken(false) : null;

    String effectiveApiHostUrl = this.getWxMaConfig().getEffectiveApiHostUrl();
    if (!WxMaConfig.DEFAULT_API_HOST_URL.equals(effectiveApiHostUrl)) {
      uri = uri.replace(WxMaConfig.DEFAULT_API_HOST_URL, effectiveApiHostUrl);
    }

    String uriWithAccessToken =
        withToken ? uri + (uri.contains("?") ? "&" : "?") + "access_token=" + accessToken : uri;
    try {
      R result = executor.execute(uriWithAccessToken);
      if (sensitiveRequest) {
        log.debug("Sensitive request completed");
      } else {
        log.debug("\n【请求地址】: {}\n【请求参数】：{}\n【响应数据】：{}", uri, dataForLog, result);
      }
      return result;
    } catch (WxErrorException e) {
      WxError error = e.getError();
      if (withToken && WxConsts.ACCESS_TOKEN_ERROR_CODES.contains(error.getErrorCode())) {
        // 强制设置WxMaConfig的access token过期了，这样在下一次请求里就会刷新access token
        Lock lock = this.getWxMaConfig().getAccessTokenLock();
        lock.lock();
        try {
          if (StringUtils.equals(this.getWxMaConfig().getAccessToken(), accessToken)) {
            this.getWxMaConfig().expireAccessToken();
          }
        } catch (Exception ex) {
          this.getWxMaConfig().expireAccessToken();
        } finally {
          lock.unlock();
        }
        if (this.getWxMaConfig().autoRefreshToken() && !doNotAutoRefreshToken) {
          log.warn(
              "即将重新获取新的access_token，错误代码：{}，错误信息：{}", error.getErrorCode(),
              sensitiveRequest ? "[redacted]" : error.getErrorMsg());
          // 下一次不再自动重试
          // 当小程序误调用第三方平台专属接口时,第三方无法使用小程序的access token,如果可以继续自动获取token会导致无限循环重试,直到栈溢出
          return this.executeInternal(executor, uri, dataForLog, true, sensitiveRequest, withToken);
        }
      }

      if (error.getErrorCode() != 0) {
        if (sensitiveRequest) {
          log.warn("Sensitive request failed, error code: {}", error.getErrorCode());
        } else if (error.getErrorCode() == WxMaErrorMsgEnum.CODE_43101.getCode()) {
          // 43101 日志太多, 打印为debug, 其他情况打印为warn
          log.debug("\n【请求地址】: {}\n【请求参数】：{}\n【错误信息】：{}", uri, dataForLog, error);
        } else {
          log.warn("\n【请求地址】: {}\n【请求参数】：{}\n【错误信息】：{}", uri, dataForLog, error);
        }
        throw new WxErrorException(error, e);
      }
      return null;
    } catch (IOException e) {
      if (sensitiveRequest) {
        log.warn("Sensitive request failed, exception type: {}", e.getClass().getName());
      } else {
        log.warn(
            "\n【请求地址】: {}\n【请求参数】：{}\n【异常信息】：{}", uri, dataForLog, e.getMessage());
      }
      throw new WxRuntimeException(e);
    }
  }

  /**
   * 设置当前的AccessToken
   *
   * @param resultContent 响应内容
   * @return access token
   * @throws WxErrorException 异常
   */
  protected String extractAccessToken(String resultContent) throws WxErrorException {
    log.debug("access-token response received");
    WxMaConfig config = this.getWxMaConfig();
    WxError error = WxError.fromJson(resultContent, WxType.MiniApp);
    if (error.getErrorCode() != 0) {
      throw new WxErrorException(error);
    }

    WxAccessToken accessToken = WxAccessToken.fromJson(resultContent);
    config.updateAccessTokenProcessor(accessToken.getAccessToken(), accessToken.getExpiresIn());
    return accessToken.getAccessToken();
  }

  @Override
  public WxMaConfig getWxMaConfig() {
    if (this.configMap.size() == 1) {
      // 只有一个小程序，直接返回其配置即可
      return this.configMap.values().iterator().next();
    }

    return this.configMap.get(WxMaConfigHolder.get());
  }

  @Override
  public void setWxMaConfig(WxMaConfig maConfig) {
    final String appid = maConfig.getAppid();
    Map<String, WxMaConfig> map = new HashMap<>();
    map.put(appid, maConfig);
    Map<String, WxMaConfig> configMap = Collections.unmodifiableMap(map);
    this.setMultiConfigs(configMap, appid);
  }

  @Override
  public void setMultiConfigs(Map<String, WxMaConfig> configs) {
    this.setMultiConfigs(configs, configs.keySet().iterator().next());
  }

  @Override
  @JsonDeserialize
  public void setMultiConfigs(Map<String, WxMaConfig> configs, String defaultMiniappId) {
    // 防止覆盖配置
    if (this.configMap != null) {
      this.configMap.putAll(configs);
    } else {
      this.configMap = Maps.newHashMap(configs);
    }
    WxMaConfigHolder.set(defaultMiniappId);
    this.initHttp();
  }

  @Override
  public void addConfig(String miniappId, WxMaConfig configStorages) {
    synchronized (this) {
      /*
       * 因为commit f74b00cf 默认初始化了configMap，导致使用此方法无法进入if从而触发initHttp()，
       * 就会出现HttpClient报NullPointException
       */
      if (this.configMap == null || this.configMap.isEmpty()) {
        this.setWxMaConfig(configStorages);
      } else {
        WxMaConfigHolder.set(miniappId);
        this.configMap.put(miniappId, configStorages);
      }
    }
  }

  @Override
  public void removeConfig(String miniappId) {
    synchronized (this) {
      if (this.configMap.size() == 1) {
        this.configMap.remove(miniappId);
        log.warn("已删除最后一个小程序配置：{}，须立即使用setWxMaConfig或setMultiConfigs添加配置", miniappId);
        return;
      }
      if (WxMaConfigHolder.get().equals(miniappId)) {
        this.configMap.remove(miniappId);
        final String defaultMpId = this.configMap.keySet().iterator().next();
        WxMaConfigHolder.set(defaultMpId);
        log.warn("已删除默认小程序配置，小程序【{}】被设为默认配置", defaultMpId);
        return;
      }
      this.configMap.remove(miniappId);
    }
  }

  @Override
  public WxMaService switchoverTo(String miniAppId) {
    return switchoverTo(miniAppId, null);
  }

  @Override
  public WxMaService switchoverTo(String miniAppId, Function<String, WxMaConfig> func) {
    if (this.configMap.containsKey(miniAppId)) {
      WxMaConfigHolder.set(miniAppId);
      return this;
    }

    if (func != null) {
      WxMaConfig config = func.apply(miniAppId);
      if (config != null) {
        this.addConfig(miniAppId, config);
        return this;
      }
    }

    throw new WxRuntimeException(String.format("无法找到对应【%s】的小程序配置信息，请核实！", miniAppId));
  }

  @Override
  public boolean switchover(String mpId) {
    if (this.configMap.containsKey(mpId)) {
      WxMaConfigHolder.set(mpId);
      return true;
    }

    log.error("无法找到对应【{}】的小程序配置信息，请核实！", mpId);
    return false;
  }

  @Override
  public void setRetrySleepMillis(int retrySleepMillis) {
    this.retrySleepMillis = retrySleepMillis;
  }

  @Override
  public void setMaxRetryTimes(int maxRetryTimes) {
    this.maxRetryTimes = maxRetryTimes;
  }

  @Override
  public WxMaMsgService getMsgService() {
    return this.kefuService;
  }

  @Override
  public WxMaMediaService getMediaService() {
    return this.materialService;
  }

  @Override
  public WxMaUserService getUserService() {
    return this.userService;
  }

  @Override
  public WxMaQrcodeService getQrcodeService() {
    return this.qrCodeService;
  }

  @Override
  public WxMaSchemeService getWxMaSchemeService() {
    return schemeService;
  }

  @Override
  public WxMaSubscribeService getSubscribeService() {
    return this.subscribeService;
  }

  @Override
  public WxMaAnalysisService getAnalysisService() {
    return this.analysisService;
  }

  @Override
  public WxMaCodeService getCodeService() {
    return this.codeService;
  }

  @Override
  public WxMaCustomserviceWorkService getCustomserviceWorkService() {
    return this.customserviceWorkService;
  }

  @Override
  public WxMaKefuService getKefuService() {
    return this.maKefuService;
  }

  @Override
  public WxMaJsapiService getJsapiService() {
    return this.jsapiService;
  }

  @Override
  public WxMaSettingService getSettingService() {
    return this.settingService;
  }

  @Override
  public WxMaShareService getShareService() {
    return this.shareService;
  }

  @Override
  public WxMaRunService getRunService() {
    return this.runService;
  }

  @Override
  public WxMaSecurityService getSecurityService() {
    return this.securityService;
  }

  @Override
  public WxMaPluginService getPluginService() {
    return this.pluginService;
  }

  @Override
  public WxMaExpressService getExpressService() {
    return this.expressService;
  }

  @Override
  public WxMaCloudService getCloudService() {
    return this.cloudService;
  }

  @Override
  public WxMaInternetService getInternetService() {
    return this.internetService;
  }

  @Override
  public WxMaLiveService getLiveService() {
    return this.liveService;
  }

  @Override
  public WxMaLiveGoodsService getLiveGoodsService() {
    return this.liveGoodsService;
  }

  @Override
  public WxMaLiveMemberService getLiveMemberService() {
    return this.liveMemberService;
  }

  @Override
  public WxOcrService getOcrService() {
    return this.ocrService;
  }

  @Override
  public WxImgProcService getImgProcService() {
    return this.imgProcService;
  }

  @Override
  public WxMaShopSpuService getShopSpuService() {
    return this.shopSpuService;
  }

  @Override
  public WxMaShopOrderService getShopOrderService() {
    return this.shopOrderService;
  }

  @Override
  public WxMaShopRegisterService getShopRegisterService() {
    return this.shopRegisterService;
  }

  @Override
  public WxMaShopAccountService getShopAccountService() {
    return this.shopAccountService;
  }

  @Override
  public WxMaShopCatService getShopCatService() {
    return this.shopCatService;
  }

  @Override
  public WxMaShopImgService getShopImgService() {
    return this.shopImgService;
  }

  @Override
  public WxMaShopAuditService getShopAuditService() {
    return this.shopAuditService;
  }

  @Override
  public WxMaShopAfterSaleService getShopAfterSaleService() {
    return this.shopAfterSaleService;
  }

  @Override
  public WxMaShopDeliveryService getShopDeliveryService() {
    return this.shopDeliveryService;
  }

  @Override
  public WxMaLinkService getLinkService() {
    return this.linkService;
  }

  @Override
  public WxMaQrcodeJumpService getQrcodeJumpService() {
    return this.qrcodeJumpService;
  }

  @Override
  public WxMaReimburseInvoiceService getReimburseInvoiceService() {
    return this.reimburseInvoiceService;
  }

  @Override
  public WxMaDeviceSubscribeService getDeviceSubscribeService() {
    return this.deviceSubscribeService;
  }

  @Override
  public WxMaMarketingService getMarketingService() {
    return this.marketingService;
  }

  @Override
  public WxMaImmediateDeliveryService getWxMaImmediateDeliveryService() {
    return this.immediateDeliveryService;
  }

  @Override
  public WxMaShopSharerService getShopSharerService() {
    return this.shopSharerService;
  }

  @Override
  public WxMaProductService getProductService() {
    return this.productService;
  }

  @Override
  public WxMaProductOrderService getProductOrderService() {
    return this.productOrderService;
  }

  @Override
  public WxMaShopCouponService getWxMaShopCouponService() {
    return this.wxMaShopCouponService;
  }

  @Override
  public WxMaShopPayService getWxMaShopPayService() {
    return this.wxMaShopPayService;
  }

  /**
   * 小程序发货信息管理服务
   *
   * @return getWxMaOrderShippingService
   */
  @Override
  public WxMaOrderShippingService getWxMaOrderShippingService() {
    return this.wxMaOrderShippingService;
  }

  /**
   * 小程序订单管理服务
   *
   * @return WxMaOrderManagementService
   */
  @Override
  public WxMaOrderManagementService getWxMaOrderManagementService() {
    return this.wxMaOrderManagementService;
  }

  @Override
  public WxMaOpenApiService getWxMaOpenApiService() {
    return this.wxMaOpenApiService;
  }

  @Override
  public WxMaCommentService getCommentService() {
    return this.commentService;
  }

  @Override
  public WxMaTradeGuaranteeService getTradeGuaranteeService() {
    return this.tradeGuaranteeService;
  }

  @Override
  public WxMaNovelService getNovelService() {
    return this.novelService;
  }

  @Override
  public WxMaVodService getWxMaVodService() {
    return this.wxMaVodService;
  }

  @Override
  public WxMaXPayService getWxMaXPayService() {
    return this.wxMaXPayService;
  }

  @Override
  public WxMaExpressDeliveryReturnService getWxMaExpressDeliveryReturnService() {
    return this.wxMaExpressDeliveryReturnService;
  }

  @Override
  public WxMaPromotionService getWxMaPromotionService() {
    return this.wxMaPromotionService;
  }

  @Override
  public String postWithSignature(String url, Object obj) throws WxErrorException {
    Gson gson =
        new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();
    JsonObject jsonObject;
    if (obj == null) {
      jsonObject = gson.fromJson("{}", JsonObject.class);
    } else {
      jsonObject = gson.toJsonTree(obj).getAsJsonObject();
    }
    return this.postWithSignature(url, jsonObject);
  }

  private String generateNonce() {
    byte[] nonce = generateRandomBytes(16);
    return base64Encode(nonce).replace("=", "");
  }

  private byte[] generateRandomBytes(int length) {
    byte[] bytes = new byte[length];
    new SecureRandom().nextBytes(bytes);
    return bytes;
  }

  private String base64Encode(byte[] data) {
    return Base64.getEncoder().encodeToString(data);
  }

  /**
   * 构造 RSA 待签名串。
   *
   * <p>根据微信官方 API 签名规范，待签名串格式为：<br>
   * {@code urlpath\nappid\ntimestamp\npostdata}<br>
   * 字段之间使用换行符 {@code \n} 分隔，共 4 个字段，末尾无额外回车符。
   *
   * <p><b>注意：</b>RSA 私钥序列号（rsaKeySn）<b>不应</b>包含在待签名串中，它应通过请求头
   * {@code Wechatmp-Serial} 传递。4.8.0 曾错误地将 rsaKeySn 插入签名串（产生 5 个字段），
   * 导致所有走 API 签名路径的接口（包括 {@code getPhoneNumber}、同城配送等）返回 40234
   * {@code invalid signature}。此方法明确使用 4 字段格式以确保签名正确。
   *
   * @param urlPath   当前请求 API 的 URL，不含 Query 参数
   * @param appId     小程序 AppId
   * @param timestamp 签名时的时间戳
   * @param postData  加密后的请求 POST 数据（JSON 字符串）
   * @return 拼接好的待签名串
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/getting_started/api_signature.html">微信服务端API签名指南</a>
   */
  static String buildSignaturePayload(String urlPath, String appId, long timestamp, String postData) {
    return urlPath + "\n" + appId + "\n" + timestamp + "\n" + postData;
  }

  @Override
  public String postWithSignature(String url, JsonObject jsonObject) throws WxErrorException {
    long timestamp = System.currentTimeMillis() / 1000;
    String appId = this.getWxMaConfig().getWechatMpAppid();
    String rndStr = UUID.randomUUID().toString().replace("-", "").substring(0, 30);
    String aesKey = this.getWxMaConfig().getApiSignatureAesKey();
    String aesKeySn = this.getWxMaConfig().getApiSignatureAesKeySn();
    String rsaKeySn = this.getWxMaConfig().getApiSignatureRsaPrivateKeySn();
    if (rsaKeySn == null || rsaKeySn.isEmpty()) {
      throw new SecurityException("ApiSignatureRsaPrivateKeySn不能为空，请检查配置");
    }

    jsonObject.addProperty("_n", rndStr);
    jsonObject.addProperty("_appid", appId);
    jsonObject.addProperty("_timestamp", timestamp);

    String plainText = jsonObject.toString();
    String urlPath;
    if (url.contains("?")) {
      urlPath = url.substring(0, url.indexOf("?"));
    } else {
      urlPath = url;
    }
    String aad = urlPath + "|" + appId + "|" + timestamp + "|" + aesKeySn;
    byte[] realKey;
    try {
      realKey = Base64.getDecoder().decode(aesKey);
    } catch (Exception ex) {
      throw new SecurityException("解析AES KEY失败，请检查ApiSignatureAesKey是否正确", ex);
    }
    byte[] realIv = generateRandomBytes(12);
    byte[] realAad = aad.getBytes(StandardCharsets.UTF_8);
    byte[] realPlainText = plainText.getBytes(StandardCharsets.UTF_8);

    try {
      // 加密内容 AES
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      SecretKeySpec aesKeySpec = new SecretKeySpec(realKey, "AES");
      GCMParameterSpec parameterSpec = new GCMParameterSpec(128, realIv);
      cipher.init(Cipher.ENCRYPT_MODE, aesKeySpec, parameterSpec);
      cipher.updateAAD(realAad);

      byte[] ciphertext = cipher.doFinal(realPlainText);
      byte[] encryptedData = Arrays.copyOfRange(ciphertext, 0, ciphertext.length - 16);
      byte[] authTag = Arrays.copyOfRange(ciphertext, ciphertext.length - 16, ciphertext.length);

      JsonObject reqData = new JsonObject();
      reqData.addProperty("iv", base64Encode(realIv));
      reqData.addProperty("data", base64Encode(encryptedData));
      reqData.addProperty("authtag", base64Encode(authTag));
      String requestJson = reqData.toString();

      // 计算签名 RSA，待签名串格式：urlpath\nappid\ntimestamp\npostdata
      String payload = buildSignaturePayload(urlPath, appId, timestamp, requestJson);
      byte[] dataBuffer = payload.getBytes(StandardCharsets.UTF_8);
      RSAPrivateKey priKey;
      try {
        String rsaPrivateKey = this.getWxMaConfig().getApiSignatureRsaPrivateKey();
        rsaPrivateKey = rsaPrivateKey.replace("-----BEGIN PRIVATE KEY-----", "");
        rsaPrivateKey = rsaPrivateKey.replace("-----END PRIVATE KEY-----", "");
        rsaPrivateKey = rsaPrivateKey.replaceAll("\\s+", "");
        byte[] decoded = Base64.getDecoder().decode(rsaPrivateKey.getBytes(StandardCharsets.UTF_8));
        PKCS8EncodedKeySpec rsaKeySpec = new PKCS8EncodedKeySpec(decoded);
        priKey = (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(rsaKeySpec);
      } catch (Exception ex) {
        throw new SecurityException("解析RSA KEY失败，请检查ApiSignatureRsaPrivateKey是否正确，需要PKCS8格式私钥", ex);
      }
      Signature signature = Signature.getInstance("RSASSA-PSS");
      // salt长度，需与SHA256结果长度(32)一致
      PSSParameterSpec pssParameterSpec =
          new PSSParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, 32, 1);
      signature.setParameter(pssParameterSpec);
      signature.initSign(priKey);
      signature.update(dataBuffer);
      byte[] sigBuffer = signature.sign();
      String signatureString = base64Encode(sigBuffer);

      Map<String, String> header = new HashMap<>();
      header.put("Wechatmp-Signature", signatureString);
      header.put("Wechatmp-Appid", appId);
      header.put("Wechatmp-TimeStamp", String.valueOf(timestamp));
      header.put("Wechatmp-Serial", rsaKeySn);
      WxMaApiResponse response =
          this.execute(ApiSignaturePostRequestExecutor.create(this), url, header, requestJson);
      String respTs = response.getHeaders().get("Wechatmp-TimeStamp");
      String respAad = urlPath + "|" + appId + "|" + respTs + "|" + aesKeySn;
      if (!appId.equals(response.getHeaders().get("Wechatmp-Appid"))) {
        throw new RuntimeException("响应的appId不符 " + response.getHeaders().get("Wechatmp-Appid"));
      }
      // 省略验证平台签名部分，直接解密内容，返回明文
      String decryptedData = aesDecodeResponse(response, respAad, aesKeySpec);
      WxError error = WxError.fromJson(decryptedData, WxType.MiniApp);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return decryptedData;
    } catch (WxErrorException | SecurityException ex) {
      throw ex;
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private String aesDecodeResponse(WxMaApiResponse response, String aad, SecretKeySpec aesKeySpec)
      throws Exception {
    Map<?, ?> map = GSON.fromJson(response.getContent(), Map.class);
    String iv = (String) map.get("iv");
    String data = (String) map.get("data");
    String authTag = (String) map.get("authtag");

    byte[] dataBytes = Base64.getDecoder().decode(data);
    byte[] authTagBytes = Base64.getDecoder().decode(authTag);
    byte[] newDataBytes = new byte[dataBytes.length + authTagBytes.length];
    System.arraycopy(dataBytes, 0, newDataBytes, 0, dataBytes.length);
    System.arraycopy(authTagBytes, 0, newDataBytes, dataBytes.length, authTagBytes.length);
    byte[] aadBytes = aad.getBytes(StandardCharsets.UTF_8);
    byte[] ivBytes = Base64.getDecoder().decode(iv);

    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(128, ivBytes);
    cipher.init(Cipher.DECRYPT_MODE, aesKeySpec, gcmParameterSpec);
    cipher.updateAAD(aadBytes);
    byte[] decryptedBytes = cipher.doFinal(newDataBytes);

    return new String(decryptedBytes, StandardCharsets.UTF_8);
  }

  @Override
  public WxMaIntracityService getIntracityService() {
    return this.intracityService;
  }

  @Override
  public WxMaComplaintService getComplaintService() {
    return this.complaintService;
  }

  @Override
  public WxMaEmployeeRelationService getEmployeeRelationService() {
    return this.employeeRelationService;
  }

  @Override
  public WxMaFaceService getFaceService() {
    return this.faceService;
  }

  @Override
  public WxMaFreightInsuranceService getWxMaFreightInsuranceService() {
    return this.wxMaFreightInsuranceService;
  }

  @Override
  public WxMaB2bService getWxMaB2bService() {
    return this.wxMaB2bService;
  }

  @Override
  public WxMaServiceMarketService getServiceMarketService() {
    return serviceMarketService;
  }

  @Override
  public WxMaFeedbackService getFeedbackService() {
    return feedbackService;
  }

  @Override
  public WxMaNearbyPoiService getNearbyPoiService() {
    return nearbyPoiService;
  }

  @Override
  public WxMaChargeService getChargeService() {
    return chargeService;
  }

  @Override
  public WxMaSearchService getSearchService() {
    return searchService;
  }

  @Override
  public WxMaRedPacketCoverService getRedPacketCoverService() {
    return redPacketCoverService;
  }

  @Override
  public WxMaStudentService getStudentService() {
    return studentService;
  }

  @Override
  public WxMaB2bStoreAssistantService getB2bStoreAssistantService() {
    return b2bStoreAssistantService;
  }

  @Override
  public WxMaCityService getCityService() {
    return cityService;
  }

  @Override
  public WxMaElderMedicalService getElderMedicalService() {
    return elderMedicalService;
  }
}
