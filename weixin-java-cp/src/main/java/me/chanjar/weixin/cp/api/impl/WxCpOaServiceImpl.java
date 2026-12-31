package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * 企业微信 OA 接口实现
 *
 * @author Element  created on  2019-04-06 11:20
 */
@RequiredArgsConstructor
public class WxCpOaServiceImpl implements WxCpOaService {
  private final WxCpService mainService;

  private static final int MONTH_SECONDS = 31 * 24 * 60 * 60;
  private static final int USER_IDS_LIMIT = 100;
  private static final Pattern WIFI_MAC_PATTERN =
    Pattern.compile("^[A-Fa-f0-9]{2}(:[A-Fa-f0-9]{2}){5}$");

  @Override
  public String apply(WxCpOaApplyEventRequest request) throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("审批请求不能为空");
    }
    String responseContent = postAndSanitize(APPLY_EVENT, request.toJson());
    return GsonParser.parse(responseContent).get("sp_no").getAsString();
  }

  @Override
  public List<WxCpCheckinData> getCheckinData(Integer openCheckinDataType, @NonNull Date startTime,
                                              @NonNull Date endTime,
                                              List<String> userIdList) throws WxErrorException {
    if (userIdList == null || userIdList.isEmpty() || userIdList.size() > USER_IDS_LIMIT) {
      throw new WxRuntimeException("用户列表不能为空，不超过 " + USER_IDS_LIMIT + " 个，若用户超过 " + USER_IDS_LIMIT + " 个，请分批获取");
    }

    long endTimestamp = endTime.getTime() / 1000L;
    long startTimestamp = startTime.getTime() / 1000L;

    if (endTimestamp - startTimestamp < 0 || endTimestamp - startTimestamp > MONTH_SECONDS) {
      throw new WxRuntimeException("获取记录时间跨度不超过一个月");
    }

    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();

    jsonObject.addProperty("opencheckindatatype", openCheckinDataType);
    jsonObject.addProperty("starttime", startTimestamp);
    jsonObject.addProperty("endtime", endTimestamp);

    for (String userid : userIdList) {
      jsonArray.add(userid);
    }

    jsonObject.add("useridlist", jsonArray);

    String responseContent = postAndSanitize(GET_CHECKIN_DATA, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || tmpJson.get("checkindata") == null || tmpJson.get("checkindata").isJsonNull()
      || !tmpJson.get("checkindata").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(tmpJson.get("checkindata"),
      new TypeToken<List<WxCpCheckinData>>() {
      }.getType()
    );
  }

  @Override
  public List<WxCpCheckinOption> getCheckinOption(@NonNull Date datetime, List<String> userIdList) throws WxErrorException {
    if (userIdList == null || userIdList.isEmpty() || userIdList.size() > USER_IDS_LIMIT) {
      throw new WxRuntimeException("用户列表不能为空，不超过 " + USER_IDS_LIMIT + " 个，若用户超过 " + USER_IDS_LIMIT + " 个，请分批获取");
    }

    JsonArray jsonArray = new JsonArray();
    for (String userid : userIdList) {
      jsonArray.add(userid);
    }

    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("datetime", datetime.getTime() / 1000L);
    jsonObject.add("useridlist", jsonArray);

    String responseContent = postAndSanitize(GET_CHECKIN_OPTION, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || tmpJson.get("info") == null || tmpJson.get("info").isJsonNull()
      || !tmpJson.get("info").isJsonArray()) {
      return Collections.emptyList();
    }

    return WxCpGsonBuilder.create().fromJson(tmpJson.get("info"),
      new TypeToken<List<WxCpCheckinOption>>() {
      }.getType()
    );
  }

  @Override
  public List<WxCpCropCheckinOption> getCropCheckinOption() throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    String responseContent = postAndSanitize(GET_CORP_CHECKIN_OPTION, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || tmpJson.get("group") == null || tmpJson.get("group").isJsonNull()
      || !tmpJson.get("group").isJsonArray()) {
      return Collections.emptyList();
    }

    return WxCpGsonBuilder.create().fromJson(tmpJson.get("group"),
      new TypeToken<List<WxCpCropCheckinOption>>() {
      }.getType()
    );
  }

  @Override
  public WxCpApprovalInfo getApprovalInfo(@NonNull Date startTime, @NonNull Date endTime,
                                          Integer cursor, Integer size, List<WxCpApprovalInfoQueryFilter> filters)
    throws WxErrorException {
    if (cursor == null) {
      cursor = 0;
    }

    if (size == null) {
      size = 100;
    }

    if (size < 0 || size > 100) {
      throw new IllegalArgumentException("size参数错误,请使用[1-100]填充，默认100");
    }

    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("starttime", startTime.getTime() / 1000L);
    jsonObject.addProperty("endtime", endTime.getTime() / 1000L);
    jsonObject.addProperty("size", size);
    jsonObject.addProperty("cursor", cursor);

    if (filters != null && !filters.isEmpty()) {
      JsonArray filterJsonArray = new JsonArray();
      for (WxCpApprovalInfoQueryFilter filter : filters) {
        filterJsonArray.add(JsonParser.parseString(filter.toJson()));
      }
      jsonObject.add("filters", filterJsonArray);
    }

    String responseContent = postAndSanitize(GET_APPROVAL_INFO, jsonObject.toString());

    return WxCpGsonBuilder.create().fromJson(responseContent, WxCpApprovalInfo.class);
  }

  @Override
  public WxCpApprovalInfo getApprovalInfo(@NonNull Date startTime, @NonNull Date endTime) throws WxErrorException {
    return this.getApprovalInfo(startTime, endTime, 0, null, null);
  }

  @Override
  public WxCpApprovalInfo getApprovalInfo(@NonNull Date startTime, @NonNull Date endTime, String newCursor,
                                          Integer size, List<WxCpApprovalInfoQueryFilter> filters)
    throws WxErrorException {
    if (newCursor == null) {
      newCursor = "";
    }

    if (size == null) {
      size = 100;
    }

    if (size < 0 || size > 100) {
      throw new IllegalArgumentException("size参数错误,请使用[1-100]填充，默认100");
    }

    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("starttime", startTime.getTime() / 1000L);
    jsonObject.addProperty("endtime", endTime.getTime() / 1000L);
    jsonObject.addProperty("size", size);
    jsonObject.addProperty("new_cursor", newCursor);

    if (filters != null && !filters.isEmpty()) {
      JsonArray filterJsonArray = new JsonArray();
      for (WxCpApprovalInfoQueryFilter filter : filters) {
        filterJsonArray.add(JsonParser.parseString(filter.toJson()));
      }
      jsonObject.add("filters", filterJsonArray);
    }

    String responseContent = postAndSanitize(GET_APPROVAL_INFO, jsonObject.toString());

    return WxCpGsonBuilder.create().fromJson(responseContent, WxCpApprovalInfo.class);
  }

  @Override
  public WxCpApprovalDetailResult getApprovalDetail(@NonNull String spNo) throws WxErrorException {
    if (StringUtils.isBlank(spNo)) {
      throw new IllegalArgumentException("spNo 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("sp_no", spNo);

    String responseContent = postAndSanitize(GET_APPROVAL_DETAIL, jsonObject.toString());

    return WxCpGsonBuilder.create().fromJson(responseContent, WxCpApprovalDetailResult.class);
  }

  @Override
  public WxCpCorpConfInfo getCorpConf() throws WxErrorException {
    String responseContent = getAndSanitize(GET_CORP_CONF);
    return WxCpCorpConfInfo.fromJson(responseContent);
  }

  @Override
  public WxCpUserVacationQuota getUserVacationQuota(@NonNull String userId) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("userId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userId);
    String responseContent = postAndSanitize(GET_USER_VACATION_QUOTA, jsonObject.toString());
    return WxCpUserVacationQuota.fromJson(responseContent);
  }

  @Override
  public WxCpGetApprovalData getApprovalData(@NonNull Long startTime, @NonNull Long endTime, Long nextSpNum) throws WxErrorException {
    if (endTime <= startTime) {
      throw new IllegalArgumentException("endtime 需要大于 starttime");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("starttime", startTime);
    jsonObject.addProperty("endtime", endTime);
    if (nextSpNum != null) {
      jsonObject.addProperty("next_spnum", nextSpNum);
    }
    String responseContent = postAndSanitize(GET_APPROVAL_DATA, jsonObject.toString());
    return WxCpGetApprovalData.fromJson(responseContent);
  }

  @Override
  public WxCpBaseResp setOneUserQuota(@NonNull String userId, @NonNull Integer vacationId,
                                      @NonNull Integer leftDuration, @NonNull Integer timeAttr, String remarks) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("userId 不能为空");
    }
    if (leftDuration < 0) {
      throw new IllegalArgumentException("leftDuration 不能为负数");
    }
    if (timeAttr != 0 && timeAttr != 1) {
      throw new IllegalArgumentException("timeAttr 必须为 0 或 1");
    }
    if (remarks != null && remarks.length() > 200) {
      throw new IllegalArgumentException("remarks 不能超过 200 字符");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userId);
    jsonObject.addProperty("vacation_id", vacationId);
    jsonObject.addProperty("leftduration", leftDuration);
    jsonObject.addProperty("time_attr", timeAttr);
    if (StringUtils.isNotEmpty(remarks)) {
      jsonObject.addProperty("remarks", remarks);
    }
    String responseContent = postAndSanitize(SET_ONE_USER_QUOTA, jsonObject.toString());
    return WxCpBaseResp.fromJson(responseContent);
  }

  @Override
  public List<WxCpDialRecord> getDialRecord(Date startTime, Date endTime, Integer offset, Integer limit)
    throws WxErrorException {
    JsonObject jsonObject = new JsonObject();

    if (offset == null) {
      offset = 0;
    }

    if (limit == null || limit <= 0) {
      limit = 100;
    }

    jsonObject.addProperty("offset", offset);
    jsonObject.addProperty("limit", limit);

    if (startTime != null && endTime != null) {
      long endtimestamp = endTime.getTime() / 1000L;
      long starttimestamp = startTime.getTime() / 1000L;

      if (endtimestamp - starttimestamp < 0 || endtimestamp - starttimestamp >= MONTH_SECONDS) {
        throw new WxRuntimeException("受限于网络传输，起止时间的最大跨度为30天，如超过30天，则以结束时间为基准向前取30天进行查询");
      }

      jsonObject.addProperty("start_time", starttimestamp);
      jsonObject.addProperty("end_time", endtimestamp);
    }

    String responseContent = postAndSanitize(GET_DIAL_RECORD, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);

    return WxCpGsonBuilder.create().fromJson(tmpJson.get("record"),
      new TypeToken<List<WxCpDialRecord>>() {
      }.getType()
    );
  }

  @Override
  public WxCpOaApprovalTemplateResult getTemplateDetail(@NonNull String templateId) throws WxErrorException {
    if (StringUtils.isBlank(templateId)) {
      throw new IllegalArgumentException("templateId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("template_id", templateId);
    String responseContent = postAndSanitize(GET_TEMPLATE_DETAIL, jsonObject.toString());
    return WxCpGsonBuilder.create().fromJson(responseContent, WxCpOaApprovalTemplateResult.class);
  }

  @Override
  public String createOaApprovalTemplate(WxCpOaApprovalTemplate cpTemplate) throws WxErrorException {
    if (cpTemplate == null) {
      throw new IllegalArgumentException("cpTemplate 不能为空");
    }
    String responseContent = postAndSanitize(CREATE_TEMPLATE, WxCpGsonBuilder.create().toJson(cpTemplate));
    JsonObject tmpJson = GsonParser.parse(responseContent);
    return tmpJson.get("template_id").getAsString();
  }

  @Override
  public void updateOaApprovalTemplate(WxCpOaApprovalTemplate wxCpTemplate) throws WxErrorException {
    if (wxCpTemplate == null) {
      throw new IllegalArgumentException("wxCpTemplate 不能为空");
    }
    postAndSanitize(UPDATE_TEMPLATE, WxCpGsonBuilder.create().toJson(wxCpTemplate));
  }

  @Override
  public List<WxCpCheckinDayData> getCheckinDayData(@NonNull Date startTime, @NonNull Date endTime,
                                                    List<String> userIdList)
    throws WxErrorException {
    if (userIdList == null || userIdList.isEmpty() || userIdList.size() > USER_IDS_LIMIT) {
      throw new WxRuntimeException("用户列表不能为空，不超过 " + USER_IDS_LIMIT + " 个，若用户超过 " + USER_IDS_LIMIT + " 个，请分批获取");
    }

    long endTimestamp = endTime.getTime() / 1000L;
    long startTimestamp = startTime.getTime() / 1000L;

    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();

    jsonObject.addProperty("starttime", startTimestamp);
    jsonObject.addProperty("endtime", endTimestamp);

    for (String userid : userIdList) {
      jsonArray.add(userid);
    }
    jsonObject.add("useridlist", jsonArray);

    String responseContent = postAndSanitize(GET_CHECKIN_DAY_DATA, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || tmpJson.get("datas") == null || tmpJson.get("datas").isJsonNull()
      || !tmpJson.get("datas").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(tmpJson.get("datas"),
      new TypeToken<List<WxCpCheckinDayData>>() {
      }.getType()
    );
  }

  @Override
  public List<WxCpCheckinMonthData> getCheckinMonthData(@NonNull Date startTime, @NonNull Date endTime,
                                                        List<String> userIdList)
    throws WxErrorException {
    if (userIdList == null || userIdList.isEmpty() || userIdList.size() > USER_IDS_LIMIT) {
      throw new WxRuntimeException("用户列表不能为空，不超过 " + USER_IDS_LIMIT + " 个，若用户超过 " + USER_IDS_LIMIT + " 个，请分批获取");
    }

    long endTimestamp = endTime.getTime() / 1000L;
    long startTimestamp = startTime.getTime() / 1000L;

    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();

    jsonObject.addProperty("starttime", startTimestamp);
    jsonObject.addProperty("endtime", endTimestamp);

    for (String userid : userIdList) {
      jsonArray.add(userid);
    }
    jsonObject.add("useridlist", jsonArray);

    String responseContent = postAndSanitize(GET_CHECKIN_MONTH_DATA, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || tmpJson.get("datas") == null || tmpJson.get("datas").isJsonNull()
      || !tmpJson.get("datas").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(tmpJson.get("datas"),
      new TypeToken<List<WxCpCheckinMonthData>>() {
      }.getType()
    );
  }

  @Override
  public List<WxCpCheckinSchedule> getCheckinScheduleList(@NonNull Date startTime, @NonNull Date endTime,
                                                          List<String> userIdList)
    throws WxErrorException {
    if (userIdList == null || userIdList.isEmpty() || userIdList.size() > USER_IDS_LIMIT) {
      throw new WxRuntimeException("用户列表不能为空，不超过 " + USER_IDS_LIMIT + " 个，若用户超过 " + USER_IDS_LIMIT + " 个，请分批获取");
    }

    long endTimestamp = endTime.getTime() / 1000L;
    long startTimestamp = startTime.getTime() / 1000L;

    JsonObject jsonObject = new JsonObject();
    JsonArray jsonArray = new JsonArray();

    jsonObject.addProperty("starttime", startTimestamp);
    jsonObject.addProperty("endtime", endTimestamp);

    for (String userid : userIdList) {
      jsonArray.add(userid);
    }
    jsonObject.add("useridlist", jsonArray);

    String responseContent = postAndSanitize(GET_CHECKIN_SCHEDULE_DATA, jsonObject.toString());
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || tmpJson.get("schedule_list") == null || tmpJson.get("schedule_list").isJsonNull()
      || !tmpJson.get("schedule_list").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(tmpJson.get("schedule_list"),
      new TypeToken<List<WxCpCheckinSchedule>>() {
      }.getType()
    );
  }

  @Override
  public void setCheckinScheduleList(WxCpSetCheckinSchedule wxCpSetCheckinSchedule) throws WxErrorException {
    if (wxCpSetCheckinSchedule == null || wxCpSetCheckinSchedule.getGroupId() == null
      || wxCpSetCheckinSchedule.getYearmonth() == null
      || wxCpSetCheckinSchedule.getItems() == null || wxCpSetCheckinSchedule.getItems().isEmpty()) {
      throw new IllegalArgumentException("排班参数及groupid、yearmonth、items均不能为空");
    }
    postAndSanitize(SET_CHECKIN_SCHEDULE_DATA, WxCpGsonBuilder.create().toJson(wxCpSetCheckinSchedule));
  }

  @Override
  public void addCheckInUserFace(String userId, String userFace) throws WxErrorException {
    if (StringUtils.isBlank(userId) || StringUtils.isBlank(userFace)) {
      throw new IllegalArgumentException("userId 和 userFace 均不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("userid", userId);
    jsonObject.addProperty("userface", userFace);
    postAndSanitize(ADD_CHECK_IN_USER_FACE, jsonObject.toString());
  }

  private void validateCheckinOptionRequest(WxCpCheckinOptionRequest request, boolean requireGroupId) {
    if (request == null || request.getGroup() == null) {
      throw new IllegalArgumentException("打卡规则参数及group不能为空");
    }
    WxCpCheckinOptionRequest.CheckinGroup group = request.getGroup();
    if (requireGroupId && (group.getGroupId() == null || group.getGroupId() <= 0)) {
      throw new IllegalArgumentException("修改打卡规则时groupid必填且须大于0");
    }
    Integer groupType = group.getGroupType();
    if (groupType == null || groupType < 1 || groupType > 3) {
      throw new IllegalArgumentException("grouptype须为1、2或3");
    }
    if (StringUtils.isBlank(group.getGroupName()) || group.getGroupName().codePointCount(0, group.getGroupName().length()) > 40) {
      throw new IllegalArgumentException("groupname不能为空且长度不能超过40字符");
    }
    if (!requireGroupId) {
      WxCpCheckinOptionRequest.Range range = group.getRange();
      boolean hasRange = range != null && ((range.getPartyId() != null && !range.getPartyId().isEmpty())
        || (range.getUserId() != null && !range.getUserId().isEmpty())
        || (range.getTagId() != null && !range.getTagId().isEmpty()));
      if (!hasRange) {
        throw new IllegalArgumentException("打卡范围range中party_id、userid、tagid不可同时为空");
      }
      boolean hasWifi = group.getWifiMacInfos() != null && !group.getWifiMacInfos().isEmpty();
      boolean hasLoc = group.getLocInfos() != null && !group.getLocInfos().isEmpty();
      if (!hasWifi && !hasLoc) {
        throw new IllegalArgumentException("wifimac_infos与loc_infos不能同时为空");
      }
    }
  }

  @Override
  public void addCheckinOption(WxCpCheckinOptionRequest request) throws WxErrorException {
    validateCheckinOptionRequest(request, false);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(ADD_CHECKIN_OPTION);
    this.mainService.post(url, request.toJson());
  }

  @Override
  public void updateCheckinOption(WxCpCheckinOptionRequest request) throws WxErrorException {
    validateCheckinOptionRequest(request, true);
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(UPDATE_CHECKIN_OPTION);
    this.mainService.post(url, request.toJson());
  }

  @Override
  public void clearCheckinOptionArrayField(long groupId, List<Integer> clearFields, Boolean effectiveNow)
    throws WxErrorException {
    if (groupId <= 0) {
      throw new IllegalArgumentException("groupid须大于0");
    }
    if (clearFields == null || clearFields.isEmpty()) {
      throw new IllegalArgumentException("clear_field不能为空");
    }
    JsonArray fields = new JsonArray();
    for (Integer field : clearFields) {
      if (field == null || field < 1 || field > 4) {
        throw new IllegalArgumentException("clear_field元素须为1至4之间的整数");
      }
      fields.add(field);
    }
    if (clearFields.contains(3) && clearFields.contains(4)) {
      throw new IllegalArgumentException("wifimac_infos(3)和loc_infos(4)不可同时清空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("groupid", groupId);
    body.add("clear_field", fields);
    if (effectiveNow != null) {
      body.addProperty("effective_now", effectiveNow);
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(CLEAR_CHECKIN_OPTION_ARRAY_FIELD);
    this.mainService.post(url, body.toString());
  }

  @Override
  public void delCheckinOption(long groupId, Boolean effectiveNow) throws WxErrorException {
    if (groupId <= 0) {
      throw new IllegalArgumentException("groupid须大于0");
    }
    JsonObject body = new JsonObject();
    body.addProperty("groupid", groupId);
    if (effectiveNow != null) {
      body.addProperty("effective_now", effectiveNow);
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(DEL_CHECKIN_OPTION);
    this.mainService.post(url, body.toString());
  }

  @Override
  public void punchCorrection(@NonNull WxCpCheckinPunchCorrectionRequest request) throws WxErrorException {
    if (StringUtils.isBlank(request.getUserId())) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    if (request.getScheduleDateTime() == null || request.getScheduleDateTime() <= 0) {
      throw new IllegalArgumentException("scheduleDateTime 必须大于 0");
    }
    if (request.getCheckinTime() == null || request.getCheckinTime() <= 0) {
      throw new IllegalArgumentException("checkinTime 必须大于 0");
    }
    if (request.getRemark() != null && request.getRemark().getBytes(StandardCharsets.UTF_8).length > 512) {
      throw new IllegalArgumentException("remark 不能超过 512 字节");
    }
    postAndSanitize(PUNCH_CORRECTION, request.toJson());
  }

  @Override
  public void addCheckinRecord(@NonNull WxCpCheckinRecordAddRequest request) throws WxErrorException {
    List<WxCpCheckinRecordAddRequest.RecordItem> records = request.getRecords();
    if (records == null || records.isEmpty() || records.size() > 200) {
      throw new IllegalArgumentException("records 数量必须在 1 到 200 之间");
    }
    for (int i = 0; i < records.size(); i++) {
      validateCheckinRecordItem(records.get(i), i);
    }
    postAndSanitize(ADD_CHECKIN_RECORD, request.toJson());
  }

  private static void validateCheckinRecordItem(WxCpCheckinRecordAddRequest.RecordItem item, int idx) {
    if (item == null || StringUtils.isBlank(item.getUserId())) {
      throw new IllegalArgumentException("records[" + idx + "].userid 不能为空");
    }
    if (item.getCheckinTime() == null || item.getCheckinTime() <= 0) {
      throw new IllegalArgumentException("records[" + idx + "].checkin_time 必须大于 0");
    }
    if (StringUtils.isBlank(item.getLocationTitle()) || item.getLocationTitle().length() > 1024) {
      throw new IllegalArgumentException("records[" + idx + "].location_title 不能为空且不超过 1024 字符");
    }
    if (StringUtils.isBlank(item.getLocationDetail()) || item.getLocationDetail().length() > 1024) {
      throw new IllegalArgumentException("records[" + idx + "].location_detail 不能为空且不超过 1024 字符");
    }
    if (item.getNotes() != null && item.getNotes().length() > 1024) {
      throw new IllegalArgumentException("records[" + idx + "].notes 不能超过 1024 字符");
    }
    if (item.getWifiName() != null) {
      if (item.getWifiName().length() > 1024) {
        throw new IllegalArgumentException("records[" + idx + "].wifiname 不能超过 1024 字符");
      }
      if (StringUtils.isBlank(item.getWifiMac())) {
        throw new IllegalArgumentException("传入 wifiname 时 wifimac 必填");
      }
    }
    if (item.getWifiMac() != null && !WIFI_MAC_PATTERN.matcher(item.getWifiMac()).matches()) {
      throw new IllegalArgumentException("records[" + idx + "].wifimac 格式不合法");
    }
    if (item.getMediaIds() != null && item.getMediaIds().size() > 1) {
      throw new IllegalArgumentException("records[" + idx + "].mediaids 最多传 1 个");
    }
    if (item.getLat() != null && (item.getLat() < -90000000 || item.getLat() > 90000000)) {
      throw new IllegalArgumentException("records[" + idx + "].lat 必须在 [-90000000, 90000000] 之间");
    }
    if (item.getLng() != null && (item.getLng() < -180000000 || item.getLng() > 180000000)) {
      throw new IllegalArgumentException("records[" + idx + "].lng 必须在 [-180000000, 180000000] 之间");
    }
    if (item.getDeviceType() == null || item.getDeviceType() < 1 || item.getDeviceType() > 3) {
      throw new IllegalArgumentException("records[" + idx + "].device_type 必须为 1、2 或 3");
    }
    if (StringUtils.isBlank(item.getDeviceDetail()) || item.getDeviceDetail().length() > 40) {
      throw new IllegalArgumentException("records[" + idx + "].device_detail 不能为空且不超过 40 字符");
    }
  }

  @Override
  public WxCpHardwareCheckinDataResult getHardwareCheckinData(
    Integer filterType, @NonNull Date startTime, @NonNull Date endTime, @NonNull List<String> userIdList)
    throws WxErrorException {
    if (filterType != null && filterType != 1 && filterType != 2) {
      throw new IllegalArgumentException("filterType 仅支持 1 或 2");
    }
    long startTs = startTime.getTime() / 1000L;
    long endTs = endTime.getTime() / 1000L;
    if (endTs < startTs || endTs - startTs > MONTH_SECONDS) {
      throw new IllegalArgumentException("获取设备打卡数据时间跨度必须在 0 到 31 天之内");
    }
    if (userIdList.isEmpty() || userIdList.size() > USER_IDS_LIMIT) {
      throw new IllegalArgumentException("useridlist 数量必须在 1 到 100 之间");
    }
    JsonObject body = new JsonObject();
    if (filterType != null) {
      body.addProperty("filter_type", filterType);
    }
    body.addProperty("starttime", startTs);
    body.addProperty("endtime", endTs);
    JsonArray users = new JsonArray();
    for (String uid : userIdList) {
      if (StringUtils.isBlank(uid)) {
        throw new IllegalArgumentException("useridlist 元素不能为空");
      }
      users.add(uid);
    }
    body.add("useridlist", users);
    return WxCpHardwareCheckinDataResult.fromJson(postAndSanitize(GET_HARDWARE_CHECKIN_DATA, body.toString()));
  }

  private String getAndSanitize(String path) throws WxErrorException {
    try {
      String url = this.mainService.getWxCpConfigStorage().getApiUrl(path);
      return this.mainService.get(url, null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String path, String requestJson) throws WxErrorException {
    try {
      String url = this.mainService.getWxCpConfigStorage().getApiUrl(path);
      return this.mainService.post(url, requestJson);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
