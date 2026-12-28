package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpGridService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryList;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryResult;
import me.chanjar.weixin.cp.bean.report.WxCpGridList;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;
import me.chanjar.weixin.cp.bean.report.WxCpGridRequest;
import me.chanjar.weixin.cp.bean.report.WxCpGridResult;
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

  private JsonObject category(String name, int level, String parentId) {
    if (StringUtils.isBlank(name) || name.codePointCount(0, name.length()) > 30) {
      throw new IllegalArgumentException("网格事件分类名称须为 1 至 30 个字");
    }
    if ((level != 1 && level != 2) || (level == 2 && StringUtils.isBlank(parentId))) {
      throw new IllegalArgumentException("分类层级只能为 1 或 2，二级分类须填写所属一级分类 ID");
    }
    JsonObject body = new JsonObject();
    body.addProperty("category_name", name);
    body.addProperty("level", level);
    if (level == 2) {
      body.addProperty("parent_category_id", parentId);
    }
    return body;
  }

  @Override
  public WxCpGridCategoryResult addCategory(String categoryName, int level, String parentCategoryId)
    throws WxErrorException {
    JsonObject body = category(categoryName, level, parentCategoryId);
    return WxCpGsonBuilder.create().fromJson(post(ADD_CATA, body), WxCpGridCategoryResult.class);
  }

  private void checkId(String categoryId) {
    if (StringUtils.isBlank(categoryId)) {
      throw new IllegalArgumentException("网格事件分类 ID 不能为空");
    }
  }

  @Override
  public WxCpBaseResp updateCategory(
    String categoryId, String categoryName, int level, String parentCategoryId)
    throws WxErrorException {
    checkId(categoryId);
    JsonObject body = category(categoryName, level, parentCategoryId);
    body.addProperty("category_id", categoryId);
    return WxCpBaseResp.fromJson(post(UPDATE_CATA, body));
  }

  @Override
  public WxCpBaseResp deleteCategory(String categoryId) throws WxErrorException {
    checkId(categoryId);
    JsonObject body = new JsonObject();
    body.addProperty("category_id", categoryId);
    return WxCpBaseResp.fromJson(post(DELETE_CATA, body));
  }

  @Override
  public WxCpGridCategoryList listCategories() throws WxErrorException {
    return WxCpGsonBuilder.create().fromJson(post(LIST_CATA, new JsonObject()), WxCpGridCategoryList.class);
  }

  private JsonObject gridBody(WxCpGridRequest request) {
    if (request == null || StringUtils.isBlank(request.getGridParentId())) {
      throw new IllegalArgumentException("请指定父网格ID");
    }
    String name = request.getGridName();
    if (StringUtils.isBlank(name) || name.codePointCount(0, name.length()) > 30) {
      throw new IllegalArgumentException("网格名称须为1至30个字");
    }
    if (request.getGridAdmin() == null || request.getGridAdmin().isEmpty() || request.getGridAdmin().size() > 20
      || request.getGridAdmin().stream().anyMatch(StringUtils::isBlank)) {
      throw new IllegalArgumentException("须指定1至20名网格负责人");
    }
    if (request.getGridMember() != null && request.getGridMember().size() > 100) {
      throw new IllegalArgumentException("网格成员不能超过100人");
    }
    return WxCpGsonBuilder.create().toJsonTree(request).getAsJsonObject();
  }

  @Override
  public WxCpGridResult addGrid(WxCpGridRequest request) throws WxErrorException {
    return WxCpGsonBuilder.create().fromJson(post(ADD_GRID, gridBody(request)), WxCpGridResult.class);
  }

  @Override
  public WxCpGridResult updateGrid(String gridId, WxCpGridRequest request) throws WxErrorException {
    if (StringUtils.isBlank(gridId)) {
      throw new IllegalArgumentException("待编辑的网格ID不能为空");
    }
    JsonObject body = gridBody(request);
    body.addProperty("grid_id", gridId);
    return WxCpGsonBuilder.create().fromJson(post(UPDATE_GRID, body), WxCpGridResult.class);
  }

  @Override
  public WxCpBaseResp deleteGrid(String gridId) throws WxErrorException {
    if (gridId == null || (!gridId.isEmpty() && StringUtils.isBlank(gridId))) {
      throw new IllegalArgumentException("请明确指定网格ID，删除根节点须传空字符串");
    }
    JsonObject body = new JsonObject();
    body.addProperty("grid_id", gridId);
    return WxCpBaseResp.fromJson(post(DELETE_GRID, body));
  }

  @Override
  public WxCpGridList listGrids(String gridId) throws WxErrorException {
    JsonObject body = new JsonObject();
    if (StringUtils.isNotBlank(gridId)) {
      body.addProperty("grid_id", gridId);
    }
    return WxCpGsonBuilder.create().fromJson(post(LIST_GRIDS, body), WxCpGridList.class);
  }
}
