package me.chanjar.weixin.mp.api.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import me.chanjar.weixin.common.util.http.URIUtil;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.common.service.WxOAuth2Service;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.OAuth2.*;

/**
 * oauth2 相关接口实现类.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2020-08-08
 */
@RequiredArgsConstructor
public class WxMpOAuth2ServiceImpl implements WxOAuth2Service {
  private final WxMpService wxMpService;

  @Override
  public String buildAuthorizationUrl(String redirectUri, String scope, String state) {
    WxMpConfigStorage configStorage = getMpConfigStorage();
    return String.format(CONNECT_OAUTH2_AUTHORIZE_URL.getUrl(configStorage),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(configStorage.getAppId())),
      URIUtil.encodeURIComponent(redirectUri),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(scope)),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(state)));
  }

  private WxOAuth2AccessToken getOAuth2AccessToken(String url) throws WxErrorException {
    try {
      RequestExecutor<String, String> executor = SimpleGetRequestExecutor.create(this.wxMpService.getRequestHttp());
      String responseText = executor.execute(url, null, WxType.MP);
      return WxOAuth2AccessToken.fromJson(responseText);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(
        new WxErrorException(WxError.builder().errorCode(99999).errorMsg(e.getMessage()).build()));
    }
  }

  @Override
  public WxOAuth2AccessToken getAccessToken(String code) throws WxErrorException {
    return this.getAccessToken(getMpConfigStorage().getAppId(), getMpConfigStorage().getSecret(), code);
  }

  @Override
  public WxOAuth2AccessToken getAccessToken(String appId, String appSecret, String code) throws WxErrorException {
    if (StringUtils.isAnyBlank(appId, appSecret, code)) {
      throw new IllegalArgumentException("appId、appSecret 和 code 不能为空");
    }
    return this.getOAuth2AccessToken(String.format(OAUTH2_ACCESS_TOKEN_URL.getUrl(getMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(appId),
      SensitiveRequestUtils.encodeQueryValue(appSecret),
      SensitiveRequestUtils.encodeQueryValue(code)));
  }

  @Override
  public WxOAuth2AccessToken refreshAccessToken(String refreshToken) throws WxErrorException {
    String appId = getMpConfigStorage().getAppId();
    if (StringUtils.isAnyBlank(appId, refreshToken)) {
      throw new IllegalArgumentException("appId 和 refreshToken 不能为空");
    }
    String url = String.format(OAUTH2_REFRESH_TOKEN_URL.getUrl(getMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(appId),
      SensitiveRequestUtils.encodeQueryValue(refreshToken));
    return this.getOAuth2AccessToken(url);
  }

  protected WxMpConfigStorage getMpConfigStorage() {
    return this.wxMpService.getWxMpConfigStorage();
  }

  @Override
  public WxOAuth2UserInfo getUserInfo(WxOAuth2AccessToken token, String lang) throws WxErrorException {
    if (token == null || StringUtils.isAnyBlank(token.getAccessToken(), token.getOpenId())) {
      throw new IllegalArgumentException("网页授权 access_token 和 openid 不能为空");
    }
    if (lang == null) {
      lang = "zh_CN";
    }

    String url = String.format(OAUTH2_USERINFO_URL.getUrl(getMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(token.getAccessToken()),
      SensitiveRequestUtils.encodeQueryValue(token.getOpenId()),
      SensitiveRequestUtils.encodeQueryValue(lang));

    try {
      RequestExecutor<String, String> executor = SimpleGetRequestExecutor.create(this.wxMpService.getRequestHttp());
      String responseText = executor.execute(url, null, WxType.MP);
      return WxOAuth2UserInfo.fromJson(responseText);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException(e.getMessage()));
    }
  }

  @Override
  public boolean validateAccessToken(WxOAuth2AccessToken token) {
    if (token == null) {
      throw new IllegalArgumentException("网页授权 token 不能为空");
    }
    String url = String.format(OAUTH2_VALIDATE_TOKEN_URL.getUrl(getMpConfigStorage()),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(token.getAccessToken())),
      SensitiveRequestUtils.encodeQueryValue(StringUtils.trimToEmpty(token.getOpenId())));

    try {
      SimpleGetRequestExecutor.create(this.wxMpService.getRequestHttp()).execute(url, null, WxType.MP);
    } catch (IOException e) {
      throw SensitiveRequestUtils.sanitize(new WxRuntimeException(e.getMessage()));
    } catch (WxErrorException e) {
      return false;
    }
    return true;
  }
}
