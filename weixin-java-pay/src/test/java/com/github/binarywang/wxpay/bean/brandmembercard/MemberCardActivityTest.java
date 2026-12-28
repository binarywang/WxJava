package com.github.binarywang.wxpay.bean.brandmembercard;

import com.github.binarywang.wxpay.bean.request.WxPayPartnerUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class MemberCardActivityTest {
  @Test
  public void preservesExistingOrderData() {
    String prefix = "attach=123&is_newversion=0&trade_scene=3&";
    String attach = MemberCardActivity.buildAttach(prefix, "111111111", null, 1, "400");
    assertEquals(attach, prefix + "cell=[1_400]&card_id=[111111111]");
    WxPayUnifiedOrderV3Request order = new WxPayUnifiedOrderV3Request();
    order.setAttach(attach);
    assertEquals(new Gson().toJsonTree(order).getAsJsonObject().get("attach").getAsString(), attach);
  }

  @Test
  public void acceptsOptionalMerchantCodeAndOrderedParameters() {
    String attach = MemberCardActivity.buildAttach("trace", "id_9", "0001", 14, "4.9", "2", "1234567");
    assertEquals(attach, "trace&cell=[14_4.9_2_1234567]&card_id=[id_9]&user_card_code=[0001]");
    WxPayPartnerUnifiedOrderV3Request order = new WxPayPartnerUnifiedOrderV3Request();
    order.setAttach(attach);
    assertEquals(new Gson().toJsonTree(order).getAsJsonObject().get("attach").getAsString(), attach);
  }

  @Test
  public void supportsEnrollmentAndExactLengthLimit() {
    assertEquals(MemberCardActivity.buildAttach(null, "id", null, 0), "cell=[0]&card_id=[id]");
    int limit = 128 - "&cell=[0]&card_id=[id]".length();
    assertEquals(MemberCardActivity.buildAttach(StringUtils.repeat("商", limit), "id", null, 0).length(), 128);
  }

  @Test
  public void placesSubTemplateAccordingToTemplate() {
    assertEquals(MemberCardActivity.buildAttach(null, "id", null, 16, "00013", "30"), "cell=[16_00013_30]&card_id=[id]");
    assertEquals(MemberCardActivity.buildAttach(null, "id", null, 15, "4.9"), "cell=[15_4.9]&card_id=[id]");
    assertEquals(MemberCardActivity.buildAttach(null, "id", null, 15, "1200", "1"), "cell=[15_1200_1]&card_id=[id]");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsOversizedSubTemplate() {
    MemberCardActivity.buildAttach(null, "id", null, 9, "1200", "12345678");
  }

  @DataProvider
  public Object[][] invalidData() {
    return new Object[][]{
      {"cell=[3]", "id", null, 1, "40"},
      {"a&card_id=[old]", "id", null, 1, "40"},
      {"a&user_card_code=[old]", "id", null, 1, "40"},
      {null, " ", null, 1, "40"},
      {null, "id", "code]", 1, "40"},
      {null, "id", null, 14, "40"},
      {null, "id", null, 100000, "40"},
      {null, "id", null, 1, "4_0"},
      {null, "id", null, 1, "[40]"},
      {StringUtils.repeat("a", 129 - "&cell=[1_40]&card_id=[id]".length()), "id", null, 1, "40"}
    };
  }

  @Test(dataProvider = "invalidData", expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidAttach(String prefix, String id, String code, int template, String parameter) {
    MemberCardActivity.buildAttach(prefix, id, code, template, parameter);
  }
}
