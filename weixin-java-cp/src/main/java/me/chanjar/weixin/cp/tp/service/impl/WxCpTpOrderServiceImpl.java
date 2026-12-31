package me.chanjar.weixin.cp.tp.service.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiCorpBuyInfoResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiCreateOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiCreateOrderResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiListOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpAdvancedApiListOrderResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpOrderDetails;
import me.chanjar.weixin.cp.bean.order.WxCpTpOrderListGetResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolCloseOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolInvoiceListRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolInvoiceListResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolMarkInvoiceStatusRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOpenOrderRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOpenOrderResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderDetailRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderDetailResult;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderListRequest;
import me.chanjar.weixin.cp.bean.order.WxCpTpPaytoolOrderListResult;
import me.chanjar.weixin.cp.tp.service.WxCpTpOrderService;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.ADVANCED_API_CREATE_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.ADVANCED_API_GET_CORP_BUY_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.ADVANCED_API_LIST_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_ORDER_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_CLOSE_ORDER;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_GET_INVOICE_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_GET_ORDER_DETAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_GET_ORDER_LIST;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_MARK_INVOICE_STATUS;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.PAYTOOL_OPEN_ORDER;

/**
 * 应用版本付费订单相关接口实现
 *
 * @author leigouqing  created on  2022年4月24日
 */
@RequiredArgsConstructor
public class WxCpTpOrderServiceImpl implements WxCpTpOrderService {

  /**
   * The Main service.
   */
  private final WxCpTpService mainService;

  /**
   * 获取订单详情
   * <p>
   * <a href="https://developer.work.weixin.qq.com/document/15219#%E8%8E%B7%E5%8F%96%E8%AE%A2%E5%8D%95%E8%AF%A6%E6%83%85">文档地址</a>
   * </p>
   *
   * @param orderId 订单号
   * @return the order
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpTpOrderDetails getOrder(String orderId) throws WxErrorException {
    String url = mainService.getWxCpTpConfigStorage().getApiUrl(GET_ORDER);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("orderid", orderId);
    String result = this.mainService.post(url, jsonObject.toString());
    return WxCpTpOrderDetails.fromJson(result);
  }

  /**
   * 获取订单列表
   * <p>
   * <a href="https://developer.work.weixin.qq.com/document/15219#%E8%8E%B7%E5%8F%96%E8%AE%A2%E5%8D%95%E5%88%97%E8%A1%A8">文档地址</a>
   * </p>
   *
   * @param startTime 起始时间
   * @param endTime   终止时间
   * @param testMode  指定拉取正式或测试模式的订单。默认正式模式。0-正式模式，1-测试模式。
   * @return the order list
   * @throws WxErrorException the wx error exception
   */
  @Override
  public WxCpTpOrderListGetResult getOrderList(Date startTime, Date endTime, Integer testMode) throws WxErrorException {
    String url = mainService.getWxCpTpConfigStorage().getApiUrl(GET_ORDER_LIST);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("start_time", startTime.getTime() / 1000);
    jsonObject.addProperty("end_time", endTime.getTime() / 1000);
    jsonObject.addProperty("test_mode", testMode);
    String result = this.mainService.post(url, jsonObject.toString());
    return WxCpTpOrderListGetResult.fromJson(result);
  }

  private String buildProviderUrl(String path) throws WxErrorException {
    String token = this.mainService.getWxCpProviderToken();
    return this.mainService.getWxCpTpConfigStorage().getApiUrl(path)
      + "?provider_access_token=" + (token == null ? "" : SensitiveRequestUtils.encodeQueryValue(token));
  }

  @FunctionalInterface
  private interface SensitiveAction<T> {
    T run() throws WxErrorException;
  }

  private <T> T executeSensitive(SensitiveAction<T> action) throws WxErrorException {
    try {
      return action.run();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxCpTpPaytoolOpenOrderResult openPaytoolOrder(WxCpTpPaytoolOpenOrderRequest request) throws WxErrorException {
    if (request == null || request.getBusinessType() == null || request.getPayType() == null
      || request.getProductList() == null || StringUtils.isBlank(request.getNonceStr())
      || request.getTs() == null || StringUtils.isBlank(request.getSig())) {
      throw new IllegalArgumentException("创建收款订单必填参数不能为空");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(PAYTOOL_OPEN_ORDER), request.toJson(), true);
      return WxCpTpPaytoolOpenOrderResult.fromJson(result);
    });
  }

