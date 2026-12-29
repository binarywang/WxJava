package me.chanjar.weixin.cp.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.acquisition.*;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpCustomerAcquisitionLinkTest {
  private static final String HOST = "https://api.test/proxy";
  private static final Gson GSON = new Gson();
  private WxCpService cp;
  private WxCpExternalContactServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> HOST + call.getArgument(0));
    service = new WxCpExternalContactServiceImpl(cp);
  }

  private JsonObject json(String value) {
    return GSON.fromJson(value, JsonObject.class);
  }

  @Test
  public void customerAcquisitionLinkList() throws Exception {
    String url = HOST + "/cgi-bin/externalcontact/customer_acquisition/list_link";
    when(cp.post(url, json("{}"))).thenReturn("{\"link_id_list\":[\"link\"],\"next_cursor\":\"001\"}");
    WxCpCustomerAcquisitionList first = service.customerAcquisitionLinkList(null, null);
    assertEquals(first.getLinkIdList().get(0), "link");
    when(cp.post(url, json("{\"limit\":100,\"cursor\":\"001\"}"))).thenReturn("{\"link_id_list\":[]}");
    assertTrue(service.customerAcquisitionLinkList(100, first.getNextCursor()).getLinkIdList().isEmpty());
  }
}
