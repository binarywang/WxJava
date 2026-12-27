package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.shop.request.shipping.*;
import cn.binarywang.wx.miniapp.bean.shop.response.*;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * @author xzh
 * created on  2023/5/17 16:49
 */
public interface WxMaOrderShippingService {
  /**
   * 查询小程序是否已开通发货信息管理服务
   *
   * @param appId 待查询小程序的 appid，非服务商调用时仅能查询本账号
   * @return WxMaOrderShippingInfoBaseResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingIsTradeManagedResponse isTradeManaged(String appId)
    throws WxErrorException;

  /**
   * 发货信息录入接口
   *
   * @param request 请求
   * @return WxMaOrderShippingInfoBaseResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoBaseResponse upload(WxMaOrderShippingInfoUploadRequest request)
    throws WxErrorException;


  /**
   * 发货信息合单录入接口
   *
   * @param request 请求
   * @return WxMaOrderShippingInfoBaseResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoBaseResponse upload(WxMaOrderCombinedShippingInfoUploadRequest request)
    throws WxErrorException;

  /**
   * 查询订单发货状态
   * 你可以通过交易单号或商户号+商户单号来查询该支付单的发货状态。
   *
   * @param request 请求
   * @return WxMaOrderShippingInfoGetResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoGetResponse get(WxMaOrderShippingInfoGetRequest request)
    throws WxErrorException;

  /**
   * 查询订单列表
   * 你可以通过支付时间、支付者openid或订单状态来查询订单列表。
   *
   * @param request 请求
   * @return WxMaOrderShippingInfoGetListResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoGetListResponse getList(WxMaOrderShippingInfoGetListRequest request)
    throws WxErrorException;

  /**
   * 确认收货提醒接口
   * 如你已经从你的快递物流服务方获知到用户已经签收相关商品，可以通过该接口提醒用户及时确认收货，以提高资金结算效率，每个订单仅可调用一次。
   *
   * @param request 请求
   * @return WxMaOrderShippingInfoBaseResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoBaseResponse notifyConfirmReceive(WxMaOrderShippingInfoNotifyConfirmRequest request)
    throws WxErrorException;

  /**
   * 消息跳转路径设置接口
   * 如你已经在小程序内接入平台提供的确认收货组件，可以通过该接口设置发货消息及确认收货消息的跳转动作，用户点击发货消息时会直接进入你的小程序订单列表页面或详情页面进行确认收货，进一步优化用户体验。
   *
   * @param path 商户自定义跳转路径
   * @return WxMaOrderShippingInfoBaseResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoBaseResponse setMsgJumpPath(String path)
    throws WxErrorException;

  /**
   * 查询小程序是否已完成交易结算管理确认
   *
   * @param appId 待查询小程序的 appid，非服务商调用时仅能查询本账号
   * @return WxMaOrderShippingITMCCompletedResult
   * @throws WxErrorException e
   */
  WxMaOrderShippingITMCCompletedResult isTradeManagementConfirmationCompleted(String appId)
    throws WxErrorException;

  /**
   * 特殊发货报备
   * @param orderId  需要特殊发货报备的订单号，可传入微信支付单号或商户单号
   * @param type 特殊发货报备类型，1为预售商品订单，2为测试订单
   * @param delayTo 预计发货时间的unix时间戳，type为1时必填，type为2可省略
   * @return WxMaOrderShippingInfoBaseResponse
   * @throws WxErrorException e
   */
  WxMaOrderShippingInfoBaseResponse opSpecialOrder(String orderId, Integer type, Long delayTo)
    throws WxErrorException;

  /**
   * 申请小程序品牌。
   *
   * @param application 申请类型及适用的审核资料
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/order_shipping/api_famousbrandapply.html">微信官方文档</a>
   */
  default WxMaBaseResponse applyFamousBrand(WxMaFamousBrandApplication application) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 applyFamousBrand");
  }

  /**
   * 查询品牌申请及审核进度。
   *
   * @return 申请及审核状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/order_shipping/api_getfamousbrandapplystatus.html">微信官方文档</a>
   */
  default WxMaFamousBrandStatusResponse getFamousBrandApplyStatus() throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 getFamousBrandApplyStatus");
  }

  /**
   * 申请变更小程序交易类型。微信限制每个账号只能申请一次。
   *
   * @param request 目标交易类型、证明材料及理由
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此能力时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/order_shipping/api_setwxatradetypecgi.html">微信官方文档</a>
   */
  default WxMaBaseResponse applyTradeTypeChange(WxMaTradeTypeApplication request) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 applyTradeTypeChange");
  }
}
