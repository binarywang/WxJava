package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaPluginApplicationListResult;
import cn.binarywang.wx.miniapp.bean.WxMaPluginListResult;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序插件管理 API
 * <p>
 * 详情请见：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/plugin-management/pluginManager.applyPlugin.html
 * 或者：https://developers.weixin.qq.com/doc/oplatform/Third-party_Platforms/Mini_Programs/Plug-ins_Management.html
 *
 * @author ArBing
 */
public interface WxMaPluginService {

  /**
   * 向插件开发者发起使用插件的申请
   *
   * @param pluginAppId 插件 appId
   * @param reason      申请使用理由
   * @throws WxErrorException 异常
   */
  void applyPlugin(String pluginAppId, String reason) throws WxErrorException;

  /**
   * 查询已添加的插件
   *
   * @return plugin list
   * @throws WxErrorException the wx error exception
   */
  WxMaPluginListResult getPluginList() throws WxErrorException;

  /**
   * 删除已添加的插件
   *
   * @param pluginAppId 插件 appId
   * @throws WxErrorException the wx error exception
   */
  void unbindPlugin(String pluginAppId) throws WxErrorException;

  /**
   * 快速更新插件版本号(第三方平台代小程序管理插件)
   *
   * @param pluginAppId 插件 appid
   * @param userVersion 升级至版本号，要求此插件版本支持快速更新
   * @throws WxErrorException the wx error exception
   */
  void updatePlugin(String pluginAppId, String userVersion) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/plugin-management/api_managepluginapplication.html">开发者分页查询插件使用方</a>。
   *
   * @param page 页码，从 1 开始
   * @param num 每页记录数
   * @return 使用方信息及其申请记录
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaPluginApplicationListResult getPluginApplicationList(int page, int num) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持开发者分页查询插件使用方");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/plugin-management/api_managepluginapplication.html">开发者同意插件使用申请</a>。
   *
   * @param appId 插件使用方的 appid
   * @throws WxErrorException 微信接口调用失败
   */
  default void approvePluginApplication(String appId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持开发者同意插件使用申请");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/plugin-management/api_managepluginapplication.html">开发者拒绝插件使用申请</a>。
   *
   * @param appId 插件使用方的 appid
   * @param reason 拒绝理由
   * @throws WxErrorException 微信接口调用失败
   */
  default void rejectPluginApplication(String appId, String reason) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持开发者拒绝插件使用申请");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/plugin-management/api_managepluginapplication.html">开发者删除已拒绝的插件申请者</a>。
   *
   * @param appId 插件使用方的 appid
   * @throws WxErrorException 微信接口调用失败
   */
  default void deleteRejectedPluginApplication(String appId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持开发者删除已拒绝的插件申请者");
  }
}
