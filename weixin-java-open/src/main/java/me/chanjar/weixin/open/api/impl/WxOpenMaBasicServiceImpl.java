package me.chanjar.weixin.open.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.open.api.WxOpenComponentService;
import me.chanjar.weixin.open.api.WxOpenMaBasicService;
import me.chanjar.weixin.open.bean.ma.WxFastMaCategory;
import me.chanjar.weixin.open.bean.result.*;
import me.chanjar.weixin.open.util.json.WxOpenGsonBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 微信第三方平台 小程序基础信息接口
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 */
public class WxOpenMaBasicServiceImpl implements WxOpenMaBasicService {

  private final WxMaService wxMaService;
  private final WxOpenComponentService wxOpenComponentService;

  public WxOpenMaBasicServiceImpl(WxMaService wxMaService, WxOpenComponentService wxOpenComponentService) {
    this.wxMaService = wxMaService;
    this.wxOpenComponentService = wxOpenComponentService;
  }


  @Override
  public WxFastMaAccountBasicInfoResult getAccountBasicInfo() throws WxErrorException {
    String response = wxMaService.get(OPEN_GET_ACCOUNT_BASIC_INFO, "");
    return WxOpenGsonBuilder.create().fromJson(response, WxFastMaAccountBasicInfoResult.class);
  }

  @Override
  public WxFastMaSetNickameResult setNickname(String nickname, String idCard, String license, String namingOtherStuff1, String namingOtherStuff2) throws WxErrorException {
    List<String> stuffs = new java.util.ArrayList<>(2);
    if (StringUtils.isNotBlank(namingOtherStuff1)) {
      stuffs.add(namingOtherStuff1);
    }
    if (StringUtils.isNotBlank(namingOtherStuff2)) {
      stuffs.add(namingOtherStuff2);
    }
    return setNickname(nickname, idCard, license, stuffs);
  }

