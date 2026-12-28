package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleNotifyData;
import com.github.binarywang.wxpay.bean.businesscircle.PaidResult;
import com.github.binarywang.wxpay.bean.businesscircle.PointsAuthorization;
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

  BusinessCircleNotifyData parseNotifyData(String data, SignatureHeader header) throws WxPayException;

  PaidResult decryptPaidNotifyDataResource(BusinessCircleNotifyData data) throws WxPayException;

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
}
