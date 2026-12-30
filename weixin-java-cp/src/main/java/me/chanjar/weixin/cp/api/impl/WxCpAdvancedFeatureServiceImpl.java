package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpAdvancedFeatureService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApplyIdListRequest;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApplyIdListResult;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureApprovalInfoResult;
import me.chanjar.weixin.cp.bean.advancedfeature.WxCpAdvancedFeatureSetApprovalDetailRequest;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.AdvancedFeature.*;

/**
 * 企业微信高级功能成员申请管理接口实现.
 *
 * @author Binary Wang
 */
@RequiredArgsConstructor
public class WxCpAdvancedFeatureServiceImpl implements WxCpAdvancedFeatureService {
  private static final int MAX_NODE_APPROVERS = 100;
  private static final int MAX_APPLY_ID_LIST_LIMIT = 200;

  private final WxCpService cpService;

  @Override
  public WxCpBaseResp setApprovalDetail(WxCpAdvancedFeatureSetApprovalDetailRequest request) throws WxErrorException {
    validateSetApprovalDetailRequest(request);
    return post(SET_APPROVAL_DETAIL, request.toJson(), WxCpBaseResp.class);
  }

  @Override
  public WxCpAdvancedFeatureApplyIdListResult getApplyIdList(WxCpAdvancedFeatureApplyIdListRequest request)
      throws WxErrorException {
    if (request == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    if (request.getBusinessType() == null) {
      throw new IllegalArgumentException("business_type 不能为空");
    }
    if (StringUtils.isBlank(request.getUserid())) {
      throw new IllegalArgumentException("userid 不能为空");
    }
    if (request.getLimit() != null && (request.getLimit() < 1 || request.getLimit() > MAX_APPLY_ID_LIST_LIMIT)) {
      throw new IllegalArgumentException("limit 须在 1 到 200 之间");
    }
    return post(GET_APPLY_ID_LIST, request.toJson(), WxCpAdvancedFeatureApplyIdListResult.class);
  }

  @Override
  public WxCpAdvancedFeatureApprovalInfoResult getApprovalInfo(String applyId) throws WxErrorException {
    if (StringUtils.isBlank(applyId)) {
      throw new IllegalArgumentException("apply_id 不能为空");
    }
    JsonObject request = new JsonObject();
    request.addProperty("apply_id", applyId);
    return post(GET_APPROVAL_INFO, request.toString(), WxCpAdvancedFeatureApprovalInfoResult.class);
  }

  private static void validateSetApprovalDetailRequest(WxCpAdvancedFeatureSetApprovalDetailRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("请求参数不能为空");
    }
    if (StringUtils.isBlank(request.getApplyId())) {
      throw new IllegalArgumentException("apply_id 不能为空");
    }
    if (StringUtils.isBlank(request.getApprovalId())) {
      throw new IllegalArgumentException("approval_id 不能为空");
    }
    if (request.getApprovalStatus() == null) {
      throw new IllegalArgumentException("approval_status 不能为空");
    }
    if (StringUtils.isBlank(request.getApprovalUrl())) {
      throw new IllegalArgumentException("approval_url 不能为空");
    }
    String url = request.getApprovalUrl().trim();
    if (!url.startsWith("http://") && !url.startsWith("https://")) {
      throw new IllegalArgumentException("approval_url 必须以 http:// 或 https:// 开头");
    }
    if (request.getProcessList() == null || request.getProcessList().getNodeList() == null
        || request.getProcessList().getNodeList().isEmpty()) {
      throw new IllegalArgumentException("process_list.node_list 不能为空");
    }
    for (WxCpAdvancedFeatureSetApprovalDetailRequest.ApprovalNode node : request.getProcessList().getNodeList()) {
      if (node == null || node.getNodeApvStatus() == null || node.getNodeApvRel() == null) {
        throw new IllegalArgumentException("审批节点的 node_apv_status 与 node_apv_rel 不能为空");
      }
      List<String> current = node.getCurrentApprovers();
      List<String> completed = node.getCompletedApprovers();
      boolean currentEmpty = current == null || current.isEmpty();
      boolean completedEmpty = completed == null || completed.isEmpty();
      if (currentEmpty && completedEmpty) {
        throw new IllegalArgumentException("审批节点的 current_approvers 与 completed_approvers 不能同时为空");
      }
      if ((current != null && current.size() > MAX_NODE_APPROVERS)
          || (completed != null && completed.size() > MAX_NODE_APPROVERS)) {
        throw new IllegalArgumentException("审批节点的审批人列表最多 100 个");
      }
    }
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
