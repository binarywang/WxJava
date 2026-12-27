package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.bean.trade.WxMaTradeGuaranteeStatusResponse;
import cn.binarywang.wx.miniapp.bean.trade.WxMaTradePenaltyListResponse;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaTradeGuaranteeService;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.TradeGuarantee.*;

@RequiredArgsConstructor
public class WxMaTradeGuaranteeServiceImpl implements WxMaTradeGuaranteeService {
  private final WxMaService service;

  @Override
  public WxMaTradePenaltyListResponse getPenaltyList(int offset, int limit) throws WxErrorException {
    return WxMaSensitiveRequest.get(this.service, GET_PENALTY_LIST_URL, "offset=" + offset + "&limit=" + limit, WxMaTradePenaltyListResponse.class);
  }

  @Override
  public WxMaTradeGuaranteeStatusResponse getGuaranteeStatus() throws WxErrorException {
    return WxMaSensitiveRequest.get(this.service, GET_GUARANTEE_STATUS_URL, null, WxMaTradeGuaranteeStatusResponse.class);
  }
}
