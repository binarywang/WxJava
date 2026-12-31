package me.chanjar.weixin.cp.tp.service.impl;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountBalanceResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseActiveAccount;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAppLicenseInfoResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAutoActiveStatusResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseSupportPolicyQueryResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseTransfer;
import me.chanjar.weixin.cp.bean.license.account.*;
import me.chanjar.weixin.cp.bean.license.order.*;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.tp.service.WxCpTpLicenseService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.License.*;

/**
 * The type Wx cp tp license service.
 *
 * @author Totoro  created on  2022/6/27 11:03
 */
@RequiredArgsConstructor
public class WxCpTpLicenseServiceImpl implements WxCpTpLicenseService {

  private final WxCpTpService mainService;

  @Override
  public WxCpTpLicenseCreateOrderResp createNewOrder(WxCpTpLicenseNewOrderRequest licenseNewOrderRequest) throws WxErrorException {
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(CREATE_NEW_ORDER) +
      getProviderAccessToken(), licenseNewOrderRequest.toJson());
    return WxCpTpLicenseCreateOrderResp.fromJson(resultText);
  }


  @Override
  public WxCpTpLicenseRenewOrderJobResp createRenewOrderJob(WxCpTpLicenseRenewOrderJobRequest licenseRenewOrderJobRequest) throws WxErrorException {
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(CREATE_RENEW_ORDER_JOB) +
      getProviderAccessToken(), licenseRenewOrderJobRequest.toJson());
    return WxCpTpLicenseRenewOrderJobResp.fromJson(resultText);
  }


  @Override
  public WxCpTpLicenseCreateOrderResp submitRenewOrder(WxCpTpLicenseRenewOrderRequest licenseRenewOrderRequest) throws WxErrorException {
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(SUBMIT_ORDER_JOB) +
      getProviderAccessToken(), licenseRenewOrderRequest.toJson());
    return WxCpTpLicenseCreateOrderResp.fromJson(resultText);
  }


  @Override
  public WxCpTpLicenseOrderListResp getOrderList(String corpId, Date startTime, Date endTime, String cursor,
                                                 int limit) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    jsonObject.addProperty("cursor", cursor);
    jsonObject.addProperty("limit", limit);
    if (startTime != null) {
      jsonObject.addProperty("start_time", startTime.getTime() / 1000);
    }
    if (endTime != null) {
      jsonObject.addProperty("end_time", endTime.getTime() / 1000);
    }
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(LIST_ORDER) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseOrderListResp.fromJson(resultText);
  }


  @Override
  public WxCpTpLicenseOrderInfoResp getOrderInfo(String orderId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("order_id", orderId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_ORDER) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseOrderInfoResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseOrderAccountListResp getOrderAccountList(String orderId, int limit, String cursor) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("order_id", orderId);
    jsonObject.addProperty("cursor", cursor);
    jsonObject.addProperty("limit", limit);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(LIST_ORDER_ACCOUNT) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseOrderAccountListResp.fromJson(resultText);
  }

  @Override
  public WxCpBaseResp activeCode(String code, String corpId, String userId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("active_code", code);
    jsonObject.addProperty("corpid", corpId);
    jsonObject.addProperty("userid", userId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(ACTIVE_ACCOUNT) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpBaseResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseBatchActiveResultResp batchActiveCode(String corpId,
                                                            List<WxCpTpLicenseActiveAccount> activeAccountList) throws WxErrorException {
    Map<String, Object> map = new HashMap<>(2);
    map.put("corpid", corpId);
    map.put("active_list", activeAccountList);
    GsonBuilder gsonBuilder = new GsonBuilder();
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(BATCH_ACTIVE_ACCOUNT) +
      getProviderAccessToken(), gsonBuilder.create().toJson(map));
    return WxCpTpLicenseBatchActiveResultResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseCodeInfoResp getActiveInfoByCode(String code, String corpId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("active_code", code);
    jsonObject.addProperty("corpid", corpId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_ACTIVE_INFO_BY_CODE) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseCodeInfoResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseBatchCodeInfoResp batchGetActiveInfoByCode(Collection<String> codes, String corpId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    JsonArray list = new JsonArray();
    for (String code : codes) {
      list.add(new JsonPrimitive(code));
    }
    jsonObject.add("active_code_list", list);
    jsonObject.addProperty("corpid", corpId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(BATCH_GET_ACTIVE_INFO_BY_CODE) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseBatchCodeInfoResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseCorpAccountListResp getCorpAccountList(String corpId, int limit, String cursor) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    jsonObject.addProperty("cursor", cursor);
    jsonObject.addProperty("limit", limit);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(LIST_ACTIVED_ACCOUNT) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseCorpAccountListResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseActiveInfoByUserResp getActiveInfoByUser(String corpId, String userId) throws WxErrorException {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    jsonObject.addProperty("userid", userId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_ACTIVE_INFO_BY_USER) +
      getProviderAccessToken(), jsonObject.toString());
    return WxCpTpLicenseActiveInfoByUserResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseBatchTransferResp batchTransferLicense(String corpId, List<WxCpTpLicenseTransfer> transferList) throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    if (transferList == null || transferList.isEmpty()) {
      throw new IllegalArgumentException("transferList 不能为空");
    }
    if (transferList.size() > 1000) {
      throw new IllegalArgumentException("transferList 单次最多继承1000个账号");
    }
    for (WxCpTpLicenseTransfer transfer : transferList) {
      if (transfer == null || StringUtils.isBlank(transfer.getHandoverUserId())
        || StringUtils.isBlank(transfer.getTakeoverUserId())) {
        throw new IllegalArgumentException("transferList 中 handoverUserId 和 takeoverUserId 不能为空");
      }
    }
    return executeSensitive(() -> {
      Map<String, Object> map = new HashMap<>(2);
      map.put("corpid", corpId);
      map.put("transfer_list", transferList);
      GsonBuilder gsonBuilder = new GsonBuilder();
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(BATCH_TRANSFER_LICENSE)
        + getProviderAccessToken(), gsonBuilder.create().toJson(map), true);
      return WxCpTpLicenseBatchTransferResp.fromJson(resultText);
    });
  }


  /**
   * 获取服务商token的拼接参数
   *
   * @return url
   * @throws WxErrorException /
   */
  private String getProviderAccessToken() throws WxErrorException {
    String token = mainService.getWxCpProviderToken();
    return "?provider_access_token=" + (token == null ? null : SensitiveRequestUtils.encodeQueryValue(token));
  }

  @Override
  public WxCpTpLicenseAppLicenseInfoResp getAppLicenseInfo(String corpId, String suiteId, Integer appId) throws WxErrorException {
    if (StringUtils.isBlank(corpId) || StringUtils.isBlank(suiteId)) {
      throw new IllegalArgumentException("corpId 和 suiteId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    jsonObject.addProperty("suite_id", suiteId);
    if (appId != null) {
      jsonObject.addProperty("appid", appId);
    }
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_APP_LICENSE_INFO)
      + getProviderAccessToken(), jsonObject.toString(), true);
    return WxCpTpLicenseAppLicenseInfoResp.fromJson(resultText);
  }

  @Override
  public WxCpBaseResp setAutoActiveStatus(String corpId, Integer autoActiveStatus) throws WxErrorException {
    if (StringUtils.isBlank(corpId) || autoActiveStatus == null) {
      throw new IllegalArgumentException("corpId 和 autoActiveStatus 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    jsonObject.addProperty("auto_active_status", autoActiveStatus);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(SET_AUTO_ACTIVE_STATUS)
      + getProviderAccessToken(), jsonObject.toString(), true);
    return WxCpBaseResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseAutoActiveStatusResp getAutoActiveStatus(String corpId) throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_AUTO_ACTIVE_STATUS)
      + getProviderAccessToken(), jsonObject.toString(), true);
    return WxCpTpLicenseAutoActiveStatusResp.fromJson(resultText);
  }

  @FunctionalInterface
  private interface SensitiveAction<T> {
    T run() throws WxErrorException;
  }

  private <T> T executeSensitive(SensitiveAction<T> action) throws WxErrorException {
    try {
      return action.run();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpTpLicenseBatchShareActiveCodeResp batchShareActiveCode(WxCpTpLicenseBatchShareActiveCodeRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getFromCorpId())
      || StringUtils.isBlank(request.getToCorpId())
      || request.getShareList() == null || request.getShareList().isEmpty()) {
      throw new IllegalArgumentException("fromCorpId、toCorpId 和 shareList 不能为空");
    }
    if (request.getShareList().size() > 1000) {
      throw new IllegalArgumentException("shareList 每次最多分配1000个激活码");
    }
    return executeSensitive(() -> {
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(BATCH_SHARE_ACTIVE_CODE)
        + getProviderAccessToken(), request.toJson(), true);
      return WxCpTpLicenseBatchShareActiveCodeResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpBaseResp cancelOrder(String orderId, String corpId) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("order_id", orderId);
    if (StringUtils.isNotBlank(corpId)) {
      jsonObject.addProperty("corpid", corpId);
    }
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(CANCEL_ORDER)
      + getProviderAccessToken(), jsonObject.toString(), true);
    return WxCpBaseResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseSupportPolicyQueryResp supportPolicyQuery(String corpId) throws WxErrorException {
    if (StringUtils.isBlank(corpId)) {
      throw new IllegalArgumentException("corpId 不能为空");
    }
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("corpid", corpId);
    String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(SUPPORT_POLICY_QUERY)
      + getProviderAccessToken(), jsonObject.toString(), true);
    return WxCpTpLicenseSupportPolicyQueryResp.fromJson(resultText);
  }

  @Override
  public WxCpTpLicenseUnionOrderCreateJobResp createNewOrderJob(WxCpTpLicenseUnionOrderCreateJobRequest request) throws WxErrorException {
    if (request == null || request.getBuyList() == null || request.getBuyList().isEmpty()) {
      throw new IllegalArgumentException("buyList 不能为空");
    }
    if (request.getBuyList().size() > 10) {
      throw new IllegalArgumentException("buyList 每次最多包含10个企业购买信息");
    }
    return executeSensitive(() -> {
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(CREATE_NEW_ORDER_JOB)
        + getProviderAccessToken(), request.toJson(), true);
      return WxCpTpLicenseUnionOrderCreateJobResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpBaseResp submitNewOrderJob(String jobId, String buyerUserId) throws WxErrorException {
    if (StringUtils.isBlank(jobId) || StringUtils.isBlank(buyerUserId)) {
      throw new IllegalArgumentException("jobId 和 buyerUserId 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("jobid", jobId);
      jsonObject.addProperty("buyer_userid", buyerUserId);
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(SUBMIT_NEW_ORDER_JOB)
        + getProviderAccessToken(), jsonObject.toString(), true);
      return WxCpBaseResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpTpLicenseUnionOrderJobResultResp getNewOrderJobResult(String jobId) throws WxErrorException {
    if (StringUtils.isBlank(jobId)) {
      throw new IllegalArgumentException("jobId 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("jobid", jobId);
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(NEW_ORDER_JOB_RESULT)
        + getProviderAccessToken(), jsonObject.toString(), true);
      return WxCpTpLicenseUnionOrderJobResultResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpTpLicenseUnionOrderDetailResp getUnionOrder(String orderId, Integer limit, String cursor) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId 不能为空");
    }
    if (limit != null && (limit <= 0 || limit > 1000)) {
      throw new IllegalArgumentException("limit 必须在 1 到 1000 之间");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("order_id", orderId);
      if (limit != null) {
        jsonObject.addProperty("limit", limit);
      }
      if (StringUtils.isNotBlank(cursor)) {
        jsonObject.addProperty("cursor", cursor);
      }
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(GET_UNION_ORDER)
        + getProviderAccessToken(), jsonObject.toString(), true);
      return WxCpTpLicenseUnionOrderDetailResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpTpLicensePayJobResp submitPayJob(String payerUserId, String orderId) throws WxErrorException {
    if (StringUtils.isBlank(payerUserId) || StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("payerUserId 和 orderId 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("payer_userid", payerUserId);
      jsonObject.addProperty("order_id", orderId);
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(SUBMIT_PAY_JOB)
        + getProviderAccessToken(), jsonObject.toString(), true);
      return WxCpTpLicensePayJobResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpTpLicensePayJobResultResp getPayJobResult(String jobId) throws WxErrorException {
    if (StringUtils.isBlank(jobId)) {
      throw new IllegalArgumentException("jobId 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("jobid", jobId);
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(PAY_JOB_RESULT)
        + getProviderAccessToken(), jsonObject.toString(), true);
      return WxCpTpLicensePayJobResultResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpTpLicenseAccountBalanceResp getAccountBalance() throws WxErrorException {
    return executeSensitive(() -> {
      String resultText = mainService.get(getWxCpTpConfigStorage().getApiUrl(GET_ACCOUNT_BALANCE)
        + getProviderAccessToken(), null, true);
      return WxCpTpLicenseAccountBalanceResp.fromJson(resultText);
    });
  }

  @Override
  public WxCpBaseResp activeAccountByType(Integer type, String corpId, String userId) throws WxErrorException {
    if (type == null || (type != 1 && type != 2)
      || StringUtils.isBlank(corpId) || StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("type(1或2)、corpId 和 userId 不能为空");
    }
    return executeSensitive(() -> {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("type", type);
      jsonObject.addProperty("corpid", corpId);
      jsonObject.addProperty("userid", userId);
      String resultText = mainService.post(getWxCpTpConfigStorage().getApiUrl(ACTIVE_ACCOUNT_BY_TYPE)
        + getProviderAccessToken(), jsonObject.toString(), true);
      return WxCpBaseResp.fromJson(resultText);
    });
  }


  /**
   * 获取tp参数配置
   *
   * @return config
   */
  private WxCpTpConfigStorage getWxCpTpConfigStorage() {
    return mainService.getWxCpTpConfigStorage();
  }


}
