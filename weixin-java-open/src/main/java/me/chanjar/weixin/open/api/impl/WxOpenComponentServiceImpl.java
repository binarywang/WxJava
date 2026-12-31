package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.bean.result.WxMinishopImageUploadResult;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.crypto.SHA1;
import me.chanjar.weixin.common.util.http.URIUtil;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.open.api.*;
import me.chanjar.weixin.open.bean.*;
import me.chanjar.weixin.open.bean.auth.WxOpenAuthorizationInfo;
import me.chanjar.weixin.open.bean.ma.WxOpenMaApplyOrderPathInfo;
import me.chanjar.weixin.open.bean.message.WxOpenXmlMessage;
import me.chanjar.weixin.open.bean.minishop.*;
import me.chanjar.weixin.open.bean.minishop.coupon.WxMinishopCoupon;
import me.chanjar.weixin.open.bean.minishop.coupon.WxMinishopCouponStock;
import me.chanjar.weixin.open.bean.minishop.goods.*;
import me.chanjar.weixin.open.bean.minishop.limitdiscount.LimitDiscountGoods;
import me.chanjar.weixin.open.bean.minishop.limitdiscount.LimitDiscountSku;
import me.chanjar.weixin.open.bean.result.*;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.GetShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.GetTcbEnvListResponse;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

/**
 * @author <a href="https://github.com/007gzs">007</a>
 */
@Slf4j
@AllArgsConstructor
public class WxOpenComponentServiceImpl implements WxOpenComponentService {

  // 授权服务持有当前组件及其配置，不能跨组件共享。
  private final Map<String, WxOpenMpService> mpServices = new ConcurrentHashMap<>();
  private final Map<String, WxOpenMaService> maServices = new ConcurrentHashMap<>();
  private final Map<String, WxOpenFastMaService> fastMaServices = new ConcurrentHashMap<>();
  private final Map<String, WxOpenMinishopService> minishopServices = new ConcurrentHashMap<>();

  private static final Gson DEFAULT_GSON = new Gson();
  private final WxOpenService wxOpenService;
  private final WxOpenComponentTcbService tcbService = new WxOpenComponentTcbServiceImpl(this);

  @Override
  public WxOpenComponentTcbService getTcbService() {
    return tcbService;
  }

  @Override
  public WxOpenMpService getWxMpServiceByAppid(String appId) {
    WxOpenMpService cached = mpServices.get(appId);
    if (cached != null) {
      return cached;
    }
    return mpServices.computeIfAbsent(appId, id -> {
      WxOpenConfigStorage storage = getWxOpenConfigStorage();
      WxOpenMpService service = new WxOpenMpServiceImpl(this, id, storage.getWxMpConfigStorage(id));
      service.setMaxRetryTimes(storage.getMaxRetryTimes());
      service.setRetrySleepMillis(storage.getRetrySleepMillis());
      return service;
    });
  }

  @Override
  public WxOpenMaService getWxMaServiceByAppid(String appId) {
    WxOpenMaService cached = maServices.get(appId);
    if (cached != null) {
      return cached;
    }
    return maServices.computeIfAbsent(appId, id -> {
      WxOpenConfigStorage storage = getWxOpenConfigStorage();
      WxOpenMaService service = new WxOpenMaServiceImpl(this, id, storage.getWxMaConfig(id));
      service.setMaxRetryTimes(storage.getMaxRetryTimes());
      service.setRetrySleepMillis(storage.getRetrySleepMillis());
      return service;
    });
  }

  @Override
  public WxOpenFastMaService getWxFastMaServiceByAppid(String appId) {
    WxOpenFastMaService cached = fastMaServices.get(appId);
    if (cached != null) {
      return cached;
    }
    return fastMaServices.computeIfAbsent(appId, id -> {
      WxOpenConfigStorage storage = getWxOpenConfigStorage();
      WxOpenFastMaService service = new WxOpenFastMaServiceImpl(this, id, storage.getWxMaConfig(id));
      service.setMaxRetryTimes(storage.getMaxRetryTimes());
      service.setRetrySleepMillis(storage.getRetrySleepMillis());
      return service;
    });
  }

  @Override
  public WxOpenMinishopService getWxMinishopServiceByAppid(String appId) {
    WxOpenMinishopService cached = minishopServices.get(appId);
    if (cached != null) {
      return cached;
    }
    return minishopServices.computeIfAbsent(appId, id -> {
      WxOpenConfigStorage storage = getWxOpenConfigStorage();
      return new WxOpenMinishopServiceImpl(this, id, storage.getWxMaConfig(id));
    });
  }

  public WxOpenService getWxOpenService() {
    return wxOpenService;
  }

  @Override
  public WxOpenConfigStorage getWxOpenConfigStorage() {
    return wxOpenService.getWxOpenConfigStorage();
  }

  @Override
  public boolean checkSignature(String timestamp, String nonce, String signature) {
    try {
      return SHA1.gen(getWxOpenConfigStorage().getComponentToken(), timestamp, nonce)
        .equals(signature);
    } catch (Exception e) {
      log.error("Checking signature failed, and the reason is :{}", e.getMessage());
      return false;
    }
  }

