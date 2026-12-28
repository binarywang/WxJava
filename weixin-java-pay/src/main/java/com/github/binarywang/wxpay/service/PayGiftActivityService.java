package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.paygift.*;
import com.github.binarywang.wxpay.exception.WxPayException;

/**
 * 支付有礼存量活动管理。
 * 根据<a href="https://pay.weixin.qq.com/doc/v3/partner/4012072117">产品公告</a>，
 * 旧版活动已停止新增，存量活动仅在有效期内按商户权限管理。
 */
public interface PayGiftActivityService {

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012492967">查询支付有礼活动详情</a>（另见<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012487971">普通商户文档</a>）。
   *
   * @param activityId 存量活动ID
   * @return 活动详情，含发券规则、参与时段和高级设置
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  PayGiftActivity get(String activityId) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012466191">查询支付有礼发券商户</a>（另见<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012466149">普通商户文档</a>）。
   *
   * @param activityId 存量活动ID
   * @param offset 分页页码，可为空
   * @param limit 分页大小，可为空
   * @return 活动ID、发券商户列表及分页信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  PayGiftMerchantPage listMerchants(String activityId, Integer offset, Integer limit) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012466492">查询支付有礼指定商品</a>（另见<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012466448">普通商户文档</a>）。
   *
   * @param activityId 存量活动ID
   * @param offset 分页页码，可为空
   * @param limit 分页大小，可为空
   * @return 活动ID、指定商品列表及分页信息
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  PayGiftGoodsPage listGoods(String activityId, Integer offset, Integer limit) throws WxPayException;

  /**
   * <a href="https://pay.weixin.qq.com/doc/v3/partner/4012466633">终止支付有礼活动</a>（另见<a href="https://pay.weixin.qq.com/doc/v3/merchant/4012466523">普通商户文档</a>）。
   *
   * @param activityId 存量活动ID
   * @return 活动ID和终止时间
   * @throws WxPayException 参数无效或微信支付调用失败
   */
  PayGiftTermination terminate(String activityId) throws WxPayException;
}
