package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Delivery.DELIVERY_SEND_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Delivery.GET_DELIVERY_COMPANY_NEW_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Delivery.GET_DELIVERY_COMPANY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.ACCEPT_ADDRESS_MODIFY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.DECODE_SENSITIVE_INFO_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.DELIVERY_COMPENSATION_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.BLIND_BOX_ITEM_SET_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.DELIVERY_NEGOTIATION_GET_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.DELIVERY_NEGOTIATION_SUBMIT_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.ORDER_GET_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.ORDER_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.ORDER_SEARCH_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.PRE_SHIPMENT_CHANGE_SKU_APPROVE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.PRE_SHIPMENT_CHANGE_SKU_GET_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.PRE_SHIPMENT_CHANGE_SKU_REJECT_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.PRESENT_NOTE_ADD_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.PRESENT_SUB_ORDER_GET_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.REAL_NUMBER_APPLY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.REAL_NUMBER_VIEW_AUDIT_GET_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.REJECT_ADDRESS_MODIFY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.UPDATE_ADDRESS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.UPDATE_EXPRESS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.UPDATE_PRICE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.UPDATE_REMARK_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.UPLOAD_FRESH_INSPECT_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.USER_BOOKING_LIST_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.VIRTUAL_NUMBER_APPLY_AGAIN_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.VIRTUAL_NUMBER_DELAY_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Order.VIRTUAL_TEL_NUMBER_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.PrivateNumber.ADD_PHONE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.PrivateNumber.GET_PHONE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.PrivateNumber.SEND_VERIFY_CODE_URL;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreOrderService;
import com.binarywang.wxjava.store.bean.base.AddressInfo;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryCompanyResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.delivery.DeliverySendParam;
import com.binarywang.wxjava.store.bean.delivery.FreshInspectParam;
import com.binarywang.wxjava.store.bean.delivery.PackageAuditInfo;
import com.binarywang.wxjava.store.bean.order.ChangeOrderInfo;
import com.binarywang.wxjava.store.bean.order.DecodeSensitiveInfoResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryUpdateParam;
import com.binarywang.wxjava.store.bean.order.OrderAddressParam;
import com.binarywang.wxjava.store.bean.order.OrderCompensationDeliveryParam;
import com.binarywang.wxjava.store.bean.order.OrderIdParam;
import com.binarywang.wxjava.store.bean.order.OrderInfoParam;
import com.binarywang.wxjava.store.bean.order.OrderInfoResponse;
import com.binarywang.wxjava.store.bean.order.OrderListParam;
import com.binarywang.wxjava.store.bean.order.OrderListResponse;
import com.binarywang.wxjava.store.bean.order.OrderPriceParam;
import com.binarywang.wxjava.store.bean.order.OrderRemarkParam;
import com.binarywang.wxjava.store.bean.order.OrderSearchParam;
import com.binarywang.wxjava.store.bean.order.PreShipmentChangeSkuRejectParam;
import com.binarywang.wxjava.store.bean.order.PreShipmentChangeSkuResponse;
import com.binarywang.wxjava.store.bean.order.PresentNoteAddParam;
import com.binarywang.wxjava.store.bean.order.PresentSubOrderResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberAddPhoneParam;
import com.binarywang.wxjava.store.bean.order.PrivateNumberAddPhoneResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberGetPhoneResponse;
import com.binarywang.wxjava.store.bean.order.PrivateNumberSendVerifyCodeParam;
import com.binarywang.wxjava.store.bean.order.RealNumberApplyParam;
import com.binarywang.wxjava.store.bean.order.RealNumberViewAuditResponse;
import com.binarywang.wxjava.store.bean.order.VirtualNumberApplyAgainResponse;
import com.binarywang.wxjava.store.bean.order.VirtualNumberDelayParam;
import com.binarywang.wxjava.store.bean.order.VirtualNumberDelayResponse;
import com.binarywang.wxjava.store.bean.order.VirtualTelNumberResponse;
import com.binarywang.wxjava.store.bean.order.UserBookingListResponse;
import com.binarywang.wxjava.store.bean.order.UserBookingListParam;
import com.binarywang.wxjava.store.bean.order.DeliveryNegotiationSubmitParam;
import com.binarywang.wxjava.store.bean.order.DeliveryNegotiationResultResponse;
import com.binarywang.wxjava.store.bean.order.BlindBoxItemSetResponse;
import com.binarywang.wxjava.store.bean.order.BlindBoxItemSetParam;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;


