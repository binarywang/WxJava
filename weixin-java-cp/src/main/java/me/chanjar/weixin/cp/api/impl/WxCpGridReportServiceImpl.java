package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGridReportService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.GridReport.*;

/** 企业微信巡查上报和居民上报。 */
@RequiredArgsConstructor
public class WxCpGridReportServiceImpl implements WxCpGridReportService {
  private final WxCpService cpService;

  private String url(String path) {
    return cpService.getWxCpConfigStorage().getApiUrl(path);
  }

  @Override
  public WxCpGridReportGrids listPatrolGrids() throws WxErrorException {
    String response = cpService.get(url(PATROL_GET_GRID_INFO), null);
    return WxCpGsonBuilder.create().fromJson(response, WxCpGridReportGrids.class);
  }
}
