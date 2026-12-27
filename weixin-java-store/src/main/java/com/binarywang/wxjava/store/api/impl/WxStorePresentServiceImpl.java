package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStorePresentService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.present.*;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Present;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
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

  @Override
  public PresentAppJumpResponse setPresentReceiver(PresentReceiverSetParam param) throws WxErrorException {
    return post(Present.SET_RECEIVER, JsonUtils.encode(param), PresentAppJumpResponse.class);
  }

  @Override
  public PresentOrderCreateResponse createPresentOrder(PresentOrderCreateParam param) throws WxErrorException {
    return post(Present.CREATE_ORDER, JsonUtils.encode(param), PresentOrderCreateResponse.class);
  }

  @Override
  public PresentOrderListResponse listPresentOrders(PresentOrderListParam param) throws WxErrorException {
    return post(Present.LIST_ORDERS, JsonUtils.encode(param), PresentOrderListResponse.class);
  }

  @Override
  public PresentReceiverOrderListResponse listReceiverOrders(PresentReceiverOrderListParam param) throws WxErrorException {
    return post(Present.LIST_RECEIVER_ORDERS, JsonUtils.encode(param), PresentReceiverOrderListResponse.class);
  }

  @Override
  public PresentOrderResponse getPresentOrder(String presentOrderId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("present_order_id", presentOrderId);
    return post(Present.GET_ORDER, request.toString(), PresentOrderResponse.class);
  }

  @Override
  public WxStoreBaseResponse setPresentWishMessage(String presentOrderId, String wishMessage) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("present_order_id", presentOrderId);
    request.addProperty("wish_message", wishMessage);
    return post(Present.SET_WISH_MESSAGE, request.toString(), WxStoreBaseResponse.class);
  }

  private <T extends WxStoreBaseResponse> T post(String url, String body, Class<T> type) throws WxErrorException {
    try {
      String response = service.executeWithoutLog(SimplePostRequestExecutor.create(service), url, body);
      T result = JsonUtils.decodeWithoutLog(response, type);
      return result == null ? ResponseUtils.internalError(type) : result;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
