package me.chanjar.weixin.cp.api.impl;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaScheduleService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.WxCpOaSchedule;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * 企业微信日程接口实现类.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2020-12-25
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpOaOaScheduleServiceImpl implements WxCpOaScheduleService {
  private final WxCpService cpService;

  @Override
  public String add(WxCpOaSchedule schedule, Integer agentId) throws WxErrorException {
    if (schedule == null) {
      throw new IllegalArgumentException("schedule 不能为空");
    }
    Map<String, Serializable> param;
    if (agentId == null) {
      param = ImmutableMap.of("schedule", schedule);
    } else {
      param = ImmutableMap.of("schedule", schedule, "agentid", agentId);
    }
    return postAndSanitize(SCHEDULE_ADD, WxCpGsonBuilder.create().toJson(param));
  }

  @Override
  public void update(WxCpOaSchedule schedule) throws WxErrorException {
    if (schedule == null) {
      throw new IllegalArgumentException("schedule 不能为空");
    }
    postAndSanitize(SCHEDULE_UPDATE, WxCpGsonBuilder.create().toJson(ImmutableMap.of("schedule", schedule)));
  }

  @Override
  public List<WxCpOaSchedule> getDetails(List<String> scheduleIds) throws WxErrorException {
    if (scheduleIds == null || scheduleIds.isEmpty() || scheduleIds.size() > 1000) {
      throw new IllegalArgumentException("scheduleIds 不能为空且最多支持1000条");
    }
    final String response = postAndSanitize(SCHEDULE_GET,
      WxCpGsonBuilder.create().toJson(ImmutableMap.of("schedule_id_list", scheduleIds)));
    JsonObject root = GsonParser.parse(response);
    if (root == null || root.get("schedule_list") == null || root.get("schedule_list").isJsonNull()
      || !root.get("schedule_list").isJsonArray()) {
      return java.util.Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(root.get("schedule_list"),
      new TypeToken<List<WxCpOaSchedule>>() {
      }.getType());
  }

  @Override
  public void delete(String scheduleId) throws WxErrorException {
    if (StringUtils.isBlank(scheduleId)) {
      throw new IllegalArgumentException("scheduleId 不能为空");
    }
    postAndSanitize(SCHEDULE_DEL,
      WxCpGsonBuilder.create().toJson(ImmutableMap.of("schedule_id", scheduleId)));
  }

  @Override
  public List<WxCpOaSchedule> listByCalendar(String calId, Integer offset, Integer limit) throws WxErrorException {
    if (StringUtils.isBlank(calId)) {
      throw new IllegalArgumentException("calId 不能为空");
    }
    if (limit != null && (limit < 1 || limit > 1000)) {
      throw new IllegalArgumentException("limit 取值范围为 1 ~ 1000");
    }
    final Map<String, Object> param = new HashMap<>(3);
    param.put("cal_id", calId);
    if (offset != null) {
      param.put("offset", offset);
    }
    if (limit != null) {
      param.put("limit", limit);
    }
    final String response = postAndSanitize(SCHEDULE_LIST, WxCpGsonBuilder.create().toJson(param));
    JsonObject root = GsonParser.parse(response);
    if (root == null || root.get("schedule_list") == null || root.get("schedule_list").isJsonNull()
      || !root.get("schedule_list").isJsonArray()) {
      return java.util.Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(root.get("schedule_list"),
      new TypeToken<List<WxCpOaSchedule>>() {
      }.getType());
  }

  private String postAndSanitize(String path, String requestBody) throws WxErrorException {
    try {
      return this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(path), requestBody);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpBaseResp addAttendees(String scheduleId, List<String> userIds) throws WxErrorException {
    return updateAttendees(SCHEDULE_ADD_ATTENDEES, scheduleId, userIds);
  }

  @Override
  public WxCpBaseResp delAttendees(String scheduleId, List<String> userIds) throws WxErrorException {
    return updateAttendees(SCHEDULE_DEL_ATTENDEES, scheduleId, userIds);
  }

  private WxCpBaseResp updateAttendees(String path, String scheduleId, List<String> userIds)
    throws WxErrorException {
    if (StringUtils.isBlank(scheduleId)) {
      throw new IllegalArgumentException("scheduleId 不能为空");
    }
    if (userIds == null || userIds.isEmpty()) {
      throw new IllegalArgumentException("attendees 列表不能为空");
    }
    if (userIds.size() > 1000) {
      throw new IllegalArgumentException("attendees 列表最多支持 1000 人");
    }
    JsonObject body = new JsonObject();
    body.addProperty("schedule_id", scheduleId);
    JsonArray attendees = new JsonArray();
    for (int i = 0; i < userIds.size(); i++) {
      String userId = userIds.get(i);
      if (StringUtils.isBlank(userId) || userId.getBytes(StandardCharsets.UTF_8).length > 64) {
        throw new IllegalArgumentException("attendees[" + i + "].userid 不能为空且不能超过 64 字节");
      }
      JsonObject attendee = new JsonObject();
      attendee.addProperty("userid", userId);
      attendees.add(attendee);
    }
    body.add("attendees", attendees);
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return WxCpBaseResp.fromJson(this.cpService.post(url, body.toString()));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String update(WxCpOaSchedule schedule, Integer opMode, Long opStartTime) throws WxErrorException {
    if (schedule == null) {
      throw new IllegalArgumentException("schedule 不能为空");
    }
    validateRepeatScheduleOp(opMode, opStartTime);
    JsonObject body = new JsonObject();
    body.add("schedule", WxCpGsonBuilder.create().toJsonTree(schedule));
    if (opMode != null) {
      body.addProperty("op_mode", opMode);
    }
    if (opStartTime != null) {
      body.addProperty("op_start_time", opStartTime);
    }
    try {
      String response = this.cpService.post(
        this.cpService.getWxCpConfigStorage().getApiUrl(SCHEDULE_UPDATE), body.toString());
      if (StringUtils.isNotBlank(response)) {
        JsonObject respJson = GsonParser.parse(response);
        if (respJson.has("schedule_id") && !respJson.get("schedule_id").isJsonNull()) {
          return respJson.get("schedule_id").getAsString();
        }
      }
      return schedule.getScheduleId();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void delete(String scheduleId, Integer opMode, Long opStartTime) throws WxErrorException {
    if (StringUtils.isBlank(scheduleId)) {
      throw new IllegalArgumentException("scheduleId 不能为空");
    }
    validateRepeatScheduleOp(opMode, opStartTime);
    JsonObject body = new JsonObject();
    body.addProperty("schedule_id", scheduleId);
    if (opMode != null) {
      body.addProperty("op_mode", opMode);
    }
    if (opStartTime != null) {
      body.addProperty("op_start_time", opStartTime);
    }
    try {
      this.cpService.post(this.cpService.getWxCpConfigStorage().getApiUrl(SCHEDULE_DEL), body.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void validateRepeatScheduleOp(Integer opMode, Long opStartTime) {
    if (opMode != null && (opMode < 0 || opMode > 2)) {
      throw new IllegalArgumentException("opMode 必须为 0、1 或 2");
    }
    if ((Integer.valueOf(1).equals(opMode) || Integer.valueOf(2).equals(opMode))
      && (opStartTime == null || opStartTime <= 0)) {
      throw new IllegalArgumentException("opMode 为 1 或 2 时 opStartTime 不能为空且须大于 0");
    }
  }
}
