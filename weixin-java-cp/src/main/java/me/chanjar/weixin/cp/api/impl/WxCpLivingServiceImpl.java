package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpLivingService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.living.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Living.*;

/**
 * 企业微信直播接口实现类.
 * https://developer.work.weixin.qq.com/document/path/93633
 *
 * @author <a href="https://github.com/0katekate0">Wang_Wong</a> created on  2021-12-21
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpLivingServiceImpl implements WxCpLivingService {
  private final WxCpService cpService;

  @Override
  public String getLivingCode(String openId, String livingId) throws WxErrorException {
    if (StringUtils.isBlank(openId) || StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("openId 和 livingId 均不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("openid", openId);
    jsonObject.addProperty("livingid", livingId);
    String responseContent = postAndSanitize(GET_LIVING_CODE, jsonObject.toString());
    return GsonHelper.getString(GsonParser.parse(responseContent), "living_code");
  }

  @Override
  public WxCpLivingInfo getLivingInfo(String livingId) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    String encodedLivingId;
    try {
      encodedLivingId = URLEncoder.encode(livingId, StandardCharsets.UTF_8.name());
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException("UTF-8 编码不可用", e);
    }
    String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_LIVING_INFO) + encodedLivingId;
    String responseContent;
    try {
      responseContent = this.cpService.get(apiUrl, null);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
    JsonObject root = GsonParser.parse(responseContent);
    JsonElement infoEl = root == null ? null : root.get("living_info");
    if (infoEl == null || infoEl.isJsonNull()) {
      return null;
    }
    return WxCpGsonBuilder.create().fromJson(infoEl, new TypeToken<WxCpLivingInfo>() {
    }.getType());
  }

  @Override
  public WxCpWatchStat getWatchStat(String livingId, String nextKey) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    if (StringUtils.isNotBlank(nextKey)) {
      jsonObject.addProperty("next_key", nextKey);
    }
    jsonObject.addProperty("livingid", livingId);
    String responseContent = postAndSanitize(GET_WATCH_STAT, jsonObject.toString());
    return WxCpWatchStat.fromJson(responseContent);
  }

  @Override
  public WxCpLivingResult.LivingIdResult getUserAllLivingId(String userId, String cursor, Integer limit) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("userId 不能为空");
    }
    if (limit != null && (limit < 1 || limit > 100)) {
      throw new IllegalArgumentException("limit 取值范围为 1 ~ 100");
    }
    JsonObject jsonObject = new JsonObject();
    if (cursor != null) {
      jsonObject.addProperty("cursor", cursor);
    }
    if (limit != null) {
      jsonObject.addProperty("limit", limit);
    }
    jsonObject.addProperty("userid", userId);
    String responseContent = postAndSanitize(GET_USER_ALL_LIVINGID, jsonObject.toString());
    return WxCpLivingResult.LivingIdResult.fromJson(responseContent);
  }

  @Override
  public WxCpLivingShareInfo getLivingShareInfo(String wwShareCode) throws WxErrorException {
    if (StringUtils.isBlank(wwShareCode)) {
      throw new IllegalArgumentException("wwShareCode 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("ww_share_code", wwShareCode);
    String responseContent = postAndSanitize(GET_LIVING_SHARE_INFO, jsonObject.toString());
    return WxCpLivingShareInfo.fromJson(responseContent);
  }

  @Override
  public String livingCreate(WxCpLivingCreateRequest request) throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("request 不能为空");
    }
    if (StringUtils.isBlank(request.getAnchorUserid()) || StringUtils.isBlank(request.getTheme())) {
      throw new IllegalArgumentException("anchorUserid 和 theme 均不能为空");
    }
    if (request.getLivingStart() == null || request.getLivingDuration() == null) {
      throw new IllegalArgumentException("livingStart 和 livingDuration 均不能为空");
    }
    String responseContent = postAndSanitize(CREATE, request.toJson());
    return GsonHelper.getString(GsonParser.parse(responseContent), "livingid");
  }

  @Override
  public WxCpLivingResult livingModify(WxCpLivingModifyRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getLivingId())) {
      throw new IllegalArgumentException("request 和 livingId 均不能为空");
    }
    String responseContent = postAndSanitize(MODIFY, request.toJson());
    return WxCpLivingResult.fromJson(responseContent);
  }

  @Override
  public WxCpLivingResult livingCancel(@NonNull String livingId) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("livingid", livingId);
    String responseContent = postAndSanitize(CANCEL, jsonObject.toString());
    return WxCpLivingResult.fromJson(responseContent);
  }

  @Override
  public WxCpLivingResult deleteReplayData(@NonNull String livingId) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("livingid", livingId);
    String responseContent = postAndSanitize(DELETE_REPLAY_DATA, jsonObject.toString());
    return WxCpLivingResult.fromJson(responseContent);
  }

  private String postAndSanitize(String path, String requestBody) throws WxErrorException {
    try {
      String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(apiUrl, requestBody);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

}
