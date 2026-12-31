package me.chanjar.weixin.mp.api.impl;

import lombok.AllArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpReimburseInvoiceService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.invoice.reimburse.*;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.Invoice.*;

/**
 * 电子发票报销方相关接口实现
 * 接口文档: https://developers.weixin.qq.com/doc/offiaccount/WeChat_Invoice/E_Invoice/Reimburser_API_List.html
 * @author <a href="https://github.com/mr-xiaoyu">xiaoyu</a>
 * @since 2021-03-23
 */
@AllArgsConstructor
public class WxMpReimburseInvoiceServiceImpl implements WxMpReimburseInvoiceService {

  private final WxMpService wxMpService;

  @Override
  public InvoiceInfoResponse getInvoiceInfo(InvoiceInfoRequest request) throws WxErrorException {
    if (request == null || StringUtils.isAnyBlank(request.getCardId(), request.getEncryptCode())) {
      throw new IllegalArgumentException("card_id 和 encrypt_code 不能为空");
    }
    try {
      return InvoiceInfoResponse.fromJson(this.wxMpService.post(GET_INVOICE_INFO, request.toJson()));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public List<InvoiceInfoResponse> getInvoiceBatch(InvoiceBatchRequest request) throws WxErrorException {
    if (request == null || request.getItemList() == null || request.getItemList().isEmpty()) {
      throw new IllegalArgumentException("item_list 不能为空");
    }
    try {
      return InvoiceInfoResponse.toList(this.wxMpService.post(GET_INVOICE_BATCH, request.toJson()));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void updateInvoiceStatus(UpdateInvoiceStatusRequest request) throws WxErrorException {
    if (request == null || StringUtils.isAnyBlank(request.getCardId(), request.getEncryptCode(), request.getReimburseStatus())) {
      throw new IllegalArgumentException("card_id、encrypt_code 和 reimburse_status 不能为空");
    }
    try {
      this.wxMpService.post(UPDATE_INVOICE_STATUS, request.toJson());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void updateStatusBatch(UpdateStatusBatchRequest request) throws WxErrorException {
    if (request == null || StringUtils.isAnyBlank(request.getOpenid(), request.getReimburseStatus())
      || request.getInvoiceList() == null || request.getInvoiceList().isEmpty()) {
      throw new IllegalArgumentException("openid、reimburse_status 和 invoice_list 不能为空");
    }
    try {
      this.wxMpService.post(UPDATE_STATUS_BATCH, request.toJson());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
