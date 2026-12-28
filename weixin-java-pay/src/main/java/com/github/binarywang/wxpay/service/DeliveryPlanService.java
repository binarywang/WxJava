package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.deliveryplan.*;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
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

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016184594">更新营销投放计划</a>。
   * 复用商品券配置的计划仅可修改推荐语。修改名称会触发重新审核。
   *
   * @param planId 投放计划ID
   * @param outRequestNo 品牌侧唯一修改单号，重试时复用
   * @param changes 修改内容，至少指定一项
   * @return 修改后的投放计划
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  DeliveryPlanResult update(
    String planId, String outRequestNo, DeliveryPlanChanges changes) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016184572">终止营销投放计划</a>。
   * 终止为不可逆操作，成功时微信支付返回 HTTP 204。
   *
   * @param planId 投放计划ID
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  void terminate(String planId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016184598">设置营销投放计划回调地址</a>。
   *
   * @param spMchId 服务商商户号
   * @param notifyUrl 接收投放计划状态变更通知的地址，最长256个字符
   * @return 微信支付返回的通知地址
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  DeliveryPlanNotifyUrl setNotifyUrl(String spMchId, String notifyUrl) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4016168699">解析营销投放计划状态变更通知</a>。
   * 调用方须按通知ID幂等处理，并根据修改时间判断状态先后。
   *
   * @param notifyData 未经修改的原始通知正文
   * @param header 微信支付签名头，四项均必填
   * @return 原始通知及验签、解密后的计划状态
   * @throws WxPayException 验签、解密失败或通知内容不符合预期
   */
  DeliveryPlanNotifyResult parseStatusNotification(
    String notifyData, SignatureHeader header) throws WxPayException;
}
