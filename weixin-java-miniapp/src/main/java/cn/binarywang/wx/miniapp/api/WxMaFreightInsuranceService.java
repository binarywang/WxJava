package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.freightinsurance.*;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序无忧退货服务。 */
public interface WxMaFreightInsuranceService {

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_open.html">开通无忧退货</a>。
   *
   * @return 开通无忧退货结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse open() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_query_open.html">查询开通状态</a>。
   *
   * @return 查询开通状态结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceQueryOpenResponse queryOpen() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_createorder.html">发货时投保</a>。
   *
   * @param request 发货时投保参数
   * @return 发货时投保结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceCreateOrderResponse createOrder(WxMaFreightInsuranceCreateOrderRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_claim.html">无忧退理赔</a>。
   *
   * @param request 无忧退理赔参数
   * @return 无忧退理赔结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceClaimResponse claim(WxMaFreightInsuranceClaimRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_createchargeid.html">申请充值订单号</a>。
   *
   * @param request 申请充值订单号参数
   * @return 申请充值订单号结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceCreateChargeIdResponse createChargeId(WxMaFreightInsuranceCreateChargeIdRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_applypay.html">申请支付</a>。
   *
   * @param request 申请支付参数
   * @return 申请支付结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceApplyPayResponse applyPay(WxMaFreightInsuranceApplyPayRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_getpayorderlist.html">拉取充值订单信息</a>。
   *
   * @param request 拉取充值订单信息参数
   * @return 拉取充值订单信息结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceGetPayOrderListResponse getPayOrderList(WxMaFreightInsuranceGetPayOrderListRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_refund.html">充值保费退款</a>。
   *
   * @return 充值保费退款结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse refundPremium() throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_getsummary.html">拉取理赔摘要</a>。
   *
   * @param request 拉取理赔摘要参数
   * @return 拉取理赔摘要结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceGetSummaryResponse getSummary(WxMaFreightInsuranceGetSummaryRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_getorderlist.html">拉取保单信息</a>。
   *
   * @param request 拉取保单信息参数
   * @return 拉取保单信息结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaFreightInsuranceGetOrderListResponse getOrderList(WxMaFreightInsuranceGetOrderListRequest request) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/weixin-express/freight/api_insurance_freight_update_notify_funds.html">设置保费告警余额</a>。
   *
   * @param request 设置保费告警余额参数
   * @return 设置保费告警余额结果
   * @throws WxErrorException 微信接口调用失败
   */
  WxMaBaseResponse updateNotifyFunds(WxMaFreightInsuranceUpdateNotifyFundsRequest request) throws WxErrorException;
}
