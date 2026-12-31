package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpUserService;
import me.chanjar.weixin.mp.bean.WxMpUserQuery;
import me.chanjar.weixin.mp.bean.result.WxMpChangeOpenid;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.User.*;

/**
 * Created by Binary Wang on 2016/7/21.
 *
 * @author BinaryWang
 */
@RequiredArgsConstructor
public class WxMpUserServiceImpl implements WxMpUserService {
  private final WxMpService wxMpService;

  @Override
  public void userUpdateRemark(String openid, String remark) throws WxErrorException {
    if (StringUtils.isBlank(openid) || remark == null) {
      throw new IllegalArgumentException("openid 不能为空且 remark 不能为 null");
    }
    JsonObject json = new JsonObject();
    json.addProperty("openid", openid);
    json.addProperty("remark", remark);
    this.wxMpService.post(USER_INFO_UPDATE_REMARK_URL, json.toString());
  }

  @Override
  public WxMpUser userInfo(String openid) throws WxErrorException {
    return this.userInfo(openid, null);
  }

  @Override
  public WxMpUser userInfo(String openid, String lang) throws WxErrorException {
    if (StringUtils.isBlank(openid)) {
      throw new IllegalArgumentException("openid 不能为空");
    }
    lang = StringUtils.isBlank(lang) ? "zh_CN" : lang;
    String responseContent = this.wxMpService.get(USER_INFO_URL,
      "openid=" + SensitiveRequestUtils.encodeQueryValue(openid)
        + "&lang=" + SensitiveRequestUtils.encodeQueryValue(lang));
    return WxMpUser.fromJson(responseContent);
  }

  @Override
  public WxMpUserList userList(String nextOpenid) throws WxErrorException {
    String queryParam = StringUtils.isBlank(nextOpenid) ? null
      : "next_openid=" + SensitiveRequestUtils.encodeQueryValue(nextOpenid);
    String responseContent = this.wxMpService.get(USER_GET_URL, queryParam);
    return WxMpUserList.fromJson(responseContent);
  }

  @Override
  public WxMpUserList userList() throws WxErrorException {
    String responseContent = this.wxMpService.get(USER_GET_URL, null);
    WxMpUserList mergeList = new WxMpUserList();

    WxMpUserList wxMpUserList = WxMpUserList.fromJson(responseContent);
    mergeList.getOpenids().addAll(wxMpUserList.getOpenids());
    mergeList.setCount(wxMpUserList.getCount());
    mergeList.setTotal(wxMpUserList.getTotal());

    Set<String> requestedCursors = new HashSet<>();
    while (StringUtils.isNotEmpty(wxMpUserList.getNextOpenid())) {
      String cursor = wxMpUserList.getNextOpenid();
      if (!requestedCursors.add(cursor)) {
        throw new WxErrorException("获取全部关注者时微信返回了重复的分页游标");
      }
      WxMpUserList nextReqUserList = userList(cursor);
      mergeList.getOpenids().addAll(nextReqUserList.getOpenids());
      mergeList.setCount(mergeList.getCount() + nextReqUserList.getCount());
      wxMpUserList = nextReqUserList;
    }
    return mergeList;
  }

  @Override
  public List<WxMpChangeOpenid> changeOpenid(String fromAppid, List<String> openidList) throws WxErrorException {
    if (StringUtils.isBlank(fromAppid) || openidList == null || openidList.isEmpty()) {
      throw new IllegalArgumentException("fromAppid 和 openidList 不能为空");
    }
    Map<String, Object> map = new HashMap<>(2);
    map.put("from_appid", fromAppid);
    map.put("openid_list", openidList);
    String responseContent = this.wxMpService.post(USER_CHANGE_OPENID_URL, WxMpGsonBuilder.create().toJson(map));

    return WxMpChangeOpenid.fromJsonList(responseContent);
  }

  @Override
  public List<WxMpUser> userInfoList(List<String> openidList)
    throws WxErrorException {
    if (openidList == null || openidList.isEmpty()) {
      throw new IllegalArgumentException("openidList 不能为空");
    }
    return this.userInfoList(new WxMpUserQuery(openidList));
  }

  @Override
  public List<WxMpUser> userInfoList(WxMpUserQuery userQuery) throws WxErrorException {
    if (userQuery == null || userQuery.getQueryParamList() == null || userQuery.getQueryParamList().isEmpty()) {
      throw new IllegalArgumentException("userQuery 不能为空");
    }
    String responseContent = this.wxMpService.post(USER_INFO_BATCH_GET_URL, userQuery.toJsonString());
    return WxMpUser.fromJsonList(responseContent);
  }

}