  @Override
  public void startPushTicket() throws WxErrorException {
    WxOpenConfigStorage config = getWxOpenConfigStorage();

    JsonObject json = new JsonObject();
    json.addProperty("component_appid", config.getComponentAppId());
    json.addProperty("component_secret", config.getComponentAppSecret());

    try {
      getWxOpenService().post(API_START_PUSH_TICKET, json.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String getComponentAccessToken(boolean forceRefresh) throws WxErrorException {
    final WxOpenConfigStorage config = this.getWxOpenConfigStorage();
    if (!config.isComponentAccessTokenExpired() && !forceRefresh) {
      return config.getComponentAccessToken();
    }
    Lock lock = config.getComponentAccessTokenLock();
    lock.lock();
    try {
      if (!config.isComponentAccessTokenExpired() && !forceRefresh) {
        return config.getComponentAccessToken();
      }
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
      jsonObject.addProperty("component_appsecret", getWxOpenConfigStorage().getComponentAppSecret());
      jsonObject.addProperty("component_verify_ticket", getWxOpenConfigStorage().getComponentVerifyTicket());

      String responseContent;
      try {
        responseContent = this.getWxOpenService().post(API_COMPONENT_TOKEN_URL, jsonObject.toString());
      } catch (WxErrorException e) {
        throw SensitiveRequestUtils.sanitize(e);
      } catch (RuntimeException e) {
        throw SensitiveRequestUtils.sanitize(e);
      }
      WxOpenComponentAccessToken componentAccessToken = WxOpenComponentAccessToken.fromJson(responseContent);
      config.updateComponentAccessToken(componentAccessToken);
      return config.getComponentAccessToken();
    } finally {
      lock.unlock();
    }
  }

  @Override
  public String post(String uri, String postData) throws WxErrorException {
    return post(uri, postData, "component_access_token");
  }

  @Override
  public String post(String uri, String postData, String accessTokenKey) throws WxErrorException {
    return postWithComponentToken(uri, postData, accessTokenKey, true);
  }

  private String postWithComponentToken(String uri, String postData, String accessTokenKey, boolean allowAutoRefresh)
    throws WxErrorException {
    boolean sensitive = WxOpenServiceAbstractImpl.isSensitiveRequest(uri);
    String componentAccessToken = getComponentAccessToken(false);
    String tokenParam = sensitive ? SensitiveRequestUtils.encodeQueryValue(componentAccessToken) : componentAccessToken;
    String uriWithComponentAccessToken = uri + (uri.contains("?") ? "&" : "?") + accessTokenKey + "=" + tokenParam;
    try {
      return getWxOpenService().post(uriWithComponentAccessToken, postData);
    } catch (WxErrorException e) {
      WxError error = e.getError();
      if (WxConsts.ACCESS_TOKEN_ERROR_CODES.contains(error.getErrorCode())) {
        // 强制设置access token过期，这样在下一次请求里就会刷新access token
        Lock lock = this.getWxOpenConfigStorage().getComponentAccessTokenLock();
        lock.lock();
        try {
          if (StringUtils.equals(componentAccessToken, this.getWxOpenConfigStorage().getComponentAccessToken())) {
            this.getWxOpenConfigStorage().expireComponentAccessToken();
          }
        } catch (Exception ex) {
          this.getWxOpenConfigStorage().expireComponentAccessToken();
        } finally {
          lock.unlock();
        }

        if (allowAutoRefresh && this.getWxOpenConfigStorage().autoRefreshToken()) {
          log.warn("即将重新获取新的access_token，错误代码：{}，错误信息：{}", error.getErrorCode(),
            sensitive ? "[redacted]" : error.getErrorMsg());
          if (sensitive) {
            return postWithComponentToken(uri, postData, accessTokenKey, false);
          }
          return this.post(uri, postData, accessTokenKey);
        }
      }
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error, e);
      }
      return null;
    }
  }

  @Override
  public String post(String uri, String postData, String accessTokenKey, String accessToken) throws WxErrorException {
    if (StringUtils.isBlank(accessToken)) {
      throw new IllegalArgumentException("请提供有效的 access_token");
    }
    boolean sensitive = WxOpenServiceAbstractImpl.isSensitiveRequest(uri);
    String tokenParam = SensitiveRequestUtils.encodeQueryValue(accessToken);
    String uriWithComponentAccessToken = uri + (uri.contains("?") ? "&" : "?") + accessTokenKey + "=" + tokenParam;
    try {
      return getWxOpenService().post(uriWithComponentAccessToken, postData);
    } catch (WxErrorException e) {
      if (sensitive) {
        throw SensitiveRequestUtils.sanitize(e);
      }
      WxError error = e.getError();
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error, e);
      }
      return error.getErrorMsg();
    } catch (RuntimeException e) {
      if (sensitive) {
        throw SensitiveRequestUtils.sanitize(e);
      }
      throw e;
    }
  }

  @Override
  public String get(String uri) throws WxErrorException {
    return get(uri, "component_access_token");
  }

  @Override
  public String get(String uri, String accessTokenKey) throws WxErrorException {
    return getWithComponentToken(uri, accessTokenKey, true);
  }

  private String getWithComponentToken(String uri, String accessTokenKey, boolean allowAutoRefresh)
    throws WxErrorException {
    boolean sensitive = WxOpenServiceAbstractImpl.isSensitiveRequest(uri);
    String componentAccessToken = getComponentAccessToken(false);
    String tokenParam = sensitive && componentAccessToken != null
      ? SensitiveRequestUtils.encodeQueryValue(componentAccessToken)
      : componentAccessToken;
    String uriWithComponentAccessToken = uri + (uri.contains("?") ? "&" : "?") + accessTokenKey + "=" + tokenParam;
    try {
      return getWxOpenService().get(uriWithComponentAccessToken, null);
    } catch (WxErrorException e) {
      WxError error = e.getError();
      if (WxConsts.ACCESS_TOKEN_ERROR_CODES.contains(error.getErrorCode())) {
        // 强制设置wxMpConfigStorage它的access token过期了，这样在下一次请求里就会刷新access token
        Lock lock = this.getWxOpenConfigStorage().getComponentAccessTokenLock();
        lock.lock();
        try {
          if (StringUtils.equals(componentAccessToken, this.getWxOpenConfigStorage().getComponentAccessToken())) {
            this.getWxOpenConfigStorage().expireComponentAccessToken();
          }
        } catch (Exception ex) {
          this.getWxOpenConfigStorage().expireComponentAccessToken();
        } finally {
          lock.unlock();
        }
        if (allowAutoRefresh && this.getWxOpenConfigStorage().autoRefreshToken()) {
          log.warn("即将重新获取新的access_token，错误代码：{}，错误信息：{}", error.getErrorCode(),
            sensitive ? "[redacted]" : error.getErrorMsg());
          if (sensitive) {
            return getWithComponentToken(uri, accessTokenKey, false);
          }
          return this.get(uri, accessTokenKey);
        }
      }
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error, e);
      }
      return null;
    }
  }

  @Override
  public String getPreAuthUrl(String redirectUri) throws WxErrorException {
    return getPreAuthUrl(redirectUri, null, null);
  }

  @Override
  public String getPreAuthUrl(String redirectUri, String authType, String bizAppid) throws WxErrorException {
    return createPreAuthUrl(redirectUri, authType, bizAppid, false);
  }

  @Override
  public String getMobilePreAuthUrl(String redirectUri) throws WxErrorException {
    return getMobilePreAuthUrl(redirectUri, null, null);
  }

  @Override
  public String getMobilePreAuthUrl(String redirectUri, String authType, String bizAppid) throws WxErrorException {
    return createPreAuthUrl(redirectUri, authType, bizAppid, true);
  }

  /**
   * 创建预授权链接
   */
  private String createPreAuthUrl(String redirectUri, String authType, String bizAppid, boolean isMobile) throws WxErrorException {
    if (StringUtils.isBlank(redirectUri)) {
      throw new IllegalArgumentException("请提供有效的 redirectUri");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    String responseContent;
    try {
      responseContent = post(API_CREATE_PREAUTHCODE_URL, jsonObject.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    jsonObject = WxGsonBuilder.create().fromJson(responseContent, JsonObject.class);

    String preAuthUrlStr = String.format((isMobile ? COMPONENT_MOBILE_LOGIN_PAGE_URL : COMPONENT_LOGIN_PAGE_URL),
      SensitiveRequestUtils.encodeQueryValue(getWxOpenConfigStorage().getComponentAppId()),
      SensitiveRequestUtils.encodeQueryValue(jsonObject.get("pre_auth_code").getAsString()),
      URIUtil.encodeURIComponent(redirectUri));
    if (StringUtils.isNotEmpty(authType)) {
      preAuthUrlStr = preAuthUrlStr.replace("&auth_type=xxx", "&auth_type=" + SensitiveRequestUtils.encodeQueryValue(authType));
    } else {
      preAuthUrlStr = preAuthUrlStr.replace("&auth_type=xxx", "");
    }
    if (StringUtils.isNotEmpty(bizAppid)) {
      preAuthUrlStr = preAuthUrlStr.replace("&biz_appid=xxx", "&biz_appid=" + SensitiveRequestUtils.encodeQueryValue(bizAppid));
    } else {
      preAuthUrlStr = preAuthUrlStr.replace("&biz_appid=xxx", "");
    }
    return preAuthUrlStr;
  }


  @Override
  public String route(final WxOpenXmlMessage wxMessage) throws WxErrorException {
    if (wxMessage == null) {
      throw new NullPointerException("message is empty");
    }
    if (StringUtils.equalsIgnoreCase(wxMessage.getInfoType(), "component_verify_ticket")) {
      getWxOpenConfigStorage().setComponentVerifyTicket(wxMessage.getComponentVerifyTicket());
      return "success";
    }
    //新增、更新授权
    if (StringUtils.equalsAnyIgnoreCase(wxMessage.getInfoType(), "authorized", "updateauthorized")) {
      WxOpenQueryAuthResult queryAuth = wxOpenService.getWxOpenComponentService().getQueryAuth(wxMessage.getAuthorizationCode());
      if (queryAuth == null || queryAuth.getAuthorizationInfo() == null || queryAuth.getAuthorizationInfo().getAuthorizerAppid() == null) {
        throw new NullPointerException("getQueryAuth");
      }
      return "success";
    }
    //快速创建小程序
    if (StringUtils.equalsIgnoreCase(wxMessage.getInfoType(), "notify_third_fasteregister") && wxMessage.getStatus() == 0) {
      try {
        WxOpenQueryAuthResult queryAuth = wxOpenService.getWxOpenComponentService().getQueryAuth(wxMessage.getAuthCode());
        if (queryAuth == null || queryAuth.getAuthorizationInfo() == null || queryAuth.getAuthorizationInfo().getAuthorizerAppid() == null) {
          throw new NullPointerException("getQueryAuth");
        }
        return "success";
      } catch (WxErrorException e) {
        throw SensitiveRequestUtils.sanitize(e);
      } catch (RuntimeException e) {
        throw SensitiveRequestUtils.sanitize(e);
      }
    }
    return "";
  }

  @Override
  public WxOpenQueryAuthResult getQueryAuth(String authorizationCode) throws WxErrorException {
    if (StringUtils.isBlank(authorizationCode)) {
      throw new IllegalArgumentException("请提供有效的 authorizationCode");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    jsonObject.addProperty("authorization_code", authorizationCode);
    String responseContent;
    try {
      responseContent = post(API_QUERY_AUTH_URL, jsonObject.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    WxOpenQueryAuthResult queryAuth = WxOpenGsonBuilder.create().fromJson(responseContent, WxOpenQueryAuthResult.class);
    if (queryAuth == null || queryAuth.getAuthorizationInfo() == null) {
      return queryAuth;
    }
    WxOpenAuthorizationInfo authorizationInfo = queryAuth.getAuthorizationInfo();
    if (authorizationInfo.getAuthorizerAccessToken() != null) {
      getWxOpenConfigStorage().updateAuthorizerAccessToken(authorizationInfo.getAuthorizerAppid(),
        authorizationInfo.getAuthorizerAccessToken(), authorizationInfo.getExpiresIn());
    }
    if (authorizationInfo.getAuthorizerRefreshToken() != null) {
      getWxOpenConfigStorage().updateAuthorizerRefreshToken(authorizationInfo.getAuthorizerAppid(), authorizationInfo.getAuthorizerRefreshToken());
    }
    return queryAuth;
  }

  @Override
  public WxOpenAuthorizerInfoResult getAuthorizerInfo(String authorizerAppid) throws WxErrorException {
    if (StringUtils.isBlank(authorizerAppid)) {
      throw new IllegalArgumentException("请提供有效的 authorizerAppid");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    jsonObject.addProperty("authorizer_appid", authorizerAppid);
    try {
      String responseContent = post(API_GET_AUTHORIZER_INFO_URL, jsonObject.toString());
      return WxOpenGsonBuilder.create().fromJson(responseContent, WxOpenAuthorizerInfoResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenAuthorizerListResult getAuthorizerList(int begin, int len) throws WxErrorException {
    begin = Math.max(begin, 0);
    len = len == 0 ? 10 : len;
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    jsonObject.addProperty("offset", begin);
    jsonObject.addProperty("count", len);
    String responseContent;
    try {
      responseContent = post(API_GET_AUTHORIZER_LIST, jsonObject.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    WxOpenAuthorizerListResult ret = WxOpenGsonBuilder.create().fromJson(responseContent, WxOpenAuthorizerListResult.class);
    if (ret != null && ret.getList() != null) {
      for (Map<String, String> data : ret.getList()) {
        String authorizerAppid = data.get("authorizer_appid");
        String refreshToken = data.get("refresh_token");
        if (authorizerAppid != null && refreshToken != null) {
          this.getWxOpenConfigStorage().updateAuthorizerRefreshToken(authorizerAppid, refreshToken);
        }
      }
    }
    return ret;
  }

  @Override
  public WxOpenAuthorizerOptionResult getAuthorizerOption(String authorizerAppid, String optionName) throws WxErrorException {
    if (StringUtils.isBlank(authorizerAppid) || StringUtils.isBlank(optionName)) {
      throw new IllegalArgumentException("请提供有效的 authorizerAppid 和 optionName");
    }
    String authorizerAccessToken = this.getAuthorizerAccessToken(authorizerAppid, false);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    jsonObject.addProperty("authorizer_appid", authorizerAppid);
    jsonObject.addProperty("option_name", optionName);
    String responseContent = post(GET_AUTHORIZER_OPTION_URL, jsonObject.toString(), "access_token", authorizerAccessToken);
    return WxOpenGsonBuilder.create().fromJson(responseContent, WxOpenAuthorizerOptionResult.class);
  }

  @Override
  public void setAuthorizerOption(String authorizerAppid, String optionName, String optionValue) throws WxErrorException {
    if (StringUtils.isBlank(authorizerAppid) || StringUtils.isBlank(optionName) || optionValue == null) {
      throw new IllegalArgumentException("请提供有效的 authorizerAppid、optionName 和 optionValue");
    }
    String authorizerAccessToken = this.getAuthorizerAccessToken(authorizerAppid, false);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    jsonObject.addProperty("authorizer_appid", authorizerAppid);
    jsonObject.addProperty("option_name", optionName);
    jsonObject.addProperty("option_value", optionValue);
    post(SET_AUTHORIZER_OPTION_URL, jsonObject.toString(), "access_token", authorizerAccessToken);
  }

  @Override
  public String getAuthorizerAccessToken(String appId, boolean forceRefresh) throws WxErrorException {
    if (StringUtils.isBlank(appId)) {
      throw new IllegalArgumentException("请提供有效的 appId");
    }
    WxOpenConfigStorage config = getWxOpenConfigStorage();
    if (!config.isAuthorizerAccessTokenExpired(appId) && !forceRefresh) {
      return config.getAuthorizerAccessToken(appId);
    }
    Lock lock = config.getWxMpConfigStorage(appId).getAccessTokenLock();
    boolean locked = false;
    try {
      do {
        locked = lock.tryLock(100, TimeUnit.MILLISECONDS);
        if (!forceRefresh && !config.isAuthorizerAccessTokenExpired(appId)) {
          return config.getAuthorizerAccessToken(appId);
        }
      } while (!locked);

      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
      jsonObject.addProperty("authorizer_appid", appId);
      jsonObject.addProperty("authorizer_refresh_token", getWxOpenConfigStorage().getAuthorizerRefreshToken(appId));
      String responseContent;
      try {
        responseContent = post(API_AUTHORIZER_TOKEN_URL, jsonObject.toString());
      } catch (WxErrorException e) {
        throw SensitiveRequestUtils.sanitize(e);
      } catch (RuntimeException e) {
        throw SensitiveRequestUtils.sanitize(e);
      }

      WxOpenAuthorizerAccessToken wxOpenAuthorizerAccessToken = WxOpenAuthorizerAccessToken.fromJson(responseContent);
      config.updateAuthorizerAccessToken(appId, wxOpenAuthorizerAccessToken);
      if (StringUtils.isNotBlank(wxOpenAuthorizerAccessToken.getAuthorizerRefreshToken())) {
        config.updateAuthorizerRefreshToken(appId, wxOpenAuthorizerAccessToken.getAuthorizerRefreshToken());
      }
      return config.getAuthorizerAccessToken(appId);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new WxRuntimeException(e);
    } finally {
      if (locked) {
        lock.unlock();
      }
    }
  }

  @Override
  public WxOAuth2AccessToken oauth2getAccessToken(String appId, String code) throws WxErrorException {
    if (StringUtils.isBlank(appId) || StringUtils.isBlank(code)) {
      throw new IllegalArgumentException("请提供有效的 appId 和 code");
    }
    String url = String.format(OAUTH2_ACCESS_TOKEN_URL,
      SensitiveRequestUtils.encodeQueryValue(appId),
      SensitiveRequestUtils.encodeQueryValue(code),
      SensitiveRequestUtils.encodeQueryValue(getWxOpenConfigStorage().getComponentAppId()));
    try {
      String responseContent = get(url);
      return WxOAuth2AccessToken.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean checkSignature(String appid, String timestamp, String nonce, String signature) {
    return false;
  }

  @Override
  public WxOAuth2AccessToken oauth2refreshAccessToken(String appId, String refreshToken) throws WxErrorException {
    if (StringUtils.isBlank(appId) || StringUtils.isBlank(refreshToken)) {
      throw new IllegalArgumentException("请提供有效的 appId 和 refreshToken");
    }
    String url = String.format(OAUTH2_REFRESH_TOKEN_URL,
      SensitiveRequestUtils.encodeQueryValue(appId),
      SensitiveRequestUtils.encodeQueryValue(refreshToken),
      SensitiveRequestUtils.encodeQueryValue(getWxOpenConfigStorage().getComponentAppId()));
    try {
      String responseContent = get(url);
      return WxOAuth2AccessToken.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String oauth2buildAuthorizationUrl(String appId, String redirectURI, String scope, String state) {
    return String.format(CONNECT_OAUTH2_AUTHORIZE_URL,
      SensitiveRequestUtils.encodeQueryValue(String.valueOf(appId)),
      URIUtil.encodeURIComponent(redirectURI),
      SensitiveRequestUtils.encodeQueryValue(String.valueOf(scope)),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(state)),
      SensitiveRequestUtils.encodeQueryValue(String.valueOf(getWxOpenConfigStorage().getComponentAppId())));
  }

  @Override
  public WxMaJscode2SessionResult miniappJscode2Session(String appId, String jsCode) throws WxErrorException {
    try {
      String url = String.format(MINIAPP_JSCODE_2_SESSION,
        SensitiveRequestUtils.encodeQueryValue(String.valueOf(appId)),
        SensitiveRequestUtils.encodeQueryValue(String.valueOf(jsCode)),
        SensitiveRequestUtils.encodeQueryValue(String.valueOf(getWxOpenConfigStorage().getComponentAppId())));
      String responseContent = get(url);
      return WxMaJscode2SessionResult.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public List<WxOpenMaCodeTemplate> getTemplateDraftList() throws WxErrorException {
    String responseContent = get(GET_TEMPLATE_DRAFT_LIST_URL, "access_token");
    JsonObject response = GsonParser.parse(StringUtils.defaultString(responseContent, "{}"));
    boolean hasDraftList = response.has("draft_list");
    if (hasDraftList) {
      return WxOpenGsonBuilder.create().fromJson(response.getAsJsonArray("draft_list"),
        new TypeToken<List<WxOpenMaCodeTemplate>>() {
        }.getType());
    } else {
      return null;
    }
  }

  @Override
  public List<WxOpenMaCodeTemplate> getTemplateList() throws WxErrorException {
    return getTemplateList(null);
  }

  @Override
  public List<WxOpenMaCodeTemplate> getTemplateList(Integer templateType) throws WxErrorException {
    String url = GET_TEMPLATE_LIST_URL + (templateType == null ? "" : "?template_type=" + templateType);
    String responseContent = get(url, "access_token");
    JsonObject response = GsonParser.parse(StringUtils.defaultString(responseContent, "{}"));
    boolean hasTemplateList = response.has("template_list");
    if (hasTemplateList) {
      return WxOpenGsonBuilder.create().fromJson(response.getAsJsonArray("template_list"),
        new TypeToken<List<WxOpenMaCodeTemplate>>() {
        }.getType());
    } else {
      return null;
    }
  }

  @Override
  public void addToTemplate(long draftId) throws WxErrorException {
    JsonObject param = new JsonObject();
    param.addProperty("draft_id", draftId);
    post(ADD_TO_TEMPLATE_URL, param.toString(), "access_token");
  }

  @Override
  public void addToTemplate(long draftId, int templateType) throws WxErrorException {
    JsonObject param = new JsonObject();
    param.addProperty("draft_id", draftId);
    param.addProperty("template_type", templateType);
    post(ADD_TO_TEMPLATE_URL, param.toString(), "access_token");
  }

  @Override
  public void deleteTemplate(long templateId) throws WxErrorException {
    JsonObject param = new JsonObject();
    param.addProperty("template_id", templateId);
    post(DELETE_TEMPLATE_URL, param.toString(), "access_token");
  }

  /**
   * 微信开放平台帐号管理统一请求入口
   *
   * @param appId      操作appId 小程序/公众号
   * @param appIdType  操作类型   小程序/公众号
   * @param requestUrl 请求地址
   * @param param      请求参数
   * @return 请求结果
   * @throws WxErrorException
   */
  private String openAccountServicePost(String appId, String appIdType, String requestUrl, JsonObject param) throws WxErrorException {
    if (StringUtils.isBlank(appId) || StringUtils.isBlank(appIdType)) {
      throw new IllegalArgumentException("请提供有效的 appId 和 appIdType");
    }
    String result = "";
    switch (appIdType) {
      case WxConsts.AppIdType.MP_TYPE:
        WxMpService wxMpService = this.getWxMpServiceByAppid(appId);
        result = wxMpService.post(requestUrl, param.toString());
        return result;
      case WxConsts.AppIdType.MINI_TYPE:
        WxOpenMaService maService = this.getWxMaServiceByAppid(appId);
        result = maService.post(requestUrl, param.toString());
        return result;
      default:
        throw new WxErrorException("appIdType类型异常");
    }
  }

  @Override
  public WxOpenCreateResult createOpenAccount(String appId, String appIdType) throws WxErrorException {
    JsonObject param = new JsonObject();
    param.addProperty("appid", appId);

    String json = openAccountServicePost(appId, appIdType, CREATE_OPEN_URL, param);

    return WxOpenCreateResult.fromJson(json);
  }


  @Override
  public Boolean bindOpenAccount(String appId, String appIdType, String openAppid) throws WxErrorException {
    if (StringUtils.isBlank(openAppid)) {
      throw new IllegalArgumentException("请提供有效的 openAppid");
    }
    JsonObject param = new JsonObject();
    param.addProperty("appid", appId);
    param.addProperty("open_appid", openAppid);

    String json = openAccountServicePost(appId, appIdType, BIND_OPEN_URL, param);
    return WxOpenResult.fromJson(json).isSuccess();
  }


  @Override
  public Boolean unbindOpenAccount(String appId, String appIdType, String openAppid) throws WxErrorException {
    if (StringUtils.isBlank(openAppid)) {
      throw new IllegalArgumentException("请提供有效的 openAppid");
    }
    JsonObject param = new JsonObject();
    param.addProperty("appid", appId);
    param.addProperty("open_appid", openAppid);

    String json = openAccountServicePost(appId, appIdType, UNBIND_OPEN_URL, param);
    return WxOpenResult.fromJson(json).isSuccess();
  }


  @Override
  public WxOpenGetResult getOpenAccount(String appId, String appIdType) throws WxErrorException {
    JsonObject param = new JsonObject();
    param.addProperty("appid", appId);

    String json = openAccountServicePost(appId, appIdType, GET_OPEN_URL, param);
    return WxOpenGetResult.fromJson(json);
  }

  @Override
  public WxOpenHaveResult haveOpen() throws WxErrorException {
    String json = get(HAVE_OPEN_URL, "access_token");
    return WxOpenHaveResult.fromJson(json);
  }


  @Override
  public WxOpenResult fastRegisterWeapp(String name, String code, String codeType, String legalPersonaWechat, String legalPersonaName, String componentPhone) throws WxErrorException {
    if (StringUtils.isBlank(name) || StringUtils.isBlank(code) || StringUtils.isBlank(codeType)
      || StringUtils.isBlank(legalPersonaWechat) || StringUtils.isBlank(legalPersonaName)) {
      throw new IllegalArgumentException("请提供完整的企业及法人认证信息");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("name", name);
    jsonObject.addProperty("code", code);
    jsonObject.addProperty("code_type", codeType);
    jsonObject.addProperty("legal_persona_wechat", legalPersonaWechat);
    jsonObject.addProperty("legal_persona_name", legalPersonaName);
    if (StringUtils.isNotBlank(componentPhone)) {
      jsonObject.addProperty("component_phone", componentPhone);
    }
    try {
      String response = post(FAST_REGISTER_WEAPP_URL, jsonObject.toString(), "component_access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenResult fastRegisterWeapp(String name, String code, Integer codeType, String legalPersonaWechat,
                                        String legalPersonaName, String componentPhone) throws WxErrorException {
    if (StringUtils.isBlank(name) || StringUtils.isBlank(code) || codeType == null
      || StringUtils.isBlank(legalPersonaWechat) || StringUtils.isBlank(legalPersonaName)) {
      throw new IllegalArgumentException("请提供完整的企业及法人认证信息");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("name", name);
    jsonObject.addProperty("code", code);
    jsonObject.addProperty("code_type", codeType);
    jsonObject.addProperty("legal_persona_wechat", legalPersonaWechat);
    jsonObject.addProperty("legal_persona_name", legalPersonaName);
    if (StringUtils.isNotBlank(componentPhone)) {
      jsonObject.addProperty("component_phone", componentPhone);
    }
    try {
      String response = post(FAST_REGISTER_WEAPP_URL, jsonObject.toString(), "component_access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterEnterpriseWeapp(String name, String code, String componentPhone) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("name", name);
    jsonObject.addProperty("code", code);
    jsonObject.addProperty("component_phone", componentPhone);
    jsonObject.addProperty("new_version", true);
    String response = post(FAST_REGISTER_ENTERPRISE_WEAPP_URL, jsonObject.toString(), "access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenRegisterPersonalWeappResult.class);
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterEnterpriseWeappQuery(String taskid) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("taskid", taskid);
    jsonObject.addProperty("new_version", true);
    String response = post(FAST_REGISTER_ENTERPRISE_WEAPP_QUERY_URL, jsonObject.toString(), "access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenRegisterPersonalWeappResult.class);
  }

  @Override
  public WxOpenResult fastRegisterWeappSearch(String name, String legalPersonaWechat, String legalPersonaName) throws WxErrorException {
    if (StringUtils.isBlank(name) || StringUtils.isBlank(legalPersonaWechat) || StringUtils.isBlank(legalPersonaName)) {
      throw new IllegalArgumentException("请提供有效的企业名称及法人信息");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("name", name);
    jsonObject.addProperty("legal_persona_wechat", legalPersonaWechat);
    jsonObject.addProperty("legal_persona_name", legalPersonaName);
    try {
      String response = post(FAST_REGISTER_WEAPP_SEARCH_URL, jsonObject.toString(), "component_access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterPersonalWeapp(String idname, String wxuser, String componentPhone) throws WxErrorException {
    return fastRegisterPersonalWeapp(idname, wxuser, componentPhone, null);
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterPersonalWeapp(String idname, String wxuser, String componentPhone,
                                                                     Boolean newVersion) throws WxErrorException {
    boolean isNewVersion = Boolean.TRUE.equals(newVersion);
    if (StringUtils.isBlank(wxuser) || (!isNewVersion && StringUtils.isBlank(idname))) {
      throw new IllegalArgumentException("请提供有效的微信号与个人姓名");
    }
    JsonObject jsonObject = new JsonObject();
    if (StringUtils.isNotBlank(idname)) {
      jsonObject.addProperty("idname", idname);
    }
    jsonObject.addProperty("wxuser", wxuser);
    if (StringUtils.isNotBlank(componentPhone)) {
      jsonObject.addProperty("component_phone", componentPhone);
    }
    if (newVersion != null) {
      jsonObject.addProperty("new_version", newVersion);
    }
    try {
      String response = post(FAST_REGISTER_PERSONAL_WEAPP_URL, jsonObject.toString(), "component_access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenRegisterPersonalWeappResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterPersonalWeappSearch(String taskid) throws WxErrorException {
    return fastRegisterPersonalWeappSearch(taskid, null);
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterPersonalWeappSearch(String taskid, Boolean newVersion) throws WxErrorException {
    if (StringUtils.isBlank(taskid)) {
      throw new IllegalArgumentException("请提供有效的 taskid");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("taskid", taskid);
    if (newVersion != null) {
      jsonObject.addProperty("new_version", newVersion);
    }
    try {
      String response = post(FAST_REGISTER_PERSONAL_WEAPP_SEARCH_URL, jsonObject.toString(), "component_access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenRegisterPersonalWeappResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterTransactionWeapp(String openid, String componentPhone)
    throws WxErrorException {
    JsonObject payload = new JsonObject();
    payload.addProperty("openid", openid);
    payload.addProperty("component_phone", componentPhone);
    return registerTransactionWeapp("create", payload);
  }

  @Override
  public WxOpenRegisterPersonalWeappResult fastRegisterTransactionWeappQuery(String taskid) throws WxErrorException {
    JsonObject payload = new JsonObject();
    payload.addProperty("taskid", taskid);
    return registerTransactionWeapp("query", payload);
  }

  private WxOpenRegisterPersonalWeappResult registerTransactionWeapp(String action, JsonObject payload)
    throws WxErrorException {
    payload.addProperty("new_version", true);
    try {
      String response = post(FAST_REGISTER_TRANSACTION_WEAPP_URL + "?action=" + action, payload.toString(),
        "access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenRegisterPersonalWeappResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenRegisterBetaWeappResult fastRegisterBetaWeapp(String name, String openid) throws WxErrorException {
    if (StringUtils.isBlank(name) || StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("请提供有效的小程序名称和用户 openid");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("name", name);
    jsonObject.addProperty("openid", openid);
    try {
      String response = wxOpenService.getWxOpenComponentService()
        .post(FAST_REGISTER_BETA_WEAPP_URL, jsonObject.toString(), "access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenRegisterBetaWeappResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenResult registerShop(String wxName, String idCardName, String idCardNumber, String channelId, Integer apiOpenstoreType, String authPageUrl) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("wx_name", wxName);
    jsonObject.addProperty("id_card_name", idCardName);
    jsonObject.addProperty("id_card_number", idCardNumber);
    if (channelId != null && !channelId.isEmpty()) {
      jsonObject.addProperty("channel_id", channelId);
    }
    jsonObject.addProperty("api_openstore_type", apiOpenstoreType);
    if (authPageUrl != null && !authPageUrl.isEmpty()) {
      jsonObject.addProperty("auth_page_url", authPageUrl);
    }

    String response = post(REGISTER_SHOP_URL, jsonObject.toString(), "component_access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public String checkAuditStatus(String wxName) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("wx_name", wxName);
    String url = CHECK_SHOP_AUDITSTATUS_URL + "?access_token=" + getComponentAccessToken(false);
    String response = post(url, jsonObject.toString());
    log.info("CHECK_SHOP_AUDITSTATUS_URL: {}", response);
    return response;
  }

  @Override
  public String checkAuditStatus(String appId, String wxName) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("wx_name", wxName);
    String url = CHECK_SHOP_AUDITSTATUS_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    String response = post(url, jsonObject.toString());
    log.info("CHECK_SHOP_AUDITSTATUS_URL: {}", response);
    return response;
  }

  @Override
  public WxOpenResult submitMerchantInfo(String appId, String subjectType, MinishopBusiLicense busiLicense, MinishopOrganizationCodeInfo organizationCodeInfo, MinishopIdcardInfo idcardInfo, MinishopSuperAdministratorInfo superAdministratorInfo, String merchantShoprtName) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("app_id", appId);
    jsonObject.addProperty("subject_type", subjectType);
    jsonObject.add("busi_license", busiLicense.toJsonObject());
    if (organizationCodeInfo != null) {
      jsonObject.add("organization_code_info", organizationCodeInfo.toJsonObject());
    }
    if (idcardInfo != null) {
      jsonObject.add("id_card_info", idcardInfo.toJsonObject());
    }
    if (superAdministratorInfo != null) {
      jsonObject.add("super_administrator_info", superAdministratorInfo.toJsonObject());
    }

    if (merchantShoprtName != null) {
      jsonObject.addProperty("merchant_shortname", merchantShoprtName);
    }
    String url = SUBMIT_MERCHANTINFO_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    String response = getWxOpenService().post(url, jsonObject.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult submitBasicInfo(String appId, MinishopNameInfo nameInfo, MinishopReturnInfo returnInfo) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("appid", appId);
    jsonObject.add("name_info", nameInfo.toJsonObject());
    jsonObject.add("return_info", returnInfo.toJsonObject());
    String url = SUBMIT_BASICINFO_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    String response = getWxOpenService().post(url, jsonObject.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxMinishopImageUploadResult uploadMinishopImagePicFile(String appId, Integer height, Integer width, File file) throws WxErrorException {
    String url = WxOpenMinishopService.UPLOAD_IMG_MINISHOP_FILE_URL + "?access_token=" + getAuthorizerAccessToken(appId, false) + "&height=" + height + "&width=" + width;
    log.info("upload url: {}", url);
//    String response = (url, file);
    WxMinishopImageUploadResult result = getWxOpenService().uploadMinishopMediaFile(url, file);

    return result;
  }

  @Override
  public MinishopCategories getMinishopCategories(String appId, Integer fCatId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("f_cat_id", fCatId);
    String url = MINISHOP_CATEGORY_GET_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    String response = getWxOpenService().post(url, jsonObject.toString());
    log.info("response: {}", response);
    JsonObject respJson = GsonParser.parse(response);
    MinishopCategories categories = new MinishopCategories();
    categories.setErrcode(respJson.get(WxConsts.ERR_CODE).getAsInt());
    if (categories.getErrcode() == 0) {
      JsonArray catListJson = respJson.getAsJsonArray("cat_list");
      if (catListJson != null) {
        List<MinishopCategory> categoryList = new ArrayList<>();
        for (int i = 0; i < catListJson.size(); i++) {
          JsonObject catJson = catListJson.get(i).getAsJsonObject();
          MinishopCategory cate = new MinishopCategory();
          cate.setCatId(catJson.get("cat_id").getAsInt());
          cate.setFCatId(catJson.get("f_cat_id").getAsInt());
          cate.setName(catJson.get("name").getAsString());
          categoryList.add(cate);
        }

        categories.setCatList(categoryList);
      }
    } else {
      categories.setErrmsg(respJson.get("errmsg").getAsString());
    }
    return categories;
  }

  @Override
  public MinishopBrandList getMinishopBrands(String appId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    String url = MINISHOP_BRAND_GET_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);

    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respJson = GsonParser.parse(response);
    MinishopBrandList brandList = new MinishopBrandList();
    brandList.setErrcode(respJson.get(WxConsts.ERR_CODE).getAsInt());
    if (brandList.getErrcode() == 0) {
      JsonArray brandArrayJson = respJson.get("brands").getAsJsonArray();
      if (!brandArrayJson.isEmpty()) {
        List<MinishopBrand> brands = new ArrayList<>();
        for (int i = 0; i < brandArrayJson.size(); i++) {
          JsonObject brandJson = brandArrayJson.get(i).getAsJsonObject();
          MinishopBrand brand = new MinishopBrand();
          brand.setFirstCatId(brandJson.get("first_cat_id").getAsInt());
          brand.setSecondCatId(brandJson.get("second_cat_id").getAsInt());
          brand.setThirdCatId(brandJson.get("third_cat_id").getAsInt());
          MinishopBrand.MinishopBrandInfo brandInfo = new MinishopBrand.MinishopBrandInfo();
          JsonObject brandInfoJson = brandJson.get("brand_info").getAsJsonObject();
          brandInfo.setBrandId(brandInfoJson.get("brand_id").getAsInt());
          brandInfo.setBrandName(brandInfoJson.get("brand_name").getAsString());
          brand.setBrandInfo(brandInfo);

          brands.add(brand);

        }

        brandList.setBrands(brands);
      }
    } else {
      brandList.setErrmsg(respJson.get("errmsg").getAsString());
    }
    return brandList;
  }

  @Override
  public MinishopDeliveryTemplateResult getMinishopDeliveryTemplate(String appId) throws WxErrorException {
    String url = MINISHOP_DELIVERY_TEMPLATE_GET_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    JsonObject jsonObject = new JsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respJson = GsonParser.parse(response);
    MinishopDeliveryTemplateResult templateResult = new MinishopDeliveryTemplateResult();
    templateResult.setErrCode(respJson.get(WxConsts.ERR_CODE).getAsInt());
    if (templateResult.getErrCode() == 0) {
      JsonArray templateArrayJson = respJson.get("template_list").getAsJsonArray();
      if (!templateArrayJson.isEmpty()) {
        List<MinishopDeliveryTemplate> templateList = new ArrayList<>();
        for (int i = 0; i < templateArrayJson.size(); i++) {
          JsonObject templateJson = templateArrayJson.get(i).getAsJsonObject();
          MinishopDeliveryTemplate template = new MinishopDeliveryTemplate();
          template.setTemplateId(templateJson.get("template_id").getAsInt());
          template.setName(templateJson.get("name").getAsString());
          template.setValuationType(templateJson.get("valuation_type").getAsInt() == 1 ? MinishopDeliveryTemplate.ValuationType.WEIGHT : MinishopDeliveryTemplate.ValuationType.PACKAGE);


          templateList.add(template);

        }

        templateResult.setTemplateList(templateList);
      }
    } else {
      templateResult.setErrMsg(respJson.get("errmsg").getAsString());
    }
    return templateResult;
  }

  @Override
  public MinishopShopCatList getMinishopCatList(String appId) throws WxErrorException {
    String url = MINISHOP_SHOPCATEGORY_GET_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    JsonObject jsonObject = new JsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respJson = GsonParser.parse(response);
    MinishopShopCatList shopCatList = new MinishopShopCatList();
    shopCatList.setErrcode(respJson.get(WxConsts.ERR_CODE).getAsInt());
    if (shopCatList.getErrcode() == 0) {
      JsonArray shopcatArrayJson = respJson.get("shopcat_list").getAsJsonArray();
      if (!shopcatArrayJson.isEmpty()) {
        List<MinishopShopCat> shopCats = new ArrayList<>();
        for (int i = 0; i < shopcatArrayJson.size(); i++) {
          JsonObject shopCatJson = shopcatArrayJson.get(i).getAsJsonObject();
          MinishopShopCat shopCat = new MinishopShopCat();
          shopCat.setShopCatId(shopCatJson.get("shopcat_id").getAsInt());
          shopCat.setShopCatName(shopCatJson.get("shopcat_name").getAsString());
          shopCat.setFShopCatId(shopCatJson.get("f_shopcat_id").getAsInt());
          shopCat.setCatLevel(shopCatJson.get("cat_level").getAsInt());

          shopCats.add(shopCat);

        }

        shopCatList.setShopCatList(shopCats);
      }
    } else {
      shopCatList.setErrmsg(respJson.get("errmsg").getAsString());
    }
    return shopCatList;
  }

  @Override
  public WxMinishopAddGoodsSpuResult<List<WxMinishopDeliveryCompany>> getMinishopDeliveryCompany(String appId) throws WxErrorException {
    String url = MINISHOP_GET_DELIVERY_COMPANY_URL + "?access_token=" + getAuthorizerAccessToken(appId, false);
    JsonObject jsonObject = new JsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());

    JsonObject respObj = GsonParser.parse(response);
    WxMinishopAddGoodsSpuResult<List<WxMinishopDeliveryCompany>> result = new WxMinishopAddGoodsSpuResult<>();
    result.setErrcode(respObj.get(WxConsts.ERR_CODE).getAsInt());
    if (result.getErrcode() == 0) {
      JsonArray companyArray = respObj.get("company_list").getAsJsonArray();
      List<WxMinishopDeliveryCompany> companies = new ArrayList<>();
      for (int i = 0; i < companyArray.size(); i++) {
        JsonObject company = companyArray.get(i).getAsJsonObject();
        WxMinishopDeliveryCompany resultData = new WxMinishopDeliveryCompany();
        resultData.setDeliveryId(company.get("delivery_id").getAsString());
        resultData.setDeliveryName(company.get("delivery_name").getAsString());
        companies.add(resultData);
      }
      result.setData(companies);
    } else {
      result.setErrmsg(respObj.get("errmsg").getAsString());
    }
    return result;
  }

  @Override
  public Integer minishopCreateCoupon(String appId, WxMinishopCoupon couponInfo) throws WxErrorException {
    String url = MINISHOP_CREATE_COUPON_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = couponInfo.toJsonObject();
    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respJson = GsonParser.parse(response);
    int couponId = -1;
    if (respJson.get(WxConsts.ERR_CODE).getAsInt() == 0) {
      JsonObject dataJson = respJson.get("data").getAsJsonObject();
      couponId = dataJson.get("coupon_id").getAsInt();
    }
    return couponId;
  }

  @Override
  public WxMinishopCouponStock minishopGetCouponList(String appId, String startCreateTime, String endCreateTime, Integer status, Integer page, Integer pageSize) throws WxErrorException {
    String url = MINISHOP_GET_COUPON_LIST + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();
    return null;
  }

  @Override
  public WxOpenResult minishopPushCouponToUser(String appId, String openId, Integer couponId) throws WxErrorException {
    String url = MINISHOP_PUSH_COUPON + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("openid", openId);
    jsonObject.addProperty("coupon_id", couponId);

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public Integer minishopUpdateCoupon(String appId, WxMinishopCoupon couponInfo) throws WxErrorException {
    String url = MINISHOP_UPDATE_COUPON_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = couponInfo.toJsonObject();
    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respJson = GsonParser.parse(response);
    int couponId = -1;
    if (respJson.get(WxConsts.ERR_CODE).getAsInt() == 0) {
      JsonObject dataJson = respJson.get("data").getAsJsonObject();
      couponId = dataJson.get("coupon_id").getAsInt();
    }
    return couponId;
  }

  @Override
  public WxOpenResult minishopUpdateCouponStatus(String appId, Integer couponId, Integer status) throws WxErrorException {
    String url = MINISHOP_UPDATE_COUPON_STATUS_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("coupon_id", couponId);
    jsonObject.addProperty("status", status);

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxMinishopAddGoodsSpuResult<WxMinishopAddGoodsSpuData> minishopGoodsAddSpu(String appId, WxMinishopSpu spu) throws WxErrorException {
    String url = MINISHOP_ADD_SPU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = spu.toJsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());

    JsonObject respObj = GsonParser.parse(response);
    WxMinishopAddGoodsSpuResult<WxMinishopAddGoodsSpuData> result = new WxMinishopAddGoodsSpuResult<>();
    result.setErrcode(respObj.get(WxConsts.ERR_CODE).getAsInt());

    if (result.getErrcode() == 0) {
      JsonObject dataObj = respObj.get("data").getAsJsonObject();
      WxMinishopAddGoodsSpuData resultData = new WxMinishopAddGoodsSpuData();
      resultData.setProductId(dataObj.get("product_id").getAsLong());
      resultData.setOutProductId(dataObj.get("out_product_id").getAsString());
      resultData.setCreateTime(dataObj.get("create_time").getAsString());
      result.setData(resultData);
    } else {
      result.setErrmsg(respObj.get("errmsg").getAsString());

    }
    return result;
  }

  @Override
  public WxOpenResult minishopGoodsDelSpu(String appId, Long productId, Long outProductId) throws WxErrorException {
    String url = MINISHOP_DEL_SPU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("product_id", productId);
    jsonObject.addProperty("out_product_id", outProductId.toString());

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxMinishopAddGoodsSpuResult<WxMinishopAddGoodsSpuData> minishopGoodsUpdateSpu(String appId, WxMinishopSpu spu) throws WxErrorException {
    String url = MINISHOP_UPDATE_SPU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = spu.toJsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());

    JsonObject respObj = GsonParser.parse(response);
    WxMinishopAddGoodsSpuResult<WxMinishopAddGoodsSpuData> result = new WxMinishopAddGoodsSpuResult<>();
    result.setErrcode(respObj.get(WxConsts.ERR_CODE).getAsInt());
    if (result.getErrcode() == 0) {
      JsonObject dataObj = respObj.get("data").getAsJsonObject();
      WxMinishopAddGoodsSpuData resultData = new WxMinishopAddGoodsSpuData();
      resultData.setProductId(dataObj.get("product_id").getAsLong());
      resultData.setOutProductId(dataObj.get("out_product_id").getAsString());
      resultData.setCreateTime(dataObj.get("update_time").getAsString());
      result.setData(resultData);
    } else {
      result.setErrmsg(respObj.get("errmsg").getAsString());
    }

    return result;
  }

  @Override
  public WxOpenResult minishopGoodsListingSpu(String appId, Long productId, Long outProductId) throws WxErrorException {
    String url = MINISHOP_LISTING_SPU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("product_id", productId);
    jsonObject.addProperty("out_product_id", outProductId.toString());

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult minishopGoodsDelistingSpu(String appId, Long productId, Long outProductId) throws WxErrorException {
    String url = MINISHOP_DELISTING_SPU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("product_id", productId);
    jsonObject.addProperty("out_product_id", outProductId.toString());

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxMinishopAddGoodsSpuResult<WxMinishopAddGoodsSkuData> minishiopGoodsAddSku(String appId, WxMinishopSku sku) throws WxErrorException {
    String url = MINISHOP_ADD_SKU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = sku.toJsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());

    JsonObject respObj = GsonParser.parse(response);
    WxMinishopAddGoodsSpuResult<WxMinishopAddGoodsSkuData> result = new WxMinishopAddGoodsSpuResult<>();
    result.setErrcode(respObj.get(WxConsts.ERR_CODE).getAsInt());
    if (result.getErrcode() == 0) {
      JsonObject dataObj = respObj.get("data").getAsJsonObject();
      WxMinishopAddGoodsSkuData resultData = new WxMinishopAddGoodsSkuData();
      resultData.setSkuId(dataObj.get("sku_id").getAsLong());
      resultData.setCreateTime(dataObj.get("create_time").getAsString());
      result.setData(resultData);
    } else {
      result.setErrmsg(respObj.get("errmsg").getAsString());
    }

    return result;
  }

  @Override
  public WxOpenResult minishopGoodsBatchAddSku(String appId, List<WxMinishopSku> skuList) throws WxErrorException {
    String url = MINISHOP_BATCH_ADD_SKU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();

    for (WxMinishopSku sku : skuList) {
      jsonArray.add(sku.toJsonObject());
    }

    jsonObject.add("skus", jsonArray);

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult minishopGoodsDelSku(String appId, Long productId, Long outProductId, String outSkuId, Long skuId) throws WxErrorException {
    String url = MINISHOP_DEL_SKU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("product_id", productId);
    jsonObject.addProperty("out_product_id", outProductId);
    jsonObject.addProperty("sku_id", skuId);
    jsonObject.addProperty("out_sku_id", outSkuId);

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult minishopGoodsUpdateSku(String appId, WxMinishopSku sku) throws WxErrorException {
    String url = MINISHOP_UPDATE_SKU_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = sku.toJsonObject();

    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult minishopGoodsUpdateSkuPrice(String appId, Long productId, Long outProductId, String outSkuId, Long skuId, Long salePrice, Long marketPrice) throws WxErrorException {
    String url = MINISHOP_UPDATE_SKU_PRICE_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("product_id", productId);
    jsonObject.addProperty("out_product_id", outProductId);
    jsonObject.addProperty("sku_id", skuId);
    jsonObject.addProperty("out_sku_id", outSkuId);
    jsonObject.addProperty("sale_price", outSkuId);
    jsonObject.addProperty("market_price", outSkuId);


    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult minishopGoodsUpdateSkuStock(String appId, Long productId, Long outProductId, String outSkuId, Long skuId, Integer type, Integer stockNum) throws WxErrorException {
    String url = MINISHOP_UPDATE_SKU_STOCK_URL + "?access_token=" + getAuthorizerAccessToken(appId, true);
    JsonObject jsonObject = new JsonObject();

    jsonObject.addProperty("product_id", productId);
    jsonObject.addProperty("out_product_id", outProductId);
    jsonObject.addProperty("sku_id", skuId);
    jsonObject.addProperty("out_sku_id", outSkuId);
    jsonObject.addProperty("type", type);
    jsonObject.addProperty("stock_num", stockNum);


    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public String minishopCommonPost(String appId, String url, String requestParam) throws WxErrorException {

    return null;
  }

  @Override
  public Integer addLimitDiscountGoods(String appId, LimitDiscountGoods limitDiscountGoods) throws WxErrorException {
    String url = API_MINISHOP_ADD_LIMIT_DISCOUNT_URL + "access_token=" + getAuthorizerAccessToken(appId, false);
    JsonObject jsonObject = limitDiscountGoods.toJsonObject();
    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respObj = GsonParser.parse(response);
    int taskId = 0;
    if (respObj.get(WxConsts.ERR_CODE).getAsInt() == 0) {
      taskId = respObj.get("task_id").getAsInt();
    }
    return taskId;
  }

  @Override
  public List<LimitDiscountGoods> getLimitDiscountList(String appId, Integer status) throws WxErrorException {
    String url = API_MINISHOP_GET_LIMIT_DISCOUNT_URL + "access_token=" + getAuthorizerAccessToken(appId, false);
    JsonObject jsonObject = new JsonObject();
    if (status != null) {
      jsonObject.addProperty("status", status);
    }
    String response = getWxOpenService().post(url, jsonObject.toString());
    JsonObject respObj = GsonParser.parse(response);
    List<LimitDiscountGoods> limitDiscountGoodsList = new ArrayList<>();
    if (respObj.get(WxConsts.ERR_CODE).getAsInt() == 0) {
      //成功获取到秒杀活动列表

      JsonArray jsonArray = respObj.get("limited_discount_list").getAsJsonArray();
      if (jsonArray != null && !jsonArray.isEmpty()) {
        for (int i = 0; i < jsonArray.size(); i++) {
          JsonObject goodsObj = jsonArray.get(i).getAsJsonObject();
          LimitDiscountGoods discountGoods = new LimitDiscountGoods();
          discountGoods.setTaskId(goodsObj.get("task_id").getAsLong());
          discountGoods.setStatus(goodsObj.get("status").getAsInt());
          discountGoods.setStartTime(new Date(goodsObj.get("start_time").getAsLong() * 1000));
          discountGoods.setEndTime(new Date(goodsObj.get("end_time").getAsLong() * 1000));

          List<LimitDiscountSku> skuList = new ArrayList<>();
          JsonArray skuArray = goodsObj.get("limited_discount_sku_list").getAsJsonArray();
          if (skuArray != null && !skuArray.isEmpty()) {
            for (int j = 0; j < skuArray.size(); j++) {
              JsonObject skuObj = skuArray.get(i).getAsJsonObject();
              LimitDiscountSku sku = new LimitDiscountSku();
              sku.setSkuId(skuObj.get("sku_id").getAsLong());
              sku.setSalePrice(BigDecimal.valueOf(skuObj.get("sale_price").getAsDouble() / 100));
              sku.setSaleStock(skuObj.get("sale_stock").getAsInt());
              skuList.add(sku);
            }

            discountGoods.setLimitDiscountSkuList(skuList);
          }

          limitDiscountGoodsList.add(discountGoods);
        }
      }
    }
    return limitDiscountGoodsList;
  }

  @Override
  public WxOpenResult updateLimitDiscountStatus(String appId, Long taskId, Integer status) throws WxErrorException {
    String url = API_MINISHOP_UPDATE_LIMIT_DICOUNT_STATUS_URL + "access_token=" + getAuthorizerAccessToken(appId, false);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("task_id", taskId);
    jsonObject.addProperty("status", status);
    String response = getWxOpenService().post(url, jsonObject.toString());

    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public GetShareCloudBaseEnvResponse getShareCloudBaseEnv(List<String> appids) throws WxErrorException {
    return getShareCloudBaseEnv(appids, null);
  }

  @Override
  public GetShareCloudBaseEnvResponse getShareCloudBaseEnv(List<String> appids, Integer sourceType) throws WxErrorException {
    if (appids == null || appids.isEmpty()) {
      throw new IllegalArgumentException("请提供要查询的 appids 列表");
    }
    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();
    for (String appId : appids) {
      jsonArray.add(appId);
    }
    jsonObject.add("appids", jsonArray);
    if (sourceType != null) {
      jsonObject.addProperty("source_type", sourceType);
    }
    String response = post(BATCH_GET_ENVID_URL, jsonObject.toString());
    return WxOpenGsonBuilder.create().fromJson(response, GetShareCloudBaseEnvResponse.class);
  }

  @Override
  public GetTcbEnvListResponse getTcbEnvList() throws WxErrorException {
    String response = post(DESCRIBE_ENVS_URL, new JsonObject().toString());
    return WxOpenGsonBuilder.create().fromJson(response, GetTcbEnvListResponse.class);
  }

  @Override
  public WxOpenResult changeTcbEnv(String env) throws WxErrorException {
    if (StringUtils.isBlank(env)) {
      throw new IllegalArgumentException("请提供有效的云环境 env");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("env", env);
    String response = post(MODIFY_ENV_URL, jsonObject.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public ShareCloudBaseEnvResponse shareCloudBaseEnv(ShareCloudBaseEnvRequest request) throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("请提供有效的环境共享请求参数");
    }
    try {
      String response = post(BATCH_SHARE_ENV, DEFAULT_GSON.toJson(request));
      return WxOpenGsonBuilder.create().fromJson(response, ShareCloudBaseEnvResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenResult clearQuotaV2(String appid) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    if (StringUtils.isNotBlank(appid)) {
      jsonObject.addProperty("appid", appid);
    }
    jsonObject.addProperty("component_appid", getWxOpenConfigStorage().getComponentAppId());
    jsonObject.addProperty("appsecret", getWxOpenConfigStorage().getComponentAppSecret());
    try {
      String response = getWxOpenService().post(COMPONENT_CLEAR_QUOTA_URL, jsonObject.toString());
      return WxOpenResult.fromJson(response);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  /**
   * 申请设置订单页path信息
   * 注意：一次提交不超过100个appid
   *
   * @param info 订单页path信息
   * @return .
   * @throws WxErrorException .
   */
  @Override
  public WxOpenResult applySetOrderPathInfo(WxOpenMaApplyOrderPathInfo info) throws WxErrorException {
    if (info == null || info.getBatchReq() == null) {
      throw new IllegalArgumentException("请提供有效的订单页 path 申请信息");
    }
    List<String> appIds = info.getBatchReq().getAppIdList();
    if (appIds != null && appIds.size() > 100) {
      throw new IllegalArgumentException("一次提交的 appid 数量不能超过 100 个");
    }
    try {
      String response = post(OPEN_APPLY_SET_ORDER_PATH_INFO, DEFAULT_GSON.toJson(info));
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  @Deprecated
  public WxOpenMaDomainResult modifyWxaServerDomain(String action, List<String> requestDomains, List<String> wsRequestDomains,
                                                    List<String> uploadDomains, List<String> downloadDomains,
                                                    List<String> udpDomains, List<String> tcpDomains) throws WxErrorException {
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty("action", action);
    if (!"get".equals(action)) {
      requestJson.add("requestdomain", toJsonArray(requestDomains));
      requestJson.add("wsrequestdomain", toJsonArray(wsRequestDomains));
      requestJson.add("uploaddomain", toJsonArray(uploadDomains));
      requestJson.add("downloaddomain", toJsonArray(downloadDomains));
      requestJson.add("udpdomain", toJsonArray(udpDomains));
      requestJson.add("tcpdomain", toJsonArray(tcpDomains));
    }

    String response = post(API_MODIFY_WXA_SERVER_DOMAIN, requestJson.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaDomainResult.class);
  }

  @Override
  public WxOpenThirdpartyServerDomainResult modifyWxaServerDomain(String action, String wxaServerDomain,
                                                                  Boolean isModifyPublishedTogether) throws WxErrorException {
    if (StringUtils.isBlank(action)) {
      throw new IllegalArgumentException("请提供有效的 action");
    }
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty("action", action);
    if (!"get".equals(action) && StringUtils.isNotBlank(wxaServerDomain)) {
      requestJson.addProperty("wxa_server_domain", wxaServerDomain);
    }
    if (isModifyPublishedTogether != null) {
      requestJson.addProperty("is_modify_published_together", isModifyPublishedTogether);
    }
    String response = post(API_MODIFY_WXA_SERVER_DOMAIN, requestJson.toString());
    return WxOpenThirdpartyServerDomainResult.fromJson(response);
  }

  @Override
  public WxOpenMaDomainConfirmFileResult getDomainConfirmFile() throws WxErrorException {
    String responseContent = post(API_GET_DOMAIN_CONFIRM_FILE, "{}");
    return WxOpenMaDomainConfirmFileResult.fromJson(responseContent);
  }

  @Override
  public String modifyWxaJumpDomain(String action, List<String> domainList) throws WxErrorException {
    if (StringUtils.isBlank(action)) {
      throw new IllegalArgumentException("请提供有效的 action");
    }
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty("action", action);
    if (!"get".equals(action) && domainList != null) {
      requestJson.addProperty("wxa_jump_h5_domain", StringUtils.join(domainList, ";"));
    }
    return post(API_MODIFY_WXA_JUMP_DOMAIN, requestJson.toString());
  }

  @Override
  public WxOpenMaWebDomainResult modifyWxaJumpDomainInfo(String action, List<String> domainList) throws WxErrorException {
    String response = this.modifyWxaJumpDomain(action, domainList);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaWebDomainResult.class);
  }

  @Override
  public WxOpenThirdpartyJumpDomainResult modifyWxaJumpDomainInfo(String action, String wxaJumpH5Domain,
                                                                Boolean isModifyPublishedTogether) throws WxErrorException {
    if (StringUtils.isBlank(action)) {
      throw new IllegalArgumentException("请提供有效的 action");
    }
    JsonObject requestJson = new JsonObject();
    requestJson.addProperty("action", action);
    if (!"get".equals(action) && StringUtils.isNotBlank(wxaJumpH5Domain)) {
      requestJson.addProperty("wxa_jump_h5_domain", wxaJumpH5Domain);
    }
    if (isModifyPublishedTogether != null) {
      requestJson.addProperty("is_modify_published_together", isModifyPublishedTogether);
    }
    String response = post(API_MODIFY_WXA_JUMP_DOMAIN, requestJson.toString());
    return WxOpenThirdpartyJumpDomainResult.fromJson(response);
  }

  private JsonArray toJsonArray(List<String> list) {
    JsonArray jsonArray = new JsonArray();
    if (list != null) {
      for (String item : list) {
        jsonArray.add(item);
      }
    }
    return jsonArray;
  }

  @Override
  public WxOpenWeDataLoginConfigResult getWeDataLoginConfig() throws WxErrorException {
    return postWeDataConfig(API_WE_DATA_GET_LOGIN_CONFIG, new JsonObject(), WxOpenWeDataLoginConfigResult.class);
  }

  @Override
  public WxOpenResult setWeDataRecheckUrl(String recheckUrl) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("set_type", 1);
    body.addProperty("recheck_url", java.util.Objects.requireNonNull(recheckUrl, "recheckUrl"));
    return postWeDataConfig(API_WE_DATA_SET_LOGIN_CONFIG, body, WxOpenResult.class);
  }

  @Override
  public WxOpenResult setWeDataAssociatedApps(List<String> appIds) throws WxErrorException {
    if (appIds == null || appIds.size() > 5 || appIds.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请提供最多 5 个有效的关联小程序 AppID，清空时请传空列表");
    }
    JsonObject body = new JsonObject();
    body.addProperty("set_type", 2);
    body.add("associate_appid", DEFAULT_GSON.toJsonTree(appIds));
    return postWeDataConfig(API_WE_DATA_SET_LOGIN_CONFIG, body, WxOpenResult.class);
  }

  private <T extends WxOpenResult> T postWeDataConfig(String url, JsonObject body, Class<T> resultType)
    throws WxErrorException {
    try {
      // 该接口使用第三方平台令牌，但查询参数名为 access_token。
      String response = post(url, body.toString(), "access_token");
      return WxOpenGsonBuilder.create().fromJson(response, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenAmsResult setDefaultAmsShareRatio(Integer shareRatio) throws WxErrorException {
    if (shareRatio == null || shareRatio < 0) {
      throw new IllegalArgumentException("请提供有效的默认分账比例");
    }
    JsonObject body = new JsonObject();
    body.addProperty("share_ratio", shareRatio);
    String response = post(API_SET_DEFAULT_AMS_INFO + "?action=set_share_ratio", body.toString(), "access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenAmsResult.class);
  }

  @Override
  public WxOpenAmsShareRatioResult getDefaultAmsShareRatio(String appId) throws WxErrorException {
    if (StringUtils.isBlank(appId)) {
      throw new IllegalArgumentException("请提供有效的 AppID");
    }
    JsonObject body = new JsonObject();
    body.addProperty("appid", appId);
    String response = post(API_GET_DEFAULT_AMS_INFO + "?action=get_share_ratio", body.toString(), "access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenAmsShareRatioResult.class);
  }

  @Override
  public WxOpenResult clearQuota() throws WxErrorException {
    return clearQuota(getWxOpenConfigStorage().getComponentAppId());
  }

  @Override
  public WxOpenResult clearQuota(String appid) throws WxErrorException {
    if (StringUtils.isBlank(appid)) {
      throw new IllegalArgumentException("请提供有效的 AppID");
    }
    JsonObject body = new JsonObject();
    body.addProperty("appid", appid);
    String response = post(API_CLEAR_QUOTA_URL, body.toString(), "access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenApiQuotaResult getApiQuota(String cgiPath) throws WxErrorException {
    if (StringUtils.isBlank(cgiPath)) {
      throw new IllegalArgumentException("请提供有效的 cgiPath");
    }
    JsonObject body = new JsonObject();
    body.addProperty("cgi_path", cgiPath);
    String response = post(API_OPENAPI_QUOTA_GET, body.toString(), "access_token");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenApiQuotaResult.class);
  }

  @Override
  public WxOpenApiRidInfoResult getRidInfo(String rid) throws WxErrorException {
    if (StringUtils.isBlank(rid)) {
      throw new IllegalArgumentException("请提供有效的 rid");
    }
    JsonObject body = new JsonObject();
    body.addProperty("rid", rid);
    try {
      String response = post(API_OPENAPI_RID_GET, body.toString(), "access_token");
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenApiRidInfoResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
