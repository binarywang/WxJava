package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpReimburseInvoiceService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceBatch;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceInfo;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceItem;
import me.chanjar.weixin.cp.bean.invoice.WxCpInvoiceReimburseStatus;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ReimburseInvoice.*;

@RequiredArgsConstructor
public class WxCpReimburseInvoiceServiceImpl implements WxCpReimburseInvoiceService {
  private final WxCpService cpService;

  private <T> T post(String path, Object request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, WxCpGsonBuilder.create().toJson(request));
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

  @Override
  public WxCpInvoiceInfo getInvoiceInfo(@NonNull WxCpInvoiceItem item) throws WxErrorException {
    return post(GET_INVOICE_INFO, item, WxCpInvoiceInfo.class);
  }

  @Override
  public WxCpInvoiceBatch getInvoiceBatch(List<WxCpInvoiceItem> items) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.add("item_list", WxCpGsonBuilder.create().toJsonTree(items));
    return post(GET_INVOICE_BATCH, request, WxCpInvoiceBatch.class);
  }

  @Override
  public WxCpBaseResp updateInvoiceStatus(@NonNull WxCpInvoiceItem item, @NonNull WxCpInvoiceReimburseStatus status)
    throws WxErrorException {
    JsonObject request = WxCpGsonBuilder.create().toJsonTree(item).getAsJsonObject();
    request.addProperty("reimburse_status", status.name());
    return post(UPDATE_INVOICE_STATUS, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp updateStatusBatch(
    @NonNull String openId, @NonNull WxCpInvoiceReimburseStatus status, @NonNull List<WxCpInvoiceItem> items)
    throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("openid", openId);
    request.addProperty("reimburse_status", status.name());
    request.add("invoice_list", WxCpGsonBuilder.create().toJsonTree(items));
    return post(UPDATE_STATUS_BATCH, request, WxCpBaseResp.class);
  }
}
