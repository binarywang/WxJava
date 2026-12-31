package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.WxCpTagService;
import me.chanjar.weixin.cp.bean.WxCpTag;
import me.chanjar.weixin.cp.bean.WxCpTagAddOrRemoveUsersResult;
import me.chanjar.weixin.cp.bean.WxCpTagGetResult;
import me.chanjar.weixin.cp.bean.WxCpUser;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tag.*;

/**
 * <pre>
 *  标签管理接口.
 * Created by Binary Wang on 2017-6-25.
 * </pre>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@RequiredArgsConstructor
public class WxCpTagServiceImpl implements WxCpTagService {
  private final WxCpService mainService;

  @Override
  public String create(String name, Integer id) throws WxErrorException {
    if (StringUtils.isBlank(name)) {
      throw new IllegalArgumentException("name不能为空");
    }
    JsonObject o = new JsonObject();
    o.addProperty("tagname", name);

    if (id != null) {
      o.addProperty("tagid", id);
    }
    return this.create(o);
  }

  private String create(JsonObject param) throws WxErrorException {
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(TAG_CREATE);
    String responseContent = postAndSanitize(url, param.toString());
    JsonObject jsonObject = GsonParser.parse(responseContent);
    return jsonObject.get("tagid").getAsString();
  }

  @Override
  public void update(String tagId, String tagName) throws WxErrorException {
    if (StringUtils.isBlank(tagId) || StringUtils.isBlank(tagName)) {
      throw new IllegalArgumentException("tagId和tagName不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(TAG_UPDATE);
    JsonObject o = new JsonObject();
    o.addProperty("tagid", tagId);
    o.addProperty("tagname", tagName);
    postAndSanitize(url, o.toString());
  }

  @Override
  public void delete(String tagId) throws WxErrorException {
    if (StringUtils.isBlank(tagId)) {
      throw new IllegalArgumentException("tagId不能为空");
    }
    String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(TAG_DELETE),
      SensitiveRequestUtils.encodeQueryValue(tagId));
    getAndSanitize(url, null);
  }

  @Override
  public List<WxCpTag> listAll() throws WxErrorException {
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(TAG_LIST);
    String responseContent = getAndSanitize(url, null);
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || !tmpJson.has("taglist") || !tmpJson.get("taglist").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create()
      .fromJson(
        tmpJson.get("taglist"),
        new TypeToken<List<WxCpTag>>() {
        }.getType()
      );
  }

  @Override
  public List<WxCpUser> listUsersByTagId(String tagId) throws WxErrorException {
    if (StringUtils.isBlank(tagId)) {
      throw new IllegalArgumentException("tagId不能为空");
    }
    String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(TAG_GET),
      SensitiveRequestUtils.encodeQueryValue(tagId));
    String responseContent = getAndSanitize(url, null);
    JsonObject tmpJson = GsonParser.parse(responseContent);
    if (tmpJson == null || !tmpJson.has("userlist") || !tmpJson.get("userlist").isJsonArray()) {
      return Collections.emptyList();
    }
    return WxCpGsonBuilder.create()
      .fromJson(
        tmpJson.get("userlist"),
        new TypeToken<List<WxCpUser>>() {
        }.getType()
      );
  }

  @Override
  public WxCpTagAddOrRemoveUsersResult addUsers2Tag(String tagId, List<String> userIds, List<String> partyIds) throws WxErrorException {
    if (StringUtils.isBlank(tagId)) {
      throw new IllegalArgumentException("tagId不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(TAG_ADD_TAG_USERS);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("tagid", tagId);
    this.addUserIdsAndPartyIdsToJson(userIds, partyIds, jsonObject);

    return WxCpTagAddOrRemoveUsersResult.fromJson(postAndSanitize(url, jsonObject.toString()));
  }

  @Override
  public WxCpTagAddOrRemoveUsersResult removeUsersFromTag(String tagId, List<String> userIds, List<String> partyIds) throws WxErrorException {
    if (StringUtils.isBlank(tagId)) {
      throw new IllegalArgumentException("tagId不能为空");
    }
    String url = this.mainService.getWxCpConfigStorage().getApiUrl(TAG_DEL_TAG_USERS);
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("tagid", tagId);
    this.addUserIdsAndPartyIdsToJson(userIds, partyIds, jsonObject);

    return WxCpTagAddOrRemoveUsersResult.fromJson(postAndSanitize(url, jsonObject.toString()));
  }

  private void addUserIdsAndPartyIdsToJson(List<String> userIds, List<String> partyIds, JsonObject jsonObject) {
    int count = 0;
    if (userIds != null) {
      JsonArray jsonArray = new JsonArray();
      for (String userId : userIds) {
        if (StringUtils.isNotBlank(userId)) {
          jsonArray.add(new JsonPrimitive(userId));
        }
      }
      count += jsonArray.size();
      jsonObject.add("userlist", jsonArray);
    }

    if (partyIds != null) {
      JsonArray jsonArray = new JsonArray();
      for (String userId : partyIds) {
        if (StringUtils.isNotBlank(userId)) {
          jsonArray.add(new JsonPrimitive(userId));
        }
      }
      count += jsonArray.size();
      jsonObject.add("partylist", jsonArray);
    }

    if (count == 0) {
      throw new IllegalArgumentException("userIds和partyIds不能同时为空");
    }
  }

  @Override
  public WxCpTagGetResult get(String tagId) throws WxErrorException {
    if (StringUtils.isBlank(tagId)) {
      throw new IllegalArgumentException("缺少tagId参数");
    }

    String url = String.format(this.mainService.getWxCpConfigStorage().getApiUrl(TAG_GET),
      SensitiveRequestUtils.encodeQueryValue(tagId));
    String responseContent = getAndSanitize(url, null);
    return WxCpTagGetResult.fromJson(responseContent);
  }

  private String getAndSanitize(String url, String queryParam) throws WxErrorException {
    try {
      return this.mainService.get(url, queryParam);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private String postAndSanitize(String url, String postData) throws WxErrorException {
    try {
      return this.mainService.post(url, postData);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }
}
