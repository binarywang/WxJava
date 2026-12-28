package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandcard.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandCardService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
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
}
