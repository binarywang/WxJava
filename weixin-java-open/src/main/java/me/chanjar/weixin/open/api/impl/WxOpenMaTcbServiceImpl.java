package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenMaTcbService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCallbackConfig;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCallbackConfigResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCheckMobileResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCodeSecretResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbCreateEnvResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbDownloadFunctionResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbEnvInfoResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbFuncConfigResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbFunctionListResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUploadFuncConfigRequest;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUploadSignatureResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbWxPayListResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 微信开放平台代授权小程序云开发接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenMaTcbServiceImpl implements WxOpenMaTcbService {
  private static final String DEFAULT_CREATE_ENV_TYPE = "CreatePostpayPackage";
  private static final int DEFAULT_LIST_LIMIT = 20;
  private static final int DEFAULT_LIST_OFFSET = 0;
  private static final Set<Integer> VALID_FUNC_CONFIG_TYPES = Collections.unmodifiableSet(
    new HashSet<Integer>(Arrays.asList(1, 2, 3)));
  private static final Set<String> VALID_WXPAY_AUTH_ACTIONS = Collections.unmodifiableSet(
    new HashSet<String>(Arrays.asList("bind", "openjsapi", "openrefund")));
  private final WxMaService wxMaService;

  @Override
  public WxOpenMaTcbUseCloudAccessTokenResult getCloudAccessTokenConfig(String env) throws WxErrorException {
    if (StringUtils.isBlank(env)) {
      throw new IllegalArgumentException("请提供有效的云开发环境 ID");
    }
    JsonObject body = new JsonObject();
    body.addProperty("action", "get");
    body.addProperty("env", env);
    String response = wxMaService.post(API_USE_CLOUD_ACCESS_TOKEN, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbUseCloudAccessTokenResult.class);
  }

  @Override
  public WxOpenMaTcbUseCloudAccessTokenResult setCloudAccessTokenConfig(String env, boolean open,
                                                                        List<String> apiWhitelist,
                                                                        Long version) throws WxErrorException {
    if (StringUtils.isBlank(env) || apiWhitelist == null || version == null
      || apiWhitelist.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请提供有效的环境 ID、API 白名单和版本号");
    }
    JsonObject body = new JsonObject();
    body.addProperty("action", "set");
    body.addProperty("open", open);
    body.addProperty("env", env);
    body.add("api_whitelist", WxOpenGsonBuilder.create().toJsonTree(apiWhitelist));
    body.addProperty("version", version);
    String response = wxMaService.post(API_USE_CLOUD_ACCESS_TOKEN, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbUseCloudAccessTokenResult.class);
  }

  @Override
  public WxOpenResult createCloudUser() throws WxErrorException {
    String response = wxMaService.post(API_CREATE_CLOUD_USER, new JsonObject().toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaTcbCheckMobileResult checkMobile() throws WxErrorException {
    return checkMobile(null);
  }

  @Override
  public WxOpenMaTcbCheckMobileResult checkMobile(Boolean pushTmpl) throws WxErrorException {
    JsonObject body = new JsonObject();
    if (pushTmpl != null) {
      body.addProperty("push_tmpl", pushTmpl);
    }
    String response = postSensitive(API_CHECK_MOBILE, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbCheckMobileResult.class);
  }

  @Override
  public WxOpenMaTcbCreateEnvResult createEnv(String alias) throws WxErrorException {
    return createEnv(DEFAULT_CREATE_ENV_TYPE, alias);
  }

  @Override
  public WxOpenMaTcbCreateEnvResult createEnv(String type, String alias) throws WxErrorException {
    if (StringUtils.isBlank(type) || StringUtils.isBlank(alias)) {
      throw new IllegalArgumentException("请提供有效的套餐类型和环境别名");
    }
    JsonObject body = new JsonObject();
    body.addProperty("type", type);
    body.addProperty("alias", alias);
    String response = wxMaService.post(API_CREATE_ENV_AND_RESOURCE, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbCreateEnvResult.class);
  }

  @Override
  public WxOpenMaTcbEnvInfoResult getEnvInfo() throws WxErrorException {
    return getEnvInfo(null);
  }

  @Override
  public WxOpenMaTcbEnvInfoResult getEnvInfo(String env) throws WxErrorException {
    JsonObject body = new JsonObject();
    if (StringUtils.isNotBlank(env)) {
      body.addProperty("env", env);
    }
    String response = wxMaService.post(API_GET_ENV_INFO, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbEnvInfoResult.class);
  }

  @Override
  public WxOpenResult shareEnv(String env, String appId) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(appId)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和被授权账号 appid");
    }
    JsonObject body = new JsonObject();
    body.addProperty("env", env);
    body.addProperty("appid", appId);
    String response = wxMaService.post(API_SHARE_ENV, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult setCallbackConfig(WxOpenMaTcbCallbackConfig config) throws WxErrorException {
    if (config == null || (config.getFunctionConfig() == null && config.getContainerConfig() == null)) {
      throw new IllegalArgumentException("请至少提供云函数配置或云托管配置之一");
    }
    if (config.getFunctionConfig() != null) {
      WxOpenMaTcbCallbackConfig.FunctionConfig fc = config.getFunctionConfig();
      if (fc.getEnable() == null || fc.getCallbacks() == null) {
        throw new IllegalArgumentException("云函数配置须包含 enable 和 callbacks");
      }
      for (WxOpenMaTcbCallbackConfig.CallbackItem item : fc.getCallbacks()) {
        if (item == null || StringUtils.isBlank(item.getMsgType())
          || item.getEvent() == null
          || StringUtils.isBlank(item.getEnv())
          || StringUtils.isBlank(item.getFunctionName())
          || item.getEnable() == null) {
          throw new IllegalArgumentException("每条消息推送回调项均须包含 msgType、event、env、functionName 和 enable");
        }
      }
    }
    if (config.getContainerConfig() != null) {
      WxOpenMaTcbCallbackConfig.ContainerConfig cc = config.getContainerConfig();
      if (cc.getEnable() == null || StringUtils.isBlank(cc.getQbaseEnv())
        || StringUtils.isBlank(cc.getQbaseContainerPath()) || cc.getTextMode() == null) {
        throw new IllegalArgumentException("云托管配置须包含 enable、qbase_env、qbase_container_path 和 text_mode");
      }
    }
    String response = postSensitive(API_SET_CALLBACK_CONFIG, WxOpenGsonBuilder.create().toJson(config));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaTcbCallbackConfigResult getCallbackConfig() throws WxErrorException {
    String response = postSensitive(API_GET_CALLBACK_CONFIG, new JsonObject().toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbCallbackConfigResult.class);
  }

  @Override
  public WxOpenResult createFunction(String env, String functionName) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(functionName)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和云函数名称");
    }
    JsonObject body = new JsonObject();
    body.addProperty("env", env);
    body.addProperty("function_name", functionName);
    String response = wxMaService.post(API_CREATE_FUNCTION, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaTcbCodeSecretResult getCodeSecret() throws WxErrorException {
    String response = postSensitive(API_GET_CODE_SECRET, new JsonObject().toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbCodeSecretResult.class);
  }

  @Override
  public WxOpenMaTcbUploadSignatureResult getUploadSignature(String hashedPayload) throws WxErrorException {
    if (StringUtils.isBlank(hashedPayload)) {
      throw new IllegalArgumentException("请提供有效的 hashed_payload");
    }
    JsonObject body = new JsonObject();
    body.addProperty("hashed_payload", hashedPayload);
    String response = postSensitive(API_GET_UPLOAD_SIGNATURE, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbUploadSignatureResult.class);
  }

  @Override
  public WxOpenMaTcbFunctionListResult listFunctions(String env) throws WxErrorException {
    return listFunctions(env, DEFAULT_LIST_OFFSET, DEFAULT_LIST_LIMIT);
  }

  @Override
  public WxOpenMaTcbFunctionListResult listFunctions(String env, Integer offset, Integer limit)
    throws WxErrorException {
    if (StringUtils.isBlank(env) || offset == null || limit == null || offset < 0 || limit <= 0) {
      throw new IllegalArgumentException("请提供有效的云环境 ID、非负偏移量 offset 和正整数数量限制 limit");
    }
    JsonObject body = new JsonObject();
    body.addProperty("env", env);
    body.addProperty("limit", limit);
    body.addProperty("offset", offset);
    String response = wxMaService.post(API_LIST_FUNCTIONS, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbFunctionListResult.class);
  }

  @Override
  public WxOpenMaTcbDownloadFunctionResult downloadFunction(String env, String functionName)
    throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(functionName)) {
      throw new IllegalArgumentException("请提供有效的云环境 ID 和云函数名称");
    }
    JsonObject body = new JsonObject();
    body.addProperty("env", env);
    body.addProperty("function_name", functionName);
    String response = postSensitive(API_DOWNLOAD_FUNCTION, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbDownloadFunctionResult.class);
  }

  @Override
  public WxOpenResult uploadFuncConfig(Integer type, String env, String functionName, String config)
    throws WxErrorException {
    return uploadFuncConfig(WxOpenMaTcbUploadFuncConfigRequest.builder()
      .type(type)
      .env(env)
      .functionName(functionName)
      .config(config)
      .build());
  }

  @Override
  public WxOpenResult uploadFuncConfig(WxOpenMaTcbUploadFuncConfigRequest request) throws WxErrorException {
    if (request == null || !VALID_FUNC_CONFIG_TYPES.contains(request.getType())
      || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getFunctionName())
      || StringUtils.isBlank(request.getConfig())) {
      throw new IllegalArgumentException("请提供有效的配置类型(1/2/3)、云环境 ID、函数名和配置 JSON");
    }
    String response = postSensitive(API_UPLOAD_FUNC_CONFIG, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaTcbFuncConfigResult getFuncConfig(Integer type, String env, String functionName)
    throws WxErrorException {
    if (!VALID_FUNC_CONFIG_TYPES.contains(type) || StringUtils.isBlank(env) || StringUtils.isBlank(functionName)) {
      throw new IllegalArgumentException("请提供有效的配置类型(1/2/3)、云环境 ID 和函数名");
    }
    JsonObject body = new JsonObject();
    body.addProperty("type", type);
    body.addProperty("env", env);
    body.addProperty("function_name", functionName);
    String response = postSensitive(API_GET_FUNC_CONFIG, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbFuncConfigResult.class);
  }

  @Override
  public WxOpenMaTcbWxPayListResult getWxPayList() throws WxErrorException {
    String response = postSensitive(API_WX_PAY_LIST, new JsonObject().toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaTcbWxPayListResult.class);
  }

  @Override
  public WxOpenResult wxPayOpenAuth(String action, String merchantCode) throws WxErrorException {
    if (!VALID_WXPAY_AUTH_ACTIONS.contains(action) || StringUtils.isBlank(merchantCode)) {
      throw new IllegalArgumentException("请提供有效的授权动作(bind/openjsapi/openrefund)和商户号");
    }
    JsonObject body = new JsonObject();
    body.addProperty("action", action);
    body.addProperty("merchant_code", merchantCode);
    String response = postSensitive(API_WX_PAY_OPEN_AUTH, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  protected String postSensitive(String url, String postData) throws WxErrorException {
    try {
      return wxMaService.post(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
