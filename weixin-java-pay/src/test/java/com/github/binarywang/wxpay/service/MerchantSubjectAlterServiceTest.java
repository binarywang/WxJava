package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterQueryResult;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRequest;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRequest.BusinessLicenseInfo;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRequest.LegalPersonInfo;
import com.github.binarywang.wxpay.bean.subjectalter.MerchantSubjectAlterRequest.UboInfo;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.impl.WxPayServiceJoddHttpImpl;
import com.google.gson.JsonObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;

public class MerchantSubjectAlterServiceTest {
  private static final String BASE = "https://api.mch.weixin.qq.com/v3/mchalterapply/mchsubjectalterapplyment";

  @Test
  public void encryptsIdentityFieldsForEachPersonWithoutMutatingRequest() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    MerchantSubjectAlterService service = pay.getMerchantSubjectAlterService();
    Assert.assertSame(service, pay.getMerchantSubjectAlterService());
    MerchantSubjectAlterRequest request = new MerchantSubjectAlterRequest().setMerchantCode("merchant")
      .setOutRequestNo("request_1").setAlterScope("ALTER_SCOPE_FULL").setFinanceInstitution(false)
      .setBusinessLicenseInfo(new BusinessLicenseInfo().setLegalPerson("执照姓名").setLicenseCopy("media"))
      .setLegalPersonInfo(new LegalPersonInfo().setCardName("法人").setCardNumber("id").setCardAddress("地址"))
      .setUboInfoList(Arrays.asList(
        new UboInfo().setCardName("甲").setCardNumber("a").setCardAddress("地址甲").setCardFront("front"),
        new UboInfo().setCardName("乙").setCardNumber("b").setCardAddress("地址乙")));
    pay.response = "{\"apply_id\":\"0000000000000000000000123\"}";
    for (int i = 0; i < 2; i++) {
      Assert.assertEquals(service.submit(request).getApplyId(), "0000000000000000000000123");
      Assert.assertEquals(pay.method, "POST_SERIAL");
      Assert.assertEquals(pay.url, BASE);
      JsonObject body = pay.json();
      Assert.assertEquals(body.get("merchant_code").getAsString(), "merchant");
      Assert.assertEquals(body.get("out_request_no").getAsString(), "request_1");
      Assert.assertFalse(body.get("finance_institution").getAsBoolean());
      Assert.assertFalse(body.has("certificate_info"));
      Assert.assertEquals(body.getAsJsonObject("business_license_info").get("legal_person").getAsString(), "执照姓名");
      assertPerson(pay, body.getAsJsonObject("legal_person_info"), "法人", "id", "地址");
      JsonObject first = body.getAsJsonArray("ubo_info_list").get(0).getAsJsonObject();
      Assert.assertEquals(first.get("card_front").getAsString(), "front");
      assertPerson(pay, first, "甲", "a", "地址甲");
      assertPerson(pay, body.getAsJsonArray("ubo_info_list").get(1).getAsJsonObject(), "乙", "b", "地址乙");
    }
    Assert.assertEquals(request.getLegalPersonInfo().getCardName(), "法人");
    Assert.assertEquals(request.getUboInfoList().get(1).getCardNumber(), "b");
  }

  private static void assertPerson(RecordingV3PayService pay, JsonObject person, String name, String number, String address)
    throws Exception {
    Assert.assertEquals(pay.decrypt(person.get("card_name").getAsString()), name);
    Assert.assertEquals(pay.decrypt(person.get("card_number").getAsString()), number);
    Assert.assertEquals(pay.decrypt(person.get("card_address").getAsString()), address);
  }

  @Test
  public void queryByBothIdentifiersReadsAuditDetails() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    pay.response = "{\"merchant_code\":\"m\",\"out_request_no\":\"out\",\"apply_id\":\"123\","
      + "\"state\":\"REJECTED\",\"audit_reject_reason\":\"退回\","
      + "\"audit_reject_detail\":[{\"param_name\":\"license_copy\",\"reject_reason\":\"图片模糊\"}]}";
    MerchantSubjectAlterService service = pay.getMerchantSubjectAlterService();
    MerchantSubjectAlterQueryResult result = service.queryByOutRequestNo("m/1", "out+#");
    Assert.assertEquals(pay.method, "GET");
    Assert.assertEquals(pay.url, BASE + "/merchant/m%2F1/out-request-no/out%2B%23");
    Assert.assertEquals(result.getState(), "REJECTED");
    Assert.assertEquals(result.getAuditRejectReason(), "退回");
    Assert.assertEquals(result.getAuditRejectDetail().get(0).getParamName(), "license_copy");
    Assert.assertEquals(result.getAuditRejectDetail().get(0).getRejectReason(), "图片模糊");
    Assert.assertEquals(service.queryByApplyId("123").getOutRequestNo(), "out");
    Assert.assertEquals(pay.method, "GET");
    Assert.assertEquals(pay.url, BASE + "/123");
  }

  @Test
  public void revokeSendsEmptyBodyAndPreservesFailureStatus() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    pay.response = "{\"result\":\"FAIL\"}";
    Assert.assertEquals(pay.getMerchantSubjectAlterService().revoke("id/1").getResult(), "FAIL");
    Assert.assertEquals(pay.method, "POST");
    Assert.assertEquals(pay.url, BASE + "/id%2F1/revoke");
    Assert.assertEquals(pay.body, "");
    pay.failure = new WxPayException("test");
    try {
      pay.getMerchantSubjectAlterService().revoke("id");
      Assert.fail();
    } catch (WxPayException e) {
      Assert.assertSame(e, pay.failure);
    }
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddDoesNotSupportV3() {
    new WxPayServiceJoddHttpImpl().getMerchantSubjectAlterService();
  }
}
