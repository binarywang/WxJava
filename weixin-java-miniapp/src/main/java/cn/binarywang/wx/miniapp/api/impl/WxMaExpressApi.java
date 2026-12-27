package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressReturnInfoResult;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

final class WxMaExpressApi {
  private WxMaExpressApi() {
  }

  static <T extends WxMaBaseResponse> T post(WxMaService service, String url, Object request, Class<T> resultType)
    throws WxErrorException {
    return postResult(service, url, request, resultType);
  }

  static WxMaExpressReturnInfoResult postReturn(WxMaService service, String url, Object request)
    throws WxErrorException {
    return postResult(service, url, request, WxMaExpressReturnInfoResult.class);
  }

  private static <T> T postResult(WxMaService service, String url, Object request, Class<T> resultType)
    throws WxErrorException {
    try {
      String body = WxMaGsonBuilder.create().toJson(request);
      String response = service.post(url, body);
      WxError error = WxError.fromJson(response, WxType.MiniApp);
      if (error.getErrorCode() != 0) {
        throw new WxErrorException(error);
      }
      return WxMaGsonBuilder.create().fromJson(response, resultType);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
