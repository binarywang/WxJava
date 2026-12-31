package me.chanjar.weixin.cp.tp.service.impl;

import com.google.common.base.Joiner;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.WxAccessToken;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxCpErrorMsgEnum;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.session.StandardSessionManager;
import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.common.util.DataUtils;
import me.chanjar.weixin.common.util.RandomUtils;
import me.chanjar.weixin.common.util.crypto.SHA1;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.cp.bean.*;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpTpCustomerAcquisitionBillListRequest;
import me.chanjar.weixin.cp.bean.external.acquisition.WxCpTpCustomerAcquisitionBillListResult;
import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.tp.service.*;
import me.chanjar.weixin.cp.util.crypto.WxCpTpCryptUtil;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.*;

/**
 * .
 *
 * @param <H> the type parameter
 * @param <P> the type parameter
 * @author zhenjun cai
 */
@Slf4j
public abstract class BaseWxCpTpServiceImpl<H, P> implements WxCpTpService, RequestHttp<H, P> {

  private WxCpTpContactService wxCpTpContactService = new WxCpTpContactServiceImpl(this);
  private WxCpTpDepartmentService wxCpTpDepartmentService = new WxCpTpDepartmentServiceImpl(this);
  private WxCpTpMediaService wxCpTpMediaService = new WxCpTpMediaServiceImpl(this);
  private WxCpTpOAService wxCpTpOAService = new WxCpTpOAServiceImpl(this);
  private WxCpTpUserService wxCpTpUserService = new WxCpTpUserServiceImpl(this);
  private WxCpTpOrderService wxCpTpOrderService = new WxCpTpOrderServiceImpl(this);
  private WxCpTpEditionService wxCpTpEditionService = new WxCpTpEditionServiceImpl(this);
  private WxCpTpLicenseService wxCpTpLicenseService = new WxCpTpLicenseServiceImpl(this);
  private WxCpTpIdConvertService wxCpTpIdConvertService = new WxCpTpIdConvertServiceImpl(this);
  private WxCpTpOAuth2Service wxCpTpOAuth2Service = new WxCpTpOAuth2ServiceImpl(this);
  private WxCpTpCustomizedService wxCpTpCustomizedService = new WxCpTpCustomizedServiceImpl(this);
  private WxCpTpMessageService wxCpTpMessageService = new WxCpTpMessageServiceImpl(this);
  private final WxCpTpDeviceDataService wxCpTpDeviceDataService = new WxCpTpDeviceDataServiceImpl(this);
  /**
   * 全局的是否正在刷新access token的锁.
   */
  protected final Object globalSuiteAccessTokenRefreshLock = new Object();


  /**
   * 全局刷新suite ticket的锁
   */
  protected final Object globalSuiteTicketRefreshLock = new Object();

  /**
   * 全局的是否正在刷新jsapi_ticket的锁.
   */
  protected final Object globalJsApiTicketRefreshLock = new Object();

  /**
   * 全局的是否正在刷新auth_corp_jsapi_ticket的锁.
   */
  protected final Object globalAuthCorpJsApiTicketRefreshLock = new Object();

  /**
   * The Global provider token refresh lock.
   */
  protected final Object globalProviderTokenRefreshLock = new Object();

  /**
   * The Config storage.
   */
  protected WxCpTpConfigStorage configStorage;

  private final WxSessionManager sessionManager = new StandardSessionManager();


  /**
   * 临时文件目录.
   */
  private File tmpDirFile;
  private int retrySleepMillis = 1000;
  private int maxRetryTimes = 5;

  @Override
  public boolean checkSignature(String msgSignature, String timestamp, String nonce, String data) {
    try {
      return SHA1.gen(this.configStorage.getToken(), timestamp, nonce, data)
        .equals(msgSignature);
    } catch (Exception e) {
      log.error("Checking signature failed, and the reason is :{}", e.getMessage());
      return false;
    }
  }

  @Override
  public String getSuiteAccessToken() throws WxErrorException {
    return getSuiteAccessToken(false);
  }

  @Override
  public WxAccessToken getSuiteAccessTokenEntity() throws WxErrorException {
    return this.getSuiteAccessTokenEntity(false);
  }

  @Override
  public WxAccessToken getSuiteAccessTokenEntity(boolean forceRefresh) throws WxErrorException {
    getSuiteAccessToken(forceRefresh);
    return this.configStorage.getSuiteAccessTokenEntity();
  }

  @Override
  public String getSuiteTicket() throws WxErrorException {
    if (this.configStorage.isSuiteTicketExpired()) {
      // 本地suite ticket 不存在或者过期
      WxError wxError = WxError.fromJson("{\"errcode\":40085, \"errmsg\":\"invalid suite ticket\"}", WxType.CP);
      throw new WxErrorException(wxError);
    }
    return this.configStorage.getSuiteTicket();
  }

  @Override
  public String getSuiteTicket(boolean forceRefresh) throws WxErrorException {
//     suite ticket由微信服务器推送，不能强制刷新
//    if (forceRefresh) {
//      this.configStorage.expireSuiteTicket();
//    }
    return getSuiteTicket();
  }

