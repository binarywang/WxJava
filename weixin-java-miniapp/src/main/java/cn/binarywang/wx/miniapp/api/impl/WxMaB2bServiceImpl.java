package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaB2bService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.b2b.*;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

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
}
