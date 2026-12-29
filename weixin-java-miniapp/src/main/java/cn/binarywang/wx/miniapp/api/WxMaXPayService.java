package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.xpay.*;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 小程序虚拟支付相关接口。
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/virtual-payment.html
 *
 */
public interface WxMaXPayService {

  /**
   * 查询用户虚拟币余额。
   *
   * @param request          查询用户余额请求对象
   * @param sigParams        签名参数对象
   * @return                 用户余额查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryUserBalanceResponse queryUserBalance(WxMaXPayQueryUserBalanceRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 虚拟币充值下单。
   *
   * @param request          虚拟币充值请求对象
   * @param sigParams        签名参数对象
   * @return                 虚拟币充值结果
   * @throws WxErrorException 充值失败时抛出
   */
  WxMaXPayCurrencyPayResponse currencyPay(WxMaXPayCurrencyPayRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询订单信息。
   *
   * @param request          查询订单请求对象
   * @param sigParams        签名参数对象
   * @return                 订单查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryOrderResponse queryOrder(WxMaXPayQueryOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 通过用户侧 Apple 支付凭证号查询虚拟支付订单。请避免轮询或一次大批量调用。
   *
   * @param request 包含 Apple 支付凭证号的查询参数
   * @param sigParams 包含虚拟支付 AppKey 的签名参数
   * @return 对应的商家交易单号及订单信息，列表可能为空
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此查询时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_query_order_id_by_ios_order.html">微信官方文档</a>
   */
  default WxMaXPayQueryOrderIdByIosOrderResponse queryOrderIdByIosOrder(WxMaXPayQueryOrderIdByIosOrderRequest request,
                                                                       WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 queryOrderIdByIosOrder");
  }

  /**
   * 查询虚拟支付商户被管控的原因及处理路径。
   *
   * @param sigParams 包含虚拟支付 AppKey 的签名参数
   * @return 商户信息、被管控能力及处理路径
   * @throws WxErrorException 微信接口调用失败时抛出
   * @throws UnsupportedOperationException 当前服务实现未提供此查询时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_query_punishment_reasons.html">微信官方文档</a>
   */
  default WxMaXPayQueryPunishmentReasonsResponse queryPunishmentReasons(WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前服务实现未提供 queryPunishmentReasons");
  }

  /**
   * 取消虚拟币充值订单。
   *
   * @param request          取消充值订单请求对象
   * @param sigParams        签名参数对象
   * @return                 取消充值订单结果
   * @throws WxErrorException 取消失败时抛出
   */
  WxMaXPayCancelCurrencyPayResponse cancelCurrencyPay(WxMaXPayCancelCurrencyPayRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 生成调起 wx.requestVirtualPayment 所需的支付参数。
   *
   * @param request   虚拟支付调起参数
   * @param sigParams 签名参数对象
   * @return 支付参数
   */
  default WxMaXPayRequestVirtualPaymentData createRequestVirtualPaymentData(WxMaXPayRequestVirtualPaymentRequest request,
                                                                            WxMaXPaySigParams sigParams) {
    return request.createPayData(sigParams);
  }

  /**
   * 生成调起 {@code wx.requestVirtualPayment} 所需的支付参数（支持指定支付模式及支付中签约参数）。
   *
   * @param request   虚拟支付及可选支付中签约参数
   * @param sigParams 签名参数对象
   * @param mode      支付类型，参见 {@link cn.binarywang.wx.miniapp.constant.WxMaConstants.XPayPaymentMode}
   * @return 支付参数
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vips.html">会员订阅：安卓/鸿蒙</a>
   */
  default WxMaXPayRequestVirtualPaymentData createRequestVirtualPaymentData(WxMaXPayRequestVirtualPaymentRequest request,
                                                                            WxMaXPaySigParams sigParams,
                                                                            String mode) {
    return request.createPayData(sigParams, mode);
  }

  /**
   * 生成调起 {@code wx.requestSubscribeSign}（安卓/鸿蒙会员订阅纯签约）所需的签约参数及签名。
   *
   * @param request   纯签约请求参数
   * @param sigParams 包含现网 AppKey 与用户 session_key 的签名参数
   * @return 签约参数及签名
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vips.html">会员订阅：安卓/鸿蒙</a>
   */
  default WxMaXPaySubscribeSignData createRequestSubscribeSignData(WxMaXPayRequestSubscribeSignRequest request,
                                                                   WxMaXPaySigParams sigParams) {
    return request.createSignData(sigParams);
  }

  /**
   * 生成调起 {@code wx.requestAppleSubscribeSign}（iOS 苹果订阅签约）所需的签约参数及签名。
   *
   * @param request   苹果订阅签约参数
   * @param sigParams 包含现网 AppKey 与用户 session_key 的签名参数
   * @return 苹果订阅签约参数及签名
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/business-capabilities/vip.html">会员订阅：iOS</a>
   */
  default WxMaXPaySubscribeSignData createRequestAppleSubscribeSignData(WxMaXPayRequestAppleSubscribeSignRequest request,
                                                                        WxMaXPaySigParams sigParams) {
    return request.createSignData(sigParams);
  }

  /**
   * 通知发货。
   *
   * @param request          通知发货请求对象
   * @param sigParams        签名参数对象
   * @return                 通知发货是否成功
   * @throws WxErrorException 通知失败时抛出
   */
  boolean notifyProvideGoods(WxMaXPayNotifyProvideGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 赠送虚拟币。
   *
   * @param request          赠送虚拟币请求对象
   * @param sigParams        签名参数对象
   * @return                 赠送虚拟币结果
   * @throws WxErrorException 赠送失败时抛出
   */
  WxMaXPayPresentCurrencyResponse presentCurrency(WxMaXPayPresentCurrencyRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 道具直购。
   *
   * @param request          道具直购请求对象
   * @param sigParams        签名参数对象
   * @return                 道具直购结果
   * @throws WxErrorException 直购失败时抛出
   */
  WxMaXPayPresentGoodsResponse presentGoods(WxMaXPayPresentGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 下载对账单。
   *
   * @param request          下载对账单请求对象
   * @param sigParams        签名参数对象
   * @return                 对账单下载结果
   * @throws WxErrorException 下载失败时抛出
   */
  WxMaXPayDownloadBillResponse downloadBill(WxMaXPayDownloadBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 退款申请。
   *
   * @param request          退款申请请求对象
   * @param sigParams        签名参数对象
   * @return                 退款申请结果
   * @throws WxErrorException 退款失败时抛出
   */
  WxMaXPayRefundOrderResponse refundOrder(WxMaXPayRefundOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 创建提现订单。
   *
   * @param request          创建提现订单请求对象
   * @param sigParams        签名参数对象
   * @return                 创建提现订单结果
   * @throws WxErrorException 创建失败时抛出
   */
  WxMaXPayCreateWithdrawOrderResponse createWithdrawOrder(WxMaXPayCreateWithdrawOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询提现订单。
   *
   * @param request          查询提现订单请求对象
   * @param sigParams        签名参数对象
   * @return                 提现订单查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryWithdrawOrderResponse queryWithdrawOrder(WxMaXPayQueryWithdrawOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 启动道具上传。
   *
   * @param request          启动道具上传请求对象
   * @param sigParams        签名参数对象
   * @return                 启动道具上传是否成功
   * @throws WxErrorException 启动失败时抛出
   */
  boolean startUploadGoods(WxMaXPayStartUploadGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询道具上传状态。
   *
   * @param request          查询道具上传状态请求对象
   * @param sigParams        签名参数对象
   * @return                 道具上传状态查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryUploadGoodsResponse queryUploadGoods(WxMaXPayQueryUploadGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 启动道具发布。
   *
   * @param request          启动道具发布请求对象
   * @param sigParams        签名参数对象
   * @return                 启动道具发布是否成功
   * @throws WxErrorException 启动失败时抛出
   */
  boolean startPublishGoods(WxMaXPayStartPublishGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询道具发布状态。
   *
   * @param request          查询道具发布状态请求对象
   * @param sigParams        签名参数对象
   * @return                 道具发布状态查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryPublishGoodsResponse queryPublishGoods(WxMaXPayQueryPublishGoodsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询商家账户里的可提现余额。
   *
   * @param request   查询商家账户里的可提现余额请求对象
   * @param sigParams 签名参数对象
   * @return 商家账户里的可提现余额查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryBizBalanceResponse queryBizBalance(WxMaXPayQueryBizBalanceRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询广告金充值账户。
   *
   * @param request   查询广告金充值账户请求对象
   * @param sigParams 签名参数对象
   * @return 广告金充值账户查询结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryTransferAccountResponse queryTransferAccount(WxMaXPayQueryTransferAccountRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询广告金发放记录。
   *
   * @param request   查询广告金发放记录请求对象
   * @param sigParams 签名参数对象
   * @return 查询广告金发放记录结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryAdverFundsResponse queryAdverFunds(WxMaXPayQueryAdverFundsRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 充值广告金。
   *
   * @param request   充值广告金请求对象
   * @param sigParams 签名参数对象
   * @return 充值广告金结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayCreateFundsBillResponse createFundsBill(WxMaXPayCreateFundsBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 绑定广告金充值账户。
   *
   * @param request   绑定广告金充值账户请求对象
   * @param sigParams 签名参数对象
   * @return 绑定广告金充值账户结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaBaseResponse bindTransferAccount(WxMaXPayBindTransferAccountRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询广告金充值记录。
   *
   * @param request   查询广告金充值记录请求对象
   * @param sigParams 签名参数对象
   * @return 查询广告金充值记录结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryFundsBillResponse queryFundsBill(WxMaXPayQueryFundsBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * 查询广告金回收记录。
   *
   * @param request   查询广告金回收记录请求对象
   * @param sigParams 签名参数对象
   * @return 查询广告金回收记录结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayQueryRecoverBillResponse queryRecoverBill(WxMaXPayQueryRecoverBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;


 /**
   * 获取投诉列表。
   *
   * @param request          获取投诉列表请求对象
   * @param sigParams        签名参数对象
   * @return                 获取投诉列表结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayGetComplaintListResponse getComplaintList(WxMaXPayGetComplaintListRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 获取投诉详情。
   *
   * @param request          获取投诉详情请求对象
   * @param sigParams        签名参数对象
   * @return                 获取投诉详情结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayGetComplaintDetailResponse getComplaintDetail(WxMaXPayGetComplaintDetailRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 获取协商历史。
   *
   * @param request          获取协商历史请求对象
   * @param sigParams        签名参数对象
   * @return                 获取协商历史结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayGetNegotiationHistoryResponse getNegotiationHistory(WxMaXPayGetNegotiationHistoryRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 回复用户。
   *
   * @param request          回复用户请求对象
   * @param sigParams        签名参数对象
   * @return                 回复用户结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaBaseResponse responseComplaint(WxMaXPayResponseComplaintRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 完成投诉处理。
   *
   * @param request          完成投诉处理请求对象
   * @param sigParams        签名参数对象
   * @return                 完成投诉处理结果
   * @throws WxErrorException 查询失败时抛出
   */
 WxMaBaseResponse completeComplaint(WxMaXPayCompleteComplaintRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 上传媒体文件（如图片，凭证等）。
   *
   * @param request          上传媒体文件（如图片，凭证等）请求对象
   * @param sigParams        签名参数对象
   * @return                 上传媒体文件（如图片，凭证等）结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayUploadVpFileResponse uploadVpFile(WxMaXPayUploadVpFileRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 获取微信支付反馈投诉图片的签名头部。
   *
   * @param request          获取微信支付反馈投诉图片的签名头部请求对象
   * @param sigParams        签名参数对象
   * @return                 获取微信支付反馈投诉图片的签名头部结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayGetUploadFileSignResponse getUploadFileSign(WxMaXPayGetUploadFileSignRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

 /**
   * 下载广告金对应的商户订单信息。
   *
   * @param request          下载广告金对应的商户订单信息请求对象
   * @param sigParams        签名参数对象
   * @return                 下载广告金对应的商户订单信息结果
   * @throws WxErrorException 查询失败时抛出
   */
  WxMaXPayDownloadAdverfundsOrderResponse downloadAdverfundsOrder(WxMaXPayDownloadAdverfundsOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_query_subscribe_contract.html">查询虚拟支付订阅签约关系</a>。
   *
   * @param request 用户、订阅道具及签约时传入的协议号
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 协议状态，已解约的协议号不能再次签约
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaXPayQuerySubscribeContractResponse querySubscribeContract(
    WxMaXPayQuerySubscribeContractRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询虚拟支付订阅签约关系");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_send_subscribe_pre_payment.html">发送虚拟支付订阅扣款预通知</a>。
   *
   * @param request 签约信息及预通知金额，按参数表应为 100 分至道具价格
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 预通知结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaBaseResponse sendSubscribePrePayment(
    WxMaXPaySendSubscribePrePaymentRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持发送虚拟支付订阅扣款预通知");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_submit_subscribe_pay_order.html">发起虚拟支付订阅扣款</a>。
   *
   * @param request 仅限正式环境，购买数量填 1，币种填 CNY，业务订单号不可重复使用
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 扣款请求结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaBaseResponse submitSubscribePayOrder(
    WxMaXPaySubmitSubscribePayOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持发起虚拟支付订阅扣款");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_cancel_subscribe_contract.html">商家解除虚拟支付订阅</a>。
   *
   * @param request 签约信息及解约原因，使用小程序自己的接口调用凭证
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 解约结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaBaseResponse cancelSubscribeContract(
    WxMaXPayCancelSubscribeContractRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持商家解除虚拟支付订阅");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_start_download_order.html">发起虚拟支付订单下载任务</a>。
   *
   * @param request 起止日期间隔不超过 31 天，道具和订阅订单需指定是否发货
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 任务 ID，使用 queryDownloadOrder 查询结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaXPayStartDownloadOrderResponse startDownloadOrder(
    WxMaXPayStartDownloadOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持发起虚拟支付订单下载任务");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_query_download_order.html">查询虚拟支付订单或资金账单下载任务</a>。
   *
   * @param request 发起下载时取得的任务 ID 和环境
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 任务状态，成功后返回临时下载地址和过期时间
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaXPayQueryDownloadOrderResponse queryDownloadOrder(
    WxMaXPayQueryDownloadOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询虚拟支付订单或资金账单下载任务");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_download_ios_settlement_bill.html">查询虚拟支付 iOS 月结账单</a>。
   *
   * @param request 起止月份，格式为 yyyyMM
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 月份及对应的临时账单下载链接，请及时使用
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaXPayDownloadIosSettlementBillResponse downloadIosSettlementBill(
    WxMaXPayDownloadIosSettlementBillRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询虚拟支付 iOS 月结账单");
  }

  /**
   * <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/VirtualPayment/api_start_download_bill_order.html">发起虚拟支付微信支付资金账单下载任务</a>。
   *
   * @param request 仅支持三个月内的账期，同一小程序同时仅允许一个执行中的资金账单任务
   * @param sigParams 包含对应环境 AppKey 的签名参数
   * @return 任务 ID，通过 queryDownloadOrder 查询，成功后下载链接有效期为 30 分钟
   * @throws WxErrorException 微信接口调用失败
   */
  default WxMaXPayStartDownloadBillOrderResponse startDownloadBillOrder(
    WxMaXPayStartDownloadBillOrderRequest request, WxMaXPaySigParams sigParams) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持发起虚拟支付微信支付资金账单下载任务");
  }
}
