package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiver;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverId;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.util.EntityUtils;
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

  @Test
  public void queriesReviewStatusWithAccountInPathOnly() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.response = "{\"state\":\"AUDIT_FAILED\",\"fail_reason\":\"PARTNERSHIP_NOT_SUPPORTED\"}";
    GlobalProfitSharingReceiverId id = new GlobalProfitSharingReceiverId().setType("PERSONAL_SUB_OPENID")
      .setSubMchId("sub").setSubAppId("child+1").setAccount("user/1");
    GlobalProfitSharingReceiver result = client.getGlobalProfitSharingService().queryReceiver(id);
    assertEquals(client.method, "GET_SERIAL");
    assertEquals(client.url, "https://apihk.mch.weixin.qq.com/v3/global/profit-sharing/receivers/user%2F1"
      + "?sub_mchid=sub&sub_appid=child%2B1&type=PERSONAL_SUB_OPENID");
    assertEquals(result.getState(), "AUDIT_FAILED");
    assertEquals(result.getFailReason(), "PARTNERSHIP_NOT_SUPPORTED");
    assertEquals(id.getAccount(), "user/1");
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*应用 ID.*")
  public void requiresMatchingAppForPersonalAccount() throws Exception {
    GlobalProfitSharingReceiverId id = new GlobalProfitSharingReceiverId().setType("PERSONAL_SUB_OPENID")
      .setAppId("wrongApp").setAccount("recipient");
    new RecordingV3PayService().getGlobalProfitSharingService().queryReceiver(id);
  }

  @Test
  public void sendsDeleteWithJsonBodyAndNoQuery() throws Exception {
    final HttpRequestBase[] sent = new HttpRequestBase[1];
    RecordingV3PayService client = new RecordingV3PayService() {
      @Override
      public String requestV3(String url, HttpRequestBase request) {
        assertEquals(url, request.getURI().toString());
        sent[0] = request;
        return null;
      }
    };
    GlobalProfitSharingReceiverId id = new GlobalProfitSharingReceiverId().setType("PERSONAL_OPENID")
      .setAppId("app").setAccount("recipient").setSubMchId("sub");
    client.getGlobalProfitSharingService().deleteReceiver(id);
    assertEquals(sent[0].getMethod(), "DELETE");
    assertEquals(sent[0].getURI().toString(), "https://apihk.mch.weixin.qq.com/v3/global/profit-sharing/receivers");
    String body = EntityUtils.toString(((HttpEntityEnclosingRequestBase) sent[0]).getEntity());
    assertEquals(new Gson().fromJson(body, JsonObject.class), new Gson().toJsonTree(id));
    assertTrue(body.contains("\"sub_mchid\":\"sub\""));
    assertTrue(body.contains("\"appid\":\"app\""));
  }
}
