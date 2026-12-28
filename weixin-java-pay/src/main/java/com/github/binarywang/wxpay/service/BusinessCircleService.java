package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleNotification;
import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleNotifyData;
import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleRefundEvent;
import com.github.binarywang.wxpay.bean.businesscircle.PaidResult;
import com.github.binarywang.wxpay.bean.businesscircle.ParkingStatusRequest;
import com.github.binarywang.wxpay.bean.businesscircle.PointsAuthorization;
import com.github.binarywang.wxpay.bean.businesscircle.PointsAuthorizationEvent;
import com.github.binarywang.wxpay.bean.businesscircle.PointsCommitResult;
import com.github.binarywang.wxpay.bean.businesscircle.PointsNotifyRequest;
import com.github.binarywang.wxpay.bean.businesscircle.RefundResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * <pre>
 * 微信支付智慧商圈API
 * </pre>
 *
 * @author thinsstar
 */
public interface BusinessCircleService {
  /**
   * 商圈会员积分同步（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534698">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012474133">服务商</a>）。
   * 统收商户积分必须提供门店名称，填写 AppID 时也须填写 OpenID。成功返回 HTTP 204。
   *
   * @param request 积分结果，服务商管理商圈时须指定 sub_mchid
   * @throws WxPayException 参数无效或同步失败
   * @throws UnsupportedOperationException 客户端不支持 APIv3
   */
  void notifyPoints(PointsNotifyRequest request) throws WxPayException;

  /**
   * 解析原始通知。仅在传入签名头时验签，接收微信支付回调应优先使用对应的验签解密方法。
   *
   * @param data 原始通知正文
   * @param header 微信支付签名头，传null时由调用方自行验签
   * @return 包含加密资源的通知
   * @throws WxPayException 验签失败
   */
  BusinessCircleNotifyData parseNotifyData(String data, SignatureHeader header) throws WxPayException;

  /**
   * 解密已验签的商圈通知资源，此方法不校验事件类型。
   *
   * @param data 调用方已验签的通知
   * @return 支付结果，接收回调推荐使用 parsePaymentNotification
   * @throws WxPayException 解密或解析失败
   */
  PaidResult decryptPaidNotifyDataResource(BusinessCircleNotifyData data) throws WxPayException;

  /**
   * 解密已验签的商圈通知资源，此方法不校验事件类型。
   *
   * @param data 调用方已验签的通知
   * @return 退款结果，金额仅支持 Integer 范围，完整金额请使用 parseRefundNotification
   * @throws WxPayException 解密或解析失败
   */
  RefundResult decryptRefundNotifyDataResource(BusinessCircleNotifyData data) throws WxPayException;

  /**
   * 商圈会员积分服务授权查询（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534848">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012474135">服务商</a>）。
   *
   * @param openId 会员授权时使用的OpenID
   * @param appId 授权小程序的AppID
   * @param subMchId 服务商须传商圈商户号，普通商户传null
   * @return 授权状态及可用的授权、取消时间
   * @throws WxPayException 参数无效或请求失败
   * @throws UnsupportedOperationException 当前实现不支持此操作
   */
  default PointsAuthorization queryAuthorization(
    String openId, String appId, String subMchId) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持商圈会员积分服务授权查询");
  }

  /**
   * 商圈会员待积分状态查询（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012534994">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012474129">服务商</a>）。
   * 会员须已授权积分服务，商圈应已接入快速积分插件2.4.0及以上版本。
   *
   * @param openId 会员的OpenID
   * @param appId 绑定品牌的下单AppID
   * @param brandId 品牌ID
   * @param subMchId 服务商须传子商户号，普通商户传null
   * @return 当日待积分状态，字段缺省时不代表已完成
   * @throws WxPayException 参数无效或请求失败
   * @throws UnsupportedOperationException 当前实现不支持此操作
   */
  default PointsCommitResult queryPointsCommitStatus(
    String openId, String appId, Long brandId, String subMchId) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持商圈会员待积分状态查询");
  }

  /**
   * 商圈会员停车状态同步（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012535502">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012474127">服务商</a>）。
   * 入场和离场分别同步，成功时微信支付返回 HTTP 204。
   *
   * @param request 停车状态，服务商须指定子商户号
   * @throws WxPayException 参数无效或请求失败
   * @throws UnsupportedOperationException 当前实现不支持此操作
   */
  default void syncParking(ParkingStatusRequest request) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持商圈会员停车状态同步");
  }

  /**
   * 商圈会员积分服务授权结果通知（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012285836">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012076406">服务商</a>）。
   * 按通知ID幂等处理。仅开卡时会员尚未授权积分服务。
   *
   * @param data 未经修改的原始通知正文
   * @param header 微信支付签名头，四项均必填
   * @return 已验签通知及会员开卡、授权类型
   * @throws WxPayException 验签、解密失败或通知不符合预期
   * @throws UnsupportedOperationException 当前实现不支持此操作
   */
  default BusinessCircleNotification<PointsAuthorizationEvent> parseAuthorizationNotification(
    String data, SignatureHeader header) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持商圈会员积分服务授权结果通知");
  }

  /**
   * 商圈会员场内支付结果通知（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012285856">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012076414">服务商</a>）。
   * 按通知ID幂等处理，核对订单和金额后同步积分结果。
   *
   * @param data 未经修改的原始通知正文
   * @param header 微信支付签名头，四项均必填
   * @return 通知及消费金额、订单号、可选的手动积分标记
   * @throws WxPayException 验签、解密失败或通知不符合预期
   * @throws UnsupportedOperationException 当前实现不支持此操作
   */
  default BusinessCircleNotification<PaidResult> parsePaymentNotification(
    String data, SignatureHeader header) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持商圈会员场内支付结果通知");
  }

  /**
   * 商圈会员场内退款结果通知（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012285869">商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012076419">服务商</a>）。
   * 按退款单号核对原订单和金额，避免重复扣减积分。
   *
   * @param data 未经修改的原始通知正文
   * @param header 微信支付签名头，四项均必填
   * @return 通知及退款数据，消费和退款金额以Long表示，单位为分
   * @throws WxPayException 验签、解密失败或通知不符合预期
   * @throws UnsupportedOperationException 当前实现不支持此操作
   */
  default BusinessCircleNotification<BusinessCircleRefundEvent> parseRefundNotification(
    String data, SignatureHeader header) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持商圈会员场内退款结果通知");
  }
}
