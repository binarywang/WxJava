package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.paygift.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.PayGiftActivityService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.StringJoiner;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/** 支付有礼存量活动管理。 */
@RequiredArgsConstructor
public class PayGiftActivityServiceImpl implements PayGiftActivityService {
  private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
  private final WxPayService payService;

  private String pathId(String id) throws WxPayException {
    if (StringUtils.isBlank(id) || ".".equals(id) || "..".equals(id)) {
      throw new WxPayException("路径中的标识不能为空或相对路径");
    }
    return SensitiveRequestUtils.encodeQueryValue(id).replace("+", "%20");
  }

  @Override
  public PayGiftActivity get(String activityId) throws WxPayException {
    String path = String.format("/v3/marketing/paygiftactivity/activities/%s", pathId(activityId));
    return GSON.fromJson(payService.getV3(payService.getPayBaseUrl() + path), PayGiftActivity.class);
  }

  private StringJoiner pagination(Integer offset, Integer limit) throws WxPayException {
    if ((offset != null && offset < 0) || (limit != null && limit < 1)) {
      throw new WxPayException("分页页码不能为负，分页大小须为正数");
    }
    StringJoiner query = new StringJoiner("&", "?", "").setEmptyValue("");
    if (offset != null) {
      query.add("offset=" + offset);
    }
    if (limit != null) {
      query.add("limit=" + limit);
    }
    return query;
  }

  @Override
  public PayGiftMerchantPage listMerchants(String activityId, Integer offset, Integer limit) throws WxPayException {
    String path = String.format("/v3/marketing/paygiftactivity/activities/%s/merchants", pathId(activityId));
    String url = payService.getPayBaseUrl() + path + pagination(offset, limit);
    return GSON.fromJson(payService.getV3(url), PayGiftMerchantPage.class);
  }

  @Override
  public PayGiftGoodsPage listGoods(String activityId, Integer offset, Integer limit) throws WxPayException {
    String path = String.format("/v3/marketing/paygiftactivity/activities/%s/goods", pathId(activityId));
    String url = payService.getPayBaseUrl() + path + pagination(offset, limit);
    return GSON.fromJson(payService.getV3(url), PayGiftGoodsPage.class);
  }

  @Override
  public PayGiftTermination terminate(String activityId) throws WxPayException {
    String path = String.format("/v3/marketing/paygiftactivity/activities/%s/terminate", pathId(activityId));
    return GSON.fromJson(payService.postV3(payService.getPayBaseUrl() + path, ""), PayGiftTermination.class);
  }

  private String merchantChange(List<String> merchantIds, String key, String requestNo) throws WxPayException {
    if (merchantIds == null || merchantIds.isEmpty() || StringUtils.isBlank(requestNo) || requestNo.length() > 128) {
      throw new WxPayException("须提供发券商户号列表和不超过128个字符的请求单号");
    }
    for (String id : merchantIds) {
      if (StringUtils.isBlank(id) || id.length() > 15) {
        throw new WxPayException("商户号不能为空且最多15个字符");
      }
    }
    JsonObject body = new JsonObject();
    body.add("merchant_id_list", GSON.toJsonTree(merchantIds));
    body.addProperty(key, requestNo);
    return body.toString();
  }

  @Override
  public PayGiftMerchantAddResult addMerchants(
    String activityId, List<String> merchantIds, String requestNo) throws WxPayException {
    String path = String.format("/v3/marketing/paygiftactivity/activities/%s/merchants/add", pathId(activityId));
    String data = merchantChange(merchantIds, "add_request_no", requestNo);
    String response = payService.postV3(payService.getPayBaseUrl() + path, data);
    return GSON.fromJson(response, PayGiftMerchantAddResult.class);
  }

  @Override
  public PayGiftActivityPage list(PayGiftActivityQuery query) throws WxPayException {
    if (query == null || query.getOffset() == null || query.getLimit() == null) {
      throw new WxPayException("查询活动列表须指定分页页码和大小");
    }
    StringJoiner params = pagination(query.getOffset(), query.getLimit());
    if (query.getActivityName() != null) {
      params.add("activity_name=" + SensitiveRequestUtils.encodeQueryValue(query.getActivityName()));
    }
    if (query.getActivityStatus() != null) {
      params.add("activity_status=" + SensitiveRequestUtils.encodeQueryValue(query.getActivityStatus()));
    }
    if (query.getAwardType() != null) {
      params.add("award_type=" + SensitiveRequestUtils.encodeQueryValue(query.getAwardType()));
    }
    String url = payService.getPayBaseUrl() + "/v3/marketing/paygiftactivity/activities" + params;
    return GSON.fromJson(payService.getV3(url), PayGiftActivityPage.class);
  }

  @Override
  public PayGiftMerchantDeleteResult deleteMerchants(
    String activityId, List<String> merchantIds, String requestNo) throws WxPayException {
    String path = String.format("/v3/marketing/paygiftactivity/activities/%s/merchants/delete", pathId(activityId));
    String data = merchantChange(merchantIds, "delete_request_no", requestNo);
    String response = payService.postV3(payService.getPayBaseUrl() + path, data);
    return GSON.fromJson(response, PayGiftMerchantDeleteResult.class);
  }
}
