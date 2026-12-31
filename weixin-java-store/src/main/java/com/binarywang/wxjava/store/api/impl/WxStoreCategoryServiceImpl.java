package com.binarywang.wxjava.store.api.impl;

import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import com.binarywang.wxjava.store.api.WxStoreCategoryService;
import com.binarywang.wxjava.store.bean.audit.AuditApplyResponse;
import com.binarywang.wxjava.store.bean.audit.AuditResponse;
import com.binarywang.wxjava.store.bean.audit.CategoryAuditInfo;
import com.binarywang.wxjava.store.bean.audit.CategoryAuditRequest;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.category.*;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.ResponseUtils;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.SensitiveRequestUtils;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import me.chanjar.weixin.common.util.json.GsonHelper;
import org.apache.commons.lang3.StringUtils;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Category.*;

/**
 * 微信小店 商品类目相关接口
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Slf4j
public class WxStoreCategoryServiceImpl implements WxStoreCategoryService {

  /** 微信商店服务 */
  private final BaseWxStoreServiceImpl<?, ?> shopService;

  public WxStoreCategoryServiceImpl(BaseWxStoreServiceImpl<?, ?> shopService) {
    this.shopService = shopService;
  }

  @Override
  public CategoryQualificationResponse listAllCategory() throws WxErrorException {
    // 数据量太大了，不记录日志（官方文档为 POST 请求）
    String resJson = (String) shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      LIST_ALL_CATEGORY_URL, "{}");
    return ResponseUtils.decode(resJson, CategoryQualificationResponse.class);
  }

  public List<ShopCategory> listAvailableCategory(String parentId) throws WxErrorException {
    Long pid = null;
    try {
      pid = Long.parseLong(parentId);
    } catch (Throwable e) {
      log.error("parentId必须为数字, {}", parentId, e);
      return Collections.emptyList();
    }
    JsonObject req = new JsonObject();
    req.addProperty("f_cat_id", pid);
    String resJson = (String) shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      AVAILABLE_CATEGORY_URL, req.toString());
    ShopCategoryResponse response = ResponseUtils.decode(resJson, ShopCategoryResponse.class);
    return response.getCategories();
  }

  @Override
  public ShopCategoryResponse listAvailableCategories(String fCatId) throws WxErrorException {
    if (StringUtils.isBlank(fCatId)) {
      throw new IllegalArgumentException("fCatId不能为空");
    }
    long pid;
    try {
      pid = Long.parseLong(fCatId.trim());
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("fCatId必须为数字");
    }
    JsonObject req = new JsonObject();
    req.addProperty("f_cat_id", pid);
    String resJson = (String) shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      AVAILABLE_CATEGORY_URL, req.toString());
    return ResponseUtils.decode(resJson, ShopCategoryResponse.class);
  }

  @Override
  public CategoryDetailResult getCategoryDetail(String id) throws WxErrorException {
    Long catId = null;
    try {
      catId = Long.parseLong(id);
    } catch (Throwable e) {
      log.error("id必须为数字, {}", id, e);
      return ResponseUtils.internalError(CategoryDetailResult.class);
    }
    JsonObject req = new JsonObject();
    req.addProperty("cat_id", catId);
    String resJson = (String) shopService.executeWithoutLog(SimplePostRequestExecutor.create(shopService),
      GET_CATEGORY_DETAIL_URL, req.toString());
    return ResponseUtils.decode(resJson, CategoryDetailResult.class);
  }

  @Override
  public AuditApplyResponse addCategory(String level1, String level2, String level3, List<String> certificate)
    throws WxErrorException {
    CategoryAuditInfo info = new CategoryAuditInfo();
    try {
      info.setLevel1(Long.parseLong(level1));
      info.setLevel2(Long.parseLong(level2));
      info.setLevel3(Long.parseLong(level3));
    } catch (NumberFormatException e) {
      return ResponseUtils.internalError(AuditApplyResponse.class);
    }
    info.setCertificates(certificate);
    return addCategory(info);
  }

  @Override
  public AuditApplyResponse addCategory(CategoryAuditInfo info) throws WxErrorException {
    if (info == null) {
      throw new IllegalArgumentException("CategoryAuditInfo不能为空");
    }
    String reqJson = JsonUtils.encode(new CategoryAuditRequest(info));
    if (reqJson == null) {
      return ResponseUtils.internalError(AuditApplyResponse.class);
    }
    String resJson = shopService.post(ADD_CATEGORY_URL, reqJson);
    return ResponseUtils.decode(resJson, AuditApplyResponse.class);
  }

  @Override
  public WxStoreBaseResponse cancelCategoryAudit(String auditId) throws WxErrorException {
    if (StringUtils.isBlank(auditId)) {
      throw new IllegalArgumentException("auditId不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("audit_id", auditId).toString();
    String resJson = shopService.post(CANCEL_CATEGORY_AUDIT_URL, reqJson);
    return ResponseUtils.decode(resJson, WxStoreBaseResponse.class);
  }

  @Override
  public AuditResponse getAudit(String auditId) throws WxErrorException {
    if (StringUtils.isBlank(auditId)) {
      throw new IllegalArgumentException("auditId不能为空");
    }
    String reqJson = GsonHelper.buildJsonObject("audit_id", auditId).toString();
    String resJson = shopService.post(GET_CATEGORY_AUDIT_URL, reqJson);
    return ResponseUtils.decode(resJson, AuditResponse.class);
  }

  @Override
  public PassCategoryResponse listPassCategory() throws WxErrorException {
    String resJson = shopService.get(LIST_PASS_CATEGORY_URL, null);
    return ResponseUtils.decode(resJson, PassCategoryResponse.class);
  }

  @Override
  public RelationCategoryResponse listRelationCategory(Boolean isFilterStatus, Integer status) throws WxErrorException {
    RelationCategoryRequest request = new RelationCategoryRequest(
      isFilterStatus != null ? isFilterStatus : false,
      status != null ? status : 0
    );
    String reqJson = JsonUtils.encode(request);
    String resJson = shopService.post(LIST_RELATION_CATEGORY_URL, reqJson);
    return ResponseUtils.decode(resJson, RelationCategoryResponse.class);
  }

  @Override
  public BizCatFlowListResponse listBizCatFlow(BizCatFlowListParam param) throws WxErrorException {
    if (param == null || param.getIsFilterStatus() == null
      || param.getOffset() == null || param.getOffset() < 0
      || param.getLimit() == null || param.getLimit() <= 0) {
      throw new IllegalArgumentException("isFilterStatus、非负offset与正整数limit不能为空");
    }
    if (Boolean.TRUE.equals(param.getIsFilterStatus()) && param.getStatus() == null) {
      throw new IllegalArgumentException("isFilterStatus为true时status不能为空");
    }
    return postSensitiveCategory(LIST_BIZ_CAT_FLOW_URL, param, BizCatFlowListResponse.class);
  }

  @Override
  public BizCatFlowDetailResponse getBizCatFlowDetail(Long auditId) throws WxErrorException {
    if (auditId == null || auditId <= 0L) {
      throw new IllegalArgumentException("审核单auditId必须为正整数");
    }
    return postSensitiveCategory(GET_BIZ_CAT_FLOW_DETAIL_URL,
      Collections.singletonMap("audit_id", auditId), BizCatFlowDetailResponse.class);
  }

  @Override
  public CategoryRelationDetailResponse getCategoryRelationDetail(Long categoryId) throws WxErrorException {
    if (categoryId == null || categoryId <= 0L) {
      throw new IllegalArgumentException("类目categoryId必须为正整数");
    }
    return postSensitiveCategory(GET_CATEGORY_RELATION_DETAIL_URL,
      Collections.singletonMap("category_id", categoryId), CategoryRelationDetailResponse.class);
  }

  @Override
  public CategoryRuleResponse getCategoryRule(Long categoryId) throws WxErrorException {
    if (categoryId == null || categoryId <= 0L) {
      throw new IllegalArgumentException("类目categoryId必须为正整数");
    }
    String reqJson = JsonUtils.encode(Collections.singletonMap("category_id", categoryId));
    String resJson = shopService.post(GET_CATEGORY_RULE_URL, reqJson);
    return ResponseUtils.decode(resJson, CategoryRuleResponse.class);
  }

  @Override
  public CategoryProductRuleResponse getCategoryProductRule(CategoryProductRuleParam param) throws WxErrorException {
    if (param == null || param.getCatId() == null || param.getCatId() <= 0L
      || param.getReleaseMode() == null || (param.getReleaseMode() != 0 && param.getReleaseMode() != 1)) {
      throw new IllegalArgumentException("类目catId必须为正整数且releaseMode必须为0或1");
    }
    String reqJson = JsonUtils.encode(param);
    String resJson = shopService.post(GET_CATEGORY_PRODUCT_RULE_URL, reqJson);
    return ResponseUtils.decode(resJson, CategoryProductRuleResponse.class);
  }

  private <T extends WxStoreBaseResponse> T postSensitiveCategory(String url, Object param, Class<T> type)
    throws WxErrorException {
    try {
      String resJson = (String) shopService.executeWithoutLog(
        SimplePostRequestExecutor.create(shopService), url, JsonUtils.encode(param));
      T decoded = JsonUtils.decodeWithoutLog(resJson, type);
      return decoded == null ? ResponseUtils.internalError(type) : decoded;
    } catch (WxErrorException e) {
      throw SensitiveRequestUtils.sanitize(e);
    } catch (RuntimeException e) {
      throw SensitiveRequestUtils.sanitize(e);
    }
  }

}
