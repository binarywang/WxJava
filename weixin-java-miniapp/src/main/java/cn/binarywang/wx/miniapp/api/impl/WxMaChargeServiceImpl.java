package cn.binarywang.wx.miniapp.api.impl;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Charge.GET_RECENT_AVERAGE_USAGE_URL;
import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Charge.GET_USAGE_DETAIL_URL;

import cn.binarywang.wx.miniapp.api.WxMaChargeService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.charge.WxMaChargeRecentAverageResult;
import cn.binarywang.wx.miniapp.bean.charge.WxMaChargeUsageDetailResult;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

/** 小程序付费能力用量统计服务实现。 */
@RequiredArgsConstructor
public class WxMaChargeServiceImpl implements WxMaChargeService {
  private final WxMaService service;

  @Override
  public WxMaChargeUsageDetailResult getUsageDetail(String spuId, int offset, int limit)
      throws WxErrorException {
    String query =
        "spuId="
            + SensitiveRequestUtils.encodeQueryValue(spuId)
            + "&offset="
            + offset
            + "&limit="
            + limit;
    return WxMaSensitiveRequest.get(
        service, GET_USAGE_DETAIL_URL, query, WxMaChargeUsageDetailResult.class);
  }

  @Override
  public WxMaChargeRecentAverageResult getRecentAverageUsage(String spuId)
      throws WxErrorException {
    String query = "spuId=" + SensitiveRequestUtils.encodeQueryValue(spuId);
    return WxMaSensitiveRequest.get(
        service, GET_RECENT_AVERAGE_USAGE_URL, query, WxMaChargeRecentAverageResult.class);
  }
}
