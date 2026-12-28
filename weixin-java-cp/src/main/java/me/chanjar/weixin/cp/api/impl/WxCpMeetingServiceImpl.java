package me.chanjar.weixin.cp.api.impl;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpMeetingService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeeting;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingAdvancedLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingAttendees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBackgroundImage;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBackgrounds;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBasicLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCallout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCalloutStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingControlSettings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCreateResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingCustomerLinks;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingDeviceStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollee;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentApproval;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentConfig;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentConfigResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentDeletion;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentIds;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollmentImport;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingEnrollments;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingGuests;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingInvitees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayoutTemplates;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayouts;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingMraAddress;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingMraStatus;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingNickname;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingParticipant;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhone;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPhoneMembers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollDetail;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollTheme;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollThemeResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPolls;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingQuality;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRealtimeAttendees;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordFile;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordFiles;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordQuery;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordSharing;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordStatistics;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomCall;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomConfig;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomControllers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomDevices;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomInfo;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomInventory;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRoomResponse;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRooms;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingStartRecords;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscript;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscriptParagraphs;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscriptSearch;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingUpdateResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingUserLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipJob;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipJobResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingVipUsers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingWaitingRoomUsers;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpRoomMeetings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpUserMeetingIdResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinar;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinarGuests;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpWebinarRequest;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * 企业微信会议接口。
 * 企业和开发者通过会议接口可以便捷地预定及管理会议，用于小组周会、部门例会等场景。
 * 调用接口的应用自动成为会议创建者，也可指定成员作为会议管理员辅助管理。
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93626
 *
 * @author <a href="https://github.com/wangmeng3486">wangmeng3486</a> created on  2023-01-31
 */
@RequiredArgsConstructor
public class WxCpMeetingServiceImpl implements WxCpMeetingService {
  private final WxCpService cpService;

