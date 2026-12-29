package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ElderMedical.GET_HOSP_NOTICE_LIST_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ElderMedical.GET_MED_REAL_NAME_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ElderMedical.GET_MSG_RELATION_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ElderMedical.PREVIEW_HOPS_NOTICE_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ElderMedical.PUBLIC_HOPS_NOTICE_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.ElderMedical.SET_HOPS_NOTICE_URL;

import cn.binarywang.wx.miniapp.api.WxMaElderMedicalService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetHospNoticeListRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetHospNoticeListResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetMsgRelationRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetMsgRelationResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetRealNameRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedGetRealNameResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedHopsNoticeResult;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedPreviewHopsNoticeRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedPublicHopsNoticeRequest;
import cn.binarywang.wx.miniapp.bean.eldermedical.WxMaElderMedSetHopsNoticeRequest;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序城市服务长辈就医服务实现。 */
@RequiredArgsConstructor
public class WxMaElderMedicalServiceImpl implements WxMaElderMedicalService {
  private final WxMaService service;

  @Override
  public WxMaElderMedGetRealNameResult getMedRealName(WxMaElderMedGetRealNameRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, GET_MED_REAL_NAME_URL, request, WxMaElderMedGetRealNameResult.class);
  }

  @Override
  public WxMaElderMedGetMsgRelationResult getMsgRelation(WxMaElderMedGetMsgRelationRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, GET_MSG_RELATION_URL, request, WxMaElderMedGetMsgRelationResult.class);
  }

  @Override
  public WxMaElderMedGetHospNoticeListResult getHospNoticeList(
      WxMaElderMedGetHospNoticeListRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, GET_HOSP_NOTICE_LIST_URL, request, WxMaElderMedGetHospNoticeListResult.class);
  }

  @Override
  public WxMaElderMedHopsNoticeResult previewHopsNotice(
      WxMaElderMedPreviewHopsNoticeRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, PREVIEW_HOPS_NOTICE_URL, request, WxMaElderMedHopsNoticeResult.class);
  }

  @Override
  public WxMaElderMedHopsNoticeResult publicHopsNotice(
      WxMaElderMedPublicHopsNoticeRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, PUBLIC_HOPS_NOTICE_URL, request, WxMaElderMedHopsNoticeResult.class);
  }

  @Override
  public WxMaElderMedHopsNoticeResult setHopsNotice(WxMaElderMedSetHopsNoticeRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, SET_HOPS_NOTICE_URL, request, WxMaElderMedHopsNoticeResult.class);
  }
}
