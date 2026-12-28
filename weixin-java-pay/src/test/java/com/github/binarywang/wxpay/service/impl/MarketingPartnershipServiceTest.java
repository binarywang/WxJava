package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.partnership.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.MarketingPartnershipService;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class MarketingPartnershipServiceTest {
  private MarketingApiTestClient client;
  private MarketingPartnershipService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getMarketingPartnershipService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getMarketingPartnershipService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getMarketingPartnershipService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getMarketingPartnershipService();
  }

  private AuthorizedStock stock() {
    return new AuthorizedStock().setBusinessType("FAVOR_STOCK").setStockId("0001");
  }

  @Test
  public void buildsIdempotentPartnership() throws Exception {
    MarketingPartner partner = new MarketingPartner().setType("APPID").setAppid("test-app");
    client.expect("POST", "/v3/marketing/partnerships/build",
      "{\"partner\":{\"type\":\"APPID\",\"appid\":\"test-app\"},\"state\":\"ESTABLISHED\","
        + "\"authorized_data\":{\"business_type\":\"FAVOR_STOCK\",\"stock_id\":\"0001\"},"
        + "\"build_time\":\"2026-01-01T12:00:00+08:00\"}");
    for (int attempt = 0; attempt < 2; attempt++) {
      MarketingPartnership result = service.build("retry_1|*-", partner, stock());
      assertEquals(client.key, "retry_1|*-");
      assertEquals(client.body.toString(), "{\"partner\":{\"type\":\"APPID\",\"appid\":\"test-app\"},"
        + "\"authorized_data\":{\"business_type\":\"FAVOR_STOCK\",\"stock_id\":\"0001\"}}");
      assertEquals(result.getState(), "ESTABLISHED");
      assertEquals(result.getAuthorizedData().getStockId(), "0001");
      assertEquals(result.getBuildTime(), "2026-01-01T12:00:00+08:00");
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresPartnerIdentifier() throws Exception {
    service.build("request", new MarketingPartner().setType("MERCHANT").setAppid("app"), stock());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidIdempotencyHeader() throws Exception {
    service.build("invalid\nvalue", new MarketingPartner().setType("MERCHANT").setMerchantId("001"), stock());
  }
}
