package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.NearbyPoi.ADD_NEARBY_POI_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.NearbyPoi.DELETE_NEARBY_POI_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.NearbyPoi.GET_NEARBY_POI_LIST_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.NearbyPoi.SET_NEARBY_POI_SHOW_STATUS_URL;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaNearbyPoiService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiListResult;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiRequest;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiResult;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

@RequiredArgsConstructor
public class WxMaNearbyPoiServiceImpl implements WxMaNearbyPoiService {
  private final WxMaService service;

  @Override
  public WxMaNearbyPoiResult addNearbyPoi(WxMaNearbyPoiRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(service, ADD_NEARBY_POI_URL, request, WxMaNearbyPoiResult.class);
  }

  @Override
  public WxMaBaseResponse deleteNearbyPoi(String poiId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("poi_id", poiId);
    return WxMaSensitiveRequest.post(service, DELETE_NEARBY_POI_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaNearbyPoiListResult getNearbyPoiList(int page, int pageRows) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("page", page);
    request.addProperty("page_rows", pageRows);
    return WxMaSensitiveRequest.post(service, GET_NEARBY_POI_LIST_URL, request, WxMaNearbyPoiListResult.class);
  }

  @Override
  public WxMaBaseResponse setNearbyPoiShowStatus(String poiId, boolean show) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("poi_id", poiId);
    request.addProperty("status", show ? 1 : 0);
    return WxMaSensitiveRequest.post(service, SET_NEARBY_POI_SHOW_STATUS_URL, request, WxMaBaseResponse.class);
  }
}
