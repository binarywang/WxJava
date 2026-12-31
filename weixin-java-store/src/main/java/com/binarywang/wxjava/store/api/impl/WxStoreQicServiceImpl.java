package com.binarywang.wxjava.store.api.impl;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import com.binarywang.wxjava.store.api.WxStoreQicService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.qic.InspectCodeResponse;
import com.binarywang.wxjava.store.bean.qic.InspectConfigResponse;
import com.binarywang.wxjava.store.bean.qic.RegisterLogisticsRequest;
import com.binarywang.wxjava.store.bean.qic.SubmitConfigResponse;
import com.binarywang.wxjava.store.bean.qic.SubmitInspectRequest;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimpleGetRequestExecutor;
import org.apache.commons.lang3.StringUtils;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Qic.GET_INSPECT_CONFIG_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Qic.GET_SUBMIT_CONFIG_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Qic.PRINT_INSPECT_CODE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Qic.REGISTER_LOGISTICS_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Qic.SUBMIT_INSPECT_INFO_URL;

/**
 * 微信小店 质检管理服务实现.
 */
public class WxStoreQicServiceImpl implements WxStoreQicService {
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreQicServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public InspectConfigResponse getInspectConfig() throws WxErrorException {
    String respJson = shopService.get(GET_INSPECT_CONFIG_URL, null);
    return ResponseUtils.decode(respJson, InspectConfigResponse.class);
  }

  @Override
  public SubmitConfigResponse getSubmitConfig(String orderId) throws WxErrorException {
    String queryParam = StringUtils.isBlank(orderId)
      ? null
      : "order_id=" + SensitiveRequestUtils.encodeQueryValue(orderId);
    try {
      String respJson = shopService.executeWithoutLog(
        SimpleGetRequestExecutor.create(shopService), GET_SUBMIT_CONFIG_URL, queryParam);
      SubmitConfigResponse decoded = JsonUtils.decodeWithoutLog(respJson, SubmitConfigResponse.class);
      return decoded == null ? ResponseUtils.internalError(SubmitConfigResponse.class) : decoded;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public SubmitConfigResponse getSubmitConfig() throws WxErrorException {
    return getSubmitConfig(null);
  }

  @Override
  public InspectCodeResponse printInspectCode(String orderId) throws WxErrorException {
    if (StringUtils.isBlank(orderId)) {
      throw new IllegalArgumentException("orderId不能为空");
    }
    return shopService.postSensitive(PRINT_INSPECT_CODE_URL,
      JsonUtils.encode(new PrintInspectCodeRequest(orderId)), InspectCodeResponse.class);
  }

  @Override
  public WxStoreBaseResponse submitInspectInfo(SubmitInspectRequest request) throws WxErrorException {
    if (request == null || StringUtils.isBlank(request.getOrderId())) {
      throw new IllegalArgumentException("request与orderId不能为空");
    }
    return shopService.postSensitive(SUBMIT_INSPECT_INFO_URL,
      JsonUtils.encode(request), WxStoreBaseResponse.class);
  }

  @Override
  public WxStoreBaseResponse registerLogistics(RegisterLogisticsRequest request) throws WxErrorException {
    if (request == null || request.getOrderIdList() == null || request.getOrderIdList().isEmpty()) {
      throw new IllegalArgumentException("request与orderIdList不能为空");
    }
    return shopService.postSensitive(REGISTER_LOGISTICS_URL,
      JsonUtils.encode(request), WxStoreBaseResponse.class);
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "orderId")
  @AllArgsConstructor
  private static class PrintInspectCodeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("order_id")
    private String orderId;
  }
}
