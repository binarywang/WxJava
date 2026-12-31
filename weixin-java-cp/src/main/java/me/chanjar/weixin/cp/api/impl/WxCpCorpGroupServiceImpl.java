package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpCorpGroupService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainContact;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainCorpInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainCorpListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainExternalUserResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainGroupResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainImportResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainPendingIdListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainPendingIdResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRule;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRuleIdResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRuleIdsResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainRuleInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainTaskResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainUserIdResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupAppShareInfoResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupCorp;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupSessionResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupTokenResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_ADD_RULE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_DELETE_RULE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_EXTERNAL_USERID_TO_PENDING_ID;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_GET_RULE_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_LIST_IDS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_MODIFY_RULE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_UNIONID_TO_EXTERNAL_USERID;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CHAIN_UNIONID_TO_PENDING_ID;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.CORP_GET_TOKEN;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CHAIN_CORPINFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CHAIN_CORPINFO_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CHAIN_GROUP;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CHAIN_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CHAIN_TASK_RESULT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CHAIN_USER_CUSTOM_ID;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.GET_CORP_SHARED_CHAIN_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.IMPORT_CHAIN_CONTACT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.LIST_SHARE_APP_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.MA_TRANSFER_SESSION;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.CorpGroup.REMOVE_CORP;

/**
 * 企业互联相关接口实现类
 *
 * @author libo <422423229@qq.com>
 * @since 2023-02-27 9:57 PM
 */
@RequiredArgsConstructor
public class WxCpCorpGroupServiceImpl implements WxCpCorpGroupService {
  private final WxCpService cpService;

  @Override
  public List<WxCpCorpGroupCorp> listAppShareInfo(Long agentId, Integer businessType, String corpId,
                                                  Integer limit, String cursor) throws WxErrorException {
    WxCpCorpGroupAppShareInfoResult result = listAppShareInfoResult(agentId, businessType, corpId, limit, cursor);
    return result != null && result.getCorpList() != null ? result.getCorpList() : Collections.emptyList();
  }

  @Override
  public WxCpCorpGroupAppShareInfoResult listAppShareInfoResult(Long agentId, Integer businessType, String corpId,
                                                                Integer limit, String cursor) throws WxErrorException {
    if (agentId == null) {
      throw new IllegalArgumentException("agentId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("agentid", agentId);
    if (StringUtils.isNotBlank(corpId)) {
      jsonObject.addProperty("corpid", corpId);
    }
    if (businessType != null) {
      jsonObject.addProperty("business_type", businessType);
    }
    if (limit != null) {
      jsonObject.addProperty("limit", limit);
    }
    if (StringUtils.isNotBlank(cursor)) {
      jsonObject.addProperty("cursor", cursor);
    }
    return executeChainRequest(LIST_SHARE_APP_INFO, jsonObject, WxCpCorpGroupAppShareInfoResult.class);
  }

  @Override
  public WxCpChainListResult getChainList() throws WxErrorException {
    return executeChainRequest(GET_CHAIN_LIST, null, WxCpChainListResult.class);
  }

  private <T extends WxCpBaseResp> T executeChainRequest(String path, JsonObject request, Class<T> responseType)
    throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(path);
    try {
      String response = request == null ? cpService.get(url, null) : cpService.post(url, request.toString());
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, responseType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpChainGroupResult getChainGroup(String chainId, Long groupId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    if (groupId != null) {
      request.addProperty("groupid", groupId);
    }
    return executeChainRequest(GET_CHAIN_GROUP, request, WxCpChainGroupResult.class);
  }

  @Override
  public WxCpChainCorpListResult getChainCorpInfoList(
    String chainId, Long groupId, Boolean needPending, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    if (groupId != null) {
      request.addProperty("groupid", groupId);
    }
    if (needPending != null) {
      request.addProperty("need_pending", needPending);
    }
    if (cursor != null) {
      request.addProperty("cursor", cursor);
    }
    if (limit != null) {
      request.addProperty("limit", limit);
    }
    return executeChainRequest(GET_CHAIN_CORPINFO_LIST, request, WxCpChainCorpListResult.class);
  }

  @Override
  public WxCpChainCorpInfoResult getChainCorpInfo(String chainId, String corpId, String pendingCorpId)
    throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    if (corpId != null) {
      request.addProperty("corpid", corpId);
    }
    if (pendingCorpId != null) {
      request.addProperty("pending_corpid", pendingCorpId);
    }
    return executeChainRequest(GET_CHAIN_CORPINFO, request, WxCpChainCorpInfoResult.class);
  }

  @Override
  public WxCpChainUserIdResult getChainUserCustomId(String chainId, String corpId, String userId)
    throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    request.addProperty("corpid", corpId);
    request.addProperty("userid", userId);
    return executeChainRequest(GET_CHAIN_USER_CUSTOM_ID, request, WxCpChainUserIdResult.class);
  }

  @Override
  public WxCpChainListResult getCorpSharedChainList(String corpId) throws WxErrorException {
    JsonObject request = new JsonObject();
    if (corpId != null) {
      request.addProperty("corpid", corpId);
    }
    return executeChainRequest(GET_CORP_SHARED_CHAIN_LIST, request, WxCpChainListResult.class);
  }

  @Override
  public WxCpBaseResp removeChainCorp(String chainId, String corpId, String pendingCorpId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    if (corpId != null) {
      request.addProperty("corpid", corpId);
    }
    if (pendingCorpId != null) {
      request.addProperty("pending_corpid", pendingCorpId);
    }
    return executeChainRequest(REMOVE_CORP, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpChainImportResult importChainContact(String chainId, List<WxCpChainContact> contactList)
    throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    request.add("contact_list", WxCpGsonBuilder.create().toJsonTree(contactList));
    return executeChainRequest(IMPORT_CHAIN_CONTACT, request, WxCpChainImportResult.class);
  }

  @Override
  public WxCpChainExternalUserResult unionIdToExternalUserId(
    String unionId, String openId, String corpId, String massCallTicket) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("unionid", unionId);
    request.addProperty("openid", openId);
    if (corpId != null) {
      request.addProperty("corpid", corpId);
    }
    if (massCallTicket != null) {
      request.addProperty("mass_call_ticket", massCallTicket);
    }
    return executeChainRequest(CHAIN_UNIONID_TO_EXTERNAL_USERID, request, WxCpChainExternalUserResult.class);
  }

  @Override
  public WxCpChainPendingIdResult unionIdToPendingId(String unionId, String openId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("unionid", unionId);
    request.addProperty("openid", openId);
    return executeChainRequest(CHAIN_UNIONID_TO_PENDING_ID, request, WxCpChainPendingIdResult.class);
  }

  @Override
  public WxCpChainPendingIdListResult externalUserIdToPendingId(List<String> externalUserIds, String chatId)
    throws WxErrorException {
    JsonObject request = new JsonObject();
    request.add("external_userid", WxCpGsonBuilder.create().toJsonTree(externalUserIds));
    if (chatId != null) {
      request.addProperty("chat_id", chatId);
    }
    return executeChainRequest(CHAIN_EXTERNAL_USERID_TO_PENDING_ID, request, WxCpChainPendingIdListResult.class);
  }

  @Override
  public WxCpChainRuleIdsResult listChainRuleIds(String chainId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    return executeChainRequest(CHAIN_LIST_IDS, request, WxCpChainRuleIdsResult.class);
  }

  @Override
  public WxCpChainRuleInfoResult getChainRuleInfo(String chainId, Long ruleId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    request.addProperty("rule_id", ruleId);
    return executeChainRequest(CHAIN_GET_RULE_INFO, request, WxCpChainRuleInfoResult.class);
  }

  @Override
  public WxCpChainRuleIdResult addChainRule(String chainId, WxCpChainRule ruleInfo) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    request.add("rule_info", WxCpGsonBuilder.create().toJsonTree(ruleInfo));
    return executeChainRequest(CHAIN_ADD_RULE, request, WxCpChainRuleIdResult.class);
  }

