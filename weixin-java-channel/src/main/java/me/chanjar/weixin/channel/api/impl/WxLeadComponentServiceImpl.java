package me.chanjar.weixin.channel.api.impl;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.channel.api.WxLeadComponentService;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadInfoByComponentRequest;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadsComponentIdRequest;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadsComponentPromoteRecordRequest;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadsInfoByRequestIdRequest;
import me.chanjar.weixin.channel.bean.lead.component.request.GetLeadsRequestIdRequest;
import me.chanjar.weixin.channel.bean.lead.component.response.GetLeadsComponentIdResponse;
import me.chanjar.weixin.channel.bean.lead.component.response.GetLeadsComponentPromoteRecordResponse;
import me.chanjar.weixin.channel.bean.lead.component.response.GetLeadsRequestIdResponse;
import me.chanjar.weixin.channel.bean.lead.component.response.LeadInfoResponse;
import me.chanjar.weixin.channel.util.JsonUtils;
import me.chanjar.weixin.channel.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import org.apache.commons.lang3.ObjectUtils;

import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.LeadComponent.GET_LEADS_COMPONENT_ID;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.LeadComponent.GET_LEADS_COMPONENT_PROMOTE_RECORD;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.LeadComponent.GET_LEADS_INFO_BY_COMPONENT_ID;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.LeadComponent.GET_LEADS_INFO_BY_REQUEST_ID;
import static me.chanjar.weixin.channel.constant.WxChannelApiUrlConstants.LeadComponent.GET_LEADS_REQUEST_ID;

/**
 * 视频号助手 留资组件管理服务
 * @author imyzt
 * @date 2024/01/27
 */
@RequiredArgsConstructor
@Slf4j
public class WxLeadComponentServiceImpl implements WxLeadComponentService {

  /** 微信商店服务 */
  private final BaseWxChannelServiceImpl<?, ?> shopService;
  private final ObjectMapper objectMapper = new ObjectMapper();
  @Override
  public LeadInfoResponse getLeadsInfoByComponentId(GetLeadInfoByComponentRequest req) throws WxErrorException {
    if (req == null) {
      throw new IllegalArgumentException("req不能为空");
    }
    req.setVersion(ObjectUtils.defaultIfNull(req.getVersion(), 1));
    return this.executeLeadInfoRequest(GET_LEADS_INFO_BY_COMPONENT_ID, req);
  }

  @Override
  public LeadInfoResponse getLeadsInfoByRequestId(GetLeadsInfoByRequestIdRequest req) throws WxErrorException {
    if (req == null) {
      throw new IllegalArgumentException("req不能为空");
    }
    req.setVersion(ObjectUtils.defaultIfNull(req.getVersion(), 1));
    return this.executeLeadInfoRequest(GET_LEADS_INFO_BY_REQUEST_ID, req);
  }

  private LeadInfoResponse executeLeadInfoRequest(String url, Object req) throws WxErrorException {
    try {
      String resJson = shopService.executeWithoutLog(
        SimplePostRequestExecutor.create(shopService), url, JsonUtils.encode(req));
      return this.convertLeadInfoResponse(resJson);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public GetLeadsRequestIdResponse getLeadsRequestId(GetLeadsRequestIdRequest req) throws WxErrorException {
    String resJson = shopService.post(GET_LEADS_REQUEST_ID, req);
    return ResponseUtils.decode(resJson, GetLeadsRequestIdResponse.class);
  }

  @Override
  public GetLeadsComponentPromoteRecordResponse getLeadsComponentPromoteRecord(GetLeadsComponentPromoteRecordRequest req) throws WxErrorException {
    String resJson = shopService.post(GET_LEADS_COMPONENT_PROMOTE_RECORD, req);
    return ResponseUtils.decode(resJson, GetLeadsComponentPromoteRecordResponse.class);
  }

  @Override
  public GetLeadsComponentIdResponse getLeadsComponentId(GetLeadsComponentIdRequest req) throws WxErrorException {
    String resJson = shopService.post(GET_LEADS_COMPONENT_ID, req);
    return ResponseUtils.decode(resJson, GetLeadsComponentIdResponse.class);
  }

  /**
   * 微信返回的数据中, user_data和leads_data均为字符串包裹的非标准JSON结构, 为方便业务使用避免踩坑此处做好解析
   */
  private LeadInfoResponse convertLeadInfoResponse(String resJson) throws WxErrorException {
    if (resJson == null || resJson.trim().isEmpty()) {
      return ResponseUtils.internalError(LeadInfoResponse.class);
    }
    try {
      JsonNode root = objectMapper.readTree(resJson);
      if (root == null || !root.isObject()) {
        return ResponseUtils.internalError(LeadInfoResponse.class);
      }
      ObjectNode rootNode = (ObjectNode) root;
      JsonNode userDataRaw = rootNode.get("user_data");
      if (userDataRaw != null && userDataRaw.isArray()) {
        ArrayNode convertedUserDataArray = objectMapper.createArrayNode();
        for (JsonNode userDataEle : userDataRaw) {
          JsonNode userDataNode = userDataEle.isTextual()
            ? objectMapper.readTree(userDataEle.asText()) : userDataEle;
          if (userDataNode != null && userDataNode.isObject()) {
            ObjectNode userDataJsonNode = (ObjectNode) userDataNode;
            JsonNode leadsDataRaw = userDataJsonNode.get("leads_data");
            if (leadsDataRaw != null && leadsDataRaw.isTextual()) {
              userDataJsonNode.set("leads_data", objectMapper.readTree(leadsDataRaw.asText()));
            }
            convertedUserDataArray.add(userDataJsonNode);
          }
        }
        rootNode.set("user_data", convertedUserDataArray);
      }
      String json = objectMapper.writeValueAsString(rootNode);
      LeadInfoResponse decoded = JsonUtils.decodeWithoutLog(json, LeadInfoResponse.class);
      return decoded == null ? ResponseUtils.internalError(LeadInfoResponse.class) : decoded;
    } catch (JsonProcessingException e) {
      throw new WxErrorException("留资数据解析失败");
    }
  }

}