  @Override
  public String create(WxCpMeeting meeting) throws WxErrorException {
    return this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(MEETING_ADD),
      reservationBody(meeting, false).toString());
  }

  @Override
  public WxCpMeetingUpdateResult update(WxCpMeeting meeting) throws WxErrorException {
    final String response = this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(MEETING_UPDATE),
      reservationBody(meeting, true).toString());
    return WxCpGsonBuilder.create().fromJson(response, WxCpMeetingUpdateResult.class);
  }

  @Override
  public void cancel(String meetingId) throws WxErrorException {
    this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(MEETING_CANCEL),
      WxCpGsonBuilder.create().toJson(ImmutableMap.of("meetingid", meetingId)));
  }

  @Override
  public WxCpMeeting getDetail(String meetingId) throws WxErrorException {
    final String response = this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(MEETING_DETAIL),
      WxCpGsonBuilder.create().toJson(ImmutableMap.of("meetingid", meetingId)));
    return WxCpGsonBuilder.create().fromJson(response, WxCpMeeting.class);
  }

  @Override
  public WxCpUserMeetingIdResult getUserMeetingIds(String userId, String cursor, Integer limit,
                                                   Long beginTime, Long endTime) throws WxErrorException {
    final Map<String, Object> param = new HashMap<>(3);
    param.put("userid", userId);
    if (cursor != null) {
      param.put("cursor", cursor);
    }
    if (limit != null) {
      param.put("limit", limit);
    }
    if (beginTime != null) {
      param.put("begin_time", beginTime);
    }
    if (endTime != null) {
      param.put("end_time", endTime);
    }
    final String response = this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(GET_USER_MEETING_ID),
      WxCpGsonBuilder.create().toJson(param));
    return WxCpGsonBuilder.create().fromJson(response, WxCpUserMeetingIdResult.class);
  }

  private JsonObject meetingRequest(String meetingId) {
    if (StringUtils.isBlank(meetingId)) {
      throw new IllegalArgumentException("会议ID不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("meetingid", meetingId);
    return body;
  }

  private <T> T postMeeting(String path, JsonObject body, Class<T> resultType) throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(path);
    return WxCpGsonBuilder.create().fromJson(cpService.post(url, body.toString()), resultType);
  }

  @Override
  public WxCpMeetingCustomerLinks getCustomerShortUrls(String meetingId) throws WxErrorException {
    return postMeeting(MEETING_GET_CUSTOMER_SHORT_URLS, meetingRequest(meetingId), WxCpMeetingCustomerLinks.class);
  }

  private void page(JsonObject body, String cursor, Integer limit, int maximum) {
    if (cursor != null) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      if (limit < 1 || limit > maximum) {
        throw new IllegalArgumentException("每页数量须在1到" + maximum + "之间");
      }
      body.addProperty("limit", limit);
    }
  }

  @Override
  public WxCpMeetingRealtimeAttendees getRealtimeAttendees(
    String meetingId, String subMeetingId, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (subMeetingId != null) {
      body.addProperty("sub_meetingid", subMeetingId);
    }
    page(body, cursor, limit, 50);
    return postMeeting(MEETING_GET_REALTIME_ATTENDEES, body, WxCpMeetingRealtimeAttendees.class);
  }

  @Override
  public void setNicknames(String meetingId, List<WxCpMeetingNickname> users) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (users == null || users.isEmpty()) {
      throw new IllegalArgumentException("请指定被操作成员");
    }
    for (WxCpMeetingNickname user : users) {
      if (user == null || StringUtils.isBlank(user.getTmpOpenId()) || user.getInstanceId() == null) {
        throw new IllegalArgumentException("须指定成员临时ID和终端类型");
      }
      String nickname = user.getNickname();
      if (nickname != null && nickname.codePointCount(0, nickname.length()) > 20) {
        throw new IllegalArgumentException("成员昵称最多20个字符");
      }
    }
    // 按官方请求示例发送 operated_users。
    body.add("operated_users", WxCpGsonBuilder.create().toJsonTree(users));
    cpService.post(cpService.getWxCpConfigStorage().getApiUrl(MEETING_SET_NICKNAMES), body.toString());
  }

  private WxCpMeetingEnrollments listEnrollments(String path, String meetingId, Integer status,
                                                 String cursor, Integer limit) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (status != null) {
      if (status < 0 || status > 3) {
        throw new IllegalArgumentException("报名审批状态应为0到3");
      }
      body.addProperty("status", status);
    }
    page(body, cursor, limit, 50);
    return postMeeting(path, body, WxCpMeetingEnrollments.class);
  }

  @Override
  public WxCpMeetingEnrollments getWebinarEnrollments(
    String meetingId, Integer status, String cursor, Integer limit) throws WxErrorException {
    return listEnrollments(MEETING_GET_WEBINAR_ENROLLMENTS, meetingId, status, cursor, limit);
  }

  @Override
  public WxCpMeetingEnrollments getEnrollments(
    String meetingId, Integer status, String cursor, Integer limit) throws WxErrorException {
    return listEnrollments(MEETING_GET_ENROLLMENTS, meetingId, status, cursor, limit);
  }

  private void timeRange(JsonObject body, Long startTime, Long endTime, int maxDays) {
    if (startTime != null) {
      checkTimestamp(startTime);
      body.addProperty("start_time", startTime);
    }
    if (endTime != null) {
      checkTimestamp(endTime);
      body.addProperty("end_time", endTime);
    }
    if (startTime != null && endTime != null && (endTime < startTime || endTime - startTime > maxDays * 86400L)) {
      throw new IllegalArgumentException("时间区间须按先后顺序且不超过" + maxDays + "天");
    }
  }

  private void checkTimestamp(long time) {
    if (time < 0 || time > 0xffffffffL) {
      throw new IllegalArgumentException("时间戳须为非负的32位无符号秒数");
    }
  }

  @Override
  public WxCpRoomMeetings getRoomMeetings(
    String meetingRoomId, String roomsId, Long startTime, Long endTime, String cursor, Integer limit)
    throws WxErrorException {
    boolean byRoom = StringUtils.isNotBlank(meetingRoomId);
    if (byRoom == StringUtils.isNotBlank(roomsId)) {
      throw new IllegalArgumentException("请指定会议室ID或设备ID中的一个");
    }
    JsonObject body = new JsonObject();
    body.addProperty(byRoom ? "meeting_room_id" : "rooms_id", byRoom ? meetingRoomId : roomsId);
    timeRange(body, startTime, endTime, 90);
    page(body, cursor, limit, 20);
    return postMeeting(MEETING_GET_ROOM_MEETINGS, body, WxCpRoomMeetings.class);
  }

  @Override
  public WxCpMeetingAttendees getAttendees(
    String meetingId, String subMeetingId, Long startTime, Long endTime, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (subMeetingId != null) {
      body.addProperty("sub_meetingid", subMeetingId);
    }
    timeRange(body, startTime, endTime, 31);
    page(body, cursor, limit, 100);
    return postMeeting(MEETING_GET_ATTENDEES, body, WxCpMeetingAttendees.class);
  }

  private void checkIds(List<String> ids) {
    if (ids == null || ids.isEmpty() || ids.stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("ID列表及其中的ID不能为空");
    }
  }

  private WxCpMeetingEnrollmentIds queryEnrollmentIds(String path, String meetingId, List<String> tmpOpenIds,
                                                       Integer sortingRules) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkIds(tmpOpenIds);
    if (tmpOpenIds.size() > 500) {
      throw new IllegalArgumentException("一次最多查询500个成员");
    }
    if (sortingRules != null) {
      if (sortingRules != 1 && sortingRules != 2) {
        throw new IllegalArgumentException("排序规则应为1或2");
      }
      body.addProperty("sorting_rules", sortingRules);
    }
    body.add("tmp_openid_list", WxCpGsonBuilder.create().toJsonTree(tmpOpenIds));
    return postMeeting(path, body, WxCpMeetingEnrollmentIds.class);
  }

  @Override
  public WxCpMeetingEnrollmentIds getEnrollmentIds(
    String meetingId, List<String> tmpOpenIds, Integer sortingRules) throws WxErrorException {
    return queryEnrollmentIds(MEETING_GET_ENROLLMENT_IDS, meetingId, tmpOpenIds, sortingRules);
  }

  @Override
  public WxCpMeetingEnrollmentIds getWebinarEnrollmentIds(
    String meetingId, List<String> tmpOpenIds, Integer sortingRules) throws WxErrorException {
    return queryEnrollmentIds(MEETING_GET_WEBINAR_ENROLLMENT_IDS, meetingId, tmpOpenIds, sortingRules);
  }

  private WxCpMeetingEnrollmentApproval approve(String path, String meetingId, List<String> enrollIds,
                                                 int action) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkIds(enrollIds);
    if (action < 1 || action > 3) {
      throw new IllegalArgumentException("审批动作应为1到3");
    }
    body.addProperty("action", action);
    body.add("enroll_id_list", WxCpGsonBuilder.create().toJsonTree(enrollIds));
    return postMeeting(path, body, WxCpMeetingEnrollmentApproval.class);
  }

  @Override
  public WxCpMeetingEnrollmentApproval approveEnrollments(
    String meetingId, List<String> enrollIds, int action) throws WxErrorException {
    return approve(MEETING_APPROVE_ENROLLMENTS, meetingId, enrollIds, action);
  }

  @Override
  public WxCpMeetingEnrollmentApproval approveWebinarEnrollments(
    String meetingId, List<String> enrollIds, int action) throws WxErrorException {
    return approve(MEETING_APPROVE_WEBINAR_ENROLLMENTS, meetingId, enrollIds, action);
  }

  private JsonArray idObjects(String key, List<String> ids) {
    JsonArray array = new JsonArray();
    for (String id : ids) {
      JsonObject entry = new JsonObject();
      entry.addProperty(key, id);
      array.add(entry);
    }
    return array;
  }

  private WxCpMeetingEnrollmentDeletion removeEnrollments(String path, String meetingId, List<String> enrollIds)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkIds(enrollIds);
    body.add("enroll_id_list", idObjects("enroll_id", enrollIds));
    return postMeeting(path, body, WxCpMeetingEnrollmentDeletion.class);
  }

  @Override
  public WxCpMeetingEnrollmentDeletion deleteEnrollments(
    String meetingId, List<String> enrollIds) throws WxErrorException {
    return removeEnrollments(MEETING_DELETE_ENROLLMENTS, meetingId, enrollIds);
  }

  @Override
  public WxCpMeetingEnrollmentDeletion deleteWebinarEnrollments(
    String meetingId, List<String> enrollIds) throws WxErrorException {
    return removeEnrollments(MEETING_DELETE_WEBINAR_ENROLLMENTS, meetingId, enrollIds);
  }

  private WxCpMeetingEnrollmentImport importMembers(String path, String meetingId, List<WxCpMeetingEnrollee> members)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (members == null || members.isEmpty()) {
      throw new IllegalArgumentException("报名成员列表不能为空");
    }
    for (WxCpMeetingEnrollee member : members) {
      if (member == null || (StringUtils.isBlank(member.getUserId()) && StringUtils.isBlank(member.getPhoneNumber()))) {
        throw new IllegalArgumentException("请提供成员ID或手机号");
      }
      if (StringUtils.isNotBlank(member.getPhoneNumber()) && StringUtils.isBlank(member.getArea())) {
        throw new IllegalArgumentException("使用手机号导入时须提供国家或地区代码");
      }
    }
    body.add("enroll_list", WxCpGsonBuilder.create().toJsonTree(members));
    return postMeeting(path, body, WxCpMeetingEnrollmentImport.class);
  }

  @Override
  public WxCpMeetingEnrollmentImport importEnrollments(
    String meetingId, List<WxCpMeetingEnrollee> members) throws WxErrorException {
    return importMembers(MEETING_IMPORT_ENROLLMENTS, meetingId, members);
  }

  @Override
  public WxCpMeetingEnrollmentImport importWebinarEnrollments(
    String meetingId, List<WxCpMeetingEnrollee> members) throws WxErrorException {
    return importMembers(MEETING_IMPORT_WEBINAR_ENROLLMENTS, meetingId, members);
  }

  @Override
  public WxCpMeetingEnrollmentConfig getEnrollmentConfig(String meetingId) throws WxErrorException {
    return postMeeting(MEETING_GET_ENROLLMENT_CONFIG, meetingRequest(meetingId), WxCpMeetingEnrollmentConfig.class);
  }

  @Override
  public WxCpMeetingEnrollmentConfig getWebinarEnrollmentConfig(String meetingId) throws WxErrorException {
    return postMeeting(MEETING_GET_WEBINAR_ENROLLMENT_CONFIG, meetingRequest(meetingId), WxCpMeetingEnrollmentConfig.class);
  }

  private void validateQuestion(WxCpMeetingEnrollmentConfig.Question question) {
    if (question == null || question.getIsRequired() == null
      || (question.getIsRequired() != 1 && question.getIsRequired() != 2)) {
      throw new IllegalArgumentException("每个问题须指定是否必填，1为否，2为是");
    }
    if (question.getSpecialType() != null && question.getSpecialType() > 1) {
      return;
    }
    checkQuestionLength(question.getQuestionTitle());
    if (question.getOptionList() == null || Integer.valueOf(3).equals(question.getQuestionType())) {
      return;
    }
    if (question.getOptionList().size() > 8) {
      throw new IllegalArgumentException("每个问题最多8个选项");
    }
    for (WxCpMeetingEnrollmentConfig.Option option : question.getOptionList()) {
      if (option == null) {
        throw new IllegalArgumentException("选项对象不能为空");
      }
      checkQuestionLength(option.getContent());
    }
  }

  private void checkQuestionLength(String value) {
    if (value != null && value.codePointCount(0, value.length()) > 40) {
      throw new IllegalArgumentException("问题标题和选项均不能超过40个字符");
    }
  }

  private WxCpMeetingEnrollmentConfigResult updateEnrollmentConfig(
    String path, String meetingId, WxCpMeetingEnrollmentConfig config) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (config == null) {
      throw new IllegalArgumentException("报名配置不能为空");
    }
    if (config.getQuestionList() != null) {
      config.getQuestionList().forEach(this::validateQuestion);
    }
    JsonObject settings = WxCpGsonBuilder.create().toJsonTree(config).getAsJsonObject();
    // 允许在查询结果上直接修改配置，不回传响应状态。
    settings.remove("errcode");
    settings.remove("errmsg");
    settings.entrySet().forEach(entry -> body.add(entry.getKey(), entry.getValue()));
    return postMeeting(path, body, WxCpMeetingEnrollmentConfigResult.class);
  }

  @Override
  public WxCpMeetingEnrollmentConfigResult setEnrollmentConfig(
    String meetingId, WxCpMeetingEnrollmentConfig config) throws WxErrorException {
    return updateEnrollmentConfig(MEETING_SET_ENROLLMENT_CONFIG, meetingId, config);
  }

  @Override
  public WxCpMeetingEnrollmentConfigResult setWebinarEnrollmentConfig(
    String meetingId, WxCpMeetingEnrollmentConfig config) throws WxErrorException {
    return updateEnrollmentConfig(MEETING_SET_WEBINAR_ENROLLMENT_CONFIG, meetingId, config);
  }

  @Override
  public WxCpMeetingCustomerLinks createCustomerShortUrl(String meetingId, String userData)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (userData == null) {
      throw new IllegalArgumentException("用户专属字段不能为空");
    }
    JsonObject payload = new JsonObject();
    payload.addProperty("ver", "1.0");
    payload.addProperty("userData", userData);
    String data = Base64.getEncoder().encodeToString(payload.toString().getBytes(StandardCharsets.UTF_8));
    if (data.length() > 256) {
      throw new IllegalArgumentException("用户专属字段编码后最多256字节");
    }
    body.addProperty("customer_data", data);
    JsonObject response = postMeeting(MEETING_CREATE_CUSTOMER_SHORT_URL, body, JsonObject.class);
    // 创建接口示例返回单个对象，字段表标注为数组，统一为查询接口的列表。
    JsonElement links = response.remove("meeting_short_url_customer_data");
    if (links != null && !links.isJsonNull()) {
      if (links.isJsonObject()) {
        JsonArray list = new JsonArray();
        list.add(links);
        links = list;
      }
      response.add("meeting_short_url_customer_data_list", links);
    }
    return WxCpGsonBuilder.create().fromJson(response, WxCpMeetingCustomerLinks.class);
  }

  @Override
  public WxCpMeetingInvitees getInvitees(String meetingId, String cursor) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (cursor != null) {
      body.addProperty("cursor", cursor);
    }
    return postMeeting(MEETING_GET_INVITEES, body, WxCpMeetingInvitees.class);
  }

  @Override
  public void setInvitees(String meetingId, List<String> userIds) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (userIds != null) {
      if (userIds.size() > 2000 || userIds.stream().anyMatch(StringUtils::isBlank)) {
        throw new IllegalArgumentException("受邀成员最多2000人，成员ID不能为空");
      }
      body.add("invitees", idObjects("userid", userIds));
    }
    cpService.post(cpService.getWxCpConfigStorage().getApiUrl(MEETING_SET_INVITEES), body.toString());
  }

  private JsonObject reservationBody(WxCpMeeting meeting, boolean update) {
    JsonObject body = WxCpGsonBuilder.create().toJsonTree(meeting).getAsJsonObject();
    // 详情中的参会记录不能用于邀请。旧调用方使用 attendees.userid 传递邀请名单。
    if (update) {
      body.remove("admin_userid");
      body.remove("guests");
      if (body.has("settings")) {
        body.getAsJsonObject("settings").remove("enable_interpreter");
      }
    } else {
      body.remove("meetingid");
      body.remove("remind_time");
    }
    // 详情结果可能用于修改预约，排除只读信息。
    for (String key : new String[]{"main_department", "status", "meeting_type", "meeting_code", "meeting_link",
      "has_vote", "has_more_sub_meeting", "remain_sub_meetings", "current_sub_meetingid", "sub_meetings",
      "sub_repeat_list"}) {
      body.remove(key);
    }
    if (body.has("settings")) {
      JsonObject settings = body.getAsJsonObject("settings");
      settings.remove("need_password");
      settings.remove("enable_enter_mute_type");
      settings.remove("enable_doc_upload_permission");
      settings.remove("current_hosts");
      settings.remove("co_hosts");
    }
    body.remove("attendees");
    body.remove("invitees");
    WxCpMeeting.Attendees invitees = meeting.getInvitees() != null ? meeting.getInvitees() : meeting.getAttendees();
    if (invitees != null && invitees.getUserId() != null) {
      JsonObject users = new JsonObject();
      users.add("userid", WxCpGsonBuilder.create().toJsonTree(invitees.getUserId()));
      body.add("invitees", users);
    }
    return body;
  }

  @Override
  public WxCpMeetingCreateResult createWithResult(WxCpMeeting meeting) throws WxErrorException {
    if (meeting == null || StringUtils.isBlank(meeting.getAdminUserId()) || StringUtils.isBlank(meeting.getTitle())) {
      throw new IllegalArgumentException("请指定会议管理员和标题");
    }
    return WxCpGsonBuilder.create().fromJson(create(meeting), WxCpMeetingCreateResult.class);
  }

  @Override
  public void cancel(String meetingId, String subMeetingId) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (StringUtils.isBlank(subMeetingId)) {
      throw new IllegalArgumentException("取消单场会议须指定子会议ID");
    }
    body.addProperty("sub_meetingid", subMeetingId);
    cpService.post(cpService.getWxCpConfigStorage().getApiUrl(MEETING_CANCEL), body.toString());
  }

  @Override
  public WxCpMeeting getDetail(String meetingId, String meetingCode, String subMeetingId)
    throws WxErrorException {
    boolean byId = StringUtils.isNotBlank(meetingId);
    if (byId == StringUtils.isNotBlank(meetingCode)) {
      throw new IllegalArgumentException("请指定会议ID或入会码中的一个");
    }
    JsonObject body = new JsonObject();
    body.addProperty(byId ? "meetingid" : "meeting_code", byId ? meetingId : meetingCode);
    if (StringUtils.isNotBlank(subMeetingId)) {
      body.addProperty("sub_meetingid", subMeetingId);
    }
    return postMeeting(MEETING_DETAIL, body, WxCpMeeting.class);
  }

  private WxCpMeetingVipJob submitVipJob(String path, List<String> userIds) throws WxErrorException {
    checkIds(userIds);
    if (userIds.size() > 100) {
      throw new IllegalArgumentException("单次最多操作100名成员");
    }
    JsonObject body = new JsonObject();
    body.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return postMeeting(path, body, WxCpMeetingVipJob.class);
  }

  @Override
  public WxCpMeetingVipJob submitVipAssignment(List<String> userIds) throws WxErrorException {
    return submitVipJob(MEETING_SUBMIT_VIP_ASSIGNMENT, userIds);
  }

  private WxCpMeetingVipJobResult vipJobResult(String path, String jobId) throws WxErrorException {
    if (StringUtils.isBlank(jobId)) {
      throw new IllegalArgumentException("任务ID不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("jobid", jobId);
    return postMeeting(path, body, WxCpMeetingVipJobResult.class);
  }

  @Override
  public WxCpMeetingVipJobResult getVipAssignmentResult(String jobId) throws WxErrorException {
    return vipJobResult(MEETING_GET_VIP_ASSIGNMENT_RESULT, jobId);
  }

  @Override
  public WxCpMeetingVipJob submitVipRevocation(List<String> userIds) throws WxErrorException {
    return submitVipJob(MEETING_SUBMIT_VIP_REVOCATION, userIds);
  }

  @Override
  public WxCpMeetingVipJobResult getVipRevocationResult(String jobId) throws WxErrorException {
    return vipJobResult(MEETING_GET_VIP_REVOCATION_RESULT, jobId);
  }

  @Override
  public WxCpMeetingVipUsers listVipUsers(String cursor, Integer limit) throws WxErrorException {
    JsonObject body = new JsonObject();
    page(body, cursor, limit, 200);
    return postMeeting(MEETING_LIST_VIP_USERS, body, WxCpMeetingVipUsers.class);
  }

  @Override
  public WxCpMeetingStartRecords getStartRecords(
    int type, long beginTime, long endTime, String cursor, Integer limit) throws WxErrorException {
    if (type != 1 && type != 2) {
      throw new IllegalArgumentException("查询类型应为1或2");
    }
    checkTimestamp(beginTime);
    checkTimestamp(endTime);
    if (endTime <= beginTime || endTime - beginTime > 30 * 86400L) {
      throw new IllegalArgumentException("起始时间须早于结束时间且区间不超过30天");
    }
    JsonObject body = new JsonObject();
    body.addProperty("type", type);
    body.addProperty("begin_time", beginTime);
    body.addProperty("end_time", endTime);
    page(body, cursor, limit, 1000);
    return postMeeting(MEETING_GET_START_RECORDS, body, WxCpMeetingStartRecords.class);
  }

  @Override
  public WxCpMeetingWaitingRoomUsers getWaitingRoomUsers(
    String meetingId, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    page(body, cursor, limit, 50);
    return postMeeting(MEETING_GET_WAITING_ROOM_USERS, body, WxCpMeetingWaitingRoomUsers.class);
  }

  @Override
  public WxCpMeetingWaitingRoomUsers getWaitingRoomHistory(
    String meetingId, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    page(body, cursor, limit, 50);
    return postMeeting(MEETING_GET_WAITING_ROOM_HISTORY, body, WxCpMeetingWaitingRoomUsers.class);
  }

  @Override
  public WxCpMeetingDeviceStatus checkDevicesInMeeting(
    String userId, List<String> meetingIds, List<Integer> instanceIds) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("成员ID不能为空");
    }
    checkIds(meetingIds);
    JsonObject body = new JsonObject();
    body.addProperty("userid", userId);
    body.add("meetingid_list", WxCpGsonBuilder.create().toJsonTree(meetingIds));
    if (instanceIds != null) {
      body.add("instance_id_list", WxCpGsonBuilder.create().toJsonTree(instanceIds));
    }
    return postMeeting(MEETING_CHECK_DEVICES_IN_MEETING, body, WxCpMeetingDeviceStatus.class);
  }

  @Override
  public WxCpMeetingGuests getGuests(String meetingId) throws WxErrorException {
    return postMeeting(MEETING_GET_GUESTS, meetingRequest(meetingId), WxCpMeetingGuests.class);
  }

  @Override
  public void setGuests(String meetingId, List<WxCpMeeting.Guest> guests) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (guests == null) {
      throw new IllegalArgumentException("请提供嘉宾列表");
    }
    for (WxCpMeeting.Guest guest : guests) {
      if (guest == null || StringUtils.isBlank(guest.getArea()) || StringUtils.isBlank(guest.getPhoneNumber())) {
        throw new IllegalArgumentException("嘉宾须提供国家或地区代码和手机号");
      }
      String name = guest.getGuestName();
      if (name != null && name.codePointCount(0, name.length()) > 16) {
        throw new IllegalArgumentException("嘉宾姓名最多16个字符");
      }
    }
    body.add("guests", WxCpGsonBuilder.create().toJsonTree(guests));
    cpService.post(cpService.getWxCpConfigStorage().getApiUrl(MEETING_SET_GUESTS), body.toString());
  }

  @Override
  public WxCpMeetingQuality getMeetingQuality(
    String meetingId, String subMeetingId, long startTime, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (subMeetingId != null) {
      body.addProperty("sub_meetingid", subMeetingId);
    }
    checkTimestamp(startTime);
    body.addProperty("start_time", startTime);
    page(body, cursor, limit, 50);
    return postMeeting(MEETING_GET_QUALITY, body, WxCpMeetingQuality.class);
  }

  private void sendMeeting(String path, JsonObject body) throws WxErrorException {
    cpService.post(cpService.getWxCpConfigStorage().getApiUrl(path), body.toString());
  }

  @Override
  public void updateInMeetingSettings(String meetingId, WxCpMeetingControlSettings settings)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (settings == null) {
      throw new IllegalArgumentException("须提供会控设置");
    }
    if (settings.getAllowUnmuteSelf() != null && !Boolean.TRUE.equals(settings.getMuteAll())) {
      throw new IllegalArgumentException("仅在全体静音时可设置是否允许自行解除静音");
    }
    Integer mute = settings.getEnableEnterMute();
    Integer chat = settings.getAllowChat();
    if ((mute != null && (mute < 0 || mute > 2)) || (chat != null && (chat < 0 || chat > 2))) {
      throw new IllegalArgumentException("入会静音和聊天选项应为0到2");
    }
    JsonObject options = WxCpGsonBuilder.create().toJsonTree(settings).getAsJsonObject();
    if (options.entrySet().isEmpty()) {
      throw new IllegalArgumentException("请至少指定一个会控选项");
    }
    options.entrySet().forEach(entry -> body.add(entry.getKey(), entry.getValue()));
    sendMeeting(MEETING_UPDATE_IN_MEETING_SETTINGS, body);
  }

  private JsonObject participant(WxCpMeetingParticipant user) {
    if (user == null || StringUtils.isBlank(user.getTmpOpenId()) || user.getInstanceId() == null) {
      throw new IllegalArgumentException("须指定成员临时ID和终端类型");
    }
    return WxCpGsonBuilder.create().toJsonTree(user).getAsJsonObject();
  }

  private JsonObject userControl(String meetingId, WxCpMeetingParticipant user) {
    JsonObject body = meetingRequest(meetingId);
    body.add("operated_user", participant(user));
    return body;
  }

  @Override
  public void setCoHost(String meetingId, WxCpMeetingParticipant user, boolean action) throws WxErrorException {
    JsonObject body = userControl(meetingId, user);
    body.addProperty("action", action);
    sendMeeting(MEETING_SET_CO_HOST, body);
  }

  @Override
  public void muteUser(String meetingId, WxCpMeetingParticipant user, boolean mute) throws WxErrorException {
    JsonObject body = userControl(meetingId, user);
    // 官方 JSON 示例中 option 为布尔值，operated_user 为单个对象。
    body.addProperty("option", mute);
    sendMeeting(MEETING_MUTE_USER, body);
  }

  @Override
  public void switchUserVideo(String meetingId, WxCpMeetingParticipant user, Boolean video)
    throws WxErrorException {
    JsonObject body = userControl(meetingId, user);
    if (video != null) {
      body.addProperty("video", video);
    }
    sendMeeting(MEETING_SWITCH_USER_VIDEO, body);
  }

  @Override
  public void closeScreenShare(String meetingId, WxCpMeetingParticipant user) throws WxErrorException {
    sendMeeting(MEETING_CLOSE_SCREEN_SHARE, userControl(meetingId, user));
  }

  private JsonObject userControls(String meetingId, List<WxCpMeetingParticipant> users) {
    JsonObject body = meetingRequest(meetingId);
    if (users == null || users.isEmpty()) {
      throw new IllegalArgumentException("请指定被操作的成员列表");
    }
    JsonArray targets = new JsonArray();
    for (WxCpMeetingParticipant user : users) {
      targets.add(participant(user));
    }
    body.add("operated_users", targets);
    return body;
  }

  @Override
  public void manageWaitingRoomUsers(
    String meetingId, List<WxCpMeetingParticipant> users, int operateType, Boolean allowRejoin)
    throws WxErrorException {
    JsonObject body = userControls(meetingId, users);
    if (operateType < 1 || operateType > 3) {
      throw new IllegalArgumentException("等候室操作类型应为1到3");
    }
    body.addProperty("operate_type", operateType);
    if (allowRejoin != null) {
      if (operateType != 3) {
        throw new IllegalArgumentException("仅移出等候室时可设置是否允许再次入会");
      }
      body.addProperty("allow_rejoin", allowRejoin);
    }
    sendMeeting(MEETING_MANAGE_WAITING_ROOM_USERS, body);
  }

  @Override
  public void kickOutUsers(
    String meetingId, List<WxCpMeetingParticipant> users, boolean allowRejoin)
    throws WxErrorException {
    JsonObject body = userControls(meetingId, users);
    body.addProperty("allow_rejoin", allowRejoin);
    sendMeeting(MEETING_KICK_OUT_USERS, body);
  }

  @Override
  public void dismiss(String meetingId, Boolean forceDismiss, Boolean retrieveCode) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (forceDismiss != null) {
      body.addProperty("force_dismiss", forceDismiss ? 1 : 0);
    }
    if (retrieveCode != null) {
      body.addProperty("retrieve_code", retrieveCode ? 1 : 0);
    }
    sendMeeting(MEETING_DISMISS, body);
  }

  @Override
  public WxCpMeetingRecordings listRecordings(WxCpMeetingRecordQuery query) throws WxErrorException {
    if (query == null || query.getStartTime() == null || query.getEndTime() == null) {
      throw new IllegalArgumentException("请指定录制查询条件和起止时间");
    }
    JsonObject body = new JsonObject();
    if (StringUtils.isNotBlank(query.getMeetingId())) {
      body.addProperty("meetingid", query.getMeetingId());
    }
    if (StringUtils.isNotBlank(query.getMeetingCode())) {
      body.addProperty("meeting_code", query.getMeetingCode());
    }
    if (StringUtils.isNotBlank(query.getUserId())) {
      body.addProperty("userid", query.getUserId());
    }
    if (body.entrySet().size() != 1) {
      throw new IllegalArgumentException("会议ID、会议号、成员ID必须指定其中一个");
    }
    timeRange(body, query.getStartTime(), query.getEndTime(), 31);
    page(body, query.getCursor(), query.getLimit(), 20);
    return postMeeting(MEETING_LIST_RECORDINGS, body, WxCpMeetingRecordings.class);
  }

  private JsonObject recordingRequest(String recordId) {
    if (StringUtils.isBlank(recordId)) {
      throw new IllegalArgumentException("会议录制ID不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("meeting_record_id", recordId);
    return body;
  }

  @Override
  public WxCpMeetingRecordStatistics getRecordStatistics(
    String recordId, String meetingId, Long startTime, Long endTime) throws WxErrorException {
    JsonObject body = recordingRequest(recordId);
    if (StringUtils.isNotBlank(meetingId)) {
      body.addProperty("meetingid", meetingId);
    }
    timeRange(body, startTime, endTime, 31);
    return postMeeting(MEETING_GET_RECORD_STATISTICS, body, WxCpMeetingRecordStatistics.class);
  }

  private JsonObject meetingRecording(String meetingId, String recordId) {
    if (StringUtils.isBlank(meetingId)) {
      throw new IllegalArgumentException("会议ID不能为空");
    }
    JsonObject body = recordingRequest(recordId);
    body.addProperty("meetingid", meetingId);
    return body;
  }

  private JsonObject sharingConfig(WxCpMeetingRecordSharing config) {
    JsonObject settings = WxCpGsonBuilder.create().toJsonTree(config).getAsJsonObject();
    if (Boolean.FALSE.equals(config.getEnableSharing()) && settings.entrySet().size() > 1) {
      throw new IllegalArgumentException("关闭共享时不能提供其他共享配置");
    }
    Integer auth = config.getSharingAuthType();
    if (auth != null && (auth < 0 || auth > 5)) {
      throw new IllegalArgumentException("共享权限类型应为0到5");
    }
    if ((Boolean.TRUE.equals(config.getEnablePassword()) && StringUtils.isBlank(config.getPassword()))
      || (Boolean.FALSE.equals(config.getEnablePassword()) && config.getPassword() != null)) {
      throw new IllegalArgumentException("共享密码与密码开关不匹配");
    }
    if (Boolean.TRUE.equals(config.getEnableSharingExpire()) != (config.getSharingExpire() != null)) {
      throw new IllegalArgumentException("到期时间与有效期开关不匹配");
    }
    return settings;
  }

  @Override
  public void updateRecordSharing(
    String meetingId, String recordId, WxCpMeetingRecordSharing config) throws WxErrorException {
    JsonObject body = meetingRecording(meetingId, recordId);
    if (config != null) {
      body.add("sharing_config", sharingConfig(config));
    }
    sendMeeting(MEETING_UPDATE_RECORD_SHARING, body);
  }

  @Override
  public void deleteRecording(String meetingId, String recordId) throws WxErrorException {
    sendMeeting(MEETING_DELETE_RECORDING, meetingRecording(meetingId, recordId));
  }

  private JsonObject recordingFile(String meetingId, String fileId) {
    JsonObject body = meetingRequest(meetingId);
    if (StringUtils.isBlank(fileId)) {
      throw new IllegalArgumentException("录制文件ID不能为空");
    }
    body.addProperty("record_file_id", fileId);
    return body;
  }

  @Override
  public void deleteRecordFile(String meetingId, String fileId) throws WxErrorException {
    sendMeeting(MEETING_DELETE_RECORD_FILE, recordingFile(meetingId, fileId));
  }

  @Override
  public WxCpMeetingRecordFile getRecordFile(String meetingId, String fileId) throws WxErrorException {
    return postMeeting(MEETING_GET_RECORD_FILE, recordingFile(meetingId, fileId), WxCpMeetingRecordFile.class);
  }

  @Override
  public WxCpMeetingRecordFiles getRecordFileList(String meetingId, String recordId) throws WxErrorException {
    return postMeeting(MEETING_GET_RECORD_FILE_LIST, meetingRecording(meetingId, recordId), WxCpMeetingRecordFiles.class);
  }

  @Override
  public WxCpMeetingTranscriptParagraphs getTranscriptParagraphs(
    String meetingId, String fileId) throws WxErrorException {
    return postMeeting(MEETING_GET_TRANSCRIPT_PARAGRAPHS, recordingFile(meetingId, fileId), WxCpMeetingTranscriptParagraphs.class);
  }

  @Override
  public WxCpMeetingTranscript getTranscriptDetail(
    String meetingId, String fileId, String pid, Integer limit) throws WxErrorException {
    JsonObject body = recordingFile(meetingId, fileId);
    if (pid != null) {
      body.addProperty("pid", pid);
    }
    if (limit != null) {
      if (limit < 1) {
        throw new IllegalArgumentException("查询段落数应大于0");
      }
      body.addProperty("limit", limit);
    }
    return postMeeting(MEETING_GET_TRANSCRIPT_DETAIL, body, WxCpMeetingTranscript.class);
  }

  @Override
  public WxCpMeetingTranscriptSearch searchTranscript(
    String meetingId, String fileId, String text) throws WxErrorException {
    JsonObject body = recordingFile(meetingId, fileId);
    if (StringUtils.isBlank(text)) {
      throw new IllegalArgumentException("搜索文本不能为空");
    }
    body.addProperty("text", text);
    return postMeeting(MEETING_SEARCH_TRANSCRIPT, body, WxCpMeetingTranscriptSearch.class);
  }

  private JsonObject roomsRequest(String meetingId, List<String> roomIds) {
    JsonObject body = meetingRequest(meetingId);
    checkIds(roomIds);
    body.add("meeting_room_id_list", WxCpGsonBuilder.create().toJsonTree(roomIds));
    return body;
  }

  @Override
  public WxCpMeetingRooms bookRooms(
    String meetingId, List<String> roomIds, Boolean subjectVisible) throws WxErrorException {
    JsonObject body = roomsRequest(meetingId, roomIds);
    if (subjectVisible != null) {
      body.addProperty("subject_visible", subjectVisible);
    }
    return postMeeting(MEETING_BOOK_ROOMS, body, WxCpMeetingRooms.class);
  }

  @Override
  public void releaseRooms(String meetingId, List<String> roomIds) throws WxErrorException {
    sendMeeting(MEETING_RELEASE_ROOMS, roomsRequest(meetingId, roomIds));
  }

  private JsonObject roomPage(String field, String name, String cursor, Integer limit) {
    JsonObject body = new JsonObject();
    if (name != null) {
      body.addProperty(field, name);
    }
    page(body, cursor, limit, 50);
    return body;
  }

  @Override
  public WxCpMeetingRooms listRooms(String roomName, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = roomPage("meeting_room_name", roomName, cursor, limit);
    return postMeeting(MEETING_LIST_ROOMS, body, WxCpMeetingRooms.class);
  }

  private JsonObject roomRequest(String roomId) {
    if (StringUtils.isBlank(roomId)) {
      throw new IllegalArgumentException("Rooms会议室ID不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("meeting_room_id", roomId);
    return body;
  }

  @Override
  public WxCpMeetingRoomInfo getRoomInfo(String roomId) throws WxErrorException {
    return postMeeting(MEETING_GET_ROOM_INFO, roomRequest(roomId), WxCpMeetingRoomInfo.class);
  }

  @Override
  public WxCpMeetingRoomConfig getRoomConfig(String roomId) throws WxErrorException {
    return postMeeting(MEETING_GET_ROOM_CONFIG, roomRequest(roomId), WxCpMeetingRoomConfig.class);
  }

  @Override
  public WxCpMeetingRoomDevices listRoomDevices(String roomName, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject body = roomPage("meeting_room_name", roomName, cursor, limit);
    return postMeeting(MEETING_LIST_ROOM_DEVICES, body, WxCpMeetingRoomDevices.class);
  }

  @Override
  public WxCpMeetingRoomControllers listRoomControllers(
    String controllerName, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = roomPage("controller_name", controllerName, cursor, limit);
    return postMeeting(MEETING_LIST_ROOM_CONTROLLERS, body, WxCpMeetingRoomControllers.class);
  }

  @Override
  public WxCpMeetingRoomInventory getRoomInventory() throws WxErrorException {
    return postMeeting(MEETING_GET_ROOM_INVENTORY, new JsonObject(), WxCpMeetingRoomInventory.class);
  }

  private JsonObject roomCall(String meetingId, String roomId, WxCpMeetingMraAddress address) {
    JsonObject body = meetingRequest(meetingId);
    if (StringUtils.isNotBlank(roomId) == (address != null)) {
      throw new IllegalArgumentException("会议室ID与MRA地址必须指定其中一个");
    }
    if (address == null) {
      body.addProperty("meeting_room_id", roomId);
    } else {
      Integer protocol = address.getProtocol();
      if (protocol == null || (protocol != 1 && protocol != 2) || StringUtils.isBlank(address.getDialString())) {
        throw new IllegalArgumentException("须指定SIP或H.323协议信令地址");
      }
      body.add("mra_address", WxCpGsonBuilder.create().toJsonTree(address));
    }
    return body;
  }

  @Override
  public WxCpMeetingRoomCall callRoom(
    String meetingId, String roomId, WxCpMeetingMraAddress address) throws WxErrorException {
    return postMeeting(MEETING_CALL_ROOM, roomCall(meetingId, roomId, address), WxCpMeetingRoomCall.class);
  }

  @Override
  public void cancelRoomCall(
    String meetingId, String inviteId, String roomId, WxCpMeetingMraAddress address)
    throws WxErrorException {
    JsonObject body = roomCall(meetingId, roomId, address);
    if (StringUtils.isBlank(inviteId)) {
      throw new IllegalArgumentException("呼叫ID不能为空");
    }
    body.addProperty("invite_id", inviteId);
    sendMeeting(MEETING_CANCEL_ROOM_CALL, body);
  }

  @Override
  public WxCpMeetingRoomResponse getRoomResponse(
    String meetingId, String roomId, WxCpMeetingMraAddress address) throws WxErrorException {
    return postMeeting(MEETING_GET_ROOM_RESPONSE, roomCall(meetingId, roomId, address), WxCpMeetingRoomResponse.class);
  }

  private void checkTmpOpenId(String tmpOpenId) {
    if (StringUtils.isBlank(tmpOpenId)) {
      throw new IllegalArgumentException("成员临时ID不能为空");
    }
  }

  @Override
  public WxCpMeetingMraStatus getMraStatus(String meetingId, String tmpOpenId) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkTmpOpenId(tmpOpenId);
    body.addProperty("tmp_openid", tmpOpenId);
    return postMeeting(MEETING_GET_MRA_STATUS, body, WxCpMeetingMraStatus.class);
  }

  private JsonObject mraControl(String meetingId, String tmpOpenId) {
    JsonObject body = meetingRequest(meetingId);
    checkTmpOpenId(tmpOpenId);
    JsonObject mra = new JsonObject();
    mra.addProperty("tmp_openid", tmpOpenId);
    body.add("mra", mra);
    return body;
  }

  @Override
  public void setMraDefaultLayout(
    String meetingId, String tmpOpenId, int layout, int noVideoUser) throws WxErrorException {
    JsonObject body = mraControl(meetingId, tmpOpenId);
    if (layout < 1 || layout > 3 || noVideoUser < 1 || noVideoUser > 2) {
      throw new IllegalArgumentException("分屏方式应为1到3，非视频成员显示方式应为1或2");
    }
    body.addProperty("default_layout", layout);
    body.addProperty("default_novideo_user", noVideoUser);
    sendMeeting(MEETING_SET_MRA_DEFAULT_LAYOUT, body);
  }

  @Override
  public void setMraRaiseHand(String meetingId, String tmpOpenId, boolean raiseHand) throws WxErrorException {
    JsonObject body = mraControl(meetingId, tmpOpenId);
    body.addProperty("raise_hand", raiseHand);
    sendMeeting(MEETING_SET_MRA_RAISE_HAND, body);
  }

  @Override
  public void hangUpMra(String meetingId, String tmpOpenId) throws WxErrorException {
    sendMeeting(MEETING_HANG_UP_MRA, mraControl(meetingId, tmpOpenId));
  }

  private JsonObject phoneRequest(String meetingId, List<WxCpMeetingPhone> numbers, int maximum) {
    JsonObject body = meetingRequest(meetingId);
    if (numbers == null || numbers.isEmpty() || numbers.size() > maximum) {
      throw new IllegalArgumentException("请提供1到" + maximum + "个电话号码");
    }
    for (WxCpMeetingPhone number : numbers) {
      if (number == null || number.getArea() == null || number.getArea() < 1 || StringUtils.isBlank(number.getPhone())) {
        throw new IllegalArgumentException("须填写国家或地区代码和电话号码");
      }
    }
    body.add("phone_numbers", WxCpGsonBuilder.create().toJsonTree(numbers));
    return body;
  }

  @Override
  public WxCpMeetingCallout callOut(String meetingId, List<WxCpMeetingPhone> numbers) throws WxErrorException {
    return postMeeting(MEETING_CALL_OUT, phoneRequest(meetingId, numbers, 50), WxCpMeetingCallout.class);
  }

  @Override
  public WxCpMeetingCalloutStatus getCalloutStatus(
    String meetingId, String cursor, Integer limit) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    page(body, cursor, limit, 100);
    return postMeeting(MEETING_GET_CALLOUT_STATUS, body, WxCpMeetingCalloutStatus.class);
  }

  @Override
  public WxCpMeetingPhoneMembers getPhoneMemberIds(
    String meetingId, List<WxCpMeetingPhone> numbers) throws WxErrorException {
    return postMeeting(MEETING_GET_PHONE_MEMBER_IDS, phoneRequest(meetingId, numbers, 20), WxCpMeetingPhoneMembers.class);
  }

  private void addPollOperator(JsonObject body, String operatorUserId, int instanceId) {
    if (StringUtils.isBlank(operatorUserId)) {
      throw new IllegalArgumentException("投票操作者标识不能为空");
    }
    body.addProperty("operator_userid", operatorUserId);
    body.addProperty("instance_id", instanceId);
  }

  private JsonObject pollRequest(String meetingId, String operatorUserId, int instanceId) {
    JsonObject body = meetingRequest(meetingId);
    addPollOperator(body, operatorUserId, instanceId);
    return body;
  }

  private void checkPollText(String value, int maximum) {
    if (StringUtils.isBlank(value) || value.codePointCount(0, value.length()) > maximum) {
      throw new IllegalArgumentException("投票文本不能为空且不能超过" + maximum + "个字符");
    }
  }

  private void addPollTheme(JsonObject body, WxCpMeetingPollTheme theme) {
    if (theme == null || theme.getPollQuestions() == null || theme.getPollQuestions().isEmpty()
      || theme.getPollQuestions().size() > 10) {
      throw new IllegalArgumentException("每个投票须包含1到10个问题");
    }
    checkPollText(theme.getPollTopic(), 50);
    checkPollText(theme.getPollDesc(), 100);
    if (theme.getIsAnony() != null && theme.getIsAnony() != 0 && theme.getIsAnony() != 1) {
      throw new IllegalArgumentException("匿名选项只能为0或1");
    }
    for (WxCpMeetingPollTheme.Question question : theme.getPollQuestions()) {
      if (question == null || question.getQuestionType() == null
        || (question.getQuestionType() != 0 && question.getQuestionType() != 1)) {
        throw new IllegalArgumentException("请指定投票题型，0单选，1多选");
      }
      checkPollText(question.getQuestionDesc(), 50);
      List<String> options = question.getPollOption();
      if (options == null || options.size() < 2 || options.size() > 10) {
        throw new IllegalArgumentException("每道投票题须有2到10个选项");
      }
      options.forEach(option -> checkPollText(option, 36));
    }
    JsonObject data = WxCpGsonBuilder.create().toJsonTree(theme).getAsJsonObject();
    data.entrySet().forEach(entry -> body.add(entry.getKey(), entry.getValue()));
  }

  @Override
  public WxCpMeetingPollThemeResult createPollTheme(
    String meetingId, String operatorUserId, int instanceId, WxCpMeetingPollTheme theme)
    throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    addPollTheme(body, theme);
    return postMeeting(MEETING_CREATE_POLL_THEME, body, WxCpMeetingPollThemeResult.class);
  }

  private void addThemeId(JsonObject body, String themeId) {
    if (StringUtils.isBlank(themeId)) {
      throw new IllegalArgumentException("投票主题ID不能为空");
    }
    body.addProperty("poll_theme_id", themeId);
  }

  @Override
  public void updatePollTheme(
    String meetingId, String operatorUserId, int instanceId, String themeId, WxCpMeetingPollTheme theme)
    throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    addThemeId(body, themeId);
    addPollTheme(body, theme);
    sendMeeting(MEETING_UPDATE_POLL_THEME, body);
  }

  @Override
  public WxCpMeetingPolls listPolls(String meetingId, String operatorUserId, int instanceId)
    throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    return postMeeting(MEETING_LIST_POLLS, body, WxCpMeetingPolls.class);
  }

  @Override
  public WxCpMeetingPollDetail getPollTheme(
    String meetingId, String operatorUserId, int instanceId, String themeId) throws WxErrorException {
    JsonObject body = meetingId == null ? new JsonObject() : meetingRequest(meetingId);
    addPollOperator(body, operatorUserId, instanceId);
    addThemeId(body, themeId);
    return postMeeting(MEETING_GET_POLL_THEME, body, WxCpMeetingPollDetail.class);
  }

  private void addPollId(JsonObject body, String pollId) {
    if (StringUtils.isBlank(pollId)) {
      throw new IllegalArgumentException("投票实例ID不能为空");
    }
    body.addProperty("poll_id", pollId);
  }

  @Override
  public WxCpMeetingPollDetail getPollDetail(
    String meetingId, String operatorUserId, int instanceId, String pollId) throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    addPollId(body, pollId);
    return postMeeting(MEETING_GET_POLL_DETAIL, body, WxCpMeetingPollDetail.class);
  }

  @Override
  public void deletePoll(
    String meetingId, String operatorUserId, int instanceId, String themeId, String pollId)
    throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    if (StringUtils.isNotBlank(themeId) == StringUtils.isNotBlank(pollId)) {
      throw new IllegalArgumentException("删除时请指定投票主题ID或实例ID中的一个");
    }
    if (StringUtils.isNotBlank(themeId)) {
      addThemeId(body, themeId);
    } else {
      addPollId(body, pollId);
    }
    sendMeeting(MEETING_DELETE_POLL, body);
  }

  @Override
  public WxCpMeetingPollResult startPoll(
    String meetingId, String operatorUserId, int instanceId, String themeId) throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    addThemeId(body, themeId);
    return postMeeting(MEETING_START_POLL, body, WxCpMeetingPollResult.class);
  }

  @Override
  public void finishPoll(
    String meetingId, String operatorUserId, int instanceId, String themeId, String pollId)
    throws WxErrorException {
    JsonObject body = pollRequest(meetingId, operatorUserId, instanceId);
    addThemeId(body, themeId);
    addPollId(body, pollId);
    sendMeeting(MEETING_FINISH_POLL, body);
  }

  private void checkWebinarText(String value, int maximum) {
    if (StringUtils.isBlank(value) || value.codePointCount(0, value.length()) > maximum) {
      throw new IllegalArgumentException("研讨会文本不能为空且不能超过" + maximum + "个字符");
    }
  }

  private JsonObject webinarBody(WxCpWebinarRequest request) {
    if (request == null || request.getAdmissionType() == null || request.getPlaybackForAudience() == null) {
      throw new IllegalArgumentException("须指定研讨会入场方式及回放设置");
    }
    checkWebinarText(request.getTitle(), 255);
    if (request.getSponsor() != null) {
      checkWebinarText(request.getSponsor(), 40);
    }
    if (request.getDescription() != null) {
      checkWebinarText(request.getDescription(), 5000);
    }
    if (StringUtils.isBlank(request.getStartTime()) || StringUtils.isBlank(request.getEndTime())
      || Long.parseLong(request.getStartTime()) >= Long.parseLong(request.getEndTime())) {
      throw new IllegalArgumentException("须按时间顺序指定开始和结束时间，单位为秒");
    }
    int type = request.getAdmissionType();
    if (type < 0 || type > 2) {
      throw new IllegalArgumentException("入场方式应为0到2");
    }
    if (type == 2 && (request.getPassword() == null || !request.getPassword().matches("[0-9]{4,6}"))) {
      throw new IllegalArgumentException("密码入场须提供4到6位数字密码");
    }
    if (request.getPlaybackForAudience() && (request.getMediaSetting() == null
      || !"cloud".equals(request.getMediaSetting().getAutoRecordType()))) {
      throw new IllegalArgumentException("允许观众回放时须开启云录制");
    }
    if (request.getHosts() != null) {
      for (WxCpWebinarRequest.Host host : request.getHosts()) {
        if (host == null || StringUtils.isBlank(host.getUserId())) {
          throw new IllegalArgumentException("主持人ID不能为空");
        }
      }
    }
    if (request.getSensitiveWords() != null) {
      if (request.getSensitiveWords().size() > 50) {
        throw new IllegalArgumentException("敏感词不能超过50个");
      }
      request.getSensitiveWords().forEach(word -> checkWebinarText(word, 10));
    }
    return WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject();
  }

  @Override
  public WxCpWebinar createWebinar(String adminUserId, WxCpWebinarRequest request) throws WxErrorException {
    if (StringUtils.isBlank(adminUserId)) {
      throw new IllegalArgumentException("网络研讨会管理员ID不能为空");
    }
    JsonObject body = webinarBody(request);
    body.addProperty("admin_userid", adminUserId);
    return postMeeting(MEETING_CREATE_WEBINAR, body, WxCpWebinar.class);
  }

  @Override
  public void updateWebinar(String meetingId, WxCpWebinarRequest request) throws WxErrorException {
    if (StringUtils.isBlank(meetingId)) {
      throw new IllegalArgumentException("网络研讨会ID不能为空");
    }
    JsonObject body = webinarBody(request);
    body.addProperty("meetingid", meetingId);
    sendMeeting(MEETING_UPDATE_WEBINAR, body);
  }

  @Override
  public void cancelWebinar(String meetingId) throws WxErrorException {
    sendMeeting(MEETING_CANCEL_WEBINAR, meetingRequest(meetingId));
  }

  private JsonObject webinarLookup(String meetingId, String meetingCode) {
    boolean byId = StringUtils.isNotBlank(meetingId);
    if (!byId && StringUtils.isBlank(meetingCode)) {
      throw new IllegalArgumentException("请提供网络研讨会ID或会议号");
    }
    JsonObject body = new JsonObject();
    body.addProperty(byId ? "meetingid" : "meeting_code", byId ? meetingId : meetingCode);
    return body;
  }

  @Override
  public WxCpWebinar getWebinar(String meetingId, String meetingCode) throws WxErrorException {
    return postMeeting(MEETING_GET_WEBINAR, webinarLookup(meetingId, meetingCode), WxCpWebinar.class);
  }

  @Override
  public WxCpWebinarGuests getWebinarGuests(String meetingId, String meetingCode) throws WxErrorException {
    return postMeeting(MEETING_GET_WEBINAR_GUESTS, webinarLookup(meetingId, meetingCode), WxCpWebinarGuests.class);
  }

  @Override
  public void setWebinarGuests(String meetingId, List<WxCpWebinarGuests.Guest> guests) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (guests == null) {
      throw new IllegalArgumentException("请提供嘉宾列表");
    }
    for (WxCpWebinarGuests.Guest guest : guests) {
      if (guest == null || guest.getGuestType() == null) {
        throw new IllegalArgumentException("须指定嘉宾类型");
      }
      if (guest.getGuestType() == 1) {
        if (StringUtils.isBlank(guest.getUserId())) {
          throw new IllegalArgumentException("内部嘉宾须指定成员ID");
        }
      } else if (guest.getGuestType() == 2) {
        if (StringUtils.isBlank(guest.getArea()) || StringUtils.isBlank(guest.getPhoneNumber())) {
          throw new IllegalArgumentException("外部嘉宾须指定国家或地区代码及手机号");
        }
        checkWebinarText(guest.getGuestName(), 16);
      } else {
        throw new IllegalArgumentException("仅支持更新内部或外部嘉宾");
      }
    }
    body.add("guests", WxCpGsonBuilder.create().toJsonTree(guests));
    sendMeeting(MEETING_SET_WEBINAR_GUESTS, body);
  }

  @Override
  public void updateWebinarWarmUp(
    String meetingId, String picture, String video, Boolean allowInvitations) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    if (StringUtils.isNotBlank(picture)) {
      body.addProperty("warm_up_picture", picture);
    } else if (StringUtils.isNotBlank(video)) {
      body.addProperty("warm_up_video", video);
    }
    if (allowInvitations != null) {
      body.addProperty("allow_attendees_invite_others", allowInvitations);
    }
    sendMeeting(MEETING_UPDATE_WEBINAR_WARM_UP, body);
  }

  @Override
  public WxCpMeetingLayoutTemplates listLayoutTemplates() throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(MEETING_LIST_LAYOUT_TEMPLATES);
    return WxCpGsonBuilder.create().fromJson(cpService.get(url, null), WxCpMeetingLayoutTemplates.class);
  }

  private void checkLayoutId(String id, boolean allowReset) {
    if (StringUtils.isBlank(id) && !(allowReset && "".equals(id))) {
      throw new IllegalArgumentException("请指定布局或背景ID");
    }
  }

  private void checkLayoutItems(List<?> items, int maximum, Integer order) {
    if (items == null || items.isEmpty() || items.size() > maximum
      || (order != null && (order < 1 || order > items.size()))) {
      throw new IllegalArgumentException("列表须有1至" + maximum + "项，默认序号从1开始且不能超过列表长度");
    }
  }

  private void checkBasicPages(List<WxCpMeetingBasicLayout.Page> pages) {
    if (pages == null || pages.isEmpty()) {
      throw new IllegalArgumentException("布局至少需要一页");
    }
    for (WxCpMeetingBasicLayout.Page page : pages) {
      if (page == null || StringUtils.isBlank(page.getLayoutTemplateId())) {
        throw new IllegalArgumentException("缺少布局模板ID");
      }
      if (page.getUserSeatList() == null) {
        continue;
      }
      int apps = 0;
      for (WxCpMeetingBasicLayout.Seat seat : page.getUserSeatList()) {
        if (seat == null || StringUtils.isBlank(seat.getGridId()) || seat.getGridType() == null
          || seat.getGridType() < 1 || seat.getGridType() > 3) {
          throw new IllegalArgumentException("须指定宫格ID和有效的宫格类型");
        }
        if (seat.getGridType() == 1 && (StringUtils.isBlank(seat.getNickName())
          || (StringUtils.isBlank(seat.getUserId()) && StringUtils.isBlank(seat.getTmpOpenId())))) {
          throw new IllegalArgumentException("视频宫格须指定成员身份及昵称");
        }
        if (seat.getGridType() == 3 && ++apps > 1) {
          throw new IllegalArgumentException("单页最多一个拓展应用");
        }
      }
    }
  }

  @Override
  public WxCpMeetingLayouts addBasicLayouts(
    String meetingId, List<WxCpMeetingBasicLayout> layouts, Integer defaultOrder)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutItems(layouts, 10, defaultOrder);
    for (WxCpMeetingBasicLayout layout : layouts) {
      checkBasicPages(layout == null ? null : layout.getPageList());
    }
    body.add("layout_list", WxCpGsonBuilder.create().toJsonTree(layouts));
    if (defaultOrder != null) {
      body.addProperty("default_layout_order", defaultOrder);
    }
    return postMeeting(MEETING_ADD_BASIC_LAYOUTS, body, WxCpMeetingLayouts.class);
  }

  @Override
  public void updateBasicLayout(
    String meetingId, String layoutId, List<WxCpMeetingBasicLayout.Page> pages, Boolean setDefault)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutId(layoutId, false);
    checkBasicPages(pages);
    body.addProperty("layout_id", layoutId);
    body.add("page_list", WxCpGsonBuilder.create().toJsonTree(pages));
    if (setDefault != null) {
      body.addProperty("enable_set_default", setDefault);
    }
    sendMeeting(MEETING_UPDATE_BASIC_LAYOUT, body);
  }

  private void checkAdvancedLayout(WxCpMeetingAdvancedLayout layout, boolean update) {
    if (layout == null || layout.getPageList() == null || layout.getPageList().isEmpty()) {
      throw new IllegalArgumentException("高级布局至少需要一页");
    }
    for (WxCpMeetingAdvancedLayout.Page page : layout.getPageList()) {
      if (page == null || StringUtils.isBlank(page.getLayoutTemplateId())
        || (update && page.getEnablePolling() == null)) {
        throw new IllegalArgumentException("须提供模板ID，修改时还须指定轮询开关");
      }
      boolean polling = Boolean.TRUE.equals(page.getEnablePolling());
      if (polling) {
        WxCpMeetingAdvancedLayout.Polling setting = page.getPollingSetting();
        if (setting == null || setting.getPollingIntervalUnit() == null || setting.getPollingIntervalUnit() < 1
          || setting.getPollingIntervalUnit() > 2 || setting.getPollingInterval() == null
          || setting.getPollingInterval() < 1 || setting.getPollingInterval() > 999999
          || setting.getIgnoreUserNovideo() == null || setting.getIgnoreUserAbsence() == null) {
          throw new IllegalArgumentException("请指定有效的轮询间隔、单位及成员过滤选项");
        }
      }
      if (!update && (page.getUserSeatList() == null || page.getUserSeatList().isEmpty())) {
        throw new IllegalArgumentException("新增高级布局须提供座次");
      }
      if (page.getUserSeatList() != null) {
        for (WxCpMeetingAdvancedLayout.Seat seat : page.getUserSeatList()) {
          checkAdvancedSeat(seat, polling, update);
        }
      }
    }
  }

  private void checkAdvancedSeat(WxCpMeetingAdvancedLayout.Seat seat, boolean polling, boolean update) {
    if (seat == null || StringUtils.isBlank(seat.getGridId()) || seat.getGridType() == null
      || seat.getGridType() < 1 || seat.getGridType() > 2
      || (seat.getVideoType() != null && (seat.getVideoType() < 1 || seat.getVideoType() > 3))) {
      throw new IllegalArgumentException("请检查高级布局宫格ID、宫格类型和视频来源");
    }
    boolean specified = Integer.valueOf(3).equals(seat.getVideoType());
    List<WxCpMeetingAdvancedLayout.User> users = seat.getUserList();
    if (users == null || users.isEmpty()) {
      if (specified) {
        throw new IllegalArgumentException("指定人员模式须提供成员");
      }
      return;
    }
    if (!polling && users.size() > 1) {
      throw new IllegalArgumentException("关闭轮询时每个宫格最多指定一人");
    }
    for (WxCpMeetingAdvancedLayout.User user : users) {
      if (user == null || (StringUtils.isBlank(user.getUserId()) && StringUtils.isBlank(user.getTmpOpenId()))
        || (specified && !update && StringUtils.isBlank(user.getNickName()))) {
        throw new IllegalArgumentException("须提供成员身份，新增指定人员时须提供Base64昵称");
      }
    }
  }

  @Override
  public WxCpMeetingLayouts addAdvancedLayouts(
    String meetingId, List<WxCpMeetingAdvancedLayout> layouts) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutItems(layouts, 20, null);
    layouts.forEach(layout -> checkAdvancedLayout(layout, false));
    body.add("layout_list", WxCpGsonBuilder.create().toJsonTree(layouts));
    return postMeeting(MEETING_ADD_ADVANCED_LAYOUTS, body, WxCpMeetingLayouts.class);
  }

  @Override
  public void updateAdvancedLayout(
    String meetingId, String layoutId, WxCpMeetingAdvancedLayout layout) throws WxErrorException {
    checkLayoutId(layoutId, false);
    checkAdvancedLayout(layout, true);
    JsonObject body = meetingRequest(meetingId);
    body.addProperty("layout_id", layoutId);
    if (layout.getLayoutName() != null) {
      body.addProperty("layout_name", layout.getLayoutName());
    }
    body.add("page_list", WxCpGsonBuilder.create().toJsonTree(layout.getPageList()));
    sendMeeting(MEETING_UPDATE_ADVANCED_LAYOUT, body);
  }

  @Override
  public void setDefaultLayout(String meetingId, String layoutId) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutId(layoutId, true);
    body.addProperty("selected_layout_id", layoutId);
    sendMeeting(MEETING_SET_DEFAULT_LAYOUT, body);
  }

  @Override
  public void applyAdvancedLayout(String meetingId, String layoutId, List<String> tmpOpenIds)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutId(layoutId, true);
    body.addProperty("layout_id", layoutId);
    if (tmpOpenIds != null && !tmpOpenIds.isEmpty()) {
      checkIds(tmpOpenIds);
      checkLayoutItems(tmpOpenIds, 20, null);
      body.add("user_list", idObjects("tmp_openid", tmpOpenIds));
    }
    sendMeeting(MEETING_APPLY_ADVANCED_LAYOUT, body);
  }

  @Override
  public WxCpMeetingLayouts listLayouts(String meetingId) throws WxErrorException {
    return postMeeting(MEETING_LIST_LAYOUTS, meetingRequest(meetingId), WxCpMeetingLayouts.class);
  }

  @Override
  public WxCpMeetingUserLayout getUserLayout(
    String meetingId, String tmpOpenId, int instanceId) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkTmpOpenId(tmpOpenId);
    if (instanceId < 0) {
      throw new IllegalArgumentException("终端设备类型不能为负数");
    }
    body.addProperty("tmp_openid", tmpOpenId);
    body.addProperty("instance_id", instanceId);
    return postMeeting(MEETING_GET_USER_LAYOUT, body, WxCpMeetingUserLayout.class);
  }

  @Override
  public void deleteLayouts(String meetingId, List<String> layoutIds) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkIds(layoutIds);
    checkLayoutItems(layoutIds, 20, null);
    body.add("layout_id_list", WxCpGsonBuilder.create().toJsonTree(layoutIds));
    sendMeeting(MEETING_DELETE_LAYOUTS, body);
  }

  @Override
  public WxCpMeetingBackgrounds addBackgrounds(
    String meetingId, List<WxCpMeetingBackgroundImage> images, Integer defaultOrder)
    throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutItems(images, 7, defaultOrder);
    for (WxCpMeetingBackgroundImage image : images) {
      if (image == null || StringUtils.isBlank(image.getImageUrl()) || image.getImageMd5() == null
        || !image.getImageMd5().matches("[a-fA-F0-9]{32}")) {
        throw new IllegalArgumentException("请提供图片地址及32位十六进制MD5");
      }
    }
    body.add("image_list", WxCpGsonBuilder.create().toJsonTree(images));
    if (defaultOrder != null) {
      body.addProperty("default_image_order", defaultOrder);
    }
    return postMeeting(MEETING_ADD_BACKGROUNDS, body, WxCpMeetingBackgrounds.class);
  }

  @Override
  public void setDefaultBackground(String meetingId, String backgroundId) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutId(backgroundId, true);
    body.addProperty("selected_background_id", backgroundId);
    sendMeeting(MEETING_SET_DEFAULT_BACKGROUND, body);
  }

  @Override
  public WxCpMeetingBackgrounds listBackgrounds(String meetingId) throws WxErrorException {
    return postMeeting(MEETING_LIST_BACKGROUNDS, meetingRequest(meetingId), WxCpMeetingBackgrounds.class);
  }

  @Override
  public void deleteBackground(String meetingId, String backgroundId) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkLayoutId(backgroundId, false);
    body.addProperty("background_id", backgroundId);
    sendMeeting(MEETING_DELETE_BACKGROUND, body);
  }

  @Override
  public void deleteBackgrounds(String meetingId, List<String> backgroundIds) throws WxErrorException {
    JsonObject body = meetingRequest(meetingId);
    checkIds(backgroundIds);
    body.add("background_id_list", WxCpGsonBuilder.create().toJsonTree(backgroundIds));
    sendMeeting(MEETING_DELETE_BACKGROUNDS, body);
  }
}
