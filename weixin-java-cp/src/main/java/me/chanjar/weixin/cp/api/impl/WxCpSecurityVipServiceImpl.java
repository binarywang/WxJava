package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpSecurityVipService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipJob;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipJobResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipList;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.SecurityVip.*;

@RequiredArgsConstructor
public class WxCpSecurityVipServiceImpl implements WxCpSecurityVipService {
  private final WxCpService cpService;

  private <T extends WxCpBaseResp> T post(String path, JsonObject request, Class<T> type) throws WxErrorException {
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

  @Override
  public WxCpSecurityVipJob submitBatchAddJob(List<String> userIds) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return post(SUBMIT_BATCH_ADD_JOB, request, WxCpSecurityVipJob.class);
  }

  @Override
  public WxCpSecurityVipJobResult getBatchAddJobResult(String jobId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("jobid", jobId);
    return post(BATCH_ADD_JOB_RESULT, request, WxCpSecurityVipJobResult.class);
  }

  @Override
  public WxCpSecurityVipJob submitBatchDeleteJob(List<String> userIds) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.add("userid_list", WxCpGsonBuilder.create().toJsonTree(userIds));
    return post(SUBMIT_BATCH_DEL_JOB, request, WxCpSecurityVipJob.class);
  }

  @Override
  public WxCpSecurityVipJobResult getBatchDeleteJobResult(String jobId) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("jobid", jobId);
    return post(BATCH_DEL_JOB_RESULT, request, WxCpSecurityVipJobResult.class);
  }

  @Override
  public WxCpSecurityVipList listUsers(String cursor, Integer limit) throws WxErrorException {
    JsonObject request = new JsonObject();
    if (cursor != null) {
      request.addProperty("cursor", cursor);
    }
    if (limit != null) {
      request.addProperty("limit", limit);
    }
    return post(LIST_VIP_USERS, request, WxCpSecurityVipList.class);
  }
}
