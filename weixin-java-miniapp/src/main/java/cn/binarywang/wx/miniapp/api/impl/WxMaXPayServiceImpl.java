package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaXPayService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.xpay.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.XPay.*;


@RequiredArgsConstructor
@Slf4j
public class WxMaXPayServiceImpl implements WxMaXPayService {

  private final WxMaService service;

  @Override
  public WxMaXPayQueryUserBalanceResponse queryUserBalance(WxMaXPayQueryUserBalanceRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询代币余额请求参数不能为空");
    return postXPay(QUERY_USER_BALANCE_URL, request.toJson(), sigParams, true, WxMaXPayQueryUserBalanceResponse.class);
  }

  @Override
  public WxMaXPayCurrencyPayResponse currencyPay(WxMaXPayCurrencyPayRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "扣减代币请求参数不能为空");
    return postXPay(CURRENCY_PAY_URL, request.toJson(), sigParams, true, WxMaXPayCurrencyPayResponse.class);
  }

  @Override
  public WxMaXPayQueryOrderResponse queryOrder(WxMaXPayQueryOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询订单请求参数不能为空");
    return postXPay(QUERY_ORDER_URL, request.toJson(), sigParams, false, WxMaXPayQueryOrderResponse.class);
  }

  @Override
  public WxMaXPayQueryOrderIdByIosOrderResponse queryOrderIdByIosOrder(WxMaXPayQueryOrderIdByIosOrderRequest request,
                                                                      WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询 iOS 订单请求参数不能为空");
    return postXPay(QUERY_ORDER_ID_BY_IOS_ORDER_URL, request.toJson(), sigParams, false,
      WxMaXPayQueryOrderIdByIosOrderResponse.class);
  }

  @Override
  public WxMaXPayQueryPunishmentReasonsResponse queryPunishmentReasons(WxMaXPaySigParams sigParams) throws WxErrorException {
    if (sigParams == null) {
      throw new WxErrorException("虚拟支付签名参数 sigParams 不能为空");
    }
    return postXPay(QUERY_PUNISHMENT_REASONS_URL, "{}", sigParams, false,
      WxMaXPayQueryPunishmentReasonsResponse.class);
  }

  @Override
  public WxMaXPayCancelCurrencyPayResponse cancelCurrencyPay(WxMaXPayCancelCurrencyPayRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "代币支付退款请求参数不能为空");
    return postXPay(CANCEL_CURRENCY_PAY_URL, request.toJson(), sigParams, true, WxMaXPayCancelCurrencyPayResponse.class);
  }

  @Override
  public boolean notifyProvideGoods(WxMaXPayNotifyProvideGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "通知发货请求参数不能为空");
    postXPay(NOTIFY_PROVIDE_GOODS_URL, request.toJson(), sigParams, false, WxMaBaseResponse.class);
    return true;
  }

  @Override
  public WxMaXPayPresentCurrencyResponse presentCurrency(WxMaXPayPresentCurrencyRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "代币赠送请求参数不能为空");
    return postXPay(PRESENT_CURRENCY_URL, request.toJson(), sigParams, false, WxMaXPayPresentCurrencyResponse.class);
  }

  @Override
  public WxMaXPayPresentGoodsResponse presentGoods(WxMaXPayPresentGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "道具直购请求参数不能为空");
    return postXPay(PRESENT_GOODS_URL, request.toJson(), sigParams, false, WxMaXPayPresentGoodsResponse.class);
  }

  @Override
  public WxMaXPayDownloadBillResponse downloadBill(WxMaXPayDownloadBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "下载账单请求参数不能为空");
    return postXPay(DOWNLOAD_BILL_URL, request.toJson(), sigParams, false, WxMaXPayDownloadBillResponse.class);
  }

  @Override
  public WxMaXPayRefundOrderResponse refundOrder(WxMaXPayRefundOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "订单退款请求参数不能为空");
    return postXPay(REFUND_ORDER_URL, request.toJson(), sigParams, false, WxMaXPayRefundOrderResponse.class);
  }

  @Override
  public WxMaXPayCreateWithdrawOrderResponse createWithdrawOrder(WxMaXPayCreateWithdrawOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "创建提现单请求参数不能为空");
    return postXPay(CREATE_WITHDRAW_ORDER_URL, request.toJson(), sigParams, false, WxMaXPayCreateWithdrawOrderResponse.class);
  }

  @Override
  public WxMaXPayQueryWithdrawOrderResponse queryWithdrawOrder(WxMaXPayQueryWithdrawOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询提现单请求参数不能为空");
    return postXPay(QUERY_WITHDRAW_ORDER_URL, request.toJson(), sigParams, false, WxMaXPayQueryWithdrawOrderResponse.class);
  }

  @Override
  public boolean startUploadGoods(WxMaXPayStartUploadGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "批量上传道具请求参数不能为空");
    postXPay(START_UPLOAD_GOODS_URL, request.toJson(), sigParams, false, WxMaBaseResponse.class);
    return true;
  }

  @Override
  public WxMaXPayQueryUploadGoodsResponse queryUploadGoods(WxMaXPayQueryUploadGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询批量上传道具请求参数不能为空");
    return postXPay(QUERY_UPLOAD_GOODS_URL, request.toJson(), sigParams, false, WxMaXPayQueryUploadGoodsResponse.class);
  }

  @Override
  public boolean startPublishGoods(WxMaXPayStartPublishGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "批量发布道具请求参数不能为空");
    postXPay(START_PUBLISH_GOODS_URL, request.toJson(), sigParams, false, WxMaBaseResponse.class);
    return true;
  }

  @Override
  public WxMaXPayQueryPublishGoodsResponse queryPublishGoods(WxMaXPayQueryPublishGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询批量发布道具请求参数不能为空");
    return postXPay(QUERY_PUBLISH_GOODS_URL, request.toJson(), sigParams, false, WxMaXPayQueryPublishGoodsResponse.class);
  }

  @Override
  public WxMaXPayQueryBizBalanceResponse queryBizBalance(WxMaXPayQueryBizBalanceRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询可提现余额请求参数不能为空");
    return postXPay(QUERY_BIZ_BALANCE_URL, request.toJson(), sigParams, false, WxMaXPayQueryBizBalanceResponse.class);
  }

  @Override
  public WxMaXPayQueryTransferAccountResponse queryTransferAccount(WxMaXPayQueryTransferAccountRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询广告金充值账户请求参数不能为空");
    return postXPay(QUERY_TRANSFER_ACCOUNT_URL, request.toJson(), sigParams, false, WxMaXPayQueryTransferAccountResponse.class);
  }

  @Override
  public WxMaXPayQueryAdverFundsResponse queryAdverFunds(WxMaXPayQueryAdverFundsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询广告金发放记录请求参数不能为空");
    return postXPay(QUERY_ADVER_FUNDS_URL, request.toJson(), sigParams, false, WxMaXPayQueryAdverFundsResponse.class);
  }

  @Override
  public WxMaXPayCreateFundsBillResponse createFundsBill(WxMaXPayCreateFundsBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "充值广告金请求参数不能为空");
    return postXPay(CREATE_FUNDS_BILL_URL, request.toJson(), sigParams, false, WxMaXPayCreateFundsBillResponse.class);
  }

  @Override
  public WxMaBaseResponse bindTransferAccount(WxMaXPayBindTransferAccountRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "绑定广告金充值账户请求参数不能为空");
    return postXPay(BIND_TRANSFER_ACCOUNT_URL, request.toJson(), sigParams, false, WxMaBaseResponse.class);
  }

  @Override
  public WxMaXPayQueryFundsBillResponse queryFundsBill(WxMaXPayQueryFundsBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询广告金充值记录请求参数不能为空");
    return postXPay(QUERY_FUNDS_BILL_URL, request.toJson(), sigParams, false, WxMaXPayQueryFundsBillResponse.class);
  }

  @Override
  public WxMaXPayQueryRecoverBillResponse queryRecoverBill(WxMaXPayQueryRecoverBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询广告金回收记录请求参数不能为空");
    return postXPay(QUERY_RECOVER_BILL_URL, request.toJson(), sigParams, false, WxMaXPayQueryRecoverBillResponse.class);
  }

  @Override
  public WxMaXPayGetComplaintListResponse getComplaintList(WxMaXPayGetComplaintListRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "获取投诉列表请求参数不能为空");
    return postXPay(GET_COMPLAINT_LIST_URL, request.toJson(), sigParams, false, WxMaXPayGetComplaintListResponse.class);
  }

  @Override
  public WxMaXPayGetComplaintDetailResponse getComplaintDetail(WxMaXPayGetComplaintDetailRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "获取投诉详情请求参数不能为空");
    return postXPay(GET_COMPLAINT_DETAIL_URL, request.toJson(), sigParams, false, WxMaXPayGetComplaintDetailResponse.class);
  }

  @Override
  public WxMaXPayGetNegotiationHistoryResponse getNegotiationHistory(WxMaXPayGetNegotiationHistoryRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "获取协商历史请求参数不能为空");
    return postXPay(GET_NEGOTIATION_HISTORY_URL, request.toJson(), sigParams, false, WxMaXPayGetNegotiationHistoryResponse.class);
  }

  @Override
  public WxMaBaseResponse responseComplaint(WxMaXPayResponseComplaintRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "回复用户投诉请求参数不能为空");
    return postXPay(RESPONSE_COMPLAINT_URL, request.toJson(), sigParams, false, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse completeComplaint(WxMaXPayCompleteComplaintRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "完成投诉处理请求参数不能为空");
    return postXPay(COMPLETE_COMPLAINT_URL, request.toJson(), sigParams, false, WxMaBaseResponse.class);
  }

  @Override
  public WxMaXPayUploadVpFileResponse uploadVpFile(WxMaXPayUploadVpFileRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "上传媒体文件请求参数不能为空");
    return postXPay(UPLOAD_VP_FILE_URL, request.toJson(), sigParams, false, WxMaXPayUploadVpFileResponse.class);
  }

  @Override
  public WxMaXPayGetUploadFileSignResponse getUploadFileSign(WxMaXPayGetUploadFileSignRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "获取上传投诉图片签名请求参数不能为空");
    return postXPay(GET_UPLOAD_FILE_SIGN_URL, request.toJson(), sigParams, false, WxMaXPayGetUploadFileSignResponse.class);
  }

  @Override
  public WxMaXPayDownloadAdverfundsOrderResponse downloadAdverfundsOrder(WxMaXPayDownloadAdverfundsOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "下载广告金商户订单请求参数不能为空");
    return postXPay(DOWNLOAD_ADVERFUNDS_ORDER_URL, request.toJson(), sigParams, false, WxMaXPayDownloadAdverfundsOrderResponse.class);
  }

  @Override
  public WxMaXPayQuerySubscribeContractResponse querySubscribeContract(
    WxMaXPayQuerySubscribeContractRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询订阅签约关系请求参数不能为空");
    return postXPay(QUERY_SUBSCRIBE_CONTRACT_URL, request.toJson(), sigParams, false,
      WxMaXPayQuerySubscribeContractResponse.class);
  }

  @Override
  public WxMaBaseResponse sendSubscribePrePayment(
    WxMaXPaySendSubscribePrePaymentRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "发送订阅预通知请求参数不能为空");
    return postXPay(SEND_SUBSCRIBE_PRE_PAYMENT_URL, request.toJson(), sigParams, false,
      WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse submitSubscribePayOrder(
    WxMaXPaySubmitSubscribePayOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "发起订阅扣款请求参数不能为空");
    return postXPay(SUBMIT_SUBSCRIBE_PAY_ORDER_URL, request.toJson(), sigParams, false,
      WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse cancelSubscribeContract(
    WxMaXPayCancelSubscribeContractRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "解除订阅签约请求参数不能为空");
    return postXPay(CANCEL_SUBSCRIBE_CONTRACT_URL, request.toJson(), sigParams, false,
      WxMaBaseResponse.class);
  }

  @Override
  public WxMaXPayStartDownloadOrderResponse startDownloadOrder(
    WxMaXPayStartDownloadOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "发起订单下载任务请求参数不能为空");
    return postXPay(START_DOWNLOAD_ORDER_URL, request.toJson(), sigParams, false,
      WxMaXPayStartDownloadOrderResponse.class);
  }

  @Override
  public WxMaXPayQueryDownloadOrderResponse queryDownloadOrder(
    WxMaXPayQueryDownloadOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "查询订单下载任务请求参数不能为空");
    return postXPay(QUERY_DOWNLOAD_ORDER_URL, request.toJson(), sigParams, false,
      WxMaXPayQueryDownloadOrderResponse.class);
  }

  @Override
  public WxMaXPayDownloadIosSettlementBillResponse downloadIosSettlementBill(
    WxMaXPayDownloadIosSettlementBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "下载 iOS 月结账单请求参数不能为空");
    return postXPay(DOWNLOAD_IOS_SETTLEMENT_BILL_URL, request.toJson(), sigParams, false,
      WxMaXPayDownloadIosSettlementBillResponse.class);
  }

  @Override
  public WxMaXPayStartDownloadBillOrderResponse startDownloadBillOrder(
    WxMaXPayStartDownloadBillOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    requireRequestAndSig(request, sigParams, "发起资金账单下载任务请求参数不能为空");
    return postXPay(START_DOWNLOAD_BILL_ORDER_URL, request.toJson(), sigParams, false,
      WxMaXPayStartDownloadBillOrderResponse.class);
  }

  private static void requireRequestAndSig(Object request, WxMaXPaySigParams sigParams, String message)
    throws WxErrorException {
    if (request == null || sigParams == null) {
      throw new WxErrorException(message);
    }
  }

  private <T extends WxMaBaseResponse> T postXPay(String url, String body, WxMaXPaySigParams sigParams,
                                                  boolean withUserSig, Class<T> responseType) throws WxErrorException {
    try {
      String uri = withUserSig ? sigParams.signUriWithBoth(url, body) : sigParams.signUriWithPay(url, body);
      String response = this.service.post(uri, body);
      T result = WxMaGsonBuilder.create().fromJson(response, responseType);
      if (result == null) {
        throw new WxErrorException("虚拟支付响应报文为空");
      }
      if (result.getErrcode() != null && result.getErrcode() != 0) {
        throw new WxErrorException(WxError.fromJson(response, WxType.MiniApp));
      }
      return result;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
