package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiver;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class GlobalProfitSharingReceiverTest {
  private GlobalProfitSharingReceiverRequest receiver() {
    return new GlobalProfitSharingReceiverRequest().setType("MERCHANT_ID").setSubMchId("sub")
      .setAccount("recipient").setName("测试商户").setRelationType("SUPPLIER").setScene("供应商结算")
      .setExpectedRatio(2500).setMajorService("商品供应").setApplicationFileId("application-01")
      .setPartnershipFileId("partnership-01");
  }

  @Test
  public void sendsEncryptedMerchantNameAndEvidence() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.response = "{\"account\":\"recipient\",\"state\":\"INIT\",\"expected_ratio\":2500,"
      + "\"application_file_id\":\"application-01\",\"partnership_file_id\":\"partnership-01\"}";
    GlobalProfitSharingReceiverRequest request = receiver();
    GlobalProfitSharingReceiver result = client.getGlobalProfitSharingService().addReceiver(request);
    assertEquals(client.url, "https://apihk.mch.weixin.qq.com/v3/global/profit-sharing/receivers");
    assertEquals(client.method, "POST_SERIAL");
    assertEquals(client.json().get("major_service").getAsString(), "商品供应");
    assertEquals(client.json().get("expected_ratio").getAsInt(), 2500);
    assertEquals(client.json().get("partnership_file_id").getAsString(), "partnership-01");
    assertEquals(client.json().get("application_file_id").getAsString(), "application-01");
    assertFalse(client.body.contains("测试商户"));
    assertEquals(client.decrypt(client.json().get("name").getAsString()), request.getName());
    assertEquals(request.getName(), "测试商户");
    assertEquals(result.getState(), "INIT");
    assertEquals(result.getAccount(), "recipient");
    assertEquals(result.getPartnershipFileId(), "partnership-01");
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*授权.*")
  public void rejectsUnconfirmedPersonalName() throws Exception {
    GlobalProfitSharingReceiverRequest request = receiver().setType("PERSONAL_OPENID")
      .setAppId("app").setName("测试用户");
    new RecordingV3PayService().getGlobalProfitSharingService().addReceiver(request);
  }

  @Test
  public void acceptsPersonalRecipientWithoutName() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.response = "{\"state\":\"AUDIT_FAILED\",\"fail_description\":\"请补充材料\"}";
    GlobalProfitSharingReceiverRequest request = receiver().setType("PERSONAL_OPENID").setAppId("app")
      .setName(null).setRelationType("CUSTOM").setCustomRelation("合作方").setMajorService(null);
    GlobalProfitSharingReceiver result = client.getGlobalProfitSharingService().addReceiver(request);
    assertFalse(client.json().has("name"));
    assertEquals(client.json().get("custom_relation").getAsString(), "合作方");
    assertEquals(result.getFailDescription(), "请补充材料");
  }
}
