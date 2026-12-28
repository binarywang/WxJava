package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpOaMailService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailAliases;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailCommonSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailContent;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailGroup;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailGroupSearch;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailMeetingSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailScheduleSendRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUnreadCount;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUserOption;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailUserOptions;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailVipPage;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpMailVipResult;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailAuthCodeList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailList;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailRequest;
import me.chanjar.weixin.cp.bean.oa.mail.WxCpPublicMailResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.common.util.http.SensitiveRequestUtils.encodeQueryValue;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_ACCOUNT_ACT_EMAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_GET_EMAIL_ALIAS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_GET_MAIL_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_READ_MAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_APP_UPDATE_EMAIL_ALIAS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_GROUP_CREATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_GROUP_DELETE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_GROUP_GET;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_GROUP_SEARCH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_GROUP_UPDATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_MAIL_GET_NEWCOUNT;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_CREATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_DELETE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_DELETE_AUTH_CODE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_GET;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_GET_AUTH_CODE_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_SEARCH;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_PUBLICMAIL_UPDATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_USEROPTION_GET;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_USEROPTION_UPDATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_VIP_BATCH_ADD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_VIP_BATCH_DEL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Exmail.EXMAIL_VIP_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.EXMAIL_APP_COMPOSE_SEND;

