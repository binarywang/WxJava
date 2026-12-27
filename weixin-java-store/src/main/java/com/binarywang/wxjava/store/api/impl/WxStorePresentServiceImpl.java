package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStorePresentService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.present.PresentActivityListParam;
import com.binarywang.wxjava.store.bean.present.PresentActivityListResponse;
import com.binarywang.wxjava.store.bean.present.PresentActivityResponse;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Present;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;

/** 微信小店合作送礼服务实现。 */
@RequiredArgsConstructor
public class WxStorePresentServiceImpl implements WxStorePresentService {
  private final BaseWxStoreServiceImpl<?, ?> service;

  @Override
  public PresentActivityListResponse listPresentActivities(PresentActivityListParam param) throws WxErrorException {
    return post(Present.LIST_ACTIVITIES, JsonUtils.encode(param), PresentActivityListResponse.class);
  }

  @Override
  public PresentActivityResponse getPresentActivity(String shopAppId, String activityId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("shop_appid", shopAppId);
    request.addProperty("activity_id", activityId);
    return post(Present.GET_ACTIVITY, request.toString(), PresentActivityResponse.class);
  }

  private <T extends WxStoreBaseResponse> T post(String url, String body, Class<T> type) throws WxErrorException {
    String response = service.executeWithoutLog(SimplePostRequestExecutor.create(service), url, body);
    return ResponseUtils.decode(response, type);
  }
}
