package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.paygift.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.PayGiftActivityService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
}
