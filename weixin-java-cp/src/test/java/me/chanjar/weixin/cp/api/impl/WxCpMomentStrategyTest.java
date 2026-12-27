package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyList;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpMomentStrategyTest {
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
    String url = "https://api.test/cgi-bin/externalcontact/moment_strategy/list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"strategy\":[{\"strategy_id\":4294967296}],"
      + "\"next_cursor\":\"next\"}");
    when(cp.post(url, "{\"cursor\":\"next\",\"limit\":1000}")).thenReturn("{\"errcode\":0,\"strategy\":[]}");
    WxCpStrategyList first = service.getMomentStrategyList(null, null);
    assertEquals(first.getStrategy().get(0).getStrategyId().longValue(), 4294967296L);
    WxCpStrategyList last = service.getMomentStrategyList(first.getNextCursor(), 1000);
    assertTrue(last.getStrategy().isEmpty());
    assertNull(last.getNextCursor());
  }

  @Test
  public void readsPrivilegesAndAdministrators() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/moment_strategy/get";
    when(cp.post(url, "{\"strategy_id\":9}")).thenReturn("{\"errcode\":0,\"strategy\":{"
      + "\"strategy_id\":9,\"parent_id\":1,\"admin_list\":[\"admin\"],\"privilege\":{\"view_moment_list\":true,"
      + "\"send_moment\":false,\"manage_moment_cover_and_sign\":true}}}");
    WxCpMomentStrategyInfo.Strategy info = service.getMomentStrategy(9).getStrategy();
    assertEquals(info.getParentId().longValue(), 1L);
    assertTrue(info.getPrivilege().getViewMomentList());
    assertFalse(info.getPrivilege().getSendMoment());
    assertTrue(info.getPrivilege().getManageMomentCoverAndSign());
  }
}