/**
 * 企业微信邮件接口实现类.
 *
 * @author Hugo
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpOMailServiceImpl implements WxCpOaMailService {
  private final WxCpService cpService;

  /**
   * 发送普通邮件
   * 应用可以通过该接口发送普通邮件，支持附件能力。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送普通邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpBaseResp mailCommonSend(@NonNull WxCpMailCommonSendRequest request) throws WxErrorException {
    return this.mailSend(request.toJson());
  }

  /**
   * 发送日程邮件
   * 应用可以通过该接口发送日程邮件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送日程邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpBaseResp mailScheduleSend(@NonNull WxCpMailScheduleSendRequest request) throws WxErrorException {
    return this.mailSend(request.toJson());
  }

  /**
   * 发送会议邮件
   * 应用可以通过该接口发送会议邮件。
   * <p>
   * 请求方式：POST（HTTPS）
   * 请求地址: <a href="https://qyapi.weixin.qq.com/cgi-bin/exmail/app/compose_send?access_token=ACCESS_TOKEN">...</a>
   *
   * @param request 发送会议邮件请求参数
   * @return wx cp base resp
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpBaseResp mailMeetingSend(@NonNull WxCpMailMeetingSendRequest request) throws WxErrorException {

    return this.mailSend(request.toJson());
  }

  private WxCpBaseResp mailSend(String request) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(EXMAIL_APP_COMPOSE_SEND);
    String responseContent = this.cpService.post(apiUrl, request);
    return WxCpBaseResp.fromJson(responseContent);
  }

  private String url(String path) {
    return cpService.getWxCpConfigStorage().getApiUrl(path);
  }

  private <T> T post(String path, JsonObject body, Class<T> type) throws WxErrorException {
    return WxCpGsonBuilder.create().fromJson(cpService.post(url(path), body.toString()), type);
  }

  @Override
  public WxCpMailPage listAppMails(
    long beginTime, long endTime, String cursor, Integer limit) throws WxErrorException {
    if (beginTime < 0 || endTime < beginTime || endTime > 0xffffffffL) {
      throw new IllegalArgumentException("邮件起止时间须为有序的无符号32位时间戳");
    }
    if (limit != null && (limit < 1 || limit > 1000)) {
      throw new IllegalArgumentException("每页邮件数须为1到1000");
    }
    JsonObject body = new JsonObject();
    body.addProperty("begin_time", beginTime);
    body.addProperty("end_time", endTime);
    if (StringUtils.isNotEmpty(cursor)) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      body.addProperty("limit", limit);
    }
    return post(EXMAIL_APP_GET_MAIL_LIST, body, WxCpMailPage.class);
  }

  private JsonObject required(String name, String value) {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException(name + " 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty(name, value);
    return body;
  }

  @Override
  public WxCpMailContent readAppMail(String mailId) throws WxErrorException {
    return post(EXMAIL_APP_READ_MAIL, required("mail_id", mailId), WxCpMailContent.class);
  }

  @Override
  public WxCpBaseResp updateAppEmailAlias(String newEmail) throws WxErrorException {
    return post(EXMAIL_APP_UPDATE_EMAIL_ALIAS, required("new_email", newEmail), WxCpBaseResp.class);
  }

  @Override
  public WxCpMailAliases getAppEmailAlias() throws WxErrorException {
    String response = cpService.post(url(EXMAIL_APP_GET_EMAIL_ALIAS), "");
    return WxCpGsonBuilder.create().fromJson(response, WxCpMailAliases.class);
  }

  private boolean hasMembers(WxCpMailList<?>... lists) {
    for (WxCpMailList<?> list : lists) {
      if (list != null && !list.getList().isEmpty()) {
        return true;
      }
    }
    return false;
  }

  private JsonObject groupBody(WxCpMailGroup group, boolean create) {
    if (group == null || StringUtils.isBlank(group.getGroupId())) {
      throw new IllegalArgumentException("群组邮箱不能为空");
    }
    String name = group.getGroupName();
    if ((create || name != null) && (StringUtils.isBlank(name) || name.getBytes(StandardCharsets.UTF_8).length > 200)) {
      throw new IllegalArgumentException("群组名称不能为空且不能超过200字节");
    }
    boolean replaceAll = group.getEmailList() != null && group.getGroupList() != null
      && group.getDepartmentList() != null && group.getTagList() != null;
    if ((create || replaceAll) && !hasMembers(group.getEmailList(), group.getGroupList(),
      group.getDepartmentList(), group.getTagList())) {
      throw new IllegalArgumentException("邮件群组成员不能全部为空");
    }
    Integer type = group.getAllowType();
    if (type != null && (type < 0 || type > 3)) {
      throw new IllegalArgumentException("群组使用权限须为0到3");
    }
    boolean supplied = group.getAllowEmailList() != null || group.getAllowDepartmentList() != null
      || group.getAllowTagList() != null;
    if (type != null && type != 3 && supplied) {
      throw new IllegalArgumentException("仅自定义权限可指定发信范围");
    }
    if (Integer.valueOf(3).equals(type) && !hasMembers(group.getAllowEmailList(),
      group.getAllowDepartmentList(), group.getAllowTagList())) {
      throw new IllegalArgumentException("自定义权限须指定发信范围");
    }
    JsonObject body = WxCpGsonBuilder.create().toJsonTree(group).getAsJsonObject();
    body.remove("errcode");
    body.remove("errmsg");
    return body;
  }

  @Override
  public WxCpBaseResp createMailGroup(WxCpMailGroup group) throws WxErrorException {
    return post(EXMAIL_GROUP_CREATE, groupBody(group, true), WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp updateMailGroup(WxCpMailGroup group) throws WxErrorException {
    return post(EXMAIL_GROUP_UPDATE, groupBody(group, false), WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp deleteMailGroup(String groupId) throws WxErrorException {
    return post(EXMAIL_GROUP_DELETE, required("groupid", groupId), WxCpBaseResp.class);
  }

  private <T> T get(String path, String query, Class<T> type) throws WxErrorException {
    return WxCpGsonBuilder.create().fromJson(cpService.get(url(path), query), type);
  }

  @Override
  public WxCpMailGroup getMailGroup(String groupId) throws WxErrorException {
    if (StringUtils.isBlank(groupId)) {
      throw new IllegalArgumentException("群组邮箱不能为空");
    }
    return get(EXMAIL_GROUP_GET, "groupid=" + encodeQueryValue(groupId), WxCpMailGroup.class);
  }

  private String searchQuery(boolean fuzzy, String key, String value) {
    String query = fuzzy ? "fuzzy=1" : "fuzzy=0";
    return StringUtils.isBlank(value) ? query : query + "&" + key + "=" + encodeQueryValue(value);
  }

  @Override
  public WxCpMailGroupSearch searchMailGroups(boolean fuzzy, String groupId) throws WxErrorException {
    return get(EXMAIL_GROUP_SEARCH, searchQuery(fuzzy, "groupid", groupId), WxCpMailGroupSearch.class);
  }

  private JsonObject publicMailBody(WxCpPublicMailRequest request) {
    Integer flag = request.getCreateAuthCode();
    if (flag != null && flag != 0 && flag != 1) {
      throw new IllegalArgumentException("是否创建客户端专用密码须为0或1");
    }
    if (request.getAuthCodeInfo() != null) {
      if (!Integer.valueOf(1).equals(flag)) {
        throw new IllegalArgumentException("仅在申请客户端专用密码时可设置备注");
      }
      String remark = request.getAuthCodeInfo().getRemark();
      if (remark != null && remark.getBytes(StandardCharsets.UTF_8).length > 128) {
        throw new IllegalArgumentException("备注最多128字节");
      }
    }
    return WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject();
  }

  @Override
  public WxCpPublicMailResult createPublicMailbox(WxCpPublicMailRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getEmail()) || StringUtils.isBlank(request.getName())) {
      throw new IllegalArgumentException("邮箱地址和名称不能为空");
    }
    if (request.getAliasList() != null) {
      throw new IllegalArgumentException("请通过更新接口设置邮箱别名");
    }
    if (!hasMembers(request.getUserIdList(), request.getDepartmentList(), request.getTagList())) {
      throw new IllegalArgumentException("公共邮箱使用权限不能为空");
    }
    return post(EXMAIL_PUBLICMAIL_CREATE, publicMailBody(request), WxCpPublicMailResult.class);
  }

  private void checkMailboxId(Long id) {
    if (id == null || id < 0 || id > 0xffffffffL) {
      throw new IllegalArgumentException("邮箱ID须为无符号32位整数");
    }
  }

  @Override
  public WxCpPublicMailResult updatePublicMailbox(long id, WxCpPublicMailRequest request) throws WxErrorException {
    checkMailboxId(id);
    if (request == null || request.getEmail() != null) {
      throw new IllegalArgumentException("请提供更新内容，且不要设置邮箱地址");
    }
    if (request.getUserIdList() != null && request.getDepartmentList() != null && request.getTagList() != null
      && !hasMembers(request.getUserIdList(), request.getDepartmentList(), request.getTagList())) {
      throw new IllegalArgumentException("不能同时清空所有公共邮箱使用权限");
    }
    if (request.getAliasList() != null && request.getAliasList().getList().size() > 5) {
      throw new IllegalArgumentException("公共邮箱别名最多5个");
    }
    JsonObject body = publicMailBody(request);
    body.addProperty("id", id);
    return post(EXMAIL_PUBLICMAIL_UPDATE, body, WxCpPublicMailResult.class);
  }

  @Override
  public WxCpBaseResp deletePublicMailbox(long id) throws WxErrorException {
    checkMailboxId(id);
    JsonObject body = new JsonObject();
    body.addProperty("id", id);
    return post(EXMAIL_PUBLICMAIL_DELETE, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpPublicMailList getPublicMailboxes(List<Long> ids) throws WxErrorException {
    if (ids == null || ids.isEmpty()) {
      throw new IllegalArgumentException("公共邮箱ID列表不能为空");
    }
    ids.forEach(this::checkMailboxId);
    JsonObject body = new JsonObject();
    body.add("id_list", WxCpGsonBuilder.create().toJsonTree(ids));
    return post(EXMAIL_PUBLICMAIL_GET, body, WxCpPublicMailList.class);
  }

  @Override
  public WxCpPublicMailList searchPublicMailboxes(boolean fuzzy, String email) throws WxErrorException {
    return get(EXMAIL_PUBLICMAIL_SEARCH, searchQuery(fuzzy, "email", email), WxCpPublicMailList.class);
  }

  private JsonObject vipBody(List<String> userIds) {
    if (userIds == null || userIds.isEmpty() || userIds.size() > 100
      || userIds.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("请指定1到100个非空成员用户ID");
    }
    JsonObject body = new JsonObject();
    body.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return body;
  }

  @Override
  public WxCpMailVipResult batchAddMailVip(List<String> userIds) throws WxErrorException {
    return post(EXMAIL_VIP_BATCH_ADD, vipBody(userIds), WxCpMailVipResult.class);
  }

  @Override
  public WxCpMailVipResult batchDeleteMailVip(List<String> userIds) throws WxErrorException {
    return post(EXMAIL_VIP_BATCH_DEL, vipBody(userIds), WxCpMailVipResult.class);
  }

  @Override
  public WxCpPublicMailAuthCodeList listPublicMailboxAuthCodes(long id) throws WxErrorException {
    checkMailboxId(id);
    JsonObject body = new JsonObject();
    body.addProperty("id", id);
    return post(EXMAIL_PUBLICMAIL_GET_AUTH_CODE_LIST, body, WxCpPublicMailAuthCodeList.class);
  }

  @Override
  public WxCpBaseResp deletePublicMailboxAuthCode(long id, long authCodeId) throws WxErrorException {
    checkMailboxId(id);
    if (authCodeId < 0 || authCodeId > 0xffffffffL) {
      throw new IllegalArgumentException("客户端专用密码ID须为无符号32位整数");
    }
    JsonObject body = new JsonObject();
    body.addProperty("id", id);
    body.addProperty("auth_code_id", authCodeId);
    return post(EXMAIL_PUBLICMAIL_DELETE_AUTH_CODE, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpMailVipPage listMailVipMembers(String cursor, Integer limit) throws WxErrorException {
    if (limit != null && (limit < 1 || limit > 200)) {
      throw new IllegalArgumentException("高级功能账号每页数量须为1到200");
    }
    JsonObject body = new JsonObject();
    if (StringUtils.isNotEmpty(cursor)) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      body.addProperty("limit", limit);
    }
    return post(EXMAIL_VIP_LIST, body, WxCpMailVipPage.class);
  }

  @Override
  public WxCpBaseResp setMailboxEnabled(String userId, Long publicEmailId, boolean enabled)
    throws WxErrorException {
    JsonObject body = new JsonObject();
    if (StringUtils.isNotBlank(userId)) {
      body.addProperty("userid", userId);
    } else {
      checkMailboxId(publicEmailId);
      body.addProperty("publicemail_id", publicEmailId);
    }
    body.addProperty("type", enabled ? 1 : 2);
    return post(EXMAIL_ACCOUNT_ACT_EMAIL, body, WxCpBaseResp.class);
  }

  @Override
  public WxCpMailUnreadCount getUnreadMailCount(String userId) throws WxErrorException {
    return post(EXMAIL_MAIL_GET_NEWCOUNT, required("userid", userId), WxCpMailUnreadCount.class);
  }

  private void checkOptionType(Integer type) {
    if (type == null || type < 1 || type > 4) {
      throw new IllegalArgumentException("邮箱功能类型须为1到4");
    }
  }

  @Override
  public WxCpMailUserOptions getMailUserOptions(String userId, List<Integer> types) throws WxErrorException {
    JsonObject body = required("userid", userId);
    if (types == null || types.isEmpty()) {
      throw new IllegalArgumentException("请指定邮箱功能类型");
    }
    types.forEach(this::checkOptionType);
    body.add("type", WxCpGsonBuilder.create().toJsonTree(types));
    return post(EXMAIL_USEROPTION_GET, body, WxCpMailUserOptions.class);
  }

  @Override
  public WxCpBaseResp updateMailUserOptions(String userId, List<WxCpMailUserOption> options)
    throws WxErrorException {
    JsonObject body = required("userid", userId);
    if (options == null || options.isEmpty()) {
      throw new IllegalArgumentException("请指定邮箱功能属性");
    }
    for (WxCpMailUserOption option : options) {
      if (option == null || !("1".equals(option.getValue()) || "0".equals(option.getValue()))) {
        throw new IllegalArgumentException("邮箱功能开关须为字符串1或0");
      }
      checkOptionType(option.getType());
    }
    body.add("option", WxCpGsonBuilder.create().toJsonTree(new WxCpMailList<>(options)));
    return post(EXMAIL_USEROPTION_UPDATE, body, WxCpBaseResp.class);
  }
}
