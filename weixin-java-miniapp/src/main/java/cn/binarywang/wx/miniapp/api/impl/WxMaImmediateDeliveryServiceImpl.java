package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressUpdateFollowWaybillGoodsRequest;
import cn.binarywang.wx.miniapp.api.WxMaImmediateDeliveryService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.delivery.*;
import cn.binarywang.wx.miniapp.bean.delivery.base.WxMaDeliveryBaseRequest;
import cn.binarywang.wx.miniapp.bean.delivery.base.WxMaDeliveryBaseResponse;
import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.InstantDelivery;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.InstantDelivery.*;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.InstantDelivery.UPDATE_FOLLOW_WAYBILL_GOODS_URL;
import static me.chanjar.weixin.common.api.WxConsts.ERR_CODE;

/**
 * 微信小程序即时配送服务.
 * <pre>
 *     文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/immediate-delivery/overview.html
 * </pre>
 *
 * @author Luo
 * @version 1.0
 * created on  2021-10-13 16:40
 */
@RequiredArgsConstructor
public class WxMaImmediateDeliveryServiceImpl implements WxMaImmediateDeliveryService {

  /**
   * 顺丰同城响应码.
   */
  public static final String SF_ERR_CODE = "resultcode";

  /**
   * 顺丰同城响应说明.
   */
  public static final String SF_ERR_MSG = "resultmsg";

  /**
   * 成功响应状态码.
   */
  public static final int SUCCESS_CODE = 0;

  private final WxMaService wxMaService;

