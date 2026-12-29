package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.intractiy.WxMaIntracityMockNotifyRequest;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** 同城配送模拟回调接口单元测试。 */
public class WxMaIntracityMockNotifyTest {

  private static final String MOCK_NOTIFY_URL =
      "https://api.weixin.qq.com/cgi-bin/express/intracity/mocknotify";

  @Test
  public void testMockNotifyWithWxOrderId() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.postWithSignature(eq(MOCK_NOTIFY_URL), any(Object.class)))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaIntracityMockNotifyRequest request =
        new WxMaIntracityMockNotifyRequest().setWxOrderId("4018734875633256960").setOrderStatus(40000);
    WxMaBaseResponse result = new WxMaIntracityServiceImpl(service).mockNotify(request);
    assertEquals(result.getErrcode().intValue(), 0);
    assertEquals(result.getErrmsg(), "ok");

    ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
    verify(service).postWithSignature(eq(MOCK_NOTIFY_URL), captor.capture());
    WxMaIntracityMockNotifyRequest captured = (WxMaIntracityMockNotifyRequest) captor.getValue();
    assertEquals(captured.getWxOrderId(), "4018734875633256960");
    assertEquals(captured.getOrderStatus().intValue(), 40000);
  }

  @Test
  public void testMockNotifyWithStoreOrderIdAndError() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.postWithSignature(eq(MOCK_NOTIFY_URL), any(Object.class)))
        .thenReturn("{\"errcode\":934011,\"errmsg\":\"order not found\"}");

    WxMaIntracityMockNotifyRequest request =
        new WxMaIntracityMockNotifyRequest()
            .setWxStoreId("4000000000000042001")
            .setStoreOrderId("store_order_001")
            .setOrderStatus(30000);
    try {
      new WxMaIntracityServiceImpl(service).mockNotify(request);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 934011);
    }
  }
}
