package com.binarywang.wxjava.store.api.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.JsonObject;
import com.binarywang.wxjava.store.util.JsonUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreVipService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.vip.*;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Vip.*;

/**
 * 微信小店 会员功能接口
 *
 * @author <a href="https://github.com/asushiye">aushiye</a>
 * @link <a href="https://developers.weixin.qq.com/doc/channels/API/vip/access_guide.html">会员功能接口文档</a>
 */

@Slf4j
public class WxStoreVipServiceImpl implements WxStoreVipService {
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreVipServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public VipInfoResponse getVipInfo(String openId, Boolean needPhoneNumber) throws WxErrorException {
    if (StringUtils.isBlank(openId)) {
      throw new IllegalArgumentException("openId不能为空");
    }
    VipInfoParam param = new VipInfoParam(openId, needPhoneNumber);
    return shopService.postSensitive(VIP_USER_INFO_URL, JsonUtils.encode(param), VipInfoResponse.class);
  }

  @Override
  public VipListResponse getVipList(Boolean needPhoneNumber, Integer pageNum, Integer pageSize) throws WxErrorException {
    VipListParam param = new VipListParam(needPhoneNumber, pageNum, pageSize);
    return getVipList(param);
  }

  @Override
  public VipListResponse getVipList(VipListParam param) throws WxErrorException {
    if (param == null || param.getPageSize() == null || param.getPageSize() <= 0) {
      throw new IllegalArgumentException("param与正整数pageSize不能为空");
    }
    return shopService.postSensitive(VIP_USER_LIST_URL, JsonUtils.encode(param), VipListResponse.class);
  }

  @Override
  public VipScoreResponse getVipScore(String openId) throws WxErrorException {
    if (StringUtils.isBlank(openId)) {
      throw new IllegalArgumentException("openId不能为空");
    }
    VipOpenIdParam param = new VipOpenIdParam(openId);
    return shopService.postSensitive(VIP_SCORE_URL, JsonUtils.encode(param), VipScoreResponse.class);
  }

  @Override
  public WxStoreBaseResponse increaseVipScore(String openId, String score, String remark, String requestId) throws WxErrorException {
    if (StringUtils.isBlank(openId) || StringUtils.isBlank(score)) {
      throw new IllegalArgumentException("openId与score不能为空");
    }
    VipScoreParam param = new VipScoreParam(openId, score, remark, requestId);
    return shopService.postSensitive(SCORE_INCREASE_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse decreaseVipScore(String openId, String score, String remark, String requestId) throws WxErrorException {
    if (StringUtils.isBlank(openId) || StringUtils.isBlank(score)) {
      throw new IllegalArgumentException("openId与score不能为空");
    }
    VipScoreParam param = new VipScoreParam(openId, score, remark, requestId);
    return shopService.postSensitive(SCORE_DECREASE_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse updateVipGrade(String openId, Integer score) throws WxErrorException {
    if (StringUtils.isBlank(openId) || score == null) {
      throw new IllegalArgumentException("openId与grade不能为空");
    }
    VipGradeParam param = new VipGradeParam(openId, score);
    return shopService.postSensitive(GRADE_UPDATE_URL, JsonUtils.encode(param), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse addMiniappVip(String sessionId, String openId, MiniappVipInfo info) throws WxErrorException {
    return writeMiniappVip(MINIAPP_VIP_ADD_URL, new MiniappVipWriteRequest(sessionId, openId, info));
  }

  @Override
  public WxStoreBaseResponse updateMiniappVip(String openId, MiniappVipInfo info) throws WxErrorException {
    return writeMiniappVip(MINIAPP_VIP_UPDATE_URL, new MiniappVipWriteRequest(null, openId, info));
  }

  @Override
  public MiniappVipInfoResponse getMiniappVip(String openId) throws WxErrorException {
    return shopService.postSensitive(MINIAPP_VIP_GET_URL, miniappUser(openId), MiniappVipInfoResponse.class);
  }

  @Override
  public MiniappVipListResponse listMiniappVips(long offset, int limit) throws WxErrorException {
    JsonObject request = new JsonObject();
    request.addProperty("offset", offset);
    request.addProperty("limit", limit);
    return shopService.postSensitive(MINIAPP_VIP_LIST_URL, request.toString(), MiniappVipListResponse.class);
  }

  @Override
  public WxStoreBaseResponse deleteMiniappVip(String openId) throws WxErrorException {
    return shopService.postSensitive(MINIAPP_VIP_DELETE_URL, miniappUser(openId), WxStoreBaseResponse.class);
  }

  @Override
  public MiniappVipShopListResponse listMiniappVipShops() throws WxErrorException {
    return shopService.postSensitive(MINIAPP_VIP_SHOP_LIST_URL, "{}", MiniappVipShopListResponse.class);
  }

  @Override
  public VipScoreFlowRecordResponse getVipScoreFlowRecord(VipScoreFlowRecordParam param) throws WxErrorException {
    if (param == null || StringUtils.isBlank(param.getOpenid())
      || param.getPageNum() == null || param.getPageNum() < 1
      || param.getPageSize() == null || param.getPageSize() < 1) {
      throw new IllegalArgumentException("param、openid不能为空且pageNum、pageSize必须大于等于1");
    }
    return shopService.postSensitive(VIP_SCORE_FLOW_RECORD_URL, JsonUtils.encode(param),
      VipScoreFlowRecordResponse.class);
  }

  @Override
  public VipWxaInfoResponse getVipWxaInfo() throws WxErrorException {
    return shopService.postSensitive(VIP_V3_WXA_INFO_GET_URL, "{}", VipWxaInfoResponse.class);
  }

  private WxStoreBaseResponse writeMiniappVip(String url, MiniappVipWriteRequest request) throws WxErrorException {
    return shopService.postSensitive(url, JsonUtils.encode(request), WxStoreBaseResponse.class);
  }

  private static String miniappUser(String openId) {
    JsonObject request = new JsonObject();
    request.addProperty("wxa_openid", openId);
    return request.toString();
  }

  @AllArgsConstructor
  private static class MiniappVipWriteRequest {
    @JsonProperty("session_id")
    private final String sessionId;
    @JsonProperty("wxa_openid")
    private final String openId;
    @JsonProperty("info")
    private final MiniappVipInfo info;
  }
}
