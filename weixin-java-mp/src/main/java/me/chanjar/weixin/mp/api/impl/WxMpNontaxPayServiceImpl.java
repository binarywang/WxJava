package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.http.ResponseHandler;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpNontaxPayService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxDownloadBillRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxFeeItem;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderListRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderListResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxGetOrderResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMicropayRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMicropayResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMockNotificationRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxMockQueryFeeRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxNotifyInconsistentOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxQueryFeeRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxQueryFeeResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxRefundRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxRefundResult;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxUnifiedOrderRequest;
import me.chanjar.weixin.mp.bean.nontax.WxMpNontaxUnifiedOrderResult;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;
import me.chanjar.weixin.mp.util.requestexecuter.nontax.NontaxDownloadBillRequestExecutor;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.List;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.NontaxPay.*;

/**
 * 微信非税缴费接口实现类.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMpNontaxPayServiceImpl implements WxMpNontaxPayService {
  private final WxMpService wxMpService;

  @Override
  public WxMpNontaxQueryFeeResult queryFee(WxMpNontaxQueryFeeRequest request) throws WxErrorException {
    if (request == null || request.getServiceId() == null
      || StringUtils.isBlank(request.getPaymentNoticeNo())
      || StringUtils.isBlank(request.getDepartmentCode())
      || StringUtils.isBlank(request.getRegionCode())) {
      throw new IllegalArgumentException("service_id、缴费通知书编号、执收单位编码和行政区划代码不能为空");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    return doSensitivePost(QUERY_FEE, payload, WxMpNontaxQueryFeeResult.class);
  }

  @Override
  public WxMpNontaxUnifiedOrderResult unifiedOrder(WxMpNontaxUnifiedOrderRequest request) throws WxErrorException {
    if (request == null
      || StringUtils.isBlank(request.getDesc())
      || request.getFee() == null || request.getFee() < 0
      || StringUtils.isBlank(request.getIp())
      || StringUtils.isBlank(request.getDepartmentCode())
      || StringUtils.isBlank(request.getDepartmentName())
      || StringUtils.isBlank(request.getRegionCode())
      || request.getPaymentNoticeCreateTime() == null || request.getPaymentNoticeCreateTime() < 0
      || StringUtils.isBlank(request.getScene())) {
      throw new IllegalArgumentException(
        "描述、非负总金额、用户端IP、执收单位编码/名称、行政区划代码、缴款通知书创建时间和场景不能为空");
    }
    if (StringUtils.isBlank(request.getOrderNo()) && StringUtils.isBlank(request.getPaymentNoticeNo())) {
      throw new IllegalArgumentException("订单号(order_no)和缴费通知书编号(payment_notice_no)必须二选一");
    }
    if (!"MWEB".equals(request.getTradeType()) && StringUtils.isBlank(request.getOpenid())) {
      throw new IllegalArgumentException("非 MWEB 交易类型时 openid 不能为空");
    }
    if (!"miniprogram".equals(request.getScene()) && StringUtils.isBlank(request.getReturnUrl())) {
      throw new IllegalArgumentException("非小程序下单时 return_url 不能为空");
    }
    validateItems(request.getItems());

    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    return doSensitivePost(UNIFIED_ORDER, payload, WxMpNontaxUnifiedOrderResult.class);
  }

  @Override
  public String downloadBill(WxMpNontaxDownloadBillRequest request) throws WxErrorException {
    if (request == null
      || StringUtils.isBlank(request.getMchId())
      || StringUtils.isBlank(request.getBillDate())
      || !request.getBillDate().trim().matches("\\d{8}")) {
      throw new IllegalArgumentException("商户号和 YYYYMMDD 格式的对账单日期不能为空");
    }
    String billType = request.getBillType();
    if (StringUtils.isNotBlank(billType)
      && !"ALL".equals(billType)
      && !"SUCCESS".equals(billType)
      && !"REFUND".equals(billType)) {
      throw new IllegalArgumentException("bill_type 仅支持 ALL、SUCCESS 或 REFUND");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    String payloadJson = payload.toString();
    try {
      RequestHttp<?, ?> requestHttp = this.wxMpService.getRequestHttp();
      RequestExecutor<String, String> executor = (requestHttp != null && requestHttp.getRequestType() != null)
        ? NontaxDownloadBillRequestExecutor.create(requestHttp)
        : new NontaxDownloadBillFallbackExecutor();
      return this.wxMpService.execute(executor, DOWNLOAD_BILL, payloadJson);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public void notifyInconsistentOrder(WxMpNontaxNotifyInconsistentOrderRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())) {
      throw new IllegalArgumentException("order_id 不能为空");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    doSensitivePost(NOTIFY_INCONSISTENT_ORDER, payload, null);
  }

  @Override
  public void mockNotification(WxMpNontaxMockNotificationRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getUrl())) {
      throw new IllegalArgumentException("接收通知的 url 不能为空");
    }
    Integer version = request.getVersion() != null ? request.getVersion() : 1;
    if (version < 1) {
      throw new IllegalArgumentException("协议版本号必须大于等于 1");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    payload.addProperty("version", version);
    doSensitivePost(MOCK_NOTIFICATION, payload, null);
  }

  @Override
  public void mockQueryFee(WxMpNontaxMockQueryFeeRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getUrl())) {
      throw new IllegalArgumentException("接收通知的 url 不能为空");
    }
    Integer version = request.getVersion() != null ? request.getVersion() : 1;
    if (version < 1) {
      throw new IllegalArgumentException("协议版本号必须大于等于 1");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    payload.addProperty("version", version);
    doSensitivePost(MOCK_QUERY_FEE, payload, null);
  }

  @Override
  public WxMpNontaxMicropayResult micropay(WxMpNontaxMicropayRequest request) throws WxErrorException {
    if (request == null
      || StringUtils.isBlank(request.getDesc())
      || request.getFee() == null || request.getFee() < 0
      || request.getPaymentNoticeCreateTime() == null || request.getPaymentNoticeCreateTime() < 0
      || StringUtils.isBlank(request.getDepartmentCode())
      || StringUtils.isBlank(request.getDepartmentName())
      || StringUtils.isBlank(request.getRegionCode())
      || StringUtils.isBlank(request.getAuthCode())) {
      throw new IllegalArgumentException(
        "描述、非负总金额、缴款通知书创建时间、执收单位编码/名称、行政区划代码和扫码支付授权码不能为空");
    }
    if (StringUtils.isBlank(request.getPaymentNoticeNo()) && StringUtils.isBlank(request.getOrderNo())) {
      throw new IllegalArgumentException("缴费通知书编号(payment_notice_no)和订单号(order_no)必须二选一");
    }
    validateItems(request.getItems());

    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    return doSensitivePost(MICROPAY, payload, WxMpNontaxMicropayResult.class);
  }

  @Override
  public WxMpNontaxGetOrderListResult getOrderList(WxMpNontaxGetOrderListRequest request) throws WxErrorException {
    if (request == null
      || StringUtils.isBlank(request.getRegionCode())
      || StringUtils.isBlank(request.getDepartmentCode())) {
      throw new IllegalArgumentException("行政区划代码和执收单位编码不能为空");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    return doSensitivePost(GET_ORDER_LIST, payload, WxMpNontaxGetOrderListResult.class);
  }

  @Override
  public WxMpNontaxRefundResult refund(WxMpNontaxRefundRequest request) throws WxErrorException {
    if (request == null
      || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getReason())) {
      throw new IllegalArgumentException("订单号和退款原因不能为空");
    }
    boolean hasRefundFee = request.getRefundFee() != null;
    boolean hasRefundOutId = StringUtils.isNotBlank(request.getRefundOutId());
    if (hasRefundFee != hasRefundOutId) {
      throw new IllegalArgumentException("部分退款时 refund_fee 和 refund_out_id 必须同时提供");
    }
    if (hasRefundFee && request.getRefundFee() <= 0) {
      throw new IllegalArgumentException("部分退款金额必须大于 0");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    return doSensitivePost(REFUND, payload, WxMpNontaxRefundResult.class);
  }

  @Override
  public WxMpNontaxGetOrderResult getOrder(WxMpNontaxGetOrderRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())) {
      throw new IllegalArgumentException("order_id 不能为空");
    }
    JsonObject payload = buildPayloadWithAppid(request, request.getAppid());
    return doSensitivePost(GET_ORDER, payload, WxMpNontaxGetOrderResult.class);
  }

  private void validateItems(List<WxMpNontaxFeeItem> items) {
    if (items == null || items.isEmpty()) {
      throw new IllegalArgumentException("缴费子项目列表 items 不能为空");
    }
    for (WxMpNontaxFeeItem item : items) {
      if (item == null
        || item.getNo() == null
        || StringUtils.isBlank(item.getItemId())
        || StringUtils.isBlank(item.getItemName())
        || item.getFee() == null || item.getFee() < 0) {
        throw new IllegalArgumentException("缴费子项目的项目号、项目编码、项目名称和非负金额不能为空");
      }
      if ((item.getOverdue() != null && item.getOverdue() < 0)
        || (item.getPenalty() != null && item.getPenalty() < 0)) {
        throw new IllegalArgumentException("滞纳金和加罚金额不能为负数");
      }
    }
  }

  private JsonObject buildPayloadWithAppid(Object request, String explicitAppid) {
    String appid = resolveAppid(explicitAppid);
    JsonObject payload = WxMpGsonBuilder.create().toJsonTree(request).getAsJsonObject();
    payload.addProperty("appid", appid);
    return payload;
  }

  private String resolveAppid(String explicitAppid) {
    if (StringUtils.isNotBlank(explicitAppid)) {
      return explicitAppid;
    }
    if (this.wxMpService.getWxMpConfigStorage() != null
      && StringUtils.isNotBlank(this.wxMpService.getWxMpConfigStorage().getAppId())) {
      return this.wxMpService.getWxMpConfigStorage().getAppId();
    }
    throw new IllegalArgumentException("appid 不能为空");
  }

  private <T> T doSensitivePost(WxMpApiUrl url, JsonObject payload, Class<T> resultClass) throws WxErrorException {
    try {
      String responseText = this.wxMpService.post(url, payload.toString());
      if (resultClass == null) {
        return null;
      }
      return WxMpGsonBuilder.create().fromJson(responseText, resultClass);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private static final class NontaxDownloadBillFallbackExecutor implements RequestExecutor<String, String> {
    @Override
    public String execute(String uri, String data, WxType wxType) throws WxErrorException, IOException {
      throw new IllegalStateException("未配置可用的 HTTP 请求客户端(RequestHttp)");
    }

    @Override
    public void execute(String uri, String data, ResponseHandler<String> handler, WxType wxType)
      throws WxErrorException, IOException {
      handler.handle(this.execute(uri, data, wxType));
    }
  }
}
