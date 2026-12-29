package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Search.SUBMIT_PAGES_URL;

import cn.binarywang.wx.miniapp.api.WxMaSearchService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.search.WxMaSearchSubmitPagesRequest;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序搜一搜服务实现。 */
@RequiredArgsConstructor
public class WxMaSearchServiceImpl implements WxMaSearchService {
  private final WxMaService service;

  @Override
  public WxMaBaseResponse submitPages(WxMaSearchSubmitPagesRequest request)
      throws WxErrorException {
    return WxMaSensitiveRequest.post(service, SUBMIT_PAGES_URL, request, WxMaBaseResponse.class);
  }
}
