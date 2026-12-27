package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.league.product.*;
import me.chanjar.weixin.common.error.WxErrorException;

/** 微信小店优选联盟商品推广服务。 */
public interface WxStoreLeagueProductService {
  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_batchaddheadsupplieritem.html">批量新增联盟机构推广</a>。
   *
   * @param param 联盟机构账号、推广时间和不超过 20 个互不重复的商品
   * @return 批处理结果，每个商品的操作结果可独立成功或失败
   * @throws WxErrorException 微信接口调用失败
   */
  HeadSupplierBatchAddResponse batchAddHeadSupplierItems(HeadSupplierBatchAddParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_listspupromotionplans.html">获取商品推广计划列表</a>。
   *
   * @param param 商品 ID、可选计划类型和分页条件，每页最多 20 条
   * @return 推广计划列表及分页状态
   * @throws WxErrorException 微信接口调用失败
   */
  PromotionPlanListResponse listSpuPromotionPlans(PromotionPlanListParam param) throws WxErrorException;

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_listspupromotiontalents.html">获取商品推广带货者列表</a>。
   *
   * @param param 商品、推广计划、可选带货者 AppID 和分页条件，每页最多 10 条
   * @return 带货者资料、佣金信息、推广状态和分页状态
   * @throws WxErrorException 微信接口调用失败
   */
  PromotionTalentListResponse listSpuPromotionTalents(PromotionTalentListParam param) throws WxErrorException;
}
