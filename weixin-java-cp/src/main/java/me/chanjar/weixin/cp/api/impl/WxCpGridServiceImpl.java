package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGridService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Grid.*;

/** 企业微信居民联系。 */
@RequiredArgsConstructor
public class WxCpGridServiceImpl implements WxCpGridService {
  private final WxCpService cpService;

  private String post(String path, JsonObject body) throws WxErrorException {
    String url = cpService.getWxCpConfigStorage().getApiUrl(path);
    return cpService.post(url, body.toString());
  }

  @Override
  public WxCpGridMembership getUserGridInfo(String userId) throws WxErrorException {
    if (StringUtils.isBlank(userId)) {
      throw new IllegalArgumentException("成员 userid 不能为空");
    }
    JsonObject body = new JsonObject();
    body.addProperty("userid", userId);
    return WxCpGsonBuilder.create().fromJson(post(GET_USER_GRID_INFO, body), WxCpGridMembership.class);
  }
}
