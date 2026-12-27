package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpMarketCodeService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeActivationRequest;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeApplication;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeInfo;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeQuery;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Base64;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.MarketCode.*;

/** 公众号一物一码。 */
@RequiredArgsConstructor
public class WxMpMarketCodeServiceImpl implements WxMpMarketCodeService {
  private final WxMpService service;

  @Override
  public long applyCode(int codeCount, String isvApplicationId) throws WxErrorException {
    if (codeCount < 10000 || codeCount > 20000000 || codeCount % 10000 != 0 || StringUtils.isBlank(isvApplicationId)) {
      throw new IllegalArgumentException("请提供外部单号和 10000 至 20000000 之间的 10000 整数倍申请数量");
    }
    JsonObject body = new JsonObject();
    body.addProperty("code_count", codeCount);
    body.addProperty("isv_application_id", isvApplicationId);
    WxMpMarketCodeApplication application = WxMpGsonBuilder.create().fromJson(post(APPLY_CODE, body),
      WxMpMarketCodeApplication.class);
    if (application == null || application.getApplicationId() == null) {
      throw new WxErrorException("微信未返回二维码申请单号");
    }
    return application.getApplicationId();
  }

  @Override
  public WxMpMarketCodeApplication queryApplication(Long applicationId, String isvApplicationId) throws WxErrorException {
    JsonObject body = new JsonObject();
    if (applicationId != null) {
      body.addProperty("application_id", applicationId);
    }
    if (StringUtils.isNotBlank(isvApplicationId)) {
      body.addProperty("isv_application_id", isvApplicationId);
    }
    if (body.size() == 0) {
      throw new IllegalArgumentException("请提供申请单号或外部单号");
    }
    return WxMpGsonBuilder.create().fromJson(post(QUERY_APPLICATION, body), WxMpMarketCodeApplication.class);
  }

  @Override
  public byte[] downloadCodes(long applicationId, long codeStart, long codeEnd) throws WxErrorException {
    if (codeStart < 0 || codeEnd < codeStart) {
      throw new IllegalArgumentException("请提供有效的二维码起止位置");
    }
    JsonObject body = new JsonObject();
    body.addProperty("application_id", applicationId);
    body.addProperty("code_start", codeStart);
    body.addProperty("code_end", codeEnd);
    JsonObject result = GsonParser.parse(post(DOWNLOAD_CODES, body));
    if (!result.has("buffer") || !result.get("buffer").isJsonPrimitive()
      || StringUtils.isBlank(result.get("buffer").getAsString())) {
      throw new WxErrorException("微信未返回二维码包");
    }
    try {
      return Base64.getDecoder().decode(result.get("buffer").getAsString());
    } catch (IllegalArgumentException e) {
      throw new WxErrorException("二维码包 Base64 编码无效");
    }
  }

  private String post(WxMpApiUrl url, Object request) throws WxErrorException {
    try {
      return service.post(url, WxMpGsonBuilder.create().toJson(request));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void activateCodes(WxMpMarketCodeActivationRequest request) throws WxErrorException {
    post(ACTIVATE_CODES, request);
  }

  @Override
  public WxMpMarketCodeInfo queryActivation(WxMpMarketCodeQuery query) throws WxErrorException {
    if (query == null || (query.getApplicationId() == null) != (query.getCodeIndex() == null)) {
      throw new IllegalArgumentException("申请单号和偏移量必须同时提供");
    }
    int count = (query.getApplicationId() == null ? 0 : 1)
      + (StringUtils.isNotBlank(query.getCode()) ? 1 : 0) + (StringUtils.isNotBlank(query.getCodeUrl()) ? 1 : 0);
    if (count != 1) {
      throw new IllegalArgumentException("请提供且仅提供一种查询条件");
    }
    JsonObject body = new JsonObject();
    if (query.getApplicationId() != null) {
      body.addProperty("application_id", query.getApplicationId());
      body.addProperty("code_index", query.getCodeIndex());
    } else if (StringUtils.isNotBlank(query.getCode())) {
      body.addProperty("code", query.getCode());
    } else {
      body.addProperty("code_url", query.getCodeUrl());
    }
    return WxMpGsonBuilder.create().fromJson(post(QUERY_ACTIVATION, body), WxMpMarketCodeInfo.class);
  }

  @Override
  public WxMpMarketCodeInfo ticketToCode(String openId, String codeTicket) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("openid", openId);
    body.addProperty("code_ticket", codeTicket);
    return WxMpGsonBuilder.create().fromJson(post(TICKET_TO_CODE, body), WxMpMarketCodeInfo.class);
  }
}