  /**
   * 拉取已绑定账号.
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.getBindAccount.html
   * </pre>
   *
   * @return 响应
   * @throws WxErrorException 异常
   */
  @Override
  public BindAccountResponse getBindAccount() throws WxErrorException {
    try {
      return this.parse(this.wxMaService.post(InstantDelivery.GET_BIND_ACCOUNT, "{}"),
        BindAccountResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  /**
   * 下配送单接口.
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.addOrder.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  @Override
  public AddOrderResponse addOrder(final AddOrderRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.PlaceAnOrder.ADD_ORDER, request, AddOrderResponse.class);
  }

  @Override
  public PreAddOrderResponse preAddOrder(final AddOrderRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.PlaceAnOrder.PRE_ADD_ORDER, request, PreAddOrderResponse.class);
  }

  @Override
  public AddOrderResponse reOrder(final AddOrderRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.PlaceAnOrder.RE_ORDER, request, AddOrderResponse.class);
  }

  @Override
  public AddTipResponse addTip(final AddTipRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.PlaceAnOrder.ADD_TIP, request, AddTipResponse.class);
  }

  @Override
  public GetAllImmeDeliveryResponse getAllImmeDelivery() throws WxErrorException {
    try {
      return this.parse(
        this.wxMaService.post(InstantDelivery.PlaceAnOrder.GET_ALL_IMME_DELIVERY, "{}"),
        GetAllImmeDeliveryResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  /**
   * 拉取配送单信息.
   * <pre>
   * 商家可使用本接口查询某一配送单的配送状态，便于商家掌握配送情况。
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.getOrder.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  @Override
  public GetOrderResponse getOrder(final GetOrderRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.GET_ORDER, request, GetOrderResponse.class);
  }

  /**
   * 取消配送单接口.
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.cancelOrder.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  @Override
  public CancelOrderResponse cancelOrder(final CancelOrderRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.Cancel.CANCEL_ORDER, request, CancelOrderResponse.class);
  }

  @Override
  public CancelOrderResponse preCancelOrder(final CancelOrderRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.Cancel.PRE_CANCEL_ORDER, request, CancelOrderResponse.class);
  }

  /**
   * 异常件退回商家商家确认收货接口.
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.abnormalConfirm.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  @Override
  public AbnormalConfirmResponse abnormalConfirm(final AbnormalConfirmRequest request) throws WxErrorException {
    return executeSignedDeliveryPost(InstantDelivery.Cancel.ABNORMAL_CONFIRM, request, AbnormalConfirmResponse.class);
  }

  /**
   * 模拟配送公司更新配送单状态, 该接口只用于沙盒环境，即订单并没有真实流转到运力方.
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.mockUpdateOrder.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  @Override
  public MockUpdateOrderResponse mockUpdateOrder(final MockUpdateOrderRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      return this.parse(this.wxMaService.post(InstantDelivery.MOCK_UPDATE_ORDER, request),
        MockUpdateOrderResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public TraceWaybillResponse traceWaybill(
    TraceWaybillRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(InstantDelivery.TRACE_WAYBILL_URL, request);
      TraceWaybillResponse response = TraceWaybillResponse.fromJson(responseContent);
      if (response.getErrcode() != null && response.getErrcode() == -1) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public QueryWaybillTraceResponse queryWaybillTrace(
    QueryWaybillTraceRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(InstantDelivery.QUERY_WAYBILL_TRACE_URL, request);
      QueryWaybillTraceResponse response = QueryWaybillTraceResponse.fromJson(responseContent);
      if (response.getErrcode() != null && response.getErrcode() == -1) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public FollowWaybillResponse followWaybill(
    FollowWaybillRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(InstantDelivery.FOLLOW_WAYBILL_URL, request);
      FollowWaybillResponse response = FollowWaybillResponse.fromJson(responseContent);
      if (response.getErrcode() != null && response.getErrcode() == -1) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public QueryFollowTraceResponse queryFollowTrace(
    QueryFollowTraceRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(InstantDelivery.QUERY_FOLLOW_TRACE_URL, request);
      QueryFollowTraceResponse response = QueryFollowTraceResponse.fromJson(responseContent);
      if (response.getErrcode() != null && response.getErrcode() == -1) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public GetDeliveryListResponse getDeliveryList() throws WxErrorException {
    try {
      String responseContent = this.wxMaService.post(InstantDelivery.GET_DELIVERY_LIST_URL, "{}");
      GetDeliveryListResponse response = GetDeliveryListResponse.fromJson(responseContent);
      if (response.getErrcode() != null && response.getErrcode() == -1) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxMaBaseResponse updateWaybillGoods(UpdateWaybillGoodsRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      String responseContent = this.wxMaService.post(InstantDelivery.UPDATE_WAYBILL_GOODS_URL, request);
      WxMaBaseResponse response = WxMaGsonBuilder.create().fromJson(responseContent, WxMaBaseResponse.class);
      if (response.getErrcode() != null && response.getErrcode() == -1) {
        throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
      }
      return response;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private <T extends WxMaDeliveryBaseResponse> T executeSignedDeliveryPost(
    final String url, final WxMaDeliveryBaseRequest request, final Class<T> valueType) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      request.getDeliverySign();
      return this.parse(this.wxMaService.post(url, request), valueType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  /**
   * 解析响应.
   *
   * @param responseContent 响应内容
   * @param valueType       类型
   * @param <T>             类型
   * @return 结果
   * @throws WxErrorException 异常
   */
  private <T extends WxMaDeliveryBaseResponse> T parse(final String responseContent, final Class<T> valueType) throws WxErrorException {
    if (StringUtils.isBlank(responseContent)) {
      throw new WxErrorException("the responseContent cannot be empty");
    }
    // 解析成Json对象
    JsonObject jsonObject = GsonParser.parse(responseContent);
    // 是否为微信错误响应 当 errcode==0 或者 不存在 还需要看 运力方 resultcode 状态码
    JsonElement element = jsonObject.get(ERR_CODE);
    // 正常响应下不会有该字段返回
    if (!ObjectUtils.isEmpty(element) && SUCCESS_CODE != element.getAsInt()) {
      throw new WxErrorException(WxError.fromJson(responseContent, WxType.MiniApp));
    }
    // 是否为运力方错误响应
    JsonElement delivery = jsonObject.get(SF_ERR_CODE);
    if (!ObjectUtils.isEmpty(delivery) && SUCCESS_CODE != delivery.getAsInt()) {
      JsonElement msgElement = jsonObject.get(SF_ERR_MSG);
      String msg = msgElement != null && !msgElement.isJsonNull()
        ? msgElement.getAsString()
        : "delivery error: " + delivery.getAsInt();
      throw new WxErrorException(msg);
    }
    // 解析成对应响应对象
    return WxMaDeliveryBaseResponse.fromJson(responseContent, valueType);
  }

  @Override
  public WxMaBaseResponse updateFollowWaybillGoods(WxMaExpressUpdateFollowWaybillGoodsRequest request) throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    return WxMaExpressApi.post(this.wxMaService, UPDATE_FOLLOW_WAYBILL_GOODS_URL, request, WxMaBaseResponse.class);
  }

  @Override
  public OpenDeliveryResponse openDelivery() throws WxErrorException {
    return this.parse(
      this.wxMaService.post(InstantDelivery.OPEN_DELIVERY, "{}"), OpenDeliveryResponse.class);
  }

  @Override
  public BindLocalAccountResponse bindLocalAccount(String deliveryId) throws WxErrorException {
    if (StringUtils.isBlank(deliveryId)) {
      throw new WxErrorException("deliveryId cannot be blank");
    }
    JsonObject body = new JsonObject();
    body.addProperty("delivery_id", deliveryId);
    return this.parse(
      this.wxMaService.post(InstantDelivery.BIND_LOCAL_ACCOUNT, body.toString()),
      BindLocalAccountResponse.class);
  }

  @Override
  public RealMockUpdateOrderResponse realMockUpdateOrder(RealMockUpdateOrderRequest request)
      throws WxErrorException {
    if (request == null) {
      throw new WxErrorException("request cannot be null");
    }
    try {
      return this.parse(
        this.wxMaService.post(InstantDelivery.REAL_MOCK_UPDATE_ORDER, request),
        RealMockUpdateOrderResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public DeliveryUpdateOrderResponse updateDeliveryOrder(DeliveryUpdateOrderRequest request)
      throws WxErrorException {
    try {
      return this.parse(
          this.wxMaService.post(InstantDelivery.DELIVERY_UPDATE_ORDER, request),
          DeliveryUpdateOrderResponse.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
