package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpAgentService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpAgent;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAdmin;
import me.chanjar.weixin.cp.bean.WxCpTpAppMigrateFlagResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Agent.*;


/**
 * <pre>
 *  管理企业号应用
 *  Created by huansinho on 2018/4/13.
 * </pre>
 *
 * @author <a href="https://github.com/huansinho">huansinho</a>
 */
@RequiredArgsConstructor
public class WxCpAgentServiceImpl implements WxCpAgentService {


  private final WxCpService mainService;

  @Override
  public WxCpAgent get(Long agentId) throws WxErrorException {
    if (agentId == null) {
      throw new IllegalArgumentException("缺少agentid参数");
    }

    final String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(AGENT_GET), agentId);
    try {
      return WxCpAgent.fromJson(this.mainService.get(url, null));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void set(WxCpAgent agentInfo) throws WxErrorException {
    if (agentInfo == null) {
      throw new IllegalArgumentException("agentInfo不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(AGENT_SET);
    String responseContent = this.mainService.post(url, agentInfo.toJson());
    JsonObject jsonObject = GsonParser.parse(responseContent);
    if (jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(responseContent, WxType.CP));
    }
  }

  @Override
  public List<WxCpAgent> list() throws WxErrorException {
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(AGENT_LIST);
    try {
      String responseContent = this.mainService.get(url, null);
      JsonObject jsonObject = GsonParser.parse(responseContent);
      if (jsonObject.get(WxConsts.ERR_CODE) != null
        && !jsonObject.get(WxConsts.ERR_CODE).isJsonNull()
        && jsonObject.get(WxConsts.ERR_CODE).getAsInt() != 0) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.CP));
      }
      if (jsonObject.get("agentlist") == null || jsonObject.get("agentlist").isJsonNull()) {
        return java.util.Collections.emptyList();
      }
      return WxCpGsonBuilder.create().fromJson(jsonObject.get("agentlist").toString(), new TypeToken<List<WxCpAgent>>() {
      }.getType());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpTpAdmin getAdminList(Long agentId) throws WxErrorException {
    if (agentId == null) {
      throw new IllegalArgumentException("缺少agentid参数");
    }

    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("agentid", agentId);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(AGENT_GET_ADMIN_LIST);
    String responseContent = this.mainService.post(url, jsonObject.toString());
    JsonObject respObj = GsonParser.parse(responseContent);
    if (respObj.get(WxConsts.ERR_CODE).getAsInt() != 0) {
      throw new WxErrorException(WxError.fromJson(responseContent, WxType.CP));
    }
    return WxCpTpAdmin.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp setAppMigrateFlag(Integer appMigrateType) throws WxErrorException {
    return WxCpBaseResp.fromJson(postAppMigrateFlag(SET_APP_MIGRATE_FLAG, appMigrateType));
  }

  @Override
  public WxCpTpAppMigrateFlagResp getAppMigrateFlag(Integer appMigrateType) throws WxErrorException {
    return WxCpTpAppMigrateFlagResp.fromJson(postAppMigrateFlag(GET_APP_MIGRATE_FLAG, appMigrateType));
  }

  private String postAppMigrateFlag(String path, Integer appMigrateType) throws WxErrorException {
    if (appMigrateType == null || appMigrateType <= 0) {
      throw new IllegalArgumentException("appMigrateType 必须为正整数");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("app_migrate_type", appMigrateType);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(path);
    try {
      return this.mainService.post(url, jsonObject.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

}
