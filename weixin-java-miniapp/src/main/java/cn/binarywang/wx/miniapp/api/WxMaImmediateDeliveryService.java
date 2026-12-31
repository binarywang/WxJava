package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressUpdateFollowWaybillGoodsRequest;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.delivery.*;
import me.chanjar.weixin.common.error.WxErrorException;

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
public interface WxMaImmediateDeliveryService {

  /**
   * 拉取已绑定账号.
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/api-backend/open-api/immediate-delivery/by-business/immediateDelivery.getBindAccount.html
   * </pre>
   *
   * @return 响应
   * @throws WxErrorException 异常
   */
  BindAccountResponse getBindAccount() throws WxErrorException;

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
  AddOrderResponse addOrder(AddOrderRequest request) throws WxErrorException;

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
  GetOrderResponse getOrder(GetOrderRequest request) throws WxErrorException;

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
  CancelOrderResponse cancelOrder(CancelOrderRequest request) throws WxErrorException;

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
  AbnormalConfirmResponse abnormalConfirm(AbnormalConfirmRequest request) throws WxErrorException;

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
  MockUpdateOrderResponse mockUpdateOrder(MockUpdateOrderRequest request) throws WxErrorException;


  /**
   * 商户使用此接口向微信提供某交易单号对应的运单号。微信后台会跟踪运单的状态变化
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/express/express_search.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  TraceWaybillResponse traceWaybill(TraceWaybillRequest request) throws WxErrorException;


  /**
   * 商户在调用完trace_waybill接口后，可以使用本接口查询到对应运单的详情信息
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/express/express_search.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  QueryWaybillTraceResponse queryWaybillTrace(QueryWaybillTraceRequest request)
    throws WxErrorException;


  /**
   * 传运单接口 follow_waybill 订阅微信后台会跟踪运单的状态变化
   * <pre>
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/express/express_open_msg.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  FollowWaybillResponse followWaybill(FollowWaybillRequest request)
    throws WxErrorException;


  /**
   * 查运单接口 query_follow_trace
   *
   * <pre>
   * 商户在调用完trace_waybill接口后，可以使用本接口查询到对应运单的详情信息
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/express/express_open_msg.html
   * </pre>
   *
   * @param request request
   * @return 响应
   * @throws WxErrorException 异常
   */
  QueryFollowTraceResponse queryFollowTrace(QueryFollowTraceRequest request)
    throws WxErrorException ;

  /**
   * 获取运力id列表get_delivery_list
   *
   * <pre>
   * 商户使用此接口获取所有运力id的列表
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/express/business/express_search.html
   * </pre>
   *
   * @return 响应
   * @throws WxErrorException 异常
   */
  GetDeliveryListResponse getDeliveryList() throws WxErrorException;

  /**
   * 更新物流物品信息接口 update_waybill_goods
   *
   * <pre>
   * 更新物品信息
   * 文档地址：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/express/business/express_search.html
   * </pre>
   *
   * @return 响应
   * @throws WxErrorException 异常
   */
  WxMaBaseResponse updateWaybillGoods(UpdateWaybillGoodsRequest request) throws WxErrorException;

  /**
   * 更新物流消息组件展示的物品信息。
   *
   * @param request 查询 ID、用户 OpenID 和最新物品信息
   * @return 微信处理结果
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/express-msg/api_update_follow_waybill_goods.html">微信官方文档</a>
   */
  default WxMaBaseResponse updateFollowWaybillGoods(WxMaExpressUpdateFollowWaybillGoodsRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 updateFollowWaybillGoods");
  }

  /**
   * 第三方代商户发起开通即时配送权限。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_opendelivery.html">申请开通即时配送</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/open?access_token=ACCESS_TOKEN
   *
   * @return 运力返回的开通结果响应
   * @throws WxErrorException 微信接口调用失败
   */
  default OpenDeliveryResponse openDelivery() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 openDelivery");
  }

  /**
   * 第三方代商户发起绑定配送公司帐号的请求。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_bindlocalaccount.html">发起绑定请求</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/shop/add?access_token=ACCESS_TOKEN
   *
   * @param deliveryId 配送公司 ID
   * @return 运力返回的绑定结果响应
   * @throws WxErrorException 微信接口调用失败
   */
  default BindLocalAccountResponse bindLocalAccount(String deliveryId) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 bindLocalAccount");
  }

  /**
   * 模拟配送公司更新配送单状态（请求会转发到运力测试环境，目前支持顺丰同城和达达）。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_realmockupdateorder.html">模拟更新配送单状态</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/realmock_update_order?access_token=ACCESS_TOKEN
   *
   * @param request 模拟更新配送单状态请求参数
   * @return 运力返回的模拟更新结果响应
   * @throws WxErrorException 微信接口调用失败
   */
  default RealMockUpdateOrderResponse realMockUpdateOrder(RealMockUpdateOrderRequest request)
      throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 realMockUpdateOrder");
  }

  /**
   * 配送公司更新配送单状态。
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-provider/api_updateorder.html">更新配送单状态</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/delivery/update_order?access_token=ACCESS_TOKEN
   *
   * @param request 配送公司更新配送单状态请求参数
   * @return 运力返回的错误码及描述响应
   * @throws WxErrorException 微信接口调用失败
   */
  default DeliveryUpdateOrderResponse updateDeliveryOrder(DeliveryUpdateOrderRequest request)
      throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 updateDeliveryOrder");
  }

  /**
   * 获取已支持的配送公司列表.
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_getallimmedelivery.html">获取已支持的配送公司列表</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/delivery/getall?access_token=ACCESS_TOKEN
   *
   * @return 已支持的配送公司列表响应
   * @throws WxErrorException 微信接口调用失败
   */
  default GetAllImmeDeliveryResponse getAllImmeDelivery() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getAllImmeDelivery");
  }

  /**
   * 预下配送单接口.
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_preaddorder.html">预下配送单</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/order/pre_add?access_token=ACCESS_TOKEN
   *
   * @param request 预下配送单请求参数
   * @return 预估运费及配送公司接单信息响应
   * @throws WxErrorException 微信接口调用失败
   */
  default PreAddOrderResponse preAddOrder(AddOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 preAddOrder");
  }

  /**
   * 重新下单接口.
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_reorder.html">重新下单</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/order/readd?access_token=ACCESS_TOKEN
   *
   * @param request 重新下单请求参数
   * @return 响应
   * @throws WxErrorException 微信接口调用失败
   */
  default AddOrderResponse reOrder(AddOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 reOrder");
  }

  /**
   * 添加小费接口.
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_addtips.html">添加小费</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/order/addtips?access_token=ACCESS_TOKEN
   *
   * @param request 添加小费请求参数
   * @return 响应
   * @throws WxErrorException 微信接口调用失败
   */
  default AddTipResponse addTip(AddTipRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 addTip");
  }

  /**
   * 预取消配送单接口.
   *
   * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_precancelorder.html">预取消配送单</a>
   * <br>请求方式：POST https://api.weixin.qq.com/cgi-bin/express/local/business/order/precancel?access_token=ACCESS_TOKEN
   *
   * @param request 预取消配送单请求参数
   * @return 预计扣除违约金及说明响应
   * @throws WxErrorException 微信接口调用失败
   */
  default CancelOrderResponse preCancelOrder(CancelOrderRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 preCancelOrder");
  }
}
