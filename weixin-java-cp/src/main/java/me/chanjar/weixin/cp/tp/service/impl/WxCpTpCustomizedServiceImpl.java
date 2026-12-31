package me.chanjar.weixin.cp.tp.service.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAppMigrateFlagResp;
import me.chanjar.weixin.cp.bean.WxCpTpCustomizedAppDetail;
import me.chanjar.weixin.cp.bean.WxCpTpTemplateList;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.tp.service.WxCpTpCustomizedService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_APP_MIGRATE_FLAG;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_CUSTOMIZED_APP_DETAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_TEMPLATE_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.SET_APP_MIGRATE_FLAG;

/**
 * 企业微信第三方应用 - 代开发相关接口实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2026-01-14
 */
@RequiredArgsConstructor
public class WxCpTpCustomizedServiceImpl implements WxCpTpCustomizedService {

  private final WxCpTpService mainService;

  @Override
  public WxCpTpTemplateList getTemplateList() throws WxErrorException {
    String responseText = this.mainService.get(getWxCpTpConfigStorage().getApiUrl(GET_TEMPLATE_LIST)
      + getProviderAccessToken(), null, true);
    return WxCpTpTemplateList.fromJson(responseText);
  }

  @Override
  public WxCpTpCustomizedAppDetail getCustomizedAppDetail(String authCorpId, Integer agentId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("auth_corpid", authCorpId);
    if (agentId != null) {
      jsonObject.addProperty("agentid", agentId);
    }
    String responseText = this.mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_CUSTOMIZED_APP_DETAIL)
      + getProviderAccessToken(), jsonObject.toString(), true);
    return WxCpTpCustomizedAppDetail.fromJson(responseText);
  }

  @Override
  public WxCpBaseResp setAppMigrateFlag(String authCorpId, Integer appMigrateType) throws WxErrorException {
    String responseText = postAppMigrateRequest(SET_APP_MIGRATE_FLAG, authCorpId, appMigrateType);
    return WxCpBaseResp.fromJson(responseText);
  }

  @Override
  public WxCpTpAppMigrateFlagResp getAppMigrateFlag(String authCorpId, Integer appMigrateType)
    throws WxErrorException {
    String responseText = postAppMigrateRequest(GET_APP_MIGRATE_FLAG, authCorpId, appMigrateType);
    return WxCpTpAppMigrateFlagResp.fromJson(responseText);
  }

  private String postAppMigrateRequest(String path, String authCorpId, Integer appMigrateType)
    throws WxErrorException {
    if (StringUtils.isBlank(authCorpId) || appMigrateType == null || appMigrateType <= 0) {
      throw new IllegalArgumentException("authCorpId 不能为空且 appMigrateType 必须为正整数");
    }
    WxCpTpConfigStorage storage = getWxCpTpConfigStorage();
    String accessToken = storage.getAccessToken(authCorpId);
    if (StringUtils.isBlank(accessToken)) {
      throw new WxErrorException("授权企业 access_token 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("app_migrate_type", appMigrateType);
    String url = storage.getApiUrl(path) + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(accessToken);
    return executeSensitive(() -> this.mainService.post(url, jsonObject.toString(), true));
  }

  @FunctionalInterface
  private interface SensitiveAction<T> {
    T run() throws WxErrorException;
  }

  private <T> T executeSensitive(SensitiveAction<T> action) throws WxErrorException {
    try {
      return action.run();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  /**
   * 获取provider_access_token参数
   *
   * @return provider_access_token参数
   * @throws WxErrorException 微信错误异常
   */
  private String getProviderAccessToken() throws WxErrorException {
    return "?provider_access_token=" + mainService.getWxCpProviderToken();
  }

  /**
   * 获取tp参数配置
   *
   * @return config
   */
  private WxCpTpConfigStorage getWxCpTpConfigStorage() {
    return mainService.getWxCpTpConfigStorage();
  }

}
