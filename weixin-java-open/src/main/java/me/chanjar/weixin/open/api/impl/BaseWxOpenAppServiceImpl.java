package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.WxAccessToken;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenPcService;
import me.chanjar.weixin.open.api.WxOpenService;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 基于普通 {@code access_token}（{@code client_credential}）的开放平台网站应用/移动应用服务基类.
 * <p>同时支持外部中控传入 {@code access_token}，以及基于应用 {@code appId}/{@code appSecret} 自动获取与缓存刷新。</p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public abstract class BaseWxOpenAppServiceImpl {
  private final WxOpenService wxOpenService;
  private final String appId;
  private final String appSecret;
  private final Lock accessTokenLock = new ReentrantLock();
  private volatile TokenState tokenState;

  private static final class TokenState {
    private final String token;
    private final long expiresTime;

    private TokenState(String token, long expiresTime) {
      this.token = token;
      this.expiresTime = expiresTime;
    }
  }

  protected BaseWxOpenAppServiceImpl(WxOpenService wxOpenService) {
    this.wxOpenService = Objects.requireNonNull(wxOpenService, "wxOpenService");
    this.appId = null;
    this.appSecret = null;
  }

  protected BaseWxOpenAppServiceImpl(String appId, String appSecret, WxOpenService wxOpenService) {
    if (StringUtils.isBlank(appId) || StringUtils.isBlank(appSecret)) {
      throw new IllegalArgumentException("请提供有效的应用 AppID 和 AppSecret");
    }
    this.wxOpenService = Objects.requireNonNull(wxOpenService, "wxOpenService");
    this.appId = appId;
    this.appSecret = appSecret;
  }

  /**
   * 获取普通 {@code access_token}（未过期时返回本地缓存）.
   *
   * @return 普通 access_token
   * @throws WxErrorException 微信接口调用失败
   */
  public String getAccessToken() throws WxErrorException {
    return getAccessToken(false);
  }

  /**
   * 获取普通 {@code access_token}.
   *
   * @param forceRefresh 是否强制刷新
   * @return 普通 access_token
   * @throws WxErrorException 微信接口调用失败
   */
  public String getAccessToken(boolean forceRefresh) throws WxErrorException {
    if (StringUtils.isBlank(appId) || StringUtils.isBlank(appSecret)) {
      throw new IllegalStateException("未配置应用 AppID 和 AppSecret，请使用传入 accessToken 的重载方法");
    }
    if (!forceRefresh) {
      String currentToken = getCurrentValidToken();
      if (currentToken != null) {
        return currentToken;
      }
    }
    accessTokenLock.lock();
    try {
      if (!forceRefresh) {
        String currentToken = getCurrentValidToken();
        if (currentToken != null) {
          return currentToken;
        }
      }
      return refreshAccessTokenLocked();
    } finally {
      accessTokenLock.unlock();
    }
  }

  private String getCurrentValidToken() {
    TokenState state = this.tokenState;
    if (state != null && StringUtils.isNotBlank(state.token) && System.currentTimeMillis() <= state.expiresTime) {
      return state.token;
    }
    return null;
  }

  private String refreshAccessTokenLocked() throws WxErrorException {
    String url = WxOpenPcService.API_CGI_BIN_TOKEN
      + "?grant_type=client_credential&appid=" + SensitiveRequestUtils.encodeQueryValue(appId)
      + "&secret=" + SensitiveRequestUtils.encodeQueryValue(appSecret);
    String response;
    try {
      response = wxOpenService.get(url, null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    WxAccessToken token = WxAccessToken.fromJson(response);
    if (token == null || StringUtils.isBlank(token.getAccessToken())) {
      throw new WxErrorException(new WxError(-1, "获取普通 access_token 失败"));
    }
    int expiresIn = token.getExpiresIn();
    long expiresAt = expiresIn > 0
      ? System.currentTimeMillis() + Math.max(expiresIn - 200, 0) * 1000L
      : Long.MAX_VALUE;
    this.tokenState = new TokenState(token.getAccessToken(), expiresAt);
    return token.getAccessToken();
  }

  private String refreshAccessTokenIfEquals(String expiredToken) throws WxErrorException {
    accessTokenLock.lock();
    try {
      String currentToken = getCurrentValidToken();
      if (currentToken != null && !StringUtils.equals(expiredToken, currentToken)) {
        return currentToken;
      }
      this.tokenState = null;
      return refreshAccessTokenLocked();
    } finally {
      accessTokenLock.unlock();
    }
  }

  private boolean autoRefreshTokenEnabled() {
    return wxOpenService.getWxOpenConfigStorage() == null
      || wxOpenService.getWxOpenConfigStorage().autoRefreshToken();
  }

  protected String postWithToken(String url, String postData) throws WxErrorException {
    String token = getAccessToken(false);
    try {
      return postWithAccessToken(url, token, postData);
    } catch (WxErrorException e) {
      if (WxConsts.ACCESS_TOKEN_ERROR_CODES.contains(e.getError().getErrorCode()) && autoRefreshTokenEnabled()) {
        String refreshedToken = refreshAccessTokenIfEquals(token);
        return postWithAccessToken(url, refreshedToken, postData);
      }
      throw e;
    }
  }

  protected String postWithAccessToken(String url, String accessToken, String postData) throws WxErrorException {
    if (StringUtils.isBlank(accessToken)) {
      throw new IllegalArgumentException("请提供有效的 access_token");
    }
    String requestUrl = url + (url.contains("?") ? "&" : "?") + "access_token="
      + SensitiveRequestUtils.encodeQueryValue(accessToken);
    try {
      return wxOpenService.post(requestUrl, postData);
    } catch (WxErrorException e) {
      if (WxOpenServiceAbstractImpl.isSensitiveRequest(url)) {
        throw SensitiveRequestUtils.sanitize(e);
      }
      throw e;
    } catch (RuntimeException e) {
      if (WxOpenServiceAbstractImpl.isSensitiveRequest(url)) {
        throw SensitiveRequestUtils.sanitize(e);
      }
      throw e;
    }
  }
}
