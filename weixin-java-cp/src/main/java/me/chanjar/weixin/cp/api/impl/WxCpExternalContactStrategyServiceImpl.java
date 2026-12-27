package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.cp.api.WxCpExternalContactStrategyService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupInfo;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalTagGroupList;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyCreateRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyEditRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyCreateRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyEditRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyCreateResult;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyList;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyRange;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyTagAddRequest;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContactStrategy.*;

@RequiredArgsConstructor
public class WxCpExternalContactStrategyServiceImpl implements WxCpExternalContactStrategyService {
  private final WxCpService cpService;

  private <T extends WxCpBaseResp> T post(String path, Object request, Class<T> type) throws WxErrorException {
    try {
      String url = cpService.getWxCpConfigStorage().getApiUrl(path);
      String response = cpService.post(url, WxCpGsonBuilder.create().toJson(request));
      WxError error = WxError.fromJson(response, WxType.CP);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxCpGsonBuilder.create().fromJson(response, type);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private JsonObject page(String cursor, Integer limit) {
    JsonObject request = new JsonObject();
    if (cursor != null) {
      request.addProperty("cursor", cursor);
    }
    if (limit != null) {
      request.addProperty("limit", limit);
    }
    return request;
  }

  @Override
  public WxCpStrategyList getCustomerStrategyList(String cursor, Integer limit) throws WxErrorException {
    return post(CUSTOMER_STRATEGY_LIST, page(cursor, limit), WxCpStrategyList.class);
  }

  private JsonObject strategyId(long id) {
    JsonObject request = new JsonObject();
    request.addProperty("strategy_id", id);
    return request;
  }

  @Override
  public WxCpCustomerStrategyInfo getCustomerStrategy(long strategyId) throws WxErrorException {
    return post(CUSTOMER_STRATEGY_GET, strategyId(strategyId), WxCpCustomerStrategyInfo.class);
  }

  @Override
  public WxCpStrategyRange getCustomerStrategyRange(long strategyId, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject request = page(cursor, limit);
    request.addProperty("strategy_id", strategyId);
    return post(CUSTOMER_STRATEGY_GET_RANGE, request, WxCpStrategyRange.class);
  }

  @Override
  public WxCpStrategyCreateResult createCustomerStrategy(WxCpCustomerStrategyCreateRequest request)
    throws WxErrorException {
    return post(CUSTOMER_STRATEGY_CREATE, request, WxCpStrategyCreateResult.class);
  }

  @Override
  public WxCpBaseResp editCustomerStrategy(WxCpCustomerStrategyEditRequest request) throws WxErrorException {
    return post(CUSTOMER_STRATEGY_EDIT, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp deleteCustomerStrategy(long strategyId) throws WxErrorException {
    return post(CUSTOMER_STRATEGY_DEL, strategyId(strategyId), WxCpBaseResp.class);
  }

  @Override
  public WxCpStrategyList getMomentStrategyList(String cursor, Integer limit) throws WxErrorException {
    return post(MOMENT_STRATEGY_LIST, page(cursor, limit), WxCpStrategyList.class);
  }

  @Override
  public WxCpMomentStrategyInfo getMomentStrategy(long strategyId) throws WxErrorException {
    return post(MOMENT_STRATEGY_GET, strategyId(strategyId), WxCpMomentStrategyInfo.class);
  }

  @Override
  public WxCpStrategyRange getMomentStrategyRange(long strategyId, String cursor, Integer limit)
    throws WxErrorException {
    JsonObject request = page(cursor, limit);
    request.addProperty("strategy_id", strategyId);
    return post(MOMENT_STRATEGY_GET_RANGE, request, WxCpStrategyRange.class);
  }

  @Override
  public WxCpStrategyCreateResult createMomentStrategy(WxCpMomentStrategyCreateRequest request)
    throws WxErrorException {
    return post(MOMENT_STRATEGY_CREATE, request, WxCpStrategyCreateResult.class);
  }

  @Override
  public WxCpBaseResp editMomentStrategy(WxCpMomentStrategyEditRequest request) throws WxErrorException {
    return post(MOMENT_STRATEGY_EDIT, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp deleteMomentStrategy(long strategyId) throws WxErrorException {
    return post(MOMENT_STRATEGY_DEL, strategyId(strategyId), WxCpBaseResp.class);
  }

  private JsonObject tagIds(List<String> tagIds, List<String> groupIds) {
    JsonObject request = new JsonObject();
    if (tagIds != null && !tagIds.isEmpty()) {
      request.add("tag_id", WxCpGsonBuilder.create().toJsonTree(tagIds));
    }
    if (groupIds != null && !groupIds.isEmpty()) {
      request.add("group_id", WxCpGsonBuilder.create().toJsonTree(groupIds));
    }
    return request;
  }

  @Override
  public WxCpUserExternalTagGroupList getStrategyTagList(
    Long strategyId, List<String> tagIds, List<String> groupIds) throws WxErrorException {
    JsonObject request = tagIds(groupIds == null || groupIds.isEmpty() ? tagIds : null, groupIds);
    if (strategyId != null) {
      request.addProperty("strategy_id", strategyId);
    }
    return post(GET_STRATEGY_TAG_LIST, request, WxCpUserExternalTagGroupList.class);
  }

  @Override
  public WxCpUserExternalTagGroupInfo addStrategyTag(WxCpStrategyTagAddRequest request) throws WxErrorException {
    return post(ADD_STRATEGY_TAG, request, WxCpUserExternalTagGroupInfo.class);
  }

  @Override
  public WxCpBaseResp editStrategyTag(String id, String name, Long order) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("id", id);
    if (name != null) {
      request.addProperty("name", name);
    }
    if (order != null) {
      request.addProperty("order", order);
    }
    return post(EDIT_STRATEGY_TAG, request, WxCpBaseResp.class);
  }

  @Override
  public WxCpBaseResp deleteStrategyTag(List<String> tagIds, List<String> groupIds) throws WxErrorException {
    JsonObject request = tagIds(tagIds, groupIds);
    if (!request.has("tag_id") && !request.has("group_id")) {
      throw new IllegalArgumentException("标签 ID 和标签组 ID 不可同时为空");
    }
    return post(DEL_STRATEGY_TAG, request, WxCpBaseResp.class);
  }
}
