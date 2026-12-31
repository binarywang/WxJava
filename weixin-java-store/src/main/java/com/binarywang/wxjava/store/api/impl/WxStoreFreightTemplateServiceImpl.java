package com.binarywang.wxjava.store.api.impl;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.FreightTemplate.ADD_TEMPLATE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.FreightTemplate.GET_TEMPLATE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.FreightTemplate.LIST_TEMPLATE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.FreightTemplate.UPDATE_TEMPLATE_URL;

import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreFreightTemplateService;
import com.binarywang.wxjava.store.bean.freight.FreightTemplate;
import com.binarywang.wxjava.store.bean.freight.TemplateAddParam;
import com.binarywang.wxjava.store.bean.freight.TemplateIdResponse;
import com.binarywang.wxjava.store.bean.freight.TemplateInfoResponse;
import com.binarywang.wxjava.store.bean.freight.TemplateListParam;
import com.binarywang.wxjava.store.bean.freight.TemplateListResponse;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信小店 运费模板服务实现
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreFreightTemplateServiceImpl implements WxStoreFreightTemplateService {
    /** 微信商店服务 */
    private final BaseWxStoreServiceImpl<?, ?> shopService;

    public WxStoreFreightTemplateServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
        this.shopService = shopService;
    }

    @Override
    public TemplateListResponse listTemplate(Integer offset, Integer limit) throws WxErrorException {
      if (offset == null || offset < 0 || limit == null || limit <= 0) {
        throw new IllegalArgumentException("非负offset与正整数limit不能为空");
      }
      TemplateListParam param = new TemplateListParam(offset, limit);
      return shopService.postSensitive(LIST_TEMPLATE_URL, JsonUtils.encode(param), TemplateListResponse.class);
    }

    @Override
    public TemplateInfoResponse getTemplate(String templateId) throws WxErrorException {
      if (StringUtils.isBlank(templateId)) {
        throw new IllegalArgumentException("templateId不能为空");
      }
      String reqJson = GsonHelper.buildJsonObject("template_id", templateId).toString();
      return shopService.postSensitive(GET_TEMPLATE_URL, reqJson, TemplateInfoResponse.class);
    }

    @Override
    public TemplateIdResponse addTemplate(FreightTemplate template) throws WxErrorException {
      if (template == null) {
        throw new IllegalArgumentException("template不能为空");
      }
      TemplateAddParam param = new TemplateAddParam(template);
      return shopService.postSensitive(ADD_TEMPLATE_URL, JsonUtils.encode(param), TemplateIdResponse.class);
    }

    @Override
    public TemplateIdResponse updateTemplate(FreightTemplate template) throws WxErrorException {
      if (template == null) {
        throw new IllegalArgumentException("template不能为空");
      }
      TemplateAddParam param = new TemplateAddParam(template);
      return shopService.postSensitive(UPDATE_TEMPLATE_URL, JsonUtils.encode(param), TemplateIdResponse.class);
    }
}
