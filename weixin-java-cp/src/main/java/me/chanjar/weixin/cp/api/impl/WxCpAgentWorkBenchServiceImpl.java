package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpAgentWorkBenchService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpAgentWorkBench;
import me.chanjar.weixin.cp.bean.workbench.WxCpWorkBenchDataResult;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.WorkBench.*;

/**
 * 工作台自定义展示实现
 *
 * @author songshiyu
 * created at 11:24 2020/9/28
 */
@RequiredArgsConstructor
public class WxCpAgentWorkBenchServiceImpl implements WxCpAgentWorkBenchService {
  private final WxCpService mainService;

  @Override
  public void setWorkBenchTemplate(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException {
    if (wxCpAgentWorkBench == null) {
      throw new IllegalArgumentException("wxCpAgentWorkBench不能为空");
    }
    final String url = this.mainService.getWxCpConfigStorage().getApiUrl(WORKBENCH_TEMPLATE_SET);
    postAndSanitize(url, wxCpAgentWorkBench.toTemplateString());
  }

  @Override
  public String getWorkBenchTemplate(Long agentId) throws WxErrorException {
    if (agentId == null) {
      throw new IllegalArgumentException("agentId不能为空");
    }
    final String url = this.mainService.getWxCpConfigStorage().getApiUrl(WORKBENCH_TEMPLATE_GET);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("agentid", agentId);
    return postAndSanitize(url, jsonObject.toString());
  }

  @Override
  public void setWorkBenchData(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException {
    if (wxCpAgentWorkBench == null) {
      throw new IllegalArgumentException("wxCpAgentWorkBench不能为空");
    }
    final String url = this.mainService.getWxCpConfigStorage().getApiUrl(WORKBENCH_DATA_SET);
    postAndSanitize(url, wxCpAgentWorkBench.toUserDataString());
  }

  @Override
  public void batchSetWorkBenchData(WxCpAgentWorkBench wxCpAgentWorkBench) throws WxErrorException {
    if (wxCpAgentWorkBench == null) {
      throw new IllegalArgumentException("wxCpAgentWorkBench不能为空");
    }
    final String url = this.mainService.getWxCpConfigStorage().getApiUrl(WORKBENCH_BATCH_DATA_SET);
    postAndSanitize(url, wxCpAgentWorkBench.toBatchUserDataString());
  }

  @Override
  public WxCpWorkBenchDataResult getWorkBenchData(Long agentId, String userId) throws WxErrorException {
    if (agentId == null || StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("agentId和userId不能为空");
    }
    String url = mainService.getWxCpConfigStorage().getApiUrl(WORKBENCH_DATA_GET);
    JsonObject request = new JsonObject();
    request.addProperty("agentid", agentId);
    request.addProperty("userid", userId);
    String response = postAndSanitize(url, request.toString());
    return WxCpGsonBuilder.create().fromJson(response, WxCpWorkBenchDataResult.class);
  }

  private String postAndSanitize(String url, String body) throws WxErrorException {
    try {
      return this.mainService.post(url, body);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