  @Override
  public WxCpBaseResp closePaytoolOrder(WxCpTpPaytoolCloseOrderRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getNonceStr())
      || request.getTs() == null || StringUtils.isBlank(request.getSig())) {
      throw new IllegalArgumentException("取消收款订单必填参数不能为空");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(PAYTOOL_CLOSE_ORDER), request.toJson(), true);
      return WxCpBaseResp.fromJson(result);
    });
  }

  @Override
  public WxCpTpPaytoolOrderListResult getPaytoolOrderList(WxCpTpPaytoolOrderListRequest request) throws WxErrorException {
    if (request == null || request.getLimit() == null || StringUtils.isBlank(request.getNonceStr())
      || request.getTs() == null || StringUtils.isBlank(request.getSig())) {
      throw new IllegalArgumentException("获取收款订单列表必填参数不能为空");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(PAYTOOL_GET_ORDER_LIST), request.toJson(), true);
      return WxCpTpPaytoolOrderListResult.fromJson(result);
    });
  }

  @Override
  public WxCpTpPaytoolOrderDetailResult getPaytoolOrderDetail(WxCpTpPaytoolOrderDetailRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getNonceStr())
      || request.getTs() == null || StringUtils.isBlank(request.getSig())) {
      throw new IllegalArgumentException("获取收款订单详情必填参数不能为空");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(PAYTOOL_GET_ORDER_DETAIL), request.toJson(), true);
      return WxCpTpPaytoolOrderDetailResult.fromJson(result);
    });
  }

  @Override
  public WxCpTpPaytoolInvoiceListResult getPaytoolInvoiceList(WxCpTpPaytoolInvoiceListRequest request) throws WxErrorException {
    WxCpTpPaytoolInvoiceListRequest body = request == null ? new WxCpTpPaytoolInvoiceListRequest() : request;
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(PAYTOOL_GET_INVOICE_LIST), body.toJson(), true);
      return WxCpTpPaytoolInvoiceListResult.fromJson(result);
    });
  }

  @Override
  public WxCpBaseResp markPaytoolInvoiceStatus(WxCpTpPaytoolMarkInvoiceStatusRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getOperUserId())
      || request.getInvoiceStatus() == null || StringUtils.isBlank(request.getInvoiceNote())) {
      throw new IllegalArgumentException("标记开票状态必填参数不能为空");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(PAYTOOL_MARK_INVOICE_STATUS), request.toJson(), true);
      return WxCpBaseResp.fromJson(result);
    });
  }

  @Override
  public WxCpTpAdvancedApiCreateOrderResult createAdvancedApiOrder(WxCpTpAdvancedApiCreateOrderRequest request)
    throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getCustomCorpId())
      || StringUtils.isBlank(request.getBuyerUserId())) {
      throw new IllegalArgumentException("customCorpId 和 buyerUserId 不能为空");
    }
    Integer type = request.getAdvancedApiType();
    if (type == null || (type != 1 && type != 2)) {
      throw new IllegalArgumentException("advancedApiType 不能为空且必须为 1 或 2");
    }
    Integer orderType = request.getOrderType();
    if (orderType != null && (orderType < 0 || orderType > 3)) {
      throw new IllegalArgumentException("orderType 必须为 0、1、2 或 3");
    }
    if (Integer.valueOf(2).equals(type) && Integer.valueOf(3).equals(orderType)) {
      throw new IllegalArgumentException("文件内容存档接口暂不支持升级类型订单");
    }
    if (Integer.valueOf(1).equals(type) && request.getChatArchiveApi() == null) {
      throw new IllegalArgumentException("advancedApiType 为 1 时 chatArchiveApi 不能为空");
    }
    if (Integer.valueOf(2).equals(type) && request.getDocArchiveApi() == null) {
      throw new IllegalArgumentException("advancedApiType 为 2 时 docArchiveApi 不能为空");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(ADVANCED_API_CREATE_ORDER), request.toJson(), true);
      return WxCpTpAdvancedApiCreateOrderResult.fromJson(result);
    });
  }

  @Override
  public WxCpTpAdvancedApiListOrderResult listAdvancedApiOrder(WxCpTpAdvancedApiListOrderRequest request)
    throws WxErrorException {
    if (request == null || request.getAdvancedApiType() == null
      || (request.getAdvancedApiType() != 1 && request.getAdvancedApiType() != 2)) {
      throw new IllegalArgumentException("advancedApiType 必须为 1 或 2");
    }
    if ((request.getStartTime() == null) != (request.getEndTime() == null)) {
      throw new IllegalArgumentException("startTime 和 endTime 必须同时指定或同时为空");
    }
    if (request.getLimit() != null && (request.getLimit() < 1 || request.getLimit() > 1000)) {
      throw new IllegalArgumentException("limit 必须在 1 到 1000 之间");
    }
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(ADVANCED_API_LIST_ORDER), request.toJson(), true);
      return WxCpTpAdvancedApiListOrderResult.fromJson(result);
    });
  }

  @Override
  public WxCpTpAdvancedApiCorpBuyInfoResult getAdvancedApiCorpBuyInfo(Integer advancedApiType, String customCorpId)
    throws WxErrorException {
    if (advancedApiType == null || (advancedApiType != 1 && advancedApiType != 2)
      || StringUtils.isBlank(customCorpId)) {
      throw new IllegalArgumentException("advancedApiType(1或2) 和 customCorpId 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("advanced_api_type", advancedApiType);
    body.addProperty("custom_corpid", customCorpId);
    return executeSensitive(() -> {
      String result = this.mainService.post(buildProviderUrl(ADVANCED_API_GET_CORP_BUY_INFO), body.toString(), true);
      return WxCpTpAdvancedApiCorpBuyInfoResult.fromJson(result);
    });
  }
}
