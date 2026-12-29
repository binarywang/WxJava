package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpSecurityService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityAdminOperLogRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityAdminOperLogResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityFileOperRecordRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityFileOperRecordResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityMemberOperLogRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityMemberOperLogResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityScreenOperRecordRequest;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityScreenOperRecordResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityServerDomainIp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Security.ADMIN_OPER_LOG_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Security.GET_FILE_OPER_RECORD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Security.GET_SCREEN_OPER_RECORD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Security.GET_SERVER_DOMAIN_IP;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Security.MEMBER_OPER_LOG_LIST;

/** 企业微信安全管理与审计日志接口实现。 */
@RequiredArgsConstructor
public class WxCpSecurityServiceImpl implements WxCpSecurityService {
  private final WxCpService cpService;

  protected <T extends WxCpBaseResp> T get(String path, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.get(url, null);
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  protected <T extends WxCpBaseResp> T post(String path, JsonObject request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, request.toString());
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  protected void validateTimeRange(Long startTime, Long endTime, long maxSpanSeconds, String spanDesc) {
    if (startTime == null || endTime == null || startTime < 0 || endTime < startTime) {
      throw new IllegalArgumentException("start_time与end_time不能为空且end_time须大于等于start_time");
    }
    if (endTime - startTime > maxSpanSeconds) {
      throw new IllegalArgumentException("查询时间跨度不能超过" + spanDesc);
    }
  }

  @Override
  public WxCpSecurityServerDomainIp getServerDomainIp() throws WxErrorException {
    return get(GET_SERVER_DOMAIN_IP, WxCpSecurityServerDomainIp.class);
  }

  @Override
  public WxCpSecurityFileOperRecordResult getFileOperRecord(WxCpSecurityFileOperRecordRequest request)
    throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("查询参数不能为空");
    }
    validateTimeRange(request.getStartTime(), request.getEndTime(), 14L * 24 * 3600, "14天");
    if (request.getUserIdList() != null && request.getUserIdList().size() > 100) {
      throw new IllegalArgumentException("userid_list单次最多传100个");
    }
    if (request.getLimit() != null && (request.getLimit() < 1 || request.getLimit() > 1000)) {
      throw new IllegalArgumentException("limit须在1至1000之间");
    }
    return post(GET_FILE_OPER_RECORD, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(),
      WxCpSecurityFileOperRecordResult.class);
  }

  @Override
  public WxCpSecurityScreenOperRecordResult getScreenOperRecord(WxCpSecurityScreenOperRecordRequest request)
    throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("查询参数不能为空");
    }
    validateTimeRange(request.getStartTime(), request.getEndTime(), 14L * 24 * 3600, "14天");
    if (request.getUserIdList() != null && request.getUserIdList().size() > 100) {
      throw new IllegalArgumentException("userid_list单次最多传100个");
    }
    if (request.getDepartmentIdList() != null && request.getDepartmentIdList().size() > 100) {
      throw new IllegalArgumentException("department_id_list单次最多传100个");
    }
    if (request.getLimit() != null && (request.getLimit() < 1 || request.getLimit() > 1000)) {
      throw new IllegalArgumentException("limit须在1至1000之间");
    }
    return post(GET_SCREEN_OPER_RECORD, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(),
      WxCpSecurityScreenOperRecordResult.class);
  }

  protected void validateOperLogRange(Long startTime, Long endTime, Integer limit) {
    if (startTime == null || endTime == null || startTime < 0 || endTime <= startTime) {
      throw new IllegalArgumentException("start_time与end_time不能为空且end_time须大于start_time");
    }
    if (endTime - startTime > 7L * 24 * 3600) {
      throw new IllegalArgumentException("查询时间跨度不能超过7天");
    }
    if (limit != null && (limit < 1 || limit > 400)) {
      throw new IllegalArgumentException("limit须在1至400之间");
    }
  }

  @Override
  public WxCpSecurityMemberOperLogResult listMemberOperLog(WxCpSecurityMemberOperLogRequest request)
    throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("查询参数不能为空");
    }
    validateOperLogRange(request.getStartTime(), request.getEndTime(), request.getLimit());
    return post(MEMBER_OPER_LOG_LIST, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(),
      WxCpSecurityMemberOperLogResult.class);
  }

  @Override
  public WxCpSecurityAdminOperLogResult listAdminOperLog(WxCpSecurityAdminOperLogRequest request)
    throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("查询参数不能为空");
    }
    validateOperLogRange(request.getStartTime(), request.getEndTime(), request.getLimit());
    return post(ADMIN_OPER_LOG_LIST, WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject(),
      WxCpSecurityAdminOperLogResult.class);
  }
}
