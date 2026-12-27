package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaJsErrorDetailRequest;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaJsErrorDetailResult;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaJsErrorListRequest;
import cn.binarywang.wx.miniapp.bean.analysis.WxMaJsErrorListResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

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

  @Test
  public void looksUpDetailsAndMapsCaseSensitiveDeviceFields() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxaapi/log/jserr_detail";
    WxMaJsErrorDetailRequest request = new WxMaJsErrorDetailRequest().setStartTime("2021-01-25")
      .setEndTime("2021-01-26").setErrorMsgMd5("msg").setErrorStackMd5("stack").setAppVersion("0")
      .setSdkVersion("0").setOsName("2").setClientVersion("0").setOpenId("user").setOffset(1).setLimit(10)
      .setDesc("0");
    when(service.post(url, "{\"startTime\":\"2021-01-25\",\"endTime\":\"2021-01-26\",\"errorMsgMd5\":\"msg\","
      + "\"errorStackMd5\":\"stack\",\"appVersion\":\"0\",\"sdkVersion\":\"0\",\"osName\":\"2\","
      + "\"clientVersion\":\"0\",\"openid\":\"user\",\"offset\":1,\"limit\":10,\"desc\":\"0\"}"))
      .thenReturn("{\"errcode\":0,\"data\":[{\"Count\":\"2\",\"TimeStamp\":\"2021-01-25 16:36:39\","
        + "\"ClientVersion\":\"8.0.1\",\"openId\":\"user\",\"DeviceModel\":\"phone\",\"OsName\":\"2\","
        + "\"pluginversion\":\"1.0\",\"errorStack\":\"trace\"}],\"totalCount\":1}");
    WxMaJsErrorDetailResult.ErrorDetail detail = new WxMaAnalysisServiceImpl(service)
      .getJsErrorDetail(request).getData().get(0);
    assertEquals(detail.getCount(), "2");
    assertEquals(detail.getClientVersion(), "8.0.1");
    assertEquals(detail.getTimestamp(), "2021-01-25 16:36:39");
    assertEquals(detail.getOpenId(), "user");
    assertEquals(detail.getDeviceModel(), "phone");
    assertEquals(detail.getOsName(), "2");
    assertEquals(detail.getPluginVersion(), "1.0");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
  }

  @Test
  public void handlesWechatErrorsWithoutReturningPrivateDetails() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(anyString(), anyString())).thenReturn("{\"errcode\":40097,\"errmsg\":\"private-data\"}");
    try {
      new WxMaAnalysisServiceImpl(service).getJsErrorDetail(new WxMaJsErrorDetailRequest());
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-data"));
    }
  }
}
