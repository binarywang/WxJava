package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.service.MerchantViolationService;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class MerchantViolationServiceTest {
  private MarketingApiTestClient client;
  private MerchantViolationService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getMerchantViolationService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getMerchantViolationService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getMerchantViolationService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getMerchantViolationService();
  }

  @Test
  public void readsExistingAddress() throws Exception {
    client.expect("GET", "/v3/merchant-risk-manage/violation-notifications", "{\"notify_url\":\"https://example.test/notify\"}");
    assertEquals(service.getNotifyUrl().getNotifyUrl(), "https://example.test/notify");
    assertNull(client.body);
  }

  @Test
  public void acceptsMissingAddress() throws Exception {
    client.expect("GET", "/v3/merchant-risk-manage/violation-notifications", "{}");
    assertNull(service.getNotifyUrl().getNotifyUrl());
  }

  @Test
  public void deletesWithoutRequestOrResponseBody() throws Exception {
    client.expect("DELETE", "/v3/merchant-risk-manage/violation-notifications", "");
    service.deleteNotifyUrl();
    assertNull(client.body);
  }
}
