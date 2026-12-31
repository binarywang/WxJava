package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.service.WxOAuth2Service;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.URIUtil;
import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.OAuth2.*;
import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Other.QRCONNECT_URL;

/**
 * oauth2接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2020-10-19
 */
public class WxOpenOAuth2ServiceImpl extends WxOpenServiceImpl implements WxOAuth2Service {
  private final String appId;
  private final String appSecret;

  public WxOpenOAuth2ServiceImpl(String appId, String appSecret, WxOpenConfigStorage openConfigStorage) {
    this.appId = appId;
    this.appSecret = appSecret;
    super.setWxOpenConfigStorage(openConfigStorage);
  }

  @Override
  public String buildAuthorizationUrl(String redirectUri, String scope, String state) {
    if (StringUtils.isBlank(redirectUri)) {
      throw new IllegalArgumentException("请提供有效的 redirectUri");
    }
    return String.format(QRCONNECT_URL.getUrl(null),
      SensitiveRequestUtils.encodeQueryValue(String.valueOf(this.appId)),
      URIUtil.encodeURIComponent(redirectUri),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(scope)),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(state)));
  }

  private WxOAuth2AccessToken getOAuth2AccessToken(String url) throws WxErrorException {
    try {
      return WxOAuth2AccessToken.fromJson(this.get(url, null));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOAuth2AccessToken getAccessToken(String code) throws WxErrorException {
    return this.getAccessToken(this.appId, this.appSecret, code);
  }

  @Override
  public WxOAuth2AccessToken getAccessToken(String appId, String appSecret, String code) throws WxErrorException {
    if (StringUtils.isBlank(appId) || StringUtils.isBlank(appSecret) || StringUtils.isBlank(code)) {
      throw new IllegalArgumentException("请提供有效的 appId、appSecret 和 code");
    }
    String url = String.format(OAUTH2_ACCESS_TOKEN_URL.getUrl(null),
      SensitiveRequestUtils.encodeQueryValue(appId),
      SensitiveRequestUtils.encodeQueryValue(appSecret),
      SensitiveRequestUtils.encodeQueryValue(code));
    return this.getOAuth2AccessToken(url);
  }

  @Override
  public WxOAuth2AccessToken refreshAccessToken(String refreshToken) throws WxErrorException {
    if (StringUtils.isBlank(this.appId) || StringUtils.isBlank(refreshToken)) {
      throw new IllegalArgumentException("请提供有效的 appId 和 refreshToken");
    }
    String url = String.format(OAUTH2_REFRESH_TOKEN_URL.getUrl(null),
      SensitiveRequestUtils.encodeQueryValue(this.appId),
      SensitiveRequestUtils.encodeQueryValue(refreshToken));
    return this.getOAuth2AccessToken(url);
  }

  @Override
  public WxOAuth2UserInfo getUserInfo(WxOAuth2AccessToken token, String lang) throws WxErrorException {
    if (token == null || StringUtils.isBlank(token.getAccessToken()) || StringUtils.isBlank(token.getOpenId())) {
      throw new IllegalArgumentException("请提供有效的 OAuth2 accessToken 和 openId");
    }
    if (lang == null) {
      lang = "zh_CN";
    }

    String url = String.format(OAUTH2_USERINFO_URL.getUrl(null),
      SensitiveRequestUtils.encodeQueryValue(token.getAccessToken()),
      SensitiveRequestUtils.encodeQueryValue(token.getOpenId()),
      SensitiveRequestUtils.encodeQueryValue(lang));

    try {
      return WxOAuth2UserInfo.fromJson(this.get(url, null));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean validateAccessToken(WxOAuth2AccessToken token) {
    if (token == null || StringUtils.isBlank(token.getAccessToken()) || StringUtils.isBlank(token.getOpenId())) {
      throw new IllegalArgumentException("请提供有效的 OAuth2 accessToken 和 openId");
    }
    String url = String.format(OAUTH2_VALIDATE_TOKEN_URL.getUrl(null),
      SensitiveRequestUtils.encodeQueryValue(token.getAccessToken()),
      SensitiveRequestUtils.encodeQueryValue(token.getOpenId()));

    try {
      SimpleGetRequestExecutor.create(this).execute(url, null, WxType.MP);
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new me.chanjar.weixin.common.error.WxRuntimeException(e));
    } catch (WxErrorException e) {
      return false;
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    return true;
  }
}
