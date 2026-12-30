package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpPstnccService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.pstncc.WxCpPstnccCallResult;
import me.chanjar.weixin.cp.bean.pstncc.WxCpPstnccStatesResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Pstncc.*;

/**
 * 企业微信紧急通知应用接口实现.
 *
 * @author Binary Wang
 */
@RequiredArgsConstructor
public class WxCpPstnccServiceImpl implements WxCpPstnccService {
  private final WxCpService cpService;

  @Override
  public WxCpPstnccCallResult call(List<String> calleeUserIds) throws WxErrorException {
    if (calleeUserIds == null || calleeUserIds.isEmpty()) {
      throw new IllegalArgumentException("calleeUserIds 不能为空");
    }
    for (String userId : calleeUserIds) {
      if (StringUtils.isBlank(userId)) {
        throw new IllegalArgumentException("calleeUserIds 中不能包含空白 userid");
      }
    }
    JsonObject request = new JsonObject();
    request.add("callee_userid", WxCpGsonBuilder.create().toJsonTree(calleeUserIds));
    return post(CALL, request.toString(), WxCpPstnccCallResult.class);
  }

  @Override
  public WxCpPstnccStatesResult getStates(String calleeUserId, String callId) throws WxErrorException {
    if (StringUtils.isBlank(calleeUserId)) {
      throw new IllegalArgumentException("calleeUserId 不能为空");
    }
    if (StringUtils.isBlank(callId)) {
      throw new IllegalArgumentException("callId 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("callee_userid", calleeUserId);
    request.addProperty("callid", callId);
    return post(GET_STATES, request.toString(), WxCpPstnccStatesResult.class);
  }

  private <T extends WxCpBaseResp> T post(String path, String requestJson, Class<T> type) throws WxErrorException {
    try {
      String url = this.cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = this.cpService.post(url, requestJson);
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
}
