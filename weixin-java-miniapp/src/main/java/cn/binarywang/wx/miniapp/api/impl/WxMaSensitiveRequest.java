package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

final class WxMaSensitiveRequest {
  private WxMaSensitiveRequest() {
  }

  static <T extends WxMaBaseResponse> T post(WxMaService service, String url, Object body, Class<T> resultType)
    throws WxErrorException {
    try {
      String payload = body == null ? "{}" : WxMaGsonBuilder.create().toJson(body);
      return parse(service.post(url, payload), resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  static <T extends WxMaBaseResponse> T get(WxMaService service, String url, String query, Class<T> resultType)
    throws WxErrorException {
    try {
      return parse(service.get(url, query), resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private static <T extends WxMaBaseResponse> T parse(String body, Class<T> resultType) throws WxErrorException {
    WxError error = WxError.fromJson(body, WxType.MiniApp);
    if (error.getErrorCode() != 0) {
      throw new WxErrorException(error);
    }
    return WxMaGsonBuilder.create().fromJson(body, resultType);
  }
}
