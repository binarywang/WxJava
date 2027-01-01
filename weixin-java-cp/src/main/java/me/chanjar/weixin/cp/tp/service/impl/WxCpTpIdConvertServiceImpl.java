package me.chanjar.weixin.cp.tp.service.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpChatIdConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpConvertTmpExternalUserIdResult;
import me.chanjar.weixin.cp.bean.WxCpTpMassCallTicketResp;
import me.chanjar.weixin.cp.bean.WxCpTpOpenKfIdConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpOpenidMigrationResp;
import me.chanjar.weixin.cp.bean.WxCpTpTagIdListConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpUnionidToExternalUseridResult;
import me.chanjar.weixin.cp.bean.external.WxCpNewExternalUserIdList;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpIdConvertService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;

import java.util.List;


/**
 * @author cocoa
 */
@RequiredArgsConstructor
public class WxCpTpIdConvertServiceImpl implements WxCpTpIdConvertService {
  private final WxCpTpService mainService;

  @Override
  public WxCpTpUnionidToExternalUseridResult unionidToExternalUserid(String cropId, String unionid, String openid, Integer subjectType) throws WxErrorException {
    if (StringUtils.isBlank(unionid) || StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("unionid 和 openid 不能为空");
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.UNION_ID_TO_EXTERNAL_USER_ID, cropId);
    JsonObject json = new JsonObject();
    json.addProperty("unionid", unionid);
    json.addProperty("openid", openid);
    if (subjectType != null) {
      json.addProperty("subject_type", subjectType);
    }
    return executeSensitive(() -> {
      String responseContent = this.mainService.post(url, json.toString(), true);
      return WxCpTpUnionidToExternalUseridResult.fromJson(responseContent);
    });
  }

  @Override
  public WxCpTpTagIdListConvertResult externalTagId(String corpId, String... externalTagIdList) throws WxErrorException {
    if (externalTagIdList == null || externalTagIdList.length == 0) {
      throw new IllegalArgumentException("externalTagIdList 不能为空");
    }
    if (externalTagIdList.length > 1000) {
      throw new IllegalArgumentException("externalTagIdList 每次最多转换1000个");
    }
    JsonArray jsonArray = new JsonArray();
    for (String tagId : externalTagIdList) {
      if (StringUtils.isBlank(tagId)) {
        throw new IllegalArgumentException("externalTagIdList 中不能包含空标签ID");
      }
      jsonArray.add(new JsonPrimitive(tagId));
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.EXTERNAL_TAG_ID, corpId);
    JsonObject jsonObject = new JsonObject();
    jsonObject.add("external_tagid_list", jsonArray);
    return executeSensitive(() -> {
      String responseContent = this.mainService.post(url, jsonObject.toString(), true);
      return WxCpTpTagIdListConvertResult.fromJson(responseContent);
    });
  }

  @Override
  public WxCpTpOpenKfIdConvertResult ConvertOpenKfId(String corpId, String... openKfIdList) throws WxErrorException {
    if (openKfIdList == null || openKfIdList.length == 0) {
      throw new IllegalArgumentException("openKfIdList 不能为空");
    }
    if (openKfIdList.length > 1000) {
      throw new IllegalArgumentException("openKfIdList 每次最多转换1000个");
    }
    JsonArray jsonArray = new JsonArray();
    for (String kfId : openKfIdList) {
      if (StringUtils.isBlank(kfId)) {
        throw new IllegalArgumentException("openKfIdList 中不能包含空客服ID");
      }
      jsonArray.add(new JsonPrimitive(kfId));
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.OPEN_KF_ID, corpId);
    JsonObject jsonObject = new JsonObject();
    jsonObject.add("open_kfid_list", jsonArray);
    return executeSensitive(() -> {
      String responseContent = this.mainService.post(url, jsonObject.toString(), true);
      return WxCpTpOpenKfIdConvertResult.fromJson(responseContent);
    });
  }

