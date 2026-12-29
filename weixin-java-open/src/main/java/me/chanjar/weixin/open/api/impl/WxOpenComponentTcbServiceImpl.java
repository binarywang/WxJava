package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenComponentTcbService;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvRequest;
import me.chanjar.weixin.open.bean.tcb.ShareCloudBaseEnvResponse;
import me.chanjar.weixin.open.bean.tcbComponent.WxOpenCreateTcbEnvResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信开放平台第三方平台批量代云开发与微信云托管批处理接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@AllArgsConstructor
public class WxOpenComponentTcbServiceImpl implements WxOpenComponentTcbService {
  private final WxOpenComponentService wxOpenComponentService;

  @Override
  public WxOpenCreateTcbEnvResult createEnv(String alias) throws WxErrorException {
    return createEnv(alias, null);
  }

  @Override
  public WxOpenCreateTcbEnvResult createEnv(String alias, String envType) throws WxErrorException {
    if (StringUtils.isBlank(alias)) {
      throw new IllegalArgumentException("请提供有效的环境别名 alias");
    }
    JsonObject body = new JsonObject();
    body.addProperty("alias", alias);
    if (StringUtils.isNotBlank(envType)) {
      body.addProperty("EnvType", envType);
    }
    String response = postWithAccessTokenKey(API_CREATE_ENV, body.toString());
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenCreateTcbEnvResult.class);
  }

  @Override
  public ShareCloudBaseEnvResponse batchUnshareEnv(ShareCloudBaseEnvRequest request) throws WxErrorException {
    if (request == null || request.getSourceType() == null
      || request.getData() == null || request.getData().isEmpty()) {
      throw new IllegalArgumentException("请提供有效的解除环境共享请求参数");
    }
    for (ShareCloudBaseEnvRequest.DataDTO item : request.getData()) {
      if (item == null || StringUtils.isBlank(item.getEnv())
        || item.getAppids() == null || item.getAppids().isEmpty()
        || item.getAppids().stream().anyMatch(StringUtils::isBlank)) {
        throw new IllegalArgumentException("每项环境共享解除参数均须包含有效的 env 和非空的 appids");
      }
    }
    String response = postWithAccessTokenKey(API_BATCH_UNSHARE_ENV, WxOpenGsonBuilder.create().toJson(request));
    return WxOpenGsonBuilder.create().fromJson(response, ShareCloudBaseEnvResponse.class);
  }

  private String postWithAccessTokenKey(String url, String postData) throws WxErrorException {
    return wxOpenComponentService.post(url, postData, "access_token");
  }
}
