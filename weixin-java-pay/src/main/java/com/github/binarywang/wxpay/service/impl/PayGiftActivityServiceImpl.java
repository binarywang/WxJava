package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.paygift.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.PayGiftActivityService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
}
