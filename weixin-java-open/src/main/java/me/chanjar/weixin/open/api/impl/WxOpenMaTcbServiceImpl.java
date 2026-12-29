package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaTcbService;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 微信开放平台代授权小程序云开发接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenMaTcbServiceImpl implements WxOpenMaTcbService {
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
}
