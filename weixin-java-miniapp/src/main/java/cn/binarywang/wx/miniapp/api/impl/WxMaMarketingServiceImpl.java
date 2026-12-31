package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaMarketingService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.marketing.WxMaUserAction;
import cn.binarywang.wx.miniapp.bean.marketing.WxMaUserActionSet;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author <a href="https://github.com/184759547">184759547</a>
 * 微信营销接口
 * @since : 2021/12/28
 */
@Slf4j
@RequiredArgsConstructor
public class WxMaMarketingServiceImpl implements WxMaMarketingService {
  private final WxMaService wxMaService;
  private final String USER_ACTION_SETS_ADD = "https://api.weixin.qq.com/marketing/user_action_sets/add?version=v1.0";
  private final String USER_ACTION_SETS_GET = "https://api.weixin.qq.com/marketing/user_action_sets/get";
  private final String USER_ACTIONS_ADD = "https://api.weixin.qq.com/marketing/user_actions/add?version=v1.0";

  @Override
  public long addUserActionSets(String type, String name, String description) throws WxErrorException {
    if (StringUtils.isBlank(type)) {
      throw new WxErrorException("type cannot be blank");
    }
    JsonObject json = new JsonObject();
    json.addProperty("type", type);
    if (name != null) {
      json.addProperty("name", name);
    }
    if (description != null) {
      json.addProperty("description", description);
    }
    try {
      String responseContent = wxMaService.post(USER_ACTION_SETS_ADD, json.toString());
      JsonObject tmpJson = GsonParser.parse(responseContent);
      if (tmpJson == null || !tmpJson.has("data") || !tmpJson.get("data").isJsonObject()
          || !tmpJson.getAsJsonObject("data").has("user_action_set_id")
          || tmpJson.getAsJsonObject("data").get("user_action_set_id").isJsonNull()) {
        throw new WxErrorException("invalid user_action_set_id response");
      }
      return tmpJson.get("data").getAsJsonObject().get("user_action_set_id").getAsLong();
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String addUserAction(List<WxMaUserAction> actions, Long userActionSetId) throws WxErrorException {
    if (actions == null || actions.isEmpty() || userActionSetId == null) {
      throw new WxErrorException("actions and userActionSetId cannot be empty or null");
    }
    try {
      return wxMaService.post(USER_ACTIONS_ADD, WxMaUserAction.listToJson(actions, userActionSetId));
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public List<WxMaUserActionSet> getUserActionSets(Long userActionSetId) throws WxErrorException {
    String query = userActionSetId == null
        ? "version=v1.0"
        : "version=v1.0&user_action_set_id=" + userActionSetId;
    try {
      String responseContent = wxMaService.get(USER_ACTION_SETS_GET, query);
      return WxMaUserActionSet.fromJson(responseContent);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
