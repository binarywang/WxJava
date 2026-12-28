package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalCertificates;
import com.github.binarywang.wxpay.bean.global.GlobalDepositOrder;
import com.github.binarywang.wxpay.bean.global.GlobalDepositRequest;
import com.github.binarywang.wxpay.bean.global.GlobalDepositResult;
import com.github.binarywang.wxpay.bean.global.GlobalMicropayRequest;
import com.github.binarywang.wxpay.bean.global.GlobalSettlementRequest;
import com.github.binarywang.wxpay.bean.global.GlobalSettlementResult;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalTransactionResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 境外订单及付款码支付。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalTransactionService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013913">按微信支付订单号查单</a>。
   * 适用于普通境外交易，委托代扣请使用 GlobalPapayService。
   *
   * @param transactionId 微信支付订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @return 交易状态、支付者及金额等订单信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalTransactionResult queryOrder(String transactionId, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013913">按商户订单号查单</a>。
   * 网络超时或未收到支付通知时，可使用原商户订单号查单。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @return 交易状态、支付者及金额等订单信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalTransactionResult queryOrderByOutTradeNo(String outTradeNo, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013014140">关闭未支付订单</a>。
   * 订单生成后至少间隔 5 分钟才能关单，成功时无响应体。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void closeOrder(String outTradeNo, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013010527">付款码支付</a>。
   * 交易状态不明确时请先查单。请勿记录包含授权码的请求。
   *
   * @param request 商户、商品描述、订单、付款码和金额等支付信息
   * @return 交易详情，状态为 USERPAYING 时请继续查单
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalTransactionResult micropay(GlobalMicropayRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4039153915">付款码押金支付</a>。
   * 押金业务请设置 deposit 为 Y。与普通付款码支付共用路径，detail 按数组发送。
   *
   * @param request 押金标记、订单、付款码和金额等支付信息
   * @return 交易状态及支付详情
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalTransactionResult deposit(GlobalDepositRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013926">按微信支付订单号撤销付款码交易</a>。
   * 仅适用于 7 天内的付款码交易，先查单确认状态。已支付时撤销会退还资金。
   *
   * @param transactionId 微信支付订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void reverseMicropay(String transactionId, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013926">按商户订单号撤销付款码交易</a>。
   * 仅适用于 7 天内的付款码交易，先查单确认状态。已支付时撤销会退还资金。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void reverseMicropayByOutTradeNo(String outTradeNo, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013014124">解析普通支付结果通知</a>。
   * 请核对商户、订单号、币种和金额。委托代扣通知请使用 GlobalPapayService。
   * 请按通知 ID 和业务状态幂等处理，重复通知不得重复入账。
   *
   * @param notifyData 未经修改的 HTTP 请求体
   * @param header 微信支付签名头，必填
   * @return 包含通知 ID、事件类型和已解密业务数据的通知
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalTransactionNotifyResult parseTransactionNotify(String notifyData, SignatureHeader header)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4039006281">押金消费</a>。
   * 仅适用于机构模式。实际消费不得超过押金，剩余部分自动退回。
   * 状态为 SETTLING 时仅表示已受理，请查询消费结果。
   *
   * @param order 原商户订单号、机构和子商户信息
   * @param consumeAmount 实际消费金额，以标价币种最小单位表示的正整数字符串
   * @param currency 原押金标价币种，三位 ISO 4217 代码
   * @return 押金消费状态、订单金额和消费或撤销时间等信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  default GlobalDepositResult consumeDeposit(GlobalDepositOrder order, String consumeAmount, String currency)
    throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持境外押金消费");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4039006294">押金消费查询</a>。
   * 用于查询消费及撤销状态。若需查询押金支付状态，请调用 queryOrder 或 queryOrderByOutTradeNo。
   *
   * @param order 原商户订单号、机构和子商户信息
   * @return 押金消费状态、订单金额和消费或撤销时间等信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  default GlobalDepositResult queryDeposit(GlobalDepositOrder order) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持境外押金消费查询");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4039006300">押金撤销</a>。
   * 仅用于全额释放未消费的押金。已消费的押金请使用 GlobalRefundService 申请退款。
   *
   * @param order 原商户订单号、机构和子商户信息
   * @return 押金消费状态、订单金额和消费或撤销时间等信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  default GlobalDepositResult reverseDeposit(GlobalDepositOrder order) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持境外押金撤销");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013893">查询结算资金明细</a>。
   * 已结算时必须指定起止日期，未结算时可省略。金额以币种最小单位计。
   *
   * @param request 结算状态、日期、子商户及分页条件
   * @return 一页结算记录、普通交易金额和可选分账金额
   * @throws WxPayException 参数校验或微信支付请求失败
   * @throws UnsupportedOperationException 当前实现不提供此功能
   */
  default GlobalSettlementResult querySettlements(GlobalSettlementRequest request) throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持查询结算资金明细");
  }

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013013878">下载平台证书</a>。
   * 通过已配置验签器的 APIv3 客户端下载并使用 APIv3 密钥解密。不会自动导入或替换验签器。
   * 轮换时可能提前返回尚未生效的证书，使用前须核对平台时间和证书有效期。
   *
   * @return 证书列表，含原始加密数据、平台启用和弃用时间、已解密的 X.509 证书
   * @throws WxPayException 参数校验或微信支付请求失败
   * @throws UnsupportedOperationException 当前实现不提供此功能
   */
  default GlobalCertificates downloadCertificates() throws WxPayException {
    throw new UnsupportedOperationException("当前实现不支持下载平台证书");
  }
}
