package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayMerchant;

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
}
