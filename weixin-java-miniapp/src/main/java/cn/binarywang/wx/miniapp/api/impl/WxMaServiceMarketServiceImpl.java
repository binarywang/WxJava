package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ServiceMarket.INVOKE_SERVICE_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ServiceMarket.RETRIEVE_SERVICE_URL;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaServiceMarketService;
import cn.binarywang.wx.miniapp.bean.WxMaServiceMarketRequest;
import cn.binarywang.wx.miniapp.bean.WxMaServiceMarketResult;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

@RequiredArgsConstructor
public class WxMaServiceMarketServiceImpl implements WxMaServiceMarketService {
  private final WxMaService service;

  @Override
  public WxMaServiceMarketResult invokeService(WxMaServiceMarketRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(service, INVOKE_SERVICE_URL, request, WxMaServiceMarketResult.class);
  }

  @Override
  public WxMaServiceMarketResult retrieveServiceResult(String requestId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("request_id", requestId);
    return WxMaSensitiveRequest.post(service, RETRIEVE_SERVICE_URL, request, WxMaServiceMarketResult.class);
  }
}
