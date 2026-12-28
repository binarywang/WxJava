package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2DeclarationResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2QueryRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2QueryResult;
import com.github.binarywang.wxpay.bean.customs.CustomsV2RedeclareRequest;
import com.github.binarywang.wxpay.bean.customs.CustomsV2RedeclareResult;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 微信支付境内商户 V2 报关。请求使用 XML 和 MD5 签名，无需商户证书。 */
public interface CustomDeclarationV2Service {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011985151">订单附加信息提交接口</a>。
   * 新增时可省略 action_type，修改传 MODIFY。拆单时按子订单填报人民币金额。
   *
   * @param request 订单、海关、可选费用及身份核验信息，请勿记录原文
   * @return 申报状态、实名核对结果以及验核机构流水号
   * @throws WxPayException 参数校验、请求、验签或业务处理失败
   */
  CustomsV2DeclarationResult declare(CustomsV2DeclarationRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011985273">订单附加信息查询接口</a>。
   * 多个订单号同时传入时，微信按子订单号优先于主订单号、微信单号优先于商户单号处理。
   *
   * @param request 海关和至少一个订单号
   * @return 申报明细及验核机构信息，通过 getDetails() 读取明细
   * @throws WxPayException 参数校验、请求、验签或业务处理失败
   */
  CustomsV2QueryResult query(CustomsV2QueryRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v2/merchant/4011985318">订单附加信息重推接口</a>。
   * 须提供原支付订单的至少一个订单号。拆单时还须提供商户子订单号或微信子订单号。
   *
   * @param request 原订单标识、海关及备案号
   * @return 重推后的申报状态、说明及更新时间
   * @throws WxPayException 参数校验、请求、验签或业务处理失败
   */
  CustomsV2RedeclareResult redeclare(CustomsV2RedeclareRequest request) throws WxPayException;
}
