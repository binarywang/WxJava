package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.mp.bean.storemini.*;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxMpStoreMiniMerchantTest extends WxMpStoreMiniTestBase {

  @Test
  public void getMerchantCategory() throws Exception {
    get("get_merchant_category", null,
      "{\"errcode\":0,\"data\":{\"all_category_info\":{\"categories\":[{\"id\":2,\"father\":1,\"children\":[3],"
      + "\"sensitive_type\":1,\"qualify\":{\"exter_list\":[{\"inner_list\":[{\"name\":\"证件\"}]}]}}]}}}");
    WxMpStoreCategoryResult.Category category = stores.getMerchantCategory()
      .getData().getAllCategoryInfo().getCategories().get(0);
    assertEquals(category.getChildren(), java.util.Collections.singletonList(3));
    assertEquals(category.getSensitiveType().intValue(), 1);
    assertEquals(category.getQualify().getExterList().get(0).getInnerList().get(0).getName(), "证件");
  }

  @Test
  public void applyMerchant() throws Exception {
    post("apply_merchant", "{\"first_catid\":1,\"second_catid\":2,\"nickname\":\"门店\",\"headimg_mediaid\":\"image\",\"intro\":\"简介\","
      + "\"qualification_list\":\"material\"}",
      "{\"errcode\":0}");
    WxMpStoreApplyMerchantRequest request = new WxMpStoreApplyMerchantRequest()
      .setFirstCatId(1).setSecondCatId(2).setNickname("门店").setHeadImgMediaId("image")
      .setIntro("简介").setQualificationList("material");
    assertEquals(stores.applyMerchant(request).getErrcode().intValue(), 0);
  }

  @Test
  public void getMerchantAuditInfo() throws Exception {
    get("get_merchant_audit_info", "audit_id=4000000000",
      "{\"errcode\":0,\"data\":{\"audit_id\":4000000000,\"status\":3,\"reason\":\"材料缺失\"}}");
    WxMpStoreMerchantAuditResult.Data result = stores.getMerchantAuditInfo(4000000000L).getData();
    assertEquals(result.getAuditId().longValue(), 4000000000L);
    assertEquals(result.getReason(), "材料缺失");
  }

  @Test
  public void getMerchantAuditInfoWithoutId() throws Exception {
    get("get_merchant_audit_info", null,
      "{\"errcode\":0,\"data\":{\"status\":1}}");
    assertEquals(stores.getMerchantAuditInfo(null).getData().getStatus().intValue(), 1);
  }

  @Test
  public void modifyMerchant() throws Exception {
    post("modify_merchant", "{\"headimg_mediaid\":\"\",\"intro\":\"简介\"}",
      "{\"errcode\":0}");
    WxMpStoreModifyMerchantRequest request = new WxMpStoreModifyMerchantRequest()
      .setHeadImgMediaId("").setIntro("简介");
    assertEquals(stores.modifyMerchant(request).getErrcode().intValue(), 0);
  }
}
