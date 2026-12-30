package com.binarywang.wxjava.store.api;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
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

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_gettalentproductdata.html">获取带货者商品数据列表</a>。
   *
   * @param param 查询参数（含数据类型、页码、页大小及带货者 AppID）
   * @return 带货者商品数据列表与分页标识
   * @throws WxErrorException 微信接口调用失败
   */
  default TalentProductDataListResponse getTalentProductDataList(TalentProductDataListParam param)
    throws WxErrorException {
    throw new UnsupportedOperationException("getTalentProductDataList is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_updatetalent.html">编辑带货者</a>。
   *
   * @param param 请求参数（含带货者 AppID 与操作类型：1-拉黑，2-取消拉黑）
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse updateTalent(TalentUpdateParam param) throws WxErrorException {
    throw new UnsupportedOperationException("updateTalent is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_updatetalent.html">编辑带货者</a>。
   *
   * @param talentAppid   带货者 AppID
   * @param updTalentType 编辑操作类型：1-拉黑带货者，2-取消拉黑带货者
   * @return 操作结果
   * @throws WxErrorException 微信接口调用失败
   */
  default WxStoreBaseResponse updateTalent(String talentAppid, Integer updTalentType) throws WxErrorException {
    TalentUpdateParam param = new TalentUpdateParam();
    param.setTalentAppid(talentAppid);
    param.setUpdTalentType(updTalentType);
    return updateTalent(param);
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoter.html">获取带货者详情信息</a>。
   *
   * @param param 查询参数（talentAppid 与 talentSearchKey 至少传一个）
   * @return 带货者基础信息、数据信息与特征信息
   * @throws IllegalArgumentException param为空且talentAppid与talentSearchKey均为空时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeaguePromoterGetResponse getPromoter(LeaguePromoterGetParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getPromoter is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoterlist.html">获取带货者列表</a>。
   *
   * @param param 分页参数（pageSize 必填且 1..20，pageIndex 可选且 >= 1）
   * @return 带货者列表与分页状态
   * @throws IllegalArgumentException param为空、pageSize不在1..20或pageIndex小于1时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeaguePromoterListResponse listPromoters(LeaguePromoterListParam param) throws WxErrorException {
    throw new UnsupportedOperationException("listPromoters is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/promoter/api_getpromoterlist.html">获取带货者列表</a>。
   *
   * @param pageIndex 页面下标（从 1 开始，可选）
   * @param pageSize  单页带货者数（必填，不超过 20）
   * @return 带货者列表与分页状态
   * @throws IllegalArgumentException pageSize不在1..20或pageIndex小于1时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeaguePromoterListResponse listPromoters(Integer pageIndex, Integer pageSize) throws WxErrorException {
    LeaguePromoterListParam param = new LeaguePromoterListParam();
    param.setPageIndex(pageIndex);
    param.setPageSize(pageSize);
    return listPromoters(param);
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_batchadditem.html">批量新增联盟商品</a>。
   *
   * @param param 批量新增联盟商品参数（type 为 100 或 300，商品列表不超过 20 个且互不重复）
   * @return 每个商品的添加结果列表
   * @throws IllegalArgumentException 参数缺失、type非100/300、商品列表为空/超20/存在重复productId或佣金不在0..90时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeagueItemBatchAddResponse batchAddLeagueItems(LeagueItemBatchAddParam param) throws WxErrorException {
    throw new UnsupportedOperationException("batchAddLeagueItems is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_getitem.html">获取联盟推广计划详情</a>。
   *
   * @param param 获取联盟推广计划详情参数（type 为 100 或 300，productId 为正整数）
   * @return 联盟推广计划详情响应
   * @throws IllegalArgumentException 参数缺失、type 非 100/300 或 productId 非正整数时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeagueItemGetResponse getLeagueItem(LeagueItemGetParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getLeagueItem is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_getitemlist.html">获取联盟商品列表</a>。
   *
   * @param param 获取联盟商品列表参数（pageSize 为 1~100，pageIndex 如传入须大于等于 1）
   * @return 联盟商品列表响应
   * @throws IllegalArgumentException 参数缺失、pageSize 不在 1..100 或 pageIndex 小于 1 时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeagueItemListResponse listLeagueItems(LeagueItemListParam param) throws WxErrorException {
    throw new UnsupportedOperationException("listLeagueItems is not implemented");
  }

  /**
   * <a href="https://developers.weixin.qq.com/doc/store/shop/API/league/item/api_upditem.html">更新联盟推广计划信息</a>。
   *
   * @param param 更新联盟推广计划参数（type 为 100 或 300，operateType 为 1/2/4，编辑并上架时 ratio 为 0~90）
   * @return 更新推广计划响应（含 promotionPlanId 与 failTalentAppids）
   * @throws IllegalArgumentException 必填参数缺失、操作类型非法、佣金超出 0..90、达人列表超 20 或结束时间早于开始时间时抛出
   * @throws WxErrorException         微信接口调用失败
   */
  default LeagueItemUpdateResponse updateLeagueItem(LeagueItemUpdateParam param) throws WxErrorException {
    throw new UnsupportedOperationException("updateLeagueItem is not implemented");
  }
}
