package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressScatterComplaintRequest;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.ResponseHandler;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;

import java.io.IOException;

/** 仅用于运力投诉结果上报。重试时重新组装请求，避免请求体沿用刷新前的凭证。 */
@RequiredArgsConstructor
final class WxMaExpressComplaintExecutor implements RequestExecutor<String, WxMaExpressScatterComplaintRequest> {
  private static final String QUERY = "?access_token=";
  private final RequestExecutor<String, String> post;

  @Override
  public String execute(String uri, WxMaExpressScatterComplaintRequest data, WxType wxType)
    throws WxErrorException, IOException {
    // 该固定端点无其他查询参数，BaseWxMaServiceImpl 每次附加当前未经编码的凭证。
    int start = uri.indexOf(QUERY);
    if (start < 0 || start + QUERY.length() == uri.length()) {
      throw new WxErrorException("缺少接口调用凭证");
    }
    String token = uri.substring(start + QUERY.length());
    JsonObject body = WxMaGsonBuilder.create().toJsonTree(data).getAsJsonObject();
    body.addProperty("access_token", token);
    String url = uri.substring(0, start) + QUERY + SensitiveRequestUtils.encodeQueryValue(token);
    return post.execute(url, body.toString(), wxType);
  }

  @Override
  public void execute(String uri, WxMaExpressScatterComplaintRequest data, ResponseHandler<String> handler, WxType wxType)
    throws WxErrorException, IOException {
    handler.handle(execute(uri, data, wxType));
  }
}
