package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaPerformanceRequest;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaPerformanceResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxMaPerformanceTest {

  @Test
  public void parsesNestedJsonAndKeepsEmptyComparison() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaPerformanceRequest request = new WxMaPerformanceRequest().setCostTimeType(2)
      .setDefaultStartTime(1572339403L).setDefaultEndTime(1574931403L)
      .setDevice("@_all").setIsDownloadCode("@_all").setScene("1").setNetworkType("wifi");
    when(service.post("https://api.weixin.qq.com/wxaapi/log/get_performance",
      "{\"cost_time_type\":2,\"default_start_time\":1572339403,\"default_end_time\":1574931403,"
        + "\"device\":\"@_all\",\"is_download_code\":\"@_all\",\"scene\":\"1\",\"networktype\":\"wifi\"}"))
      .thenReturn("{\"errcode\":0,\"default_time_data\":\"{\\\"list\\\":[{\\\"ref_date\\\":\\\"20191029\\\","
        + "\\\"cost_time_type\\\":2,\\\"cost_time\\\":1533}]}\",\"compare_time_data\":\"\"}");
    WxMaPerformanceResult result = new WxMaAnalysisServiceImpl(service).getPerformance(request);
    assertEquals(result.getDefaultTimeList().get(0).getRefDate(), "20191029");
    assertEquals(result.getDefaultTimeList().get(0).getCostTime().longValue(), 1533L);
    assertTrue(result.getCompareTimeList().isEmpty());
    assertEquals(result.getCompareTimeData(), "");
    result.setCompareTimeData(result.getDefaultTimeData());
    assertEquals(result.getCompareTimeList().get(0).getCostTimeType().intValue(), 2);
  }
}
