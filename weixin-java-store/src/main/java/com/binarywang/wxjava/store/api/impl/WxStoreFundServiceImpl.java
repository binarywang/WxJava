package com.binarywang.wxjava.store.api.impl;


import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.CHECK_QRCODE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_BALANCE_FLOW_DETAIL_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_BALANCE_FLOW_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_BALANCE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_BANK_ACCOUNT_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_BANK_BY_NUM_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_BANK_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_CITY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_PROVINCE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_QRCODE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_SUB_BANK_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_WITHDRAW_DETAIL_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.GET_WITHDRAW_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.LIST_ORDER_FLOW_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.SET_BANK_ACCOUNT_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Fund.WITHDRAW_URL;

import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreFundService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.fund.AccountInfo;
import com.binarywang.wxjava.store.bean.fund.AccountInfoParam;
import com.binarywang.wxjava.store.bean.fund.AccountInfoResponse;
import com.binarywang.wxjava.store.bean.fund.BalanceInfoResponse;
import com.binarywang.wxjava.store.bean.fund.FlowListResponse;
import com.binarywang.wxjava.store.bean.fund.FundsFlowResponse;
import com.binarywang.wxjava.store.bean.fund.FundsListParam;
import com.binarywang.wxjava.store.bean.fund.OrderFlowListParam;
import com.binarywang.wxjava.store.bean.fund.OrderFlowListResponse;
import com.binarywang.wxjava.store.bean.fund.WithdrawDetailResponse;
import com.binarywang.wxjava.store.bean.fund.WithdrawListParam;
import com.binarywang.wxjava.store.bean.fund.WithdrawListResponse;
import com.binarywang.wxjava.store.bean.fund.WithdrawSubmitParam;
import com.binarywang.wxjava.store.bean.fund.WithdrawSubmitResponse;
import com.binarywang.wxjava.store.bean.fund.bank.BankCityResponse;
import com.binarywang.wxjava.store.bean.fund.bank.BankInfoResponse;
import com.binarywang.wxjava.store.bean.fund.bank.BankListResponse;
import com.binarywang.wxjava.store.bean.fund.bank.BankProvinceResponse;
import com.binarywang.wxjava.store.bean.fund.bank.BankSearchParam;
import com.binarywang.wxjava.store.bean.fund.bank.BranchInfoResponse;
import com.binarywang.wxjava.store.bean.fund.bank.BranchSearchParam;
import com.binarywang.wxjava.store.bean.fund.qrcode.QrCheckResponse;
import com.binarywang.wxjava.store.bean.fund.qrcode.QrCodeResponse;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信小店 资金服务实现
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreFundServiceImpl implements WxStoreFundService {


  /** 微信商店服务 */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreFundServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public BalanceInfoResponse getBalance() throws WxErrorException {
    return shopService.postSensitive(GET_BALANCE_URL, "{}", BalanceInfoResponse.class);
  }

  @Override
  public AccountInfoResponse getBankAccount() throws WxErrorException {
    return shopService.postSensitive(GET_BANK_ACCOUNT_URL, "{}", AccountInfoResponse.class);
  }

  @Override
  public FundsFlowResponse getFundsFlowDetail(String flowId) throws WxErrorException {
    if (StringUtils.isBlank(flowId)) {
      throw new IllegalArgumentException("flowId不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("flow_id", flowId).toString();
    return shopService.postSensitive(GET_BALANCE_FLOW_DETAIL_URL, reqJson, FundsFlowResponse.class);
  }

  @Override
  public FlowListResponse listFundsFlow(FundsListParam param) throws WxErrorException {
    return shopService.postSensitive(GET_BALANCE_FLOW_LIST_URL, JsonUtils.encode(param), FlowListResponse.class);
  }

  @Override
  public WithdrawDetailResponse getWithdrawDetail(String withdrawId) throws WxErrorException {
    if (StringUtils.isBlank(withdrawId)) {
      throw new IllegalArgumentException("withdrawId不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("withdraw_id", withdrawId).toString();
    return shopService.postSensitive(GET_WITHDRAW_DETAIL_URL, reqJson, WithdrawDetailResponse.class);
  }

  @Override
  public WithdrawListResponse listWithdraw(Integer pageNum, Integer pageSize, Long startTime, Long endTime)
    throws WxErrorException {
    WithdrawListParam param = new WithdrawListParam(pageNum, pageSize, startTime, endTime);
    return shopService.postSensitive(GET_WITHDRAW_LIST_URL, JsonUtils.encode(param), WithdrawListResponse.class);
  }

  @Override
  public WxStoreBaseResponse setBankAccount(AccountInfo accountInfo) throws WxErrorException {
    if (accountInfo == null) {
      throw new IllegalArgumentException("accountInfo不能为空");
    }
    AccountInfoParam param = new AccountInfoParam(accountInfo);
    return shopService.postSensitive(SET_BANK_ACCOUNT_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WithdrawSubmitResponse submitWithdraw(Integer amount, String remark, String bankMemo)
    throws WxErrorException {
    if (amount == null || amount <= 0) {
      throw new IllegalArgumentException("amount必须大于0");
    }
    WithdrawSubmitParam param = new WithdrawSubmitParam(amount, remark, bankMemo);
    return shopService.postSensitive(WITHDRAW_URL, JsonUtils.encode(param), WithdrawSubmitResponse.class);
  }

  @Override
  public BankInfoResponse getBankInfoByCardNo(String accountNumber) throws WxErrorException {
    if (StringUtils.isBlank(accountNumber)) {
      throw new IllegalArgumentException("accountNumber不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("account_number", accountNumber).toString();
    return shopService.postSensitive(GET_BANK_BY_NUM_URL, reqJson, BankInfoResponse.class);
  }

  @Override
  public BankListResponse searchBankList(Integer offset, Integer limit, String keywords, Integer bankType)
    throws WxErrorException {
    BankSearchParam param = new BankSearchParam(offset, limit, keywords, bankType);
    String resJson = shopService.post(GET_BANK_LIST_URL, param);
    return ResponseUtils.decode(resJson, BankListResponse.class);
  }

  @Override
  public BankCityResponse searchCityList(String provinceCode) throws WxErrorException {
    String reqJson = GsonHelper.buildJsonObject("province_code", String.valueOf(provinceCode)).toString();
    String resJson = shopService.post(GET_CITY_URL, reqJson);
    return ResponseUtils.decode(resJson, BankCityResponse.class);
  }

  @Override
  public BankProvinceResponse getProvinceList() throws WxErrorException {
    String resJson = shopService.post(GET_PROVINCE_URL, "{}");
    return ResponseUtils.decode(resJson, BankProvinceResponse.class);
  }

  @Override
  public BranchInfoResponse searchBranchList(String bankCode, String cityCode, Integer offset, Integer limit)
    throws WxErrorException {
    BranchSearchParam param = new BranchSearchParam(bankCode, cityCode, offset, limit);
    String resJson = shopService.post(GET_SUB_BANK_URL, param);
    return ResponseUtils.decode(resJson, BranchInfoResponse.class);
  }

  @Override
  public QrCodeResponse getQrCode(String qrcodeTicket) throws WxErrorException {
    if (StringUtils.isBlank(qrcodeTicket)) {
      throw new IllegalArgumentException("qrcodeTicket不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("qrcode_ticket", qrcodeTicket).toString();
    return shopService.postSensitive(GET_QRCODE_URL, reqJson, QrCodeResponse.class);
  }

  @Override
  public QrCheckResponse checkQrStatus(String qrcodeTicket) throws WxErrorException {
    if (StringUtils.isBlank(qrcodeTicket)) {
      throw new IllegalArgumentException("qrcodeTicket不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("qrcode_ticket", qrcodeTicket).toString();
    return shopService.postSensitive(CHECK_QRCODE_URL, reqJson, QrCheckResponse.class);
  }

  @Override
  public OrderFlowListResponse listOrderFlow(OrderFlowListParam param) throws WxErrorException {
    if (param == null || param.getOrderSettleState() == null) {
      throw new IllegalArgumentException("param与orderSettleState不能为空");
    }
    OrderFlowListParam.PaginationInfo page = param.getPaginationInfo();
    if (page != null) {
      if (page.getLimit() == null || page.getLimit() < 1 || page.getLimit() > 100) {
        throw new IllegalArgumentException("paginationInfo.limit必须在1到100之间");
      }
      if (page.getOffset() != null && page.getOffset() < 0) {
        throw new IllegalArgumentException("paginationInfo.offset不能为负数");
      }
    }
    OrderFlowListParam.TimeRange timeRange = param.getOrderCreateTimeRange();
    if (timeRange != null) {
      if (timeRange.getBegin() != null && timeRange.getBegin() < 0L) {
        throw new IllegalArgumentException("orderCreateTimeRange.begin不能为负数");
      }
      if (timeRange.getEnd() != null && timeRange.getEnd() < 0L) {
        throw new IllegalArgumentException("orderCreateTimeRange.end不能为负数");
      }
      if (timeRange.getBegin() != null && timeRange.getEnd() != null && timeRange.getEnd() < timeRange.getBegin()) {
        throw new IllegalArgumentException("orderCreateTimeRange.end不能小于begin");
      }
    }
    try {
      String reqJson = JsonUtils.encode(param);
      String resJson = (String) shopService.executeWithoutLog(
        SimplePostRequestExecutor.create(shopService), LIST_ORDER_FLOW_URL, reqJson);
      OrderFlowListResponse decoded = JsonUtils.decodeWithoutLog(resJson, OrderFlowListResponse.class);
      return decoded == null ? ResponseUtils.internalError(OrderFlowListResponse.class) : decoded;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
