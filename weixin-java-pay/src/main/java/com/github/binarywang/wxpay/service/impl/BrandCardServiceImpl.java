package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandcard.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandCardService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import org.apache.commons.lang3.StringUtils;

/** 服务商商家名片配置和交易连接规则。 */
@RequiredArgsConstructor
public class BrandCardServiceImpl implements BrandCardService {
  private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
  private final WxPayService payService;

  private void checkBrand(String brandId) throws WxPayException {
    if (StringUtils.isBlank(brandId) || brandId.length() > 20) {
      throw new WxPayException("品牌ID不能为空且不能超过20个字符");
    }
  }

  private void checkCode(String code) throws WxPayException {
    if (code == null || !code.matches("[A-Za-z0-9_]{1,128}")) {
      throw new WxPayException("业务申请编号须为1至128位数字、字母或下划线");
    }
  }

  private void checkCustomerService(BrandCardConfig.CustomerService service) throws WxPayException {
    if (service == null || StringUtils.isBlank(service.getCustomerServiceType())) {
      throw new WxPayException("须配置品牌客服");
    }
    String type = service.getCustomerServiceType();
    switch (type) {
      case "SERVICE_PHONE":
        if (StringUtils.isBlank(service.getCustomerServicePhone())) {
          throw new WxPayException("电话客服须提供客服电话");
        }
        break;
      case "MINI_PROGRAM":
      case "CUSTOMIZE_MP":
        if (StringUtils.isBlank(service.getAppid())
          || ("CUSTOMIZE_MP".equals(type) && StringUtils.isBlank(service.getCustomerServicePath()))) {
          throw new WxPayException("小程序客服须提供AppID，自建客服还须提供路径");
        }
        break;
      case "WECOM":
      case "CUSTOMIZE_WEB":
        if (StringUtils.isBlank(service.getCustomerServicePath())) {
          throw new WxPayException("请提供客服路径");
        }
        break;
      default:
        throw new WxPayException("不支持的品牌客服类型");
    }
  }

  private void checkServices(List<BrandCardConfig.ServiceItem> services) throws WxPayException {
    if (services == null || services.isEmpty()) {
      return;
    }
    if (services.size() < 2 || services.size() > 15) {
      throw new WxPayException("服务列表须留空或填写2至15项");
    }
    Map<String, Integer> sizes = new HashMap<>();
    for (BrandCardConfig.ServiceItem item : services) {
      if (item == null || StringUtils.isAnyBlank(item.getServiceClassifyName(), item.getServiceName(),
        item.getServiceJumpType(), item.getServiceJumpPath())) {
        throw new WxPayException("须提供服务分类、名称、跳转类型和路径");
      }
      if (sizes.merge(item.getServiceClassifyName(), 1, Integer::sum) > 5 || sizes.size() > 3) {
        throw new WxPayException("最多配置3类服务，每类最多5项");
      }
      if ("JUMP_MINI_PROGRAM".equals(item.getServiceJumpType())) {
        if (StringUtils.isBlank(item.getAppid())) {
          throw new WxPayException("跳转小程序须提供AppID");
        }
      } else if (!"JUMP_WEB_PAGE".equals(item.getServiceJumpType())
        || !StringUtils.startsWithIgnoreCase(item.getServiceJumpPath(), "https://")) {
        throw new WxPayException("网页跳转须使用HTTPS地址");
      }
    }
  }

  @Override
  public BrandCardPreview submitConfig(BrandCardConfig config) throws WxPayException {
    if (config == null) {
      throw new WxPayException("须提供完整的名片配置");
    }
    checkBrand(config.getBrandId());
    checkCode(config.getBusinessCode());
    if (config.getBrandMiniProgramInfo() != null && StringUtils.isBlank(config.getBrandMiniProgramInfo().getAppid())) {
      throw new WxPayException("配置头部小程序时须指定AppID");
    }
    checkCustomerService(config.getBrandCustomerService());
    checkServices(config.getServiceList());
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-configs";
    return GSON.fromJson(payService.postV3(url, GSON.toJson(config)), BrandCardPreview.class);
  }

  private void checkApplication(BrandCardApplication application) throws WxPayException {
    if (application == null) {
      throw new WxPayException("须提供名片配置申请标识");
    }
    checkBrand(application.getBrandId());
    String id = application.getApplymentId();
    String code = application.getBusinessCode();
    if ((code == null) == (id == null)) {
      throw new WxPayException("业务申请编号和微信支付申请单号须二选一");
    }
    if (code != null) {
      checkCode(code);
    } else if (StringUtils.isBlank(id) || id.length() > 25) {
      throw new WxPayException("微信支付申请单号不能为空且不能超过25个字符");
    }
  }

  @Override
  public BrandCardPublication publishConfig(
    BrandCardApplication application, String publishType, String scheduledPublishTime)
    throws WxPayException {
    checkApplication(application);
    if ("SCHEDULED_PUBLISH".equals(publishType)) {
      if (StringUtils.isBlank(scheduledPublishTime)) {
        throw new WxPayException("定时发布须提供发布时间");
      }
    } else if (!"IMMEDIATE_PUBLISH".equals(publishType) || scheduledPublishTime != null) {
      throw new WxPayException("请指定有效的发布方式，即时发布不填写定时时间");
    }
    JsonObject data = GSON.toJsonTree(application).getAsJsonObject();
    data.addProperty("publish_type", publishType);
    if (scheduledPublishTime != null) {
      data.addProperty("scheduled_publish_time", scheduledPublishTime);
    }
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-configs/publish";
    return GSON.fromJson(payService.postV3(url, data.toString()), BrandCardPublication.class);
  }

