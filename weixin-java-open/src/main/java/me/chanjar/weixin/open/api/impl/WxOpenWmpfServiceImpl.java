package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.WxOpenWmpfService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.wmpf.WxOpenWmpfAddDeviceRequest;
import me.chanjar.weixin.open.bean.wmpf.WxOpenWmpfPushAppMsgRequest;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * 微信开放平台小程序硬件框架（WMPF）后台接口默认实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxOpenWmpfServiceImpl extends BaseWxOpenAppServiceImpl implements WxOpenWmpfService {

  private static final int MAX_PUSH_MSG_BYTES = 5 * 1024;

  /**
   * 构造仅使用外部传入普通 {@code access_token} 调用的服务实例.
   *
   * @param wxOpenService 微信开放平台基础服务
   */
  public WxOpenWmpfServiceImpl(WxOpenService wxOpenService) {
    super(wxOpenService);
  }

  /**
   * 构造支持自动获取与缓存刷新普通 {@code access_token} 的服务实例.
   *
   * @param appId         移动应用（LauncherAPP）或小程序 AppID
   * @param appSecret     对应 AppSecret
   * @param wxOpenService 微信开放平台基础服务
   */
  public WxOpenWmpfServiceImpl(String appId, String appSecret, WxOpenService wxOpenService) {
    super(appId, appSecret, wxOpenService);
  }

  @Override
  public WxOpenResult addDevice(WxOpenWmpfAddDeviceRequest request) throws WxErrorException {
    validateAddDeviceRequest(request);
    try {
      String response = postWithToken(API_RUNTIME_ADD_DEVICE, WxOpenGsonBuilder.create().toJson(request));
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenResult addDevice(String accessToken, WxOpenWmpfAddDeviceRequest request) throws WxErrorException {
    validateAddDeviceRequest(request);
    try {
      String response = postWithAccessToken(API_RUNTIME_ADD_DEVICE, accessToken,
        WxOpenGsonBuilder.create().toJson(request));
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void validateAddDeviceRequest(WxOpenWmpfAddDeviceRequest request) {
    if (request == null || request.getProductId() == null || StringUtils.isBlank(request.getModelName())
      || request.getDeviceIdList() == null || request.getDeviceIdList().isEmpty()
      || request.getDeviceIdList().stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请提供有效的 productId、modelName 和非空的 deviceIdList");
    }
  }

  @Override
  public WxOpenResult pushAppMsg(WxOpenWmpfPushAppMsgRequest request) throws WxErrorException {
    validatePushAppMsgRequest(request);
    try {
      String response = postWithToken(API_RUNTIME_PUSH_APP_MSG, WxOpenGsonBuilder.create().toJson(request));
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenResult pushAppMsg(String msg, String pushToken) throws WxErrorException {
    return pushAppMsg(WxOpenWmpfPushAppMsgRequest.builder().msg(msg).pushToken(pushToken).build());
  }

  @Override
  public WxOpenResult pushAppMsg(String accessToken, WxOpenWmpfPushAppMsgRequest request) throws WxErrorException {
    validatePushAppMsgRequest(request);
    try {
      String response = postWithAccessToken(API_RUNTIME_PUSH_APP_MSG, accessToken,
        WxOpenGsonBuilder.create().toJson(request));
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void validatePushAppMsgRequest(WxOpenWmpfPushAppMsgRequest request) {
    if (request == null || StringUtils.isBlank(request.getMsg()) || StringUtils.isBlank(request.getPushToken())) {
      throw new IllegalArgumentException("请提供有效的推送消息内容和 pushToken");
    }
    if (request.getMsg().getBytes(StandardCharsets.UTF_8).length > MAX_PUSH_MSG_BYTES) {
      throw new IllegalArgumentException("推送消息内容大小不能超过 5 KB");
    }
  }
}
