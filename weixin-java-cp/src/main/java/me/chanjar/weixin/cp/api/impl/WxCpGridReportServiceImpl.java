package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpGridReportService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportDetail;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportPage;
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
    try {
      String response = cpService.get(url(PATROL_GET_GRID_INFO), null);
      return WxCpGsonBuilder.create().fromJson(response, WxCpGridReportGrids.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private <T> T post(String path, JsonObject body, Class<T> type) throws WxErrorException {
    try {
      return WxCpGsonBuilder.create().fromJson(cpService.post(url(path), body.toString()), type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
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

  private JsonObject filters(Long beginCreateTime, Long beginModifyTime, String cursor, Integer limit) {
    if (limit != null && (limit < 1 || limit > 50)) {
      throw new IllegalArgumentException("上报事件每页数量须为 1 至 50");
    }
    JsonObject body = new JsonObject();
    if (beginCreateTime != null) {
      body.addProperty("begin_create_time", beginCreateTime);
    }
    if (beginModifyTime != null) {
      body.addProperty("begin_modify_time", beginModifyTime);
    }
    if (StringUtils.isNotEmpty(cursor)) {
      body.addProperty("cursor", cursor);
    }
    if (limit != null) {
      body.addProperty("limit", limit);
    }
    return body;
  }

  @Override
  public WxCpGridReportPage listPatrolOrders(
    Long beginCreateTime, Long beginModifyTime, String cursor, Integer limit) throws WxErrorException {
    return post(PATROL_GET_ORDER_LIST, filters(beginCreateTime, beginModifyTime, cursor, limit),
      WxCpGridReportPage.class);
  }

  @Override
  public WxCpGridReportDetail getPatrolOrder(String orderId) throws WxErrorException {
    return post(PATROL_GET_ORDER_INFO, requiredId("order_id", orderId), WxCpGridReportDetail.class);
  }

  @Override
  public WxCpGridReportGrids listResidentGrids() throws WxErrorException {
    try {
      String response = cpService.get(url(RESIDENT_GET_GRID_INFO), null);
      return WxCpGsonBuilder.create().fromJson(response, WxCpGridReportGrids.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpGridReportStatus getResidentCorpStatus(String gridId) throws WxErrorException {
    return post(RESIDENT_GET_CORP_STATUS, optionalId("grid_id", gridId), WxCpGridReportStatus.class);
  }

  @Override
  public WxCpGridReportStatus getResidentUserStatus(String userId) throws WxErrorException {
    return post(RESIDENT_GET_USER_STATUS, requiredId("userid", userId), WxCpGridReportStatus.class);
  }

  @Override
  public WxCpGridReportPage listResidentOrders(
    Long beginCreateTime, Long beginModifyTime, String cursor, Integer limit) throws WxErrorException {
    return post(RESIDENT_GET_ORDER_LIST, filters(beginCreateTime, beginModifyTime, cursor, limit),
      WxCpGridReportPage.class);
  }

  @Override
  public WxCpGridReportDetail getResidentOrder(String orderId) throws WxErrorException {
    return post(RESIDENT_GET_ORDER_INFO, requiredId("order_id", orderId), WxCpGridReportDetail.class);
  }

  @Override
  public WxCpGridReportStatistics getResidentCategoryStatistics(String categoryId) throws WxErrorException {
    return post(RESIDENT_CATEGORY_STATISTIC, optionalId("category_id", categoryId),
      WxCpGridReportStatistics.class);
  }
}
