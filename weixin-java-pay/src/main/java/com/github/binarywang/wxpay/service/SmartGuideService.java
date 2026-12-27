package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.smartguide.SmartGuideAssignRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideQueryRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideQueryResult;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideRegisterRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideRegisterResult;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideUpdateRequest;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 支付即服务。服务商代特约商户调用时需提供 sub_mchid。 */
public interface SmartGuideService {

  /**
   * 服务人员查询（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012535123">普通商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012688558">服务商</a>）。
   *
   * @param request 门店、查询条件及分页信息
   * @return 服务人员列表，姓名和手机号码已解密
   * @throws WxPayException 调用微信支付失败
   */
  SmartGuideQueryResult queryGuides(SmartGuideQueryRequest request) throws WxPayException;

  /**
   * 服务人员注册（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012535138">普通商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012688564">服务商</a>）。
   *
   * @param request 注册信息，姓名和手机号码传明文
   * @return 服务人员标识
   * @throws WxPayException 调用微信支付失败
   */
  SmartGuideRegisterResult registerGuide(SmartGuideRegisterRequest request) throws WxPayException;

  /**
   * 服务人员更新（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012535160">普通商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012688570">服务商</a>）。
   *
   * @param guideId 服务人员标识
   * @param request 待更新的字段，姓名和手机号码传明文
   * @throws WxPayException 调用微信支付失败
   */
  void updateGuide(String guideId, SmartGuideUpdateRequest request) throws WxPayException;

  /**
   * 服务人员分配（<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012535161">普通商户</a>、<a href="https://pay.weixin.qq.com/doc/v3/partner/4012474145">服务商</a>）。须在下单后、支付完成前调用。
   *
   * @param guideId 服务人员标识
   * @param request 商户订单信息
   * @throws WxPayException 调用微信支付失败
   */
  void assignGuide(String guideId, SmartGuideAssignRequest request) throws WxPayException;
}
