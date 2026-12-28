package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.businesscircle.BusinessCircleNotifyData;
import com.github.binarywang.wxpay.bean.businesscircle.PaidResult;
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
}
