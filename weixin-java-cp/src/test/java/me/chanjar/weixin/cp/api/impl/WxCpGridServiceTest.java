package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpGridServiceTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void preservesMembershipsAndDistinctRoles() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/get_user_grid_info";
    when(cp.post(url, "{\"userid\":\"member\"}")).thenReturn("{\"errcode\":0,"
      + "\"manage_grids\":[{\"grid_id\":\"001\",\"grid_name\":\"甲\"}],"
      + "\"joined_grids\":[{\"grid_id\":\"001\"},{\"grid_id\":\"002\"}]}");
    WxCpGridMembership result = new WxCpGridServiceImpl(cp).getUserGridInfo("member");
    assertTrue(result.success());
    assertEquals(result.getManageGrids().get(0).getGridName(), "甲");
    assertEquals(result.getJoinedGrids().size(), 2);
    assertEquals(result.getJoinedGrids().get(1).getGridId(), "002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsBlankUser() throws Exception {
    new WxCpGridServiceImpl(cp).getUserGridInfo(" ");
  }
}
