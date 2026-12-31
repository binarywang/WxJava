package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaCalendarService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.calendar.WxCpOaCalendar;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.*;

/**
 * .
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2020-09-20
 */
@RequiredArgsConstructor
public class WxCpOaCalendarServiceImpl implements WxCpOaCalendarService {
  private final WxCpService wxCpService;

  @Override
  public String add(WxCpOaCalendar calendar) throws WxErrorException {
    return add(calendar, null);
  }

  @Override
  public String add(WxCpOaCalendar calendar, Integer agentId) throws WxErrorException {
    if (calendar == null) {
      throw new IllegalArgumentException("calendar 不能为空");
    }
    JsonObject body = new JsonObject();
    body.add("calendar", WxCpGsonBuilder.create().toJsonTree(calendar));
    if (agentId != null) {
      body.addProperty("agentid", agentId);
    }
    return postAndSanitize(CALENDAR_ADD, body.toString());
  }

  @Override
  public void update(WxCpOaCalendar calendar) throws WxErrorException {
    update(calendar, null);
  }

  @Override
  public void update(WxCpOaCalendar calendar, Integer skipPublicRange) throws WxErrorException {
    if (calendar == null) {
      throw new IllegalArgumentException("calendar 不能为空");
    }
    if (StringUtils.isBlank(calendar.getCalId())) {
      throw new IllegalArgumentException("calId 不能为空");
    }
    JsonObject body = new JsonObject();
    body.add("calendar", WxCpGsonBuilder.create().toJsonTree(calendar));
    if (skipPublicRange != null) {
      body.addProperty("skip_public_range", skipPublicRange);
    }
    postAndSanitize(CALENDAR_UPDATE, body.toString());
  }

  @Override
  public List<WxCpOaCalendar> get(List<String> calIds) throws WxErrorException {
    if (calIds == null || calIds.isEmpty() || calIds.size() > 1000) {
      throw new IllegalArgumentException("calIds 不能为空且最多支持1000条");
    }
    String response = postAndSanitize(CALENDAR_GET, GsonHelper.buildJsonObject("cal_id_list", calIds).toString());
    JsonObject root = GsonParser.parse(response);
    JsonElement listEl = root == null ? null : root.get("calendar_list");
    if (listEl == null || listEl.isJsonNull() || !listEl.isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create().fromJson(listEl.getAsJsonArray().toString(),
      new TypeToken<List<WxCpOaCalendar>>() {
      }.getType());
  }

  @Override
  public void delete(String calId) throws WxErrorException {
    if (StringUtils.isBlank(calId)) {
      throw new IllegalArgumentException("calId 不能为空");
    }
    postAndSanitize(CALENDAR_DEL, GsonHelper.buildJsonObject("cal_id", calId).toString());
  }

  private String postAndSanitize(String path, String body) throws WxErrorException {
    try {
      return this.wxCpService.post(this.wxCpService.getWxCpConfigStorage().getApiUrl(path), body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
