package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractNotifyResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusContractResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderNotifyResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderQueryResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusOrderResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusPreSignResult;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractRequest;
import com.github.binarywang.wxpay.bean.mobileplus.MobilePlusTerminateContractResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付高速手机+免密支付 API.
 * <p>
 * 官方文档目录：<a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039012">高速手机+免密支付</a>
 * </p>
 */
public interface MobilePlusService {

  /**
   * <pre>
   * 手机+预签约 API
   * 获取预签约码，用于商户小程序/App跳转微信官方签约页面。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039012">手机+预签约</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mobileplus/contract/presign
   * </pre>
   *
   * @param request 预签约请求参数
   * @return 预签约应答结果（含 pre_sign_token）
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  MobilePlusPreSignResult preSign(MobilePlusPreSignRequest request) throws WxPayException;

  /**
   * <pre>
   * 通过签约协议号查询签约 API
   * 根据微信支付生成的签约协议号及用户 OpenID 查询签约状态与绑定车牌信息。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039016">通过签约协议号查询签约</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mobileplus/contract/querycontractbycontractno
   * </pre>
   *
   * @param openid     用户在商户AppID下的唯一标识，必填，长度不超过128
   * @param contractNo 签约协议号，必填，长度不超过32
   * @return 签约详情
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  MobilePlusContractResult queryContractByContractNo(String openid, String contractNo) throws WxPayException;

  /**
   * <pre>
   * 通过商户侧签约号查询签约 API
   * 根据商户侧签约号、签约方案ID及用户 OpenID 查询签约状态与绑定车牌信息。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039034">通过商户侧签约号查询签约</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mobileplus/contract/querycontractbyoutcontractno
   * </pre>
   *
   * @param openid        用户在商户AppID下的唯一标识，必填，长度不超过128
   * @param planId        签约方案ID，必填，长度不超过32
   * @param outContractNo 商户侧签约号，必填，长度不超过64
   * @return 签约详情
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  MobilePlusContractResult queryContractByOutContractNo(String openid, String planId, String outContractNo)
    throws WxPayException;

  /**
   * <pre>
   * 申请解约 API
   * 商户主动发起解约高速手机+免密代扣协议。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039052">申请解约</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mobileplus/contract/terminatecontract
   * </pre>
   *
   * @param request 申请解约请求参数
   * @return 申请解约应答结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  MobilePlusTerminateContractResult terminateContract(MobilePlusTerminateContractRequest request)
    throws WxPayException;

  /**
   * <pre>
   * 手机+申请扣款 API
   * 车辆通行出站后，商户依据签约协议号发起免密委托代扣。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070039068">手机+申请扣款</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mobileplus/orders
   * </pre>
   *
   * @param request 申请扣款请求参数
   * @return 申请扣款应答结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  MobilePlusOrderResult createOrder(MobilePlusOrderRequest request) throws WxPayException;

  /**
   * <pre>
   * 通过商户订单号查询订单 API
   * 根据商户订单号查询高速手机+代扣订单支付状态与场景详情。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070042584">通过商户订单号查询订单</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mobileplus/orders/out-trade-no/{out_trade_no}
   * </pre>
   *
   * @param outTradeNo 商户订单号，必填，长度不超过32
   * @return 订单详情
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  MobilePlusOrderQueryResult queryOrderByOutTradeNo(String outTradeNo) throws WxPayException;

  /**
   * <pre>
   * 解析高速手机+免密支付签解约回调通知（ENTRUST.SIGN / ENTRUST.TERMINATE）
   * 完成请求头签名校验并使用 APIv3 密钥解密回调业务数据。
   * 文档详见:
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070042543">直连商户签解约通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4070042606">服务商签解约通知</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的签解约回调结果
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default MobilePlusContractNotifyResult parseContractNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析高速手机+免密支付签解约通知");
  }

  /**
   * <pre>
   * 解析高速手机+免密支付结果回调通知（TRANSACTION.INDUSTRY_SUCCESS / TRANSACTION.INDUSTRY_FAILED）
   * 完成请求头签名校验并使用 APIv3 密钥解密回调业务数据。
   * 文档详见:
   * <a href="https://pay.weixin.qq.com/doc/v3/merchant/4070042569">直连商户支付结果通知</a>、
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4070042615">服务商支付结果通知</a>
   * </pre>
   *
   * @param notifyData 回调通知报文体（JSON）
   * @param header     微信支付回调请求头（可选；传入时强制校验签名）
   * @return 解析并解密后的支付结果回调数据
   * @throws WxPayException 签名校验或解密失败时抛出
   * @throws UnsupportedOperationException 当前实现未覆写该方法时抛出
   */
  default MobilePlusOrderNotifyResult parseOrderNotifyResult(String notifyData, SignatureHeader header)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持解析高速手机+免密支付结果通知");
  }
}
