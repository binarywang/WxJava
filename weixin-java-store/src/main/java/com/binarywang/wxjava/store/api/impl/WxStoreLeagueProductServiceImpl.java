package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreLeagueProductService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.league.product.*;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.LeagueProduct;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.apache.commons.lang3.StringUtils;

import java.util.HashSet;
import java.util.Set;

/** 微信小店优选联盟商品推广服务实现。 */
@RequiredArgsConstructor
public class WxStoreLeagueProductServiceImpl implements WxStoreLeagueProductService {
  private final BaseWxStoreServiceImpl<?, ?> service;

  @Override
  public HeadSupplierBatchAddResponse batchAddHeadSupplierItems(HeadSupplierBatchAddParam param) throws WxErrorException {
    return post(LeagueProduct.BATCH_ADD_HEAD_SUPPLIER_ITEMS, param, HeadSupplierBatchAddResponse.class);
  }

  @Override
  public PromotionPlanListResponse listSpuPromotionPlans(PromotionPlanListParam param) throws WxErrorException {
    return post(LeagueProduct.LIST_PROMOTION_PLANS, param, PromotionPlanListResponse.class);
  }

  @Override
  public PromotionTalentListResponse listSpuPromotionTalents(PromotionTalentListParam param) throws WxErrorException {
    return post(LeagueProduct.LIST_PROMOTION_TALENTS, param, PromotionTalentListResponse.class);
  }

  @Override
  public TalentProductDataListResponse getTalentProductDataList(TalentProductDataListParam param)
    throws WxErrorException {
    if (param == null || param.getGetDataType() == null
      || (param.getGetDataType() != 1 && param.getGetDataType() != 2)
      || param.getPageIndex() == null || param.getPageIndex() < 1
      || param.getPageSize() == null || param.getPageSize() < 1 || param.getPageSize() > 20
      || StringUtils.isBlank(param.getTalentAppid())) {
      throw new IllegalArgumentException(
        "param、getDataType(1或2)、pageIndex(>=1)、pageSize(1..20)与talentAppid不能为空");
    }
    return postSensitive(LeagueProduct.GET_TALENT_PRODUCT_DATA_LIST, param, TalentProductDataListResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateTalent(TalentUpdateParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getTalentAppid())
      || param.getUpdTalentType() == null
      || (param.getUpdTalentType() != 1 && param.getUpdTalentType() != 2)) {
      throw new IllegalArgumentException("param、talentAppid与updTalentType(1或2)不能为空");
    }
    return postSensitive(LeagueProduct.UPDATE_TALENT, param, WxStoreBaseResponse.class);
  }

  @Override
  public LeaguePromoterGetResponse getPromoter(LeaguePromoterGetParam param) throws WxErrorException {
    if (param == null || (StringUtils.isBlank(param.getTalentAppid())
      && StringUtils.isBlank(param.getTalentSearchKey()))) {
      throw new IllegalArgumentException("param与talentAppid/talentSearchKey不能同时为空");
    }
    return postSensitive(LeagueProduct.GET_PROMOTER, param, LeaguePromoterGetResponse.class);
  }

  @Override
  public LeaguePromoterListResponse listPromoters(LeaguePromoterListParam param) throws WxErrorException {
    if (param == null || param.getPageSize() == null || param.getPageSize() < 1 || param.getPageSize() > 20
      || (param.getPageIndex() != null && param.getPageIndex() < 1)) {
      throw new IllegalArgumentException("param与pageSize(1..20)不能为空且pageIndex(如传入)必须大于等于1");
    }
    return postSensitive(LeagueProduct.LIST_PROMOTERS, param, LeaguePromoterListResponse.class);
  }

