package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpOaWeDocService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.doc.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * 企业微信文档接口实现类.
 *
 * @author Wang_Wong created on 2022-04-22
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpOaWeDocServiceImpl implements WxCpOaWeDocService {
  private final WxCpService cpService;

  @Override
  public WxCpDocCreateData docCreate(@NonNull WxCpDocCreateRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocName())) {
      throw new IllegalArgumentException("docName不能为空");
    }
    if (request.getDocType() == null) {
      throw new IllegalArgumentException("docType不能为空");
    }
    return WxCpDocCreateData.fromJson(postAndSanitize(WEDOC_CREATE_DOC, request.toJson()));
  }

  @Override
  public WxCpBaseResp docRename(@NonNull WxCpDocRenameRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getNewName())) {
      throw new IllegalArgumentException("newName不能为空");
    }
    if (StringUtils.isBlank(request.getDocId()) && StringUtils.isBlank(request.getFormId())) {
      throw new IllegalArgumentException("docId和formId不能同时为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_RENAME_DOC, request.toJson()));
  }

  @Override
  public WxCpBaseResp docDelete(String docId, String formId) throws WxErrorException {
    boolean hasDocId = StringUtils.isNotBlank(docId);
    boolean hasFormId = StringUtils.isNotBlank(formId);
    if (hasDocId == hasFormId) {
      throw new IllegalArgumentException("docId和formId只能填写其中一个");
    }
    JsonObject jsonObject = new JsonObject();
    if (hasDocId) {
      jsonObject.addProperty("docid", docId);
    } else {
      jsonObject.addProperty("formid", formId);
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_DEL_DOC, jsonObject.toString()));
  }

  @Override
  public WxCpDocInfo docInfo(@NonNull String docId) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("docid", docId);
    return WxCpDocInfo.fromJson(postAndSanitize(WEDOC_GET_DOC_BASE_INFO, jsonObject.toString()));
  }

  @Override
  public WxCpDocShare docShare(@NonNull String docId) throws WxErrorException {
    return docShare(WxCpDocShareRequest.builder().docId(docId).build());
  }

  @Override
  public WxCpDocShare docShare(@NonNull WxCpDocShareRequest request) throws WxErrorException {
    boolean hasDocId = StringUtils.isNotBlank(request.getDocId());
    boolean hasFormId = StringUtils.isNotBlank(request.getFormId());
    if (hasDocId == hasFormId) {
      throw new IllegalArgumentException("docId和formId只能填写其中一个");
    }
    return WxCpDocShare.fromJson(postAndSanitize(WEDOC_DOC_SHARE, request.toJson()));
  }

  @Override
  public WxCpDocAuthInfo docGetAuth(@NonNull String docId) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("docid", docId);
    return WxCpDocAuthInfo.fromJson(postAndSanitize(WEDOC_DOC_GET_AUTH, jsonObject.toString()));
  }

  @Override
  public WxCpBaseResp docModifyJoinRule(@NonNull WxCpDocModifyJoinRuleRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_MOD_DOC_JOIN_RULE, request.toJson()));
  }

  @Override
  public WxCpBaseResp docModifyMember(@NonNull WxCpDocModifyMemberRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    if (request.getUpdateFileMemberList() != null && request.getUpdateFileMemberList().size() > 100) {
      throw new IllegalArgumentException("updateFileMemberList单次最多100个");
    }
    if (request.getDelFileMemberList() != null && request.getDelFileMemberList().size() > 100) {
      throw new IllegalArgumentException("delFileMemberList单次最多100个");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_MOD_DOC_MEMBER, request.toJson()));
  }

  @Override
  public WxCpBaseResp docModifySafetySetting(
    @NonNull WxCpDocModifySafetySettingRequest request
  ) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_MOD_DOC_SAFETY_SETTING, request.toJson()));
  }

  @Override
  public WxCpDocSheetBatchUpdateResponse docBatchUpdate(@NonNull WxCpDocSheetBatchUpdateRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    if (request.getRequests() == null || request.getRequests().isEmpty() || request.getRequests().size() > 5) {
      throw new IllegalArgumentException("requests不能为空且单次操作数量不能超过5");
    }
    return WxCpDocSheetBatchUpdateResponse.fromJson(postAndSanitize(WEDOC_SPREADSHEET_BATCH_UPDATE, request.toJson()));
  }

  @Override
  public WxCpDocSheetProperties getSheetProperties(@NonNull String docId) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("docid", docId);
    return WxCpDocSheetProperties.fromJson(
      postAndSanitize(WEDOC_SPREADSHEET_GET_SHEET_PROPERTIES, jsonObject.toString()));
  }

  @Override
  public WxCpDocSheetData getSheetRangeData(@NonNull WxCpDocSheetGetDataRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())
      || StringUtils.isBlank(request.getRange())) {
      throw new IllegalArgumentException("docId、sheetId和range均不能为空");
    }
    return WxCpDocSheetData.fromJson(postAndSanitize(WEDOC_SPREADSHEET_GET_SHEET_RANGE_DATA, request.toJson()));
  }

  @Override
  public WxCpDocData docGetData(@NonNull WxCpDocGetDataRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpDocData.fromJson(postAndSanitize(WEDOC_GET_DOC_DATA, request.toJson()));
  }

  @Override
  public WxCpBaseResp docModify(@NonNull WxCpDocModifyRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_MOD_DOC, request.toJson()));
  }

  @Override
  public WxCpDocImageUploadResult docUploadImage(@NonNull File file) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(WEDOC_UPLOAD_DOC_IMAGE);
    try {
      String responseContent = this.cpService.upload(apiUrl, CommonUploadParam.fromFile("media", file));
      return WxCpDocImageUploadResult.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpBaseResp docAddAdmin(@NonNull WxCpDocAdminRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_ADD_ADMIN, request.toJson()));
  }

  @Override
  public WxCpBaseResp docDeleteAdmin(@NonNull WxCpDocAdminRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_DEL_ADMIN, request.toJson()));
  }

  @Override
  public WxCpDocAdminListResult docGetAdminList(@NonNull String docId) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("docid", docId);
    return WxCpDocAdminListResult.fromJson(postAndSanitize(WEDOC_GET_ADMIN_LIST, jsonObject.toString()));
  }

  @Override
  public WxCpDocSmartSheetAuth smartSheetGetAuth(@NonNull WxCpDocSmartSheetAuthRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpDocSmartSheetAuth.fromJson(postAndSanitize(WEDOC_SMARTSHEET_GET_SHEET_AUTH, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetModifyAuth(@NonNull WxCpDocSmartSheetModifyAuthRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_MOD_SHEET_AUTH, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetGetSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_GET_SHEET, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetAddSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_ADD_SHEET, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetDeleteSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_DELETE_SHEET, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetUpdateSheet(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_UPDATE_SHEET, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetGetViews(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_GET_VIEWS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetAddView(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_ADD_VIEW, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetDeleteViews(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_DELETE_VIEWS, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetUpdateView(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())
      || StringUtils.isBlank(request.getViewId())) {
      throw new IllegalArgumentException("docId、sheetId和viewId均不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_UPDATE_VIEW, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetGetFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_GET_FIELDS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetAddFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_ADD_FIELDS, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetDeleteFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_DELETE_FIELDS, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetUpdateFields(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_UPDATE_FIELDS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetGetRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_GET_RECORDS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetResult smartSheetAddRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetResult.fromJson(postAndSanitize(WEDOC_SMARTSHEET_ADD_RECORDS, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetDeleteRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_DELETE_RECORDS, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetUpdateRecords(@NonNull WxCpDocSmartSheetRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_UPDATE_RECORDS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetFieldGroupResult smartSheetAddFieldGroup(
    @NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetFieldGroupResult.fromJson(
      postAndSanitize(WEDOC_SMARTSHEET_ADD_FIELD_GROUP, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetDeleteFieldGroups(@NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_DELETE_FIELD_GROUPS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetFieldGroupResult smartSheetUpdateFieldGroup(
    @NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetFieldGroupResult.fromJson(
      postAndSanitize(WEDOC_SMARTSHEET_UPDATE_FIELD_GROUP, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetFieldGroupResult smartSheetGetFieldGroups(
    @NonNull WxCpDocSmartSheetFieldGroupRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getSheetId())) {
      throw new IllegalArgumentException("docId和sheetId不能为空");
    }
    return WxCpDocSmartSheetFieldGroupResult.fromJson(
      postAndSanitize(WEDOC_SMARTSHEET_GET_FIELD_GROUPS, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetGroupChatResult smartSheetListGroupChats(
    @NonNull WxCpDocSmartSheetGroupChatRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId不能为空");
    }
    return WxCpDocSmartSheetGroupChatResult.fromJson(
      postAndSanitize(WEDOC_SMARTSHEET_GROUPCHAT_LIST, request.toJson()));
  }

  @Override
  public WxCpDocSmartSheetGroupChatResult smartSheetGetGroupChat(
    @NonNull WxCpDocSmartSheetGroupChatRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getChatId())) {
      throw new IllegalArgumentException("docId和chatId不能为空");
    }
    return WxCpDocSmartSheetGroupChatResult.fromJson(
      postAndSanitize(WEDOC_SMARTSHEET_GROUPCHAT_GET, request.toJson()));
  }

  @Override
  public WxCpBaseResp smartSheetUpdateGroupChat(@NonNull WxCpDocSmartSheetGroupChatRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId()) || StringUtils.isBlank(request.getChatId())) {
      throw new IllegalArgumentException("docId和chatId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_SMARTSHEET_GROUPCHAT_UPDATE, request.toJson()));
  }

  @Override
  public WxCpFormCreateResult formCreate(@NonNull WxCpFormCreateRequest request) throws WxErrorException {
    if (request.getFormInfo() == null) {
      throw new IllegalArgumentException("formInfo不能为空");
    }
    return WxCpFormCreateResult.fromJson(postAndSanitize(WEDOC_CREATE_FORM, request.toJson()));
  }

  @Override
  public WxCpBaseResp formModify(@NonNull WxCpFormModifyRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getFormId())) {
      throw new IllegalArgumentException("formId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_MODIFY_FORM, request.toJson()));
  }

  @Override
  public WxCpFormCreateResult createForm(@NonNull WxCpFormCreateRequest request) throws WxErrorException {
    if (request.getFormInfo() == null) {
      throw new IllegalArgumentException("formInfo不能为空");
    }
    return WxCpFormCreateResult.fromJson(postAndSanitize(WEDOC_CREATE_FORM_URL, request.toJson()));
  }

  @Override
  public WxCpBaseResp modifyForm(@NonNull WxCpFormModifyRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getFormId())) {
      throw new IllegalArgumentException("formId不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_MODIFY_FORM_URL, request.toJson()));
  }

  @Override
  public WxCpFormInfoResult formInfo(@NonNull String formId) throws WxErrorException {
    if (StringUtils.isBlank(formId)) {
      throw new IllegalArgumentException("formId不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("formid", formId);
    return WxCpFormInfoResult.fromJson(postAndSanitize(WEDOC_GET_FORM_INFO, jsonObject.toString()));
  }

  @Override
  public WxCpFormStatisticResult formStatistic(@NonNull List<WxCpFormStatisticRequest> requests) throws WxErrorException {
    if (requests.isEmpty()) {
      throw new IllegalArgumentException("requests不能为空");
    }
    for (WxCpFormStatisticRequest req : requests) {
      if (req == null || StringUtils.isBlank(req.getRepeatedId())) {
        throw new IllegalArgumentException("requests中repeatedId不能为空");
      }
    }
    return WxCpFormStatisticResult.fromJson(
      postAndSanitize(WEDOC_GET_FORM_STATISTIC, WxCpFormStatisticRequest.toJson(requests)));
  }

  @Override
  public WxCpFormAnswer formAnswer(@NonNull WxCpFormAnswerRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getRepeatedId())) {
      throw new IllegalArgumentException("repeatedId不能为空");
    }
    if (request.getAnswerIds() == null || request.getAnswerIds().isEmpty() || request.getAnswerIds().size() > 100) {
      throw new IllegalArgumentException("answerIds不能为空且单次最多100个");
    }
    return WxCpFormAnswer.fromJson(postAndSanitize(WEDOC_GET_FORM_ANSWER, request.toJson()));
  }

  @Override
  public WxCpWeDocVipResult batchAddVipUsers(List<String> userIds) throws WxErrorException {
    if (userIds == null || userIds.isEmpty() || userIds.size() > 100
      || userIds.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("须提供1到100个非空成员ID");
    }
    JsonObject request = new JsonObject();
    request.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return WxCpGsonBuilder.create().fromJson(postAndSanitize(WEDOC_VIP_BATCH_ADD, request.toString()), WxCpWeDocVipResult.class);
  }

  private <T extends WxCpBaseResp> T postSheetPrivilege(String path, Object request, Class<T> resultType)
    throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String result = cpService.post(url, WxCpGsonBuilder.create().toJson(request));
      return WxCpGsonBuilder.create().fromJson(result, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpDocSmartSheetRuleList smartSheetGetSheetPrivilege(String docId, int type, List<Long> ruleIds)
    throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("docid", docId);
    request.addProperty("type", type);
    if (ruleIds != null) {
      request.add("rule_id_list", WxCpGsonBuilder.create().toJsonTree(ruleIds));
    }
    return postSheetPrivilege(WEDOC_SMARTSHEET_GET_SHEET_PRIV, request, WxCpDocSmartSheetRuleList.class);
  }

  @Override
  public WxCpBaseResp smartSheetUpdateSheetPrivilege(@NonNull WxCpDocSmartSheetPrivilegeRequest request)
    throws WxErrorException {
    return postSheetPrivilege(WEDOC_SMARTSHEET_UPDATE_SHEET_PRIV, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpDocSmartSheetRuleResult smartSheetCreatePrivilegeRule(String docId, String name)
    throws WxErrorException {
    if (StringUtils.isBlank(docId) || StringUtils.isBlank(name)) {
      throw new IllegalArgumentException("docId和name不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("docid", docId);
    request.addProperty("name", name);
    return postSheetPrivilege(WEDOC_SMARTSHEET_CREATE_RULE, request, WxCpDocSmartSheetRuleResult.class);
  }

  private void addPrivilegeMembers(JsonObject request, String key, List<String> userIds) {
    if (userIds != null && !userIds.isEmpty()) {
      JsonObject range = new JsonObject();
      range.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
      request.add(key, range);
    }
  }

  @Override
  public WxCpBaseResp smartSheetModifyPrivilegeRuleMembers(
    String docId, long ruleId, List<String> addUserIds,
    List<String> deleteUserIds)
    throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("docid", docId);
    request.addProperty("rule_id", ruleId);
    addPrivilegeMembers(request, "add_member_range", addUserIds);
    addPrivilegeMembers(request, "del_member_range", deleteUserIds);
    return postSheetPrivilege(WEDOC_SMARTSHEET_MOD_RULE_MEMBER, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp smartSheetDeletePrivilegeRules(String docId, List<Long> ruleIds) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId不能为空");
    }
    if (ruleIds == null || ruleIds.isEmpty()) {
      throw new IllegalArgumentException("待删除的规则 ID 列表不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("docid", docId);
    request.add("rule_id_list", WxCpGsonBuilder.create().toJsonTree(ruleIds));
    return postSheetPrivilege(WEDOC_SMARTSHEET_DELETE_RULE, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpWeDocVipResult batchDeleteVipUsers(List<String> userIds) throws WxErrorException {
    if (userIds == null || userIds.isEmpty() || userIds.size() > 100
      || userIds.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("须提供1到100个非空成员ID");
    }
    JsonObject request = new JsonObject();
    request.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return WxCpGsonBuilder.create().fromJson(postAndSanitize(WEDOC_VIP_BATCH_DEL, request.toString()), WxCpWeDocVipResult.class);
  }

  @Override
  public WxCpWeDocVipPage listVipUsers(String cursor, Integer limit) throws WxErrorException {
    JsonObject request = new JsonObject();
    if (cursor != null) {
      request.addProperty("cursor", cursor);
    }
    if (limit != null) {
      if (limit < 1 || limit > 200) {
        throw new IllegalArgumentException("每页账号数量应为1到200");
      }
      request.addProperty("limit", limit);
    }
    return WxCpGsonBuilder.create().fromJson(postAndSanitize(WEDOC_VIP_LIST, request.toString()), WxCpWeDocVipPage.class);
  }

  @Override
  public WxCpDocDocumentGetResult documentGet(String docId) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("docid", docId);
    return WxCpDocDocumentGetResult.fromJson(postAndSanitize(WEDOC_DOCUMENT_GET, request.toString()));
  }

  @Override
  public WxCpBaseResp documentBatchUpdate(@NonNull WxCpDocDocumentBatchUpdateRequest request)
    throws WxErrorException {
    request.validate();
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_DOCUMENT_BATCH_UPDATE, request.toJson()));
  }

  @Override
  public WxCpDocBase64ImageUploadResult docImageUpload(String docId, String base64Content) throws WxErrorException {
    if (StringUtils.isBlank(docId)) {
      throw new IllegalArgumentException("docId 不能为空");
    }
    if (StringUtils.isBlank(base64Content)) {
      throw new IllegalArgumentException("base64Content 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("docid", docId);
    body.addProperty("base64_content", base64Content);
    return WxCpDocBase64ImageUploadResult.fromJson(postAndSanitize(WEDOC_IMAGE_UPLOAD, body.toString()));
  }

  @Override
  public WxCpDocFileUploadResult docFileUpload(@NonNull WxCpDocFileUploadRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId 不能为空");
    }
    validateDocFileName(request.getFileName());
    validateDocFileBase64(request.getFileBase64Content());
    return WxCpDocFileUploadResult.fromJson(postAndSanitize(WEDOC_FILE_UPLOAD, request.toJson()));
  }

  private static void validateDocFileBase64(String fileBase64Content) {
    if (StringUtils.isBlank(fileBase64Content)) {
      throw new IllegalArgumentException("fileBase64Content 不能为空");
    }
    String normalized = StringUtils.deleteWhitespace(fileBase64Content);
    final int maxBytes = 10 * 1024 * 1024;
    if (normalized.length() > (maxBytes / 3 + 1) * 4) {
      throw new IllegalArgumentException("fileBase64Content 解码后大小不能超过 10MB");
    }
    byte[] decoded;
    try {
      decoded = Base64.getDecoder().decode(normalized);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("fileBase64Content 不是合法的 Base64 字符串", e);
    }
    if (decoded.length == 0 || decoded.length > maxBytes) {
      throw new IllegalArgumentException("fileBase64Content 解码后大小必须在 1 字节到 10MB 之间");
    }
  }

  @Override
  public WxCpDocFileUploadInitResult docFileUploadInit(@NonNull WxCpDocFileUploadInitRequest request)
    throws WxErrorException {
    if (StringUtils.isBlank(request.getDocId())) {
      throw new IllegalArgumentException("docId 不能为空");
    }
    validateDocFileName(request.getFileName());
    if (request.getSize() == null || request.getSize() <= 0) {
      throw new IllegalArgumentException("size 必须大于 0");
    }
    if (request.getBlockSha() == null || request.getBlockSha().isEmpty()) {
      throw new IllegalArgumentException("blockSha 不能为空");
    }
    return WxCpDocFileUploadInitResult.fromJson(postAndSanitize(WEDOC_FILE_UPLOAD_INIT, request.toJson()));
  }

  @Override
  public WxCpBaseResp docFileUploadPart(@NonNull WxCpDocFileUploadPartRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getUploadKey())) {
      throw new IllegalArgumentException("uploadKey 不能为空");
    }
    if (request.getIndex() == null || request.getIndex() < 1) {
      throw new IllegalArgumentException("index 必须大于等于 1");
    }
    if (StringUtils.isBlank(request.getFileBase64Content())) {
      throw new IllegalArgumentException("fileBase64Content 不能为空");
    }
    return WxCpBaseResp.fromJson(postAndSanitize(WEDOC_FILE_UPLOAD_PART, request.toJson()));
  }

  @Override
  public WxCpDocFileUploadResult docFileUploadFinish(String uploadKey) throws WxErrorException {
    if (StringUtils.isBlank(uploadKey)) {
      throw new IllegalArgumentException("uploadKey 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("upload_key", uploadKey);
    return WxCpDocFileUploadResult.fromJson(postAndSanitize(WEDOC_FILE_UPLOAD_FINISH, body.toString()));
  }

  private static void validateDocFileName(String fileName) {
    if (StringUtils.isBlank(fileName)) {
      throw new IllegalArgumentException("fileName 不能为空");
    }
    int weightedLength = 0;
    for (int i = 0; i < fileName.length(); i++) {
      weightedLength += (fileName.charAt(i) <= 0x7F) ? 1 : 2;
      if (weightedLength > 255) {
        throw new IllegalArgumentException("fileName 长度不能超过 255 个字符（英文 1、汉字 2）");
      }
    }
  }

  @Override
  public WxCpDocSmartSheetWebhookResult smartSheetWebhookAddRecords(
      String webhookUrl, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    if (request == null || request.getAddRecords() == null || request.getAddRecords().isEmpty()) {
      throw new IllegalArgumentException("add_records 不能为空");
    }
    return executeSmartSheetWebhook(webhookUrl, request);
  }

  @Override
  public WxCpDocSmartSheetWebhookResult smartSheetWebhookAddRecordsByKey(
      String key, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    return smartSheetWebhookAddRecords(buildSmartSheetWebhookUrlByKey(key), request);
  }

  @Override
  public WxCpDocSmartSheetWebhookResult smartSheetWebhookUpdateRecords(
      String webhookUrl, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    if (request == null || request.getUpdateRecords() == null || request.getUpdateRecords().isEmpty()) {
      throw new IllegalArgumentException("update_records 不能为空");
    }
    for (WxCpDocSmartSheetWebhookRequest.UpdateRecord record : request.getUpdateRecords()) {
      if (record == null || StringUtils.isBlank(record.getRecordId())) {
        throw new IllegalArgumentException("update_records.record_id 不能为空");
      }
    }
    return executeSmartSheetWebhook(webhookUrl, request);
  }

  @Override
  public WxCpDocSmartSheetWebhookResult smartSheetWebhookUpdateRecordsByKey(
      String key, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    return smartSheetWebhookUpdateRecords(buildSmartSheetWebhookUrlByKey(key), request);
  }

  private String buildSmartSheetWebhookUrlByKey(String key) {
    if (StringUtils.isBlank(key)) {
      throw new IllegalArgumentException("webhook key 不能为空");
    }
    String encodedKey;
    try {
      encodedKey = URLEncoder.encode(key.trim(), StandardCharsets.UTF_8.name());
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException("UTF-8 编码不可用", e);
    }
    String baseUrl = this.cpService.getWxCpConfigStorage().getApiUrl(WEDOC_SMARTSHEET_WEBHOOK);
    return baseUrl + (baseUrl.contains("?") ? "&" : "?") + "key=" + encodedKey;
  }

  private WxCpDocSmartSheetWebhookResult executeSmartSheetWebhook(
      String webhookUrl, WxCpDocSmartSheetWebhookRequest request) throws WxErrorException {
    if (StringUtils.isBlank(webhookUrl)) {
      throw new IllegalArgumentException("webhookUrl 不能为空");
    }
    String trimmedUrl = webhookUrl.trim();
    if (!trimmedUrl.startsWith("https://") && !trimmedUrl.startsWith("http://")) {
      throw new IllegalArgumentException("webhookUrl 格式不合法");
    }
    try {
      String responseContent = this.cpService.postWithoutToken(trimmedUrl, request.toJson());
      return WxCpDocSmartSheetWebhookResult.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String path, String requestJson) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(url, requestJson);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
