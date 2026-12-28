package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.partnership.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MarketingPartnershipService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;

/** 代金券和商家券的委托营销授权。 */
@RequiredArgsConstructor
public class MarketingPartnershipServiceImpl implements MarketingPartnershipService {
  private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
  private final WxPayService payService;

  private void checkPartner(MarketingPartner partner) throws WxPayException {
    if (partner == null || !("APPID".equals(partner.getType()) && StringUtils.isNotBlank(partner.getAppid())
      || "MERCHANT".equals(partner.getType()) && StringUtils.isNotBlank(partner.getMerchantId()))) {
      throw new WxPayException("合作方须提供与类型匹配的 AppID 或商户号");
    }
  }

  private void checkStock(AuthorizedStock stock) throws WxPayException {
    if (stock == null || StringUtils.isBlank(stock.getStockId())
      || !("FAVOR_STOCK".equals(stock.getBusinessType()) || "BUSIFAVOR_STOCK".equals(stock.getBusinessType()))) {
      throw new WxPayException("请提供代金券或商家券批次ID和业务类别");
    }
  }

  @Override
  public MarketingPartnership build(
    String idempotencyKey, MarketingPartner partner, AuthorizedStock stock) throws WxPayException {
    if (idempotencyKey == null || !idempotencyKey.matches("[A-Za-z0-9|_*-]+")) {
      throw new WxPayException("Idempotency-Key 只支持英文字母、数字和 | _ * -");
    }
    checkPartner(partner);
    checkStock(stock);
    JsonObject body = new JsonObject();
    body.add("partner", GSON.toJsonTree(partner));
    body.add("authorized_data", GSON.toJsonTree(stock));
    String url = payService.getPayBaseUrl() + "/v3/marketing/partnerships/build";
    HttpPost post = new HttpPost(url);
    post.setHeader("Idempotency-Key", idempotencyKey);
    post.setEntity(new StringEntity(body.toString(), ContentType.APPLICATION_JSON));
    return GSON.fromJson(payService.postV3(url, post), MarketingPartnership.class);
  }

  @Override
  public PartnershipPage list(
    AuthorizedStock stock, MarketingPartner partner, Integer offset, Integer limit) throws WxPayException {
    checkStock(stock);
    if ((offset != null && offset < 0) || (limit != null && (limit < 1 || limit > 50))) {
      throw new WxPayException("页码不能为负，每页数量须为1到50");
    }
    StringBuilder url = new StringBuilder(payService.getPayBaseUrl()).append("/v3/marketing/partnerships");
    url.append("?authorized_data=").append(SensitiveRequestUtils.encodeQueryValue(GSON.toJson(stock)));
    if (partner != null) {
      checkPartner(partner);
      url.append("&partner=").append(SensitiveRequestUtils.encodeQueryValue(GSON.toJson(partner)));
    }
    if (offset != null) {
      url.append("&offset=").append(offset);
    }
    if (limit != null) {
      url.append("&limit=").append(limit);
    }
    return GSON.fromJson(payService.getV3(url.toString()), PartnershipPage.class);
  }
}
