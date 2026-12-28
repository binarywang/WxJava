package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.deliveryplan.*;
import com.github.binarywang.wxpay.bean.notify.OriginNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.DeliveryPlanService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.util.StringJoiner;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/** 服务商商品券投放计划。 */
@RequiredArgsConstructor
public class DeliveryPlanServiceImpl implements DeliveryPlanService {
  private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
  private final WxPayService payService;

  private void checkRequestNo(String requestNo) throws WxPayException {
    if (requestNo == null || !requestNo.matches("[A-Za-z0-9_-]{6,40}")) {
      throw new WxPayException("请求单号须为6至40位字母、数字、下划线或短横线");
    }
  }

  @Override
  public DeliveryPlanResult create(CreateDeliveryPlanRequest request) throws WxPayException {
    if (request == null || StringUtils.isAnyBlank(request.getBrandId(), request.getProductCouponId())
      || request.getReuseCouponConfig() == null) {
      throw new WxPayException("须提供品牌ID、商品券ID和是否复用配置");
    }
    checkRequestNo(request.getOutRequestNo());
    String mode = request.getUsageMode();
    if (mode == null || "SINGLE".equals(mode)) {
      if (StringUtils.isBlank(request.getStockId()) || request.getStockBundleId() != null) {
        throw new WxPayException("单券模式须填写批次ID且不能填写批次组ID");
      }
    } else if ("PROGRESSIVE_BUNDLE".equals(mode)) {
      if (StringUtils.isBlank(request.getStockBundleId()) || request.getStockId() != null) {
        throw new WxPayException("多次优惠模式须填写批次组ID且不能填写批次ID");
      }
    } else {
      throw new WxPayException("不支持的商品券使用模式");
    }
    if (!request.getReuseCouponConfig()
      && (StringUtils.isBlank(request.getPlanName()) || request.getTotalCount() == null)) {
      throw new WxPayException("自定义配置须提供计划名称和总库存");
    }
    String url = payService.getPayBaseUrl() + "/v3/marketing/partner/delivery-plan/delivery-plans";
    return GSON.fromJson(payService.postV3(url, GSON.toJson(request)), DeliveryPlanResult.class);
  }

  private String pathId(String id) throws WxPayException {
    if (StringUtils.isBlank(id) || ".".equals(id) || "..".equals(id)) {
      throw new WxPayException("路径中的标识不能为空或相对路径");
    }
    return SensitiveRequestUtils.encodeQueryValue(id).replace("+", "%20");
  }

  @Override
  public DeliveryPlanPage list(String brandId, DeliveryPlanQuery query) throws WxPayException {
    String path = String.format("/v3/marketing/partner/delivery-plan/delivery-plans/%s/delivery-plans", pathId(brandId));
    StringJoiner params = new StringJoiner("&", "?", "").setEmptyValue("");
    if (query != null) {
      Integer size = query.getPageSize();
      Integer offset = query.getOffset();
      if ((size != null && (size < 1 || size > 50)) || (offset != null && offset < 0)) {
        throw new WxPayException("每页数量须为1到50，偏移量不能为负");
      }
      if (size != null) {
        params.add("page_size=" + size);
      }
      if (offset != null) {
        params.add("offset=" + offset);
      }
      if (query.getPlanState() != null) {
        params.add("plan_state=" + SensitiveRequestUtils.encodeQueryValue(query.getPlanState()));
      }
      if (query.getAuditState() != null) {
        params.add("audit_state=" + SensitiveRequestUtils.encodeQueryValue(query.getAuditState()));
      }
      if (query.getPlanId() != null) {
        params.add("plan_id=" + SensitiveRequestUtils.encodeQueryValue(query.getPlanId()));
      }
    }
    return GSON.fromJson(payService.getV3(payService.getPayBaseUrl() + path + params), DeliveryPlanPage.class);
  }

  @Override
  public DeliveryPlanResult update(
    String planId, String outRequestNo, DeliveryPlanChanges changes) throws WxPayException {
    checkRequestNo(outRequestNo);
    if (changes == null) {
      throw new WxPayException("请指定修改内容");
    }
    JsonObject content = GSON.toJsonTree(changes).getAsJsonObject();
    if (content.size() == 0) {
      throw new WxPayException("请至少指定一项修改内容");
    }
    JsonObject body = new JsonObject();
    body.add("modify_content", content);
    body.addProperty("out_request_no", outRequestNo);
    String path = String.format("/v3/marketing/partner/delivery-plan/delivery-plans/%s", pathId(planId));
    return GSON.fromJson(payService.patchV3(payService.getPayBaseUrl() + path, body.toString()), DeliveryPlanResult.class);
  }

  @Override
  public void terminate(String planId) throws WxPayException {
    String path = String.format("/v3/marketing/partner/delivery-plan/delivery-plans/%s/terminate", pathId(planId));
    payService.postV3(payService.getPayBaseUrl() + path, "");
  }

  @Override
  public DeliveryPlanNotifyUrl setNotifyUrl(String spMchId, String notifyUrl) throws WxPayException {
    if (StringUtils.isBlank(notifyUrl) || notifyUrl.length() > 256) {
      throw new WxPayException("回调地址不能为空且最长256个字符");
    }
    String path = String.format("/v3/marketing/partner/delivery-plan/%s/notify-url", pathId(spMchId));
    String data = GSON.toJson(new DeliveryPlanNotifyUrl().setNotifyUrl(notifyUrl));
    return GSON.fromJson(payService.postV3(payService.getPayBaseUrl() + path, data), DeliveryPlanNotifyUrl.class);
  }

  @Override
  public DeliveryPlanNotifyResult parseStatusNotification(
    String notifyData, SignatureHeader header) throws WxPayException {
    if (header == null || StringUtils.isAnyBlank(header.getSerial(), header.getSignature(),
      header.getNonce(), header.getTimeStamp(), notifyData)) {
      throw new WxPayException("投放计划通知正文和签名头不能为空");
    }
    DeliveryPlanNotifyResult notify = payService.baseParseOrderNotifyV3Result(
      notifyData, header, DeliveryPlanNotifyResult.class, DeliveryPlanEvent.class);
    OriginNotifyResponse raw = notify.getRawData();
    DeliveryPlanEvent event = notify.getResult();
    if (!"DELIVERY_PLAN.CHANGE".equals(raw.getEventType()) || !"encrypt-resource".equals(raw.getResourceType())
      || !"delivery_plan".equals(raw.getResource().getOriginalType())
      || !"AEAD_AES_256_GCM".equals(raw.getResource().getAlgorithm())
      || event == null || StringUtils.isAnyBlank(raw.getId(), event.getPlanId(), event.getPlanState(),
        event.getAuditState(), event.getModifyTime()) || event.getChangeReason() == null) {
      throw new WxPayException("投放计划通知类型或内容不符合预期");
    }
    return notify;
  }
}
