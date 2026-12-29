package com.binarywang.wxjava.store.api;

import java.io.File;
import java.util.List;
import com.binarywang.wxjava.store.bean.audit.AuditApplyResponse;
import com.binarywang.wxjava.store.bean.audit.AuditResponse;
import com.binarywang.wxjava.store.bean.audit.CategoryAuditInfo;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.category.*;
import me.chanjar.weixin.common.error.WxErrorException;

/**
 * 微信小店 商品类目相关接口
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 * @see <a href="https://developers.weixin.qq.com/doc/store/API/category/new_old_diff.html">新旧类目树差异</a>
 */
public interface WxStoreCategoryService {

  /**
   * 获取所有的类目
   *
   * @return 所有类目以及资质信息
   *
   * @throws WxErrorException 异常
   */
  CategoryQualificationResponse listAllCategory() throws WxErrorException;

  /**
   * 获取商品类目列表(全量) 有频率限制
   *
   * @param fCatId 类目父id
   * @return 类目列表
   *
   * @throws WxErrorException 异常
   * @deprecated 接口返回更新，请使用 {@link #listAvailableCategories(String)}
   */
  @Deprecated
  List<ShopCategory> listAvailableCategory(String fCatId) throws WxErrorException;

  /**
   * 获取可用的子类目详情
   *
   * 1.f_cat_id 为旧类目树中的非叶子类目，仅设置 cat_list 字段。
   * 2.f_cat_id 为新类目树中的非叶子类目，仅设置 cat_list_v2 字段。
   * 3.f_cat_id 为0，同时设置 cat_list 和 cat_list_v2 字段
   *
   * @param fCatId 父类目ID，可先填0获取根部类目
   * @return 类目列表
   * @throws WxErrorException 异常
   */
  ShopCategoryResponse listAvailableCategories(String fCatId) throws WxErrorException;

  /**
   * 获取类目信息
   *
   * @param id 三级类目id
   * @return 类目信息
   *
   * @throws WxErrorException 异常
   */
  CategoryDetailResult getCategoryDetail(String id) throws WxErrorException;

  /**
   * 上传类目资质
   *
   * @param level1      一级类目ID
   * @param level2      二级类目ID
   * @param level3      三级类目ID
   * @param certificate 资质材料，图片mediaid，图片类型，最多不超过10张
   * @return 审核结果，类目 ID 无法解析为整数时返回本地错误，不发送请求
   *
   * @throws WxErrorException 异常
   * @see WxStoreBasicService#uploadQualificationFile(File)
   * @deprecated 请使用 {@link #addCategory(CategoryAuditInfo)}
   */
  @Deprecated
  AuditApplyResponse addCategory(String level1, String level2, String level3, List<String> certificate)
    throws WxErrorException;

  /**
   * 上传类目资质
   *
   * @param info 类目资质信息
   * @return 审核id
   *
   * @throws WxErrorException 异常
   * @see WxStoreBasicService#uploadQualificationFile(File)
   */
  AuditApplyResponse addCategory(CategoryAuditInfo info) throws WxErrorException;

  /**
   * 取消类目提审
   *
   * @param auditId 提交审核时返回的id
   * @return BaseResponse
   *
   * @throws WxErrorException 异常
   */
  WxStoreBaseResponse cancelCategoryAudit(String auditId) throws WxErrorException;

  /**
   * 查询类目审核结果
   *
   * @param auditId 审核id
   * @return 审核结果
   *
   * @throws WxErrorException 异常
   */
  AuditResponse getAudit(String auditId) throws WxErrorException;

  /**
   * 获取账号申请通过的类目和资质信息
   *
   * @return 类目和资质信息
   *
   * @throws WxErrorException 异常
   */
  PassCategoryResponse listPassCategory() throws WxErrorException;

  /**
   * 获取店铺的类目权限列表
   *
   * @param isFilterStatus 是否按状态筛选
   * @param status 类目状态(当 isFilterStatus 为 true 时有效)
   * @return 类目权限列表
   *
   * @throws WxErrorException 异常
   */
  RelationCategoryResponse listRelationCategory(Boolean isFilterStatus, Integer status) throws WxErrorException;

