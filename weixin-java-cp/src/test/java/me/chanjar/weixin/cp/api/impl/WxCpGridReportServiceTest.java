package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatistics;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportStatus;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpGridReportServiceTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void listPatrolGrids() throws Exception {
    String url = "https://api.test/cgi-bin/report/patrol/get_grid_info";
    when(cp.get(url, null))
      .thenReturn("{\"errcode\":0,\"grid_list\":[{\"grid_id\":\"001\",\"grid_name\":\"名称\",\"grid_admin\":[\"a\",\"b\"]}]}");
    WxCpGridReportGrids result = new WxCpGridReportServiceImpl(cp).listPatrolGrids();
    assertEquals(result.getGridList().get(0).getGridId(), "001");
    assertEquals(result.getGridList().get(0).getGridAdmin().size(), 2);
    assertEquals(result.getGridList().get(0).getGridName(), "名称");
  }

  @Test
  public void getPatrolCorpStatus() throws Exception {
    String url = "https://api.test/cgi-bin/report/patrol/get_corp_status";
    when(cp.post(url, "{}"))
      .thenReturn("{\"errcode\":0,\"processing\":2,\"added_today\":3,\"solved_today\":1,\"total_case\":3000000000,"
      + "\"total_solved\":5,\"to_be_assigned\":2}");
    WxCpGridReportStatus result = new WxCpGridReportServiceImpl(cp).getPatrolCorpStatus(null);
    assertEquals(result.getTotalCase().longValue(), 3000000000L);
    assertEquals(result.getToBeAssigned().longValue(), 2L);
    when(cp.post(url, "{\"grid_id\":\"002\"}"))
      .thenReturn("{\"errcode\":0,\"processing\":8}");
    assertEquals(new WxCpGridReportServiceImpl(cp).getPatrolCorpStatus("002").getProcessing().longValue(), 8L);
    assertEquals(result.getAddedToday().longValue(), 3L);
  }

  @Test
  public void getPatrolUserStatus() throws Exception {
    String url = "https://api.test/cgi-bin/report/patrol/get_user_status";
    when(cp.post(url, "{\"userid\":\"member\"}"))
      .thenReturn("{\"errcode\":0,\"processing\":2,\"added_today\":3,\"solved_today\":1}");
    WxCpGridReportStatus result = new WxCpGridReportServiceImpl(cp).getPatrolUserStatus("member");
    assertEquals(result.getProcessing().longValue(), 2L);
    assertEquals(result.getAddedToday().longValue(), 3L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getPatrolUserStatusRejectsInvalidInput() throws Exception {
    new WxCpGridReportServiceImpl(cp).getPatrolUserStatus(" ");
  }

  @Test
  public void getPatrolCategoryStatistics() throws Exception {
    String url = "https://api.test/cgi-bin/report/patrol/category_statistic";
    when(cp.post(url, "{}"))
      .thenReturn("{\"errcode\":0,\"dashboard_list\":[{\"category_id\":\"001\",\"category_level\":1}]}");
    WxCpGridReportStatistics result = new WxCpGridReportServiceImpl(cp).getPatrolCategoryStatistics(null);
    assertEquals(result.getDashboardList().get(0).getCategoryId(), "001");
    when(cp.post(url, "{\"category_id\":\"001\"}"))
      .thenReturn("{\"errcode\":0,\"dashboard_list\":[{\"category_name\":\"child\",\"category_level\":2,\"total_case\":200,"
      + "\"total_solved\":123,\"category_type\":1}]}");
    result = new WxCpGridReportServiceImpl(cp).getPatrolCategoryStatistics("001");
    assertEquals(result.getDashboardList().get(0).getTotalSolved().longValue(), 123L);
  }
}
