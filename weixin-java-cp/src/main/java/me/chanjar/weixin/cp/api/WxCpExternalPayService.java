package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayBills;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayFundFlows;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayMerchant;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayPaymentInfo;

/** 企业微信对外收款。自建应用须配置为对外收款可调用接口的应用。 */
public interface WxCpExternalPayService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93666">查询商户号详情</a>。
   * 仅支持自建应用。
   *
   * @param mchId 微信支付商户号，不超过32字节
   * @return 商户名称、绑定状态及已绑定商户的使用范围
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpExternalPayMerchant getMerchant(String mchId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93666">设置已绑定商户号的使用范围</a>。
   * 仅支持自建应用设置已绑定的商户号。
   *
   * @param mchId 微信支付商户号，不超过32字节
   * @param scope 按成员、部门或标签指定的使用范围
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  void setMerchantUseScope(String mchId, WxCpExternalPayMerchant.Scope scope) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/93667">获取对外收款记录</a>。
   * 可见范围过滤后可能不足一页，须按返回的 next_cursor 续查，直至不再返回游标。
   *
   * @param beginTime 开始时间戳，单位秒
   * @param endTime 结束时间戳，单位秒，与开始时间相隔不超过一个月
   * @param payeeUserId 收款成员ID，传null查询全部可见成员
   * @param cursor 上一页游标，首次传null
   * @param limit 每页最多1000条，允许传null
   * @return 收款和退款记录及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpExternalPayBills listBills(
    long beginTime, long endTime, String payeeUserId, String cursor, Integer limit)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95944">获取收款项目的商户单号</a>。
   *
   * @param paymentId 客户端发起对外收款时返回的收款项目单号
   * @return 项目中每笔支付对应的商户单号
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpExternalPayPaymentInfo getPaymentInfo(String paymentId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/98100">获取资金流水</a>。
   * 仅自建应用可查在企业微信开通的商户号。次日上午11点后生成，最长保留3年。
   * 按可见范围过滤后可能不足一页，须根据 next_cursor 续查。
   *
   * @param beginTime 开始时间戳，单位秒，不早于2022年12月1日
   * @param endTime 结束时间戳，单位秒，跨度不超过31天
   * @param mchId 商户号，传null查询所有商户号
   * @param cursor 上一页游标，首次传null
   * @param limit 每页条数，传null默认100，最多200
   * @return 资金流水及下一页游标
   * @throws IllegalArgumentException 请求参数不符合要求
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpExternalPayFundFlows listFundFlows(
    long beginTime, long endTime, String mchId, String cursor, Integer limit) throws WxErrorException;
}