  @Override
  public WxCpTpConvertTmpExternalUserIdResult convertTmpExternalUserId(String corpId, int businessType, int userType, String... tmpExternalUserIdList) throws WxErrorException {
    if (tmpExternalUserIdList == null || tmpExternalUserIdList.length == 0) {
      throw new IllegalArgumentException("tmpExternalUserIdList 不能为空");
    }
    JsonArray jsonArray = new JsonArray();
    for (String userId : tmpExternalUserIdList) {
      if (StringUtils.isBlank(userId)) {
        throw new IllegalArgumentException("tmpExternalUserIdList 中不能包含空用户ID");
      }
      jsonArray.add(new JsonPrimitive(userId));
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.CONVERT_TMP_EXTERNAL_USER_ID, corpId);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("business_type", businessType);
    jsonObject.addProperty("user_type", userType);
    jsonObject.add("tmp_external_userid_list", jsonArray);
    return executeSensitive(() -> {
      String responseContent = mainService.post(url, jsonObject.toString(), true);
      return WxCpTpConvertTmpExternalUserIdResult.fromJson(responseContent);
    });
  }

  private String buildCorpUrl(String path, String corpId) throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    WxCpTpConfigStorage storage = mainService.getWxCpTpConfigStorage();
    String accessToken = storage.getAccessToken(corpId);
    if (StringUtils.isBlank(accessToken)) {
      throw new WxErrorException("授权企业 access_token 不能为空");
    }
    return storage.getApiUrl(path) + "?access_token=" + SensitiveRequestUtils.encodeQueryValue(accessToken);
  }

  private String buildProviderUrl(String path) throws WxErrorException {
    String token = mainService.getWxCpProviderToken();
    if (StringUtils.isBlank(token)) {
      throw new WxErrorException("服务商 provider_access_token 不能为空");
    }
    return mainService.getWxCpTpConfigStorage().getApiUrl(path)
      + "?provider_access_token=" + SensitiveRequestUtils.encodeQueryValue(token);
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

  @Override
  public WxCpTpMassCallTicketResp applyMassCallTicket(String corpId) throws WxErrorException {
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.APPLY_MASS_CALL_TICKET, corpId);
    return executeSensitive(() -> {
      String responseContent = mainService.get(url, null, true);
      return WxCpTpMassCallTicketResp.fromJson(responseContent);
    });
  }

  @Override
  public WxCpTpUnionidToExternalUseridResult unionidToExternalUserid(String corpId, String unionid, String openid,
                                                                       Integer subjectType, String massCallTicket) throws WxErrorException {
    if (StringUtils.isBlank(unionid) || StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("unionid 和 openid 不能为空");
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.UNION_ID_TO_EXTERNAL_USER_ID, corpId);
    return executeSensitive(() -> {
      JsonObject json = new JsonObject();
      json.addProperty("unionid", unionid);
      json.addProperty("openid", openid);
      if (subjectType != null) {
        json.addProperty("subject_type", subjectType);
      }
      if (StringUtils.isNotBlank(massCallTicket)) {
        json.addProperty("mass_call_ticket", massCallTicket);
      }
      String responseContent = this.mainService.post(url, json.toString(), true);
      return WxCpTpUnionidToExternalUseridResult.fromJson(responseContent);
    });
  }

  @Override
  public WxCpBaseResp finishExternalUseridMigration(String corpId) throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    JsonObject json = new JsonObject();
    json.addProperty("corpid", corpId);
    String responseContent = mainService.post(buildProviderUrl(WxCpApiPathConsts.IdConvert.FINISH_EXTERNAL_USERID_MIGRATION),
      json.toString(), true);
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpTpOpenidMigrationResp getOpenidMigration(String corpId) throws WxErrorException {
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.GET_OPENID_MIGRATION, corpId);
    String responseContent = mainService.post(url, "{}", true);
    return WxCpTpOpenidMigrationResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp finishOpenidMigration(String corpId, List<Integer> openidTypes) throws WxErrorException {
    return finishOpenidMigration(corpId, null, openidTypes);
  }

  @Override
  public WxCpBaseResp finishOpenidMigration(String corpId, Integer agentId, List<Integer> openidTypes)
    throws WxErrorException {
    if (StringUtils.isBlank(corpId) || openidTypes == null || openidTypes.isEmpty()) {
      throw new IllegalArgumentException("corpId 和 openidTypes 不能为空");
    }
    if (agentId != null && agentId <= 0) {
      throw new IllegalArgumentException("agentId 必须为正整数");
    }
    JsonObject json = new JsonObject();
    json.addProperty("corpid", corpId);
    if (agentId != null) {
      json.addProperty("agentid", agentId);
    }
    JsonArray array = new JsonArray();
    for (Integer type : openidTypes) {
      if (type == null || type <= 0) {
        throw new IllegalArgumentException("openidTypes 不能包含空值或非正整数");
      }
      array.add(new JsonPrimitive(type));
    }
    json.add("openid_type", array);
    String url = buildProviderUrl(WxCpApiPathConsts.IdConvert.FINISH_OPENID_MIGRATION);
    return executeSensitive(() -> {
      String responseContent = mainService.post(url, json.toString(), true);
      return WxCpBaseResp.fromJson(responseContent);
    });
  }

  @Override
  public WxCpBaseResp applyToUpgradeChatId(String corpId, Long upgradeTime) throws WxErrorException {
    if (upgradeTime == null || upgradeTime <= 0) {
      throw new IllegalArgumentException("upgradeTime 不能为空且必须为正整数时间戳");
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.APPLY_TO_UPGRADE_CHAT_ID, corpId);
    return executeSensitive(() -> {
      JsonObject json = new JsonObject();
      json.addProperty("upgrade_time", upgradeTime);
      String responseContent = mainService.post(url, json.toString(), true);
      return WxCpBaseResp.fromJson(responseContent);
    });
  }

  @Override
  public WxCpTpChatIdConvertResult convertChatId(String corpId, List<String> chatIdList) throws WxErrorException {
    if (chatIdList == null || chatIdList.isEmpty() || chatIdList.size() > 100
      || chatIdList.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("chatIdList 不能为空，元素不能为空白且最多100个");
    }
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.CHAT_ID, corpId);
    return executeSensitive(() -> {
      JsonObject json = new JsonObject();
      JsonArray array = new JsonArray();
      for (String chatId : chatIdList) {
        array.add(new JsonPrimitive(chatId));
      }
      json.add("chat_id_list", array);
      String responseContent = mainService.post(url, json.toString(), true);
      return WxCpTpChatIdConvertResult.fromJson(responseContent);
    });
  }

  private JsonArray buildExternalUserIdArray(String[] externalUserIdList) {
    if (externalUserIdList == null || externalUserIdList.length == 0 || externalUserIdList.length > 1000) {
      throw new IllegalArgumentException("externalUserIdList 不能为空且最多不超过 1000 个");
    }
    JsonArray array = new JsonArray();
    for (String externalUserId : externalUserIdList) {
      if (StringUtils.isBlank(externalUserId)) {
        throw new IllegalArgumentException("externalUserIdList 不能包含空白元素");
      }
      array.add(new JsonPrimitive(externalUserId));
    }
    return array;
  }

  @Override
  public WxCpNewExternalUserIdList getNewExternalUserId(String corpId, String... externalUserIdList)
    throws WxErrorException {
    JsonArray array = buildExternalUserIdArray(externalUserIdList);
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.GET_NEW_EXTERNAL_USERID, corpId);
    return executeSensitive(() -> {
      JsonObject json = new JsonObject();
      json.add("external_userid_list", array);
      String responseContent = mainService.post(url, json.toString(), true);
      return WxCpNewExternalUserIdList.fromJson(responseContent);
    });
  }

  @Override
  public WxCpNewExternalUserIdList getGroupChatNewExternalUserId(String corpId, String chatId,
                                                                 String... externalUserIdList)
    throws WxErrorException {
    if (StringUtils.isBlank(chatId)) {
      throw new IllegalArgumentException("chatId 不能为空");
    }
    JsonArray array = buildExternalUserIdArray(externalUserIdList);
    String url = buildCorpUrl(WxCpApiPathConsts.IdConvert.GROUPCHAT_GET_NEW_EXTERNAL_USERID, corpId);
    return executeSensitive(() -> {
      JsonObject json = new JsonObject();
      json.addProperty("chat_id", chatId);
      json.add("external_userid_list", array);
      String responseContent = mainService.post(url, json.toString(), true);
      return WxCpNewExternalUserIdList.fromJson(responseContent);
    });
  }

}
