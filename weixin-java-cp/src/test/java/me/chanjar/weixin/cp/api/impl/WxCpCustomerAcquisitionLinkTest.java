package me.chanjar.weixin.cp.api.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.Date;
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

  @Test
  public void customerAcquisitionLinkGet() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalcontact/customer_acquisition/get", json("{\"link_id\":\"link\"}")))
      .thenReturn("{\"link\":{\"link_name\":\"a\",\"url\":\"https://example.test\","
      + "\"skip_verify\":false,\"mark_source\":true,\"create_time\":3000000000},"
      + "\"range\":{\"user_list\":[\"a\"],\"department_list\":[3]},"
      + "\"priority_option\":{\"priority_type\":2,\"priority_userid_list\":[\"u\"]}}");
    WxCpCustomerAcquisitionInfo result = service.customerAcquisitionLinkGet("link");
    assertFalse(result.getSkipVerify());
    assertTrue(result.getLink().getMarkSource());
    assertEquals(result.getLink().getCreateTime().longValue(), 3000000000L);
    assertEquals(result.getRange().getDepartmentList().get(0), "3");
    assertEquals(result.getPriorityOption().getPriorityType().intValue(), 2);
    assertEquals(result.getPriorityOption().getPriorityUserIdList().get(0), "u");
    assertTrue(WxCpCustomerAcquisitionInfo.fromJson("{\"skip_verify\":true}").getSkipVerify());
  }

  @Test
  public void customerAcquisitionLinkCreate() throws Exception {
    WxCpCustomerAcquisitionRequest request = new WxCpCustomerAcquisitionRequest();
    request.setLinkName("a");
    request.setMarkSource(false);
    request.setSkipVerify(false);
    WxCpCustomerAcquisitionInfo.Range range = new WxCpCustomerAcquisitionInfo.Range();
    range.setDepartmentList(Collections.singletonList("3"));
    request.setRange(range);
    WxCpCustomerAcquisitionInfo.PriorityOption priority = new WxCpCustomerAcquisitionInfo.PriorityOption();
    priority.setPriorityType(2);
    priority.setPriorityUserIdList(Collections.singletonList("u"));
    request.setPriorityOption(priority);
    when(cp.post(eq(HOST + "/cgi-bin/externalcontact/customer_acquisition/create_link"), anyString())).thenAnswer(call -> {
      JsonObject body = json(call.getArgument(1, String.class));
      assertEquals(body, json("{\"link_name\":\"a\",\"mark_source\":false,\"skip_verify\":false,"
      + "\"range\":{\"department_list\":[3]},"
      + "\"priority_option\":{\"priority_type\":2,\"priority_userid_list\":[\"u\"]}}"));
      return "{\"link\":{\"link_id\":\"new\",\"link_name\":\"a\",\"create_time\":3000000000}}";
    });
    assertEquals(service.customerAcquisitionLinkCreate(request).getLink().getLinkId(), "new");
    assertEquals(range.getDepartmentList().get(0), "3");
  }

  @Test
  public void customerAcquisitionUpdate() throws Exception {
    WxCpCustomerAcquisitionRequest request = new WxCpCustomerAcquisitionRequest();
    request.setLinkId("link");
    WxCpCustomerAcquisitionInfo.PriorityOption priority = new WxCpCustomerAcquisitionInfo.PriorityOption();
    priority.setPriorityType(1);
    request.setPriorityOption(priority);
    request.setMarkSource(false);
    when(cp.post(eq(HOST + "/cgi-bin/externalcontact/customer_acquisition/update_link"), anyString())).thenAnswer(call -> {
      assertEquals(json(call.getArgument(1, String.class)), json(
        "{\"link_id\":\"link\",\"priority_option\":{\"priority_type\":1},\"mark_source\":false}"));
      return "{\"errcode\":0}";
    });
    assertEquals(service.customerAcquisitionUpdate(request).getErrcode().longValue(), 0L);
  }

  @Test
  public void customerAcquisitionLinkDelete() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalcontact/customer_acquisition/delete_link",
      json("{\"link_id\":\"link\"}"))).thenReturn("{\"errcode\":0}");
    assertEquals(service.customerAcquisitionLinkDelete("link").getErrcode().longValue(), 0L);
  }

  @Test
  public void customerAcquisitionCustomer() throws Exception {
    String url = HOST + "/cgi-bin/externalcontact/customer_acquisition/customer";
    when(cp.post(url, json("{\"link_id\":\"link\"}"))).thenReturn(
      "{\"customer_list\":[{\"external_userid\":\"e\",\"userid\":\"u\","
      + "\"chat_status\":2,\"state\":\"source\"}],\"next_cursor\":\"02\"}");
    WxCpCustomerAcquisitionCustomerList first = service.customerAcquisitionCustomer("link", null, null);
    WxCpCustomerAcquisitionCustomerList.Customer customer = first.getCustomerList().get(0);
    assertEquals(customer.getChatStatus().intValue(), 2);
    assertEquals(customer.getUserid(), "u");
    assertEquals(customer.getExternalUserid(), "e");
    assertEquals(customer.getState(), "source");
    when(cp.post(url, json("{\"link_id\":\"link\",\"limit\":1000,\"cursor\":\"02\"}")))
      .thenReturn("{\"customer_list\":[]}");
    assertTrue(service.customerAcquisitionCustomer("link", 1000, first.getNextCursor()).getCustomerList().isEmpty());
  }

  @Test
  public void customerAcquisitionQuota() throws Exception {
    when(cp.get(HOST + "/cgi-bin/externalcontact/customer_acquisition_quota", null)).thenReturn(
      "{\"total\":100,\"balance\":23,\"quota_list\":[{\"expire_date\":3000000000,"
      + "\"balance\":13},{\"expire_date\":3000086400,\"balance\":10}]}");
    WxCpCustomerAcquisitionQuota quota = service.customerAcquisitionQuota();
    assertEquals(quota.getTotal().intValue(), 100);
    assertEquals(quota.getBalance().intValue(), 23);
    assertEquals(quota.getQuotaList().get(0).getExpireDate().longValue(), 3000000000L);
    assertEquals(quota.getQuotaList().get(1).getBalance().intValue(), 10);
  }

  @Test
  public void customerAcquisitionStatistic() throws Exception {
    when(cp.post(HOST + "/cgi-bin/externalcontact/customer_acquisition/statistic",
      json("{\"link_id\":\"link\",\"start_time\":1800000000,\"end_time\":1800086400}")))
      .thenReturn("{\"click_link_customer_cnt\":7,\"new_customer_cnt\":2}");
    WxCpCustomerAcquisitionStatistic stats = service.customerAcquisitionStatistic("link",
      new Date(1800000000123L), new Date(1800086400456L));
    assertEquals(stats.getClickLinkCustomerCnt().intValue(), 7);
    assertEquals(stats.getNewCustomerCnt().intValue(), 2);
  }
}
