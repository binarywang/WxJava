package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpExternalPayService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.externalpay.WxCpExternalPayMerchant;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpExternalPayTest {
  private static final String HOST = "https://api.test/custom";
  private WxCpService cp;
  private WxCpExternalPayService service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    service = new WxCpExternalPayServiceImpl(cp);
  }

  @Test
  public void merchantAndServiceEntry() throws Exception {
    WxCpService client = new WxCpServiceImpl();
    assertSame(client.getExternalPayService(), client.getExternalPayService());
    assertTrue(client.getExternalPayService() instanceof WxCpExternalPayServiceImpl);
    when(cp.post(HOST + "/cgi-bin/externalpay/getmerchant", "{\"mch_id\":\"001\"}")).thenReturn(
      "{\"errcode\":0,\"mch_id\":\"001\",\"merchant_name\":\"商户\",\"bind_status\":2,"
      + "\"allow_use_scope\":{\"user\":[\"u\"],\"partyid\":[1],\"tagid\":[2]}}");
    WxCpExternalPayMerchant merchant = service.getMerchant("001");
    assertEquals(merchant.getMchId(), "001");
    assertEquals(merchant.getMerchantName(), "商户");
    assertEquals(merchant.getBindStatus().intValue(), 2);
    assertEquals(merchant.getAllowUseScope().getUser().get(0), "u");
    assertEquals(merchant.getAllowUseScope().getPartyId().get(0).longValue(), 1L);
    assertEquals(merchant.getAllowUseScope().getTagId().get(0).longValue(), 2L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksUtf8ByteLimit() throws Exception {
    service.getMerchant("一二三四五六七八九十甲");
  }

  @Test
  public void hidesMerchantDataInErrors() throws Exception {
    when(cp.post(anyString(), anyString())).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-merchant\"}");
    try {
      service.getMerchant("001");
      fail("Expected API error");
    } catch (WxErrorException ex) {
      assertEquals(ex.getError().getErrorCode(), 48002);
      assertFalse(ex.getMessage().contains("private-merchant"));
    }
  }

  @Test
  public void sendsOnlySpecifiedScopeLists() throws Exception {
    String url = HOST + "/cgi-bin/externalpay/set_mch_use_scope";
    String request = "{\"mch_id\":\"001\",\"allow_use_scope\":{\"user\":[\"u\"],\"tagid\":[2]}}";
    when(cp.post(url, request)).thenReturn("{\"errcode\":0}");
    service.setMerchantUseScope("001", new WxCpExternalPayMerchant.Scope()
      .setUser(Collections.singletonList("u")).setTagId(Collections.singletonList(2L)));
    verify(cp).post(url, request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresScope() throws Exception {
    service.setMerchantUseScope("001", null);
  }
}
