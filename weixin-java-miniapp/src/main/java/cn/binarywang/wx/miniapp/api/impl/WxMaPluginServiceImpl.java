package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaPluginService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.WxMaPluginApplicationListResult;
import cn.binarywang.wx.miniapp.bean.WxMaPluginListResult;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Plugin.DEV_PLUGIN_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Plugin.PLUGIN_URL;

@AllArgsConstructor
public class WxMaPluginServiceImpl implements WxMaPluginService {
  private final WxMaService service;

  @Override
  public void applyPlugin(String pluginAppId, String reason) throws WxErrorException {
    if (StringUtils.isBlank(pluginAppId)) {
      throw new WxErrorException("pluginAppId cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("action", "apply");
    params.addProperty("plugin_appid", pluginAppId);
    if (reason != null) {
      params.addProperty("reason", reason);
    }

    try {
      this.service.post(PLUGIN_URL, params.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaPluginListResult getPluginList() throws WxErrorException {
    JsonObject params = new JsonObject();
    params.addProperty("action", "list");

    try {
      String responseContent = this.service.post(PLUGIN_URL, params.toString());
      return WxMaPluginListResult.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void unbindPlugin(String pluginAppId) throws WxErrorException {
    if (StringUtils.isBlank(pluginAppId)) {
      throw new WxErrorException("pluginAppId cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("action", "unbind");
    params.addProperty("plugin_appid", pluginAppId);
    try {
      this.service.post(PLUGIN_URL, params.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void updatePlugin(String pluginAppId, String userVersion) throws WxErrorException {
    if (StringUtils.isAnyBlank(pluginAppId, userVersion)) {
      throw new WxErrorException("pluginAppId and userVersion cannot be blank");
    }
    JsonObject params = new JsonObject();
    params.addProperty("action", "update");
    params.addProperty("plugin_appid", pluginAppId);
    params.addProperty("user_version", userVersion);

    try {
      this.service.post(PLUGIN_URL, params.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaPluginApplicationListResult getPluginApplicationList(int page, int num) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("action", "dev_apply_list");
    request.addProperty("page", page);
    request.addProperty("num", num);
    return WxMaSensitiveRequest.post(service, DEV_PLUGIN_URL, request, WxMaPluginApplicationListResult.class);
  }

  @Override
  public void approvePluginApplication(String appId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("action", "dev_agree");
    request.addProperty("appid", appId);
    WxMaSensitiveRequest.post(service, DEV_PLUGIN_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public void rejectPluginApplication(String appId, String reason) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("action", "dev_refuse");
    request.addProperty("appid", appId);
    request.addProperty("reason", reason);
    WxMaSensitiveRequest.post(service, DEV_PLUGIN_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public void deleteRejectedPluginApplication(String appId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("action", "dev_delete");
    request.addProperty("appid", appId);
    WxMaSensitiveRequest.post(service, DEV_PLUGIN_URL, request, WxMaBaseResponse.class);
  }
}
