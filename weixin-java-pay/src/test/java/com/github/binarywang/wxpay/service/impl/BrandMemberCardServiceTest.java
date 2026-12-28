package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandmembercard.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandMemberCardService;
import java.util.Arrays;
import java.util.Collections;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class BrandMemberCardServiceTest {
  private MarketingApiTestClient client;
  private BrandMemberCardService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getBrandMemberCardService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getBrandMemberCardService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getBrandMemberCardService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getBrandMemberCardService();
  }

  private CreateMembershipTemplateRequest template() {
    CreateMembershipTemplateRequest request = new CreateMembershipTemplateRequest().setOutRequestNo("retry_1")
      .setAppid("app").setCardType("NORMAL");
    request.setBrandId("01").setCardTitle("会员卡")
      .setMemberInformation(new MembershipTemplateConfig.Jump().setJumpAppid("app").setJumpPath("pages/member"));
    return request;
  }

  @Test
  public void createsActiveJoinTemplateWithFormAndJump() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/cards",
      "{\"card_id\":\"0002\",\"state\":\"CARD_EFFECTIVE\",\"code_mode\":\"MERCHANT_ALLOCATE\","
        + "\"user_information\":{\"custom_field_list\":[{\"name\":\"颜色\",\"values\":[\"绿\",\"蓝\"]}]},"
        + "\"valid_date_information\":{\"type\":\"FIX_TERM\",\"available_day_after_receive\":365}}");
    CreateMembershipTemplateRequest request = template().setCodeType("JUMP_MINI_PROGRAM").setCodeMode("MERCHANT_ALLOCATE");
    MembershipTemplateConfig.CustomField option = new MembershipTemplateConfig.CustomField()
      .setType("RADIO").setName("颜色").setValues(Arrays.asList("绿", "蓝"));
    request.setCodeJumpInformation(new MembershipTemplateConfig.Jump().setJumpAppid("app").setJumpPath("pages/code"))
      .setBenefits("积分").setNotifyUrl("https://example.com/notify").setLegalAgreement("会员协议")
      .setNeedDisplayLevel(true).setInitLevel("普通").setNeedPinned(false)
      .setValidDateInformation(new MembershipValidity().setType("FIX_TERM").setAvailableDayAfterReceive(365))
      .setUserInformation(new MembershipTemplateConfig.Form().setCustomFieldList(Collections.singletonList(option))
        .setCommonFieldList(Collections.singletonList("USER_FORM_FLAG_NAME")));
    MembershipTemplate result = service.createTemplate(request);
    assertEquals(result.getCardId(), "0002");
    assertEquals(result.getCodeMode(), "MERCHANT_ALLOCATE");
    assertEquals(result.getUserInformation().getCustomFieldList().get(0).getValues().get(1), "蓝");
    assertEquals(result.getValidDateInformation().getAvailableDayAfterReceive().intValue(), 365);
    assertEquals(client.body.get("out_request_no").getAsString(), "retry_1");
    assertFalse(client.body.get("need_pinned").getAsBoolean());
    assertFalse(client.body.has("support_user_active_join"));
    assertEquals(client.body.getAsJsonObject("code_jump_information").get("jump_path").getAsString(), "pages/code");
  }

  @Test
  public void allowsImportOnlyWithoutJoinInformation() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/cards", "{\"card_id\":\"1\",\"support_user_active_join\":false}");
    CreateMembershipTemplateRequest request = template();
    request.setSupportUserActiveJoin(false).setPurchaseMembership(true);
    assertFalse(service.createTemplate(request).getSupportUserActiveJoin());
    assertFalse(client.body.get("support_user_active_join").getAsBoolean());
    assertTrue(client.body.get("purchase_membership").getAsBoolean());
    assertFalse(client.body.has("purchase_information"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresDefaultActiveJoinFields() throws Exception {
    service.createTemplate(template());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresInitialLevelEvenForImports() throws Exception {
    CreateMembershipTemplateRequest request = template();
    request.setSupportUserActiveJoin(false).setNeedDisplayLevel(true);
    service.createTemplate(request);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCodeJumpTarget() throws Exception {
    CreateMembershipTemplateRequest request = template().setCodeType("JUMP_MINI_PROGRAM");
    request.setSupportUserActiveJoin(false);
    service.createTemplate(request);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUnsupportedStoredValueCardType() throws Exception {
    CreateMembershipTemplateRequest request = template().setCardType("BALANCE");
    request.setSupportUserActiveJoin(false);
    service.createTemplate(request);
  }
}
