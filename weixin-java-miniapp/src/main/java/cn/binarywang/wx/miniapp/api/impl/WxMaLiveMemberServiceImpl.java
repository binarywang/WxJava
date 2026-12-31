package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaLiveMemberService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Broadcast.Role;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonHelper;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.lang3.StringUtils;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.Broadcast.Role.LIST_BY_ROLE;

/**
 * .
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 * created on  2021-02-15
 */
@RequiredArgsConstructor
public class WxMaLiveMemberServiceImpl implements WxMaLiveMemberService {
  private final WxMaService service;

  @Override
  public String addRole(String username, int role) throws WxErrorException {
    if (StringUtils.isBlank(username)) {
      throw new WxErrorException("username cannot be blank");
    }
    try {
      return this.service.post(Role.ADD_ROLE,
        GsonHelper.buildJsonObject("username", username, "role", role));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String deleteRole(String username, int role) throws WxErrorException {
    if (StringUtils.isBlank(username)) {
      throw new WxErrorException("username cannot be blank");
    }
    try {
      return this.service.post(Role.DELETE_ROLE,
        GsonHelper.buildJsonObject("username", username, "role", role));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public JsonArray listByRole(Integer role, Integer offset, Integer limit, String keyword) throws WxErrorException {
    StringBuilder query = new StringBuilder();
    appendIntParam(query, "role", role);
    appendIntParam(query, "offset", offset);
    appendIntParam(query, "limit", limit);
    if (StringUtils.isNotBlank(keyword)) {
      if (query.length() > 0) {
        query.append('&');
      }
      query.append("keyword=").append(SensitiveRequestUtils.encodeQueryValue(keyword));
    }
    try {
      final String response = this.service.get(LIST_BY_ROLE, query.length() == 0 ? null : query.toString());
      JsonObject jsonObject = GsonParser.parse(response);
      return jsonObject.has("list") && jsonObject.get("list").isJsonArray()
        ? jsonObject.getAsJsonArray("list") : new JsonArray();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private void appendIntParam(StringBuilder query, String name, Integer value) {
    if (value == null) {
      return;
    }
    if (query.length() > 0) {
      query.append('&');
    }
    query.append(name).append('=').append(value);
  }
}
