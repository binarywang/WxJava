package me.chanjar.weixin.mp.api.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpStoreMiniProgramService;
import me.chanjar.weixin.mp.bean.storemini.*;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Store.*;

@RequiredArgsConstructor
public class WxMpStoreMiniProgramServiceImpl implements WxMpStoreMiniProgramService {
  private final WxMpService service;

  private <T> T post(WxMpApiUrl url, Object request, Class<T> type) throws WxErrorException {
    String body = WxMpGsonBuilder.create().toJson(request);
    return WxMpGsonBuilder.create().fromJson(service.post(url, body), type);
  }

  private <T> T get(WxMpApiUrl url, String query, Class<T> type) throws WxErrorException {
    return WxMpGsonBuilder.create().fromJson(service.get(url, query), type);
  }

  @Override
  public WxMpStoreCategoryResult getMerchantCategory() throws WxErrorException {
    return get(MINI_GET_MERCHANT_CATEGORY, null, WxMpStoreCategoryResult.class);
  }

  @Override
  public WxMpStoreMiniResult applyMerchant(WxMpStoreApplyMerchantRequest request) throws WxErrorException {
    return post(MINI_APPLY_MERCHANT, request, WxMpStoreMiniResult.class);
  }

  @Override
  public WxMpStoreMerchantAuditResult getMerchantAuditInfo(Long auditId) throws WxErrorException {
    return get(MINI_GET_MERCHANT_AUDIT_INFO, auditId == null ? null : "audit_id=" + auditId, WxMpStoreMerchantAuditResult.class);
  }

  @Override
  public WxMpStoreMiniResult modifyMerchant(WxMpStoreModifyMerchantRequest request) throws WxErrorException {
    return post(MINI_MODIFY_MERCHANT, request, WxMpStoreMiniResult.class);
  }

  @Override
  public WxMpStoreDistrictResult getDistrict() throws WxErrorException {
    return get(MINI_GET_DISTRICT, null, WxMpStoreDistrictResult.class);
  }

  @Override
  public WxMpStoreSearchMapResult searchMapPoi(WxMpStoreSearchMapRequest request) throws WxErrorException {
    return post(MINI_SEARCH_MAP_POI, request, WxMpStoreSearchMapResult.class);
  }

  @Override
  public WxMpStoreCreateMapResult createMapPoi(WxMpStoreCreateMapRequest request) throws WxErrorException {
    return post(MINI_CREATE_MAP_POI, request, WxMpStoreCreateMapResult.class);
  }
}
