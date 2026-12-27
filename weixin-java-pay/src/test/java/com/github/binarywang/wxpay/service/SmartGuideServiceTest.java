package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.smartguide.SmartGuideAssignRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideQueryRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideQueryResult;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideRegisterRequest;
import com.github.binarywang.wxpay.bean.smartguide.SmartGuideUpdateRequest;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.impl.WxPayServiceJoddHttpImpl;
import com.google.gson.JsonObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URLDecoder;

public class SmartGuideServiceTest {
  private static final String BASE = "https://api.mch.weixin.qq.com/v3/smartguide/guides";

  @Test
  public void registerAndUpdateEncryptCopies() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    SmartGuideService service = pay.getSmartGuideService();
    Assert.assertSame(service, pay.getSmartGuideService());
    SmartGuideRegisterRequest request = new SmartGuideRegisterRequest().setCorpId("corp").setStoreId(5000000000L)
      .setUserId("member").setName("测试员工").setMobile("test-number").setAvatar("avatar").setQrCode("qr");
    pay.response = "{\"guide_id\":\"guide-1\"}";
    for (int i = 0; i < 2; i++) {
      Assert.assertEquals(service.registerGuide(request).getGuideId(), "guide-1");
      Assert.assertEquals(pay.url, BASE);
      Assert.assertEquals(pay.method, "POST_SERIAL");
      JsonObject body = pay.json();
      Assert.assertFalse(body.has("sub_mchid"));
      Assert.assertEquals(body.get("store_id").getAsLong(), 5000000000L);
      Assert.assertEquals(body.get("corpid").getAsString(), "corp");
      Assert.assertEquals(body.get("userid").getAsString(), "member");
      Assert.assertEquals(body.get("qr_code").getAsString(), "qr");
      Assert.assertEquals(pay.decrypt(body.get("name").getAsString()), "测试员工");
      Assert.assertEquals(pay.decrypt(body.get("mobile").getAsString()), "test-number");
      Assert.assertEquals(request.getName(), "测试员工");
    }
    pay.response = null;
    service.updateGuide("guide/+ 1", new SmartGuideUpdateRequest().setSubMchId("sub")
      .setName("新姓名").setMobile("new-number").setGroupQrcode("group-qr"));
    Assert.assertEquals(pay.url, BASE + "/guide%2F%2B%201");
    Assert.assertEquals(pay.method, "PATCH");
    Assert.assertEquals(pay.json().get("sub_mchid").getAsString(), "sub");
    Assert.assertEquals(pay.json().get("group_qrcode").getAsString(), "group-qr");
    Assert.assertFalse(pay.json().has("avatar"));
    Assert.assertEquals(pay.decrypt(pay.json().get("name").getAsString()), "新姓名");
    Assert.assertEquals(pay.decrypt(pay.json().get("mobile").getAsString()), "new-number");
  }

  @Test
  public void queryEncodesCiphertextAndDecryptsEachGuide() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    pay.response = "{\"data\":[{\"guide_id\":\"a\",\"store_id\":5000000000,\"userid\":\"u\",\"name\":\""
      + pay.encrypt("测试员工") + "\",\"mobile\":\"" + pay.encrypt("phone") + "\"},{\"work_id\":\"worker\"}],"
      + "\"total_count\":5,\"limit\":2,\"offset\":1}";
    SmartGuideQueryRequest request = new SmartGuideQueryRequest().setSubMchId("sub").setStoreId(5000000000L)
      .setUserId("u+&").setMobile("phone").setWorkId("w /").setLimit(2).setOffset(1);
    SmartGuideQueryResult result = pay.getSmartGuideService().queryGuides(request);
    Assert.assertEquals(pay.method, "GET_SERIAL");
    Assert.assertTrue(pay.url.startsWith(BASE + "?sub_mchid=sub&store_id=5000000000&userid=u%2B%26&mobile="));
    Assert.assertTrue(pay.url.endsWith("&work_id=w%20%2F&limit=2&offset=1"));
    String encoded = pay.url.split("mobile=")[1].split("&")[0];
    Assert.assertEquals(pay.decrypt(URLDecoder.decode(encoded, "UTF-8")), "phone");
    Assert.assertEquals(request.getMobile(), "phone");
    Assert.assertEquals(result.getTotalCount().intValue(), 5);
    Assert.assertEquals(result.getData().get(0).getName(), "测试员工");
    Assert.assertEquals(result.getData().get(0).getMobile(), "phone");
    Assert.assertEquals(result.getData().get(1).getWorkId(), "worker");
    Assert.assertNull(result.getData().get(1).getMobile());
    pay.response = "{\"total_count\":0}";
    Assert.assertNull(pay.getSmartGuideService().queryGuides(new SmartGuideQueryRequest().setStoreId(1L)).getData());
    Assert.assertEquals(pay.url, BASE + "?store_id=1");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void invalidCiphertextFailsQuery() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    pay.response = "{\"data\":[{\"name\":\"!\"}]}";
    pay.getSmartGuideService().queryGuides(new SmartGuideQueryRequest().setStoreId(1L));
  }

  @Test
  public void assignUsesMerchantOrderAndPropagatesFailure() throws Exception {
    RecordingV3PayService pay = new RecordingV3PayService();
    SmartGuideAssignRequest request = new SmartGuideAssignRequest().setSubMchId("sub").setOutTradeNo("order");
    pay.getSmartGuideService().assignGuide("g/1", request);
    Assert.assertEquals(pay.method, "POST");
    Assert.assertEquals(pay.url, BASE + "/g%2F1/assign");
    Assert.assertEquals(pay.json().get("out_trade_no").getAsString(), "order");
    Assert.assertEquals(pay.json().get("sub_mchid").getAsString(), "sub");
    pay.failure = new WxPayException("test");
    try {
      pay.getSmartGuideService().assignGuide("g", request);
      Assert.fail();
    } catch (WxPayException e) {
      Assert.assertSame(e, pay.failure);
    }
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void joddDoesNotSupportV3() {
    new WxPayServiceJoddHttpImpl().getSmartGuideService();
  }
}
