package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingAmount;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingBalance;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingOrder;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiver;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverId;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRefundableAmounts;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRequest;
import com.github.binarywang.wxpay.exception.WxPayException;

import java.io.File;
import java.io.IOException;

/** 境外分账。默认使用境外域名，可通过 apiHostUrl 和 apiHostUrlPath 配置网关。 */
public interface GlobalProfitSharingService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4012354804">分账标记</a>。
   * 必须在下单前使用相同的商户订单号和商户身份标记。目前只支持人民币标价。
   *
   * @param outTradeNo 商户订单号
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void mark(String outTradeNo, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024904">查询剩余待分账金额</a>。
   * 支付成功后资金冻结需要时间，建议在支付后 3 至 5 分钟查询。
   *
   * @param transactionId 原微信支付订单号
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @return 订单金额信息和币种
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingAmount queryRemainingAmount(String transactionId, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024982">查询订单剩余可退款金额</a>。
   * 使用冻结金额退款会相应减少可分账金额。垫付额度还受实时余额限制。
   *
   * @param transactionId 原微信支付订单号
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @return 订单金额信息和币种
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingRefundableAmounts queryRefundableAmounts(String transactionId, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024984">查询可供垫付退款实时金额</a>。
   * 供境外机构查询。实际垫付退款还受单笔订单可用额度限制。
   *
   * @return 出资方、垫付余额和币种
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingBalance queryRefundableBalance() throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025018">获取分账账单文件下载地址</a>。
   * 请在 30 秒内使用 {@link WxPayService#downloadBill(String)} 下载，读取后关闭返回的流。
   *
   * @param billDate 账单日期，格式 yyyy-MM-dd，支持最近 90 天
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @return 短期有效的账单下载地址，请勿记录到日志
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  String getBillDownloadUrl(String billDate, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013025022">获取分账退款账单下载链接</a>。
   * 请在 30 秒内使用 {@link WxPayService#downloadBill(String)} 下载，读取后关闭返回的流。
   *
   * @param billDate 账单日期，格式 yyyy-MM-dd，支持最近 90 天
   * @param subMchId 二级商户号，机构或服务商传 null 查询所有二级商户，直连传 null
   * @return 短期有效的账单下载地址，请勿记录到日志
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  String getRefundBillDownloadUrl(String billDate, String subMchId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024892">请求分账</a>。
   * 支付成功后异步分账。每笔订单最多请求 50 次，每次最多 50 个接收方。
   * 同一次请求重试沿用原分账单号，多次分账须更换分账单号。
   *
   * @param request 订单标识、分账明细及是否解冻剩余资金
   * @return 受理结果，最终状态通过 queryOrder 查询
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingOrder requestSharing(GlobalProfitSharingRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024897">解冻剩余资金</a>。
   * 将剩余未分账金额全部解冻给出资方。不得复用其他分账指令的分账单号。
   *
   * @param transactionId 原微信支付订单号
   * @param outOrderNo 商户分账单号
   * @param description 解冻原因，供账单展示
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @return 解冻受理结果，最终状态通过 queryOrder 查询
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingOrder unfreeze(
    String transactionId, String outOrderNo, String description, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024900">查询分账结果</a>。
   * FINISHED 表示整笔处理完成，各明细还需根据 result 判断是否成功。
   *
   * @param transactionId 原微信支付订单号
   * @param outOrderNo 商户分账单号
   * @param subMchId 机构或服务商传二级商户号，直连传 null
   * @return 分账或解冻状态及各接收方的处理明细
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingOrder queryOrder(String transactionId, String outOrderNo, String subMchId)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024908">添加分账接收方</a>。
   * 按材料要求先上传证明文件。提交个人姓名前须获得用户授权，请勿记录请求对象。
   *
   * @param request 接收方身份、关系及证明文件标识
   * @return 接收关系和审核状态，生效后才可分账
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingReceiver addReceiver(GlobalProfitSharingReceiverRequest request)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024912">查询分账接收方添加结果</a>。
   * 仅可向状态为 EFFECTIVE 的接收方分账。审核未通过时检查 fail_reason。
   *
   * @param receiver 原接收方类型、账号及对应商户和应用标识
   * @return 接收关系状态和审核结果
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  GlobalProfitSharingReceiver queryReceiver(GlobalProfitSharingReceiverId receiver)
    throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013027316">删除分账接收方</a>。
   * 删除后不可继续分给该接收方。接收方身份按接口要求放入 DELETE 请求体，成功无响应体。
   *
   * @param receiver 待删除接收方的身份信息
   * @throws WxPayException 微信支付请求或通知处理失败
   */
  void deleteReceiver(GlobalProfitSharingReceiverId receiver) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/global/v3/zh/4013024913">上传分账证明文件</a>。
   * 用于接收方申请函或合作关系证明。按参数表使用 digest 传递文件 SHA-256 摘要。
   *
   * @param file PDF、JPG、BMP 或 PNG 文件，大小不超过 5 MB
   * @return 微信返回的 file_id，填写到添加接收方请求的相应材料字段
   * @throws IOException 读取文件失败
   * @throws WxPayException 文件不符合要求、请求失败或未返回文件标识
   */
  String uploadFile(File file) throws IOException, WxPayException;
}
