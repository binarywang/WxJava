package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreLeagueProductService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.league.product.*;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.LeagueProduct;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;

/** 微信小店优选联盟商品推广服务实现。 */
@RequiredArgsConstructor
public class WxStoreLeagueProductServiceImpl implements WxStoreLeagueProductService {
  private final BaseWxStoreServiceImpl<?, ?> service;

  @Override
  public HeadSupplierBatchAddResponse batchAddHeadSupplierItems(HeadSupplierBatchAddParam param) throws WxErrorException {
    return post(LeagueProduct.BATCH_ADD_HEAD_SUPPLIER_ITEMS, param, HeadSupplierBatchAddResponse.class);
  }

  @Override
  public PromotionPlanListResponse listSpuPromotionPlans(PromotionPlanListParam param) throws WxErrorException {
    return post(LeagueProduct.LIST_PROMOTION_PLANS, param, PromotionPlanListResponse.class);
  }

  @Override
  public PromotionTalentListResponse listSpuPromotionTalents(PromotionTalentListParam param) throws WxErrorException {
    return post(LeagueProduct.LIST_PROMOTION_TALENTS, param, PromotionTalentListResponse.class);
  }

  private <T extends WxStoreBaseResponse> T post(String url, Object body, Class<T> type) throws WxErrorException {
    String response = service.executeWithoutLog(SimplePostRequestExecutor.create(service), url, JsonUtils.encode(body));
    T result = JsonUtils.decodeWithoutLog(response, type);
    return result == null ? ResponseUtils.internalError(type) : result;
  }
}
