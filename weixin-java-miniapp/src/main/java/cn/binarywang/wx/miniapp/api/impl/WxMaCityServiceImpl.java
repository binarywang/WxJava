package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.CityService.CHECK_REAL_NAME_INFO_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.CityService.GET_SERVICE_PATH_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.CityService.SEND_CHANNEL_MSG_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.CityService.SEND_MSG_DATA_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.CityService.TRANSPORT_CODE_GET_BUSINESS_VIEW_URL;

import cn.binarywang.wx.miniapp.api.WxMaCityService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCheckRealNameInfoRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCheckRealNameInfoResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceGetServicePathRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceGetServicePathResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendChannelMsgRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendMsgDataRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaCityServiceSendMsgDataResult;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaTransportCodeBusinessViewRequest;
import cn.binarywang.wx.miniapp.bean.cityservice.WxMaTransportCodeBusinessViewResult;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序城市服务与医疗助手基础服务实现。 */
@RequiredArgsConstructor
public class WxMaCityServiceImpl implements WxMaCityService {
  private final WxMaService service;

  @Override
  public WxMaCityServiceGetServicePathResult getServicePath(
      WxMaCityServiceGetServicePathRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, GET_SERVICE_PATH_URL, request, WxMaCityServiceGetServicePathResult.class);
  }

  @Override
  public WxMaCityServiceSendMsgDataResult sendMsgData(WxMaCityServiceSendMsgDataRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, SEND_MSG_DATA_URL, request, WxMaCityServiceSendMsgDataResult.class);
  }

  @Override
  public WxMaCheckRealNameInfoResult checkRealNameInfo(WxMaCheckRealNameInfoRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, CHECK_REAL_NAME_INFO_URL, request, WxMaCheckRealNameInfoResult.class);
  }

  @Override
  public WxMaTransportCodeBusinessViewResult getTransportCodeBusinessView(
      WxMaTransportCodeBusinessViewRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service,
        TRANSPORT_CODE_GET_BUSINESS_VIEW_URL,
        request,
        WxMaTransportCodeBusinessViewResult.class);
  }

  @Override
  public WxMaBaseResponse sendChannelMsg(WxMaCityServiceSendChannelMsgRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, SEND_CHANNEL_MSG_URL, request, WxMaBaseResponse.class);
  }
}
