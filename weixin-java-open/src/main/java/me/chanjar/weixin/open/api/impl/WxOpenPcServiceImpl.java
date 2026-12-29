package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenPcService;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.bean.result.WxOpenPcTicketResult;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;

/**
 * 微信开放平台网站应用 PC OpenSDK 接口默认实现.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxOpenPcServiceImpl extends BaseWxOpenAppServiceImpl implements WxOpenPcService {
  private static final String TICKET_TYPE_PC_OPEN_SDK = "pcopensdk";

  /**
   * 构造仅使用外部传入普通 {@code access_token} 调用的服务实例.
   *
   * @param wxOpenService 微信开放平台基础服务
   */
  public WxOpenPcServiceImpl(WxOpenService wxOpenService) {
    super(wxOpenService);
  }

  /**
   * 构造支持自动获取与缓存刷新普通 {@code access_token} 的服务实例.
   *
   * @param appId         网站应用 AppID
   * @param appSecret     网站应用 AppSecret
   * @param wxOpenService 微信开放平台基础服务
   */
  public WxOpenPcServiceImpl(String appId, String appSecret, WxOpenService wxOpenService) {
    super(appId, appSecret, wxOpenService);
  }

  @Override
  public WxOpenPcTicketResult getTicket() throws WxErrorException {
    try {
      String response = postWithToken(API_PC_OPEN_SDK_TICKET, buildTicketPayload());
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenPcTicketResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxOpenPcTicketResult getTicket(String accessToken) throws WxErrorException {
    try {
      String response = postWithAccessToken(API_PC_OPEN_SDK_TICKET, accessToken, buildTicketPayload());
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenPcTicketResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String buildTicketPayload() {
    JsonObject body = new JsonObject();
    body.addProperty("ticket_type", TICKET_TYPE_PC_OPEN_SDK);
    return body.toString();
  }
}
