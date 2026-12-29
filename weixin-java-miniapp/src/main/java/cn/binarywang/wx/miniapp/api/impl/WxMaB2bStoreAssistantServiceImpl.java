package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2bStoreAssistant.BATCH_CREATE_RETAIL_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2bStoreAssistant.GET_RETAIL_INFO_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2bStoreAssistant.GET_RETAIL_MESSAGE_LIST_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2bStoreAssistant.GET_RETAIL_OPENID_LIST_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2bStoreAssistant.RETAIL_BUSINESS_APPLY_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2bStoreAssistant.RETAIL_NOTIFY_BUSINESS_URL;

import cn.binarywang.wx.miniapp.api.WxMaB2bStoreAssistantService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bBatchCreateRetailRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bBatchCreateRetailResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailInfoRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailInfoResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailMessageListRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailMessageListResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bGetRetailOpenidListResult;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bRetailBusinessApplyRequest;
import cn.binarywang.wx.miniapp.bean.b2b.storeassistant.WxMaB2bRetailNotifyBusinessRequest;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序 B2b 门店助手与消息通知服务实现。 */
@RequiredArgsConstructor
public class WxMaB2bStoreAssistantServiceImpl implements WxMaB2bStoreAssistantService {
  private final WxMaService service;

  @Override
  public WxMaBaseResponse retailBusinessApply(WxMaB2bRetailBusinessApplyRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, RETAIL_BUSINESS_APPLY_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bBatchCreateRetailResult batchCreateRetail(WxMaB2bBatchCreateRetailRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, BATCH_CREATE_RETAIL_URL, request, WxMaB2bBatchCreateRetailResult.class);
  }

  @Override
  public WxMaB2bGetRetailInfoResult getRetailInfo(WxMaB2bGetRetailInfoRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
            service, GET_RETAIL_INFO_URL, request, WxMaB2bGetRetailInfoResult.class)
        .normalize();
  }

  @Override
  public WxMaB2bGetRetailOpenidListResult getRetailOpenidList(int limit, String pageContext)
      throws WxErrorException {
    Map<String, Object> body = new HashMap<>(4);
    body.put("limit", limit);
    body.put("page_context", pageContext != null ? pageContext : "");
    return WxMaSensitiveRequest.post(
        service, GET_RETAIL_OPENID_LIST_URL, body, WxMaB2bGetRetailOpenidListResult.class);
  }

  @Override
  public WxMaBaseResponse retailNotifyBusiness(WxMaB2bRetailNotifyBusinessRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, RETAIL_NOTIFY_BUSINESS_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bGetRetailMessageListResult getRetailMessageList(
      WxMaB2bGetRetailMessageListRequest request) throws WxErrorException {
    return WxMaSensitiveRequest.post(
        service, GET_RETAIL_MESSAGE_LIST_URL, request, WxMaB2bGetRetailMessageListResult.class);
  }
}
