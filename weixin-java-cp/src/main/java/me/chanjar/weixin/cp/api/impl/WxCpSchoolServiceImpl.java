package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpSchoolService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.living.WxCpLivingResult;
import me.chanjar.weixin.cp.bean.school.*;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.School.*;

/**
 * 企业微信家校应用 复学码相关接口实现类.
 * https://developer.work.weixin.qq.com/document/path/93744
 *
 * @author <a href="https://github.com/0katekate0">Wang_Wong</a> created on : 2022/6/1 14:05
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpSchoolServiceImpl implements WxCpSchoolService {

  private final WxCpService cpService;

  @Override
  public WxCpCustomizeHealthInfo getTeacherCustomizeHealthInfo(String date, String nextKey, Integer limit) throws WxErrorException {
    if (StringUtils.isBlank(date)) {
      throw new IllegalArgumentException("date 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("date", date);
    jsonObject.addProperty("limit", Optional.ofNullable(limit).orElse(100));
    if (StringUtils.isNotBlank(nextKey)) {
      jsonObject.addProperty("next_key", nextKey);
    }
    String responseContent = postAndSanitize(GET_TEACHER_CUSTOMIZE_HEALTH_INFO, jsonObject.toString());
    return WxCpCustomizeHealthInfo.fromJson(responseContent);
  }

  @Override
  public WxCpCustomizeHealthInfo getStudentCustomizeHealthInfo(String date, String nextKey, Integer limit) throws WxErrorException {
    if (StringUtils.isBlank(date)) {
      throw new IllegalArgumentException("date 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("date", date);
    jsonObject.addProperty("limit", Optional.ofNullable(limit).orElse(100));
    if (StringUtils.isNotBlank(nextKey)) {
      jsonObject.addProperty("next_key", nextKey);
    }
    String responseContent = postAndSanitize(GET_STUDENT_CUSTOMIZE_HEALTH_INFO, jsonObject.toString());
    return WxCpCustomizeHealthInfo.fromJson(responseContent);
  }

  @Override
  public WxCpResultList getHealthQrCode(List<String> userIds, Integer type) throws WxErrorException {
    if (type == null) {
      throw new IllegalArgumentException("type 不能为空");
    }
    if (userIds == null || userIds.isEmpty()) {
      throw new IllegalArgumentException("userIds 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("type", type);
    JsonArray array = new JsonArray();
    for (String userId : userIds) {
      if (StringUtils.isBlank(userId)) {
        throw new IllegalArgumentException("userIds 不能包含空白元素");
      }
      array.add(userId);
    }
    jsonObject.add("userids", array);
    String responseContent = postAndSanitize(GET_HEALTH_QRCODE, jsonObject.toString());
    return WxCpResultList.fromJson(responseContent);
  }

  @Override
  public WxCpPaymentResult getPaymentResult(String paymentId) throws WxErrorException {
    if (StringUtils.isBlank(paymentId)) {
      throw new IllegalArgumentException("paymentId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("payment_id", paymentId);
    String responseContent = postAndSanitize(GET_PAYMENT_RESULT, jsonObject.toString());
    return WxCpPaymentResult.fromJson(responseContent);
  }

  @Override
  public WxCpTrade getTrade(String paymentId, String tradeNo) throws WxErrorException {
    if (StringUtils.isBlank(paymentId)) {
      throw new IllegalArgumentException("paymentId 不能为空");
    }
    if (StringUtils.isBlank(tradeNo)) {
      throw new IllegalArgumentException("tradeNo 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("payment_id", paymentId);
    jsonObject.addProperty("trade_no", tradeNo);
    String responseContent = postAndSanitize(GET_TRADE, jsonObject.toString());
    return WxCpTrade.fromJson(responseContent);
  }

  @Override
  public WxCpSchoolLivingInfo getLivingInfo(String livingId) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    try {
      String encodedLivingId = URLEncoder.encode(livingId, StandardCharsets.UTF_8.name());
      String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(GET_LIVING_INFO) + encodedLivingId;
      String responseContent = this.cpService.get(apiUrl, null);
      return WxCpSchoolLivingInfo.fromJson(responseContent);
    } catch (UnsupportedEncodingException e) {
      throw new IllegalStateException("UTF-8 encoding not supported", e);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpLivingResult.LivingIdResult getUserAllLivingId(String userId, String cursor, Integer limit) throws WxErrorException {
    return this.cpService.getLivingService().getUserAllLivingId(userId, cursor, limit);
  }

  @Override
  public WxCpSchoolWatchStat getWatchStat(String livingId, String nextKey) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    if (StringUtils.isNotBlank(nextKey)) {
      jsonObject.addProperty("next_key", nextKey);
    }
    jsonObject.addProperty("livingid", livingId);
    String responseContent = postAndSanitize(GET_WATCH_STAT, jsonObject.toString());
    return WxCpSchoolWatchStat.fromJson(responseContent);
  }

  @Override
  public WxCpSchoolUnwatchStat getUnwatchStat(String livingId, String nextKey) throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("livingId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    if (StringUtils.isNotBlank(nextKey)) {
      jsonObject.addProperty("next_key", nextKey);
    }
    jsonObject.addProperty("livingid", livingId);
    String responseContent = postAndSanitize(GET_UNWATCH_STAT, jsonObject.toString());
    return WxCpSchoolUnwatchStat.fromJson(responseContent);
  }

  @Override
  public WxCpLivingResult deleteReplayData(String livingId) throws WxErrorException {
    return cpService.getLivingService().deleteReplayData(livingId);
  }

  private <T> T livingStatV2(String path, String livingId, String nextCursor, Class<T> type)
    throws WxErrorException {
    if (StringUtils.isBlank(livingId)) {
      throw new IllegalArgumentException("直播ID不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("livingid", livingId);
    if (StringUtils.isNotBlank(nextCursor)) {
      body.addProperty("next_cursor", nextCursor);
    }
    return WxCpGsonBuilder.create().fromJson(postAndSanitize(path, body.toString()), type);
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

  @Override
  public WxCpSchoolWatchStatV2 getWatchStatV2(String livingId, String nextCursor) throws WxErrorException {
    return livingStatV2(GET_WATCH_STAT_V2, livingId, nextCursor, WxCpSchoolWatchStatV2.class);
  }

  @Override
  public WxCpSchoolUnwatchStatV2 getUnwatchStatV2(String livingId, String nextCursor) throws WxErrorException {
    return livingStatV2(GET_UNWATCH_STAT_V2, livingId, nextCursor, WxCpSchoolUnwatchStatV2.class);
  }
}
