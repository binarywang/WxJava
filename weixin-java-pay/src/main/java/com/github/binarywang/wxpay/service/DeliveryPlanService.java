package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.deliveryplan.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/** 服务商商品券投放计划。 */
public interface DeliveryPlanService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016184554">创建营销投放计划</a>。
   * 自定义配置建议传全六项。限领和起止时间按各字段说明允许省略，最终以微信支付校验为准。
   *
   * @param request 创建参数，品牌侧请求单号须唯一
   * @return 创建的投放计划
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  DeliveryPlanResult create(CreateDeliveryPlanRequest request) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016184563">分页查询营销投放计划</a>。
   *
   * @param brandId 品牌ID
   * @param query 分页和过滤条件，可为空
   * @return 总数及本页投放计划
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  DeliveryPlanPage list(String brandId, DeliveryPlanQuery query) throws WxPayException;
}
