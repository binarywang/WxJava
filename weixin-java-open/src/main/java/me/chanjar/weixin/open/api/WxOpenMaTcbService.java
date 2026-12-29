package me.chanjar.weixin.open.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.bean.tcb.WxOpenMaTcbUseCloudAccessTokenResult;

import java.util.List;

/**
 * 微信开放平台代授权小程序云开发接口（使用 {@code authorizer_access_token} 调用）.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public interface WxOpenMaTcbService {

  /**
   * 管理微信令牌权限接口地址.
   */
  String API_USE_CLOUD_ACCESS_TOKEN = "https://api.weixin.qq.com/tcb/usecloudaccesstoken";

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_setcloudaccesstoken.html">查询微信令牌（cloudbase_access_token）使用权限配置</a>。
   * <p>对应 {@code action="get"}，使用授权小程序 {@code authorizer_access_token} 调用。</p>
   *
   * @param env 云开发环境 ID
   * @return 当前环境的开关状态、API 白名单与版本号
   * @throws IllegalArgumentException env 为空白时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbUseCloudAccessTokenResult getCloudAccessTokenConfig(String env) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/env-mgnt/api_setcloudaccesstoken.html">设置微信令牌（cloudbase_access_token）使用权限配置</a>。
   * <p>对应 {@code action="set"}，使用授权小程序 {@code authorizer_access_token} 调用。</p>
   *
   * @param env          云开发环境 ID
   * @param open         true 表示开启，false 表示关闭
   * @param apiWhitelist API 白名单列表（例如 {@code ["/*"]}）
   * @param version      配置版本号
   * @return 设置结果
   * @throws IllegalArgumentException 参数不合法时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  WxOpenMaTcbUseCloudAccessTokenResult setCloudAccessTokenConfig(String env, boolean open, List<String> apiWhitelist,
                                                                 Long version) throws WxErrorException;
}
