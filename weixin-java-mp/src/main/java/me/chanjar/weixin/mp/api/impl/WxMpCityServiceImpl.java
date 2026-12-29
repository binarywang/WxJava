package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpCityService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.cityservice.WxMpCityServiceSendChannelMsgRequest;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.CityService.SEND_CHANNEL_MSG;

/**
 * 服务号城市服务与微信就医助手接口实现类.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxMpCityServiceImpl implements WxMpCityService {
  private static final int MEDICAL_ASSISTANT_BUSINESS_ID = 150;

  private final WxMpService wxMpService;

  @Override
  public void sendChannelMsg(WxMpCityServiceSendChannelMsgRequest request) throws WxErrorException {
    if (request == null
      || request.getStatus() == null
      || StringUtils.isBlank(request.getOpenId())
      || StringUtils.isBlank(request.getOrderId())
      || StringUtils.isBlank(request.getMsgId())) {
      throw new IllegalArgumentException("status、open_id、order_id 和 msg_id 不能为空");
    }
    String appId = resolveAppId(request.getAppId());
    Integer businessId = request.getBusinessId() != null ? request.getBusinessId() : MEDICAL_ASSISTANT_BUSINESS_ID;
    if (businessId != MEDICAL_ASSISTANT_BUSINESS_ID) {
      throw new IllegalArgumentException("就医助手消息 business_id 必须为固定值 150");
    }

    WxMpCityServiceSendChannelMsgRequest.BusinessInfo businessInfo = request.getBusinessInfo();
    if (businessInfo != null) {
      if (Integer.valueOf(1501001).equals(request.getStatus())
        && (StringUtils.isBlank(businessInfo.getPatHospitalId())
        || StringUtils.isBlank(businessInfo.getPatName())
        || StringUtils.isBlank(businessInfo.getDepartmentName())
        || StringUtils.isBlank(businessInfo.getAppointmentTime()))) {
        throw new IllegalArgumentException("就诊卡号、用户姓名、科室名称和预约时间不能为空");
      }
      validateRedirectPage(businessInfo.getRedirectPage(), "redirect_page");
      validateRedirectPage(businessInfo.getElderRedirectPage(), "elder_redirect_page");
    }

    JsonObject payload = WxMpGsonBuilder.create().toJsonTree(request).getAsJsonObject();
    payload.addProperty("app_id", appId);
    payload.addProperty("business_id", businessId);

    try {
      this.wxMpService.post(SEND_CHANNEL_MSG, payload.toString());
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void validateRedirectPage(WxMpCityServiceSendChannelMsgRequest.RedirectPage page, String fieldName) {
    if (page == null) {
      return;
    }
    String pageType = page.getPageType();
    if ("web".equals(pageType)) {
      if (StringUtils.isBlank(page.getUrl())) {
        throw new IllegalArgumentException(fieldName + " 为 web 类型时 url 不能为空");
      }
    } else if ("mini_program".equals(pageType)) {
      if (StringUtils.isBlank(page.getAppId()) || StringUtils.isBlank(page.getFullpath())) {
        throw new IllegalArgumentException(fieldName + " 为 mini_program 类型时 app_id 和 fullpath 不能为空");
      }
    } else {
      throw new IllegalArgumentException(fieldName + " 的 page_type 仅支持 web 或 mini_program");
    }
  }

  private String resolveAppId(String explicitAppId) {
    if (StringUtils.isNotBlank(explicitAppId)) {
      return explicitAppId;
    }
    if (this.wxMpService.getWxMpConfigStorage() != null
      && StringUtils.isNotBlank(this.wxMpService.getWxMpConfigStorage().getAppId())) {
      return this.wxMpService.getWxMpConfigStorage().getAppId();
    }
    throw new IllegalArgumentException("app_id 不能为空");
  }
}
