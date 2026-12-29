package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.wmpf.WxOpenWmpfAddDeviceRequest;
import me.chanjar.weixin.open.bean.wmpf.WxOpenWmpfPushAppMsgRequest;

/**
 * 微信开放平台小程序硬件框架（WMPF）后台服务端接口.
 * <p>注意：此类接口不支持第三方平台 {@code component_access_token} 或 {@code authorizer_access_token} 调用，
 * 须使用移动应用（LauncherAPP）AppID（部分接口亦支持小程序 AppID）的普通 {@code access_token} 调用。</p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenWmpfService {

  /**
   * 注册设备 ID 接口地址.
   */
  String API_RUNTIME_ADD_DEVICE = "https://api.weixin.qq.com/wxa/business/runtime/adddevice";

  /**
   * 向 WMPF 推送消息接口地址.
   */
  String API_RUNTIME_PUSH_APP_MSG = "https://api.weixin.qq.com/wxa/business/runtime/pushappmsg";

  /**
   * 获取当前移动应用/小程序的普通 {@code access_token}（未过期时优先返回缓存）.
   *
   * @return 普通 access_token
   * @throws IllegalStateException 未配置应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException      微信接口调用失败
   */
  String getAccessToken() throws WxErrorException;

  /**
   * 获取当前移动应用/小程序的普通 {@code access_token}.
   *
   * @param forceRefresh 是否强制刷新
   * @return 普通 access_token
   * @throws IllegalStateException 未配置应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException      微信接口调用失败
   */
  String getAccessToken(boolean forceRefresh) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Miniprogram_Frame/api/backend/addDevice.html">注册设备 ID</a>。
   * <p>使用当前实例管理的移动应用（LauncherAPP）普通 {@code access_token} 调用，不支持第三方平台调用。</p>
   *
   * @param request 设备注册请求参数（包含 {@code product_id}、{@code device_id_list}、{@code model_name}）
   * @return 微信操作结果
   * @throws IllegalArgumentException 请求参数不合法时抛出
   * @throws IllegalStateException    未配置移动应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult addDevice(WxOpenWmpfAddDeviceRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Miniprogram_Frame/api/backend/addDevice.html">注册设备 ID</a>。
   * <p>适用于由外部中控服务统一传入移动应用（LauncherAPP）普通 {@code access_token} 的场景，不支持第三方平台调用。</p>
   *
   * @param accessToken 移动应用（LauncherAPP）普通 {@code access_token}
   * @param request     设备注册请求参数
   * @return 微信操作结果
   * @throws IllegalArgumentException accessToken 或请求参数不合法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult addDevice(String accessToken, WxOpenWmpfAddDeviceRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Miniprogram_Frame/api/backend/pushAppMsg.html">向 WMPF 推送消息</a>。
   * <p>使用当前实例管理的移动应用（LauncherAPP）或小程序普通 {@code access_token} 调用，不支持第三方平台调用。</p>
   *
   * @param request 推送消息请求参数（包含不超过 5 KB 的 {@code msg} 与 {@code push_token}）
   * @return 微信操作结果
   * @throws IllegalArgumentException 请求参数不合法或消息超过 5 KB 时抛出
   * @throws IllegalStateException    未配置应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult pushAppMsg(WxOpenWmpfPushAppMsgRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Miniprogram_Frame/api/backend/pushAppMsg.html">向 WMPF 推送消息</a>。
   * <p>使用当前实例管理的移动应用（LauncherAPP）或小程序普通 {@code access_token} 调用，不支持第三方平台调用。</p>
   *
   * @param msg       推送消息内容，大小不超过 5 KB
   * @param pushToken 从 WMPF 获取的 pushToken
   * @return 微信操作结果
   * @throws IllegalArgumentException 参数不合法或消息超过 5 KB 时抛出
   * @throws IllegalStateException    未配置应用 AppID 和 AppSecret 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult pushAppMsg(String msg, String pushToken) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/Miniprogram_Frame/api/backend/pushAppMsg.html">向 WMPF 推送消息</a>。
   * <p>适用于由外部中控服务统一传入移动应用（LauncherAPP）或小程序普通 {@code access_token} 的场景，不支持第三方平台调用。</p>
   *
   * @param accessToken 移动应用（LauncherAPP）或小程序普通 {@code access_token}
   * @param request     推送消息请求参数
   * @return 微信操作结果
   * @throws IllegalArgumentException accessToken 或请求参数不合法或消息超过 5 KB 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenResult pushAppMsg(String accessToken, WxOpenWmpfPushAppMsgRequest request) throws WxErrorException;
}
