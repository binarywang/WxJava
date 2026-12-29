package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.result.WxOpenMaAmsCheckOpenResult;
import org.testng.annotations.Test;

import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * 开放平台代小程序流量主运营接口单元测试.
 */
public class WxOpenMaAmsOperationTest {
  private static final String CHECK_URL =
    "https://api.weixin.qq.com/wxa/operationams?action=agency_check_can_open_publisher";

  @Test
  public void testCheckCanOpenPublisherAllowedAndDenied() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"ret\":0,\"err_msg\":\"\",\"status\":1}",
      "{\"ret\":0,\"err_msg\":\"\",\"status\":0}")
      .when(api).post(CHECK_URL, "{}");

    WxOpenMaAmsCheckOpenResult canOpen = api.checkCanOpenPublisher();
    assertTrue(canOpen.isSuccess());
    assertTrue(canOpen.canOpen());
    assertEquals(canOpen.getStatus(), Integer.valueOf(1));

    WxOpenMaAmsCheckOpenResult cannotOpen = api.checkCanOpenPublisher();
    assertTrue(cannotOpen.isSuccess());
    assertFalse(cannotOpen.canOpen());
    assertEquals(cannotOpen.getStatus(), Integer.valueOf(0));

    verify(api, org.mockito.Mockito.times(2)).post(CHECK_URL, "{}");
    assertTrue(WxOpenMaService.class.getMethod("checkCanOpenPublisher").isDefault());
  }

  @Test
  public void testCheckCanOpenPublisherBusinessFailure() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"ret\":1735,\"err_msg\":\"商户未完成协议签署流程\"}").when(api).post(CHECK_URL, "{}");

    WxOpenMaAmsCheckOpenResult result = api.checkCanOpenPublisher();
    assertFalse(result.isSuccess());
    assertFalse(result.canOpen());
    assertEquals(result.getRet(), Integer.valueOf(1735));
    assertEquals(result.getErrMsg(), "商户未完成协议签署流程");
    assertNull(result.getStatus());
  }
}
