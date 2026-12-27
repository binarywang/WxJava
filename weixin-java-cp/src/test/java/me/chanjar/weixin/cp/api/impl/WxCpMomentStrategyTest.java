package me.chanjar.weixin.cp.api.impl;

import java.util.Collections;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyCreateRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyEditRequest;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyInfo;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpMomentStrategyPrivilege;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyList;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyRange;
import me.chanjar.weixin.cp.bean.external.strategy.WxCpStrategyRangeNode;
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

  @Test
  public void paginatesMembersAndDepartments() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/moment_strategy/get_range";
    when(cp.post(url, "{\"strategy_id\":1}")).thenReturn("{\"errcode\":0,\"range\":[{\"type\":1,\"userid\":\"user\"}],"
      + "\"next_cursor\":\"p2\"}");
    when(cp.post(url, "{\"cursor\":\"p2\",\"limit\":15,\"strategy_id\":1}"))
      .thenReturn("{\"errcode\":0,\"range\":[{\"type\":2,\"partyid\":3}]}");
    WxCpStrategyRange first = service.getMomentStrategyRange(1, null, null);
    assertEquals(first.getRange().get(0).getUserId(), "user");
    assertNull(first.getRange().get(0).getPartyId());
    WxCpStrategyRange last = service.getMomentStrategyRange(1, first.getNextCursor(), 15);
    assertEquals(last.getRange().get(0).getType().intValue(), 2);
    assertEquals(last.getRange().get(0).getPartyId().longValue(), 3L);
    assertNull(last.getNextCursor());
  }

  @Test
  public void createsWithExplicitFalseAndMemberRange() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/moment_strategy/create";
    when(cp.post(url, "{\"parent_id\":0,\"strategy_name\":\"sales\",\"admin_list\":[\"boss\"],"
      + "\"privilege\":{\"send_moment\":false},\"range\":[{\"type\":1,\"userid\":\"u\"}]}"))
      .thenReturn("{\"errcode\":0,\"strategy_id\":125}");
    WxCpMomentStrategyCreateRequest request = new WxCpMomentStrategyCreateRequest()
      .setParentId(0L).setStrategyName("sales").setAdminList(Collections.singletonList("boss"))
      .setPrivilege(new WxCpMomentStrategyPrivilege().setSendMoment(false))
      .setRange(Collections.singletonList(new WxCpStrategyRangeNode().setType(1).setUserId("u")));
    assertEquals(service.createMomentStrategy(request).getStrategyId().longValue(), 125L);
  }

  @Test
  public void editsOnlySuppliedFieldsAndAppliesRangeChanges() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/moment_strategy/edit";
    when(cp.post(url, "{\"strategy_id\":5,\"strategy_name\":\"renamed\"}")).thenReturn("{\"errcode\":0}");
    WxCpMomentStrategyEditRequest rename = new WxCpMomentStrategyEditRequest()
      .setStrategyId(5L).setStrategyName("renamed");
    assertTrue(service.editMomentStrategy(rename).success());
    when(cp.post(url, "{\"strategy_id\":5,\"range_add\":[{\"type\":2,\"partyid\":9}],"
      + "\"range_del\":[{\"type\":1,\"userid\":\"user\"}]}")).thenReturn("{\"errcode\":0}");
    WxCpMomentStrategyEditRequest change = new WxCpMomentStrategyEditRequest().setStrategyId(5L)
      .setRangeAdd(Collections.singletonList(new WxCpStrategyRangeNode().setType(2).setPartyId(9L)))
      .setRangeDel(Collections.singletonList(new WxCpStrategyRangeNode().setType(1).setUserId("user")));
    assertTrue(service.editMomentStrategy(change).success());
  }

  @Test
  public void deletesByStrategyId() throws Exception {
    String url = "https://api.test/cgi-bin/externalcontact/moment_strategy/del";
    when(cp.post(url, "{\"strategy_id\":88}")).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    assertTrue(service.deleteMomentStrategy(88).success());
  }
}
