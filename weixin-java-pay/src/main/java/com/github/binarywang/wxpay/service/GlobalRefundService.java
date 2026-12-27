package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalRefundBalance;
import com.github.binarywang.wxpay.bean.global.GlobalRefundNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalRefundPage;
import com.github.binarywang.wxpay.bean.global.GlobalRefundRequest;
import com.github.binarywang.wxpay.bean.global.GlobalRefundResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 境外交易退款。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalRefundService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354681">申请退款</a>。
   * 同一笔退款重试应使用原商户退款单号。普通订单的 source 与分账订单的 amount.from 不能同时指定。
   *
   * @param request 原订单、唯一商户退款单号、金额及可选出资信息
   * @return 退款受理信息，退款最终状态以退款查询或通知为准
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundResult refund(GlobalRefundRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354684">按退款单号查询退款</a>。
   * 商户号或机构商户号取当前配置。
   *
   * @param refundId 微信支付退款单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @return 退款状态、金额与资金来源
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundResult queryRefund(String refundId, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354684">按商户退款单号查询退款</a>。
   * 商户号或机构商户号取当前配置。
   *
   * @param outRefundNo 商户系统内唯一的退款单号，传入原值，无需预先编码
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @return 退款状态、金额与资金来源
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundResult queryRefundByOutRefundNo(String outRefundNo, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354686">查询订单的所有退款</a>。
   * 商户号或机构商户号取当前配置。
   *
   * @param transactionId 微信支付订单号，与商户订单号二选一
   * @param outTradeNo 商户订单号，与微信支付订单号二选一
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @param offset 起始位置，从 0 开始
   * @param count 每页笔数，最大 20
   * @return 原订单信息、退款总笔数和本页退款列表
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundPage queryRefunds(
    String transactionId, String outTradeNo, String subMchId, int offset, int count)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013988467">退款通知</a>。
   * 验签并解密后，请核对原订单、退款单号、币种及金额。
   * 请按通知 ID 和业务状态幂等处理，重复通知不得重复入账。
   *
   * @param notifyData 未经修改的 HTTP 请求体
   * @param header 微信支付签名头，必填
   * @return 包含通知 ID、事件类型和已解密业务数据的通知
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundNotifyResult parseRefundNotify(String notifyData, SignatureHeader header)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013068934">查询自身充值退款余额</a>。
   *
   * @return 商户或机构自身的外币余额和币种
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundBalance queryRechargeBalance() throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013068934">查询特约商户充值退款余额</a>。
   *
   * @param subMchId 特约商户号，普通服务商代查时必填
   * @return 特约商户的充值退款余额和币种
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalRefundBalance querySubMerchantRechargeBalance(String subMchId) throws WxPayException;
}