  @Override
  public void setSuiteTicket(String suiteTicket) {
    setSuiteTicket(suiteTicket, 28 * 60);
  }

  @Override
  public void setSuiteTicket(String suiteTicket, int expiresInSeconds) {
    synchronized (globalSuiteTicketRefreshLock) {
      this.configStorage.updateSuiteTicket(suiteTicket, expiresInSeconds);
    }
  }

  @Override
  public String getSuiteJsApiTicket(String authCorpId) throws WxErrorException {
    if (this.configStorage.isAuthSuiteJsApiTicketExpired(authCorpId)) {

      String resp = get(configStorage.getApiUrl(GET_SUITE_JSAPI_TICKET),
        "type=agent_config&access_token=" + this.configStorage.getAccessToken(authCorpId), true);

      JsonObject jsonObject = GsonParser.parse(resp);
      if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() == 0) {
        String jsApiTicket = jsonObject.get("ticket").getAsString();
        int expiredInSeconds = jsonObject.get("expires_in").getAsInt();
        synchronized (globalJsApiTicketRefreshLock) {
          configStorage.updateAuthSuiteJsApiTicket(authCorpId, jsApiTicket, expiredInSeconds);
        }
      } else {
        throw new WxErrorException(WxError.fromJson(resp));
      }
    }

