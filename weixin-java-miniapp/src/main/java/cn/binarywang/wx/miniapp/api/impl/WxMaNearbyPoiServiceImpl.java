package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.NearbyPoi.ADD_NEARBY_POI_URL;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaNearbyPoiService;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiRequest;
import cn.binarywang.wx.miniapp.bean.WxMaNearbyPoiResult;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

@RequiredArgsConstructor
public class WxMaNearbyPoiServiceImpl implements WxMaNearbyPoiService {
  private final WxMaService service;

  @Override
  public WxMaNearbyPoiResult addNearbyPoi(WxMaNearbyPoiRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(service, ADD_NEARBY_POI_URL, request, WxMaNearbyPoiResult.class);
  }
}
