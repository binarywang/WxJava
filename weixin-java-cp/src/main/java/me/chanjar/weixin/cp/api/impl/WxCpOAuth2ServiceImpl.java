package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.URIUtil;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOAuth2Service;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.bean.WxCpUserDetail;
import me.chanjar.weixin.cp.bean.workbench.WxCpSecondVerificationInfo;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

import static me.chanjar.weixin.common.api.WxConsts.OAuth2Scope.*;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.OAuth2.*;

/**
 * <pre>
 * oauth2相关接口实现类.
 * Created by Binary Wang on 2017-6-25.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxCpOAuth2ServiceImpl implements WxCpOAuth2Service {
  private final WxCpService mainService;

  @Override
  public String buildAuthorizationUrl(String state) {
    return this.buildAuthorizationUrl(
      this.mainService.getWxCpConfigStorage().getOauth2redirectUri(),
      state
    );
  }

  @Override
  public String buildAuthorizationUrl(String redirectUri, String state) {
    return this.buildAuthorizationUrl(redirectUri, state, SNSAPI_BASE);
  }

  @Override
  public String buildAuthorizationUrl(String redirectUri, String state, String scope) {
    StringBuilder url = new StringBuilder(URL_OAUTH2_AUTHORIZE);
    url.append("?appid=").append(this.mainService.getWxCpConfigStorage().getCorpId());
    url.append("&redirect_uri=").append(URIUtil.encodeURIComponent(redirectUri));
    url.append("&response_type=code");
    url.append("&scope=").append(scope);

    if (SNSAPI_PRIVATEINFO.equals(scope) || SNSAPI_USERINFO.equals(scope)) {
      url.append("&agentid=").append(this.mainService.getWxCpConfigStorage().getAgentId());
    }

    if (state != null) {
      url.append("&state=").append(state);
    }

    url.append("#wechat_redirect");
    return url.toString();
  }

  @Override
  public WxCpOauth2UserInfo getUserInfo(String code) throws WxErrorException {
    return this.getUserInfo(this.mainService.getWxCpConfigStorage().getAgentId(), code);
  }

  @Override
  public WxCpOauth2UserInfo getUserInfo(Long agentId, String code) throws WxErrorException {
    if (agentId == null) {
      throw new IllegalArgumentException("agentId不能为空");
    }
    if (StringUtils.isBlank(code)) {
      throw new IllegalArgumentException("code不能为空");
    }
    String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(GET_USER_INFO),
      SensitiveRequestUtils.encodeQueryValue(code), agentId);
    String responseText = getAndSanitize(url);
    JsonObject jo = GsonParser.parse(responseText);

    return WxCpOauth2UserInfo.builder()
      .userId(Optional.ofNullable(GsonHelper.getString(jo, "UserId")).orElse(GsonHelper.getString(jo, "userid")))
      .deviceId(GsonHelper.getString(jo, "DeviceId"))
      .openId(Optional.ofNullable(GsonHelper.getString(jo, "OpenId")).orElse(GsonHelper.getString(jo, "openid")))
      .userTicket(GsonHelper.getString(jo, "user_ticket"))
      .userDocTicket(GsonHelper.getString(jo, "user_doc_ticket"))
      .expiresIn(GsonHelper.getString(jo, "expires_in"))
      .externalUserId(GsonHelper.getString(jo, "external_userid"))
      .parentUserId(GsonHelper.getString(jo, "parent_userid"))
      .studentUserId(GsonHelper.getString(jo, "student_userid"))
      .build();
  }

  @Override
  public WxCpOauth2UserInfo getSchoolUserInfo(String code) throws WxErrorException {
    if (StringUtils.isBlank(code)) {
      throw new IllegalArgumentException("code不能为空");
    }
    String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(GET_SCHOOL_USER_INFO),
      SensitiveRequestUtils.encodeQueryValue(code));
    String responseText = getAndSanitize(url);
    JsonObject jo = GsonParser.parse(responseText);

    return WxCpOauth2UserInfo.builder()
      .deviceId(GsonHelper.getString(jo, "DeviceId"))
      .parentUserId(GsonHelper.getString(jo, "parent_userid"))
      .studentUserId(GsonHelper.getString(jo, "student_userid"))
      .build();
  }

  @Override
  public WxCpUserDetail getUserDetail(String userTicket) throws WxErrorException {
    if (StringUtils.isBlank(userTicket)) {
      throw new IllegalArgumentException("userTicket不能为空");
    }
    JsonObject param = new JsonObject();
    param.addProperty("user_ticket", userTicket);
    String responseText = postAndSanitize(this.mainService.getWxCpConfigStorage().getApiUrl(GET_USER_DETAIL),
      param.toString());
    return WxCpGsonBuilder.create().fromJson(responseText, WxCpUserDetail.class);
  }

  @Override
  public WxCpOauth2UserInfo getAuthUserInfo(String code) throws WxErrorException {
    if (StringUtils.isBlank(code)) {
      throw new IllegalArgumentException("code不能为空");
    }
    String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(GET_USER_AUTH_INFO),
      SensitiveRequestUtils.encodeQueryValue(code));
    String responseText = getAndSanitize(url);
    JsonObject jo = GsonParser.parse(responseText);

    return WxCpOauth2UserInfo.builder()
      .userId(GsonHelper.getString(jo, "userid"))
      .openId(GsonHelper.getString(jo, "openid"))
      .userTicket(GsonHelper.getString(jo, "user_ticket"))
      .userDocTicket(GsonHelper.getString(jo, "user_doc_ticket"))
      .externalUserId(GsonHelper.getString(jo, "external_userid"))
      .build();
  }

  @Override
  public WxCpSecondVerificationInfo getTfaInfo(String code) throws WxErrorException {
    if (StringUtils.isBlank(code)) {
      throw new IllegalArgumentException("code不能为空");
    }
    String responseText = postAndSanitize(this.mainService.getWxCpConfigStorage().getApiUrl(GET_TFA_INFO),
      GsonHelper.buildJsonObject("code", code).toString());
    return WxCpGsonBuilder.create().fromJson(responseText, WxCpSecondVerificationInfo.class);
  }

  private String getAndSanitize(String url) throws WxErrorException {
    try {
      return this.mainService.get(url, null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String url, String postData) throws WxErrorException {
    try {
      return this.mainService.post(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
