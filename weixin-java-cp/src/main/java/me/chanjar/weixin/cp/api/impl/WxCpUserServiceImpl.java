package me.chanjar.weixin.cp.api.impl;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpUserService;
import me.chanjar.weixin.cp.bean.WxCpInviteResult;
import me.chanjar.weixin.cp.bean.WxCpOpenUseridToUseridResult;
import me.chanjar.weixin.cp.bean.WxCpUser;
import me.chanjar.weixin.cp.bean.WxCpUserCreateResult;
import me.chanjar.weixin.cp.bean.WxCpUseridToOpenUseridResult;
import me.chanjar.weixin.cp.bean.external.contact.WxCpExternalContactInfo;
import me.chanjar.weixin.cp.bean.user.WxCpContactRule;
import me.chanjar.weixin.cp.bean.user.WxCpDeptUserResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.FastDateFormat;

import java.text.Format;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.User.*;

/**
 * <pre>
 *  Created by BinaryWang on 2017/6/24.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxCpUserServiceImpl implements WxCpUserService {
  private final Format dateFormat = FastDateFormat.getInstance("yyyy-MM-dd");

  private final WxCpService mainService;

  @Override
  public void authenticate(String userId) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("userId不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(
      USER_AUTHENTICATE + SensitiveRequestUtils.encodeQueryValue(userId));
    getAndSanitize(url, null);
  }

  @Override
  public void tfaSucc(String userId, String tfaCode) throws WxErrorException {
    if (StringUtils.isBlank(userId) || StringUtils.isBlank(tfaCode)) {
      throw new IllegalArgumentException("userid和tfa_code不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("userid", userId);
    body.addProperty("tfa_code", tfaCode);
    postAndSanitize(this.mainService.getWxCpConfigStorage().getApiUrl(USER_TFA_SUCC), body.toString());
  }

  @Override
  public void create(WxCpUser user) throws WxErrorException {
    if (user == null) {
      throw new IllegalArgumentException("user不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_CREATE);
    postAndSanitize(url, user.toJson());
  }

  @Override
  public WxCpUserCreateResult createWithResult(WxCpUser user) throws WxErrorException {
    if (user == null) {
      throw new IllegalArgumentException("user 不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_CREATE);
    return WxCpUserCreateResult.fromJson(postAndSanitize(url, user.toJson()));
  }

  @Override
  public void update(WxCpUser user) throws WxErrorException {
    if (user == null) {
      throw new IllegalArgumentException("user不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_UPDATE);
    postAndSanitize(url, user.toJson());
  }

  @Override
  public void delete(String... userIds) throws WxErrorException {
    if (userIds == null || userIds.length == 0) {
      throw new IllegalArgumentException("userIds不能为空");
    }
    if (userIds.length == 1) {
      if (StringUtils.isBlank(userIds[0])) {
        throw new IllegalArgumentException("userId不能为空");
      }
      String url = this.mainService.getWxCpConfigStorage().getApiUrl(
        USER_DELETE + SensitiveRequestUtils.encodeQueryValue(userIds[0]));
      getAndSanitize(url, null);
      return;
    }

    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();
    for (String userId : userIds) {
      if (StringUtils.isBlank(userId)) {
        throw new IllegalArgumentException("userIds不能包含空元素");
      }
      jsonArray.add(new JsonPrimitive(userId));
    }

    jsonObject.add("useridlist", jsonArray);
    postAndSanitize(this.mainService.getWxCpConfigStorage().getApiUrl(USER_BATCH_DELETE), jsonObject.toString());
  }

  @Override
  public WxCpUser getById(String userid) throws WxErrorException {
    if (StringUtils.isBlank(userid)) {
      throw new IllegalArgumentException("userid不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(
      USER_GET + SensitiveRequestUtils.encodeQueryValue(userid));
    String responseContent = getAndSanitize(url, null);
    return WxCpUser.fromJson(responseContent);
  }

  @Override
  public List<WxCpUser> listByDepartment(Long departId, Boolean fetchChild, Integer status) throws WxErrorException {
    if (departId == null) {
      throw new IllegalArgumentException("departId不能为空");
    }
    String params = buildListDepartmentParams(fetchChild, status);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_LIST + departId);
    String responseContent = getAndSanitize(url, params);
    JsonObject jsonObject = GsonParser.parse(responseContent);
    if (jsonObject == null || !jsonObject.has("userlist") || !jsonObject.get("userlist").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create()
      .fromJson(jsonObject.get("userlist"),
        new TypeToken<List<WxCpUser>>() {
        }.getType()
      );
  }

  @Override
  public List<WxCpUser> listSimpleByDepartment(Long departId, Boolean fetchChild, Integer status)
    throws WxErrorException {
    if (departId == null) {
      throw new IllegalArgumentException("departId不能为空");
    }
    String params = buildListDepartmentParams(fetchChild, status);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_SIMPLE_LIST + departId);
    String responseContent = getAndSanitize(url, params);
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || !tmpJson.has("userlist") || !tmpJson.get("userlist").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create()
      .fromJson(
        tmpJson.get("userlist"),
        new TypeToken<List<WxCpUser>>() {
        }.getType()
      );
  }

  private static String buildListDepartmentParams(Boolean fetchChild, Integer status) {
    String params = "";
    if (fetchChild != null) {
      params += "&fetch_child=" + (fetchChild ? "1" : "0");
    }
    if (status != null) {
      params += "&status=" + status;
    } else {
      params += "&status=0";
    }
    return params;
  }

  @Override
  public WxCpInviteResult invite(List<String> userIds, List<String> partyIds, List<String> tagIds)
    throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    if (userIds != null) {
      JsonArray jsonArray = new JsonArray();
      for (String userId : userIds) {
        if (StringUtils.isNotBlank(userId)) {
          jsonArray.add(new JsonPrimitive(userId));
        }
      }
      jsonObject.add("user", jsonArray);
    }

    if (partyIds != null) {
      JsonArray jsonArray = new JsonArray();
      for (String userId : partyIds) {
        if (StringUtils.isNotBlank(userId)) {
          jsonArray.add(new JsonPrimitive(userId));
        }
      }
      jsonObject.add("party", jsonArray);
    }

    if (tagIds != null) {
      JsonArray jsonArray = new JsonArray();
      for (String tagId : tagIds) {
        if (StringUtils.isNotBlank(tagId)) {
          jsonArray.add(new JsonPrimitive(tagId));
        }
      }
      jsonObject.add("tag", jsonArray);
    }

    String url = this.mainService.getWxCpConfigStorage().getApiUrl(BATCH_INVITE);
    return WxCpInviteResult.fromJson(postAndSanitize(url, jsonObject.toString()));
  }

  @Override
  public Map<String, String> userId2Openid(String userId, Integer agentId) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("userId不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_CONVERT_TO_OPENID);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userId);
    if (agentId != null) {
      jsonObject.addProperty("agentid", agentId);
    }

    String responseContent = postAndSanitize(url, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    Map<String, String> result = Maps.newHashMap();
    if (tmpJson.get("openid") != null) {
      result.put("openid", tmpJson.get("openid").getAsString());
    }

    if (tmpJson.get("appid") != null) {
      result.put("appid", tmpJson.get("appid").getAsString());
    }

    return result;
  }

  @Override
  public String openid2UserId(String openid) throws WxErrorException {
    if (StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("openid不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("openid", openid);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USER_CONVERT_TO_USERID);
    String responseContent = postAndSanitize(url, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson.get("userid") == null || tmpJson.get("userid").isJsonNull()) {
      throw new WxErrorException("接口未返回userid");
    }
    return tmpJson.get("userid").getAsString();
  }

  @Override
  public String getUserId(String mobile) throws WxErrorException {
    if (StringUtils.isBlank(mobile)) {
      throw new IllegalArgumentException("mobile不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("mobile", mobile);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(GET_USER_ID);
    String responseContent = postAndSanitize(url, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    return tmpJson.get("userid").getAsString();
  }

  @Override
  public String getUserIdByEmail(String email, int emailType) throws WxErrorException {
    if (StringUtils.isBlank(email)) {
      throw new IllegalArgumentException("email不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("email", email);
    jsonObject.addProperty("email_type", emailType);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(GET_USER_ID_BY_EMAIL);
    String responseContent = postAndSanitize(url, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    return tmpJson.get("userid").getAsString();
  }

  @Override
  public WxCpExternalContactInfo getExternalContact(String userId) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("userId不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(
      GET_EXTERNAL_CONTACT + SensitiveRequestUtils.encodeQueryValue(userId));
    String responseContent = getAndSanitize(url, null);
    return WxCpExternalContactInfo.fromJson(responseContent);
  }

  @Override
  public String getJoinQrCode(int sizeType) throws WxErrorException {
    if (sizeType < 1 || sizeType > 4) {
      throw new IllegalArgumentException("sizeType取值范围应为1~4");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(GET_JOIN_QR_CODE + sizeType);
    String responseContent = getAndSanitize(url, null);
    JsonObject tmpJson = GsonParser.parse(responseContent);
    return tmpJson.get("join_qrcode").getAsString();
  }

  @Override
  public Integer getActiveStat(Date date) throws WxErrorException {
    if (date == null) {
      throw new IllegalArgumentException("date不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("date", this.dateFormat.format(date));
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(GET_ACTIVE_STAT);
    String responseContent = postAndSanitize(url, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    return tmpJson.get("active_cnt").getAsInt();
  }

  @Override
  public WxCpUseridToOpenUseridResult useridToOpenUserid(ArrayList<String> useridList) throws WxErrorException {
    if (useridList == null || useridList.isEmpty()) {
      throw new IllegalArgumentException("useridList不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();
    for (String userid : useridList) {
      if (StringUtils.isBlank(userid)) {
        throw new IllegalArgumentException("useridList不能包含空元素");
      }
      jsonArray.add(userid);
    }
    jsonObject.add("userid_list", jsonArray);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(USERID_TO_OPEN_USERID);
    String responseContent = postAndSanitize(url, jsonObject.toString());
    return WxCpUseridToOpenUseridResult.fromJson(responseContent);
  }

  @Override
  public WxCpOpenUseridToUseridResult openUseridToUserid(List<String> openUseridList, String sourceAgentId) throws WxErrorException {
    if (openUseridList == null || openUseridList.isEmpty()) {
      throw new IllegalArgumentException("openUseridList不能为空");
    }
    if (StringUtils.isBlank(sourceAgentId)) {
      throw new IllegalArgumentException("sourceAgentId不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();
    for (String openUserid : openUseridList) {
      if (StringUtils.isBlank(openUserid)) {
        throw new IllegalArgumentException("openUseridList不能包含空元素");
      }
      jsonArray.add(openUserid);
    }
    jsonObject.add("open_userid_list", jsonArray);
    String trimmedAgentId = sourceAgentId.trim();
    if (StringUtils.isNumeric(trimmedAgentId)) {
      jsonObject.addProperty("source_agentid", Long.parseLong(trimmedAgentId));
    } else {
      jsonObject.addProperty("source_agentid", sourceAgentId);
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(OPEN_USERID_TO_USERID);
    String responseContent = postAndSanitize(url, jsonObject.toString());
    return WxCpOpenUseridToUseridResult.fromJson(responseContent);
  }

  @Override
  public WxCpDeptUserResult getUserListId(String cursor, Integer limit) throws WxErrorException {
    if (limit != null && (limit < 1 || limit > 10000)) {
      throw new IllegalArgumentException("limit取值范围应为1~10000");
    }
    String apiUrl = this.mainService.getWxCpConfigStorage().getApiUrl(USER_LIST_ID);
    JsonObject jsonObject = new JsonObject();
    if (cursor != null) {
      jsonObject.addProperty("cursor", cursor);
    }
    if (limit != null) {
      jsonObject.addProperty("limit", limit);
    }
    String responseContent = postAndSanitize(apiUrl, jsonObject.toString());
    return WxCpDeptUserResult.fromJson(responseContent);
  }

  @Override
  public void deleteContactRules(List<Long> ruleIds) throws WxErrorException {
    if (ruleIds == null || ruleIds.isEmpty() || ruleIds.size() > 100 || ruleIds.stream().anyMatch(id -> id == null)) {
      throw new IllegalArgumentException("请提供 1 至 100 个规则 ID");
    }
    JsonObject body = new JsonObject();
    body.add("rule_ids", WxCpGsonBuilder.create().toJsonTree(ruleIds));
    String url = mainService.getWxCpConfigStorage().getApiUrl(CONTACT_RULE_DELETE);
    postAndSanitize(url, body.toString());
  }

  @Override
  public List<Long> createContactRules(List<WxCpContactRule> rules) throws WxErrorException {
    String url = mainService.getWxCpConfigStorage().getApiUrl(CONTACT_RULE_CREATE);
    String response = postAndSanitize(url, contactRuleBody(rules, false));
    return WxCpGsonBuilder.create().fromJson(GsonParser.parse(response).get("rule_ids"),
      new TypeToken<List<Long>>() { }.getType());
  }

  @Override
  public List<WxCpContactRule> listContactRules() throws WxErrorException {
    String url = mainService.getWxCpConfigStorage().getApiUrl(CONTACT_RULE_LIST);
    return parseContactRules(postAndSanitize(url, "{}"));
  }

  @Override
  public List<WxCpContactRule> updateContactRules(List<WxCpContactRule> rules) throws WxErrorException {
    String url = mainService.getWxCpConfigStorage().getApiUrl(CONTACT_RULE_UPDATE);
    return parseContactRules(postAndSanitize(url, contactRuleBody(rules, true)));
  }

  private String getAndSanitize(String url, String queryParam) throws WxErrorException {
    try {
      return this.mainService.get(url, queryParam);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String url, String postData) throws WxErrorException {
    try {
      return this.mainService.post(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private static String contactRuleBody(List<WxCpContactRule> rules, boolean update) {
    if (rules == null || rules.isEmpty() || rules.size() > 100) {
      throw new IllegalArgumentException("请提供 1 至 100 条通讯录隐藏规则");
    }
    JsonArray items = new JsonArray();
    for (WxCpContactRule rule : rules) {
      if (rule == null || rule.getRuleType() == null || rule.getRange() == null) {
        throw new IllegalArgumentException("请提供规则类型和目标范围");
      }
      if (update && rule.getRuleId() == null) {
        throw new IllegalArgumentException("修改规则时必须提供规则 ID");
      }
      JsonObject item = WxCpGsonBuilder.create().toJsonTree(rule).getAsJsonObject();
      if (!update) {
        item.remove("rule_id");
      }
      items.add(item);
    }
    JsonObject body = new JsonObject();
    body.add("rules", items);
    return body.toString();
  }

  private static List<WxCpContactRule> parseContactRules(String response) {
    JsonArray rules = GsonParser.parse(response).getAsJsonArray("rules");
    return rules == null ? Collections.emptyList() : WxCpGsonBuilder.create().fromJson(rules,
      new TypeToken<List<WxCpContactRule>>() { }.getType());
  }
}
