package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGridReportService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatistics;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatus;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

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

  private <T> T post(String path, JsonObject body, Class<T> type) throws WxErrorException {
    return WxCpGsonBuilder.create().fromJson(cpService.post(url(path), body.toString()), type);
  }

  private JsonObject optionalId(String key, String value) {
    JsonObject body = new JsonObject();
    if (StringUtils.isNotBlank(value)) {
      body.addProperty(key, value);
    }
    return body;
  }

  @Override
  public WxCpGridReportStatus getPatrolCorpStatus(String gridId) throws WxErrorException {
    return post(PATROL_GET_CORP_STATUS, optionalId("grid_id", gridId), WxCpGridReportStatus.class);
  }

  private JsonObject requiredId(String key, String value) {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException(key + " 不能为空");
    }
    return optionalId(key, value);
  }

  @Override
  public WxCpGridReportStatus getPatrolUserStatus(String userId) throws WxErrorException {
    return post(PATROL_GET_USER_STATUS, requiredId("userid", userId), WxCpGridReportStatus.class);
  }

  @Override
  public WxCpGridReportStatistics getPatrolCategoryStatistics(String categoryId) throws WxErrorException {
    return post(PATROL_CATEGORY_STATISTIC, optionalId("category_id", categoryId),
      WxCpGridReportStatistics.class);
  }
}
