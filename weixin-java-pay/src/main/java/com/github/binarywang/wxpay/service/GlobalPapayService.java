package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalPapayChargeRequest;
import com.github.binarywang.wxpay.bean.global.GlobalPapayContract;
import com.github.binarywang.wxpay.bean.global.GlobalPapayContractNotifyResult;
import com.github.binarywang.wxpay.bean.global.GlobalPapayMerchant;
import com.github.binarywang.wxpay.bean.global.GlobalPapaySignRequest;
import com.github.binarywang.wxpay.bean.global.GlobalPapaySignResult;
import com.github.binarywang.wxpay.bean.global.GlobalPapayTransaction;
import com.github.binarywang.wxpay.bean.global.GlobalPapayTransactionNotifyResult;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 境外委托代扣。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalPapayService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015440">小程序预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 预签约参数，必须提供 openid，可指定客户端 IP
   * @return 签约会话 ID，交给小程序通过 wx.navigateToMiniProgram 调起签约
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignMiniProgram(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015443">H5 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request H5 预签约参数，客户端 IP 必填，可指定返回应用和跳转地址
   * @return 有效期 10 分钟的签约跳转地址 signUrl
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignH5(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015447">JSAPI 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 公众号预签约参数，必须提供 openid，可指定跳转地址
   * @return 有效期 10 分钟的签约跳转地址 signUrl
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignJsapi(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015464">WEB 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 网页预签约参数，可指定 returnUrl，不发送 openid 和客户端 IP
   * @return 二维码展示页面地址 showCodeUrl
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignWeb(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015467">APP 预签约</a>。
   * 预签约成功后仍需用户确认，请根据通知或查询结果判断签约状态。
   *
   * @param request 移动应用预签约参数，openid 和客户端 IP 均可选
   * @return 签约会话 ID，交给 APP 使用 wxpayOverseaEntrustAuthorization 调起签约
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapaySignResult preSignApp(GlobalPapaySignRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015470">按协议 ID 查询签约</a>。
   *
   * @param contractId 微信支付返回的代扣协议 ID
   * @param merchant 商户身份。直连商户可传 null 使用配置中的应用 ID，机构模式需指定子商户号
   * @return 签约关系、协议状态和解约信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayContract queryContract(String contractId, GlobalPapayMerchant merchant)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015477">按模板和商户协议号查询签约</a>。
   *
   * @param outContractCode 签约时提供的商户协议号
   * @param planId 协议模板 ID
   * @param merchant 商户身份。直连商户可传 null 使用配置中的应用 ID，机构模式需指定子商户号
   * @return 对应模板下的签约关系和协议状态
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayContract queryContractByCode(
    String outContractCode, int planId, GlobalPapayMerchant merchant) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015478">申请解约</a>。
   * 成功时微信支付返回 HTTP 204，无响应体。
   *
   * @param contractId 微信支付返回的代扣协议 ID
   * @param terminationNote 解约原因，长度 1 至 256
   * @param merchant 商户身份。直连商户可传 null 使用配置中的应用 ID，机构模式需指定子商户号
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void terminateContract(String contractId, String terminationNote, GlobalPapayMerchant merchant)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015482">提交扣款</a>。
   * 超时或状态未知时请按订单号查询或等待扣款通知，避免重复扣款。
   *
   * @param request 代扣协议、订单、商户、金额及通知地址
   * @return 扣款结果，请检查交易状态 tradeState
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayTransaction charge(GlobalPapayChargeRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013026988">按微信支付订单号查询扣款</a>。
   *
   * @param transactionId 微信支付订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @return 订单状态和交易详情
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayTransaction queryTransaction(String transactionId, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013026988">按商户订单号查询扣款</a>。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @return 订单状态和交易详情
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayTransaction queryTransactionByOutTradeNo(String outTradeNo, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015496">撤销订单</a>。
   * 成功时无响应体，已支付订单需通过退款接口处理。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构模式必填子商户号，直连传 null
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void reverse(String outTradeNo, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015481">签约与解约通知</a>。
   * 验签并解密后，请核对商户和协议标识。
   * 请按通知 ID 和业务状态幂等处理，重复通知不得重复入账。
   *
   * @param notifyData 未经修改的 HTTP 请求体
   * @param header 微信支付签名头，必填
   * @return 包含通知 ID、事件类型和已解密业务数据的通知
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayContractNotifyResult parseContractNotify(String notifyData, SignatureHeader header)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013015485">扣款结果通知</a>。
   * 调用方须核对商户、协议、订单号、币种及金额。
   * 请按通知 ID 和业务状态幂等处理，重复通知不得重复入账。
   *
   * @param notifyData 未经修改的 HTTP 请求体
   * @param header 微信支付签名头，必填
   * @return 包含通知 ID、事件类型和已解密业务数据的通知
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalPapayTransactionNotifyResult parseTransactionNotify(String notifyData, SignatureHeader header)
    throws WxPayException;
}
