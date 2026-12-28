package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingOrder;
import com.github.binarywang.wxpay.bean.global.GlobalProfitSharingRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.google.gson.JsonObject;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.testng.Assert.*;

public class GlobalProfitSharingOrderTest {
  private GlobalProfitSharingRequest request() {
    GlobalProfitSharingRequest.Receiver receiver = new GlobalProfitSharingRequest.Receiver()
      .setType("PERSONAL_SUB_OPENID").setAccount("recipient").setName("测试用户").setAuthorized(true)
      .setCurrency("CNY").setAmount(120L).setDescription("服务费");
    return new GlobalProfitSharingRequest().setSubMchId("sub").setSubAppId("child")
      .setTransactionId("tx").setOutOrderNo("order-1").setUnfreezeUnsplit(false)
      .setReceivers(Collections.singletonList(receiver));
  }

  @Test
  public void encryptsAuthorizedNamesOnACopyAndKeepsFalse() throws Exception {
    RecordingV3PayService client = new RecordingV3PayService();
    client.response = "{\"state\":\"PROCESSING\",\"order_id\":\"0001\",\"out_order_no\":\"order-1\","
      + "\"receivers\":[{\"account\":\"recipient\",\"amount\":120,\"result\":\"PENDING\"}]}";
    GlobalProfitSharingRequest request = request();
    GlobalProfitSharingOrder result = client.getGlobalProfitSharingService().requestSharing(request);
    assertEquals(client.method, "POST_SERIAL");
    assertEquals(client.url, "https://apihk.mch.weixin.qq.com/v3/global/profit-sharing/orders");
    assertEquals(client.json().get("sub_appid").getAsString(), "child");
    assertEquals(client.json().get("sub_mchid").getAsString(), "sub");
    assertFalse(client.json().get("unfreeze_unsplit").getAsBoolean());
    JsonObject receiver = client.json().getAsJsonArray("receivers").get(0).getAsJsonObject();
    assertTrue(receiver.get("authorized").getAsBoolean());
    assertEquals(receiver.get("amount").getAsLong(), 120L);
    assertFalse(client.body.contains("测试用户"));
    assertEquals(client.decrypt(receiver.get("name").getAsString()), "测试用户");
    assertEquals(request.getReceivers().get(0).getName(), "测试用户");
    assertEquals(result.getState(), "PROCESSING");
    assertEquals(result.getOrderId(), "0001");
    assertEquals(result.getReceivers().get(0).getResult(), "PENDING");
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*授权.*")
  public void rejectsNamesWithoutConsent() throws Exception {
    GlobalProfitSharingRequest request = request();
    request.getReceivers().get(0).setAuthorized(false);
    new RecordingV3PayService().getGlobalProfitSharingService().requestSharing(request);
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*50.*")
  public void limitsReceiverCount() throws Exception {
    GlobalProfitSharingRequest request = request();
    request.setReceivers(Collections.nCopies(51, request.getReceivers().get(0)));
    new RecordingV3PayService().getGlobalProfitSharingService().requestSharing(request);
  }

  @Test(expectedExceptions = WxPayException.class, expectedExceptionsMessageRegExp = ".*解冻.*")
  public void requiresExplicitUnfreezeChoice() throws Exception {
    new RecordingV3PayService().getGlobalProfitSharingService().requestSharing(request().setUnfreezeUnsplit(null));
  }
}
