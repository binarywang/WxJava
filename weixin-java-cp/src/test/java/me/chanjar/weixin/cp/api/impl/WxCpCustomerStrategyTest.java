package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpCustomerStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyList;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpCustomerStrategyTest {
  private WxCpService cp;
  private WxCpExternalContactStrategyServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    service = new WxCpExternalContactStrategyServiceImpl(cp);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void listsStrategiesWithOptionalCursor() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/customer_strategy/list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"strategy\":[{\"strategy_id\":4294967296}],"
      + "\"next_cursor\":\"next\"}");
    when(cp.post(url, "{\"cursor\":\"next\",\"limit\":1000}")).thenReturn("{\"errcode\":0,\"strategy\":[]}");
    WxCpStrategyList first = service.getCustomerStrategyList(null, null);
    assertEquals(first.getStrategy().get(0).getStrategyId().longValue(), 4294967296L);
    WxCpStrategyList last = service.getCustomerStrategyList(first.getNextCursor(), 1000);
    assertTrue(last.getStrategy().isEmpty());
    assertNull(last.getNextCursor());
  }

  @Test
  public void exposesServiceAndSanitizesErrors() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/customer_strategy/list";
    assertTrue(new WxCpServiceImpl().getExternalContactStrategyService() instanceof WxCpExternalContactStrategyServiceImpl);
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":48002,\"errmsg\":\"private-member\"}");
    try {
      service.getCustomerStrategyList(null, null);
      fail("Expected permission error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 48002);
      assertFalse(e.getMessage().contains("private-member"));
    }
  }

  @Test
  public void readsPrivilegesAndAdministrators() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/customer_strategy/get";
    when(cp.post(url, "{\"strategy_id\":9}")).thenReturn("{\"errcode\":0,\"strategy\":{"
      + "\"strategy_id\":9,\"parent_id\":0,\"strategy_name\":\"sales\",\"create_time\":1557838797,"
      + "\"admin_list\":[\"admin\"],\"privilege\":{\"share_customer\":false,\"manage_customer_tag\":true}}}");
    WxCpCustomerStrategyInfo.Strategy info = service.getCustomerStrategy(9).getStrategy();
    assertEquals(info.getStrategyId().longValue(), 9L);
    assertEquals(info.getParentId().longValue(), 0L);
    assertEquals(info.getCreateTime().longValue(), 1557838797L);
    assertEquals(info.getStrategyName(), "sales");
    assertEquals(info.getAdminList().get(0), "admin");
    assertFalse(info.getPrivilege().getShareCustomer());
    assertTrue(info.getPrivilege().getManageCustomerTag());
    assertNull(info.getPrivilege().getOperResignGroup());
  }
}
