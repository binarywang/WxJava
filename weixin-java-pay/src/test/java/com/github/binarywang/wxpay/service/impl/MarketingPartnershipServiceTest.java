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

  @Test
  public void listsByJsonEncodedFilters() throws Exception {
    String path = "/v3/marketing/partnerships?authorized_data="
      + "%7B%22business_type%22%3A%22BUSIFAVOR_STOCK%22%2C%22stock_id%22%3A%220%2B1%22%7D";
    AuthorizedStock filter = new AuthorizedStock().setBusinessType("BUSIFAVOR_STOCK").setStockId("0+1");
    client.expect("GET", path, "{\"limit\":20,\"offset\":0,\"total_count\":1}");
    assertEquals(service.list(filter, null, null, null).getTotalCount().longValue(), 1L);
    client.expect("GET", path + "&partner=%7B%22type%22%3A%22MERCHANT%22%2C%22merchant_id%22%3A%22001%22%7D"
      + "&offset=0&limit=50", "{\"data\":[{\"partner\":{\"type\":\"MERCHANT\",\"merchant_id\":\"001\"},"
      + "\"terminate_time\":\"2026-01-02T00:00:00Z\"}],\"offset\":0,\"limit\":50}");
    PartnershipPage page = service.list(filter, new MarketingPartner().setType("MERCHANT").setMerchantId("001"), 0, 50);
    assertNull(page.getTotalCount());
    assertEquals(page.getData().get(0).getPartner().getMerchantId(), "001");
    assertEquals(page.getData().get(0).getTerminateTime(), "2026-01-02T00:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsOversizedPage() throws Exception {
    service.list(stock(), null, 0, 51);
  }
}