  @Override
  public WxCpBaseResp modifyChainRule(String chainId, Long ruleId, WxCpChainRule ruleInfo) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    request.addProperty("rule_id", ruleId);
    request.add("rule_info", WxCpGsonBuilder.create().toJsonTree(ruleInfo));
    return executeChainRequest(CHAIN_MODIFY_RULE, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp deleteChainRule(String chainId, Long ruleId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("chain_id", chainId);
    request.addProperty("rule_id", ruleId);
    return executeChainRequest(CHAIN_DELETE_RULE, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpCorpGroupTokenResult getCorpToken(String corpId, Long agentId, Integer businessType)
    throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    if (agentId == null) {
      throw new IllegalArgumentException("agentId 不能为空");
    }
    if (businessType != null && businessType != 0 && businessType != 1) {
      throw new IllegalArgumentException("businessType 仅支持 0 或 1");
    }
    JsonObject request = new JsonObject();
    request.addProperty("corpid", corpId);
    request.addProperty("agentid", agentId);
    if (businessType != null) {
      request.addProperty("business_type", businessType);
    }
    return executeChainRequest(CORP_GET_TOKEN, request, WxCpCorpGroupTokenResult.class);
  }

  @Override
  public WxCpCorpGroupSessionResult transferMiniProgramSession(String userId, String sessionKey)
    throws WxErrorException {
    if (StringUtils.isBlank(userId) || userId.getBytes(StandardCharsets.UTF_8).length > 64) {
      throw new IllegalArgumentException("userId 不能为空且不能超过 64 字节");
    }
    if (StringUtils.isBlank(sessionKey) || sessionKey.getBytes(StandardCharsets.UTF_8).length > 64) {
      throw new IllegalArgumentException("sessionKey 不能为空且不能超过 64 字节");
    }
    JsonObject request = new JsonObject();
    request.addProperty("userid", userId);
    request.addProperty("session_key", sessionKey);
    return executeChainRequest(MA_TRANSFER_SESSION, request, WxCpCorpGroupSessionResult.class);
  }

  @Override
  public WxCpChainTaskResult getChainTaskResult(String jobId) throws WxErrorException {
    if (StringUtils.isBlank(jobId) || jobId.getBytes(StandardCharsets.UTF_8).length > 64) {
      throw new IllegalArgumentException("jobId 不能为空且不能超过 64 字节");
    }
    String encodedJobId;
    try {
      encodedJobId = URLEncoder.encode(jobId, StandardCharsets.UTF_8.name());
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException("UTF-8 编码不可用", e);
    }
    return executeChainRequest(GET_CHAIN_TASK_RESULT + "?jobid=" + encodedJobId, null, WxCpChainTaskResult.class);
  }
}
