package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaPerformanceDataRequest;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaPerformanceDataResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaPerformanceDataTest {

  @Test
  public void sendsTimeRangeAndFiltersAndReadsNestedMetricValues() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaPerformanceDataRequest request = new WxMaPerformanceDataRequest().setModule(10022)
      .setTime(new WxMaPerformanceDataRequest.TimeRange().setBeginTimestamp(3000000000L)
        .setEndTimestamp(3000086400L))
      .setParams(java.util.Collections.singletonList(new WxMaPerformanceDataRequest.Filter()
        .setField("networktype").setValue("wifi")));
    when(service.post("https://api.weixin.qq.com/wxa/business/performance/boot",
      "{\"module\":10022,\"time\":{\"begin_timestamp\":3000000000,\"end_timestamp\":3000086400},"
        + "\"params\":[{\"field\":\"networktype\",\"value\":\"wifi\"}]}"))
      .thenReturn("{\"errcode\":0,\"data\":{\"body\":{\"count\":1,\"tables\":[{\"id\":\"memory\","
        + "\"zh\":\"内存均值\",\"lines\":[{\"fields\":[{\"refdate\":\"20210103\",\"value\":\"314.010\"}]}]}]}}}");
    WxMaPerformanceDataResult.Body body = new WxMaAnalysisServiceImpl(service)
      .getPerformanceData(request).getData().getBody();
    assertEquals(body.getCount().intValue(), 1);
    assertEquals(body.getTables().get(0).getZh(), "内存均值");
    WxMaPerformanceDataResult.Field field = body.getTables().get(0).getLines().get(0).getFields().get(0);
    assertEquals(field.getRefDate(), "20210103");
    assertEquals(field.getValue(), "314.010");
  }
}
