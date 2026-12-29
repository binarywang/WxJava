package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.open.api.WxOpenService;
import me.chanjar.weixin.open.api.WxOpenWmpfService;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import me.chanjar.weixin.open.bean.wmpf.WxOpenWmpfAddDeviceRequest;
import me.chanjar.weixin.open.bean.wmpf.WxOpenWmpfPushAppMsgRequest;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台小程序硬件框架（WMPF）后台接口单元测试.
 */
public class WxOpenWmpfServiceImplTest {
  private static final String TOKEN_URL =
    "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=launcher-app&secret=launcher-secret";
  private static final String ADD_DEVICE_URL =
    "https://api.weixin.qq.com/wxa/business/runtime/adddevice?access_token=launcher-token";
  private static final String ADD_DEVICE_BODY =
    "{\"product_id\":100000,\"device_id_list\":[\"deviceid_1\",\"deviceid_2\"],\"model_name\":\"YOUR_MODEL_NAME\"}";
  private static final String PUSH_APP_MSG_URL =
    "https://api.weixin.qq.com/wxa/business/runtime/pushappmsg?access_token=launcher-token";
  private static final String PUSH_APP_MSG_BODY =
    "{\"msg\":\"your msg\",\"push_token\":\"secret-push-token\"}";

  @Test
  public void testAddDeviceWithManagedToken() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    when(openService.getWxOpenConfigStorage()).thenReturn(new WxOpenInMemoryConfigStorage());
    when(openService.get(TOKEN_URL, null))
      .thenReturn("{\"access_token\":\"launcher-token\",\"expires_in\":7200}");
    when(openService.post(ADD_DEVICE_URL, ADD_DEVICE_BODY)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl("launcher-app", "launcher-secret", openService);
    WxOpenWmpfAddDeviceRequest request = WxOpenWmpfAddDeviceRequest.builder()
      .productId(100000L)
      .deviceIdList(Arrays.asList("deviceid_1", "deviceid_2"))
      .modelName("YOUR_MODEL_NAME")
      .build();

    WxOpenResult result = wmpfService.addDevice(request);
    assertTrue(result.isSuccess());
    verify(openService, times(1)).get(TOKEN_URL, null);
    verify(openService, times(1)).post(ADD_DEVICE_URL, ADD_DEVICE_BODY);
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(ADD_DEVICE_URL));
  }

  @Test
  public void testAddDeviceWithExternalTokenAndSanitizesFailures() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    String url = "https://api.weixin.qq.com/wxa/business/runtime/adddevice?access_token=ext-token";
    when(openService.post(url, ADD_DEVICE_BODY))
      .thenThrow(new WxErrorException(new WxError(50093, "hostappid error ext-token")))
      .thenThrow(new WxRuntimeException("transport failed ext-token"));

    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(openService);
    WxOpenWmpfAddDeviceRequest request = new WxOpenWmpfAddDeviceRequest()
      .setProductId(100000L)
      .setDeviceIdList(Arrays.asList("deviceid_1", "deviceid_2"))
      .setModelName("YOUR_MODEL_NAME");

    try {
      wmpfService.addDevice("ext-token", request);
      fail("Expected hostappid error");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 50093);
      assertFalse(e.getMessage().contains("ext-token"));
      assertNull(e.getCause());
    }

    try {
      wmpfService.addDevice("ext-token", request);
      fail("Expected sanitized runtime exception");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("ext-token"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testAddDeviceRejectsNullProductId() throws Exception {
    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(mock(WxOpenService.class));
    wmpfService.addDevice("ext-token", WxOpenWmpfAddDeviceRequest.builder()
      .deviceIdList(Arrays.asList("deviceid_1"))
      .modelName("YOUR_MODEL_NAME")
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testAddDeviceRejectsBlankModelName() throws Exception {
    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(mock(WxOpenService.class));
    wmpfService.addDevice("ext-token", WxOpenWmpfAddDeviceRequest.builder()
      .productId(100000L)
      .deviceIdList(Arrays.asList("deviceid_1"))
      .modelName("  ")
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testAddDeviceRejectsEmptyDeviceList() throws Exception {
    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(mock(WxOpenService.class));
    wmpfService.addDevice("ext-token", WxOpenWmpfAddDeviceRequest.builder()
      .productId(100000L)
      .deviceIdList(Collections.<String>emptyList())
      .modelName("YOUR_MODEL_NAME")
      .build());
  }

  @Test
  public void testPushAppMsgWithManagedToken() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    when(openService.getWxOpenConfigStorage()).thenReturn(new WxOpenInMemoryConfigStorage());
    when(openService.get(TOKEN_URL, null))
      .thenReturn("{\"access_token\":\"launcher-token\",\"expires_in\":7200}");
    when(openService.post(PUSH_APP_MSG_URL, PUSH_APP_MSG_BODY)).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl("launcher-app", "launcher-secret", openService);
    WxOpenWmpfPushAppMsgRequest request = WxOpenWmpfPushAppMsgRequest.builder()
      .msg("your msg")
      .pushToken("secret-push-token")
      .build();
    assertFalse(request.toString().contains("secret-push-token"));

    WxOpenResult result = wmpfService.pushAppMsg("your msg", "secret-push-token");
    assertTrue(result.isSuccess());
    verify(openService, times(1)).post(PUSH_APP_MSG_URL, PUSH_APP_MSG_BODY);
    assertTrue(WxOpenServiceAbstractImpl.isSensitiveRequest(PUSH_APP_MSG_URL));
  }

  @Test
  public void testPushAppMsgWithExternalTokenAndSanitizesFailure() throws Exception {
    WxOpenService openService = mock(WxOpenService.class);
    String url = "https://api.weixin.qq.com/wxa/business/runtime/pushappmsg?access_token=ext-token";
    when(openService.post(url, PUSH_APP_MSG_BODY))
      .thenThrow(new WxErrorException(new WxError(48012, "invalid push_token secret-push-token")));

    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(openService);
    try {
      wmpfService.pushAppMsg("ext-token", new WxOpenWmpfPushAppMsgRequest()
        .setMsg("your msg")
        .setPushToken("secret-push-token"));
      fail("Expected token failure");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 48012);
      assertFalse(e.getMessage().contains("secret-push-token"));
      assertNull(e.getCause());
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testPushAppMsgRejectsOversizedMessage() throws Exception {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 5121; i++) {
      sb.append('a');
    }
    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(mock(WxOpenService.class));
    wmpfService.pushAppMsg("ext-token", WxOpenWmpfPushAppMsgRequest.builder()
      .msg(sb.toString())
      .pushToken("secret-push-token")
      .build());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testPushAppMsgRejectsOversizedMultiByteUtf8Message() throws Exception {
    // 每个中文字符占 3 个 UTF-8 字节，1707 个字符共 5121 字节，超过 5 KB 限制
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 1707; i++) {
      sb.append('中');
    }
    WxOpenWmpfService wmpfService = new WxOpenWmpfServiceImpl(mock(WxOpenService.class));
    wmpfService.pushAppMsg("ext-token", WxOpenWmpfPushAppMsgRequest.builder()
      .msg(sb.toString())
      .pushToken("secret-push-token")
      .build());
  }
}
