package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaOpenApiService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.openapi.WxMiniGetApiQuotaResult;
import cn.binarywang.wx.miniapp.bean.openapi.WxMiniGetRidInfoResult;
import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.bean.WxNetCheckResult;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.common.api.WxConsts.ERR_CODE;

/**
 * @author shuiyihan12
 * @since 2023/7/7 17:08
 */
@RequiredArgsConstructor
public class WxMaOpenApiServiceImpl implements WxMaOpenApiService {
  private final WxMaService wxMaService;

  private static final String REQUEST = "request";


  @Override
  public boolean clearQuota() throws WxErrorException {
    String appid = this.wxMaService.getWxMaConfig() == null ? null : this.wxMaService.getWxMaConfig().getAppid();
    if (StringUtils.isBlank(appid)) {
      throw new WxErrorException("appid cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("appid", appid);
    try {
      String responseContent = this.wxMaService.post(WxMaApiUrlConstants.OpenApi.CLEAR_QUOTA, params.toString());
      parseErrorResponse(responseContent);
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMiniGetApiQuotaResult getApiQuota(String cgiPath) throws WxErrorException {
    if (StringUtils.isBlank(cgiPath)) {
      throw new WxErrorException("cgiPath cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("cgi_path", cgiPath);
    try {
      String responseContent = this.wxMaService.post(WxMaApiUrlConstants.OpenApi.GET_API_QUOTA, params.toString());
      parseErrorResponse(responseContent);
      return WxMaGsonBuilder.create().fromJson(GsonParser.parse(responseContent), WxMiniGetApiQuotaResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }


  @Override
  public WxMiniGetRidInfoResult getRidInfo(String rid) throws WxErrorException {
    if (StringUtils.isBlank(rid)) {
      throw new WxErrorException("rid cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("rid", rid);
    try {
      String responseContent = this.wxMaService.post(WxMaApiUrlConstants.OpenApi.GET_RID_INFO, params.toString());
      parseErrorResponse(responseContent);
      JsonObject response = GsonParser.parse(responseContent);
      if (response != null && response.has(REQUEST) && !response.get(REQUEST).isJsonNull()) {
        return WxMaGsonBuilder.create().fromJson(response.getAsJsonObject(REQUEST), WxMiniGetRidInfoResult.class);
      }
      return null;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public boolean clearQuotaByAppSecret() throws WxErrorException {
    String appid = this.wxMaService.getWxMaConfig() == null ? null : this.wxMaService.getWxMaConfig().getAppid();
    String secret = this.wxMaService.getWxMaConfig() == null ? null : this.wxMaService.getWxMaConfig().getSecret();
    if (StringUtils.isAnyBlank(appid, secret)) {
      throw new WxErrorException("appid and secret cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("appid", appid);
    params.addProperty("appsecret", secret);
    try {
      String responseContent = this.wxMaService.postWithoutToken(
        WxMaApiUrlConstants.OpenApi.CLEAR_QUOTA_BY_APP_SECRET_URL, params.toString());
      parseErrorResponse(responseContent);
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }


  private void parseErrorResponse(String response) throws WxErrorException {
    JsonObject jsonObject = GsonParser.parse(response);
    if (jsonObject != null && jsonObject.has(ERR_CODE) && !jsonObject.get(ERR_CODE).isJsonNull()
        && jsonObject.get(ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(response, WxType.MiniApp));
    }
  }

  @Override
  public String[] getApiDomainIp() throws WxErrorException {
    String body = wxMaService.get(WxMaApiUrlConstants.OpenApi.GET_API_DOMAIN_IP, null);
    JsonObject response = GsonParser.parse(body);
    if (response != null && response.has(ERR_CODE) && !response.get(ERR_CODE).isJsonNull()) {
      parseErrorResponse(body);
    }
    return WxMaGsonBuilder.create().fromJson(response.get("ip_list"), String[].class);
  }

  @Override
  public boolean clearApiQuota(String cgiPath) throws WxErrorException {
    if (StringUtils.isBlank(cgiPath)) {
      throw new WxErrorException("cgiPath cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("cgi_path", cgiPath);
    try {
      String body = wxMaService.post(WxMaApiUrlConstants.OpenApi.CLEAR_API_QUOTA, params.toString());
      parseErrorResponse(body);
      return true;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String[] getCallbackIp() throws WxErrorException {
    String body = wxMaService.get(WxMaApiUrlConstants.OpenApi.GET_CALLBACK_IP, null);
    JsonObject response = GsonParser.parse(body);
    if (response != null && response.has(ERR_CODE) && !response.get(ERR_CODE).isJsonNull()) {
      parseErrorResponse(body);
    }
    return WxMaGsonBuilder.create().fromJson(response.get("ip_list"), String[].class);
  }

  @Override
  public WxNetCheckResult netCheck(String action, String checkOperator) throws WxErrorException {
    JsonObject params = new JsonObject();
    params.addProperty("action", action);
    params.addProperty("check_operator", checkOperator);
    String body = wxMaService.post(WxMaApiUrlConstants.OpenApi.CALLBACK_CHECK, params.toString());
    JsonObject response = GsonParser.parse(body);
    if (response != null && response.has(ERR_CODE) && !response.get(ERR_CODE).isJsonNull()) {
      parseErrorResponse(body);
    }
    return WxNetCheckResult.fromJson(body);
  }
}
