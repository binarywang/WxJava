package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.brandmembercard.*;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.BrandMemberCardService;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.github.binarywang.wxpay.v3.util.RsaCryptoUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.Collections;
import org.testng.annotations.BeforeClass;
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

  @Test
  public void listsTemplatesWithAndWithoutState() throws Exception {
    String path = "/v3/brand/partner/card-member/cards?brand_id=01";
    client.expect("GET", path + "&state=CARD_EFFECTIVE&offset=0&limit=20",
      "{\"data\":[{\"card_id\":\"0001\",\"card_title\":\"会员卡\",\"support_user_active_join\":false}],"
        + "\"total_count\":1,\"offset\":0,\"limit\":20}");
    MembershipTemplatePage result = service.listTemplates("01", "CARD_EFFECTIVE", 0, 20);
    assertEquals(result.getTotalCount().longValue(), 1L);
    assertEquals(result.getData().get(0).getCardTitle(), "会员卡");
    assertFalse(result.getData().get(0).getSupportUserActiveJoin());
    client.expect("GET", path + "&offset=20&limit=20", "{\"total_count\":1,\"offset\":20,\"limit\":20}");
    assertNull(service.listTemplates("01", null, 20, 20).getData());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOversizedPage() throws Exception {
    service.listTemplates("01", null, 0, 21);
  }

  @Test
  public void readsTemplateByBrandAndCard() throws Exception {
    client.expect("GET", "/v3/brand/partner/card-member/cards/a%2Fb?brand_id=b%2B1",
      "{\"card_id\":\"a/b\",\"purchase_membership\":true,\"purchase_information\":{\"price\":1234},"
        + "\"points_information\":{\"jump_appid\":\"app\"},\"balance_information\":{\"jump_path\":\"pages/money\"}}");
    MembershipTemplate result = service.getTemplate("b+1", "a/b");
    assertEquals(result.getPurchaseInformation().getPrice().longValue(), 1234L);
    assertEquals(result.getPointsInformation().getJumpAppid(), "app");
    assertEquals(result.getBalanceInformation().getJumpPath(), "pages/money");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCardId() throws Exception {
    service.getTemplate("01", "..");
  }

  @Test
  public void patchesOnlyMutableFieldsAndPreservesOmittedJoinSetting() throws Exception {
    String path = "/v3/brand/partner/card-member/cards/002";
    client.expect("PATCH", path, "{\"card_id\":\"002\",\"support_user_active_join\":false}");
    MembershipTemplate changes = new MembershipTemplate().setCardId("002").setState("CARD_EFFECTIVE");
    changes.setAppid("app").setCodeMode("SYSTEM_ALLOCATE").setOutRequestNo("request");
    changes.setBrandId("01").setNeedPinned(false);
    assertFalse(service.updateTemplate("002", changes).getSupportUserActiveJoin());
    assertEquals(client.body.toString(), "{\"brand_id\":\"01\",\"need_pinned\":false}");
    service.updateTemplate("002", new MembershipTemplateConfig().setBrandId("01").setSupportUserActiveJoin(true));
    assertTrue(client.body.get("support_user_active_join").getAsBoolean());
    service.updateTemplate("002", new MembershipTemplateConfig().setBrandId("01").setSupportUserActiveJoin(false));
    assertFalse(client.body.get("support_user_active_join").getAsBoolean());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsEmptyTemplateUpdate() throws Exception {
    service.updateTemplate("002", new MembershipTemplateConfig().setBrandId("01"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsIncompleteDateRange() throws Exception {
    service.updateTemplate("002", new MembershipTemplateConfig().setBrandId("01").setValidDateInformation(
      new MembershipValidity().setType("FIX_TIME_RANGE").setAvailableBeginTime("2027-01-01T00:00:00Z")));
  }

  @Test
  public void invalidatesOnlyTheSpecifiedTemplate() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/cards/002/invalidate",
      "{\"card_id\":\"002\",\"state\":\"CARD_INVALID\"}");
    assertEquals(service.invalidateTemplate("01", "002").getState(), "CARD_INVALID");
    assertEquals(client.body.toString(), "{\"brand_id\":\"01\"}");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresBrandForInvalidation() throws Exception {
    service.invalidateTemplate(null, "002");
  }

  private KeyPair merchant;
  private KeyPair platform;

  @BeforeClass
  public void generateMerchantKey() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    merchant = generator.generateKeyPair();
    platform = generator.generateKeyPair();
  }

  private void configureMerchant() {
    WxPayConfig config = new WxPayConfig();
    config.setPrivateKey(merchant.getPrivate());
    config.setVerifier(new PublicCertificateVerifier(platform.getPublic(), "PUB_KEY_ID_TEST"));
    client.setConfig(config);
  }

  private String encrypted(String text) throws Exception {
    return RsaCryptoUtil.encryptOAEP(text,
      new PublicCertificateVerifier(merchant.getPublic(), "PUB_KEY_ID_TEST").getValidCertificate());
  }

  private String userCardResponse() throws Exception {
    return "{\"user_card_code\":\"0001\",\"openid\":\"user\",\"brand_id\":\"b\",\"card_id\":\"c\","
      + "\"phone_number\":\"" + encrypted("test-phone") + "\",\"user_card_state\":\"EFFECTIVE\","
      + "\"user_information\":{\"common_field_list\":[{\"name\":\"USER_FORM_FLAG_NAME\",\"value\":\""
      + encrypted("测试会员") + "\"}],\"custom_field_list\":[{\"name\":\"偏好\",\"user_chosen_values\":[\""
      + encrypted("甲") + "\",\"" + encrypted("乙") + "\"]}]}}";
  }

  private void assertDecrypted(UserMembershipCard card) {
    assertEquals(card.getPhoneNumber(), "test-phone");
    assertEquals(card.getUserInformation().getCommonFieldList().get(0).getValue(), "测试会员");
    assertEquals(card.getUserInformation().getCustomFieldList().get(0).getUserChosenValues(), Arrays.asList("甲", "乙"));
  }

  @Test
  public void readsUserCardAndDecryptsEverySelectedValue() throws Exception {
    configureMerchant();
    client.expect("GET_SERIAL", "/v3/brand/partner/card-member/user-cards/00%2F1?brand_id=b&card_id=c%2B1&openid=u%26x",
      userCardResponse());
    UserMembershipCard card = service.getUserCard("b", "c+1", "u&x", "00/1");
    assertEquals(card.getUserCardCode(), "0001");
    assertEquals(card.getUserCardState(), "EFFECTIVE");
    assertDecrypted(card);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void failsOnUndecryptablePersonalInformation() throws Exception {
    configureMerchant();
    client.expect("GET_SERIAL", "/v3/brand/partner/card-member/user-cards/01?brand_id=b&card_id=c&openid=u",
      "{\"user_information\":{\"common_field_list\":[{\"value\":\"invalid!\"}]}}");
    service.getUserCard("b", "c", "u", "01");
  }

  @Test
  public void decryptsAllCardsAndAllowsMissingDataOnEmptyPage() throws Exception {
    configureMerchant();
    String path = "/v3/brand/partner/card-member/user-cards?brand_id=b&openid=u%2Bx";
    client.expect("GET_SERIAL", path + "&user_card_state=EFFECTIVE&offset=0&limit=2",
      "{\"data\":[" + userCardResponse() + "," + userCardResponse() + "],\"offset\":0,\"limit\":2,\"total_count\":2}");
    UserMembershipCardPage page = service.listUserCards("b", "u+x", "EFFECTIVE", 0, 2);
    assertEquals(page.getTotalCount().longValue(), 2L);
    assertDecrypted(page.getData().get(0));
    assertDecrypted(page.getData().get(1));
    client.expect("GET_SERIAL", path + "&offset=2&limit=2", "{\"total_count\":2,\"offset\":2,\"limit\":2}");
    assertNull(service.listUserCards("b", "u+x", null, 2, 2).getData());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresOpenIdToListUserCards() throws Exception {
    service.listUserCards("b", null, null, 0, 20);
  }

  private void populate(MemberCardProfile profile) {
    MemberCardProfile.CommonField name = new MemberCardProfile.CommonField()
      .setName("USER_FORM_FLAG_NAME").setValue("测试会员");
    MemberCardProfile.CustomField preference = new MemberCardProfile.CustomField()
      .setName("偏好").setUserChosenValues(Collections.unmodifiableList(Arrays.asList("甲", "乙")));
    profile.setBrandId("b").setCardId("c").setOpenId("user").setPhoneNumber("test-phone")
      .setUserInformation(new MemberCardProfile.UserInformation().setCommonFieldList(Collections.singletonList(name))
        .setCustomFieldList(Collections.singletonList(preference)));
  }

  private void assertEncryptedCopy(MemberCardProfile original) throws Exception {
    assertEquals(original.getPhoneNumber(), "test-phone");
    assertEquals(original.getUserInformation().getCommonFieldList().get(0).getValue(), "测试会员");
    assertEquals(original.getUserInformation().getCustomFieldList().get(0).getUserChosenValues(), Arrays.asList("甲", "乙"));
    assertEquals(RsaCryptoUtil.decryptOAEP(client.body.get("phone_number").getAsString(), platform.getPrivate()), "test-phone");
    JsonObject form = client.body.getAsJsonObject("user_information");
    JsonObject field = form.getAsJsonArray("common_field_list").get(0).getAsJsonObject();
    assertEquals(field.get("name").getAsString(), "USER_FORM_FLAG_NAME");
    assertEquals(RsaCryptoUtil.decryptOAEP(field.get("value").getAsString(), platform.getPrivate()), "测试会员");
    JsonArray values = form.getAsJsonArray("custom_field_list").get(0).getAsJsonObject().getAsJsonArray("user_chosen_values");
    assertEquals(RsaCryptoUtil.decryptOAEP(values.get(0).getAsString(), platform.getPrivate()), "甲");
    assertEquals(RsaCryptoUtil.decryptOAEP(values.get(1).getAsString(), platform.getPrivate()), "乙");
  }

  @Test
  public void patchesUserCardWithoutMutatingReusableInput() throws Exception {
    configureMerchant();
    UserCardChanges changes = new UserCardChanges().setAttach("unchanged");
    populate(changes);
    client.expect("PATCH", "/v3/brand/partner/card-member/user-cards/c%2F1", userCardResponse());
    for (int i = 0; i < 2; i++) {
      assertDecrypted(service.updateUserCard("c/1", changes));
      assertEncryptedCopy(changes);
      assertEquals(client.body.get("attach").getAsString(), "unchanged");
      assertFalse(client.body.has("user_card_code"));
      assertFalse(client.body.has("level"));
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsUserCardUpdateWithoutChanges() throws Exception {
    UserCardChanges changes = new UserCardChanges();
    changes.setBrandId("b").setCardId("c").setOpenId("user");
    service.updateUserCard("001", changes);
  }

  @Test
  public void invalidatesUserCardWithOptionalReason() throws Exception {
    String path = "/v3/brand/partner/card-member/user-cards/001/invalidate";
    client.expect("POST", path, "{\"user_card_state\":\"INVALID\",\"invalid_time\":\"2027-01-01T00:00:00Z\"}");
    UserMembershipCard result = service.invalidateUserCard("b", "c", "u", "001", "注销");
    assertEquals(client.body.toString(), "{\"brand_id\":\"b\",\"card_id\":\"c\",\"openid\":\"u\",\"invalid_reason\":\"注销\"}");
    assertEquals(result.getUserCardState(), "INVALID");
    assertEquals(result.getInvalidTime(), "2027-01-01T00:00:00Z");
    service.invalidateUserCard("b", "c", "u", "001", null);
    assertFalse(client.body.has("invalid_reason"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresUserCardNumberForInvalidation() throws Exception {
    service.invalidateUserCard("b", "c", "u", "", null);
  }

  @Test
  public void preAuthorizesMembershipComponent() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/pre-auth-tokens", "{\"token\":\"test-token\",\"expire_time\":\"2027-01-01T00:00:00Z\"}");
    MembershipPreAuth result = service.preAuthorize("01", "02", "user");
    assertEquals(client.body.toString(), "{\"brand_id\":\"01\",\"card_id\":\"02\",\"openid\":\"user\"}");
    assertEquals(result.getToken(), "test-token");
    assertEquals(result.getExpireTime(), "2027-01-01T00:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresTemplateForPreAuthorization() throws Exception {
    service.preAuthorize("b", null, "user");
  }

  @Test
  public void importsExistingUserWithMerchantCodeAndPickupTime() throws Exception {
    configureMerchant();
    ImportUserCardRequest request = new ImportUserCardRequest().setUserCardCode("old_001")
      .setPickupTime("2026-12-01T00:00:00Z");
    populate(request);
    request.setValidDateInformation(new MembershipValidity().setType("FIX_TERM").setAvailableDayAfterReceive(365));
    client.expect("POST_SERIAL", "/v3/brand/partner/card-member/user-cards/import-by-openid", userCardResponse());
    assertDecrypted(service.importUserCard(request));
    assertEncryptedCopy(request);
    assertEquals(client.body.get("user_card_code").getAsString(), "old_001");
    assertEquals(client.body.get("pickup_time").getAsString(), "2026-12-01T00:00:00Z");
    assertFalse(client.body.has("user_card_confirm_state"));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresCodeForAllImportedCards() throws Exception {
    ImportUserCardRequest request = new ImportUserCardRequest();
    populate(request);
    service.importUserCard(request);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPickupTimeForRelativeValidity() throws Exception {
    ImportUserCardRequest request = new ImportUserCardRequest().setUserCardCode("01");
    populate(request);
    request.setValidDateInformation(new MembershipValidity().setType("FIX_TERM").setAvailableDayAfterReceive(30));
    service.importUserCard(request);
  }

  @Test
  public void confirmsMemberWithEncryptedDetailsAndEncodedCode() throws Exception {
    configureMerchant();
    UserCardChanges details = new UserCardChanges().setAttach("local-data");
    populate(details);
    client.expect("POST_SERIAL", "/v3/brand/partner/card-member/user-cards/01%2B%2F/confirm", userCardResponse());
    assertDecrypted(service.confirmUserCard("01+/", "CREATE_CARD_SUCCESS", details));
    assertEncryptedCopy(details);
    assertFalse(client.body.has("user_card_code"));
    assertEquals(client.body.get("user_card_confirm_state").getAsString(), "CREATE_CARD_SUCCESS");
    assertEquals(client.body.get("attach").getAsString(), "local-data");
  }

  @Test
  public void confirmsExistingOrFailedMembershipWithoutOptionalFields() throws Exception {
    UserCardChanges details = new UserCardChanges();
    details.setBrandId("b").setCardId("c").setOpenId("u");
    for (String state : new String[]{"CREATE_CARD_ALREADY_EXISTS", "CREATE_CARD_FAIL"}) {
      client.expect("POST_SERIAL", "/v3/brand/partner/card-member/user-cards/001/confirm", "{\"user_card_code\":\"001\"}");
      assertEquals(service.confirmUserCard("001", state, details).getUserCardCode(), "001");
      assertEquals(client.body.get("user_card_confirm_state").getAsString(), state);
      assertEquals(client.body.size(), 4);
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidConfirmationState() throws Exception {
    service.confirmUserCard("01", "EFFECTIVE", new UserCardChanges());
  }

  private PointsExchangeEvent exchangeEvent() {
    PointsExchangeEvent event = new PointsExchangeEvent();
    event.setRecordId("record").setExchangeCouponTemplateId("template").setProductCouponId("product");
    event.setBrandId("01").setCardId("02").setUserCardCode("0003").setOpenId("user");
    return event;
  }

  @Test
  public void confirmsExchangeWithoutEchoingReadOnlyFields() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/user-points/exchange-coupon/confirm",
      "{\"record_id\":\"record\",\"exchange_coupon_template_id\":\"template\",\"brand_id\":\"01\","
        + "\"card_id\":\"02\",\"user_card_code\":\"0003\",\"openid\":\"user\","
        + "\"state\":\"POINT_EXCHANGE_COUPON_SUCCESS\",\"product_coupon_id\":\"product\","
        + "\"product_coupon_stock_type\":\"PRODUCT_COUPON_STOCK_TYPE_CASH_FAVOR\","
        + "\"stock_id\":\"batch\",\"coupon_code\":\"0007\"}");
    PointsExchangeResult result = service.confirmPointsExchange(exchangeEvent(), "POINT_EXCHANGE_COUPON_ALLOW", null);
    assertEquals(client.body.entrySet().size(), 7);
    assertEquals(client.body.get("record_id").getAsString(), "record");
    assertEquals(client.body.get("exchange_coupon_template_id").getAsString(), "template");
    assertEquals(client.body.get("brand_id").getAsString(), "01");
    assertEquals(client.body.get("card_id").getAsString(), "02");
    assertEquals(client.body.get("user_card_code").getAsString(), "0003");
    assertEquals(client.body.get("openid").getAsString(), "user");
    assertEquals(client.body.get("result").getAsString(), "POINT_EXCHANGE_COUPON_ALLOW");
    assertFalse(client.body.has("product_coupon_id"));
    assertEquals(result.getState(), "POINT_EXCHANGE_COUPON_SUCCESS");
    assertEquals(result.getProductCouponStockType(), "PRODUCT_COUPON_STOCK_TYPE_CASH_FAVOR");
    assertEquals(result.getStockId(), "batch");
    assertEquals(result.getCouponCode(), "0007");
    assertEquals(result.getOpenId(), "user");
  }

  @Test
  public void returnsFailedExchangeForMerchantRollback() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/user-points/exchange-coupon/confirm",
      "{\"state\":\"POINT_EXCHANGE_COUPON_FAIL\",\"reject_reason\":\"积分不足\"}");
    PointsExchangeResult result = service.confirmPointsExchange(exchangeEvent(), "POINT_EXCHANGE_COUPON_REJECT", "积分不足");
    assertEquals(client.body.get("reject_reason").getAsString(), "积分不足");
    assertEquals(result.getState(), "POINT_EXCHANGE_COUPON_FAIL");
    assertEquals(result.getRejectReason(), "积分不足");
    assertNull(result.getCouponCode());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresExchangeRejectionReason() throws Exception {
    service.confirmPointsExchange(exchangeEvent(), "POINT_EXCHANGE_COUPON_REJECT", " ");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void distinguishesDecisionFromFinalExchangeState() throws Exception {
    service.confirmPointsExchange(exchangeEvent(), "POINT_EXCHANGE_COUPON_SUCCESS", null);
  }

  @Test
  public void syncsExactPointsBalance() throws Exception {
    for (long balance : new long[]{0, 4294967296L}) {
      client.expect("POST", "/v3/brand/partner/card-member/user-points/sync",
        "{\"brand_id\":\"01\",\"card_id\":\"02\",\"openid\":\"user\",\"user_card_code\":\"0003\","
          + "\"out_request_no\":\"NO_1-A\",\"point_balance\":" + balance + "}");
      PointsBalanceResult result = service.syncPointsBalance(exchangeEvent(), "NO_1-A", balance);
      assertEquals(client.body.entrySet().size(), 6);
      assertEquals(client.body.get("out_request_no").getAsString(), "NO_1-A");
      assertTrue(client.body.getAsJsonPrimitive("point_balance").isNumber());
      assertEquals(client.body.get("point_balance").getAsLong(), balance);
      assertEquals(result.getPointBalance().longValue(), balance);
      assertEquals(result.getOutRequestNo(), "NO_1-A");
      assertEquals(result.getUserCardCode(), "0003");
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidBalanceRequestNumber() throws Exception {
    service.syncPointsBalance(exchangeEvent(), "invalid/number", 1);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresMemberCodeToSyncPoints() throws Exception {
    service.syncPointsBalance(exchangeEvent().setUserCardCode(null), "NO_1", 1);
  }

  @Test
  public void createsFeedWithoutOrderAttachDelimiters() throws Exception {
    client.expect("POST", "/v3/brand/partner/card-member/user-feeds",
      "{\"brand_id\":\"01\",\"card_id\":\"02\",\"user_card_code\":\"0003\","
        + "\"out_request_no\":\"feed-1\",\"cell\":\"15_1200_1\"}");
    assertEquals(MemberCardActivity.buildCell(15, "1200", "1"), "15_1200_1");
    MemberCardFeedResult result = service.createUserFeed(exchangeEvent(), "feed-1", 15, "1200", "1");
    assertEquals(client.body.entrySet().size(), 6);
    assertEquals(client.body.get("cell").getAsString(), "15_1200_1");
    assertEquals(client.body.get("openid").getAsString(), "user");
    assertEquals(client.body.get("out_request_no").getAsString(), "feed-1");
    assertEquals(result.getCardId(), "02");
    assertEquals(result.getUserCardCode(), "0003");
    assertEquals(result.getOutRequestNo(), "feed-1");
    assertEquals(result.getCell(), "15_1200_1");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsLongFeedNumber() throws Exception {
    service.createUserFeed(exchangeEvent(), new String(new char[65]).replace('\0', 'a'), 1, "400");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsLongCell() throws Exception {
    service.createUserFeed(exchangeEvent(), "feed_1", 1, new String(new char[127]).replace('\0', '4'));
  }
}
