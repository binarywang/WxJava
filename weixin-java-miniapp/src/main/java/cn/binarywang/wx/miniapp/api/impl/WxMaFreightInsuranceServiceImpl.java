package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaFreightInsuranceService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.freightinsurance.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.FreightInsurance.*;

@RequiredArgsConstructor
public class WxMaFreightInsuranceServiceImpl implements WxMaFreightInsuranceService {
  private final WxMaService service;

  private <T> T post(String url, Object request, Class<T> resultType) throws WxErrorException {
    String body = request == null ? "{}" : WxMaGsonBuilder.create().toJson(request);
    return execute(url, body, resultType);
  }

  private <T> T execute(String url, String body, Class<T> resultType) throws WxErrorException {
    try {
      String response = body == null ? service.get(url, null) : service.post(url, body);
      return WxMaGsonBuilder.create().fromJson(response, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaBaseResponse open() throws WxErrorException {
    return execute(OPEN_URL, null, WxMaBaseResponse.class);
  }

  @Override
  public WxMaFreightInsuranceQueryOpenResponse queryOpen() throws WxErrorException {
    return execute(QUERY_OPEN_URL, null, WxMaFreightInsuranceQueryOpenResponse.class);
  }

  @Override
  public WxMaFreightInsuranceCreateOrderResponse createOrder(WxMaFreightInsuranceCreateOrderRequest request) throws WxErrorException {
    return post(CREATE_ORDER_URL, request, WxMaFreightInsuranceCreateOrderResponse.class);
  }

  @Override
  public WxMaFreightInsuranceClaimResponse claim(WxMaFreightInsuranceClaimRequest request) throws WxErrorException {
    return post(CLAIM_URL, request, WxMaFreightInsuranceClaimResponse.class);
  }

  @Override
  public WxMaFreightInsuranceCreateChargeIdResponse createChargeId(WxMaFreightInsuranceCreateChargeIdRequest request) throws WxErrorException {
    return post(CREATE_CHARGE_ID_URL, request, WxMaFreightInsuranceCreateChargeIdResponse.class);
  }

  @Override
  public WxMaFreightInsuranceApplyPayResponse applyPay(WxMaFreightInsuranceApplyPayRequest request) throws WxErrorException {
    return post(APPLY_PAY_URL, request, WxMaFreightInsuranceApplyPayResponse.class);
  }

  @Override
  public WxMaFreightInsuranceGetPayOrderListResponse getPayOrderList(WxMaFreightInsuranceGetPayOrderListRequest request) throws WxErrorException {
    return post(GET_PAY_ORDER_LIST_URL, request, WxMaFreightInsuranceGetPayOrderListResponse.class);
  }

  @Override
  public WxMaBaseResponse refundPremium() throws WxErrorException {
    return post(REFUND_PREMIUM_URL, null, WxMaBaseResponse.class);
  }

  @Override
  public WxMaFreightInsuranceGetSummaryResponse getSummary(WxMaFreightInsuranceGetSummaryRequest request) throws WxErrorException {
    return post(GET_SUMMARY_URL, request, WxMaFreightInsuranceGetSummaryResponse.class);
  }

  @Override
  public WxMaFreightInsuranceGetOrderListResponse getOrderList(WxMaFreightInsuranceGetOrderListRequest request) throws WxErrorException {
    return post(GET_ORDER_LIST_URL, request, WxMaFreightInsuranceGetOrderListResponse.class);
  }

  @Override
  public WxMaBaseResponse updateNotifyFunds(WxMaFreightInsuranceUpdateNotifyFundsRequest request) throws WxErrorException {
    return post(UPDATE_NOTIFY_FUNDS_URL, request, WxMaBaseResponse.class);
  }
}