    return configStorage.getAuthSuiteJsApiTicket(authCorpId);
  }

  @Override
  public String getSuiteJsApiTicket(String authCorpId, boolean forceRefresh) throws WxErrorException {
    if (forceRefresh) {
      this.configStorage.expireAuthSuiteJsApiTicket(authCorpId);
    }
    return this.getSuiteJsApiTicket(authCorpId);
  }

  @Override
  public String getAuthCorpJsApiTicket(String authCorpId) throws WxErrorException {
    if (this.configStorage.isAuthCorpJsApiTicketExpired(authCorpId)) {

      String resp = get(configStorage.getApiUrl(GET_AUTH_CORP_JSAPI_TICKET),
        "access_token=" + this.configStorage.getAccessToken(authCorpId), true);

      JsonObject jsonObject = GsonParser.parse(resp);
      if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() == 0) {
        String jsApiTicket = jsonObject.get("ticket").getAsString();
        int expiredInSeconds = jsonObject.get("expires_in").getAsInt();

        synchronized (globalAuthCorpJsApiTicketRefreshLock) {
          configStorage.updateAuthCorpJsApiTicket(authCorpId, jsApiTicket, expiredInSeconds);
        }
      } else {
        throw new WxErrorException(WxError.fromJson(resp));
      }
    }
    return configStorage.getAuthCorpJsApiTicket(authCorpId);
  }

  @Override
  public String getAuthCorpJsApiTicket(String authCorpId, boolean forceRefresh) throws WxErrorException {
    if (forceRefresh) {
      this.configStorage.expireAuthCorpJsApiTicket(authCorpId);
    }
    return this.getAuthCorpJsApiTicket(authCorpId);
  }

  @Override
  public WxCpMaJsCode2SessionResult jsCode2Session(String jsCode) throws WxErrorException {
    Map<String, String> params = new HashMap<>(2);
    params.put("js_code", jsCode);
    params.put("grant_type", "authorization_code");

    final String url = configStorage.getApiUrl(JSCODE_TO_SESSION);
    return WxCpMaJsCode2SessionResult.fromJson(this.get(url, Joiner.on("&").withKeyValueSeparator("=").join(params)));
  }


  @Override
  public WxAccessToken getCorpToken(String authCorpId, String permanentCode) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_corpid", authCorpId);
    jsonObject.addProperty("permanent_code", permanentCode);
    String result = post(configStorage.getApiUrl(GET_CORP_TOKEN), jsonObject.toString());

    return WxAccessToken.fromJson(result);
  }

  @Override
  public WxAccessToken getCorpToken(String authCorpId, String permanentCode, boolean forceRefresh)
    throws WxErrorException {
    if (this.configStorage.isAccessTokenExpired(authCorpId) || forceRefresh) {
      WxAccessToken corpToken = this.getCorpToken(authCorpId, permanentCode);
      this.configStorage.updateAccessToken(authCorpId, corpToken.getAccessToken(), corpToken.getExpiresIn());
    }
    return this.configStorage.getAccessTokenEntity(authCorpId);
  }

  @Override
  public WxCpTpCorp getPermanentCode(String authCode) throws WxErrorException {
    return parsePermanentCodeCorp(GET_PERMANENT_CODE, authCode);
  }

  @Override
  public WxCpTpCorp getV2PermanentCode(String authCode) throws WxErrorException {
    return parsePermanentCodeCorp(GET_V2_PERMANENT_CODE, authCode);
  }

  private WxCpTpCorp parsePermanentCodeCorp(String path, String authCode) throws WxErrorException {
    if (StringUtils.isBlank(authCode)) {
      throw new IllegalArgumentException("authCode 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_code", authCode);
    try {
      String result = post(configStorage.getApiUrl(path), jsonObject.toString());
      JsonObject respJson = GsonParser.parse(result);
      WxCpTpCorp wxCpTpCorp;
      if (respJson.has("auth_corp_info") && respJson.get("auth_corp_info").isJsonObject()) {
        wxCpTpCorp = WxCpTpCorp.fromJson(respJson.get("auth_corp_info").getAsJsonObject().toString());
      } else {
        wxCpTpCorp = new WxCpTpCorp();
      }
      if (respJson.has("permanent_code") && !respJson.get("permanent_code").isJsonNull()) {
        wxCpTpCorp.setPermanentCode(respJson.get("permanent_code").getAsString());
      }
      return wxCpTpCorp;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpTpPermanentCodeInfo getPermanentCodeInfo(String authCode) throws WxErrorException {
    return parsePermanentCodeInfo(GET_PERMANENT_CODE, authCode);
  }

  @Override
  public WxCpTpPermanentCodeInfo getV2PermanentCodeInfo(String authCode) throws WxErrorException {
    return parsePermanentCodeInfo(GET_V2_PERMANENT_CODE, authCode);
  }

  private WxCpTpPermanentCodeInfo parsePermanentCodeInfo(String path, String authCode) throws WxErrorException {
    if (StringUtils.isBlank(authCode)) {
      throw new IllegalArgumentException("authCode 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_code", authCode);
    try {
      String result = post(configStorage.getApiUrl(path), jsonObject.toString());
      return WxCpTpPermanentCodeInfo.fromJson(result);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  @SneakyThrows
  public String getPreAuthUrl(String redirectUri, String state) throws WxErrorException {
    String result = get(configStorage.getApiUrl(GET_PREAUTH_CODE), null);
    WxCpTpPreauthCode preAuthCode = WxCpTpPreauthCode.fromJson(result);
    String preAuthUrl = "https://open.work.weixin.qq.com/3rdapp/install?suite_id=" + configStorage.getSuiteId() +
      "&pre_auth_code=" + preAuthCode.getPreAuthCode() + "&redirect_uri=" + URLEncoder.encode(redirectUri, "utf-8");
    if (StringUtils.isNotBlank(state)) {
      preAuthUrl += "&state=" + state;
    }
    return preAuthUrl;
  }

  @Override
  @SneakyThrows
  public String getPreAuthUrl(String redirectUri, String state, int authType) throws WxErrorException {
    String result = get(configStorage.getApiUrl(GET_PREAUTH_CODE), null);
    WxCpTpPreauthCode preAuthCode = WxCpTpPreauthCode.fromJson(result);
    String setSessionUrl = configStorage.getApiUrl(SET_SESSION_INFO);

    Map<String, Object> sessionInfo = new HashMap<>(1);
    sessionInfo.put("auth_type", authType);
    Map<String, Object> param = new HashMap<>(2);
    param.put("pre_auth_code", preAuthCode.getPreAuthCode());
    param.put("session_info", sessionInfo);
    String postData = new Gson().toJson(param);

    post(setSessionUrl, postData);

    String preAuthUrl = "https://open.work.weixin.qq.com/3rdapp/install?suite_id=" + configStorage.getSuiteId() +
      "&pre_auth_code=" + preAuthCode.getPreAuthCode() + "&redirect_uri=" + URLEncoder.encode(redirectUri, "utf-8");
    if (StringUtils.isNotBlank(state)) {
      preAuthUrl += "&state=" + state;
    }
    return preAuthUrl;
  }

  @Override
  public WxCpTpAuthInfo getAuthInfo(String authCorpId, String permanentCode) throws WxErrorException {
    if (StringUtils.isBlank(authCorpId) || StringUtils.isBlank(permanentCode)) {
      throw new IllegalArgumentException("authCorpId 和 permanentCode 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_corpid", authCorpId);
    jsonObject.addProperty("permanent_code", permanentCode);
    try {
      String result = post(configStorage.getApiUrl(GET_AUTH_INFO), jsonObject.toString());
      return WxCpTpAuthInfo.fromJson(result);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String get(String url, String queryParam) throws WxErrorException {
    return execute(SimpleGetRequestExecutor.create(this), url, queryParam);
  }

  @Override
  public String get(String url, String queryParam, boolean withoutSuiteAccessToken) throws WxErrorException {
    return execute(SimpleGetRequestExecutor.create(this), url, queryParam, withoutSuiteAccessToken);
  }

  @Override
  public String post(String url, String postData) throws WxErrorException {
    return execute(SimplePostRequestExecutor.create(this), url, postData, false);
  }

  /**
   * Post string.
   *
   * @param url                     the url
   * @param postData                the post data
   * @param withoutSuiteAccessToken the without suite access token
   * @return the string
   * @throws WxErrorException the wx error exception
   */
  @Override
  public String post(String url, String postData, boolean withoutSuiteAccessToken) throws WxErrorException {
    return execute(SimplePostRequestExecutor.create(this), url, postData, withoutSuiteAccessToken);
  }

  /**
   * 向微信端发送请求，在这里执行的策略是当发生access_token过期时才去刷新，然后重新执行请求，而不是全局定时请求.
   */
  @Override
  public <T, E> T execute(RequestExecutor<T, E> executor, String uri, E data) throws WxErrorException {
    return execute(executor, uri, data, false);
  }

  /**
   * Execute t.
   *
   * @param <T>                     the type parameter
   * @param <E>                     the type parameter
   * @param executor                the executor
   * @param uri                     the uri
   * @param data                    the data
   * @param withoutSuiteAccessToken the without suite access token
   * @return the t
   * @throws WxErrorException the wx error exception
   */
  @Override
  public <T, E> T execute(RequestExecutor<T, E> executor, String uri, E data, boolean withoutSuiteAccessToken) throws WxErrorException {
    int retryTimes = 0;
    do {
      try {
        return this.executeInternal(executor, uri, data, withoutSuiteAccessToken);
      } catch (WxErrorException e) {
        if (retryTimes + 1 > this.maxRetryTimes) {
          log.warn("重试达到最大次数【{}】", this.maxRetryTimes);
          //最后一次重试失败后，直接抛出异常，不再等待
          throw new WxRuntimeException("微信服务端异常，超出重试次数");
        }

        WxError error = e.getError();
        /*
         * -1 系统繁忙, 1000ms后重试
         */
        if (error.getErrorCode() == -1) {
          int sleepMillis = this.retrySleepMillis * (1 << retryTimes);
          try {
            log.debug("微信系统繁忙，{} ms 后重试(第{}次)", sleepMillis, retryTimes + 1);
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

  /**
   * Execute internal t.
   *
   * @param <T>      the type parameter
   * @param <E>      the type parameter
   * @param executor the executor
   * @param uri      the uri
   * @param data     the data
   * @return the t
   * @throws WxErrorException the wx error exception
   */
  protected <T, E> T executeInternal(RequestExecutor<T, E> executor, String uri, E data) throws WxErrorException {
    return executeInternal(executor, uri, data, false);
  }

  /**
   * Execute internal t.
   *
   * @param <T>                     the type parameter
   * @param <E>                     the type parameter
   * @param executor                the executor
   * @param uri                     the uri
   * @param data                    the data
   * @param withoutSuiteAccessToken the without suite access token
   * @return the t
   * @throws WxErrorException the wx error exception
   */
  protected static boolean isSensitiveRequest(String uri) {
    if (uri == null) {
      return false;
    }
    return uri.contains("/cgi-bin/devicedata/")
      || uri.contains("/cgi-bin/service/get_suite_token")
      || uri.contains("/cgi-bin/service/get_provider_token")
      || uri.contains("/cgi-bin/service/get_pre_auth_code")
      || uri.contains("/cgi-bin/service/set_session_info")
      || uri.contains("/cgi-bin/service/get_permanent_code")
      || uri.contains("/cgi-bin/service/v2/get_permanent_code")
      || uri.contains("/cgi-bin/service/get_corp_token")
      || uri.contains("/cgi-bin/service/get_auth_info")
      || uri.contains("/cgi-bin/service/get_register_info")
      || uri.contains("/cgi-bin/service/get_login_info")
      || uri.contains("/cgi-bin/service/auth/getuserinfo3rd")
      || uri.contains("/cgi-bin/service/auth/getuserdetail3rd")
      || uri.contains("/cgi-bin/service/miniprogram/jscode2session")
      || uri.contains("/cgi-bin/service/get_order")
      || uri.contains("/cgi-bin/service/get_order_list")
      || uri.contains("/cgi-bin/service/get_account_balance")
      || uri.contains("/cgi-bin/service/finish_openid_migration")
      || uri.contains("/cgi-bin/service/corpid_to_opencorpid")
      || uri.contains("/cgi-bin/service/externalcontact/")
      || uri.contains("/cgi-bin/service/customer_acquisition/")
      || uri.contains("/cgi-bin/service/media/upload")
      || uri.contains("/cgi-bin/service/contact/")
      || uri.contains("/cgi-bin/sync/contact_sync_success")
      || uri.contains("/cgi-bin/license/")
      || uri.contains("/cgi-bin/paytool/")
      || uri.contains("/cgi-bin/agent/set_scope")
      || uri.contains("/cgi-bin/agent/get_permissions")
      || uri.contains("/cgi-bin/agent/claim_customized_app")
      || uri.contains("/cgi-bin/agent/set_app_migrate_flag")
      || uri.contains("/cgi-bin/agent/get_app_migrate_flag")
      || uri.contains("/cgi-bin/user/list_member_auth")
      || uri.contains("/cgi-bin/user/check_member_auth")
      || uri.contains("/cgi-bin/user/list_selected_ticket_user")
      || uri.contains("/cgi-bin/user/create")
      || uri.contains("/cgi-bin/user/update")
      || uri.contains("/cgi-bin/user/getuserid")
      || uri.contains("/cgi-bin/user/get_userid_by_email")
      || uri.contains("/cgi-bin/idconvert/")
      || uri.contains("/cgi-bin/corp/apply_mass_call_ticket")
      || uri.contains("/cgi-bin/corp/get_openid_migration")
      || uri.contains("/cgi-bin/externalcontact/batch_to_external_userid")
      || uri.contains("/cgi-bin/externalcontact/get_new_external_userid")
      || uri.contains("/cgi-bin/externalcontact/groupchat/get_new_external_userid")
      || uri.contains("/cgi-bin/externalcontact/check_follow_user")
      || uri.contains("/cgi-bin/externalcontact/customer_acquisition")
      || uri.contains("/cgi-bin/chatdata/")
      || uri.contains("/cgi-bin/docdata/")
      || uri.contains("/cgi-bin/advanced_api/");
  }

  static String redactQueryString(String uri) {
    if (uri == null) {
      return null;
    }
    int queryStart = uri.indexOf('?');
    return queryStart < 0 ? uri : uri.substring(0, queryStart) + "?******";
  }

  protected <T, E> T executeInternal(RequestExecutor<T, E> executor, String uri, E data,
                                     boolean withoutSuiteAccessToken) throws WxErrorException {
    boolean sensitiveRequest = isSensitiveRequest(uri);
    Object dataForLog = sensitiveRequest ? "[redacted]" : DataUtils.handleDataWithSecret(data);
    String uriForLog = redactQueryString(uri);

    if (uri.contains("suite_access_token=")) {
      throw new IllegalArgumentException("uri参数中不允许有suite_access_token: " + uriForLog);
    }
    String uriWithAccessToken;
    if (!withoutSuiteAccessToken) {
      String suiteAccessToken = getSuiteAccessToken(false);
      uriWithAccessToken = uri + (uri.contains("?") ? "&" : "?") + "suite_access_token=" + suiteAccessToken;
    } else {
      uriWithAccessToken = uri;
    }


    try {
      T result = executor.execute(uriWithAccessToken, data, WxType.CP);
      log.debug("\n【请求地址】: {}\n【请求参数】：{}\n【响应数据】：{}", uriForLog, dataForLog,
        sensitiveRequest ? "[redacted]" : result);
      return result;
    } catch (WxErrorException e) {
      WxError error = e.getError();
      /*
       * 发生以下情况时尝试刷新suite_access_token
       * 42009 suite_access_token已过期
       */
      if (!uri.contains("/cgi-bin/devicedata/") && !withoutSuiteAccessToken
        && error.getErrorCode() == WxCpErrorMsgEnum.CODE_42009.getCode()) {
        // 强制设置wxCpTpConfigStorage它的suite access token过期了，这样在下一次请求里就会刷新suite access token
        this.configStorage.expireSuiteAccessToken();
        if (this.configStorage.autoRefreshToken()) {
          log.warn("即将重新获取新的access_token，错误代码：{}，错误信息：{}", error.getErrorCode(),
            sensitiveRequest ? "[redacted]" : error.getErrorMsg());
          return this.execute(executor, uri, data, withoutSuiteAccessToken);
        }
      }

      if (error.getErrorCode() != 0) {
        log.error("\n【请求地址】: {}\n【请求参数】：{}\n【错误信息】：{}", uriForLog, dataForLog,
          sensitiveRequest ? error.getErrorCode() : error);
        throw new WxErrorException(error, e);
      }
      return null;
    } catch (IOException e) {
      log.error("\n【请求地址】: {}\n【请求参数】：{}\n【异常信息】：{}", uriForLog, dataForLog,
        sensitiveRequest ? e.getClass().getSimpleName() : e.getMessage());
      throw new WxRuntimeException(e);
    }
  }

  @Override
  public void setWxCpTpConfigStorage(WxCpTpConfigStorage wxConfigProvider) {
    this.configStorage = wxConfigProvider;
    this.initHttp();
  }

  @Override
  public void setRetrySleepMillis(int retrySleepMillis) {
    this.retrySleepMillis = retrySleepMillis;
  }


  @Override
  public void setMaxRetryTimes(int maxRetryTimes) {
    this.maxRetryTimes = maxRetryTimes;
  }

  /**
   * Gets tmp dir file.
   *
   * @return the tmp dir file
   */
  public File getTmpDirFile() {
    return this.tmpDirFile;
  }

  /**
   * Sets tmp dir file.
   *
   * @param tmpDirFile the tmp dir file
   */
  public void setTmpDirFile(File tmpDirFile) {
    this.tmpDirFile = tmpDirFile;
  }

  @Override
  public RequestHttp<?, ?> getRequestHttp() {
    return this;
  }

  @Override
  public WxSessionManager getSessionManager() {
    return this.sessionManager;
  }

  @Override
  public WxCpTpUserInfo getUserInfo3rd(String code) throws WxErrorException {
    String url = configStorage.getApiUrl(GET_USERINFO3RD);
    String encodedCode = code == null ? "" : SensitiveRequestUtils.encodeQueryValue(code);
    String result = get(url + "?code=" + encodedCode, null);
    return WxCpTpUserInfo.fromJson(result);
  }

  @Override
  public WxCpTpUserDetail getUserDetail3rd(String userTicket) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("user_ticket", userTicket);
    String result = post(configStorage.getApiUrl(GET_USERDETAIL3RD), jsonObject.toString());
    return WxCpTpUserDetail.fromJson(result);
  }

  @Override
  public WxTpLoginInfo getLoginInfo(String authCode) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_code", authCode);
    String accessToken = getWxCpProviderToken();
    String encodedToken = accessToken == null ? "" : SensitiveRequestUtils.encodeQueryValue(accessToken);
    String responseText = post(configStorage.getApiUrl(GET_LOGIN_INFO) + "?access_token=" + encodedToken,
      jsonObject.toString(), true);
    return WxTpLoginInfo.fromJson(responseText);
  }

  @Override
  public WxTpCustomizedAuthUrl getCustomizedAuthUrl(String state, List<String> templateIdList) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("state", state);
    jsonObject.add("templateid_list", WxGsonBuilder.create().toJsonTree(templateIdList).getAsJsonArray());

    String providerToken = getWxCpProviderToken();
    String encodedToken = providerToken == null ? "" : SensitiveRequestUtils.encodeQueryValue(providerToken);
    String responseText = post(configStorage.getApiUrl(GET_CUSTOMIZED_AUTH_URL) + "?provider_access_token=" + encodedToken, jsonObject.toString(), true);
    return WxTpCustomizedAuthUrl.fromJson(responseText);
  }

  @Override
  public String getWxCpProviderToken() throws WxErrorException {
    if (this.configStorage.isProviderTokenExpired()) {

      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("corpid", configStorage.getCorpId());
      jsonObject.addProperty("provider_secret", configStorage.getProviderSecret());
      //providerAccessToken 的获取不需要suiteAccessToken ,一不必要，二可以提高效率
      WxCpProviderToken wxCpProviderToken =
        WxCpProviderToken.fromJson(this.post(this.configStorage.getApiUrl(GET_PROVIDER_TOKEN)
          , jsonObject.toString(), true));
      String providerAccessToken = wxCpProviderToken.getProviderAccessToken();
      Integer expiresIn = wxCpProviderToken.getExpiresIn();

      synchronized (globalProviderTokenRefreshLock) {
        configStorage.updateProviderToken(providerAccessToken, expiresIn - 200);
      }
    }
    return configStorage.getProviderToken();
  }

  @Override
  public WxCpProviderToken getWxCpProviderTokenEntity() throws WxErrorException {
    return this.getWxCpProviderTokenEntity(false);
  }

  @Override
  public WxCpProviderToken getWxCpProviderTokenEntity(boolean forceRefresh) throws WxErrorException {
    if (forceRefresh) {
      this.configStorage.expireProviderToken();
    }
    this.getWxCpProviderToken();
    return this.configStorage.getProviderTokenEntity();
  }

  @Override
  public WxCpTpContactService getWxCpTpContactService() {
    return wxCpTpContactService;
  }

  @Override
  public WxCpTpDepartmentService getWxCpTpDepartmentService() {
    return wxCpTpDepartmentService;
  }

  @Override
  public WxCpTpMediaService getWxCpTpMediaService() {
    return wxCpTpMediaService;
  }

  @Override
  public WxCpTpOAService getWxCpTpOAService() {
    return wxCpTpOAService;
  }

  @Override
  public WxCpTpUserService getWxCpTpUserService() {
    return wxCpTpUserService;
  }

  @Override
  public void setWxCpTpContactService(WxCpTpContactService wxCpTpContactService) {
    this.wxCpTpContactService = wxCpTpContactService;
  }

  @Override
  public void setWxCpTpDepartmentService(WxCpTpDepartmentService wxCpTpDepartmentService) {
    this.wxCpTpDepartmentService = wxCpTpDepartmentService;
  }

  @Override
  public void setWxCpTpMediaService(WxCpTpMediaService wxCpTpMediaService) {
    this.wxCpTpMediaService = wxCpTpMediaService;
  }

  @Override
  public void setWxCpTpOAService(WxCpTpOAService wxCpTpOAService) {
    this.wxCpTpOAService = wxCpTpOAService;
  }


  @Override
  public WxCpTpLicenseService getWxCpTpLicenseService() {
    return wxCpTpLicenseService;
  }


  @Override
  public void setWxCpTpLicenseService(WxCpTpLicenseService wxCpTpLicenseService) {
    this.wxCpTpLicenseService = wxCpTpLicenseService;
  }

  @Override
  public WxCpTpMessageService getWxCpTpMessageService() {
    return wxCpTpMessageService;
  }

  @Override
  public void setWxCpTpMessageService(WxCpTpMessageService wxCpTpMessageService) {
    this.wxCpTpMessageService = wxCpTpMessageService;
  }

  @Override
  public void setWxCpTpUserService(WxCpTpUserService wxCpTpUserService) {
    this.wxCpTpUserService = wxCpTpUserService;
  }


  /**
   *
   * @param encryptedXml         the encrypted xml
   * @param timestamp            the timestamp
   * @param nonce                the nonce
   * @param msgSignature         the msg signature
   * @return                     the wx cp tp xml message
   */
  @Override
  public WxCpTpXmlMessage fromEncryptedXml(String encryptedXml,
                                            String timestamp, String nonce, String msgSignature) {
   return WxCpTpXmlMessage.fromEncryptedXml(encryptedXml,this.configStorage,timestamp,nonce,msgSignature);
  }

  @Override
  public String getVerifyDecrypt(String sVerifyEchoStr) {
    WxCpTpCryptUtil cryptUtil = new WxCpTpCryptUtil(this.configStorage);
    return cryptUtil.decrypt(sVerifyEchoStr);
  }

  @Override
  public WxCpTpAdmin getAdminList(String authCorpId, Integer agentId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_corpid", authCorpId);
    jsonObject.addProperty("agentid", agentId);
    String result = post(configStorage.getApiUrl(GET_ADMIN_LIST), jsonObject.toString());
    return WxCpTpAdmin.fromJson(result);
  }

  public WxCpTpAppQrcode getAppQrcode(String suiteId, String appId, String state, Integer style, Integer resultType) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("suite_id", suiteId);
    jsonObject.addProperty("appid", appId);
    jsonObject.addProperty("state", state);
    jsonObject.addProperty("style", style);
    jsonObject.addProperty("result_type", resultType);
    String result = post(configStorage.getApiUrl(GET_APP_QRCODE), jsonObject.toString());
    return WxCpTpAppQrcode.fromJson(result);
  }

  @Override
  public WxCpTpCorpId2OpenCorpId corpId2OpenCorpId(String corpId) throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    try {
      String providerToken = getWxCpProviderToken();
      if (StringUtils.isBlank(providerToken)) {
        throw new WxErrorException("服务商 provider_access_token 不能为空");
      }
      String url = configStorage.getApiUrl(CORPID_TO_OPENCORPID)
        + "?provider_access_token=" + SensitiveRequestUtils.encodeQueryValue(providerToken);
      String result = post(url, jsonObject.toString(), true);
      return WxCpTpCorpId2OpenCorpId.fromJson(result);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxJsapiSignature createAuthCorpJsApiTicketSignature(String url, String authCorpId) throws WxErrorException {
    return doCreateWxJsapiSignature(url, authCorpId, this.getAuthCorpJsApiTicket(authCorpId));
  }

  @Override
  public WxJsapiSignature createSuiteJsApiTicketSignature(String url, String authCorpId) throws WxErrorException {
    return doCreateWxJsapiSignature(url, authCorpId, this.getSuiteJsApiTicket(authCorpId));
  }

  @Override
  public void expireSuiteAccessToken() {
    this.configStorage.expireSuiteAccessToken();
  }

  @Override
  public void expireAccessToken(String authCorpId) {
    this.configStorage.expireAccessToken(authCorpId);
  }

  @Override
  public void expireAuthCorpJsApiTicket(String authCorpId) {
    this.configStorage.expireAuthCorpJsApiTicket(authCorpId);
  }

  @Override
  public void expireAuthSuiteJsApiTicket(String authCorpId) {
    this.configStorage.expireAuthSuiteJsApiTicket(authCorpId);
  }

  @Override
  public void expireProviderToken() {
    this.configStorage.expireProviderToken();
  }

  @Override
  public WxCpTpOrderService getWxCpTpOrderService() {
    return wxCpTpOrderService;
  }

  @Override
  public void setWxCpTpOrderService(WxCpTpOrderService wxCpTpOrderService) {
    this.wxCpTpOrderService = wxCpTpOrderService;
  }

  @Override
  public WxCpTpEditionService getWxCpTpEditionService() {
    return wxCpTpEditionService;
  }

  @Override
  public void setWxCpTpOrderService(WxCpTpEditionService wxCpTpEditionService) {
    this.wxCpTpEditionService = wxCpTpEditionService;
  }

  private WxJsapiSignature doCreateWxJsapiSignature(String url, String authCorpId, String jsapiTicket) {
    long timestamp = System.currentTimeMillis() / 1000;
    String noncestr = RandomUtils.getRandomStr();
    String signature = SHA1
      .genWithAmple("jsapi_ticket=" + jsapiTicket, "noncestr=" + noncestr, "timestamp=" + timestamp,
        "url=" + url);
    WxJsapiSignature jsapiSignature = new WxJsapiSignature();
    jsapiSignature.setTimestamp(timestamp);
    jsapiSignature.setNonceStr(noncestr);
    jsapiSignature.setUrl(url);
    jsapiSignature.setSignature(signature);
    jsapiSignature.setAppId(authCorpId);

    return jsapiSignature;
  }

  @Override
  public WxCpTpIdConvertService getWxCpTpIdConverService() {
    return wxCpTpIdConvertService;
  }

  @Override
  public void setWxCpTpIdConverService(WxCpTpIdConvertService wxCpTpIdConvertService) {
    this.wxCpTpIdConvertService = wxCpTpIdConvertService;
  }


  @Override
  public WxCpTpOAuth2Service getWxCpTpOAuth2Service() {
    return wxCpTpOAuth2Service;
  }

  @Override
  public void setWxCpTpOAuth2Service(WxCpTpOAuth2Service wxCpTpOAuth2Service) {
    this.wxCpTpOAuth2Service = wxCpTpOAuth2Service;
  }

  @Override
  public WxCpTpCustomizedService getWxCpTpCustomizedService() {
    return wxCpTpCustomizedService;
  }

  @Override
  public void setWxCpTpCustomizedService(WxCpTpCustomizedService wxCpTpCustomizedService) {
    this.wxCpTpCustomizedService = wxCpTpCustomizedService;
  }

  @Override
  public WxCpTpConfigStorage getWxCpTpConfigStorage() {
    return this.configStorage;
  }

  @Override
  public WxCpTpDeviceDataService getWxCpTpDeviceDataService() {
    return wxCpTpDeviceDataService;
  }

  @FunctionalInterface
  private interface SensitiveAction<T> {
    T run() throws WxErrorException;
  }

  private <T> T executeSensitive(SensitiveAction<T> action) throws WxErrorException {
    try {
      return action.run();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpTpRegisterInfo getRegisterInfo(String registerCode) throws WxErrorException {
    if (StringUtils.isBlank(registerCode)) {
      throw new IllegalArgumentException("registerCode 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("register_code", registerCode);
      String providerToken = getWxCpProviderToken();
      String encodedToken = providerToken == null ? "" : SensitiveRequestUtils.encodeQueryValue(providerToken);
      String url = configStorage.getApiUrl(GET_REGISTER_INFO) + "?provider_access_token=" + encodedToken;
      String result = post(url, jsonObject.toString(), true);
      return WxCpTpRegisterInfo.fromJson(result);
    });
  }

  @Override
  public WxCpTpAgentSetScopeResult setRegisterAgentScope(String contactSyncAccessToken,
                                                         WxCpTpAgentSetScopeRequest request) throws WxErrorException {
    if (StringUtils.isBlank(contactSyncAccessToken)) {
      throw new IllegalArgumentException("contactSyncAccessToken 不能为空");
    }
    if (request == null || request.getAgentId() == null) {
      throw new IllegalArgumentException("request 和 agentId 不能为空");
    }
    return executeSensitive(() -> {
      String url = configStorage.getApiUrl(AGENT_SET_SCOPE)
        + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(contactSyncAccessToken);
      String result = post(url, request.toJson(), true);
      return WxCpTpAgentSetScopeResult.fromJson(result);
    });
  }

  @Override
  public WxCpBaseResp contactSyncSuccess(String contactSyncAccessToken) throws WxErrorException {
    if (StringUtils.isBlank(contactSyncAccessToken)) {
      throw new IllegalArgumentException("contactSyncAccessToken 不能为空");
    }
    return executeSensitive(() -> {
      String url = configStorage.getApiUrl(CONTACT_SYNC_SUCCESS)
        + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(contactSyncAccessToken);
      String result = get(url, null, true);
      return WxCpBaseResp.fromJson(result);
    });
  }

  @Override
  public WxCpTpPreauthCode getPreAuthCode() throws WxErrorException {
    return executeSensitive(() -> {
      String result = get(configStorage.getApiUrl(GET_PREAUTH_CODE), null);
      return WxCpTpPreauthCode.fromJson(result);
    });
  }

  @Override
  public WxCpBaseResp setSessionInfo(WxCpTpSetSessionInfoRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getPreAuthCode()) || request.getSessionInfo() == null) {
      throw new IllegalArgumentException("request、preAuthCode 和 sessionInfo 不能为空");
    }
    return executeSensitive(() -> {
      String result = post(configStorage.getApiUrl(SET_SESSION_INFO), request.toJson());
      return WxCpBaseResp.fromJson(result);
    });
  }

  @Override
  public WxCpTpAgentPermissions getAgentPermissions(String authCorpId) throws WxErrorException {
    if (StringUtils.isBlank(authCorpId)) {
      throw new IllegalArgumentException("authCorpId 不能为空");
    }
    String accessToken = configStorage.getAccessToken(authCorpId);
    if (StringUtils.isBlank(accessToken)) {
      throw new WxErrorException("授权企业 access_token 不能为空");
    }
    return executeSensitive(() -> {
      String url = configStorage.getApiUrl(GET_AGENT_PERMISSIONS)
        + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(accessToken);
      String result = post(url, "{}", true);
      return WxCpTpAgentPermissions.fromJson(result);
    });
  }

  @Override
  public WxCpTpCustomerAcquisitionBillListResult getCustomerAcquisitionBillList(
    WxCpTpCustomerAcquisitionBillListRequest request) throws WxErrorException {
    if (request == null || request.getBeginTime() == null || request.getEndTime() == null
      || StringUtils.isBlank(request.getAuthCorpId())) {
      throw new IllegalArgumentException("beginTime、endTime 和 authCorpId 不能为空");
    }
    return executeSensitive(() -> {
      String result = post(configStorage.getApiUrl(CUSTOMER_ACQUISITION_GET_BILL_LIST), request.toJson());
      return WxCpTpCustomerAcquisitionBillListResult.fromJson(result);
    });
  }

  @Override
  public WxCpBaseResp claimCustomizedApp(String corpAccessToken, String suiteAccessToken) throws WxErrorException {
    if (StringUtils.isBlank(corpAccessToken) || StringUtils.isBlank(suiteAccessToken)) {
      throw new IllegalArgumentException("corpAccessToken 和 suiteAccessToken 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject body = new JsonObject();
      body.addProperty("suite_access_token", suiteAccessToken);
      String url = configStorage.getApiUrl(CLAIM_CUSTOMIZED_APP)
        + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(corpAccessToken);
      String result = post(url, body.toString(), true);
      return WxCpBaseResp.fromJson(result);
    });
  }
}
