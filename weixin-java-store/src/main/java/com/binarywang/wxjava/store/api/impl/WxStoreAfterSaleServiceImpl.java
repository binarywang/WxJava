package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.util.JsonUtils;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreAfterSaleService;
import com.binarywang.wxjava.store.bean.after.*;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.complaint.ComplaintOrderResponse;
import com.binarywang.wxjava.store.bean.complaint.ComplaintParam;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.AfterSale.*;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Complaint.*;

/**
 * 微信小店 售后服务实现
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreAfterSaleServiceImpl implements WxStoreAfterSaleService {

  /**
   * 微信商店服务
   */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreAfterSaleServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public AfterSaleListResponse listIds(Long beginCreateTime, Long endCreateTime, String nextKey)
    throws WxErrorException {
    AfterSaleListParam param = new AfterSaleListParam(beginCreateTime, endCreateTime, null, null, nextKey);
    String resJson = shopService.post(AFTER_SALE_LIST_URL, param);
    return ResponseUtils.decode(resJson, AfterSaleListResponse.class);
  }

  @Override
  public AfterSaleListResponse listIds(AfterSaleListParam param) throws WxErrorException {
    String resJson = shopService.post(AFTER_SALE_LIST_URL, param);
    return ResponseUtils.decode(resJson, AfterSaleListResponse.class);
  }

  @Override
  public AfterSaleInfoResponse get(String afterSaleOrderId) throws WxErrorException {
    if (StringUtils.isBlank(afterSaleOrderId)) {
      throw new IllegalArgumentException("afterSaleOrderId不能为空");
    }
    AfterSaleIdParam param = new AfterSaleIdParam(afterSaleOrderId);
    return shopService.postSensitive(AFTER_SALE_GET_URL, JsonUtils.encode(param), AfterSaleInfoResponse.class);
  }

  @Override
  public WxStoreBaseResponse accept(String afterSaleOrderId, String addressId, Integer acceptType) throws WxErrorException {
    if (StringUtils.isBlank(afterSaleOrderId)) {
      throw new IllegalArgumentException("afterSaleOrderId不能为空");
    }
    AfterSaleAcceptParam param = new AfterSaleAcceptParam(afterSaleOrderId, addressId, acceptType);
    return shopService.postSensitive(AFTER_SALE_ACCEPT_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse reject(String afterSaleOrderId, String rejectReason, Integer rejectReasonType) throws WxErrorException {
    return reject(afterSaleOrderId, rejectReason, rejectReasonType, null);
  }

  @Override
  public WxStoreBaseResponse reject(String afterSaleOrderId, String rejectReason, Integer rejectReasonType,
    List<String> rejectCertificates) throws WxErrorException {
    AfterSaleRejectParam param = new AfterSaleRejectParam(afterSaleOrderId, rejectReason, rejectReasonType, rejectCertificates);
    return reject(param);
  }

  @Override
  public WxStoreBaseResponse reject(AfterSaleRejectParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getAfterSaleOrderId())) {
      throw new IllegalArgumentException("param与afterSaleOrderId不能为空");
    }
    return shopService.postSensitive(AFTER_SALE_REJECT_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse uploadRefundEvidence(String afterSaleOrderId, String desc, List<String> certificates)
    throws WxErrorException {
    if (StringUtils.isBlank(afterSaleOrderId)) {
      throw new IllegalArgumentException("afterSaleOrderId不能为空");
    }
    RefundEvidenceParam param = new RefundEvidenceParam(afterSaleOrderId, desc, certificates);
    String resJson = shopService.post(AFTER_SALE_UPLOAD_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse addComplaintMaterial(String complaintId, String content, List<String> mediaIds)
    throws WxErrorException {
    return addComplaintMaterial(new ComplaintParam(complaintId, content, mediaIds));
  }

  @Override
  public WxStoreBaseResponse addComplaintMaterial(ComplaintParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getComplaintId()) || StringUtils.isBlank(param.getContent())) {
      throw new IllegalArgumentException("param、complaintId与content不能为空");
    }
    return shopService.postSensitive(ADD_COMPLAINT_MATERIAL_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse addComplaintEvidence(String complaintId, String content, List<String> mediaIds)
    throws WxErrorException {
    return addComplaintEvidence(new ComplaintParam(complaintId, content, mediaIds));
  }

  @Override
  public WxStoreBaseResponse addComplaintEvidence(ComplaintParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getComplaintId()) || StringUtils.isBlank(param.getContent())) {
      throw new IllegalArgumentException("param、complaintId与content不能为空");
    }
    return shopService.postSensitive(ADD_COMPLAINT_PROOF_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public ComplaintOrderResponse getComplaint(String complaintId) throws WxErrorException {
    if (StringUtils.isBlank(complaintId)) {
      throw new IllegalArgumentException("complaintId不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("complaint_id", complaintId).toString();
    return shopService.postSensitive(GET_COMPLAINT_ORDER_URL, reqJson, ComplaintOrderResponse.class);
  }

  @Override
  public AfterSaleReasonResponse getAllReason() throws WxErrorException {
    String resJson = shopService.post(AFTER_SALE_REASON_GET_URL, "{}");
    return ResponseUtils.decode(resJson, AfterSaleReasonResponse.class);
  }

  @Override
  public AfterSaleRejectReasonResponse getRejectReason() throws WxErrorException {
    String resJson = shopService.post(AFTER_SALE_REJECT_REASON_GET_URL, "{}");
    return ResponseUtils.decode(resJson, AfterSaleRejectReasonResponse.class);
  }

  @Override
  public WxStoreBaseResponse acceptExchangeReship(String afterSaleOrderId, String waybillId, String deliveryId) throws WxErrorException {
    if (StringUtils.isBlank(afterSaleOrderId) || StringUtils.isBlank(waybillId) || StringUtils.isBlank(deliveryId)) {
      throw new IllegalArgumentException("afterSaleOrderId、waybillId与deliveryId不能为空");
    }
    AfterSaleAcceptExchangeReshipParam param = new AfterSaleAcceptExchangeReshipParam(afterSaleOrderId, waybillId, deliveryId);
    return shopService.postSensitive(AFTER_SALE_ACCEPT_EXCHANGE_RESHIP_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse rejectExchangeReship(String afterSaleOrderId, String rejectReason, Integer rejectReasonType, List<String> rejectCertificates) throws WxErrorException {
    if (StringUtils.isBlank(afterSaleOrderId)) {
      throw new IllegalArgumentException("afterSaleOrderId不能为空");
    }
    AfterSaleRejectExchangeReshipParam param = new AfterSaleRejectExchangeReshipParam(afterSaleOrderId, rejectReason, rejectReasonType, rejectCertificates);
    return shopService.postSensitive(AFTER_SALE_REJECT_EXCHANGE_RESHIP_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse merchantUpdateAfterSale(AfterSaleMerchantUpdateParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getAfterSaleOrderId())) {
      throw new IllegalArgumentException("param与afterSaleOrderId不能为空");
    }
    return shopService.postSensitive(AFTER_SALE_MERCHANT_UPDATE_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public GuaranteeOrderListResponse listGuaranteeOrder(GuaranteeOrderListParam param) throws WxErrorException {
    if (param == null) {
      throw new IllegalArgumentException("param不能为空");
    }
    return shopService.postSensitive(GUARANTEE_ORDER_LIST_URL, JsonUtils.encode(param), GuaranteeOrderListResponse.class);
  }

  @Override
  public GuaranteeOrderInfoResponse getGuaranteeOrder(String guaranteeOrderId) throws WxErrorException {
    if (StringUtils.isBlank(guaranteeOrderId)) {
      throw new IllegalArgumentException("guaranteeOrderId不能为空");
    }
    GuaranteeOrderIdParam param = new GuaranteeOrderIdParam(guaranteeOrderId);
    return shopService.postSensitive(GUARANTEE_ORDER_GET_URL, JsonUtils.encode(param), GuaranteeOrderInfoResponse.class);
  }

  @Override
  public WxStoreBaseResponse acceptGuarantee(String guaranteeOrderId) throws WxErrorException {
    if (StringUtils.isBlank(guaranteeOrderId)) {
      throw new IllegalArgumentException("guaranteeOrderId不能为空");
    }
    GuaranteeOrderIdParam param = new GuaranteeOrderIdParam(guaranteeOrderId);
    String resJson = shopService.post(GUARANTEE_ORDER_ACCEPT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse modifyGuarantee(GuaranteeModifyRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getGuaranteeOrderId())) {
      throw new IllegalArgumentException("request与guaranteeOrderId不能为空");
    }
    String resJson = shopService.post(GUARANTEE_ORDER_MODIFY_URL, request);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse proofGuarantee(GuaranteeProofRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getGuaranteeOrderId())) {
      throw new IllegalArgumentException("request与guaranteeOrderId不能为空");
    }
    return shopService.postSensitive(GUARANTEE_ORDER_PROOF_URL, JsonUtils.encode(request), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse refuseGuarantee(GuaranteeRefuseRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getGuaranteeOrderId())) {
      throw new IllegalArgumentException("request与guaranteeOrderId不能为空");
    }
    return shopService.postSensitive(GUARANTEE_ORDER_REFUSE_URL, JsonUtils.encode(request), WxStoreBaseResponse.class);
  }


  @Override
  public ExchangeableSkuListResponse getExchangeableSkuList(String orderId, String productId, String skuId) throws WxErrorException {
    JsonObject request = orderSku(orderId, skuId);
    request.addProperty("product_id", productId);
    return shopService.postSensitive(EXCHANGEABLE_SKU_LIST_URL, request.toString(), ExchangeableSkuListResponse.class);
  }

  @Override
  public WxStoreBaseResponse merchantReship(String afterSaleOrderId, String waybillId, String deliveryId) throws WxErrorException {
    return reshipExpress(MERCHANT_RESHIP_URL, afterSaleOrderId, waybillId, deliveryId);
  }

  @Override
  public WxStoreBaseResponse merchantUpdateReshipExpress(String afterSaleOrderId, String waybillId, String deliveryId) throws WxErrorException {
    return reshipExpress(MERCHANT_UPDATE_RESHIP_EXPRESS_URL, afterSaleOrderId, waybillId, deliveryId);
  }

  @Override
  public AfterSaleReasonsByOrderResponse getAfterSaleReasonsByOrder(String orderId, String skuId) throws WxErrorException {
    JsonObject request = orderSku(orderId, skuId);
    return shopService.postSensitive(AFTER_SALE_REASONS_BY_ORDER_URL, request.toString(), AfterSaleReasonsByOrderResponse.class);
  }

  @Override
  public AfterSaleVirtualTelNumResponse applyVirtualTelNum(String afterSaleOrderId) throws WxErrorException {
    if (StringUtils.isBlank(afterSaleOrderId)) {
      throw new IllegalArgumentException("afterSaleOrderId不能为空");
    }
    JsonObject request = new JsonObject();
    String trimmed = afterSaleOrderId.trim();
    if (trimmed.matches("\\d+")) {
      try {
        request.addProperty("after_sale_order_id", Long.parseLong(trimmed));
      } catch (NumberFormatException e) {
        request.addProperty("after_sale_order_id", trimmed);
      }
    } else {
      request.addProperty("after_sale_order_id", trimmed);
    }
    return shopService.postSensitive(AFTER_SALE_APPLY_VIRTUAL_TEL_NUM_URL,
      request.toString(), AfterSaleVirtualTelNumResponse.class);
  }

  @Override
  public AfterSaleCreateResponse genAfterSaleOrder(AfterSaleGenAfterSaleOrderParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getRequestId())
      || StringUtils.isBlank(param.getOrderId())
      || StringUtils.isBlank(param.getProductId())
      || StringUtils.isBlank(param.getSkuId())
      || param.getCount() == null || param.getCount() <= 0
      || StringUtils.isBlank(param.getReason())
      || StringUtils.isBlank(param.getType())) {
      throw new IllegalArgumentException("param、requestId、orderId、productId、skuId、正整数count、reason与type不能为空");
    }
    return shopService.postSensitive(AFTER_SALE_GEN_AFTER_SALE_ORDER_URL,
      JsonUtils.encode(param), AfterSaleCreateResponse.class);
  }

  @Override
  public WxStoreBaseResponse handleFastExchangeReceipt(AfterSaleHandleFastExchangeReceiptParam param)
    throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getAfterSaleOrderId())
      || param.getAct() == null || (param.getAct() != 1 && param.getAct() != 2)) {
      throw new IllegalArgumentException("param、afterSaleOrderId不能为空且act必须为1或2");
    }
    return shopService.postSensitive(AFTER_SALE_HANDLE_FAST_EXCHANGE_RECEIPT_URL,
      JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public AfterSaleCreateResponse refundPriceDiff(AfterSaleRefundPriceDiffParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getRequestId())
      || StringUtils.isBlank(param.getOrderId())
      || StringUtils.isBlank(param.getProductId())
      || StringUtils.isBlank(param.getSkuId())
      || param.getAmount() == null || param.getAmount() <= 0
      || StringUtils.isBlank(param.getReason())) {
      throw new IllegalArgumentException("param、requestId、orderId、productId、skuId、正整数amount与reason不能为空");
    }
    return shopService.postSensitive(AFTER_SALE_REFUND_PRICE_DIFF_URL,
      JsonUtils.encode(param), AfterSaleCreateResponse.class);
  }

  @Override
  public WxStoreBaseResponse syncWorkOrder(SyncWorkOrderParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getComplaintId()) || param.getWorkOrderInfo() == null) {
      throw new IllegalArgumentException("param、complaintId与workOrderInfo不能为空");
    }
    return shopService.postSensitive(AFTER_SALE_SYNC_WORK_ORDER_URL,
      JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  private WxStoreBaseResponse reshipExpress(String url, String afterSaleOrderId, String waybillId, String deliveryId)
    throws WxErrorException {
    AfterSaleAcceptExchangeReshipParam param = new AfterSaleAcceptExchangeReshipParam(afterSaleOrderId, waybillId, deliveryId);
    return shopService.postSensitive(url, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  private static JsonObject orderSku(String orderId, String skuId) {
    JsonObject request = new JsonObject();
    request.addProperty("order_id", orderId);
    request.addProperty("sku_id", skuId);
    return request;
  }
}
