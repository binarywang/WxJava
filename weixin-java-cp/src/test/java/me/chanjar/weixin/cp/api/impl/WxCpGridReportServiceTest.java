package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportDetail;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportOrder;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportPage;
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

  @Test
  public void listPatrolOrders() throws Exception {
    String url = "https://api.test/cgi-bin/report/patrol/get_order_list";
    when(cp.post(url, "{\"begin_create_time\":3000000000,\"begin_modify_time\":3000000001,\"limit\":50}"))
      .thenReturn("{\"errcode\":0,\"next_cursor\":\"next\",\"order_list\":[]}");
    WxCpGridReportPage result = new WxCpGridReportServiceImpl(cp).listPatrolOrders(3000000000L, 3000000001L, null, 50);
    assertEquals(result.getNextCursor(), "next");
    when(cp.post(url, "{\"begin_create_time\":3000000000,\"begin_modify_time\":3000000001,\"cursor\":\"next\",\"limit\":50}"))
      .thenReturn("{\"errcode\":0,\"next_cursor\":\"\",\"order_list\":[{\"order_id\":\"001\",\"desc\":\"待处理\",\"urge_type\":3,"
      + "\"grid_id\":\"grid\",\"create_time\":3000000000,\"image_urls\":[\"image\"],\"video_media_ids\":[\"video\"],"
      + "\"location\":{\"name\":\"地点\",\"address\":\"地址\",\"latitude\":12.345,\"longitude\":-21.5},"
      + "\"processor_userids\":[\"member\"],\"process_list\":[{\"process_type\":5,\"solve_userid\":\"other\","
      + "\"process_desc\":\"处理\",\"status\":1,\"solved_time\":3000000001,\"image_urls\":[\"pic\"],"
      + "\"video_media_ids\":[\"vid\"]}]}]}");
    result = new WxCpGridReportServiceImpl(cp).listPatrolOrders(3000000000L, 3000000001L, result.getNextCursor(), 50);
    assertEquals(result.getNextCursor(), "");
    WxCpGridReportOrder order = result.getOrderList().get(0);
    assertEquals(order.getOrderId(), "001");
    assertEquals(order.getLocation().getLatitude().doubleValue(), 12.345);
    assertEquals(order.getProcessorUserIds().get(0), "member");
    assertEquals(order.getProcessList().get(0).getSolveUserId(), "other");
    assertEquals(order.getProcessList().get(0).getSolvedTime().longValue(), 3000000001L);
    assertEquals(order.getProcessList().get(0).getVideoMediaIds().get(0), "vid");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listPatrolOrdersRejectsInvalidInput() throws Exception {
    new WxCpGridReportServiceImpl(cp).listPatrolOrders(null, null, null, 51);
  }

  @Test
  public void getPatrolOrder() throws Exception {
    String url = "https://api.test/cgi-bin/report/patrol/get_order_info";
    when(cp.post(url, "{\"order_id\":\"001\"}"))
      .thenReturn("{\"errcode\":0,\"order_info\":{\"order_id\":\"001\",\"desc\":\"待处理\",\"urge_type\":3,\"grid_id\":\"grid\","
      + "\"create_time\":3000000000,\"image_urls\":[\"image\"],\"video_media_ids\":[\"video\"],"
      + "\"location\":{\"name\":\"地点\",\"address\":\"地址\",\"latitude\":12.345,\"longitude\":-21.5},"
      + "\"processor_userids\":[\"member\"],\"process_list\":[{\"process_type\":5,\"solve_userid\":\"other\","
      + "\"process_desc\":\"处理\",\"status\":1,\"solved_time\":3000000001,\"image_urls\":[\"pic\"],"
      + "\"video_media_ids\":[\"vid\"]}]}}");
    WxCpGridReportDetail result = new WxCpGridReportServiceImpl(cp).getPatrolOrder("001");
    WxCpGridReportOrder order = result.getOrderInfo();
    assertEquals(order.getOrderId(), "001");
    assertEquals(order.getLocation().getLatitude().doubleValue(), 12.345);
    assertEquals(order.getProcessorUserIds().get(0), "member");
    assertEquals(order.getProcessList().get(0).getSolveUserId(), "other");
    assertEquals(order.getProcessList().get(0).getSolvedTime().longValue(), 3000000001L);
    assertEquals(order.getProcessList().get(0).getVideoMediaIds().get(0), "vid");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getPatrolOrderRejectsInvalidInput() throws Exception {
    new WxCpGridReportServiceImpl(cp).getPatrolOrder(" ");
  }

  @Test
  public void listResidentGrids() throws Exception {
    String url = "https://api.test/cgi-bin/report/resident/get_grid_info";
    when(cp.get(url, null))
      .thenReturn("{\"errcode\":0,\"grid_list\":[{\"grid_id\":\"001\",\"grid_name\":\"名称\",\"grid_admin\":[\"a\",\"b\"]}]}");
    WxCpGridReportGrids result = new WxCpGridReportServiceImpl(cp).listResidentGrids();
    assertEquals(result.getGridList().get(0).getGridId(), "001");
    assertEquals(result.getGridList().get(0).getGridAdmin().size(), 2);
    assertEquals(result.getGridList().get(0).getGridName(), "名称");
  }

  @Test
  public void getResidentCorpStatus() throws Exception {
    String url = "https://api.test/cgi-bin/report/resident/get_corp_status";
    when(cp.post(url, "{}"))
      .thenReturn("{\"errcode\":0,\"processing\":2,\"added_today\":3,\"solved_today\":1,\"pending\":10,"
      + "\"total_case\":3000000000,\"total_solved\":5,\"total_accepted\":12}");
    WxCpGridReportStatus result = new WxCpGridReportServiceImpl(cp).getResidentCorpStatus(null);
    assertEquals(result.getTotalCase().longValue(), 3000000000L);
    assertEquals(result.getTotalAccepted().longValue(), 12L);
    when(cp.post(url, "{\"grid_id\":\"002\"}"))
      .thenReturn("{\"errcode\":0,\"processing\":8}");
    assertEquals(new WxCpGridReportServiceImpl(cp).getResidentCorpStatus("002").getProcessing().longValue(), 8L);
    assertEquals(result.getPending().longValue(), 10L);
    assertEquals(result.getAddedToday().longValue(), 3L);
  }

  @Test
  public void getResidentUserStatus() throws Exception {
    String url = "https://api.test/cgi-bin/report/resident/get_user_status";
    when(cp.post(url, "{\"userid\":\"member\"}"))
      .thenReturn("{\"errcode\":0,\"processing\":2,\"added_today\":3,\"solved_today\":1,\"pending\":10}");
    WxCpGridReportStatus result = new WxCpGridReportServiceImpl(cp).getResidentUserStatus("member");
    assertEquals(result.getProcessing().longValue(), 2L);
    assertEquals(result.getPending().longValue(), 10L);
    assertEquals(result.getAddedToday().longValue(), 3L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getResidentUserStatusRejectsInvalidInput() throws Exception {
    new WxCpGridReportServiceImpl(cp).getResidentUserStatus(" ");
  }

  @Test
  public void listResidentOrders() throws Exception {
    String url = "https://api.test/cgi-bin/report/resident/get_order_list";
    when(cp.post(url, "{\"begin_create_time\":3000000000,\"begin_modify_time\":3000000001,\"limit\":50}"))
      .thenReturn("{\"errcode\":0,\"next_cursor\":\"next\",\"order_list\":[]}");
    WxCpGridReportPage result = new WxCpGridReportServiceImpl(cp).listResidentOrders(3000000000L, 3000000001L, null, 50);
    assertEquals(result.getNextCursor(), "next");
    when(cp.post(url, "{\"begin_create_time\":3000000000,\"begin_modify_time\":3000000001,\"cursor\":\"next\",\"limit\":50}"))
      .thenReturn("{\"errcode\":0,\"next_cursor\":\"\",\"order_list\":[{\"order_id\":\"001\",\"desc\":\"待处理\",\"urge_type\":3,"
      + "\"grid_id\":\"grid\",\"create_time\":3000000000,\"image_urls\":[\"image\"],\"video_media_ids\":[\"video\"],"
      + "\"location\":{\"name\":\"地点\",\"address\":\"地址\",\"latitude\":12.345,\"longitude\":-21.5},"
      + "\"processor_userids\":[\"member\"],\"process_list\":[{\"process_type\":5,\"solve_userid\":\"other\","
      + "\"process_desc\":\"处理\",\"status\":1,\"solved_time\":3000000001,\"image_urls\":[\"pic\"],"
      + "\"video_media_ids\":[\"vid\"]}],\"reporter_name\":\"测试\",\"reporter_mobile\":\"private-number\","
      + "\"unionid\":\"test-union\"}]}");
    result = new WxCpGridReportServiceImpl(cp).listResidentOrders(3000000000L, 3000000001L, result.getNextCursor(), 50);
    assertEquals(result.getNextCursor(), "");
    WxCpGridReportOrder order = result.getOrderList().get(0);
    assertEquals(order.getOrderId(), "001");
    assertEquals(order.getLocation().getLatitude().doubleValue(), 12.345);
    assertEquals(order.getProcessorUserIds().get(0), "member");
    assertEquals(order.getProcessList().get(0).getSolveUserId(), "other");
    assertEquals(order.getProcessList().get(0).getSolvedTime().longValue(), 3000000001L);
    assertEquals(order.getProcessList().get(0).getVideoMediaIds().get(0), "vid");
    assertEquals(order.getReporterMobile(), "private-number");
    assertEquals(order.getUnionId(), "test-union");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listResidentOrdersRejectsInvalidInput() throws Exception {
    new WxCpGridReportServiceImpl(cp).listResidentOrders(null, null, null, 51);
  }

  @Test
  public void getResidentOrder() throws Exception {
    String url = "https://api.test/cgi-bin/report/resident/get_order_info";
    when(cp.post(url, "{\"order_id\":\"001\"}"))
      .thenReturn("{\"errcode\":0,\"order_info\":{\"order_id\":\"001\",\"desc\":\"待处理\",\"urge_type\":3,\"grid_id\":\"grid\","
      + "\"create_time\":3000000000,\"image_urls\":[\"image\"],\"video_media_ids\":[\"video\"],"
      + "\"location\":{\"name\":\"地点\",\"address\":\"地址\",\"latitude\":12.345,\"longitude\":-21.5},"
      + "\"processor_userids\":[\"member\"],\"process_list\":[{\"process_type\":5,\"solve_userid\":\"other\","
      + "\"process_desc\":\"处理\",\"status\":1,\"solved_time\":3000000001,\"image_urls\":[\"pic\"],"
      + "\"video_media_ids\":[\"vid\"]}],\"reporter_name\":\"测试\",\"reporter_mobile\":\"private-number\","
      + "\"unionid\":\"test-union\"}}");
    WxCpGridReportDetail result = new WxCpGridReportServiceImpl(cp).getResidentOrder("001");
    WxCpGridReportOrder order = result.getOrderInfo();
    assertEquals(order.getOrderId(), "001");
    assertEquals(order.getLocation().getLatitude().doubleValue(), 12.345);
    assertEquals(order.getProcessorUserIds().get(0), "member");
    assertEquals(order.getProcessList().get(0).getSolveUserId(), "other");
    assertEquals(order.getProcessList().get(0).getSolvedTime().longValue(), 3000000001L);
    assertEquals(order.getProcessList().get(0).getVideoMediaIds().get(0), "vid");
    assertEquals(order.getReporterMobile(), "private-number");
    assertEquals(order.getUnionId(), "test-union");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getResidentOrderRejectsInvalidInput() throws Exception {
    new WxCpGridReportServiceImpl(cp).getResidentOrder(" ");
  }

  @Test
  public void getResidentCategoryStatistics() throws Exception {
    String url = "https://api.test/cgi-bin/report/resident/category_statistic";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"dashboard_list\":[{\"category_id\":\"001\","
      + "\"category_name\":\"一级\",\"category_level\":1,\"total_case\":3000000000,\"total_solved\":5,\"category_type\":1}]}");
    WxCpGridReportStatistics result = new WxCpGridReportServiceImpl(cp).getResidentCategoryStatistics(null);
    assertEquals(result.getDashboardList().get(0).getTotalCase().longValue(), 3000000000L);
    when(cp.post(url, "{\"category_id\":\"001\"}")).thenReturn("{\"errcode\":0,\"dashboard_list\":["
      + "{\"category_name\":\"其他\",\"category_level\":2,\"category_type\":0,\"total_solved\":2}]}");
    result = new WxCpGridReportServiceImpl(cp).getResidentCategoryStatistics(result.getDashboardList().get(0).getCategoryId());
    assertEquals(result.getDashboardList().get(0).getCategoryType().intValue(), 0);
    assertEquals(result.getDashboardList().get(0).getTotalSolved().longValue(), 2L);
  }
}
