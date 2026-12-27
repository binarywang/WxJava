package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpMarketCodeService;
import me.chanjar.weixin.mp.api.impl.WxMpMarketCodeApplicationTest.Client;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeActivationRequest;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeInfo;
import me.chanjar.weixin.mp.bean.marketcode.WxMpMarketCodeQuery;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxMpMarketCodeActivationTest {
  private static final String INFO = "{\"errcode\":0,\"code\":\"001234567\",\"application_id\":5000000000,"
    + "\"isv_application_id\":\"batch\",\"activity_name\":\"activity\",\"product_code\":\"0099\","
    + "\"code_start\":0,\"code_end\":99,\"wxa_type\":2,\"wxa_appid\":\"app\",\"wxa_path\":\"pages/test\"}";

  @Test
  public void activatesInclusiveRangeWithOptionalVersion() throws Exception {
    Client client = new Client();
    client.response = "{\"errcode\":0}";
    WxMpMarketCodeActivationRequest request = new WxMpMarketCodeActivationRequest().setApplicationId(5000000000L)
      .setCodeStart(0L).setCodeEnd(99L).setActivityName("activity").setProductBrand("brand").setProductTitle("title")
      .setProductCode("0099").setWxaAppid("app").setWxaPath("pages/test");
    client.getMarketCodeService().activateCodes(request);
    client.check("codeactive", "{\"application_id\":5000000000,\"code_start\":0,\"code_end\":99,"
      + "\"activity_name\":\"activity\",\"product_brand\":\"brand\",\"product_title\":\"title\","
      + "\"product_code\":\"0099\",\"wxa_appid\":\"app\",\"wxa_path\":\"pages/test\"}");
    client.getMarketCodeService().activateCodes(request.setWxaType(2));
    assertEquals(client.request.get("wxa_type").getAsInt(), 2);
  }

  @Test
  public void acceptsEachLookupModeAndRetainsLeadingZeros() throws Exception {
    Client client = new Client();
    client.response = INFO;
    WxMpMarketCodeService api = client.getMarketCodeService();
    WxMpMarketCodeInfo result = api.queryActivation(new WxMpMarketCodeQuery().setApplicationId(5000000000L).setCodeIndex(0L));
    client.check("codeactivequery", "{\"application_id\":5000000000,\"code_index\":0}");
    assertEquals(result.getCode(), "001234567");
    assertEquals(result.getProductCode(), "0099");
    assertEquals(result.getWxaType(), Integer.valueOf(2));
    api.queryActivation(new WxMpMarketCodeQuery().setCode("001234567"));
    client.check("codeactivequery", "{\"code\":\"001234567\"}");
    api.queryActivation(new WxMpMarketCodeQuery().setCodeUrl("example.org/q"));
    client.check("codeactivequery", "{\"code_url\":\"example.org/q\"}");
  }

  @Test
  public void exchangesTicketAndHidesFailures() throws Exception {
    Client client = new Client();
    client.response = INFO;
    WxMpMarketCodeInfo code = client.getMarketCodeService().ticketToCode("user", "test-ticket");
    client.check("tickettocode", "{\"openid\":\"user\",\"code_ticket\":\"test-ticket\"}");
    assertEquals(code.getApplicationId(), Long.valueOf(5000000000L));
    assertEquals(code.getActivityName(), "activity");
    assertEquals(code.getWxaPath(), "pages/test");
    Client failed = new Client() {
      @Override
      public String post(WxMpApiUrl url, String data) throws WxErrorException {
        throw new WxErrorException(new WxError(40003, data));
      }
    };
    try {
      failed.getMarketCodeService().ticketToCode("user", "test-ticket");
      fail("Expected a WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40003);
      assertFalse(e.getMessage().contains("test-ticket"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingOffset() throws Exception {
    new Client().getMarketCodeService().queryActivation(new WxMpMarketCodeQuery().setApplicationId(1L));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsAmbiguousLookup() throws Exception {
    new Client().getMarketCodeService().queryActivation(new WxMpMarketCodeQuery().setCode("code").setCodeUrl("url"));
  }
}
