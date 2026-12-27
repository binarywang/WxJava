package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaB2bService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.SignUtils;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import java.net.URI;
import java.util.Locale;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.B2b.*;

@RequiredArgsConstructor
public class WxMaB2bServiceImpl implements WxMaB2bService {
  private final WxMaService service;

  private <T> T post(String url, Object request, Class<T> resultType) throws WxErrorException {
    String body = request == null ? "{}" : WxMaGsonBuilder.create().toJson(request);
    return execute(url, body, resultType);
  }

  private <T> T execute(String url, String body, Class<T> resultType) throws WxErrorException {
    try {
      String response = service.post(url, body);
      return WxMaGsonBuilder.create().fromJson(response, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaB2bRegisterMerchantResponse registerMerchant(WxMaB2bRegisterMerchantRequest request) throws WxErrorException {
    return post(REGISTER_MERCHANT_URL, request, WxMaB2bRegisterMerchantResponse.class);
  }

  @Override
  public WxMaB2bUploadMerchantFileResponse uploadMerchantFile(WxMaB2bUploadMerchantFileRequest request) throws WxErrorException {
    return post(UPLOAD_MERCHANT_FILE_URL, request, WxMaB2bUploadMerchantFileResponse.class);
  }

  @Override
  public WxMaB2bGetRegistrationOrderResponse getRegistrationOrder(WxMaB2bGetRegistrationOrderRequest request) throws WxErrorException {
    return post(GET_REGISTRATION_ORDER_URL, request, WxMaB2bGetRegistrationOrderResponse.class);
  }

  @Override
  public WxMaBaseResponse registerBankTransfer(WxMaB2bRegisterBankTransferRequest request) throws WxErrorException {
    return post(REGISTER_BANK_TRANSFER_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bCreateBankTransferLinkResponse createBankTransferLink(WxMaB2bCreateBankTransferLinkRequest request) throws WxErrorException {
    return post(CREATE_BANK_TRANSFER_LINK_URL, request, WxMaB2bCreateBankTransferLinkResponse.class);
  }

  @Override
  public WxMaB2bGetMerchantInfoResponse getMerchantInfo() throws WxErrorException {
    return post(GET_MERCHANT_INFO_URL, null, WxMaB2bGetMerchantInfoResponse.class);
  }

  @Override
  public WxMaBaseResponse setProfitRate(WxMaB2bSetProfitRateRequest request) throws WxErrorException {
    return post(SET_PROFIT_RATE_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bUpdateBankTransferFeeResponse updateBankTransferFee(WxMaB2bUpdateBankTransferFeeRequest request) throws WxErrorException {
    return post(UPDATE_BANK_TRANSFER_FEE_URL, request, WxMaB2bUpdateBankTransferFeeResponse.class);
  }

  @Override
  public WxMaB2bUpdateBankTransferFeeResponse getBankTransferFee(WxMaB2bGetBankTransferFeeRequest request) throws WxErrorException {
    return post(GET_BANK_TRANSFER_FEE_URL, request, WxMaB2bUpdateBankTransferFeeResponse.class);
  }

  private <T> T postSigned(String url, Object request, String appKey, Class<T> resultType) throws WxErrorException {
    if (appKey == null || appKey.isEmpty()) {
      throw new IllegalArgumentException("appKey is required");
    }
    // 支付签名使用原始路径和实际发送的 JSON，避免二次序列化改变签名内容。
    String body = WxMaGsonBuilder.create().toJson(request);
    String message = URI.create(url).getRawPath() + "&" + body;
    String signature = SignUtils.createHmacSha256Sign(message, appKey).toLowerCase(Locale.ROOT);
    return execute(url + "?pay_sig=" + signature, body, resultType);
  }

  @Override
  public WxMaB2bGetAppKeyResponse getAppKey(WxMaB2bGetAppKeyRequest request) throws WxErrorException {
    return post(GET_APP_KEY_URL, request, WxMaB2bGetAppKeyResponse.class);
  }

  @Override
  public WxMaB2bGetOrderResponse getOrder(WxMaB2bGetOrderRequest request, String appKey) throws WxErrorException {
    return postSigned(GET_ORDER_URL, request, appKey, WxMaB2bGetOrderResponse.class);
  }

  @Override
  public WxMaBaseResponse closeOrder(WxMaB2bGetOrderRequest request, String appKey) throws WxErrorException {
    return postSigned(CLOSE_ORDER_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bRefundResponse refund(WxMaB2bRefundRequest request, String appKey) throws WxErrorException {
    return postSigned(REFUND_URL, request, appKey, WxMaB2bRefundResponse.class);
  }

  @Override
  public WxMaB2bGetRefundResponse getRefund(WxMaB2bGetRefundRequest request, String appKey) throws WxErrorException {
    return postSigned(GET_REFUND_URL, request, appKey, WxMaB2bGetRefundResponse.class);
  }

  @Override
  public WxMaB2bDownloadBillResponse downloadBill(WxMaB2bDownloadBillRequest request, String appKey) throws WxErrorException {
    return postSigned(DOWNLOAD_BILL_URL, request, appKey, WxMaB2bDownloadBillResponse.class);
  }

  @Override
  public WxMaB2bGetBalanceResponse getBalance(WxMaB2bGetBalanceRequest request, String appKey) throws WxErrorException {
    return postSigned(GET_BALANCE_URL, request, appKey, WxMaB2bGetBalanceResponse.class);
  }

  @Override
  public WxMaBaseResponse withdraw(WxMaB2bWithdrawRequest request, String appKey) throws WxErrorException {
    return postSigned(WITHDRAW_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bQueryWithdrawResponse queryWithdraw(WxMaB2bQueryWithdrawRequest request, String appKey) throws WxErrorException {
    return postSigned(QUERY_WITHDRAW_URL, request, appKey, WxMaB2bQueryWithdrawResponse.class);
  }

  @Override
  public WxMaBaseResponse setAutoWithdraw(WxMaB2bSetAutoWithdrawRequest request, String appKey) throws WxErrorException {
    return postSigned(SET_AUTO_WITHDRAW_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse addProfitSharingAccount(WxMaB2bAddProfitSharingAccountRequest request, String appKey) throws WxErrorException {
    return postSigned(ADD_PROFIT_SHARING_ACCOUNT_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse deleteProfitSharingAccount(WxMaB2bDeleteProfitSharingAccountRequest request, String appKey) throws WxErrorException {
    return postSigned(DELETE_PROFIT_SHARING_ACCOUNT_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bQueryProfitSharingAccountsResponse queryProfitSharingAccounts(WxMaB2bQueryProfitSharingAccountsRequest request, String appKey) throws WxErrorException {
    return postSigned(QUERY_PROFIT_SHARING_ACCOUNTS_URL, request, appKey, WxMaB2bQueryProfitSharingAccountsResponse.class);
  }

  @Override
  public WxMaBaseResponse createProfitSharingOrder(WxMaB2bCreateProfitSharingOrderRequest request, String appKey) throws WxErrorException {
    return postSigned(CREATE_PROFIT_SHARING_ORDER_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bQueryProfitSharingOrderResponse queryProfitSharingOrder(WxMaB2bQueryProfitSharingOrderRequest request, String appKey) throws WxErrorException {
    return postSigned(QUERY_PROFIT_SHARING_ORDER_URL, request, appKey, WxMaB2bQueryProfitSharingOrderResponse.class);
  }

  @Override
  public WxMaB2bQueryProfitSharingRemainingResponse queryProfitSharingRemaining(WxMaB2bQueryProfitSharingRemainingRequest request, String appKey) throws WxErrorException {
    return postSigned(QUERY_PROFIT_SHARING_REMAINING_URL, request, appKey, WxMaB2bQueryProfitSharingRemainingResponse.class);
  }

  @Override
  public WxMaBaseResponse finishProfitSharingOrder(WxMaB2bFinishProfitSharingOrderRequest request, String appKey) throws WxErrorException {
    return postSigned(FINISH_PROFIT_SHARING_ORDER_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse refundProfitSharing(WxMaB2bRefundProfitSharingRequest request, String appKey) throws WxErrorException {
    return postSigned(REFUND_PROFIT_SHARING_URL, request, appKey, WxMaBaseResponse.class);
  }

  @Override
  public WxMaB2bQueryProfitSharingRefundResponse queryProfitSharingRefund(WxMaB2bQueryProfitSharingRefundRequest request, String appKey) throws WxErrorException {
    return postSigned(QUERY_PROFIT_SHARING_REFUND_URL, request, appKey, WxMaB2bQueryProfitSharingRefundResponse.class);
  }
}
