package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpSchoolHealthService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.school.health.WxCpGetHealthReportStat;
import me.chanjar.weixin.cp.bean.school.health.WxCpGetReportAnswer;
import me.chanjar.weixin.cp.bean.school.health.WxCpGetReportJobIds;
import me.chanjar.weixin.cp.bean.school.health.WxCpGetReportJobInfo;
import org.apache.commons.lang3.StringUtils;

import java.util.Optional;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.School.*;

/**
 * 企业微信家校应用 健康上报接口实现类.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93676
 *
 * @author <a href="https://github.com/0katekate0">Wang_Wong</a> created on : 2022/5/31 9:16
 */
@Slf4j
@RequiredArgsConstructor
public class WxCpSchoolHealthServiceImpl implements WxCpSchoolHealthService {

  private final WxCpService cpService;

  @Override
  public WxCpGetHealthReportStat getHealthReportStat(@NonNull String date) throws WxErrorException {
    if (StringUtils.isBlank(date)) {
      throw new IllegalArgumentException("date 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("date", date);
    String responseContent = postAndSanitize(GET_HEALTH_REPORT_STAT, jsonObject.toString());
    return WxCpGetHealthReportStat.fromJson(responseContent);
  }

  @Override
  public WxCpGetReportJobIds getReportJobIds(Integer offset, Integer limit) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("offset", Optional.ofNullable(offset).orElse(0));
    jsonObject.addProperty("limit", Optional.ofNullable(limit).orElse(100));
    String responseContent = postAndSanitize(GET_REPORT_JOBIDS, jsonObject.toString());
    return WxCpGetReportJobIds.fromJson(responseContent);
  }

  @Override
  public WxCpGetReportJobInfo getReportJobInfo(@NonNull String jobId, @NonNull String date) throws WxErrorException {
    if (StringUtils.isBlank(jobId)) {
      throw new IllegalArgumentException("jobId 不能为空");
    }
    if (StringUtils.isBlank(date)) {
      throw new IllegalArgumentException("date 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("jobid", jobId);
    jsonObject.addProperty("date", date);
    String responseContent = postAndSanitize(GET_REPORT_JOB_INFO, jsonObject.toString());
    return WxCpGetReportJobInfo.fromJson(responseContent);
  }

  @Override
  public WxCpGetReportAnswer getReportAnswer(@NonNull String jobId, @NonNull String date, Integer offset,
                                             Integer limit) throws WxErrorException {
    if (StringUtils.isBlank(jobId)) {
      throw new IllegalArgumentException("jobId 不能为空");
    }
    if (StringUtils.isBlank(date)) {
      throw new IllegalArgumentException("date 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("jobid", jobId);
    jsonObject.addProperty("date", date);
    if (offset != null) {
      jsonObject.addProperty("offset", offset);
    }
    if (limit != null) {
      jsonObject.addProperty("limit", limit);
    }
    String responseContent = postAndSanitize(GET_REPORT_ANSWER, jsonObject.toString());
    return WxCpGetReportAnswer.fromJson(responseContent);
  }

  private String postAndSanitize(String path, String body) throws WxErrorException {
    try {
      String apiUrl = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      return this.cpService.post(apiUrl, body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

}
