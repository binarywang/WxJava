package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.fundstooversea.AvailableAbroadAmountResult;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaBillDownloadUrlResult;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaOrderRequest;
import com.github.binarywang.wxpay.bean.fundstooversea.FundsToOverseaOrderResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 微信支付平台收付通 - 跨境付款 API.
 * <p>
 * 官方文档目录：<a href="https://pay.weixin.qq.com/doc/v3/partner/4012476109">跨境付款</a>
 * </p>
 */
public interface FundsToOverseaService {

  /**
   * <pre>
   * 查询订单剩余可出境余额 API
   * 针对多次请求出境的场景，查询订单当前剩余可出境人民币金额（单位：分）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476109">查询订单剩余可出境余额</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/funds-to-oversea/transactions/{transaction_id}/available_abroad_amounts
   * </pre>
   *
   * @param transactionId 微信支付订单号，必填，长度不超过32
   * @param subMchid      二级商户号，必填，长度不超过32
   * @return 订单剩余可出境余额信息
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  AvailableAbroadAmountResult getAvailableAbroadAmount(String transactionId, String subMchid) throws WxPayException;

  /**
   * <pre>
   * 申请资金出境 API
   * 商户发起资金出境请求，接口请求成功仅代表受理成功，需通过查询接口获取最终业务执行结果。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476113">申请资金出境</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/funds-to-oversea/orders
   * </pre>
   *
   * @param request 申请资金出境请求参数
   * @return 资金出境受理结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  FundsToOverseaOrderResult createOrder(FundsToOverseaOrderRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询出境结果 API
   * 根据微信支付单号+商户出境单号，查询出境结果，出境失败会返回错误码。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476127">查询出境结果</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/funds-to-oversea/orders/{out_order_id}
   * </pre>
   *
   * @param outOrderId    商户出境单号，必填，长度不超过64
   * @param subMchid      二级商户号，必填，长度不超过64
   * @param transactionId 微信支付订单号，必填，长度不超过64
   * @return 资金出境结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  FundsToOverseaOrderResult queryOrder(String outOrderId, String subMchid, String transactionId) throws WxPayException;

  /**
   * <pre>
   * 获取购付汇账单文件下载链接 API
   * 获取指定账单日期的购付汇账单文件下载地址（可通过 {@link WxPayService#downloadV3(String)} 下载数据流）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476132">获取购付汇账单文件下载链接</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/funds-to-oversea/bill-download-url
   * </pre>
   *
   * @param billDate 账单日期，必填，格式 YYYY-MM-DD，长度不超过10
   * @param subMchid 二级/子商户号，选填，长度不超过20；不填则默认返回服务商下的账单数据
   * @return 账单文件下载链接及哈希校验信息
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  FundsToOverseaBillDownloadUrlResult getBillDownloadUrl(String billDate, String subMchid) throws WxPayException;
}