  @Override
  public BrandCardConfigStatus cancelConfig(BrandCardApplication application) throws WxPayException {
    checkApplication(application);
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-configs/cancel-applyment";
    return GSON.fromJson(payService.postV3(url, GSON.toJson(application)), BrandCardConfigStatus.class);
  }

  private String applicationQuery(BrandCardApplication application) throws WxPayException {
    checkApplication(application);
    String brand = "?brand_id=" + SensitiveRequestUtils.encodeQueryValue(application.getBrandId());
    if (application.getBusinessCode() != null) {
      return brand + "&business_code=" + application.getBusinessCode();
    }
    return brand + "&applyment_id=" + SensitiveRequestUtils.encodeQueryValue(application.getApplymentId());
  }

  @Override
  public BrandCardConfigStatus queryConfig(BrandCardApplication application) throws WxPayException {
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-configs" + applicationQuery(application);
    return GSON.fromJson(payService.getV3(url), BrandCardConfigStatus.class);
  }

  @Override
  public BrandCardPreview getPreviewUrl(BrandCardApplication application) throws WxPayException {
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-configs/preview-url" + applicationQuery(application);
    return GSON.fromJson(payService.getV3(url), BrandCardPreview.class);
  }

  private void checkLink(BrandCardLink link) throws WxPayException {
    if (link == null || StringUtils.isBlank(link.getPaymentScene())) {
      throw new WxPayException("须指定交易场景");
    }
    checkBrand(link.getBrandId());
    String appId = link.getAppid();
    String mchId = link.getCardLinkMchid();
    String serviceId = link.getServiceId();
    switch (link.getPaymentScene()) {
      case "MINI_PROGRAM":
        if (StringUtils.isBlank(appId) || (mchId != null && StringUtils.isBlank(mchId)) || serviceId != null) {
          throw new WxPayException("小程序支付须提供AppID，收银类小程序还须提供商户号，不能填写服务ID");
        }
        break;
      case "APP":
        if (StringUtils.isBlank(appId) || mchId != null || serviceId != null) {
          throw new WxPayException("APP支付仅支持填写AppID");
        }
        break;
      case "PAYMENT_CODE":
        if (StringUtils.isBlank(mchId) || appId != null || serviceId != null) {
          throw new WxPayException("付款码支付仅支持填写商户号");
        }
        break;
      case "PAYMENT_SCORE":
        if (serviceId == null || !serviceId.matches("[0-9]{32}") || appId != null || mchId != null) {
          throw new WxPayException("支付分支付仅支持填写32位数字的服务ID");
        }
        break;
      default:
        throw new WxPayException("不支持的交易连接名片场景");
    }
  }

  @Override
  public BrandCardLinkApplication applyLink(String businessCode, BrandCardLink link) throws WxPayException {
    checkCode(businessCode);
    checkLink(link);
    JsonObject body = GSON.toJsonTree(link, BrandCardLink.class).getAsJsonObject();
    body.addProperty("business_code", businessCode);
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-links";
    return GSON.fromJson(payService.postV3(url, body.toString()), BrandCardLinkApplication.class);
  }

  @Override
  public BrandCardLink unbindLink(BrandCardLink link) throws WxPayException {
    checkLink(link);
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-links/unbind-card-link";
    String data = GSON.toJson(link, BrandCardLink.class);
    return GSON.fromJson(payService.postV3(url, data), BrandCardLink.class);
  }

  @Override
  public BrandCardLinkApplication cancelLink(String brandId, String businessCode) throws WxPayException {
    checkBrand(brandId);
    checkCode(businessCode);
    JsonObject body = new JsonObject();
    body.addProperty("business_code", businessCode);
    body.addProperty("brand_id", brandId);
    String url = payService.getPayBaseUrl() + "/v3/brand/card/card-links/cancel-applyment";
    return GSON.fromJson(payService.postV3(url, body.toString()), BrandCardLinkApplication.class);
  }

  @Override
  public BrandCardLinkPage listActiveLinks(
    String brandId, String paymentScene, Integer pageIndex, Integer pageSize) throws WxPayException {
    checkBrand(brandId);
    if ((pageIndex != null && pageIndex < 1) || (pageSize != null && (pageSize < 1 || pageSize > 50))) {
      throw new WxPayException("生效规则页码从1开始，每页数量须为1到50");
    }
    StringBuilder url = new StringBuilder(payService.getPayBaseUrl()).append("/v3/brand/card/card-links");
    url.append("?brand_id=").append(SensitiveRequestUtils.encodeQueryValue(brandId));
    if (paymentScene != null) {
      url.append("&payment_scene=").append(SensitiveRequestUtils.encodeQueryValue(paymentScene));
    }
    if (pageIndex != null) {
      url.append("&page_index=").append(pageIndex);
    }
    if (pageSize != null) {
      url.append("&page_size=").append(pageSize);
    }
    return GSON.fromJson(payService.getV3(url.toString()), BrandCardLinkPage.class);
  }

  @Override
  public BrandCardLinkApplication queryLinkApplication(String brandId, String businessCode) throws WxPayException {
    checkBrand(brandId);
    checkCode(businessCode);
    String path = String.format("/v3/brand/card/card-links/business-code/%s", businessCode);
    String url = payService.getPayBaseUrl() + path + "?brand_id=" + SensitiveRequestUtils.encodeQueryValue(brandId);
    return GSON.fromJson(payService.getV3(url), BrandCardLinkApplication.class);
  }
}
