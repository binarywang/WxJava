package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaFeedbackListResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaFeedbackTest {

  private static final String URL = "https://api.weixin.qq.com/wxaapi/feedback/list";

  @Test
  public void keepsFeedbackRecordAndMediaIdsTogether() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get(URL, "page=1&num=10")).thenReturn("{\"errcode\":0,\"total_num\":12,\"list\":["
      + "{\"record_id\":3000000000,\"create_time\":1587571200,\"phone\":12345,\"content\":\"白屏\","
      + "\"openid\":\"user\",\"mediaIds\":[\"img+1\",\"img2\"],\"systemInfo\":\"{}\"}]}");
    WxMaFeedbackListResult result = new WxMaFeedbackServiceImpl(service).getFeedback(1, 10, null);
    assertEquals(result.getTotalNum().longValue(), 12L);
    WxMaFeedbackListResult.Feedback item = result.getList().get(0);
    assertEquals(item.getRecordId().longValue(), 3000000000L);
    assertEquals(item.getMediaIds().get(0), "img+1");
    assertEquals(item.getPhone(), "12345");
    assertEquals(item.getOpenId(), "user");
    assertEquals(item.getSystemInfo(), "{}");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(URL));
  }

  @Test
  public void sendsTypeOnlyWhenFilteringAndHidesUserInformationOnError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.get(URL, "page=2&num=5&type=4")).thenReturn("{\"errcode\":0,\"total_num\":0,\"list\":[]}")
      .thenReturn("{\"errcode\":40097,\"errmsg\":\"private-feedback\"}");
    WxMaFeedbackServiceImpl feedback = new WxMaFeedbackServiceImpl(service);
    assertTrue(feedback.getFeedback(2, 5, 4).getList().isEmpty());
    try {
      feedback.getFeedback(2, 5, 4);
      fail("Expected WeChat error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("private-feedback"));
    }
  }
}
