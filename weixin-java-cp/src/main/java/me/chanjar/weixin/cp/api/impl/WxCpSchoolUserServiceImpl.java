package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpSchoolUserService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.bean.school.user.*;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContact.*;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.School.*;

/**
 * 企业微信家校沟通相关接口.
 * https://developer.work.weixin.qq.com/document/path/91638
 *
 * @author <a href="https://github.com/0katekate0">Wang_Wong</a> created on : 2022/6/18 9:10
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpSchoolUserServiceImpl implements WxCpSchoolUserService {

  private final WxCpService cpService;

  @Override
  public WxCpOauth2UserInfo getUserInfo(@NonNull String code) throws WxErrorException {
    return cpService.getOauth2Service().getUserInfo(code);
  }

  @Override
  public WxCpOauth2UserInfo getSchoolUserInfo(@NonNull String code) throws WxErrorException {
    return cpService.getOauth2Service().getSchoolUserInfo(code);
  }

  @Override
  public WxCpBaseResp createStudent(@NonNull String studentUserId, @NonNull String name,
                                    @NonNull List<Integer> departments) throws WxErrorException {
    return createStudent(studentUserId, name, departments, null, null);
  }

  @Override
  public WxCpBaseResp createStudent(@NonNull String studentUserId, @NonNull String name,
                                    @NonNull List<Integer> departments, String mobile,
                                    Boolean toInvite) throws WxErrorException {
    requireNotBlank(studentUserId, "studentUserId");
    requireNotBlank(name, "name");
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("student_userid", studentUserId);
    jsonObject.addProperty("name", name);
    if (StringUtils.isNotBlank(mobile)) {
      jsonObject.addProperty("mobile", mobile);
    }
    if (toInvite != null) {
      jsonObject.addProperty("to_invite", toInvite);
    }
    JsonArray jsonArray = new JsonArray();
    for (Integer depart : departments) {
      if (depart != null) {
        jsonArray.add(new JsonPrimitive(depart));
      }
    }
    jsonObject.add("department", jsonArray);
    String responseContent = postAndSanitize(CREATE_STUDENT, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBatchResultList batchCreateStudent(@NonNull WxCpBatchCreateStudentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(BATCH_CREATE_STUDENT, request.toJson());
    return WxCpBatchResultList.fromJson(responseContent);
  }

  @Override
  public WxCpBatchResultList batchDeleteStudent(@NonNull WxCpBatchDeleteStudentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(BATCH_DELETE_STUDENT, request.toJson());
    return WxCpBatchResultList.fromJson(responseContent);
  }

  @Override
  public WxCpBatchResultList batchUpdateStudent(@NonNull WxCpBatchUpdateStudentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(BATCH_UPDATE_STUDENT, request.toJson());
    return WxCpBatchResultList.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp deleteStudent(@NonNull String studentUserId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(DELETE_STUDENT)
      + encodeRequiredParam(studentUserId, "studentUserId");
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp updateStudent(@NonNull String studentUserId, String newStudentUserId, String name,
                                    List<Integer> departments) throws WxErrorException {
    return updateStudent(studentUserId, newStudentUserId, name, departments, null);
  }

  @Override
  public WxCpBaseResp updateStudent(@NonNull String studentUserId, String newStudentUserId, String name,
                                    List<Integer> departments, String mobile) throws WxErrorException {
    requireNotBlank(studentUserId, "studentUserId");
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("student_userid", studentUserId);
    if (StringUtils.isNotEmpty(newStudentUserId)) {
      jsonObject.addProperty("new_student_userid", newStudentUserId);
    }
    if (StringUtils.isNotEmpty(name)) {
      jsonObject.addProperty("name", name);
    }
    if (StringUtils.isNotBlank(mobile)) {
      jsonObject.addProperty("mobile", mobile);
    }
    if (departments != null && !departments.isEmpty()) {
      JsonArray jsonArray = new JsonArray();
      for (Integer depart : departments) {
        if (depart != null) {
          jsonArray.add(new JsonPrimitive(depart));
        }
      }
      jsonObject.add("department", jsonArray);
    }
    String responseContent = postAndSanitize(UPDATE_STUDENT, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp createParent(@NonNull WxCpCreateParentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(CREATE_PARENT, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBatchResultList batchCreateParent(@NonNull WxCpBatchCreateParentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(BATCH_CREATE_PARENT, request.toJson());
    return WxCpBatchResultList.fromJson(responseContent);
  }

  @Override
  public WxCpBatchResultList batchDeleteParent(@NonNull String... userIdList) throws WxErrorException {
    if (userIdList.length == 0) {
      throw new IllegalArgumentException("userIdList 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();
    for (String userId : userIdList) {
      requireNotBlank(userId, "userIdList元素");
      jsonArray.add(new JsonPrimitive(userId));
    }
    jsonObject.add("useridlist", jsonArray);
    String responseContent = postAndSanitize(BATCH_DELETE_PARENT, jsonObject.toString());
    return WxCpBatchResultList.fromJson(responseContent);
  }

  @Override
  public WxCpBatchResultList batchUpdateParent(@NonNull WxCpBatchUpdateParentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(BATCH_UPDATE_PARENT, request.toJson());
    return WxCpBatchResultList.fromJson(responseContent);
  }

  @Override
  public WxCpUserResult getUser(@NonNull String userId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_USER)
      + encodeRequiredParam(userId, "userId");
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpUserResult.fromJson(responseContent);
  }

  @Override
  public WxCpUserListResult getUserList(@NonNull Integer departmentId, Integer fetchChild) throws WxErrorException {
    String templateUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_USER_LIST);
    int qIdx = templateUrl.indexOf('?');
    String basePath = qIdx >= 0 ? templateUrl.substring(0, qIdx) : templateUrl;
    StringBuilder apiUrl = new StringBuilder(basePath).append("?department_id=").append(departmentId);
    if (fetchChild != null) {
      apiUrl.append("&fetch_child=").append(fetchChild);
    }
    String responseContent = getUrlAndSanitize(apiUrl.toString());
    return WxCpUserListResult.fromJson(responseContent);
  }

  @Override
  public WxCpListParentResult getUserListParent(@NonNull Integer departmentId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_USER_LIST_PARENT) + departmentId;
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpListParentResult.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp updateParent(@NonNull WxCpUpdateParentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(UPDATE_PARENT, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp deleteParent(@NonNull String userId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(DELETE_PARENT)
      + encodeRequiredParam(userId, "userId");
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp setArchSyncMode(@NonNull Integer archSyncMode) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("arch_sync_mode", archSyncMode);
    String responseContent = postAndSanitize(SET_ARCH_SYNC_MODE, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpCreateDepartment createDepartment(@NonNull WxCpCreateDepartmentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(DEPARTMENT_CREATE, request.toJson());
    return WxCpCreateDepartment.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp updateDepartment(@NonNull WxCpUpdateDepartmentRequest request) throws WxErrorException {
    String responseContent = postAndSanitize(DEPARTMENT_UPDATE, request.toJson());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp deleteDepartment(Integer id) throws WxErrorException {
    if (id == null) {
      throw new IllegalArgumentException("id 不能为空");
    }
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(DEPARTMENT_DELETE) + id;
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp setSubscribeMode(@NonNull Integer subscribeMode) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("subscribe_mode", subscribeMode);
    String responseContent = postAndSanitize(SET_SUBSCRIBE_MODE, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public Integer getSubscribeMode() throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_SUBSCRIBE_MODE);
    String responseContent = getUrlAndSanitize(apiUrl);
    return GsonParser.parse(responseContent).get("subscribe_mode").getAsInt();
  }

  @Override
  public WxCpExternalContact getExternalContact(@NonNull String externalUserId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(EXTERNAL_CONTACT_GET)
      + encodeRequiredParam(externalUserId, "externalUserId");
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpExternalContact.fromJson(responseContent);
  }

  @Override
  public WxCpAllowScope getAllowScope(@NonNull Integer agentId) throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_ALLOW_SCOPE) + agentId;
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpAllowScope.fromJson(responseContent);
  }

  @Override
  public String convertToOpenId(@NonNull String externalUserId) throws WxErrorException {
    return cpService.getExternalContactService().convertToOpenid(externalUserId);
  }

  @Override
  public WxCpDepartmentList listDepartment(Integer id) throws WxErrorException {
    String apiUrl = Objects.isNull(id) ? this.cpService.getWxCpConfigStorage().getApiUrl(DEPARTMENT_LIST) : String.format("%s?id=%s", this.cpService.getWxCpConfigStorage().getApiUrl(DEPARTMENT_LIST), id);
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpDepartmentList.fromJson(responseContent);
  }

  @Override
  public WxCpSubscribeQrCode getSubscribeQrCode() throws WxErrorException {
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_SUBSCRIBE_QR_CODE);
    String responseContent = getUrlAndSanitize(apiUrl);
    return WxCpSubscribeQrCode.fromJson(responseContent);
  }

  @Override
  public WxCpSetUpgradeInfo setUpgradeInfo(Long upgradeTime, Integer upgradeSwitch) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    if (upgradeTime != null) {
      jsonObject.addProperty("upgrade_time", upgradeTime);
    }
    if (upgradeSwitch != null) {
      jsonObject.addProperty("upgrade_switch", upgradeSwitch);
    }
    String responseContent = postAndSanitize(SET_UPGRADE_INFO, jsonObject.toString());
    return WxCpSetUpgradeInfo.fromJson(responseContent);
  }

  @Override
  public Integer getChatCreateMode() throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(GET_CHAT_CREATE_MODE);
    String response = getUrlAndSanitize(url);
    return GsonParser.parse(response).get("create_mode").getAsInt();
  }

  @Override
  public WxCpBaseResp setChatCreateMode(Integer createMode) throws WxErrorException {
    if (createMode == null) {
      throw new IllegalArgumentException("createMode 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("create_mode", createMode);
    return WxCpBaseResp.fromJson(postAndSanitize(SET_CHAT_CREATE_MODE, request.toString()));
  }

  @Override
  public WxCpSchoolBatchToExternalUserIdResult batchToExternalUserid(List<String> mobiles) throws WxErrorException {
    if (mobiles == null || mobiles.isEmpty()) {
      throw new IllegalArgumentException("mobiles 不能为空");
    }
    JsonObject request = new JsonObject();
    JsonArray array = new JsonArray();
    for (String mobile : mobiles) {
      if (StringUtils.isNotBlank(mobile)) {
        array.add(new JsonPrimitive(mobile));
      }
    }
    if (array.size() == 0) {
      throw new IllegalArgumentException("mobiles 不能为空");
    }
    request.add("mobiles", array);
    return WxCpSchoolBatchToExternalUserIdResult.fromJson(postAndSanitize(BATCH_TO_EXTERNAL_USERID, request.toString()));
  }

  @Override
  public WxCpBaseResp setTeacherViewMode(Integer viewMode) throws WxErrorException {
    if (viewMode == null || (viewMode != 1 && viewMode != 2)) {
      throw new IllegalArgumentException("viewMode 必须为 1 或 2");
    }
    JsonObject request = new JsonObject();
    request.addProperty("view_mode", viewMode);
    return WxCpBaseResp.fromJson(postAndSanitize(SET_TEACHER_VIEW_MODE, request.toString()));
  }

  @Override
  public Integer getTeacherViewMode() throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(GET_TEACHER_VIEW_MODE);
    String response = getUrlAndSanitize(url);
    return GsonParser.parse(response).get("view_mode").getAsInt();
  }

  private static void requireNotBlank(String value, String fieldName) {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException(fieldName + " 不能为空");
    }
  }

  private static String encodeRequiredParam(String value, String fieldName) {
    requireNotBlank(value, fieldName);
    try {
      return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException("UTF-8 encoding not supported", e);
    }
  }

  private String getUrlAndSanitize(String fullUrl) throws WxErrorException {
    try {
      return this.cpService.get(fullUrl, null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String path, String body) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(url, body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
