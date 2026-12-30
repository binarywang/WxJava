package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.ecommerce.*;
import com.github.binarywang.wxpay.bean.ecommerce.enums.FundBillTypeEnum;
import com.github.binarywang.wxpay.bean.ecommerce.enums.SpAccountTypeEnum;
import com.github.binarywang.wxpay.bean.notify.CombineNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.notify.WxPayPartnerNotifyV3Result;
import com.github.binarywang.wxpay.bean.request.*;
import com.github.binarywang.wxpay.bean.result.CombineQueryResult;
import com.github.binarywang.wxpay.bean.result.CombineTransactionsResult;
import com.github.binarywang.wxpay.bean.result.WxPayPartnerOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * <pre>
 *  电商收付通相关服务类.
 *  <a href="https://pay.weixin.qq.com/doc/v3/partner/4012086891">产品介绍</a>
 * </pre>
 *
 * @author cloudX
 * created on  2020 /08/17
 */
public interface EcommerceService {
  Gson LEGACY_ECOMMERCE_GSON = new Gson();

  /**
   * @deprecated 从 4.8.5.B 起，请改用 {@link #combine(TradeTypeEnum, com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest)}；5.0 将移除该兼容入口。
   */
  @Deprecated
  default com.github.binarywang.wxpay.bean.ecommerce.TransactionsResult combine(
      com.github.binarywang.wxpay.bean.ecommerce.enums.TradeTypeEnum tradeType,
      com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest request) throws WxPayException {
    com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest unifiedRequest =
      LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(request),
        com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest.class);
    CombineTransactionsResult unifiedResult = combine(toUnifiedTradeType(tradeType), unifiedRequest);
    return LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(unifiedResult),
      com.github.binarywang.wxpay.bean.ecommerce.TransactionsResult.class);
  }

  /** @deprecated 从 4.8.5.B 起，请改用使用统一请求模型的同名方法；5.0 将移除该兼容入口。 */
  @Deprecated
  default <T> T combineTransactions(com.github.binarywang.wxpay.bean.ecommerce.enums.TradeTypeEnum tradeType,
                                    com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest request) throws WxPayException {
    return combineTransactions(toUnifiedTradeType(tradeType), LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(request),
      com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest.class));
  }

  /** @deprecated 从 4.8.5.B 起，请改用 {@link #parseCombineNotifyResult(String, SignatureHeader)}；5.0 将移除。 */
  @Deprecated
  default com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsNotifyResult parseCombineNotifyResult(String notifyData,
      com.github.binarywang.wxpay.bean.ecommerce.SignatureHeader header) throws WxPayException {
    CombineNotifyResult result = parseCombineNotifyResult(notifyData, toUnifiedSignatureHeader(header));
    return LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(result),
      com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsNotifyResult.class);
  }

  /** @deprecated 从 4.8.5.B 起，请改用 {@link #queryCombine(String)}；5.0 将移除。 */
  @Deprecated
  default com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsResult queryCombineTransactions(String outTradeNo) throws WxPayException {
    return LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(queryCombine(outTradeNo)),
      com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsResult.class);
  }

  /** @deprecated 从 4.8.5.B 起，请改用 {@link #unifiedPartnerOrder(TradeTypeEnum, WxPayPartnerUnifiedOrderV3Request)}；5.0 将移除。 */
  @Deprecated
  default com.github.binarywang.wxpay.bean.ecommerce.TransactionsResult partner(
      com.github.binarywang.wxpay.bean.ecommerce.enums.TradeTypeEnum tradeType,
      com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsRequest request) throws WxPayException {
    WxPayUnifiedOrderV3Result result = unifiedPartnerOrder(toUnifiedTradeType(tradeType), LEGACY_ECOMMERCE_GSON.fromJson(
      LEGACY_ECOMMERCE_GSON.toJson(request), WxPayPartnerUnifiedOrderV3Request.class));
    return LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(result),
      com.github.binarywang.wxpay.bean.ecommerce.TransactionsResult.class);
  }

  /** @deprecated 从 4.8.5.B 起，请改用 {@link #createPartnerOrder(TradeTypeEnum, WxPayPartnerUnifiedOrderV3Request)}；5.0 将移除。 */
  @Deprecated
  default <T> T partnerTransactions(com.github.binarywang.wxpay.bean.ecommerce.enums.TradeTypeEnum tradeType,
      com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsRequest request) throws WxPayException {
    return createPartnerOrder(toUnifiedTradeType(tradeType), LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(request),
      WxPayPartnerUnifiedOrderV3Request.class));
  }

  /** @deprecated 从 4.8.5.B 起，请改用使用 {@link SignatureHeader} 的同名方法；5.0 将移除。 */
  @Deprecated
  default com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsNotifyResult parsePartnerNotifyResult(String notifyData,
      com.github.binarywang.wxpay.bean.ecommerce.SignatureHeader header) throws WxPayException {
    return LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(parsePartnerNotifyResult(notifyData, toUnifiedSignatureHeader(header))),
      com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsNotifyResult.class);
  }

  /** @deprecated 从 4.8.5.B 起，请改用 {@link #queryPartnerOrder(WxPayPartnerOrderQueryV3Request)}；5.0 将移除。 */
  @Deprecated
  default com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsResult queryPartnerTransactions(
      com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsQueryRequest request) throws WxPayException {
    return LEGACY_ECOMMERCE_GSON.fromJson(LEGACY_ECOMMERCE_GSON.toJson(queryPartnerOrder(LEGACY_ECOMMERCE_GSON.fromJson(
      LEGACY_ECOMMERCE_GSON.toJson(request), WxPayPartnerOrderQueryV3Request.class))),
      com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsResult.class);
  }

  /** @deprecated 从 4.8.5.B 起，请改用 {@link #closePartnerOrder(WxPayPartnerOrderCloseV3Request)}；5.0 将移除。 */
  @Deprecated
  default String closePartnerTransactions(com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsCloseRequest request) throws WxPayException {
    closePartnerOrder(toUnifiedPartnerOrderCloseRequest(request));
    return null;
  }

  static TradeTypeEnum toUnifiedTradeType(com.github.binarywang.wxpay.bean.ecommerce.enums.TradeTypeEnum tradeType) {
    return tradeType == com.github.binarywang.wxpay.bean.ecommerce.enums.TradeTypeEnum.MWEB ? TradeTypeEnum.H5 : TradeTypeEnum.valueOf(tradeType.name());
  }

  static SignatureHeader toUnifiedSignatureHeader(com.github.binarywang.wxpay.bean.ecommerce.SignatureHeader header) {
    return header == null ? null : SignatureHeader.builder().timeStamp(header.getTimeStamp()).nonce(header.getNonce())
      .signature(header.getSigned()).serial(header.getSerialNo()).build();
  }

  /**
   * 旧电商关闭请求转统一模型。
   * <p>{@code outTradeNo} 在两侧均为 path 参数（{@code transient}），不能走 Gson 往返，否则会丢失。
   */
  static WxPayPartnerOrderCloseV3Request toUnifiedPartnerOrderCloseRequest(
      com.github.binarywang.wxpay.bean.ecommerce.PartnerTransactionsCloseRequest request) {
    if (request == null) {
      return null;
    }
    return new WxPayPartnerOrderCloseV3Request()
      .setSpMchId(request.getSpMchid())
      .setSubMchId(request.getSubMchid())
      .setOutTradeNo(request.getOutTradeNo());
  }

  /**
   * <pre>
   * 二级商户进件API
   * 接口地址: https://api.mch.weixin.qq.com/v3/ecommerce/applyments/
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012713017">接口文档</a>
   *
   * </pre>
   *
   * @param request 请求对象
   * @return . applyments result
   * @throws WxPayException the wx pay exception
   */
  ApplymentsResult createApply(ApplymentsRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询申请状态API
   * 请求URL: https://api.mch.weixin.qq.com/v3/ecommerce/applyments/{applyment_id}
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012691469">接口文档</a>
   * </pre>
   *
   * @param applymentId 申请单ID
   * @return . applyments status result
   * @throws WxPayException the wx pay exception
   */
  ApplymentsStatusResult queryApplyStatusByApplymentId(String applymentId) throws WxPayException;

  /**
   * <pre>
   * 查询申请状态API
   * 请求URL: https://api.mch.weixin.qq.com/v3/ecommerce/applyments/out-request-no/{out_request_no}
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012691376">接口文档</a>
   * </pre>
   *
   * @param outRequestNo 业务申请编号
   * @return . applyments status result
   * @throws WxPayException the wx pay exception
   */
  ApplymentsStatusResult queryApplyStatusByOutRequestNo(String outRequestNo) throws WxPayException;

  /**
   * <pre>
   * 撤销进件申请单-使用申请单号API
   * 请求URL: https://api.mch.weixin.qq.com/v3/ecommerce/applyments/{applyment_id}/revoke
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015616720">撤销申请单-使用申请单号</a>
   * </pre>
   *
   * @param applymentId 微信支付申请单号，必填
   * @return 撤销申请单响应结果
   * @throws WxPayException 参数不合法或微信支付调用失败
   */
  default ApplymentsResult revokeApplyByApplymentId(String applymentId) throws WxPayException {
    throw new UnsupportedOperationException("当前 EcommerceService 实现暂不支持 revokeApplyByApplymentId");
  }

  /**
   * <pre>
   * 撤销进件申请单-使用业务申请编号API
   * 请求URL: https://api.mch.weixin.qq.com/v3/ecommerce/applyments/out-request-no/{out_request_no}/revoke
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4015616721">撤销申请单-使用业务申请编号</a>
   * </pre>
   *
   * @param outRequestNo 业务申请编号，必填，长度不超过124
   * @return 撤销申请单响应结果
   * @throws WxPayException 参数不合法或微信支付调用失败
   */
  default ApplymentsResult revokeApplyByOutRequestNo(String outRequestNo) throws WxPayException {
    throw new UnsupportedOperationException("当前 EcommerceService 实现暂不支持 revokeApplyByOutRequestNo");
  }

  /**
   * <pre>
   * 合单支付API(APP支付、JSAPI支付、H5支付、NATIVE支付).
   * 请求URL：https://api.mch.weixin.qq.com/v3/combine-transactions/jsapi
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012089542">接口文档</a>
   * </pre>
   *
   * @param tradeType 支付方式
   * @param request   请求对象
   * @return 微信合单支付返回 CombineTransactionsResult
   * @throws WxPayException the wx pay exception
   */
  CombineTransactionsResult combine(TradeTypeEnum tradeType,
                                   com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest request) throws WxPayException;

  /**
   * <pre>
   * 合单支付API(APP支付、JSAPI支付、H5支付、NATIVE支付).
   * 请求URL：https://api.mch.weixin.qq.com/v3/combine-transactions/jsapi
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012089542">接口文档</a>
   * </pre>
   *
   * @param <T>       the type parameter
   * @param tradeType 支付方式
   * @param request   请求对象
   * @return 调起支付需要的参数 t
   * @throws WxPayException the wx pay exception
   */
  <T> T combineTransactions(TradeTypeEnum tradeType,
                            com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest request) throws WxPayException;

  /**
   * <pre>
   * 合单支付通知回调数据处理
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012237246">接口文档</a>
   * </pre>
   *
   * @param notifyData 通知数据
   * @param header     通知头部数据，不传则表示不校验头
   * @return 解密后通知数据 CombineNotifyResult
   * @throws WxPayException the wx pay exception
   */
  CombineNotifyResult parseCombineNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * <pre>
   * 合单查询订单API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012761049">接口文档</a>
   * </pre>
   *
   * @param combineOutTradeNo 合单商户订单号
   * @return 支付订单信息
   * @throws WxPayException the wx pay exception
   */
  CombineQueryResult queryCombine(String combineOutTradeNo) throws WxPayException;

  /**
   * <pre>
   * 合单关闭订单API
   * 请求URL: https://api.mch.weixin.qq.com/v3/combine-transactions/out-trade-no/{combine_out_trade_no}/close
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012761093">接口文档</a>
   * </pre>
   *
   * @param request 请求对象
   * @throws WxPayException the wx pay exception
   */
  void closeCombine(CombineCloseRequest request) throws WxPayException;

  /**
   * <pre>
   *  服务商模式普通支付API(APP支付、JSAPI支付、H5支付、NATIVE支付).
   *  请求URL：https://api.mch.weixin.qq.com/v3/pay/partner/transactions/jsapi
   *  <a href="https://pay.weixin.qq.com/doc/v3/partner/4012088031">接口文档</a>
   *  </pre>
   *
   * @param tradeType 支付方式
   * @param request   请求对象
   * @return 调起支付需要的参数 WxPayUnifiedOrderV3Result
   * @throws WxPayException the wx pay exception
   */
  WxPayUnifiedOrderV3Result unifiedPartnerOrder(TradeTypeEnum tradeType, WxPayPartnerUnifiedOrderV3Request request) throws WxPayException;

  /**
   * <pre>
   *  服务商模式普通支付API(APP支付、JSAPI支付、H5支付、NATIVE支付).
   *  请求URL：https://api.mch.weixin.qq.com/v3/pay/partner/transactions/jsapi
   *  <a href="https://pay.weixin.qq.com/doc/v3/partner/4012088031">接口文档</a>
   *  </pre>
   *
   * @param <T>       the type parameter
   * @param tradeType 支付方式
   * @param request   请求对象
   * @return 调起支付需要的参数 t
   * @throws WxPayException the wx pay exception
   */
  <T> T createPartnerOrder(TradeTypeEnum tradeType, WxPayPartnerUnifiedOrderV3Request request) throws WxPayException;

  /**
   * <pre>
   * 普通支付通知回调数据处理
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012090195">接口文档</a>
   * </pre>
   *
   * @param notifyData 通知数据
   * @param header     通知头部数据，不传则表示不校验头
   * @return 解密后通知数据 WxPayPartnerNotifyV3Result
   * @throws WxPayException the wx pay exception
   */
  WxPayPartnerNotifyV3Result parsePartnerNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * <pre>
   * 普通查询订单API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012760565">接口文档</a>
   * </pre>
   *
   * @param request 商户订单信息
   * @return 支付订单信息
   * @throws WxPayException the wx pay exception
   */
  WxPayPartnerOrderQueryV3Result queryPartnerOrder(WxPayPartnerOrderQueryV3Request request) throws WxPayException;

  /**
   * <pre>
   * 关闭普通订单API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012760574">接口文档</a>
   * </pre>
   *
   * @param request 请求对象
   * @throws WxPayException the wx pay exception
   */
  void closePartnerOrder(WxPayPartnerOrderCloseV3Request request) throws WxPayException;

  /**
   * <pre>
   * 服务商账户实时余额
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476700">接口文档</a>
   * </pre>
   *
   * @param accountType 服务商账户类型
   * @return 返回数据 fund balance result
   * @throws WxPayException the wx pay exception
   */
  FundBalanceResult spNowBalance(SpAccountTypeEnum accountType) throws WxPayException;

  /**
   * <pre>
   * 服务商账户日终余额
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476702">接口文档</a>
   * </pre>
   *
   * @param accountType 服务商账户类型
   * @param date        查询日期 2020-09-11
   * @return 返回数据 fund balance result
   * @throws WxPayException the wx pay exception
   */
  FundBalanceResult spDayEndBalance(SpAccountTypeEnum accountType, String date) throws WxPayException;

  /**
   * <pre>
   * 二级商户号账户实时余额
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476690">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @return 返回数据 fund balance result
   * @throws WxPayException the wx pay exception
   */
  FundBalanceResult subNowBalance(String subMchid) throws WxPayException;

  /**
   * <pre>
   * 二级商户号账户实时余额
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476690">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param accountType 账户类型
   * @return 返回数据 fund balance result
   * @throws WxPayException the wx pay exception
   */
  FundBalanceResult subNowBalance(String subMchid, SpAccountTypeEnum accountType) throws WxPayException;

  /**
   * <pre>
   * 二级商户号账户日终余额
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476693">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param date     查询日期 2020-09-11
   * @return 返回数据 fund balance result
   * @throws WxPayException the wx pay exception
   */
  FundBalanceResult subDayEndBalance(String subMchid, String date) throws WxPayException;

  /**
   * <pre>
   * 请求分账API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012691594">接口文档</a>
   * </pre>
   *
   * @param request 分账请求
   * @return 返回数据 profit sharing result
   * @throws WxPayException the wx pay exception
   */
  ProfitSharingResult profitSharing(ProfitSharingRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询分账结果API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477734">接口文档</a>
   * </pre>
   *
   * @param request 查询分账请求
   * @return 返回数据 profit sharing result
   * @throws WxPayException the wx pay exception
   */
  ProfitSharingResult queryProfitSharing(ProfitSharingQueryRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询订单剩余待分金额API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477751">接口文档</a>
   * </pre>
   *
   * @param request 查询订单剩余待分金额请求
   * @return 返回数据 profit sharing UnSplitAmount result
   * @throws WxPayException the wx pay exception
   */
  ProfitSharingOrdersUnSplitAmountResult queryProfitSharingOrdersUnsplitAmount(ProfitSharingOrdersUnSplitAmountRequest request) throws WxPayException;

  /**
   * <pre>
   * 添加分账接收方API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477758">接口文档</a>
   * </pre>
   *
   * @param request 添加分账接收方
   * @return 返回数据 profit sharing result
   * @throws WxPayException the wx pay exception
   */
  ProfitSharingReceiverResult addReceivers(ProfitSharingReceiverRequest request) throws WxPayException;

  /**
   * <pre>
   * 删除分账接收方API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477759">接口文档</a>
   * </pre>
   *
   * @param request 删除分账接收方
   * @return 返回数据 profit sharing result
   * @throws WxPayException the wx pay exception
   */
  ProfitSharingReceiverResult deleteReceivers(ProfitSharingReceiverRequest request) throws WxPayException;

  /**
   * <pre>
   * 请求分账回退API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477737">接口文档</a>
   * </pre>
   *
   * @param request 分账回退请求
   * @return 返回数据 return orders result
   * @throws WxPayException the wx pay exception
   */
  ReturnOrdersResult returnOrders(ReturnOrdersRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询分账回退API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477740">接口文档</a>
   * </pre>
   *
   * @param request 查询分账回退请求
   * @return 返回数据 return orders result
   * @throws WxPayException the wx pay exception
   */
  ReturnOrdersResult queryReturnOrders(ReturnOrdersQueryRequest request) throws WxPayException;

  /**
   * <pre>
   * 完结分账API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477745">接口文档</a>
   * </pre>
   *
   * @param request 完结分账请求
   * @return 返回数据 return orders result
   * @throws WxPayException the wx pay exception
   */
  ProfitSharingResult finishOrder(FinishOrderRequest request) throws WxPayException;

  /**
   * <pre>
   * 退款申请API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476892">接口文档</a>
   * </pre>
   *
   * @param request 退款请求
   * @return 返回数据 return refunds result
   * @throws WxPayException the wx pay exception
   */
  RefundsResult refunds(RefundsRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询退款API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476908">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param refundId 微信退款单号
   * @return 返回数据 return refunds result
   * @throws WxPayException the wx pay exception
   */
  RefundQueryResult queryRefundByRefundId(String subMchid, String refundId) throws WxPayException;


  /**
   * <pre>
   * 垫付退款回补API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476927">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param refundId 微信退款单号
   * @return 返回数据 return refunds result
   * @throws WxPayException the wx pay exception
   */
  ReturnAdvanceResult refundsReturnAdvance(String subMchid, String refundId) throws WxPayException;


  /**
   * <pre>
   * 查询垫付回补结果API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476916">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param refundId 微信退款单号
   * @return 返回数据 return refunds result
   * @throws WxPayException the wx pay exception
   */
  ReturnAdvanceResult queryRefundsReturnAdvance(String subMchid, String refundId) throws WxPayException;
  /**
   * <pre>
   * 查询退款API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476911">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param outRefundNo 商户退款单号
   * @return 返回数据 return refunds result
   * @throws WxPayException the wx pay exception
   */
  RefundQueryResult queryRefundByOutRefundNo(String subMchid, String outRefundNo) throws WxPayException;

  /**
   * <pre>
   * 发起异常退款 API
   * 提交退款申请后，查询退款确认状态为退款异常时，可调用此接口发起异常退款处理（支持退款至用户银行卡或退款至交易商户银行账户）。
   * 若退款至用户银行卡（USER_BANK_CARD），bankType、bankAccount、realName 为必填，SDK 会自动对 bankAccount 和 realName 加密。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4015181616">发起异常退款</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/ecommerce/refunds/{refund_id}/apply-abnormal-refund
   * </pre>
   *
   * @param refundId 微信支付退款单号，必填，长度不超过32
   * @param request  异常退款请求参数
   * @return 异常退款处理结果
   * @throws WxPayException 参数校验失败、敏感字段加密失败或微信支付调用失败
   */
  AbnormalRefundResult applyAbnormalRefund(String refundId, AbnormalRefundRequest request) throws WxPayException;

  /**
   * <pre>
   * 退款通知回调数据处理
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012124635">接口文档</a>
   * </pre>
   *
   * @param notifyData 通知数据
   * @param header     通知头部数据，不传则表示不校验头
   * @return 解密后通知数据 partner refund notify result
   * @throws WxPayException the wx pay exception
   */
  RefundNotifyResult parseRefundNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * @deprecated 从 4.8.5.B 起，请改用使用 {@link SignatureHeader} 的同名方法；5.0 将移除。
   */
  @Deprecated
  default RefundNotifyResult parseRefundNotifyResult(String notifyData,
                                                     com.github.binarywang.wxpay.bean.ecommerce.SignatureHeader header) throws WxPayException {
    return parseRefundNotifyResult(notifyData, toUnifiedSignatureHeader(header));
  }

  /**
   * <pre>
   * 提现状态变更通知回调数据处理
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4013049135">接口文档</a>
   * </pre>
   *
   * @param notifyData 通知数据
   * @param header     通知头部数据，不传则表示不校验头
   * @return 解密后通知数据 withdraw notify result
   * @throws WxPayException the wx pay exception
   */
  WithdrawNotifyResult parseWithdrawNotifyResult(String notifyData, SignatureHeader header) throws WxPayException;

  /**
   * @deprecated 从 4.8.5.B 起，请改用使用 {@link SignatureHeader} 的同名方法；5.0 将移除。
   */
  @Deprecated
  default WithdrawNotifyResult parseWithdrawNotifyResult(String notifyData,
                                                         com.github.binarywang.wxpay.bean.ecommerce.SignatureHeader header) throws WxPayException {
    return parseWithdrawNotifyResult(notifyData, toUnifiedSignatureHeader(header));
  }

  /**
   * <pre>
   * 二级商户账户余额提现API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476652">接口文档</a>
   * </pre>
   *
   * @param request 提现请求
   * @return 返回数据 return withdraw result
   * @throws WxPayException the wx pay exception
   */
  SubWithdrawResult subWithdraw(SubWithdrawRequest request) throws WxPayException;

  /**
   * <pre>
   * 电商平台提现API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476670">接口文档</a>
   * </pre>
   *
   * @param request 提现请求
   * @return 返回数据 return withdraw result
   * @throws WxPayException the wx pay exception
   */
  SpWithdrawResult spWithdraw(SpWithdrawRequest request) throws WxPayException;

  /**
   * <pre>
   * 二级商户查询提现状态API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476656">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param outRequestNo 商户提现单号
   * @return 返回数据 return sub withdraw status result
   * @throws WxPayException the wx pay exception
   */
  SubWithdrawStatusResult querySubWithdrawByOutRequestNo(String subMchid, String outRequestNo) throws WxPayException;

  /**
   * <pre>
   * 二级商户查询预约提现状态（根据微信支付预约提现单号查询）
   * 请求URL: https://api.mch.weixin.qq.com/v3/ecommerce/fund/withdraw/{withdraw_id}
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476665">二级商户查询预约提现状态（根据微信支付预约提现单号查询）</a>
   * </pre>
   *
   * @param subMchid   二级商户号，必填
   * @param withdrawId 微信支付预约提现单号，必填，长度不超过128
   * @return 返回数据 return sub withdraw status result
   * @throws WxPayException 参数不合法或微信支付调用失败
   */
  default SubWithdrawStatusResult querySubWithdrawByWithdrawId(String subMchid, String withdrawId)
    throws WxPayException {
    throw new UnsupportedOperationException("当前 EcommerceService 实现暂不支持 querySubWithdrawByWithdrawId");
  }

  /**
   * <pre>
   * 电商平台查询提现状态API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476672">接口文档</a>
   * </pre>
   *
   * @param outRequestNo 商户提现单号
   * @return 返回数据 return sp withdraw status result
   * @throws WxPayException the wx pay exception
   */
  SpWithdrawStatusResult querySpWithdrawByOutRequestNo(String outRequestNo) throws WxPayException;

  /**
   * <pre>
   * 平台查询预约提现状态（根据微信支付预约提现单号查询）
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476674">接口文档</a>
   * </pre>
   *
   * @param withdrawId 微信支付提现单号
   * @return 返回数据 return sp withdraw status result
   * @throws WxPayException the wx pay exception
   */
  SpWithdrawStatusResult querySpWithdrawByWithdrawId(String withdrawId) throws WxPayException;

  /**
   * <pre>
   * 二级商户按日终余额预约提现
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4013328143">接口文档</a>
   * </pre>
   *
   * @param request 提现请求
   * @return 返回数据 return day-end balance withdraw result
   * @throws WxPayException the wx pay exception
   */
  SubDayEndBalanceWithdrawResult subDayEndBalanceWithdraw(SubDayEndBalanceWithdrawRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询二级商户按日终余额预约提现状态
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4013328163">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号
   * @param outRequestNo 商户提现单号
   * @return 返回数据 return day-end balance withdraw status result
   * @throws WxPayException the wx pay exception
   */
  SubDayEndBalanceWithdrawStatusResult querySubDayEndBalanceWithdraw(String subMchid, String outRequestNo) throws WxPayException;

  /**
   * <pre>
   * 平台收付通-二级商户按日终余额预约提现API
   * 对应新版平台收付通接口，支持 calculate_amount_type 与 reserve_amount 参数。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4013328143">二级商户按日终余额预约提现</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/platsolution/ecommerce/withdraw/day-end-balance-withdraw
   * </pre>
   *
   * @param request 预约提现请求参数
   * @return 预约提现申请结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  PlatDayEndBalanceWithdrawResult platDayEndBalanceWithdraw(PlatDayEndBalanceWithdrawRequest request) throws WxPayException;

  /**
   * <pre>
   * 平台收付通-查询二级商户按日终余额预约提现状态API
   * 可查询90日内发起的预约提现单据状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4013328163">查询二级商户按日终余额预约提现状态</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/platsolution/ecommerce/withdraw/day-end-balance-withdraw/out-request-no/{out_request_no}
   * </pre>
   *
   * @param subMchid     二级商户号，必填
   * @param outRequestNo 商户提现单号，必填
   * @return 预约提现状态结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  PlatDayEndBalanceWithdrawResult queryPlatDayEndBalanceWithdraw(String subMchid, String outRequestNo)
    throws WxPayException;

  /**
   * <pre>
   * 修改结算账号API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012761138">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号。
   * @param request 结算账号
   * @throws WxPayException the wx pay exception
   */
  void modifySettlement(String subMchid, SettlementRequest request) throws WxPayException;

  /**
   * <pre>
   * 查询结算账户API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012761142">接口文档</a>
   * </pre>
   *
   * @param subMchid 二级商户号。
   * @return 返回数据 return settlement result
   * @throws WxPayException the wx pay exception
   */
  SettlementResult querySettlement(String subMchid) throws WxPayException;

  /**
   * <pre>
   * 请求账单API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012760667">接口文档</a>
   * </pre>
   *
   * @param request 请求信息。
   * @return 返回数据 return trade bill result
   * @throws WxPayException the wx pay exception
   */
  TradeBillResult applyBill(TradeBillRequest request) throws WxPayException;

  /**
   * <pre>
   * 申请资金账单API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012760672">接口文档</a>
   * </pre>
   *
   * @param billType 账单类型。
   * @param request 请求信息。
   * @return 返回数据 return fund bill result
   * @throws WxPayException the wx pay exception
   */
  FundBillResult applyFundBill(FundBillTypeEnum billType, FundBillRequest request) throws WxPayException;

  /**
   * <pre>
   * 下载账单API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012124894">接口文档</a>
   * </pre>
   *
   * @param url 微信返回的账单地址。
   * @return 返回数据 return inputStream
   * @throws WxPayException the wx pay exception
   */
  InputStream downloadBill(String url) throws WxPayException;


  /**
   * <pre>
   * 请求补差API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477631">接口文档</a>
   * </pre>
   *
   * @param subsidiesCreateRequest 请求补差。
   * @return 返回数据 return SubsidiesCreateResult
   * @throws WxPayException the wx pay exception
   */
  SubsidiesCreateResult subsidiesCreate(SubsidiesCreateRequest subsidiesCreateRequest) throws WxPayException;

  /**
   * <pre>
   * 请求补差回退API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477636">接口文档</a>
   * </pre>
   *
   * @param subsidiesReturnRequest 请求补差。
   * @return 返回数据 return SubsidiesReturnResult
   * @throws WxPayException the wx pay exception
   */
  SubsidiesReturnResult subsidiesReturn(SubsidiesReturnRequest subsidiesReturnRequest) throws WxPayException;

  /**
   * <pre>
   * 取消补差API
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012477639">接口文档</a>
   * </pre>
   *
   * @param subsidiesCancelRequest 请求补差。
   * @return 返回数据 return SubsidiesCancelResult
   * @throws WxPayException the wx pay exception
   */
  SubsidiesCancelResult subsidiesCancel(SubsidiesCancelRequest subsidiesCancelRequest) throws WxPayException;

  /**
   * <pre>
   * 提交注销申请单
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476217">接口文档</a>
   * </pre>
   *
   * @param accountCancelApplicationsRequest 提交注销申请单
   * @return 返回数据 return AccountCancelApplicationsResult
   * @throws WxPayException the wx pay exception
   */
  AccountCancelApplicationsResult createdAccountCancelApplication(AccountCancelApplicationsRequest accountCancelApplicationsRequest) throws WxPayException;

  /**
   * <pre>
   * 查询注销单状态
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476223">接口文档</a>
   * </pre>
   *
   * @param outApplyNo 注销申请单号
   * @return 返回数据 return AccountCancelApplicationsResult
   * @throws WxPayException the wx pay exception
   */
  AccountCancelApplicationsResult getAccountCancelApplication(String outApplyNo) throws WxPayException;

  /**
   * <pre>
   * 注销单资料图片上传
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012691710">接口文档</a>
   * </pre>
   *
   * @param imageFile 图片
   * @return 返回数据 return AccountCancelApplicationsResult
   * @throws WxPayException the wx pay exception
   */
  AccountCancelApplicationsMediaResult uploadMediaAccountCancelApplication(File imageFile) throws WxPayException, IOException;;

  /**
   * <pre>
   * 商户注销预校验 API
   * 在发起注销提现申请前，检查二级商户号状态、各出款子账户实时余额及不可注销阻断原因。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4016420099">商户注销预校验</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw/validate-cancel/{sub_mchid}
   * </pre>
   *
   * @param subMchid 申请注销的二级商户号，必填，长度不超过32
   * @return 注销预校验结果
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  AccountCancelWithdrawValidateResult validateAccountCancelWithdraw(String subMchid) throws WxPayException;

  /**
   * <pre>
   * 提交二级商户注销提现申请 API（新流程）
   * 提交二级商户注销及账户余额清退提现申请，包含银行账户与证件信息敏感字段加密（不修改入参对象）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4013892756">提交注销申请</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw
   * </pre>
   *
   * @param request 注销提现申请请求参数
   * @return 注销提现申请单受理结果
   * @throws WxPayException 参数校验失败、敏感字段加密失败或微信支付调用失败
   */
  AccountCancelWithdrawApplyResult applyAccountCancelWithdraw(AccountCancelWithdrawApplyRequest request)
    throws WxPayException;

  /**
   * <pre>
   * 商户申请单号查询注销提现申请状态 API
   * 根据商户注销申请单号查询二级商户注销与账户余额清退提现状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4013892759">商户申请单号查询申请状态</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw/out-request-no/{out_request_no}
   * </pre>
   *
   * @param outRequestNo 商户注销申请单号，必填，长度不超过32
   * @return 注销提现申请单状态详情
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  AccountCancelWithdrawDetailResult queryAccountCancelWithdrawByOutRequestNo(String outRequestNo)
    throws WxPayException;

  /**
   * <pre>
   * 微信支付申请单号查询注销提现申请状态 API
   * 根据微信支付注销提现申请单号查询二级商户注销与账户余额清退提现状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4013892765">微信支付申请单号查询申请状态</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/ecommerce/account/apply-cancel-withdraw/applyment-id/{applyment_id}
   * </pre>
   *
   * @param applymentId 微信支付注销提现申请单号，必填，长度不超过32
   * @return 注销提现申请单状态详情
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  AccountCancelWithdrawDetailResult queryAccountCancelWithdrawByApplymentId(String applymentId)
    throws WxPayException;

  /**
   * <pre>
   * 已注销商户可用余额提现 API
   * 二级商户完成注销后，提交子账户可用余额清退提现申请，含银行账户与证件信息敏感字段加密（不修改入参对象）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012488950">已注销商户可用余额提现</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mch_operate/risk/withdrawl-apply
   * </pre>
   *
   * @param request 提现申请请求参数
   * @return 提现申请受理结果
   * @throws WxPayException 参数校验失败、敏感字段加密失败或微信支付调用失败
   */
  RiskWithdrawApplyResult applyRiskWithdraw(RiskWithdrawApplyRequest request) throws WxPayException;

  /**
   * <pre>
   * 商户提现申请单号查询提现状态 API
   * 根据商户提现申请单号查询已注销商户可用余额提现申请单状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012476164">商户提现申请单号查询提现状态</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mch_operate/risk/withdrawl-apply/out-request-no/{out_request_no}
   * </pre>
   *
   * @param outRequestNo 商户提现申请单号，必填，长度不超过32
   * @return 提现申请单状态
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  RiskWithdrawQueryResult queryRiskWithdrawByOutRequestNo(String outRequestNo) throws WxPayException;

  /**
   * <pre>
   * 微信支付提现申请单号查询提现状态 API
   * 根据微信支付提现申请单号查询已注销商户可用余额提现申请单状态。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4012778400">微信支付提现申请单号查询提现状态</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/mch_operate/risk/withdrawl-apply/applyment-id/{applyment_id}
   * </pre>
   *
   * @param applymentId 微信支付提现申请单号，必填，长度不超过32
   * @return 提现申请单状态
   * @throws WxPayException 参数校验失败或微信支付调用失败
   */
  RiskWithdrawQueryResult queryRiskWithdrawByApplymentId(String applymentId) throws WxPayException;

  /**
   * <pre>
   * 查询主体下特约商户 API
   * 根据主体类型与证件号码（敏感加密传参）分页查询服务商下有效绑定的未注销特约/二级商户列表（不修改入参对象）。
   * 文档详见: <a href="https://pay.weixin.qq.com/doc/v3/partner/4033742105">查询主体下特约商户</a>
   * 接口链接：https://api.mch.weixin.qq.com/v3/ecommerce/subject-sub-merchants
   * </pre>
   *
   * @param request 查询主体下特约商户请求参数
   * @return 特约商户列表及分页汇总信息
   * @throws WxPayException 参数校验失败、敏感字段加密失败或微信支付调用失败
   */
  SubjectSubMerchantQueryResult querySubjectSubMerchants(SubjectSubMerchantQueryRequest request)
    throws WxPayException;
}