  @Override
  public LeagueItemBatchAddResponse batchAddLeagueItems(LeagueItemBatchAddParam param) throws WxErrorException {
    if (param == null || param.getType() == null
      || (param.getType() != 100 && param.getType() != 300)
      || param.getList() == null || param.getList().isEmpty() || param.getList().size() > 20) {
      throw new IllegalArgumentException("param、type(100或300)与非空商品列表(<=20)不能为空");
    }
    Set<Long> seenIds = new HashSet<>(param.getList().size());
    for (LeagueItemBatchAddParam.ItemInfo item : param.getList()) {
      if (item == null || item.getProductId() == null || item.getProductId() <= 0L
        || item.getRatio() == null || item.getRatio() < 0 || item.getRatio() > 90) {
        throw new IllegalArgumentException("商品productId必须为正整数且ratio必须在0到90之间");
      }
      if (!seenIds.add(item.getProductId())) {
        throw new IllegalArgumentException("批量新增联盟商品productId不能重复");
      }
    }
    if (param.getBeginTime() != null && param.getEndTime() != null && param.getEndTime() < param.getBeginTime()) {
      throw new IllegalArgumentException("endTime不能小于beginTime");
    }
    return postSensitive(LeagueProduct.BATCH_ADD_LEAGUE_ITEMS, param, LeagueItemBatchAddResponse.class);
  }

  @Override
  public LeagueItemGetResponse getLeagueItem(LeagueItemGetParam param) throws WxErrorException {
    if (param == null || param.getType() == null
      || (param.getType() != 100 && param.getType() != 300)
      || param.getProductId() == null || param.getProductId() <= 0L) {
      throw new IllegalArgumentException("param、type(100或300)与正整数productId不能为空");
    }
    return postSensitive(LeagueProduct.GET_LEAGUE_ITEM, param, LeagueItemGetResponse.class);
  }

  @Override
  public LeagueItemListResponse listLeagueItems(LeagueItemListParam param) throws WxErrorException {
    if (param == null || param.getPageSize() == null || param.getPageSize() < 1 || param.getPageSize() > 100
      || (param.getPageIndex() != null && param.getPageIndex() < 1)) {
      throw new IllegalArgumentException("param与pageSize(1..100)不能为空且pageIndex(如传入)必须大于等于1");
    }
    return postSensitive(LeagueProduct.LIST_LEAGUE_ITEMS, param, LeagueItemListResponse.class);
  }

  @Override
  public LeagueItemUpdateResponse updateLeagueItem(LeagueItemUpdateParam param) throws WxErrorException {
    if (param == null || param.getType() == null
      || (param.getType() != 100 && param.getType() != 300)
      || param.getProductId() == null || param.getProductId() <= 0L
      || param.getPromotionPlanId() == null || param.getPromotionPlanId() <= 0L
      || param.getOperateType() == null
      || (param.getOperateType() != 1 && param.getOperateType() != 2 && param.getOperateType() != 4)) {
      throw new IllegalArgumentException("param、type(100/300)、正整数productId/promotionPlanId与operateType(1/2/4)不能为空");
    }
    if (param.getOperateType() == 1
      && (param.getRatio() == null || param.getRatio() < 0 || param.getRatio() > 90)) {
      throw new IllegalArgumentException("operateType为1(编辑并上架)时ratio必填且必须在0到90之间");
    }
    if (param.getRatio() != null && (param.getRatio() < 0 || param.getRatio() > 90)) {
      throw new IllegalArgumentException("ratio必须在0到90之间");
    }
    LeagueItemUpdateParam.ExclusiveInfo info = param.getExclusiveInfo();
    if (info != null) {
      if (info.getBeginTime() != null && info.getEndTime() != null && info.getEndTime() < info.getBeginTime()) {
        throw new IllegalArgumentException("endTime不能小于beginTime");
      }
      if ((info.getAddTalentAppids() != null && info.getAddTalentAppids().size() > 20)
        || (info.getDelTalentAppids() != null && info.getDelTalentAppids().size() > 20)) {
        throw new IllegalArgumentException("新增或删除达人列表数量均不能超过20个");
      }
    }
    return postSensitive(LeagueProduct.UPDATE_LEAGUE_ITEM, param, LeagueItemUpdateResponse.class);
  }

  private <T extends WxStoreBaseResponse> T post(String url, Object body, Class<T> type) throws WxErrorException {
    String response = service.executeWithoutLog(SimplePostRequestExecutor.create(service), url, JsonUtils.encode(body));
    T result = JsonUtils.decodeWithoutLog(response, type);
    return result == null ? ResponseUtils.internalError(type) : result;
  }

  private <T extends WxStoreBaseResponse> T postSensitive(String url, Object body, Class<T> type)
    throws WxErrorException {
    try {
      return post(url, body, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
