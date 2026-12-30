package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbScfService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUpdateTriggersRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUpdateTriggersResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfCodeRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfCodeResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfRequest;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbBatchUploadScfResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbInvokeCloudFunctionResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbScfListResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbScfTrigger;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbScfTriggersResult;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenTcbUpdateScfConfigRequest;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 微信开放平台第三方平台批量代云开发云函数管理接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenComponentTcbScfServiceImpl implements WxOpenComponentTcbScfService {
  private final WxOpenComponentService wxOpenComponentService;

  @Override
  public WxOpenTcbBatchUploadScfResult batchUploadScf(WxOpenTcbBatchUploadScfRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getFunctionName())
      || StringUtils.isBlank(request.getZipFile())
      || request.getEnvs() == null || request.getEnvs().isEmpty()
      || request.getEnvs().stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请提供有效的函数名、非空环境列表和 zipFile");
    }
    String response = postSensitiveWithAccessTokenKey(API_BATCH_UPLOAD_SCF,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbBatchUploadScfResult.class);
  }

  @Override
  public WxOpenResult updateScfConfig(WxOpenTcbUpdateScfConfigRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEnv())
      || StringUtils.isBlank(request.getFunctionName())) {
      throw new IllegalArgumentException("请提供有效的环境 ID 和函数名");
    }
    if (request.getEnvironmentVariables() != null) {
      for (WxOpenTcbUpdateScfConfigRequest.EnvironmentVariable item : request.getEnvironmentVariables()) {
        if (item == null || StringUtils.isBlank(item.getKey()) || item.getValue() == null) {
          throw new IllegalArgumentException("环境变量项须包含有效的 key 和非空 value");
        }
      }
    }
    String response = postSensitiveWithAccessTokenKey(API_UPDATE_SCF_CONFIG,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult deleteScf(String env, String functionName) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(functionName)) {
      throw new IllegalArgumentException("请提供有效的环境 ID 和函数名");
    }
    JsonObject body = new JsonObject();
    body.addProperty("functionname", functionName);
    body.addProperty("env", env);
    String response = postWithAccessTokenKey(API_DELETE_SCF, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenTcbScfListResult getScfList(String env) throws WxErrorException {
    return getScfList(env, null, null, null);
  }

  @Override
  public WxOpenTcbScfListResult getScfList(String env, Integer offset, Integer limit, String searchKey)
    throws WxErrorException {
    if (StringUtils.isBlank(env)) {
      throw new IllegalArgumentException("请提供有效的环境 ID");
    }
    JsonObject body = new JsonObject();
    body.addProperty("env", env);
    if (offset != null) {
      body.addProperty("offset", offset);
    }
    if (limit != null) {
      body.addProperty("limit", limit);
    }
    if (StringUtils.isNotBlank(searchKey)) {
      body.addProperty("searchkey", searchKey);
    }
    String response = postWithAccessTokenKey(API_GET_SCF_LIST, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbScfListResult.class);
  }

  @Override
  public WxOpenTcbScfTriggersResult getTriggers(String env, String funcName) throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(funcName)) {
      throw new IllegalArgumentException("请提供有效的环境 ID 和函数名");
    }
    JsonObject body = new JsonObject();
    body.addProperty("funcname", funcName);
    body.addProperty("env", env);
    String response = postWithAccessTokenKey(API_GET_TRIGGERS, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbScfTriggersResult.class);
  }

  @Override
  public WxOpenTcbBatchUpdateTriggersResult batchUpdateTriggers(String funcName, List<String> envs,
                                                                List<WxOpenTcbScfTrigger> triggers)
    throws WxErrorException {
    return batchUpdateTriggers(WxOpenTcbBatchUpdateTriggersRequest.builder()
      .funcName(funcName)
      .envs(envs)
      .triggers(triggers)
      .build());
  }

  @Override
  public WxOpenTcbBatchUpdateTriggersResult batchUpdateTriggers(WxOpenTcbBatchUpdateTriggersRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getFuncName())
      || request.getEnvs() == null || request.getEnvs().isEmpty()
      || request.getEnvs().stream().anyMatch(StringUtils::isBlank)
      || request.getTriggers() == null) {
      throw new IllegalArgumentException("请提供有效的函数名、非空环境列表和触发器列表");
    }
    for (WxOpenTcbScfTrigger trigger : request.getTriggers()) {
      if (trigger == null || StringUtils.isBlank(trigger.getTriggerName())
        || StringUtils.isBlank(trigger.getConfig()) || StringUtils.isBlank(trigger.getType())) {
        throw new IllegalArgumentException("每个触发器项均须包含 triggerName、config 和 type");
      }
    }
    String response = postWithAccessTokenKey(API_BATCH_UPDATE_TRIGGERS,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbBatchUpdateTriggersResult.class);
  }

  @Override
  public WxOpenTcbBatchUploadScfCodeResult batchUploadScfCode(String functionName, List<String> envs, String zipFile)
    throws WxErrorException {
    return batchUploadScfCode(WxOpenTcbBatchUploadScfCodeRequest.builder()
      .functionName(functionName)
      .envs(envs)
      .zipFile(zipFile)
      .build());
  }

  @Override
  public WxOpenTcbBatchUploadScfCodeResult batchUploadScfCode(WxOpenTcbBatchUploadScfCodeRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getFunctionName())
      || StringUtils.isBlank(request.getZipFile())
      || request.getEnvs() == null || request.getEnvs().isEmpty()
      || request.getEnvs().stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请提供有效的函数名、非空环境列表和 zipFile");
    }
    String response = postSensitiveWithAccessTokenKey(API_BATCH_UPLOAD_SCF_CODE,
      WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbBatchUploadScfCodeResult.class);
  }

  @Override
  public WxOpenTcbInvokeCloudFunctionResult invokeCloudFunction(String env, String name, String reqData)
    throws WxErrorException {
    if (StringUtils.isBlank(env) || StringUtils.isBlank(name) || StringUtils.isBlank(reqData)) {
      throw new IllegalArgumentException("请提供有效的环境 ID、云函数名与请求参数 JSON 字符串");
    }
    JsonObject body = new JsonObject();
    body.addProperty("env", env);
    body.addProperty("name", name);
    body.addProperty("req_data", reqData);
    String response = postSensitiveWithAccessTokenKey(API_INVOKE_CLOUD_FUNCTION, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenTcbInvokeCloudFunctionResult.class);
  }

  private String postSensitiveWithAccessTokenKey(String url, String postData) throws WxErrorException {
    try {
      return postWithAccessTokenKey(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postWithAccessTokenKey(String url, String postData) throws WxErrorException {
    return wxOpenComponentService.post(url, postData, "access_token");
  }
}
