package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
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
}
