package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpStoreMiniProgramService;
import me.chanjar.weixin.mp.bean.storemini.*;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.util.Collections;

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

  @Override
  public WxMpStoreChangeResult addStore(WxMpStoreAddRequest request) throws WxErrorException {
    return post(MINI_ADD_STORE, request, WxMpStoreChangeResult.class);
  }

  @Override
  public WxMpStoreInfoResult getStoreInfo(String poiId) throws WxErrorException {
    return post(MINI_GET_STORE_INFO, Collections.singletonMap("poi_id", poiId), WxMpStoreInfoResult.class);
  }

  @Override
  public WxMpStorePageResult getStoreList(int offset, int limit) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("offset", offset);
    body.addProperty("limit", limit);
    return post(MINI_GET_STORE_LIST, body, WxMpStorePageResult.class);
  }

  @Override
  public WxMpStoreMiniResult deleteStore(String poiId) throws WxErrorException {
    return post(MINI_DEL_STORE, Collections.singletonMap("poi_id", poiId), WxMpStoreMiniResult.class);
  }

  @Override
  public WxMpStoreChangeResult updateStore(WxMpStoreUpdateRequest request) throws WxErrorException {
    return post(MINI_UPDATE_STORE, request, WxMpStoreChangeResult.class);
  }
}
