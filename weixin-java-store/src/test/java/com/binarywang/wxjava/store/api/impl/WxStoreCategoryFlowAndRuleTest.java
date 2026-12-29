package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.category.BizCatFlowAuditInfo;
import com.binarywang.wxjava.store.bean.category.BizCatFlowDetailResponse;
import com.binarywang.wxjava.store.bean.category.BizCatFlowItem;
import com.binarywang.wxjava.store.bean.category.BizCatFlowListResponse;
import com.binarywang.wxjava.store.bean.category.CategoryProductRuleResponse;
import com.binarywang.wxjava.store.bean.category.CategoryRelationDetailResponse;
import com.binarywang.wxjava.store.bean.category.CategoryRuleResponse;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.testng.annotations.Test;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Category.GET_CATEGORY_RULE_URL;
import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Category.LIST_BIZ_CAT_FLOW_URL;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 类目审核单及类目规则接口单元测试.
 */
public class WxStoreCategoryFlowAndRuleTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testListBizCatFlow() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"list\":[{"
      + "\"cat_id\":6705,\"status\":1,\"audit_id\":7282166160,\"qua_id\":3,"
      + "\"create_time\":1750236882,\"update_time\":1750236882,"
      + "\"audit_info\":{\"license_group_list\":[{\"license_group_id\":1,\"license\":{\"license_id\":2,"
      + "\"file_id_list\":[\"https://cos.example.com/cert1.png\"],"
      + "\"license_field_list\":[{\"key\":\"audit_license_no\",\"value\":\"SECRET_LICENSE_NO\"}]}}],"
      + "\"account_link\":\"https://secret.example.com/acc\",\"is_new_apply_cat\":true},"
      + "\"audit_time\":0,\"audit_reason\":\"\"}]}";

    BizCatFlowListResponse result = service.getCategoryService().listBizCatFlow(true, 1, 0, 2);

    verifyPost("/shop/ec/category/getbizcatflowlist",
      "{\"is_filter_status\":true,\"status\":1,\"offset\":0,\"limit\":2}");
    assertTrue(result.isSuccess());
    assertEquals(result.getList().size(), 1);
    BizCatFlowItem item = result.getList().get(0);
    assertEquals(item.getCatId(), Long.valueOf(6705L));
    assertEquals(item.getAuditId(), Long.valueOf(7282166160L));
    BizCatFlowAuditInfo auditInfo = item.getAuditInfo();
    assertNotNull(auditInfo);
    assertEquals(auditInfo.getLicenseGroupList().get(0).getLicense().getLicenseFieldList().get(0).getValue(),
      "SECRET_LICENSE_NO");
    assertFalse(auditInfo.toString().contains("SECRET_LICENSE_NO"));
    assertFalse(auditInfo.toString().contains("secret.example.com"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testListBizCatFlowRejectsMissingStatusWhenFiltered() throws Exception {
    service.getCategoryService().listBizCatFlow(true, null, 0, 10);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testListBizCatFlowRejectsInvalidPagination() throws Exception {
    service.getCategoryService().listBizCatFlow(false, null, -1, 10);
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testListBizCatFlowSanitizesException() throws Exception {
    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class), eq(LIST_BIZ_CAT_FLOW_URL), any()))
      .thenThrow(new WxErrorException(new WxError(40001, "access_token=SECRET_TOKEN")));

    WxStoreCategoryServiceImpl categoryService = new WxStoreCategoryServiceImpl(mockService);
    try {
      categoryService.listBizCatFlow(false, null, 0, 10);
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("SECRET_TOKEN"));
    }
  }

  @Test
  public void testGetBizCatFlowDetail() throws Exception {
    response = "{\"info\":{\"cat_id\":545716,\"status\":3,\"audit_id\":7001576218,\"qua_id\":1111610,"
      + "\"create_time\":1743506333,\"update_time\":1743510301,\"audit_info\":{\"is_new_apply_cat\":true},"
      + "\"audit_time\":1743510301,\"audit_reason\":\"\"},\"errcode\":0,\"errmsg\":\"ok\"}";

    BizCatFlowDetailResponse result = service.getCategoryService().getBizCatFlowDetail(1234L);

    verifyPost("/shop/ec/category/getbizcatflowdetail", "{\"audit_id\":1234}");
    assertTrue(result.isSuccess());
    assertNotNull(result.getInfo());
    assertEquals(result.getInfo().getAuditId(), Long.valueOf(7001576218L));
    assertEquals(result.getInfo().getStatus(), Integer.valueOf(3));
    assertTrue(result.getInfo().getAuditInfo().getIsNewApplyCat());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetBizCatFlowDetailRejectsInvalidAuditId() throws Exception {
    service.getCategoryService().getBizCatFlowDetail(0L);
  }

  @Test
  public void testGetCategoryRelationDetail() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"category_id\":1178,\"status\":2,"
      + "\"uneffective_reason\":\"类目已更新\",\"audit_info\":{\"jingyingpingtai\":\"淘宝\",\"zhanghaomingcheng\":\"示例店铺\"},"
      + "\"effective_time\":1686887176,\"uneffective_time\":1744296240,\"qua_id\":0}";

    CategoryRelationDetailResponse result = service.getCategoryService().getCategoryRelationDetail(1178L);

    verifyPost("/shop/ec/category/get_category_relation_detail", "{\"category_id\":1178}");
    assertTrue(result.isSuccess());
    assertEquals(result.getCategoryId(), Long.valueOf(1178L));
    assertEquals(result.getStatus(), Integer.valueOf(2));
    assertEquals(result.getUneffectiveReason(), "类目已更新");
    assertEquals(result.getEffectiveTime(), Long.valueOf(1686887176L));
    assertEquals(result.getUneffectiveTime(), Long.valueOf(1744296240L));
    assertEquals(result.getAuditInfo().getJingyingpingtai(), "淘宝");
    assertFalse(result.toString().contains("示例店铺"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetCategoryRelationDetailRejectsInvalidCategoryId() throws Exception {
    service.getCategoryService().getCategoryRelationDetail(null);
  }

  @Test
  public void testGetCategoryRule() throws Exception {
    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.post(eq(GET_CATEGORY_RULE_URL), eq("{\"category_id\":10001}")))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"deposit\":1000000}");

    WxStoreCategoryServiceImpl categoryService = new WxStoreCategoryServiceImpl(mockService);
    CategoryRuleResponse result = categoryService.getCategoryRule(10001L);

    verify(mockService).post(GET_CATEGORY_RULE_URL, "{\"category_id\":10001}");
    assertEquals(GET_CATEGORY_RULE_URL, "https://api.weixin.qq.com/shop/ec/category/getcategoryrule?rule_id=1");
    assertTrue(result.isSuccess());
    assertEquals(result.getDeposit(), Long.valueOf(1000000L));

    when(mockService.post(eq(GET_CATEGORY_RULE_URL), eq("{\"category_id\":10002}")))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    CategoryRuleResponse emptyDeposit = categoryService.getCategoryRule(10002L);
    assertTrue(emptyDeposit.isSuccess());
    assertNull(emptyDeposit.getDeposit());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetCategoryRuleRejectsInvalidCategoryId() throws Exception {
    service.getCategoryService().getCategoryRule(0L);
  }

  @Test
  public void testGetCategoryProductRule() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\","
      + "\"info\":{\"cat_id\":\"546776\",\"name\":\"鹅蛋\"},"
      + "\"product_attr_list\":[{\"name\":\"国产/进口\",\"value\":\"国产;进口\",\"append_allowed\":false,\"type_v2\":\"select_one\",\"required_rule\":{\"rule_type\":1,\"or_combinators\":[]},\"attr_id\":101}],"
      + "\"product_qua_list\":[{\"id\":1111491,\"tips\":\"报关单提示\",\"name\":\"报关单\",\"required_rule\":{\"rule_type\":3,\"or_combinators\":[{\"and_combinators\":[{\"combine_type\":1,\"text_conditions\":[{\"check_field\":1,\"oper_type\":1,\"keywords\":[\"国产/进口\"]}]}]}]}}],"
      + "\"floor_price\":100,"
      + "\"size_chart\":{\"is_support\":false,\"item_list\":[]},"
      + "\"product_requirement\":{\"title_rule\":{\"param_list\":[{\"attr_id\":\"101\",\"attr_name\":\"品牌\",\"position\":1}]}},"
      + "\"is_need_bar_code\":true,"
      + "\"presale_rule\":{\"presale_switch\":true,\"delivery_after_pay\":{\"min_delay_day\":1,\"max_delay_day\":7}},"
      + "\"brand_info\":{\"brand_id\":\"2100\",\"ch_name\":\"测试品牌\",\"is_brand_authorized\":true},"
      + "\"is_directed_category\":false,"
      + "\"new_attr_list\":[{\"attr_id\":101,\"name\":\"成分\",\"attr_type\":2,\"is_required\":1,\"input_format\":10,\"allow_custom_value\":0,\"preset_value_list\":[{\"id\":1,\"name\":\"棉\"}]}]}";

    CategoryProductRuleResponse result = service.getCategoryService().getCategoryProductRule(546776L, 0, 2100L);

    verifyPost("/shop/ec/category/getcategoryproductrule",
      "{\"cat_id\":546776,\"release_mode\":0,\"brand_id\":2100}");
    assertTrue(result.isSuccess());
    assertEquals(result.getInfo().getName(), "鹅蛋");
    assertEquals(result.getFloorPrice(), Long.valueOf(100L));
    assertTrue(result.getIsNeedBarCode());
    assertEquals(result.getProductRequirement().getTitleRule().getParamList().get(0).getPosition(), Integer.valueOf(1));
    assertEquals(result.getProductQuaList().get(0).getRequiredRule().getOrCombinators().get(0)
      .getAndCombinators().get(0).getTextConditions().get(0).getKeywords().get(0), "国产/进口");
    assertEquals(result.getBrandInfo().getChName(), "测试品牌");
    assertEquals(result.getNewAttrList().get(0).getPresetValueList().get(0).getName(), "棉");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetCategoryProductRuleRejectsInvalidReleaseMode() throws Exception {
    service.getCategoryService().getCategoryProductRule(546776L, 2, null);
  }
}