  @Override
  public WxFastMaSetNickameResult setNickname(String nickname, String idCard, String license, List<String> namingOtherStuffs)
    throws WxErrorException {
    if (StringUtils.isBlank(nickname)) {
      throw new IllegalArgumentException("请提供有效的小程序昵称");
    }
    if (namingOtherStuffs != null && namingOtherStuffs.size() > 5) {
      throw new IllegalArgumentException("补充证明材料最多支持 5 项");
    }
    JsonObject params = new JsonObject();
    params.addProperty("nick_name", nickname);
    if (StringUtils.isNotBlank(idCard)) {
      params.addProperty("id_card", idCard);
    }
    if (StringUtils.isNotBlank(license)) {
      params.addProperty("license", license);
    }
    if (namingOtherStuffs != null) {
      for (int i = 0; i < namingOtherStuffs.size(); i++) {
        String stuff = namingOtherStuffs.get(i);
        if (StringUtils.isNotBlank(stuff)) {
          params.addProperty("naming_other_stuff_" + (i + 1), stuff);
        }
      }
    }
    try {
      String response = wxMaService.post(OPEN_SET_NICKNAME, params);
      return WxOpenGsonBuilder.create().fromJson(response, WxFastMaSetNickameResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public WxFastMaQueryNicknameStatusResult querySetNicknameStatus(String auditId) throws WxErrorException {
    if (StringUtils.isBlank(auditId)) {
      throw new IllegalArgumentException("请提供有效的审核单 auditId");
    }
    JsonObject params = new JsonObject();
    params.addProperty("audit_id", auditId);
    String response = wxMaService.post(OPEN_API_WXA_QUERYNICKNAME, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxFastMaQueryNicknameStatusResult.class);
  }

  @Override
  public WxFastMaCheckNickameResult checkWxVerifyNickname(String nickname) throws WxErrorException {
    if (StringUtils.isBlank(nickname)) {
      throw new IllegalArgumentException("请提供有效的检测昵称");
    }
    JsonObject params = new JsonObject();
    params.addProperty("nick_name", nickname);
    String response = wxMaService.post(OPEN_CHECK_WX_VERIFY_NICKNAME, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxFastMaCheckNickameResult.class);
  }

  @Override
  public WxOpenResult modifyHeadImage(String headImgMediaId, float x1, float y1, float x2, float y2) throws WxErrorException {
    if (StringUtils.isBlank(headImgMediaId)) {
      throw new IllegalArgumentException("请提供有效的头像素材 headImgMediaId");
    }
    if (x1 < 0f || x1 > 1f || y1 < 0f || y1 > 1f || x2 < 0f || x2 > 1f || y2 < 0f || y2 > 1f) {
      throw new IllegalArgumentException("裁剪坐标范围必须在 [0, 1] 之间");
    }
    JsonObject params = new JsonObject();
    params.addProperty("head_img_media_id", headImgMediaId);
    params.addProperty("x1", x1);
    params.addProperty("y1", y1);
    params.addProperty("x2", x2);
    params.addProperty("y2", y2);
    String response = wxMaService.post(OPEN_MODIFY_HEADIMAGE, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult modifySignature(String signature) throws WxErrorException {
    if (StringUtils.isBlank(signature)) {
      throw new IllegalArgumentException("请提供有效的功能介绍 signature");
    }
    JsonObject params = new JsonObject();
    params.addProperty("signature", signature);
    String response = wxMaService.post(OPEN_MODIFY_SIGNATURE, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public String getComponentRebindAdminUrl(String redirectUri, String appId) {
    if (StringUtils.isBlank(redirectUri) || StringUtils.isBlank(appId)) {
      throw new IllegalArgumentException("请提供有效的 redirectUri 和 appId");
    }
    String componentAppId = wxOpenComponentService.getWxOpenConfigStorage().getComponentAppId();
    String encoded = SensitiveRequestUtils.encodeQueryValue(redirectUri);
    return String.format(URL_COMPONENT_REBIND_ADMIN,
      SensitiveRequestUtils.encodeQueryValue(appId),
      SensitiveRequestUtils.encodeQueryValue(String.valueOf(componentAppId)),
      encoded);
  }


  @Override
  public WxOpenResult componentRebindAdmin(String taskid) throws WxErrorException {
    if (StringUtils.isBlank(taskid)) {
      throw new IllegalArgumentException("请提供有效的 taskid");
    }
    JsonObject params = new JsonObject();
    params.addProperty("taskid", taskid);
    try {
      String response = wxMaService.post(OPEN_COMPONENT_REBIND_ADMIN, params);
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  @Override
  public String getAllCategories() throws WxErrorException {
    return wxMaService.get(OPEN_GET_ALL_CATEGORIES, "");
  }

  @Override
  public WxOpenGetAllCategoriesByTypeResult getAllCategoriesByType(String verifyType) throws WxErrorException {
    JsonObject params = new JsonObject();
    if (StringUtils.isNotBlank(verifyType)) {
      params.addProperty("verify_type", verifyType);
    }
    String response = wxMaService.post(OPEN_GET_ALL_CATEGORIES_BY_TYPE, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenGetAllCategoriesByTypeResult.class);
  }

  @Override
  public WxOpenGetAllCategoriesByTypeResult getAllCategoriesByVerifyType(Integer verifyType) throws WxErrorException {
    JsonObject params = new JsonObject();
    if (verifyType != null) {
      params.addProperty("verify_type", verifyType);
    }
    String response = wxMaService.post(OPEN_GET_ALL_CATEGORIES_BY_TYPE, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenGetAllCategoriesByTypeResult.class);
  }

  @Override
  public WxOpenResult addCategory(List<WxFastMaCategory> categoryList) throws WxErrorException {
    if (categoryList == null || categoryList.isEmpty()) {
      throw new IllegalArgumentException("请提供有效的类目列表");
    }
    Map<String, Object> map = new HashMap<>();
    map.put("categories", categoryList);
    String response = wxMaService.post(OPEN_ADD_CATEGORY, WxOpenGsonBuilder.create().toJson(map));
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenResult deleteCategory(int first, int second) throws WxErrorException {
    if (first <= 0 || second <= 0) {
      throw new IllegalArgumentException("请提供有效的一级和二级类目 ID");
    }
    JsonObject params = new JsonObject();
    params.addProperty("first", first);
    params.addProperty("second", second);
    String response = wxMaService.post(OPEN_DELETE_CATEGORY, params);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxFastMaBeenSetCategoryResult getCategory() throws WxErrorException {
    String response = wxMaService.get(OPEN_GET_CATEGORY, "");
    return WxOpenGsonBuilder.create().fromJson(response, WxFastMaBeenSetCategoryResult.class);
  }

  @Override
  public WxOpenResult modifyCategory(WxFastMaCategory category) throws WxErrorException {
    if (category == null) {
      throw new IllegalArgumentException("请提供有效的类目资质信息");
    }
    String response = wxMaService.post(OPEN_MODIFY_CATEGORY, category);
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenResult.class);
  }

  @Override
  public WxOpenMaCategoryNameListResult getAllCategoryName() throws WxErrorException {
    String response = wxMaService.get(OPEN_GET_ALL_CATEGORY_NAME, "");
    return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaCategoryNameListResult.class);
  }

  /**
   * 获取订单页Path信息
   *
   * @param infoType 0:线上版，1:审核版
   * @return 订单页Path信息
   * @throws WxErrorException .
   */
  @Override
  public WxOpenMaGetOrderPathResult getOrderPathInfo(int infoType) throws WxErrorException {
    if (infoType != 0 && infoType != 1) {
      throw new IllegalArgumentException("infoType 只能为 0（线上版）或 1（审核版）");
    }
    JsonObject params = new JsonObject();
    params.addProperty("info_type", infoType);
    try {
      String response = wxMaService.post(OPEN_GET_ORDER_PATH_INFO, params);
      return WxOpenGsonBuilder.create().fromJson(response, WxOpenMaGetOrderPathResult.class);
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

  private JsonArray toJsonArray(List<String> strList) {
    JsonArray jsonArray = new JsonArray();
    if (strList != null && !strList.isEmpty()) {
      for (String str : strList) {
        jsonArray.add(str);
      }
    }
    return jsonArray;
  }
}