/**
 * 微信小店订单服务
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreOrderServiceImpl implements WxStoreOrderService {

  /** 微信商店服务 */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreOrderServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public OrderInfoResponse getOrder(String orderId) throws WxErrorException {
    OrderInfoParam param = new OrderInfoParam(orderId, null);
    return shopService.postSensitive(ORDER_GET_URL, JsonUtils.encode(param), OrderInfoResponse.class);
  }

  @Override
  public OrderInfoResponse getOrder(String orderId, Boolean encodeSensitiveInfo) throws WxErrorException {
    OrderInfoParam param = new OrderInfoParam(orderId, encodeSensitiveInfo);
    return shopService.postSensitive(ORDER_GET_URL, JsonUtils.encode(param), OrderInfoResponse.class);
  }

  @Override
  public OrderListResponse getOrders(OrderListParam param) throws WxErrorException {
    return shopService.postSensitive(ORDER_LIST_URL, JsonUtils.encode(param), OrderListResponse.class);
  }

  @Override
  public OrderListResponse searchOrder(OrderSearchParam param) throws WxErrorException {
    return shopService.postSensitive(ORDER_SEARCH_URL, JsonUtils.encode(param), OrderListResponse.class);
  }

  @Override
  public WxStoreBaseResponse updatePrice(String orderId, Integer expressFee, List<ChangeOrderInfo> changeOrderInfos)
    throws WxErrorException {
    OrderPriceParam param = new OrderPriceParam(orderId, expressFee, changeOrderInfos);
    String resJson = shopService.post(UPDATE_PRICE_URL, param);
    ;
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateRemark(String orderId, String merchantNotes) throws WxErrorException {
    OrderRemarkParam param = new OrderRemarkParam(orderId, merchantNotes);
    String resJson = shopService.post(UPDATE_REMARK_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateRemark(String orderId, String merchantNotes, Integer merchantNotesTagColor)
    throws WxErrorException {
    OrderRemarkParam param = new OrderRemarkParam(orderId, merchantNotes, merchantNotesTagColor);
    return this.updateRemark(param);
  }

  @Override
  public WxStoreBaseResponse updateRemark(OrderRemarkParam param) throws WxErrorException {
    if (param == null) {
      throw new IllegalArgumentException("param不能为空");
    }
    String resJson = shopService.post(UPDATE_REMARK_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateAddress(String orderId, AddressInfo userAddress) throws WxErrorException {
    OrderAddressParam param = new OrderAddressParam(orderId, userAddress);
    return shopService.postSensitive(UPDATE_ADDRESS_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateDelivery(DeliveryUpdateParam param) throws WxErrorException {
    String resJson = shopService.post(UPDATE_EXPRESS_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse acceptAddressModify(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    String resJson = shopService.post(ACCEPT_ADDRESS_MODIFY_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse rejectAddressModify(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    String resJson = shopService.post(REJECT_ADDRESS_MODIFY_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse closeOrder(String orderId) {
    // 暂不支持
    return ResponseUtils.internalError(WxStoreBaseResponse.class);
  }

  @Override
  public DeliveryCompanyResponse listDeliveryCompany() throws WxErrorException {
    String resJson = shopService.post(GET_DELIVERY_COMPANY_URL, "{}");
    return ResponseUtils.decode(resJson, DeliveryCompanyResponse.class);
  }

  @Override
  public DeliveryCompanyResponse listDeliveryCompany(Boolean ewaybillOnly) throws WxErrorException {
    String reqJson = "{}";
    if (ewaybillOnly != null) {
      JsonObject req = new JsonObject();
      req.addProperty("ewaybill_only", ewaybillOnly);
      reqJson = req.toString();
    }
    String resJson = shopService.post(GET_DELIVERY_COMPANY_NEW_URL, reqJson);
    return ResponseUtils.decode(resJson, DeliveryCompanyResponse.class);
  }

  @Override
  public WxStoreBaseResponse deliveryOrder(String orderId, List<DeliveryInfo> deliveryList)
    throws WxErrorException {
    if (StringUtils.isBlank(orderId) || deliveryList == null || deliveryList.isEmpty()) {
      throw new IllegalArgumentException("orderId与deliveryList不能为空");
    }
    DeliverySendParam param = new DeliverySendParam(orderId, deliveryList);
    return shopService.postSensitive(DELIVERY_SEND_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse uploadFreshInspect(String orderId, List<PackageAuditInfo> items)
    throws WxErrorException {
    FreshInspectParam param = new FreshInspectParam(orderId, items);
    String resJson = shopService.post(UPLOAD_FRESH_INSPECT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public VirtualTelNumberResponse getVirtualTelNumber(String orderId) throws WxErrorException {
    String reqJson = GsonHelper.buildJsonObject("order_id", String.valueOf(orderId)).toString();
    return shopService.postSensitive(VIRTUAL_TEL_NUMBER_URL, reqJson, VirtualTelNumberResponse.class);
  }

  @Override
  public DecodeSensitiveInfoResponse decodeSensitiveInfo(String orderId) throws WxErrorException {
    String reqJson = GsonHelper.buildJsonObject("order_id", String.valueOf(orderId)).toString();
    return shopService.postSensitive(DECODE_SENSITIVE_INFO_URL, reqJson, DecodeSensitiveInfoResponse.class);
  }

  @Override
  public WxStoreBaseResponse addPresentNote(String orderId, String note) throws WxErrorException {
    PresentNoteAddParam param = new PresentNoteAddParam(orderId, note);
    String resJson = shopService.post(PRESENT_NOTE_ADD_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public PresentSubOrderResponse getPresentSubOrders(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    String resJson = shopService.post(PRESENT_SUB_ORDER_GET_URL, param);
    return ResponseUtils.decode(resJson, PresentSubOrderResponse.class);
  }

  @Override
  public PreShipmentChangeSkuResponse getPreShipmentChangeSku(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    String resJson = shopService.post(PRE_SHIPMENT_CHANGE_SKU_GET_URL, param);
    return ResponseUtils.decode(resJson, PreShipmentChangeSkuResponse.class);
  }

  @Override
  public PreShipmentChangeSkuResponse getPreShipmentChangeSku(Integer page, Integer pageSize) throws WxErrorException {
    JsonObject request = new JsonObject();
    if (page != null) {
      request.addProperty("page", page);
    }
    if (pageSize != null) {
      request.addProperty("page_size", pageSize);
    }
    String resJson = shopService.post(PRE_SHIPMENT_CHANGE_SKU_GET_URL, request.toString());
    return ResponseUtils.decode(resJson, PreShipmentChangeSkuResponse.class);
  }

  @Override
  public WxStoreBaseResponse approvePreShipmentChangeSku(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    String resJson = shopService.post(PRE_SHIPMENT_CHANGE_SKU_APPROVE_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse rejectPreShipmentChangeSku(String orderId, String rejectReason)
    throws WxErrorException {
    PreShipmentChangeSkuRejectParam param = new PreShipmentChangeSkuRejectParam(orderId, rejectReason);
    String resJson = shopService.post(PRE_SHIPMENT_CHANGE_SKU_REJECT_URL, param);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse applyRealNumber(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    return shopService.postSensitive(REAL_NUMBER_APPLY_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse applyRealNumber(RealNumberApplyParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOrderId())) {
      throw new IllegalArgumentException("param与orderId不能为空");
    }
    return shopService.postSensitive(REAL_NUMBER_APPLY_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public RealNumberViewAuditResponse getRealNumberViewAudit(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    return shopService.postSensitive(REAL_NUMBER_VIEW_AUDIT_GET_URL, JsonUtils.encode(param),
      RealNumberViewAuditResponse.class);
  }

  @Override
  public WxStoreBaseResponse applyVirtualNumberAgain(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    return shopService.postSensitive(VIRTUAL_NUMBER_APPLY_AGAIN_URL, JsonUtils.encode(param),
      WxStoreBaseResponse.class);
  }

  @Override
  public VirtualNumberApplyAgainResponse applyVirtualNumberAgainDetail(String orderId) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId不能为空");
    }
    OrderIdParam param = new OrderIdParam(orderId);
    return shopService.postSensitive(VIRTUAL_NUMBER_APPLY_AGAIN_URL, JsonUtils.encode(param),
      VirtualNumberApplyAgainResponse.class);
  }

  @Override
  public WxStoreBaseResponse delayVirtualNumber(String orderId) throws WxErrorException {
    OrderIdParam param = new OrderIdParam(orderId);
    return shopService.postSensitive(VIRTUAL_NUMBER_DELAY_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public VirtualNumberDelayResponse delayVirtualNumber(VirtualNumberDelayParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOrderId())) {
      throw new IllegalArgumentException("param与orderId不能为空");
    }
    return shopService.postSensitive(VIRTUAL_NUMBER_DELAY_URL, JsonUtils.encode(param),
      VirtualNumberDelayResponse.class);
  }

  @Override
  public WxStoreBaseResponse addPrivatePhone(String phone) throws WxErrorException {
    PrivateNumberAddPhoneParam param = new PrivateNumberAddPhoneParam(phone);
    return shopService.postSensitive(ADD_PHONE_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public PrivateNumberAddPhoneResponse addPrivatePhone(PrivateNumberAddPhoneParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getMobile())) {
      throw new IllegalArgumentException("param与mobile不能为空");
    }
    return shopService.postSensitive(ADD_PHONE_URL, JsonUtils.encode(param), PrivateNumberAddPhoneResponse.class);
  }

  @Override
  public WxStoreBaseResponse sendPrivatePhoneVerifyCode(String phone) throws WxErrorException {
    if (StringUtils.isBlank(phone)) {
      throw new IllegalArgumentException("phone不能为空");
    }
    PrivateNumberSendVerifyCodeParam param = new PrivateNumberSendVerifyCodeParam(phone);
    return shopService.postSensitive(SEND_VERIFY_CODE_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public PrivateNumberGetPhoneResponse getPrivatePhone() throws WxErrorException {
    return shopService.postSensitive(GET_PHONE_URL, "{}", PrivateNumberGetPhoneResponse.class);
  }

  @Override
  public PrivateNumberGetPhoneResponse getPrivatePhone(String mobile) throws WxErrorException {
    if (StringUtils.isBlank(mobile)) {
      throw new IllegalArgumentException("mobile不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("mobile", mobile).toString();
    return shopService.postSensitive(GET_PHONE_URL, reqJson, PrivateNumberGetPhoneResponse.class);
  }

  @Override
  public WxStoreBaseResponse compensationDelivery(OrderCompensationDeliveryParam param)
    throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOrderId())
      || param.getDeliveryList() == null || param.getDeliveryList().isEmpty()) {
      throw new IllegalArgumentException("param、orderId与deliveryList不能为空");
    }
    return shopService.postSensitive(DELIVERY_COMPENSATION_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse submitDeliveryNegotiation(DeliveryNegotiationSubmitParam param) throws WxErrorException {
    return shopService.postSensitive(DELIVERY_NEGOTIATION_SUBMIT_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public DeliveryNegotiationResultResponse getDeliveryNegotiationResults(List<Long> orderIds) throws WxErrorException {
    JsonObject request = new JsonObject();
    JsonArray ids = new JsonArray();
    orderIds.forEach(ids::add);
    request.add("order_id_list", ids);
    return shopService.postSensitive(DELIVERY_NEGOTIATION_GET_URL, request.toString(), DeliveryNegotiationResultResponse.class);
  }

  @Override
  public UserBookingListResponse listUserBookingDeliveries(UserBookingListParam param) throws WxErrorException {
    return shopService.postSensitive(USER_BOOKING_LIST_URL, JsonUtils.encode(param), UserBookingListResponse.class);
  }

  @Override
  public BlindBoxItemSetResponse setBlindBoxItems(BlindBoxItemSetParam param) throws WxErrorException {
    return shopService.postSensitive(BLIND_BOX_ITEM_SET_URL, JsonUtils.encode(param), BlindBoxItemSetResponse.class);
  }
}
