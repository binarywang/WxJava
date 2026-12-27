package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaJsErrorListRequest;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaJsErrorListResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxMaJsErrorTest {

  @Test
  public void listsErrorsUsingMixedCaseFieldsAndPreservesPercentages() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxaapi/log/jserr_list";
    WxMaJsErrorListRequest request = new WxMaJsErrorListRequest().setStartTime("2021-01-25")
      .setEndTime("2021-01-26").setErrType("0").setAppVersion("0").setOpenId("").setKeyword("timeout")
      .setOrderBy("uv").setDesc("2").setOffset(0).setLimit(30);
    when(service.post(url, "{\"startTime\":\"2021-01-25\",\"endTime\":\"2021-01-26\",\"errType\":\"0\","
      + "\"appVersion\":\"0\",\"openid\":\"\",\"keyword\":\"timeout\",\"orderby\":\"uv\","
      + "\"desc\":\"2\",\"offset\":0,\"limit\":30}"))
      .thenReturn("{\"success\":true,\"data\":[{\"errorMsgMd5\":\"msg\",\"errorStackMd5\":\"stack\","
        + "\"uv\":3,\"pv\":3000000000,\"pvPercent\":\"0.1%\"}],\"totalCount\":739,\"errcode\":0}");
    WxMaJsErrorListResult result = new WxMaAnalysisServiceImpl(service).getJsErrorList(request);
    assertTrue(result.getSuccess());
    assertEquals(result.getTotalCount().longValue(), 739L);
    assertEquals(result.getData().get(0).getErrorStackMd5(), "stack");
    assertEquals(result.getData().get(0).getPv().longValue(), 3000000000L);
    assertEquals(result.getData().get(0).getPvPercent(), "0.1%");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
  }
}
