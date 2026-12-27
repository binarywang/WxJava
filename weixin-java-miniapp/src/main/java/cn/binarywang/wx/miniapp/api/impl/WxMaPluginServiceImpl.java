package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaPluginService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.WxMaPluginApplicationListResult;
import cn.binarywang.wx.miniapp.bean.WxMaPluginListResult;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

import java.util.Map;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Plugin.DEV_PLUGIN_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Plugin.PLUGIN_URL;

@AllArgsConstructor
public class WxMaPluginServiceImpl implements WxMaPluginService {
  private final WxMaService service;

  @Override
  public void applyPlugin(String pluginAppId, String reason) throws WxErrorException {
    Map<String, String> params = ImmutableMap.of("action", "apply",
      "plugin_appid", pluginAppId,
      "reason", reason);

    this.service.post(PLUGIN_URL, WxMaGsonBuilder.create().toJson(params));
  }

  @Override
  public WxMaPluginListResult getPluginList() throws WxErrorException {
    Map<String, String> params = ImmutableMap.of("action", "list");

    String responseContent = this.service.post(PLUGIN_URL, WxMaGsonBuilder.create().toJson(params));
    return WxMaPluginListResult.fromJson(responseContent);
  }

  @Override
  public void unbindPlugin(String pluginAppId) throws WxErrorException {
    Map<String, String> params = ImmutableMap.of("action", "unbind", "plugin_appid", pluginAppId);
    this.service.post(PLUGIN_URL, WxMaGsonBuilder.create().toJson(params));
  }

  @Override
  public void updatePlugin(String pluginAppId, String userVersion) throws WxErrorException {
    Map<String, String> params = ImmutableMap.of("action", "update",
      "plugin_appid", pluginAppId,
      "user_version", userVersion);

    this.service.post(PLUGIN_URL, WxMaGsonBuilder.create().toJson(params));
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
