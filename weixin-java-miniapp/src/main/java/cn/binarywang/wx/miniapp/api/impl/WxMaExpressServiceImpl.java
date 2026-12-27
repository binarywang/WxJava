package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressDeliveryUserBindingResult;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressGetContactResult;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressPreviewTemplateResult;
import cn.binarywang.wx.miniapp.api.WxMaExpressService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressAccount;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressDelivery;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPrinter;
import cn.binarywang.wx.miniapp.bean.express.request.*;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressInfoResult;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressOrderInfoResult;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;

import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Express.*;

/**
 * @author <a href="https://github.com/mr-xiaoyu">xiaoyu</a>
 * @since 2019-11-26
 */
@RequiredArgsConstructor
public class WxMaExpressServiceImpl implements WxMaExpressService {
  private final WxMaService service;

  @Override
  public List<WxMaExpressDelivery> getAllDelivery() throws WxErrorException {
    String responseContent = this.service.get(ALL_DELIVERY_URL, null);
    return WxMaExpressDelivery.fromJson(responseContent);
  }

  @Override
  public List<WxMaExpressAccount> getAllAccount() throws WxErrorException {
    String responseContent = this.service.get(ALL_ACCOUNT_URL, null);
    return WxMaExpressAccount.fromJsonList(responseContent);
  }

  @Override
  public WxMaExpressInfoResult bindAccount(WxMaExpressBindAccountRequest wxMaExpressBindAccountRequest) throws WxErrorException {
    return WxMaExpressInfoResult.fromJson(this.service.post(BIND_ACCOUNT_URL, wxMaExpressBindAccountRequest.toJson()));
  }

  @Override
  public Integer getQuota(WxMaExpressBindAccountRequest wxMaExpressBindAccountRequest) throws WxErrorException {
    String responseContent = this.service.post(GET_QUOTA_URL, wxMaExpressBindAccountRequest.toJson());
    WxMaExpressAccount account = WxMaExpressAccount.fromJson(responseContent);
    return account.getQuotaNum();
  }

  @Override
  public void updatePrinter(WxMaExpressPrinterUpdateRequest wxMaExpressPrinterUpdateRequest) throws WxErrorException {
    this.service.post(UPDATE_PRINTER_URL, wxMaExpressPrinterUpdateRequest.toJson());
  }

  @Override
  public WxMaExpressPrinter getPrinter() throws WxErrorException {
    String responseContent = this.service.get(GET_PRINTER_URL, null);
    return WxMaExpressPrinter.fromJson(responseContent);
  }

  @Override
  public WxMaExpressOrderInfoResult addOrder(WxMaExpressAddOrderRequest wxMaExpressAddOrderRequest) throws WxErrorException {
    String responseContent = this.service.post(ADD_ORDER_URL, wxMaExpressAddOrderRequest.toJson());
    return WxMaExpressOrderInfoResult.fromJson(responseContent);
  }

  @Override
  public List<WxMaExpressOrderInfoResult> batchGetOrder(List<WxMaExpressGetOrderRequest> requests) throws WxErrorException {
    Map<String, Object> param = new HashMap<>(1);
    param.put("order_list", requests);
    String responseContent = this.service.post(BATCH_GET_ORDER_URL, WxMaGsonBuilder.create().toJson(param));
    return WxMaExpressOrderInfoResult.toList(responseContent);
  }

  @Override
  public void cancelOrder(WxMaExpressGetOrderRequest wxMaExpressGetOrderRequest) throws WxErrorException {
    this.service.post(CANCEL_ORDER_URL, wxMaExpressGetOrderRequest.toJson());
  }

  @Override
  public WxMaExpressOrderInfoResult getOrder(WxMaExpressGetOrderRequest wxMaExpressGetOrderRequest) throws WxErrorException {
    String responseContent = this.service.post(GET_ORDER_URL, wxMaExpressGetOrderRequest.toJson());
    return WxMaExpressOrderInfoResult.fromJson(responseContent);
  }

  @Override
  public WxMaExpressPath getPath(WxMaExpressGetOrderRequest wxMaExpressGetOrderRequest) throws WxErrorException {
    String responseContent = this.service.post(GET_PATH_URL, wxMaExpressGetOrderRequest.toJson());
    return WxMaExpressPath.fromJson(responseContent);
  }

  @Override
  public void testUpdateOrder(WxMaExpressTestUpdateOrderRequest wxMaExpressTestUpdateOrderRequest) throws WxErrorException {
    this.service.post(TEST_UPDATE_ORDER_URL, wxMaExpressTestUpdateOrderRequest.toJson());
  }

  @Override
  public WxMaBaseResponse updateBusiness(WxMaExpressUpdateBusinessRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, UPDATE_BUSINESS_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse updatePath(WxMaExpressUpdatePathRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, UPDATE_PATH_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaExpressPreviewTemplateResult previewTemplate(WxMaExpressPreviewTemplateRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, PREVIEW_TEMPLATE_URL, request, WxMaExpressPreviewTemplateResult.class);
  }

  @Override
  public WxMaExpressGetContactResult getContact(WxMaExpressGetContactRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, GET_CONTACT_URL, request, WxMaExpressGetContactResult.class);
  }

  @Override
  public WxMaBaseResponse scatterCancelOrder(WxMaExpressScatterCancelOrderRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, SCATTER_CANCEL_ORDER_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse scatterUpdateOrderFee(WxMaExpressScatterUpdateFeeRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, SCATTER_UPDATE_ORDER_FEE_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse scatterRefundOrder(WxMaExpressScatterRefundOrderRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, SCATTER_REFUND_ORDER_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaBaseResponse scatterUpdateOrderStatus(WxMaExpressScatterUpdateStatusRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, SCATTER_UPDATE_ORDER_STATUS_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public WxMaExpressDeliveryUserBindingResult deliveryUserQuery(WxMaExpressDeliveryUserQueryRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, DELIVERY_USER_QUERY_URL, request, WxMaExpressDeliveryUserBindingResult.class);
  }

  @Override
  public WxMaExpressDeliveryUserBindingResult deliveryPathNotify(WxMaExpressDeliveryPathNotifyRequest request) throws WxErrorException {
    return WxMaExpressApi.post(this.service, DELIVERY_PATH_NOTIFY_URL, request, WxMaExpressDeliveryUserBindingResult.class);
  }

  @Override
  public WxMaBaseResponse scatterUpdateComplaintResult(WxMaExpressScatterComplaintRequest request)
    throws WxErrorException {
    try {
      WxMaExpressComplaintExecutor executor = new WxMaExpressComplaintExecutor(
        SimplePostRequestExecutor.create(service.getRequestHttp()));
      String response = service.execute(executor, SCATTER_COMPLAINT_URL, request);
      return WxMaGsonBuilder.create().fromJson(response, WxMaBaseResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public long scatterGetBill(String date, String type, OutputStream output) throws WxErrorException {
    JsonObject body = new JsonObject();
    body.addProperty("date", date);
    body.addProperty("type", type);
    try {
      return service.execute(WxMaFileDownloadExecutor.post(service.getRequestHttp(), output),
        SCATTER_GET_BILL_URL, body.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