  /**
   * 获取店铺的类目审核单列表.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/getbizcatflowlist?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getbizcatflowlist.html
   * </pre>
   *
   * @param param 查询参数
   * @return 类目审核单列表
   * @throws IllegalArgumentException 分页或过滤参数无效时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default BizCatFlowListResponse listBizCatFlow(BizCatFlowListParam param) throws WxErrorException {
    throw new UnsupportedOperationException("listBizCatFlow is not supported by this implementation");
  }

  /**
   * 获取店铺的类目审核单列表.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/getbizcatflowlist?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getbizcatflowlist.html
   * </pre>
   *
   * @param isFilterStatus 是否过滤状态
   * @param status         当 isFilterStatus 为 true 时过滤的状态
   * @param offset         偏移量
   * @param limit          每页数量
   * @return 类目审核单列表
   * @throws IllegalArgumentException 分页或过滤参数无效时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default BizCatFlowListResponse listBizCatFlow(Boolean isFilterStatus, Integer status,
    Integer offset, Integer limit) throws WxErrorException {
    return listBizCatFlow(new BizCatFlowListParam(isFilterStatus, status, offset, limit));
  }

  /**
   * 获取店铺的类目审核单详情.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/getbizcatflowdetail?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getbizcatflowdetail.html
   * </pre>
   *
   * @param auditId 审核单 ID
   * @return 类目审核单详情
   * @throws IllegalArgumentException auditId 为空或非正整数时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default BizCatFlowDetailResponse getBizCatFlowDetail(Long auditId) throws WxErrorException {
    throw new UnsupportedOperationException("getBizCatFlowDetail is not supported by this implementation");
  }

  /**
   * 获取店铺的类目权限详情.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/get_category_relation_detail?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-category/api_getcategoryrelationdetail.html
   * </pre>
   *
   * @param categoryId 类目 ID
   * @return 店铺类目权限详情
   * @throws IllegalArgumentException categoryId 为空或非正整数时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default CategoryRelationDetailResponse getCategoryRelationDetail(Long categoryId) throws WxErrorException {
    throw new UnsupportedOperationException("getCategoryRelationDetail is not supported by this implementation");
  }

  /**
   * 获取保证金类目规则.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/getcategoryrule?access_token=ACCESS_TOKEN&amp;rule_id=1
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/category-rule/api_get_category_rule.html
   * </pre>
   *
   * @param categoryId 类目 ID
   * @return 保证金类目规则响应
   * @throws IllegalArgumentException categoryId 为空或非正整数时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default CategoryRuleResponse getCategoryRule(Long categoryId) throws WxErrorException {
    throw new UnsupportedOperationException("getCategoryRule is not supported by this implementation");
  }

  /**
   * 获取类目下商品发布规则.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/getcategoryproductrule?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/category-rule/api_getcategoryproductrule.html
   * </pre>
   *
   * @param param 商品发布规则查询参数
   * @return 类目下商品发布规则响应
   * @throws IllegalArgumentException 类目 ID 无效或发布模式非 0/1 时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default CategoryProductRuleResponse getCategoryProductRule(CategoryProductRuleParam param) throws WxErrorException {
    throw new UnsupportedOperationException("getCategoryProductRule is not supported by this implementation");
  }

  /**
   * 获取类目下商品发布规则.
   * <pre>
   * 请求地址：POST https://api.weixin.qq.com/shop/ec/category/getcategoryproductrule?access_token=ACCESS_TOKEN
   * 文档地址：https://developers.weixin.qq.com/doc/store/shop/API/category-rule/api_getcategoryproductrule.html
   * </pre>
   *
   * @param catId       类目 ID
   * @param releaseMode 发布模式：0 普通模式，1 极简模式
   * @param brandId     品牌 ID（选填）
   * @return 类目下商品发布规则响应
   * @throws IllegalArgumentException 类目 ID 无效或发布模式非 0/1 时抛出
   * @throws WxErrorException 微信接口调用失败
   */
  default CategoryProductRuleResponse getCategoryProductRule(Long catId, Integer releaseMode, Long brandId)
    throws WxErrorException {
    return getCategoryProductRule(new CategoryProductRuleParam(catId, releaseMode, brandId));
  }

}
