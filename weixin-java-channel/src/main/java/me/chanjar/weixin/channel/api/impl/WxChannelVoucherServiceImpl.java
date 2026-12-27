package me.chanjar.weixin.channel.api.impl;

import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.channel.api.WxChannelService;
import me.chanjar.weixin.channel.api.WxChannelVoucherService;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;
import me.chanjar.weixin.channel.bean.voucher.*;
import me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.VoucherApi;
import me.chanjar.weixin.channel.util.JsonUtils;
import me.chanjar.weixin.channel.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;

/** 视频号本地生活团购优惠。 */
@RequiredArgsConstructor
public class WxChannelVoucherServiceImpl implements WxChannelVoucherService {
  private final WxChannelService service;

  @Override
  public LocalProductCreateResponse addLocalProduct(LocalProductWriteParam<Long> param) throws WxErrorException {
    return post(VoucherApi.ADD_LOCAL_PRODUCT, param, LocalProductCreateResponse.class);
  }

  @Override
  public LocalProductListResponse getLocalProductList(LocalProductListParam param) throws WxErrorException {
    return post(VoucherApi.GET_LOCAL_PRODUCT_LIST, param, LocalProductListResponse.class);
  }

  @Override
  public LocalProductDetailResponse getLocalProduct(LocalProductDetailParam param) throws WxErrorException {
    return post(VoucherApi.GET_LOCAL_PRODUCT, param, LocalProductDetailResponse.class);
  }

  @Override
  public WxChannelBaseResponse updateLocalProductAuditFree(LocalProductAuditFreeParam param) throws WxErrorException {
    return post(VoucherApi.UPDATE_LOCAL_PRODUCT_AUDIT_FREE, param, WxChannelBaseResponse.class);
  }

  @Override
  public WxChannelBaseResponse updateLocalProduct(LocalProductUpdateParam param) throws WxErrorException {
    return post(VoucherApi.UPDATE_LOCAL_PRODUCT, param, WxChannelBaseResponse.class);
  }

  @Override
  public VoucherUploadResponse uploadVoucherCode(VoucherUploadParam param) throws WxErrorException {
    return post(VoucherApi.UPLOAD_VOUCHER_CODE, param, VoucherUploadResponse.class);
  }

  @Override
  public VoucherDetailResponse getVoucher(VoucherCode param) throws WxErrorException {
    return post(VoucherApi.GET_VOUCHER, param, VoucherDetailResponse.class);
  }

  @Override
  public VoucherListResponse getVoucherList(VoucherListParam param) throws WxErrorException {
    return post(VoucherApi.GET_VOUCHER_LIST, param, VoucherListResponse.class);
  }

  @Override
  public VoucherOperationResponse consumeVoucher(VoucherConsumeParam param) throws WxErrorException {
    return post(VoucherApi.CONSUME_VOUCHER, param, VoucherOperationResponse.class);
  }

  @Override
  public VoucherOperationResponse revokeVoucher(VoucherRevokeParam param) throws WxErrorException {
    return post(VoucherApi.REVOKE_VOUCHER, param, VoucherOperationResponse.class);
  }

  @Override
  public VoucherBillListResponse getVoucherBillList(VoucherBillListParam param) throws WxErrorException {
    return post(VoucherApi.GET_VOUCHER_BILL_LIST, param, VoucherBillListResponse.class);
  }

  private <T extends WxChannelBaseResponse> T post(String url, Object param, Class<T> type) throws WxErrorException {
    String response;
    try {
      response = service.executeWithoutLog(SimplePostRequestExecutor.create(service.getRequestHttp()), url,
        JsonUtils.encode(param));
    } catch (WxErrorException e) {
      // 这两种业务结果包含逐券失败原因，保留原始错误码和明细，其他异常交给调用方。
      int code = e.getError().getErrorCode();
      String json = e.getError().getJson();
      if (code == 10001 && type == VoucherUploadResponse.class && json != null) {
        VoucherUploadResponse upload = ResponseUtils.decode(json, VoucherUploadResponse.class);
        if (upload.getFailCodes() != null && !upload.getFailCodes().isEmpty()) {
          return type.cast(upload);
        }
      }
      if (code == 10027061 && type == VoucherOperationResponse.class && json != null) {
        VoucherOperationResponse operation = ResponseUtils.decode(json, VoucherOperationResponse.class);
        if (operation.getFailVoucherList() != null && !operation.getFailVoucherList().isEmpty()) {
          return type.cast(operation);
        }
      }
      throw e;
    }
    return ResponseUtils.decode(response, type);
  }
}
